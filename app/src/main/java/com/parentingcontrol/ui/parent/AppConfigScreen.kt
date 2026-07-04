package com.parentingcontrol.ui.parent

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parentingcontrol.data.model.AppLockConfig
import com.parentingcontrol.data.model.TimeRange
import com.parentingcontrol.ui.common.GlassCard
import com.parentingcontrol.ui.common.GradientButton
import com.parentingcontrol.ui.theme.AlertRed
import com.parentingcontrol.ui.theme.CardBg
import com.parentingcontrol.ui.theme.DarkBg
import com.parentingcontrol.ui.theme.GlassBorder
import com.parentingcontrol.ui.theme.PrimaryPurple
import com.parentingcontrol.ui.theme.SecondaryMint
import com.parentingcontrol.ui.theme.TextPrimary
import com.parentingcontrol.ui.theme.TextSecondary

@Composable
fun AppConfigScreen(
    appName: String,
    packageName: String,
    initialConfig: AppLockConfig,
    onSaveConfig: (AppLockConfig) -> Unit,
    onBackClicked: () -> Unit
) {
    var isLocked by remember { mutableStateOf(initialConfig.isLocked) }
    var dailyLimitStr by remember { mutableStateOf(if (initialConfig.dailyLimitMinutes > 0) initialConfig.dailyLimitMinutes.toString() else "") }
    var timeSlots by remember { mutableStateOf(initialConfig.lockedTimeSlots) }

    var showAddTimeSlotDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClicked,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(CardBg)
                    .border(1.dp, GlassBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                Text(
                    text = appName,
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = packageName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Enable Lock for App Switch
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Restrict App",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Turn on rules and schedules for this application.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Switch(
                        checked = isLocked,
                        onCheckedChange = { isLocked = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AlertRed,
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = GlassBorder
                        )
                    )
                }
            }

            if (isLocked) {
                // 2. Daily screen time limits
                GlassCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.HourglassBottom,
                            contentDescription = "Limit Icon",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Daily Limit",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Set how many minutes this app can be used per day. Leave blank for no limit.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = dailyLimitStr,
                        onValueChange = { dailyLimitStr = it.filter { char -> char.isDigit() } },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Example: 30", color = TextSecondary) },
                        suffix = { Text("minutes", color = TextSecondary, fontSize = 12.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = CardBg.copy(alpha = 0.5f),
                            unfocusedContainerColor = CardBg.copy(alpha = 0.5f)
                        ),
                        singleLine = true
                    )
                }

                // 3. Locked Time Slots
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "Schedule Icon",
                                tint = PrimaryPurple,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Block Time Schedules",
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        IconButton(
                            onClick = { showAddTimeSlotDialog = true },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(PrimaryPurple.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add slot",
                                tint = PrimaryPurple,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Prevent opening the app during specific hours (e.g. Bedtime or School).",
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (timeSlots.isEmpty()) {
                        Text(
                            text = "No block schedules configured.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        )
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            timeSlots.forEach { range ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(CardBg.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                        .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = range.formattedString,
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    
                                    IconButton(
                                        onClick = { timeSlots = timeSlots.filter { it != range } },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = AlertRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Save Config Button
        GradientButton(
            text = "Save Settings",
            onClick = {
                val dailyLimit = dailyLimitStr.toIntOrNull() ?: 0
                val newConfig = AppLockConfig(
                    packageName = packageName,
                    appName = appName,
                    isLocked = isLocked,
                    dailyLimitMinutes = dailyLimit,
                    lockedTimeSlots = timeSlots,
                    temporaryBypassUntil = initialConfig.temporaryBypassUntil // keep bypass
                )
                onSaveConfig(newConfig)
            }
        )
    }

    // Time Slot creation Dialog
    if (showAddTimeSlotDialog) {
        var startHourStr by remember { mutableStateOf("") }
        var startMinStr by remember { mutableStateOf("") }
        var endHourStr by remember { mutableStateOf("") }
        var endMinStr by remember { mutableStateOf("") }
        var dialogErrorMsg by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddTimeSlotDialog = false },
            title = {
                Text(
                    text = "Add Block Time Slot",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            containerColor = CardBg,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "Specify start and end hours (24h format).",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    
                    // Start Time Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Start:", color = TextPrimary, modifier = Modifier.width(50.dp), fontSize = 14.sp)
                        OutlinedTextField(
                            value = startHourStr,
                            onValueChange = { startHourStr = it.take(2).filter { c -> c.isDigit() } },
                            placeholder = { Text("HH", color = TextSecondary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple, unfocusedBorderColor = GlassBorder, focusedContainerColor = DarkBg, unfocusedContainerColor = DarkBg)
                        )
                        Text(":", color = TextPrimary)
                        OutlinedTextField(
                            value = startMinStr,
                            onValueChange = { startMinStr = it.take(2).filter { c -> c.isDigit() } },
                            placeholder = { Text("MM", color = TextSecondary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple, unfocusedBorderColor = GlassBorder, focusedContainerColor = DarkBg, unfocusedContainerColor = DarkBg)
                        )
                    }

                    // End Time Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("End:", color = TextPrimary, modifier = Modifier.width(50.dp), fontSize = 14.sp)
                        OutlinedTextField(
                            value = endHourStr,
                            onValueChange = { endHourStr = it.take(2).filter { c -> c.isDigit() } },
                            placeholder = { Text("HH", color = TextSecondary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple, unfocusedBorderColor = GlassBorder, focusedContainerColor = DarkBg, unfocusedContainerColor = DarkBg)
                        )
                        Text(":", color = TextPrimary)
                        OutlinedTextField(
                            value = endMinStr,
                            onValueChange = { endMinStr = it.take(2).filter { c -> c.isDigit() } },
                            placeholder = { Text("MM", color = TextSecondary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryPurple, unfocusedBorderColor = GlassBorder, focusedContainerColor = DarkBg, unfocusedContainerColor = DarkBg)
                        )
                    }

                    if (dialogErrorMsg.isNotEmpty()) {
                        Text(text = dialogErrorMsg, color = AlertRed, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val sh = startHourStr.toIntOrNull()
                        val sm = startMinStr.toIntOrNull()
                        val eh = endHourStr.toIntOrNull()
                        val em = endMinStr.toIntOrNull()

                        if (sh == null || sm == null || eh == null || em == null) {
                            dialogErrorMsg = "Please fill in all hours and minutes."
                            return@TextButton
                        }

                        if (sh !in 0..23 || eh !in 0..23 || sm !in 0..59 || em !in 0..59) {
                            dialogErrorMsg = "Invalid values (HH: 0-23, MM: 0-59)."
                            return@TextButton
                        }

                        val newRange = TimeRange(sh, sm, eh, em)
                        timeSlots = timeSlots + newRange
                        showAddTimeSlotDialog = false
                    }
                ) {
                    Text("Add", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTimeSlotDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
