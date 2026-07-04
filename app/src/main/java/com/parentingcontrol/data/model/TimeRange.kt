package com.parentingcontrol.data.model

data class TimeRange(
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int
) {
    /**
     * Checks if the given hour and minute falls within this time range.
     * Handles ranges that cross midnight (e.g., 22:00 to 06:00).
     */
    fun contains(hour: Int, minute: Int): Boolean {
        val currentMinutes = hour * 60 + minute
        val startMinutes = startHour * 60 + startMinute
        val endMinutes = endHour * 60 + endMinute

        return if (startMinutes <= endMinutes) {
            currentMinutes in startMinutes..endMinutes
        } else {
            // Crosses midnight
            currentMinutes >= startMinutes || currentMinutes <= endMinutes
        }
    }

    val formattedString: String
        get() = String.format("%02d:%02d - %02d:%02d", startHour, startMinute, endHour, endMinute)
}
