package com.parentingcontrol.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "parent_settings")
data class ParentSetting(
    @PrimaryKey val key: String,
    val value: String
) {
    companion object {
        const val KEY_PARENT_PIN = "parent_pin"
        const val KEY_SERVICE_ACTIVE = "service_active"
    }
}
