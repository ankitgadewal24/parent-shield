package com.parentingcontrol.data.repository;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u000b\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\fH\u0086@\u00a2\u0006\u0002\u0010\u000eJ\u0012\u0010\u000f\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\r0\f0\u0010J \u0010\u0011\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u00020\r0\u00120\fH\u0086@\u00a2\u0006\u0002\u0010\u000eJ\f\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00130\fJ\u0018\u0010\u0015\u001a\u0004\u0018\u00010\r2\u0006\u0010\u0016\u001a\u00020\u0017H\u0086@\u00a2\u0006\u0002\u0010\u0018J\u0010\u0010\u0019\u001a\u00020\u00172\u0006\u0010\u001a\u001a\u00020\u0017H\u0002J\f\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u001c0\u0010J\u000e\u0010\u001d\u001a\u00020\u001cH\u0086@\u00a2\u0006\u0002\u0010\u000eJ\u0016\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020\rH\u0086@\u00a2\u0006\u0002\u0010!J\u0016\u0010\"\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020\rH\u0086@\u00a2\u0006\u0002\u0010!J\u0016\u0010#\u001a\u00020\u001f2\u0006\u0010$\u001a\u00020\u001cH\u0086@\u00a2\u0006\u0002\u0010%J\u0016\u0010&\u001a\u00020\u001f2\u0006\u0010\'\u001a\u00020\u0017H\u0086@\u00a2\u0006\u0002\u0010\u0018J\u0016\u0010(\u001a\u00020\u001c2\u0006\u0010)\u001a\u00020\u0017H\u0086@\u00a2\u0006\u0002\u0010\u0018R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006*"}, d2 = {"Lcom/parentingcontrol/data/repository/AppRepository;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "appLockConfigDao", "Lcom/parentingcontrol/data/dao/AppLockConfigDao;", "db", "Lcom/parentingcontrol/data/database/AppDatabase;", "parentSettingDao", "Lcom/parentingcontrol/data/dao/ParentSettingDao;", "getActiveLockedConfigs", "", "Lcom/parentingcontrol/data/model/AppLockConfig;", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getAllLockConfigsFlow", "Lkotlinx/coroutines/flow/Flow;", "getInstalledAppsWithConfigs", "Lkotlin/Pair;", "Lcom/parentingcontrol/data/repository/AppInfo;", "getInstalledLauncherApps", "getLockConfig", "packageName", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "hashPin", "pin", "isMonitorServiceActiveFlow", "", "isPinSet", "removeLockConfig", "", "config", "(Lcom/parentingcontrol/data/model/AppLockConfig;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "saveLockConfig", "setMonitorServiceActive", "active", "(ZLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "setPin", "newPin", "verifyPin", "enteredPin", "app_debug"})
public final class AppRepository {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    @org.jetbrains.annotations.NotNull()
    private final com.parentingcontrol.data.database.AppDatabase db = null;
    @org.jetbrains.annotations.NotNull()
    private final com.parentingcontrol.data.dao.AppLockConfigDao appLockConfigDao = null;
    @org.jetbrains.annotations.NotNull()
    private final com.parentingcontrol.data.dao.ParentSettingDao parentSettingDao = null;
    
    public AppRepository(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    /**
     * Checks if parent PIN has been configured.
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object isPinSet(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Boolean> $completion) {
        return null;
    }
    
    /**
     * Hashes the raw PIN string using SHA-256.
     */
    private final java.lang.String hashPin(java.lang.String pin) {
        return null;
    }
    
    /**
     * Verifies the entered PIN matches the saved PIN hash.
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object verifyPin(@org.jetbrains.annotations.NotNull()
    java.lang.String enteredPin, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Boolean> $completion) {
        return null;
    }
    
    /**
     * Hashes and saves the new parent PIN.
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object setPin(@org.jetbrains.annotations.NotNull()
    java.lang.String newPin, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.Flow<java.lang.Boolean> isMonitorServiceActiveFlow() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object setMonitorServiceActive(boolean active, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.parentingcontrol.data.model.AppLockConfig>> getAllLockConfigsFlow() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getLockConfig(@org.jetbrains.annotations.NotNull()
    java.lang.String packageName, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.parentingcontrol.data.model.AppLockConfig> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object saveLockConfig(@org.jetbrains.annotations.NotNull()
    com.parentingcontrol.data.model.AppLockConfig config, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object removeLockConfig(@org.jetbrains.annotations.NotNull()
    com.parentingcontrol.data.model.AppLockConfig config, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getActiveLockedConfigs(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.parentingcontrol.data.model.AppLockConfig>> $completion) {
        return null;
    }
    
    /**
     * Retrieves all launcher apps currently installed on the device.
     * Excludes this app's package to prevent parents locking themselves out.
     */
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.parentingcontrol.data.repository.AppInfo> getInstalledLauncherApps() {
        return null;
    }
    
    /**
     * Conveniently maps installed launcher apps to their database configs or returns defaults.
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getInstalledAppsWithConfigs(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<kotlin.Pair<com.parentingcontrol.data.repository.AppInfo, com.parentingcontrol.data.model.AppLockConfig>>> $completion) {
        return null;
    }
}