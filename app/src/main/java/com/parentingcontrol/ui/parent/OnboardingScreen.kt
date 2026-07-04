package com.parentingcontrol.ui.parent

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import com.parentingcontrol.service.AppAccessibilityService
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.parentingcontrol.ui.common.GlassCard
import com.parentingcontrol.ui.common.GradientButton
import com.parentingcontrol.ui.common.PermissionItem
import com.parentingcontrol.ui.common.PinPad
import com.parentingcontrol.ui.common.ScreenHeader
import com.parentingcontrol.ui.theme.DarkBg
import com.parentingcontrol.ui.theme.TextPrimary
import com.parentingcontrol.ui.theme.TextSecondary

@Composable
fun OnboardingScreen(
    onComplete: (pin: String) -> Unit
) {
    val context = LocalContext.current
    var step by remember { mutableStateOf(1) } // 1: Set PIN, 2: Confirm PIN, 3: Permissions
    var firstPin by remember { mutableStateOf("") }
    var isPinError by remember { mutableStateOf(false) }

    // Permission States
    var hasUsageStats by remember { mutableStateOf(hasUsageStatsPermission(context)) }
    var hasOverlay by remember { mutableStateOf(hasOverlayPermission(context)) }
    var hasNotification by remember { mutableStateOf(hasNotificationPermission(context)) }
    var hasBatteryOptimization by remember { mutableStateOf(isBatteryOptimizationIgnored(context)) }
    var hasAccessibility by remember { mutableStateOf(AppAccessibilityService.isEnabled(context)) }
    val isMiui = remember { Build.MANUFACTURER.equals("Xiaomi", ignoreCase = true) }

    // Observe lifecycle events to refresh permission states when returning from settings
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                    hasUsageStats = hasUsageStatsPermission(context)
                    hasOverlay = hasOverlayPermission(context)
                    hasNotification = hasNotificationPermission(context)
                    hasBatteryOptimization = isBatteryOptimizationIgnored(context)
                    hasAccessibility = AppAccessibilityService.isEnabled(context)
                }      }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Permission Launchers
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotification = isGranted
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        if (step == 1) {
            PinPad(
                title = "Set Parent PIN",
                subtitle = "This PIN will protect parent configurations",
                isError = isPinError,
                onPinEntered = { pin ->
                    firstPin = pin
                    step = 2
                }
            )
        } else if (step == 2) {
            PinPad(
                title = "Confirm Parent PIN",
                subtitle = "Please re-type your parent PIN",
                isError = isPinError,
                onPinEntered = { pin ->
                    if (pin == firstPin) {
                        step = 3
                    } else {
                        isPinError = true
                        // Briefly show error state
                        step = 1
                    }
                }
            )
        } else if (step == 3) {
            ScreenHeader(
                title = "Grant Permissions",
                subtitle = "ParentShield needs these permissions to monitor app limits and lock screens."
            )

            Spacer(modifier = Modifier.height(32.dp))

            // 1. Usage Stats Permission
            PermissionItem(
                title = "Usage Access",
                description = "Required to detect which app is running in the foreground and count screen time.",
                isGranted = hasUsageStats,
                onGrantClick = {
                    val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    // Fallback if package Uri doesn't work for usage stats on some devices
                    runCatching { context.startActivity(intent) }
                        .onFailure {
                            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Overlay Permission
            PermissionItem(
                title = "Draw Over Other Apps",
                description = "Required to lock screens and block access when usage limits are exceeded.",
                isGranted = hasOverlay,
                onGrantClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        runCatching { context.startActivity(intent) }
                            .onFailure {
                                context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                            }
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Notification Permission (Android 13+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                PermissionItem(
                    title = "Post Notifications",
                    description = "Required to keep the background monitor service running reliably in the background.",
                    isGranted = hasNotification,
                    onGrantClick = {
                        notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 4. Battery Optimization - Critical for OnePlus/OEM devices
            PermissionItem(
                title = "Ignore Battery Optimization",
                description = "Required to keep monitoring active. OnePlus & other OEMs kill background services without this.",
                isGranted = hasBatteryOptimization,
                onGrantClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        runCatching {
                            val intent = Intent(
                                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(intent)
                        }.onFailure {
                            // Fallback: open general battery optimization settings
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                            }
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Accessibility Service - critical for OnePlus/MIUI foreground detection
            PermissionItem(
                title = "Accessibility Service",
                description = "Essential for reliable app detection on OnePlus, Xiaomi & Motorola. Tap Grant → find 'ParentShield Monitor' → enable it.",
                isGranted = hasAccessibility,
                onGrantClick = {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    }
                }
            )

            // 6. MIUI-specific: AutoStart (Xiaomi/Redmi only)
            if (isMiui) {
                Spacer(modifier = Modifier.height(16.dp))
                PermissionItem(
                    title = "AutoStart (Xiaomi/Redmi)",
                    description = "MIUI kills apps that don't have AutoStart enabled. Settings → Apps → Manage Apps → ParentShield → AutoStart → ON.",
                    isGranted = false, // Cannot reliably check via API, always show as reminder
                    onGrantClick = {
                        // Try MIUI AutoStart settings directly
                        runCatching {
                            val intent = Intent().apply {
                                component = android.content.ComponentName(
                                    "com.miui.securitycenter",
                                    "com.miui.permcenter.autostart.AutoStartManagementActivity"
                                )
                            }
                            context.startActivity(intent)
                        }.onFailure {
                            // Fallback: open app info so user can find it
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                )
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
                PermissionItem(
                    title = "Background Popup (Xiaomi/Redmi)",
                    description = "Required for the lock overlay to appear. App Info → Other Permissions → 'Display pop-up windows while running in the background' → Allow.",
                    isGranted = false, // Cannot check via standard API
                    onGrantClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                            )
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(32.dp))

            // Complete button — require core permissions + accessibility
            // MIUI cards are advisory (shown as reminders, not blocking)
            val allGranted = hasUsageStats && hasOverlay && hasBatteryOptimization &&
                hasAccessibility &&
                (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || hasNotification)

            GradientButton(
                text = "Activate Protection",
                enabled = allGranted,
                onClick = {
                    onComplete(firstPin)
                }
            )
            
            if (!allGranted) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Please grant all permissions to continue",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// Permission checking helpers

private fun hasUsageStatsPermission(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        appOps.unsafeCheckOpNoThrow(
            android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
    } else {
        appOps.checkOpNoThrow(
            android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
    }
    return mode == android.app.AppOpsManager.MODE_ALLOWED
}

private fun hasOverlayPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        Settings.canDrawOverlays(context)
    } else {
        true
    }
}

private fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.POST_NOTIFICATIONS
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

private fun isBatteryOptimizationIgnored(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        pm.isIgnoringBatteryOptimizations(context.packageName)
    } else {
        true
    }
}
