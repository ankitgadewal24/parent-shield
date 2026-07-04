package com.parentingcontrol.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.app.usage.UsageStatsManager
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import com.parentingcontrol.data.repository.AppRepository
import com.parentingcontrol.overlay.LockOverlayManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

/**
 * Accessibility Service that reliably detects foreground app changes on all OEM variants.
 * TYPE_WINDOW_STATE_CHANGED is event-driven (no polling delay) and works on:
 *   - Motorola Edge (Hello UI / near-stock Android)
 *   - OnePlus (OxygenOS/ColorOS)
 *   - Xiaomi/Redmi (MIUI)
 *
 * This pairs with LockOverlayManager which draws the lock UI via WindowManager,
 * bypassing Android 12+ background Activity launch restrictions.
 */
class AppAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(Dispatchers.IO + Job())
    private lateinit var repository: AppRepository
    private lateinit var lockOverlayManager: LockOverlayManager

    @Volatile private var isMonitorActive = false
    @Volatile private var currentForegroundPackage = ""

    companion object {
        /**
         * Checks whether the ParentShield accessibility service is enabled in system settings.
         */
        fun isEnabled(context: Context): Boolean {
            val expectedComponent = "${context.packageName}/${AppAccessibilityService::class.java.name}"
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            return enabled.split(":").any {
                it.equals(expectedComponent, ignoreCase = true)
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        repository = AppRepository(this)
        lockOverlayManager = LockOverlayManager(this)

        // Configure the event types we need
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            notificationTimeout = 50L
            flags = AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS
        }
        serviceInfo = info

        // Track service active state reactively
        scope.launch {
            repository.isMonitorServiceActiveFlow().collect { active ->
                isMonitorActive = active
                if (!active) {
                    withContext(Dispatchers.Main) { lockOverlayManager.hideLock() }
                }
            }
        }

        // Periodic daily-limit checker (catches cases where app is idle for long periods
        // and TYPE_WINDOW_STATE_CHANGED hasn't fired recently)
        scope.launch {
            while (isActive) {
                delay(10_000L) // check every 10 seconds
                val pkg = currentForegroundPackage
                if (pkg.isNotEmpty() && isMonitorActive) {
                    checkDailyLimitOnly(pkg)
                }
            }
        }

        android.util.Log.d("ParentShield", "AccessibilityService connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return
        if (packageName.isBlank()) return

        // Filter out keyboard/IME events and dialogs — we only care about app switches
        val className = event.className?.toString() ?: ""
        if (isImeOrDialog(className)) return

        android.util.Log.d("ParentShield", "Window changed → $packageName ($className)")

        currentForegroundPackage = packageName

        scope.launch {
            checkAndHandleLock(packageName)
        }
    }

    override fun onInterrupt() {
        android.util.Log.d("ParentShield", "AccessibilityService interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
        lockOverlayManager.hideLock()
        android.util.Log.d("ParentShield", "AccessibilityService destroyed")
    }

    // ─────────────────────────────────────────────────
    // Core lock logic
    // ─────────────────────────────────────────────────

    private suspend fun checkAndHandleLock(packageName: String) {
        if (!isMonitorActive) return

        // Never lock system UI, our own app, or launchers
        if (isSystemOrSelf(packageName)) {
            // Don't hide overlay for system UI pops (status bar, dialogs)
            // Only hide for the home launcher
            if (isLauncher(packageName)) {
                withContext(Dispatchers.Main) { lockOverlayManager.hideLock() }
            }
            return
        }

        val config = repository.getLockConfig(packageName)

        if (config == null || !config.isLocked) {
            withContext(Dispatchers.Main) { lockOverlayManager.hideLock() }
            return
        }

        if (config.isBypassed(System.currentTimeMillis())) {
            withContext(Dispatchers.Main) { lockOverlayManager.hideLock() }
            return
        }

        // Check schedule
        val cal = Calendar.getInstance()
        val isScheduleLocked = config.isScheduledLocked(
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE)
        )
        android.util.Log.d("ParentShield", "$packageName scheduleLocked=$isScheduleLocked slots=${config.lockedTimeSlots}")

        // Check daily limit
        var isLimitExceeded = false
        if (config.dailyLimitMinutes > 0) {
            val usedMins = getTodayUsageMinutes(packageName)
            android.util.Log.d("ParentShield", "$packageName usedMins=$usedMins limit=${config.dailyLimitMinutes}")
            if (usedMins >= config.dailyLimitMinutes) isLimitExceeded = true
        }

        if (isScheduleLocked || isLimitExceeded) {
            val reason = if (isLimitExceeded) "limit" else "schedule"
            android.util.Log.d("ParentShield", "LOCKING $packageName reason=$reason")
            withContext(Dispatchers.Main) {
                lockOverlayManager.showLock(packageName, config.appName, reason, config.dailyLimitMinutes)
            }
        } else {
            withContext(Dispatchers.Main) { lockOverlayManager.hideLock() }
        }
    }

    /** Only checks daily limit — called periodically for the current foreground app */
    private suspend fun checkDailyLimitOnly(packageName: String) {
        if (isSystemOrSelf(packageName) || isLauncher(packageName)) return

        val config = repository.getLockConfig(packageName) ?: return
        if (!config.isLocked || config.isBypassed(System.currentTimeMillis())) return
        if (config.dailyLimitMinutes <= 0) return

        val usedMins = getTodayUsageMinutes(packageName)
        if (usedMins >= config.dailyLimitMinutes) {
            android.util.Log.d("ParentShield", "Daily limit exceeded for $packageName ($usedMins >= ${config.dailyLimitMinutes})")
            withContext(Dispatchers.Main) {
                lockOverlayManager.showLock(packageName, config.appName, "limit", config.dailyLimitMinutes)
            }
        }
    }

    // ─────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────

    private fun isSystemOrSelf(packageName: String): Boolean {
        return packageName == this.packageName ||
                packageName == "android" ||
                packageName == "com.android.systemui"
    }

    private fun isLauncher(packageName: String): Boolean {
        val intent = android.content.Intent(android.content.Intent.ACTION_MAIN)
            .addCategory(android.content.Intent.CATEGORY_HOME)
        val resolveInfo = packageManager.resolveActivity(intent, 0)
        return resolveInfo?.activityInfo?.packageName == packageName
    }

    private fun isImeOrDialog(className: String): Boolean {
        if (className.isEmpty()) return false
        return className.contains("SoftInput", ignoreCase = true) ||
                className.contains("InputMethod", ignoreCase = true) ||
                className.contains("PopupWindow", ignoreCase = true)
    }

    private fun getTodayUsageMinutes(packageName: String): Int {
        return try {
            val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val stats = usm.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                cal.timeInMillis,
                System.currentTimeMillis()
            )
            val entry = stats?.find { it.packageName == packageName }
            ((entry?.totalTimeInForeground ?: 0L) / 60_000L).toInt()
        } catch (e: Exception) {
            0
        }
    }
}
