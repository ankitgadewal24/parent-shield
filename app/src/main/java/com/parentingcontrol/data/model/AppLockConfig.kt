package com.parentingcontrol.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_lock_configs")
data class AppLockConfig(
    @PrimaryKey val packageName: String,
    val appName: String,
    val isLocked: Boolean = false,
    val dailyLimitMinutes: Int = 0, // 0 = no limit
    val lockedTimeSlots: List<TimeRange> = emptyList(),
    val temporaryBypassUntil: Long = 0L // timestamp in ms, 0 means no bypass active
) {
    /**
     * Checks if the app configuration has an active bypass.
     */
    fun isBypassed(currentTimeMs: Long = System.currentTimeMillis()): Boolean {
        return temporaryBypassUntil > currentTimeMs
    }

    /**
     * Checks if the app is scheduled to be locked at the current hour and minute.
     */
    fun isScheduledLocked(hour: Int, minute: Int): Boolean {
        if (!isLocked) return false
        return lockedTimeSlots.any { it.contains(hour, minute) }
    }
}
