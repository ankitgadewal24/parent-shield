package com.parentingcontrol.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.parentingcontrol.data.model.ParentSetting
import kotlinx.coroutines.flow.Flow

@Dao
interface ParentSettingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSetting(setting: ParentSetting)

    @Query("SELECT value FROM parent_settings WHERE `key` = :key")
    suspend fun getSettingValue(key: String): String?

    @Query("SELECT value FROM parent_settings WHERE `key` = :key")
    fun getSettingValueFlow(key: String): Flow<String?>
}
