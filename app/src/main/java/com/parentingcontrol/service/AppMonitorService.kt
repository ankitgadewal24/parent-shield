package com.parentingcontrol.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.parentingcontrol.data.repository.AppRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Lightweight watchdog foreground service.
 * Now that AppAccessibilityService handles all foreground detection and locking,
 * this service's sole responsibilities are:
 *  1. Hold a PARTIAL_WAKE_LOCK so the CPU stays awake for the AccessibilityService
 *  2. Show a persistent foreground notification (raises system process priority)
 *  3. Auto-restart itself and alert parents if the AccessibilityService is killed on OEM ROMs
 *  4. Restart itself on death (START_STICKY)
 */
class AppMonitorService : Service() {

    private val scope = CoroutineScope(Dispatchers.Default + Job())
    private lateinit var repository: AppRepository
    private var wakeLock: PowerManager.WakeLock? = null

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "ParentShieldMonitorChannel"
        private const val ALERT_NOTIFICATION_ID = 1002
        private const val ALERT_CHANNEL_ID = "ParentShieldAlertChannel"
    }

    override fun onCreate() {
        super.onCreate()
        repository = AppRepository(this)
        acquireWakeLock()
        createNotificationChannels()
        startServiceForeground()
        startWatchdogLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
        wakeLock?.let { if (it.isHeld) it.release() }
        // Self-restart: reschedule ourselves immediately
        val restartIntent = Intent(this, AppMonitorService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(restartIntent)
        } else {
            startService(restartIntent)
        }
    }

    private fun acquireWakeLock() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "ParentShield::WatchdogWakeLock"
        ).also {
            it.acquire(10 * 60 * 1000L) // 10 minutes; renewed in watchdog loop
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val monitorChannel = NotificationChannel(
                CHANNEL_ID,
                "ParentShield Monitoring",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = "Keeps monitoring service active"
                setShowBadge(false)
            }
            val alertChannel = NotificationChannel(
                ALERT_CHANNEL_ID,
                "ParentShield Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Important alerts about monitoring status"
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(monitorChannel)
            nm.createNotificationChannel(alertChannel)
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
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun startWatchdogLoop() {
        scope.launch {
            var renewCounter = 0
            while (isActive) {
                delay(30_000L) // check every 30 seconds
                renewCounter++

                // Renew wake lock every 9 minutes
                if (renewCounter >= 18) {
                    renewCounter = 0
                    wakeLock?.let {
                        if (!it.isHeld) it.acquire(10 * 60 * 1000L)
                    }
                }

                // Check if the AccessibilityService is still running
                val isAccessibilityEnabled = AppAccessibilityService.isEnabled(this@AppMonitorService)
                if (!isAccessibilityEnabled) {
                    android.util.Log.w("ParentShield", "AccessibilityService is disabled! Alerting parent.")
                    showAccessibilityDisabledAlert()
                }
            }
        }
    }

    private fun showAccessibilityDisabledAlert() {
        val notification = NotificationCompat.Builder(this, ALERT_CHANNEL_ID)
            .setContentTitle("ParentShield: Monitoring Stopped")
            .setContentText("Re-enable 'ParentShield Monitor' in Accessibility Settings to resume protection.")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(ALERT_NOTIFICATION_ID, notification)
    }
}
