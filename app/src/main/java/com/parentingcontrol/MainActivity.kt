package com.parentingcontrol

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.parentingcontrol.data.model.AppLockConfig
import com.parentingcontrol.data.repository.AppInfo
import com.parentingcontrol.data.repository.AppRepository
import com.parentingcontrol.service.AppMonitorService
import com.parentingcontrol.ui.child.ChildDashboardScreen
import com.parentingcontrol.ui.common.PinPad
import com.parentingcontrol.ui.parent.AppConfigScreen
import com.parentingcontrol.ui.parent.OnboardingScreen
import com.parentingcontrol.ui.parent.ParentDashboardScreen
import com.parentingcontrol.ui.theme.ParentingControlTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

enum class ScreenState {
    ONBOARDING,
    CHILD_DASHBOARD,
    PARENT_PIN_GATE,
    PARENT_DASHBOARD,
    APP_CONFIG,
    CHANGE_PIN_GATE
}

class MainActivity : ComponentActivity() {

    private lateinit var repository: AppRepository
    private var installedAppsWithConfigs by mutableStateOf<List<Pair<AppInfo, AppLockConfig>>>(emptyList())
    private var todayUsageMap by mutableStateOf<Map<String, Int>>(emptyMap())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = AppRepository(this)

        setContent {
            ParentingControlTheme {
                val coroutineScope = rememberCoroutineScope()
                var currentScreen by remember { mutableStateOf(ScreenState.CHILD_DASHBOARD) }
                
                // Active configuration targets
                var selectedPackageForConfig by remember { mutableStateOf("") }
                var selectedAppLockConfig by remember { mutableStateOf<AppLockConfig?>(null) }
                var selectedAppName by remember { mutableStateOf("") }

                // List states from repository
                val dbConfigs by repository.getAllLockConfigsFlow().collectAsState(initial = emptyList())
                val isServiceActive by repository.isMonitorServiceActiveFlow().collectAsState(initial = false)

                var isPinGateError by remember { mutableStateOf(false) }

                // Check onboarding on start
                LaunchedEffect(Unit) {
                    val isPinSet = repository.isPinSet()
                    currentScreen = if (isPinSet) ScreenState.CHILD_DASHBOARD else ScreenState.ONBOARDING
                    
                    if (isPinSet) {
                        val isActive = repository.isMonitorServiceActiveFlow().firstOrNull() ?: false
                        if (isActive) {
                            controlMonitorService(true)
                        }
                    }
                    
                    // Pull installed apps and usage data
                    refreshAppsList()
                }

                // Whenever we view the child dashboard, refresh app list and usage minutes
                LaunchedEffect(currentScreen) {
                    if (currentScreen == ScreenState.CHILD_DASHBOARD || currentScreen == ScreenState.PARENT_DASHBOARD) {
                        refreshAppsList()
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentScreen) {
                            ScreenState.ONBOARDING -> {
                                OnboardingScreen(
                                    onComplete = { newPin ->
                                        coroutineScope.launch(Dispatchers.IO) {
                                            repository.setPin(newPin)
                                            repository.setMonitorServiceActive(true)
                                            withContext(Dispatchers.Main) {
                                                // Start service
                                                controlMonitorService(true)
                                                currentScreen = ScreenState.CHILD_DASHBOARD
                                            }
                                        }
                                    }
                                )
                            }
                            
                            ScreenState.CHILD_DASHBOARD -> {
                                ChildDashboardScreen(
                                    lockConfigs = dbConfigs,
                                    todayUsageMap = todayUsageMap,
                                    onParentAreaRequested = {
                                        isPinGateError = false
                                        currentScreen = ScreenState.PARENT_PIN_GATE
                                    }
                                )
                            }

                            ScreenState.PARENT_PIN_GATE -> {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    PinPad(
                                        title = "Verify Parent PIN",
                                        subtitle = "Please enter your 4-digit security PIN",
                                        isError = isPinGateError,
                                        onPinEntered = { pin ->
                                            coroutineScope.launch {
                                                val verified = repository.verifyPin(pin)
                                                if (verified) {
                                                    isPinGateError = false
                                                    currentScreen = ScreenState.PARENT_DASHBOARD
                                                } else {
                                                    isPinGateError = true
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            ScreenState.PARENT_DASHBOARD -> {
                                ParentDashboardScreen(
                                    installedAppsWithConfigs = installedAppsWithConfigs,
                                    isServiceActive = isServiceActive,
                                    onServiceToggle = { active ->
                                        coroutineScope.launch(Dispatchers.IO) {
                                            repository.setMonitorServiceActive(active)
                                            withContext(Dispatchers.Main) {
                                                controlMonitorService(active)
                                            }
                                        }
                                    },
                                    onAppSelected = { pkg ->
                                        coroutineScope.launch {
                                            val pair = installedAppsWithConfigs.find { it.first.packageName == pkg }
                                            if (pair != null) {
                                                selectedPackageForConfig = pkg
                                                selectedAppName = pair.first.appName
                                                selectedAppLockConfig = pair.second
                                                currentScreen = ScreenState.APP_CONFIG
                                            }
                                        }
                                    },
                                    onChangePinRequested = {
                                        isPinGateError = false
                                        currentScreen = ScreenState.CHANGE_PIN_GATE
                                    },
                                    onBackClicked = {
                                        currentScreen = ScreenState.CHILD_DASHBOARD
                                    }
                                )
                            }

                            ScreenState.APP_CONFIG -> {
                                val currentConfig = selectedAppLockConfig
                                if (currentConfig != null) {
                                    AppConfigScreen(
                                        appName = selectedAppName,
                                        packageName = selectedPackageForConfig,
                                        initialConfig = currentConfig,
                                        onSaveConfig = { config ->
                                            coroutineScope.launch(Dispatchers.IO) {
                                                repository.saveLockConfig(config)
                                                withContext(Dispatchers.Main) {
                                                    refreshAppsList()
                                                    currentScreen = ScreenState.PARENT_DASHBOARD
                                                }
                                            }
                                        },
                                        onBackClicked = {
                                            currentScreen = ScreenState.PARENT_DASHBOARD
                                        }
                                    )
                                }
                            }

                            ScreenState.CHANGE_PIN_GATE -> {
                                var newPinState by remember { mutableStateOf("") }
                                var changeStep by remember { mutableStateOf(1) } // 1: Old PIN, 2: New PIN, 3: Confirm PIN

                                when (changeStep) {
                                    1 -> {
                                        PinPad(
                                            title = "Current Parent PIN",
                                            subtitle = "Verify your current PIN before modifying",
                                            isError = isPinGateError,
                                            onPinEntered = { pin ->
                                                coroutineScope.launch {
                                                    if (repository.verifyPin(pin)) {
                                                        isPinGateError = false
                                                        changeStep = 2
                                                    } else {
                                                        isPinGateError = true
                                                    }
                                                }
                                            }
                                        )
                                    }
                                    2 -> {
                                        PinPad(
                                            title = "Set New PIN",
                                            subtitle = "Enter your new 4-digit PIN",
                                            isError = isPinGateError,
                                            onPinEntered = { pin ->
                                                newPinState = pin
                                                changeStep = 3
                                            }
                                        )
                                    }
                                    3 -> {
                                        PinPad(
                                            title = "Confirm New PIN",
                                            subtitle = "Re-enter your new PIN to confirm",
                                            isError = isPinGateError,
                                            onPinEntered = { pin ->
                                                if (pin == newPinState) {
                                                    coroutineScope.launch(Dispatchers.IO) {
                                                        repository.setPin(pin)
                                                        withContext(Dispatchers.Main) {
                                                            isPinGateError = false
                                                            currentScreen = ScreenState.PARENT_DASHBOARD
                                                        }
                                                    }
                                                } else {
                                                    isPinGateError = true
                                                    changeStep = 2 // Go back to set new PIN
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun controlMonitorService(start: Boolean) {
        val intent = Intent(this, AppMonitorService::class.java)
        if (start) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        } else {
            stopService(intent)
        }
    }

    private suspend fun refreshAppsList() {
        withContext(Dispatchers.IO) {
            val list = repository.getInstalledAppsWithConfigs()
            
            // Query today's usage from OS
            val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val stats = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                calendar.timeInMillis,
                System.currentTimeMillis()
            )
            val usageMap = stats.associate { it.packageName to (it.totalTimeInForeground / (1000 * 60)).toInt() }

            withContext(Dispatchers.Main) {
                installedAppsWithConfigs = list
                todayUsageMap = usageMap
            }
        }
    }
}
