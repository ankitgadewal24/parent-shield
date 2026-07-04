package com.parentingcontrol.overlay

import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HourglassDisabled
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.parentingcontrol.data.repository.AppRepository
import com.parentingcontrol.ui.common.PinPad
import com.parentingcontrol.ui.theme.AlertRed
import com.parentingcontrol.ui.theme.CardBg
import com.parentingcontrol.ui.theme.DarkBg
import com.parentingcontrol.ui.theme.GlassBorder
import com.parentingcontrol.ui.theme.ParentingControlTheme
import com.parentingcontrol.ui.theme.TextPrimary
import com.parentingcontrol.ui.theme.TextSecondary
import androidx.compose.ui.platform.ComposeView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

/**
 * Manages a full-screen WindowManager overlay that replaces the LockActivity.
 * Using TYPE_APPLICATION_OVERLAY drawn directly from a Service bypasses
 * Android 12+ background Activity launch restrictions enforced by OxygenOS/MIUI/MotoBE.
 */
class LockOverlayManager(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val repository = AppRepository(context)

    private var overlayView: ComposeView? = null
    private var lifecycleOwner: ServiceLifecycleOwner? = null

    @Volatile
    private var currentLockedPackage: String = ""

    fun isShowing(): Boolean = overlayView != null
    fun lockedPackage(): String = currentLockedPackage

    /**
     * Shows the lock overlay. Safe to call from any thread.
     * Must only actually add the view on the main thread.
     */
    fun showLock(packageName: String, appName: String, reason: String, limitMinutes: Int) {
        // Already showing for this exact package — skip
        if (overlayView != null && currentLockedPackage == packageName) return

        // If showing for a different package, hide first
        if (overlayView != null) hideLock()

        currentLockedPackage = packageName

        val lo = ServiceLifecycleOwner()
        lo.onCreate()
        lo.onResume()
        lifecycleOwner = lo

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_SYSTEM_ALERT,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.OPAQUE
        )

        val view = ComposeView(context).apply {
            this.setViewTreeLifecycleOwner(lo)
            this.setViewTreeViewModelStoreOwner(lo)
            this.setViewTreeSavedStateRegistryOwner(lo)
            setContent {
                ParentingControlTheme {
                    LockOverlayContent(
                        appName = appName,
                        reason = reason,
                        limitMinutes = limitMinutes,
                        packageName = packageName,
                        repository = repository,
                        onGoHome = {
                            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                                addCategory(Intent.CATEGORY_HOME)
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            context.startActivity(homeIntent)
                            // Do NOT call hideLock here — AccessibilityService will hide it
                            // when it detects the launcher as the new foreground
                        },
                        onUnlocked = {
                            hideLock()
                        }
                    )
                }
            }
        }

        overlayView = view

        try {
            windowManager.addView(view, params)
            android.util.Log.d("ParentShield", "Overlay shown for $packageName ($reason)")
        } catch (e: Exception) {
            android.util.Log.e("ParentShield", "Failed to add overlay: ${e.message}")
            overlayView = null
            lifecycleOwner?.onDestroy()
            lifecycleOwner = null
            currentLockedPackage = ""
        }
    }

    /**
     * Hides and destroys the lock overlay. Safe to call even if not showing.
     */
    fun hideLock() {
        val view = overlayView ?: return
        try {
            windowManager.removeView(view)
        } catch (e: Exception) {
            android.util.Log.e("ParentShield", "Failed to remove overlay: ${e.message}")
        }
        overlayView = null
        lifecycleOwner?.onDestroy()
        lifecycleOwner = null
        currentLockedPackage = ""
        android.util.Log.d("ParentShield", "Overlay hidden")
    }
}

// ─────────────────────────────────────────────────
// Overlay Compose UI
// ─────────────────────────────────────────────────

@Composable
private fun LockOverlayContent(
    appName: String,
    reason: String,
    limitMinutes: Int,
    packageName: String,
    repository: AppRepository,
    onGoHome: () -> Unit,
    onUnlocked: () -> Unit
) {
    var state by remember { mutableStateOf("locked") } // locked | pin_entry | bypass
    var isPinError by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentAlignment = Alignment.Center
    ) {
        when (state) {

            "locked" -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp)
                ) {
                    // Icon
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(AlertRed.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (reason == "limit") Icons.Default.HourglassDisabled else Icons.Default.Lock,
                            contentDescription = null,
                            tint = AlertRed,
                            modifier = Modifier.size(46.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = appName,
                        color = TextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (reason == "limit")
                            "Daily limit of $limitMinutes minutes has been reached"
                        else
                            "This app is blocked during this time period",
                        color = TextSecondary,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(52.dp))

                    Button(
                        onClick = onGoHome,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CardBg)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Go to Home Screen", color = TextPrimary, fontSize = 15.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { state = "pin_entry"; isPinError = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LockOpen,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Parent Unlock", color = TextSecondary, fontSize = 15.sp)
                    }
                }
            }

            "pin_entry" -> {
                PinPad(
                    title = "Parent Gate",
                    subtitle = "Enter PIN to temporarily unlock",
                    isError = isPinError,
                    onPinEntered = { pin ->
                        coroutineScope.launch {
                            val verified = repository.verifyPin(pin)
                            if (verified) {
                                isPinError = false
                                state = "bypass"
                            } else {
                                isPinError = true
                            }
                        }
                    }
                )
            }

            "bypass" -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp)
                ) {
                    Text(
                        text = "Unlock duration for",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                    Text(
                        text = appName,
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    listOf(
                        "15 minutes" to 15,
                        "30 minutes" to 30,
                        "1 hour" to 60,
                        "Rest of today" to -1
                    ).forEach { (label, minutes) ->
                        Button(
                            onClick = {
                                coroutineScope.launch(Dispatchers.IO) {
                                    val now = System.currentTimeMillis()
                                    val bypassUntil = if (minutes == -1) {
                                        Calendar.getInstance().apply {
                                            set(Calendar.HOUR_OF_DAY, 23)
                                            set(Calendar.MINUTE, 59)
                                            set(Calendar.SECOND, 59)
                                            set(Calendar.MILLISECOND, 999)
                                        }.timeInMillis
                                    } else {
                                        now + (minutes * 60_000L)
                                    }
                                    val config = repository.getLockConfig(packageName)
                                    if (config != null) {
                                        repository.saveLockConfig(
                                            config.copy(temporaryBypassUntil = bypassUntil)
                                        )
                                    }
                                    withContext(Dispatchers.Main) { onUnlocked() }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CardBg)
                        ) {
                            Text(label, color = TextPrimary, fontSize = 15.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(onClick = { state = "locked" }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            }
        }
    }
}
