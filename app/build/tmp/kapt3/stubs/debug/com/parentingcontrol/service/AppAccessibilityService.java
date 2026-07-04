package com.parentingcontrol.service;

/**
 * Accessibility Service that reliably detects foreground app changes on all OEM variants.
 * TYPE_WINDOW_STATE_CHANGED is event-driven (no polling delay) and works on:
 *  - Motorola Edge (Hello UI / near-stock Android)
 *  - OnePlus (OxygenOS/ColorOS)
 *  - Xiaomi/Redmi (MIUI)
 *
 * This pairs with LockOverlayManager which draws the lock UI via WindowManager,
 * bypassing Android 12+ background Activity launch restrictions.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u0000 \u001e2\u00020\u0001:\u0001\u001eB\u0005\u00a2\u0006\u0002\u0010\u0002J\u0016\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0004H\u0082@\u00a2\u0006\u0002\u0010\u0010J\u0016\u0010\u0011\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0004H\u0082@\u00a2\u0006\u0002\u0010\u0010J\u0010\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u000f\u001a\u00020\u0004H\u0002J\u0010\u0010\u0014\u001a\u00020\u00062\u0006\u0010\u0015\u001a\u00020\u0004H\u0002J\u0010\u0010\u0016\u001a\u00020\u00062\u0006\u0010\u000f\u001a\u00020\u0004H\u0002J\u0010\u0010\u0017\u001a\u00020\u00062\u0006\u0010\u000f\u001a\u00020\u0004H\u0002J\u0010\u0010\u0018\u001a\u00020\u000e2\u0006\u0010\u0019\u001a\u00020\u001aH\u0016J\b\u0010\u001b\u001a\u00020\u000eH\u0016J\b\u0010\u001c\u001a\u00020\u000eH\u0016J\b\u0010\u001d\u001a\u00020\u000eH\u0014R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001f"}, d2 = {"Lcom/parentingcontrol/service/AppAccessibilityService;", "Landroid/accessibilityservice/AccessibilityService;", "()V", "currentForegroundPackage", "", "isMonitorActive", "", "lockOverlayManager", "Lcom/parentingcontrol/overlay/LockOverlayManager;", "repository", "Lcom/parentingcontrol/data/repository/AppRepository;", "scope", "Lkotlinx/coroutines/CoroutineScope;", "checkAndHandleLock", "", "packageName", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "checkDailyLimitOnly", "getTodayUsageMinutes", "", "isImeOrDialog", "className", "isLauncher", "isSystemOrSelf", "onAccessibilityEvent", "event", "Landroid/view/accessibility/AccessibilityEvent;", "onDestroy", "onInterrupt", "onServiceConnected", "Companion", "app_debug"})
public final class AppAccessibilityService extends android.accessibilityservice.AccessibilityService {
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.CoroutineScope scope = null;
    private com.parentingcontrol.data.repository.AppRepository repository;
    private com.parentingcontrol.overlay.LockOverlayManager lockOverlayManager;
    @kotlin.jvm.Volatile()
    private volatile boolean isMonitorActive = false;
    @kotlin.jvm.Volatile()
    @org.jetbrains.annotations.NotNull()
    private volatile java.lang.String currentForegroundPackage = "";
    @org.jetbrains.annotations.NotNull()
    public static final com.parentingcontrol.service.AppAccessibilityService.Companion Companion = null;
    
    public AppAccessibilityService() {
        super();
    }
    
    @java.lang.Override()
    protected void onServiceConnected() {
    }
    
    @java.lang.Override()
    public void onAccessibilityEvent(@org.jetbrains.annotations.NotNull()
    android.view.accessibility.AccessibilityEvent event) {
    }
    
    @java.lang.Override()
    public void onInterrupt() {
    }
    
    @java.lang.Override()
    public void onDestroy() {
    }
    
    private final java.lang.Object checkAndHandleLock(java.lang.String packageName, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * Only checks daily limit — called periodically for the current foreground app
     */
    private final java.lang.Object checkDailyLimitOnly(java.lang.String packageName, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final boolean isSystemOrSelf(java.lang.String packageName) {
        return false;
    }
    
    private final boolean isLauncher(java.lang.String packageName) {
        return false;
    }
    
    private final boolean isImeOrDialog(java.lang.String className) {
        return false;
    }
    
    private final int getTodayUsageMinutes(java.lang.String packageName) {
        return 0;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006\u00a8\u0006\u0007"}, d2 = {"Lcom/parentingcontrol/service/AppAccessibilityService$Companion;", "", "()V", "isEnabled", "", "context", "Landroid/content/Context;", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        /**
         * Checks whether the ParentShield accessibility service is enabled in system settings.
         */
        public final boolean isEnabled(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
            return false;
        }
    }
}