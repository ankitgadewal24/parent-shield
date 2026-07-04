package com.parentingcontrol.data.dao;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\b\bg\u0018\u00002\u00020\u0001J\u0016\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u00a7@\u00a2\u0006\u0002\u0010\u0006J\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00050\bH\u00a7@\u00a2\u0006\u0002\u0010\tJ\u0014\u0010\n\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00050\b0\u000bH\'J\u0018\u0010\f\u001a\u0004\u0018\u00010\u00052\u0006\u0010\r\u001a\u00020\u000eH\u00a7@\u00a2\u0006\u0002\u0010\u000fJ\u0018\u0010\u0010\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00050\u000b2\u0006\u0010\r\u001a\u00020\u000eH\'J\u0014\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00050\bH\u00a7@\u00a2\u0006\u0002\u0010\tJ\u0016\u0010\u0012\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u00a7@\u00a2\u0006\u0002\u0010\u0006J\u001c\u0010\u0013\u001a\u00020\u00032\f\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00050\bH\u00a7@\u00a2\u0006\u0002\u0010\u0015\u00a8\u0006\u0016"}, d2 = {"Lcom/parentingcontrol/data/dao/AppLockConfigDao;", "", "deleteConfig", "", "config", "Lcom/parentingcontrol/data/model/AppLockConfig;", "(Lcom/parentingcontrol/data/model/AppLockConfig;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getAllConfigs", "", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getAllConfigsFlow", "Lkotlinx/coroutines/flow/Flow;", "getConfig", "packageName", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getConfigFlow", "getLockedConfigs", "saveConfig", "saveConfigs", "configs", "(Ljava/util/List;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
@androidx.room.Dao()
public abstract interface AppLockConfigDao {
    
    @androidx.room.Query(value = "SELECT * FROM app_lock_configs")
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.Flow<java.util.List<com.parentingcontrol.data.model.AppLockConfig>> getAllConfigsFlow();
    
    @androidx.room.Query(value = "SELECT * FROM app_lock_configs")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getAllConfigs(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.parentingcontrol.data.model.AppLockConfig>> $completion);
    
    @androidx.room.Query(value = "SELECT * FROM app_lock_configs WHERE packageName = :packageName LIMIT 1")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getConfig(@org.jetbrains.annotations.NotNull()
    java.lang.String packageName, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.parentingcontrol.data.model.AppLockConfig> $completion);
    
    @androidx.room.Query(value = "SELECT * FROM app_lock_configs WHERE packageName = :packageName LIMIT 1")
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.Flow<com.parentingcontrol.data.model.AppLockConfig> getConfigFlow(@org.jetbrains.annotations.NotNull()
    java.lang.String packageName);
    
    @androidx.room.Insert(onConflict = 1)
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object saveConfig(@org.jetbrains.annotations.NotNull()
    com.parentingcontrol.data.model.AppLockConfig config, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @androidx.room.Insert(onConflict = 1)
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object saveConfigs(@org.jetbrains.annotations.NotNull()
    java.util.List<com.parentingcontrol.data.model.AppLockConfig> configs, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @androidx.room.Delete()
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object deleteConfig(@org.jetbrains.annotations.NotNull()
    com.parentingcontrol.data.model.AppLockConfig config, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @androidx.room.Query(value = "SELECT * FROM app_lock_configs WHERE isLocked = 1")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getLockedConfigs(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.parentingcontrol.data.model.AppLockConfig>> $completion);
}