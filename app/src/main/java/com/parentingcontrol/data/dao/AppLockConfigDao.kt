package com.parentingcontrol.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.parentingcontrol.data.model.AppLockConfig
import kotlinx.coroutines.flow.Flow

@Dao
interface AppLockConfigDao {
    @Query("SELECT * FROM app_lock_configs")
    fun getAllConfigsFlow(): Flow<List<AppLockConfig>>

    @Query("SELECT * FROM app_lock_configs")
    suspend fun getAllConfigs(): List<AppLockConfig>

    @Query("SELECT * FROM app_lock_configs WHERE packageName = :packageName LIMIT 1")
    suspend fun getConfig(packageName: String): AppLockConfig?

    @Query("SELECT * FROM app_lock_configs WHERE packageName = :packageName LIMIT 1")
    fun getConfigFlow(packageName: String): Flow<AppLockConfig?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveConfig(config: AppLockConfig)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveConfigs(configs: List<AppLockConfig>)

    @Delete
    suspend fun deleteConfig(config: AppLockConfig)

    @Query("SELECT * FROM app_lock_configs WHERE isLocked = 1")
    suspend fun getLockedConfigs(): List<AppLockConfig>
}
