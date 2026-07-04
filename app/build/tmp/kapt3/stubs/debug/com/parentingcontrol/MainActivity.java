package com.parentingcontrol;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0010\b\n\u0002\b\u0007\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001dH\u0002J\u0012\u0010\u001e\u001a\u00020\u001b2\b\u0010\u001f\u001a\u0004\u0018\u00010 H\u0014J\u000e\u0010!\u001a\u00020\u001bH\u0082@\u00a2\u0006\u0002\u0010\"RO\u0010\b\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u00050\u00042\u0018\u0010\u0003\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u00050\u00048B@BX\u0082\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\r\u0010\u000e\u001a\u0004\b\t\u0010\n\"\u0004\b\u000b\u0010\fR\u000e\u0010\u000f\u001a\u00020\u0010X\u0082.\u00a2\u0006\u0002\n\u0000RC\u0010\u0014\u001a\u000e\u0012\u0004\u0012\u00020\u0012\u0012\u0004\u0012\u00020\u00130\u00112\u0012\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0012\u0012\u0004\u0012\u00020\u00130\u00118B@BX\u0082\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u0019\u0010\u000e\u001a\u0004\b\u0015\u0010\u0016\"\u0004\b\u0017\u0010\u0018\u00a8\u0006#"}, d2 = {"Lcom/parentingcontrol/MainActivity;", "Landroidx/activity/ComponentActivity;", "()V", "<set-?>", "", "Lkotlin/Pair;", "Lcom/parentingcontrol/data/repository/AppInfo;", "Lcom/parentingcontrol/data/model/AppLockConfig;", "installedAppsWithConfigs", "getInstalledAppsWithConfigs", "()Ljava/util/List;", "setInstalledAppsWithConfigs", "(Ljava/util/List;)V", "installedAppsWithConfigs$delegate", "Landroidx/compose/runtime/MutableState;", "repository", "Lcom/parentingcontrol/data/repository/AppRepository;", "", "", "", "todayUsageMap", "getTodayUsageMap", "()Ljava/util/Map;", "setTodayUsageMap", "(Ljava/util/Map;)V", "todayUsageMap$delegate", "controlMonitorService", "", "start", "", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "refreshAppsList", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public final class MainActivity extends androidx.activity.ComponentActivity {
    private com.parentingcontrol.data.repository.AppRepository repository;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState installedAppsWithConfigs$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState todayUsageMap$delegate = null;
    
    public MainActivity() {
        super();
    }
    
    private final java.util.List<kotlin.Pair<com.parentingcontrol.data.repository.AppInfo, com.parentingcontrol.data.model.AppLockConfig>> getInstalledAppsWithConfigs() {
        return null;
    }
    
    private final void setInstalledAppsWithConfigs(java.util.List<kotlin.Pair<com.parentingcontrol.data.repository.AppInfo, com.parentingcontrol.data.model.AppLockConfig>> p0) {
    }
    
    private final java.util.Map<java.lang.String, java.lang.Integer> getTodayUsageMap() {
        return null;
    }
    
    private final void setTodayUsageMap(java.util.Map<java.lang.String, java.lang.Integer> p0) {
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void controlMonitorService(boolean start) {
    }
    
    private final java.lang.Object refreshAppsList(kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
}