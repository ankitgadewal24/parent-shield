package com.parentingcontrol.overlay;

/**
 * Manages a full-screen WindowManager overlay that replaces the LockActivity.
 * Using TYPE_APPLICATION_OVERLAY drawn directly from a Service bypasses
 * Android 12+ background Activity launch restrictions enforced by OxygenOS/MIUI/MotoBE.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0010\b\n\u0000\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0006\u0010\u000f\u001a\u00020\u0010J\u0006\u0010\u0011\u001a\u00020\u0012J\u0006\u0010\u0013\u001a\u00020\u0006J&\u0010\u0014\u001a\u00020\u00102\u0006\u0010\u0015\u001a\u00020\u00062\u0006\u0010\u0016\u001a\u00020\u00062\u0006\u0010\u0017\u001a\u00020\u00062\u0006\u0010\u0018\u001a\u00020\u0019R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001a"}, d2 = {"Lcom/parentingcontrol/overlay/LockOverlayManager;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "currentLockedPackage", "", "lifecycleOwner", "Lcom/parentingcontrol/overlay/ServiceLifecycleOwner;", "overlayView", "Landroidx/compose/ui/platform/ComposeView;", "repository", "Lcom/parentingcontrol/data/repository/AppRepository;", "windowManager", "Landroid/view/WindowManager;", "hideLock", "", "isShowing", "", "lockedPackage", "showLock", "packageName", "appName", "reason", "limitMinutes", "", "app_debug"})
public final class LockOverlayManager {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    @org.jetbrains.annotations.NotNull()
    private final android.view.WindowManager windowManager = null;
    @org.jetbrains.annotations.NotNull()
    private final com.parentingcontrol.data.repository.AppRepository repository = null;
    @org.jetbrains.annotations.Nullable()
    private androidx.compose.ui.platform.ComposeView overlayView;
    @org.jetbrains.annotations.Nullable()
    private com.parentingcontrol.overlay.ServiceLifecycleOwner lifecycleOwner;
    @kotlin.jvm.Volatile()
    @org.jetbrains.annotations.NotNull()
    private volatile java.lang.String currentLockedPackage = "";
    
    public LockOverlayManager(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    public final boolean isShowing() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String lockedPackage() {
        return null;
    }
    
    /**
     * Shows the lock overlay. Safe to call from any thread.
     * Must only actually add the view on the main thread.
     */
    public final void showLock(@org.jetbrains.annotations.NotNull()
    java.lang.String packageName, @org.jetbrains.annotations.NotNull()
    java.lang.String appName, @org.jetbrains.annotations.NotNull()
    java.lang.String reason, int limitMinutes) {
    }
    
    /**
     * Hides and destroys the lock overlay. Safe to call even if not showing.
     */
    public final void hideLock() {
    }
}