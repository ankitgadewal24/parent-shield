package com.parentingcontrol.ui.parent;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000>\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0005\u001a&\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00010\u0007H\u0007\u001a}\u0010\b\u001a\u00020\u00012\u0018\u0010\t\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00050\u000b0\n2\u0006\u0010\f\u001a\u00020\r2\u0012\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\u00010\u000f2!\u0010\u0010\u001a\u001d\u0012\u0013\u0012\u00110\u0011\u00a2\u0006\f\b\u0012\u0012\b\b\u0013\u0012\u0004\b\b(\u0014\u0012\u0004\u0012\u00020\u00010\u000f2\f\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\u00010\u00072\f\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00010\u0007H\u0007\u00a8\u0006\u0017"}, d2 = {"AppRow", "", "appInfo", "Lcom/parentingcontrol/data/repository/AppInfo;", "config", "Lcom/parentingcontrol/data/model/AppLockConfig;", "onClick", "Lkotlin/Function0;", "ParentDashboardScreen", "installedAppsWithConfigs", "", "Lkotlin/Pair;", "isServiceActive", "", "onServiceToggle", "Lkotlin/Function1;", "onAppSelected", "", "Lkotlin/ParameterName;", "name", "packageName", "onChangePinRequested", "onBackClicked", "app_debug"})
public final class ParentDashboardScreenKt {
    
    @androidx.compose.runtime.Composable()
    public static final void ParentDashboardScreen(@org.jetbrains.annotations.NotNull()
    java.util.List<kotlin.Pair<com.parentingcontrol.data.repository.AppInfo, com.parentingcontrol.data.model.AppLockConfig>> installedAppsWithConfigs, boolean isServiceActive, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super java.lang.Boolean, kotlin.Unit> onServiceToggle, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super java.lang.String, kotlin.Unit> onAppSelected, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onChangePinRequested, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onBackClicked) {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void AppRow(@org.jetbrains.annotations.NotNull()
    com.parentingcontrol.data.repository.AppInfo appInfo, @org.jetbrains.annotations.NotNull()
    com.parentingcontrol.data.model.AppLockConfig config, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onClick) {
    }
}