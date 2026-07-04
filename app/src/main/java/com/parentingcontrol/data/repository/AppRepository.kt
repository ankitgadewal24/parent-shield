package com.parentingcontrol.data.repository

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import com.parentingcontrol.data.database.AppDatabase
import com.parentingcontrol.data.model.AppLockConfig
import com.parentingcontrol.data.model.ParentSetting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

data class AppInfo(
    val packageName: String,
    val appName: String,
    val icon: Drawable?
)

class AppRepository(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val appLockConfigDao = db.appLockConfigDao()
    private val parentSettingDao = db.parentSettingDao()

    // ----------------------------------------------------
    // PIN / Security Methods
    // ----------------------------------------------------

    /**
     * Checks if parent PIN has been configured.
     */
    suspend fun isPinSet(): Boolean {
        val pin = parentSettingDao.getSettingValue(ParentSetting.KEY_PARENT_PIN)
        return !pin.isNullOrEmpty()
    }

    /**
     * Hashes the raw PIN string using SHA-256.
     */
    private fun hashPin(pin: String): String {
        val bytes = pin.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }

    /**
     * Verifies the entered PIN matches the saved PIN hash.
     */
    suspend fun verifyPin(enteredPin: String): Boolean {
        val savedHash = parentSettingDao.getSettingValue(ParentSetting.KEY_PARENT_PIN)
        return savedHash == hashPin(enteredPin)
    }

    /**
     * Hashes and saves the new parent PIN.
     */
    suspend fun setPin(newPin: String) {
        val hash = hashPin(newPin)
        parentSettingDao.saveSetting(ParentSetting(ParentSetting.KEY_PARENT_PIN, hash))
    }

    // ----------------------------------------------------
    // Monitor Service State
    // ----------------------------------------------------

    fun isMonitorServiceActiveFlow(): Flow<Boolean> {
        return parentSettingDao.getSettingValueFlow(ParentSetting.KEY_SERVICE_ACTIVE)
            .map { it == "true" }
    }

    suspend fun setMonitorServiceActive(active: Boolean) {
        parentSettingDao.saveSetting(ParentSetting(ParentSetting.KEY_SERVICE_ACTIVE, active.toString()))
    }

    // ----------------------------------------------------
    // App Lock Configurations
    // ----------------------------------------------------

    fun getAllLockConfigsFlow(): Flow<List<AppLockConfig>> {
        return appLockConfigDao.getAllConfigsFlow()
    }

    suspend fun getLockConfig(packageName: String): AppLockConfig? {
        return appLockConfigDao.getConfig(packageName)
    }

    suspend fun saveLockConfig(config: AppLockConfig) {
        appLockConfigDao.saveConfig(config)
    }

    suspend fun removeLockConfig(config: AppLockConfig) {
        appLockConfigDao.deleteConfig(config)
    }

    suspend fun getActiveLockedConfigs(): List<AppLockConfig> {
        return appLockConfigDao.getLockedConfigs()
    }

    // ----------------------------------------------------
    // Device Installed Apps Retrieval
    // ----------------------------------------------------

    /**
     * Retrieves all launcher apps currently installed on the device.
     * Excludes this app's package to prevent parents locking themselves out.
     */
    fun getInstalledLauncherApps(): List<AppInfo> {
        val pm = context.packageManager
        val mainIntent = android.content.Intent(android.content.Intent.ACTION_MAIN, null).apply {
            addCategory(android.content.Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(mainIntent, 0)
        val ownPackage = context.packageName

        return resolveInfos
            .map { resolveInfo ->
                AppInfo(
                    packageName = resolveInfo.activityInfo.packageName,
                    appName = resolveInfo.loadLabel(pm).toString(),
                    icon = resolveInfo.loadIcon(pm)
                )
            }
            .filter { it.packageName != ownPackage }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase() }
    }

    /**
     * Conveniently maps installed launcher apps to their database configs or returns defaults.
     */
    suspend fun getInstalledAppsWithConfigs(): List<Pair<AppInfo, AppLockConfig>> {
        val installedApps = getInstalledLauncherApps()
        val configs = appLockConfigDao.getAllConfigs().associateBy { it.packageName }

        return installedApps.map { app ->
            val config = configs[app.packageName] ?: AppLockConfig(
                packageName = app.packageName,
                appName = app.appName,
                isLocked = false
            )
            Pair(app, config)
        }
    }
}
