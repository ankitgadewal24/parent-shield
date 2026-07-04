package com.parentingcontrol.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.parentingcontrol.LockActivity
import com.parentingcontrol.data.model.AppLockConfig
import com.parentingcontrol.data.repository.AppRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

class AppMonitorService : Service() {

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.Default + serviceJob)
    private lateinit var repository: AppRepository
    private var isMonitorActive = false
    private var wakeLock: PowerManager.WakeLock? = null

    // Track the last package we launched a lock for, to avoid spamming the lock screen
    private var lastLockedPackage: String = ""
    private var lastLockedTime: Long = 0L
    private val LOCK_COOLDOWN_MS = 3000L // 3 seconds minimum between lock triggers

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "ParentShieldMonitorChannel"
        private const val POLLING_INTERVAL_MS = 500L // Poll every 500ms for faster detection
    }

    override fun onCreate() {
        super.onCreate()
        repository = AppRepository(this)
        acquireWakeLock()
        createNotificationChannel()
        startServiceForeground()

        // Reactively track the service-active setting from the DB
        serviceScope.launch {
            repository.isMonitorServiceActiveFlow().collect { active ->
                isMonitorActive = active
            }
        }

        startMonitoringLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // START_STICKY ensures the system restarts this service if it gets killed
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
        wakeLock?.let {
            if (it.isHeld) it.release()
        }
        // Re-schedule ourselves if we get destroyed
        val restartIntent = Intent(this, AppMonitorService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(restartIntent)
        } else {
            startService(restartIntent)
        }
    }

    private fun acquireWakeLock() {
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "ParentShield::MonitorWakeLock"
        ).also {
            it.acquire(10 * 60 * 1000L) // acquire for 10 minutes max at a time
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "ParentShield Monitoring",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitors app usage limits and schedules."
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun startServiceForeground() {
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("ParentShield Active")
            .setContentText("Monitoring screen time rules.")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setOngoing(true)
            .setSilent(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun startMonitoringLoop() {
        serviceScope.launch {
            var wakeLockRenewCounter = 0
            while (isActive) {
                // Renew wake lock every 9 minutes (before 10min expiry)
                wakeLockRenewCounter++
                if (wakeLockRenewCounter >= 1080) { // 1080 * 500ms = 9 minutes
                    wakeLockRenewCounter = 0
                    wakeLock?.let {
                        if (!it.isHeld) {
                            it.acquire(10 * 60 * 1000L)
                        }
                    }
                }

                if (isMonitorActive) {
                    checkForegroundApp()
                }
                delay(POLLING_INTERVAL_MS)
            }
        }
    }

    private suspend fun checkForegroundApp() {
        val foregroundPackage = getForegroundPackageName() ?: return

        android.util.Log.d("ParentShield", "Foreground: $foregroundPackage")

        // Exclude our own app and system UI to prevent lockouts
        if (isSystemOrSelf(foregroundPackage)) return

        val config = repository.getLockConfig(foregroundPackage) ?: run {
            android.util.Log.d("ParentShield", "No config for $foregroundPackage")
            return
        }

        if (!config.isLocked) {
            android.util.Log.d("ParentShield", "$foregroundPackage is not locked")
            return
        }

        // Check if parent has temporarily bypassed this lock
        if (config.isBypassed(System.currentTimeMillis())) {
            android.util.Log.d("ParentShield", "$foregroundPackage is bypassed")
            return
        }

        // --- Check 1: Time Schedule Lock ---
        val calendar = Calendar.getInstance()
        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
        val currentMinute = calendar.get(Calendar.MINUTE)
        val isScheduledLocked = config.isScheduledLocked(currentHour, currentMinute)
        android.util.Log.d("ParentShield", "$foregroundPackage scheduleLocked=$isScheduledLocked at $currentHour:$currentMinute slots=${config.lockedTimeSlots}")

        // --- Check 2: Daily Usage Limit ---
        var isLimitExceeded = false
        if (config.dailyLimitMinutes > 0) {
            val todayMinutesUsed = getTodayUsageMinutes(foregroundPackage)
            android.util.Log.d("ParentShield", "$foregroundPackage usedMins=$todayMinutesUsed limit=${config.dailyLimitMinutes}")
            if (todayMinutesUsed >= config.dailyLimitMinutes) {
                isLimitExceeded = true
            }
        }

        if (isScheduledLocked || isLimitExceeded) {
            val now = System.currentTimeMillis()
            // Only re-trigger if enough time has passed since last lock for THIS package
            if (foregroundPackage == lastLockedPackage && (now - lastLockedTime) < LOCK_COOLDOWN_MS) {
                return
            }
            lastLockedPackage = foregroundPackage
            lastLockedTime = now
            val lockReason = if (isLimitExceeded) "limit" else "schedule"
            android.util.Log.d("ParentShield", "LOCKING $foregroundPackage reason=$lockReason")
            launchLockScreen(foregroundPackage, config.appName, lockReason, config.dailyLimitMinutes)
        }
    }

    /**
     * Reliably detects the current foreground app using UsageStats sorted by lastTimeUsed.
     * Only returns a package if it was active within the last 3 seconds to avoid stale data.
     * This is more reliable on OEM Android variants (OnePlus, Xiaomi, Oppo) than ACTIVITY_RESUMED events.
     */
    private fun getForegroundPackageName(): String? {
        return try {
            val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val now = System.currentTimeMillis()
            // Query the last 10 seconds of usage stats
            val stats = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_BEST,
                now - 10_000L,
                now
            )

            if (stats.isNullOrEmpty()) return null

            // Get the most recently used app in this window
            val mostRecent = stats
                .filter { it.lastTimeUsed > 0 }
                .maxByOrNull { it.lastTimeUsed } ?: return null

            // Only return it if it was active within the last 3 seconds (truly foreground now)
            if (now - mostRecent.lastTimeUsed > 3_000L) {
                android.util.Log.d("ParentShield", "Most recent app ${mostRecent.packageName} is stale (${now - mostRecent.lastTimeUsed}ms ago), skipping")
                return null
            }

            mostRecent.packageName
        } catch (e: Exception) {
            android.util.Log.e("ParentShield", "Error getting foreground: ${e.message}")
            null
        }
    }

    private fun getTodayUsageMinutes(packageName: String): Int {
        return try {
            val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val stats = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                calendar.timeInMillis,
                System.currentTimeMillis()
            )
            val target = stats?.find { it.packageName == packageName }
            val foregroundMs = target?.totalTimeInForeground ?: 0L
            (foregroundMs / (1000 * 60)).toInt()
        } catch (e: Exception) {
            0
        }
    }

    private fun isSystemOrSelf(packageName: String): Boolean {
        // Exclude our own app
        if (packageName == this.packageName) return true

        // Exclude Android system UI
        if (packageName == "com.android.systemui" || packageName == "android") return true

        // Exclude home launchers
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = pm.resolveActivity(intent, 0)
        val launcherPackage = resolveInfo?.activityInfo?.packageName
        return packageName == launcherPackage
    }

    private fun launchLockScreen(
        packageName: String,
        appName: String,
        lockReason: String,
        limitMinutes: Int
    ) {
        val intent = Intent(this, LockActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            putExtra("EXTRA_PACKAGE_NAME", packageName)
            putExtra("EXTRA_APP_NAME", appName)
            putExtra("EXTRA_LOCK_REASON", lockReason)
            putExtra("EXTRA_LIMIT_MINUTES", limitMinutes)
        }
        startActivity(intent)
    }
}
