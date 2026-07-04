package com.parentingcontrol

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.HourglassDisabled
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parentingcontrol.data.model.AppLockConfig
import com.parentingcontrol.data.repository.AppRepository
import com.parentingcontrol.ui.common.GlassCard
import com.parentingcontrol.ui.common.GradientButton
import com.parentingcontrol.ui.common.PinPad
import com.parentingcontrol.ui.theme.AlertRed
import com.parentingcontrol.ui.theme.CardBg
import com.parentingcontrol.ui.theme.DarkBg
import com.parentingcontrol.ui.theme.GlassBorder
import com.parentingcontrol.ui.theme.ParentingControlTheme
import com.parentingcontrol.ui.theme.PrimaryPurple
import com.parentingcontrol.ui.theme.SecondaryMint
import com.parentingcontrol.ui.theme.TextPrimary
import com.parentingcontrol.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class LockActivity : ComponentActivity() {

    private lateinit var repository: AppRepository
    private var targetPackageName: String = ""
    private var targetAppName: String = ""
    private var lockReason: String = "schedule"
    private var limitMinutes: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = AppRepository(this)

        // Read extras
        targetPackageName = intent.getStringExtra("EXTRA_PACKAGE_NAME") ?: ""
        targetAppName = intent.getStringExtra("EXTRA_APP_NAME") ?: "App"
        lockReason = intent.getStringExtra("EXTRA_LOCK_REASON") ?: "schedule"
        limitMinutes = intent.getIntExtra("EXTRA_LIMIT_MINUTES", 0)

        // Security options: Do not display contents in overview, prevent screen capturing
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            ParentingControlTheme {
                val coroutineScope = rememberCoroutineScope()
                var currentLockState by remember { mutableStateOf("lock_screen") } // lock_screen, verify_pin, bypass_options
                var isPinError by remember { mutableStateOf(false) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    when (currentLockState) {
                        "lock_screen" -> {
                            LockUI(
                                appName = targetAppName,
                                reason = lockReason,
                                limitMinutes = limitMinutes,
                                onBypassRequested = {
                                    isPinError = false
                                    currentLockState = "verify_pin"
                                },
                                onGoHomeRequested = {
                                    goHome()
                                }
                            )
                        }
                        "verify_pin" -> {
                            PinPad(
                                title = "Parent Gate",
                                subtitle = "Enter parent PIN to unlock app temporarily",
                                isError = isPinError,
                                onPinEntered = { pin ->
                                    coroutineScope.launch {
                                        if (repository.verifyPin(pin)) {
                                            isPinError = false
                                            currentLockState = "bypass_options"
                                        } else {
                                            isPinError = true
                                        }
                                    }
                                }
                            )
                        }
                        "bypass_options" -> {
                            BypassOptionsUI(
                                appName = targetAppName,
                                onSelectBypass = { durationMinutes ->
                                    coroutineScope.launch(Dispatchers.IO) {
                                        applyBypass(durationMinutes)
                                    }
                                },
                                onCancel = {
                                    currentLockState = "lock_screen"
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onBackPressed() {
        // Instead of closing the lock screen and showing the app, redirect to launcher home
        goHome()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Update the targeted app details when service re-triggers while we're alive
        setIntent(intent)
        targetPackageName = intent.getStringExtra("EXTRA_PACKAGE_NAME") ?: targetPackageName
        targetAppName = intent.getStringExtra("EXTRA_APP_NAME") ?: targetAppName
        lockReason = intent.getStringExtra("EXTRA_LOCK_REASON") ?: lockReason
        limitMinutes = intent.getIntExtra("EXTRA_LIMIT_MINUTES", limitMinutes)
    }

    private fun goHome() {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        // DO NOT call finish() — keep LockActivity alive so it can be reordered to front
    }

    private suspend fun applyBypass(minutes: Int) {
        val now = System.currentTimeMillis()
        val bypassUntil = if (minutes == -1) {
            // Rest of today (until 23:59:59)
            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
            calendar.timeInMillis
        } else {
            now + (minutes * 60 * 1000L)
        }

        val config = repository.getLockConfig(targetPackageName)
        if (config != null) {
            repository.saveLockConfig(config.copy(temporaryBypassUntil = bypassUntil))
        } else {
            repository.saveLockConfig(
                AppLockConfig(
                    packageName = targetPackageName,
                    appName = targetAppName,
                    isLocked = true,
                    temporaryBypassUntil = bypassUntil
                )
            )
        }

        withContext(Dispatchers.Main) {
            finish()
        }
    }
}

@Composable
fun LockUI(
    appName: String,
    reason: String,
    limitMinutes: Int,
    onBypassRequested: () -> Unit,
    onGoHomeRequested: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(AlertRed.copy(alpha = 0.2f))
                .border(2.dp, AlertRed, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "App Locked Icon",
                tint = AlertRed,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "$appName is Locked",
            style = MaterialTheme.typography.titleLarge,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        val detailMsg = if (reason == "limit") {
            "You have reached the daily screen time limit of $limitMinutes minutes allowed for this app today."
        } else {
            "This app is blocked during this time slot according to schedules set by your parents."
        }

        Text(
            text = detailMsg,
            fontSize = 14.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Actions
        GradientButton(
            text = "Close App & Go Home",
            onClick = onGoHomeRequested
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = onBypassRequested
        ) {
            Icon(
                imageVector = Icons.Default.LockOpen,
                contentDescription = "Open lock",
                tint = PrimaryPurple,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Parent Bypass", color = PrimaryPurple, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BypassOptionsUI(
    appName: String,
    onSelectBypass: (minutes: Int) -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.LockOpen,
            contentDescription = "Lock bypass options",
            tint = SecondaryMint,
            modifier = Modifier.size(48.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Temporary Bypass",
            style = MaterialTheme.typography.titleLarge,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Select how long to temporarily unlock $appName.",
            fontSize = 13.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { onSelectBypass(15) },
                colors = ButtonDefaults.buttonColors(containerColor = CardBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Unlock for 15 Minutes", color = TextPrimary, fontSize = 14.sp)
            }

            Button(
                onClick = { onSelectBypass(60) },
                colors = ButtonDefaults.buttonColors(containerColor = CardBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Unlock for 1 Hour", color = TextPrimary, fontSize = 14.sp)
            }

            Button(
                onClick = { onSelectBypass(-1) }, // -1 indicates remainder of the day
                colors = ButtonDefaults.buttonColors(containerColor = CardBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Unlock for Rest of Today", color = TextPrimary, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        TextButton(
            onClick = onCancel
        ) {
            Text("Cancel", color = AlertRed, fontWeight = FontWeight.Bold)
        }
    }
}
