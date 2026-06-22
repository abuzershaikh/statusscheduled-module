package com.message.bulksend.autorespond.statusscheduled.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.message.bulksend.autorespond.statusscheduled.models.ScheduleType
import com.message.bulksend.autorespond.statusscheduled.models.StatusTargetApps
import java.text.SimpleDateFormat
import java.util.*

private val BgPage = Color(0xFFF8FAFC)
private val Primary = Color(0xFF2563EB)
private val PrimaryLight = Color(0xFFDBEAFE)
private val Txt = Color(0xFF0F172A)
private val TxtSec = Color(0xFF64748B)
private val AccGreen = Color(0xFF10B981)
private val AccAmber = Color(0xFFF59E0B)
private val BorderLight = Color(0xFFE2E8F0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleSettingsScreen(
    batchTitle: String,
    mediaCount: Int,
    targetPackage: String,
    onTargetPackageChanged: (String) -> Unit,
    hasWhatsAppInstalled: Boolean,
    hasWhatsAppBusinessInstalled: Boolean,
    scheduleType: ScheduleType,
    onScheduleTypeChanged: (ScheduleType) -> Unit,
    startDate: Long?,
    onStartDateChanged: (Long) -> Unit,
    time: String?,
    onTimeChanged: (String) -> Unit,
    amPm: String?,
    onAmPmChanged: (String) -> Unit,
    repeatDaily: Boolean,
    onRepeatDailyChanged: (Boolean) -> Unit,
    reminderMinutes: Int?,
    onReminderMinutesChanged: (Int?) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    val isDailyRepeat = repeatDaily || scheduleType == ScheduleType.AUTO

    Column(modifier = Modifier.fillMaxSize().background(BgPage).statusBarsPadding().verticalScroll(rememberScrollState())) {
        // Header
        Surface(color = Primary, modifier = Modifier.fillMaxWidth(), shadowElevation = 4.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(20.dp)) }
                        Column {
                            Text("Schedule Settings", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(batchTitle, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        }
                    }
                    Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
                        Text("$mediaCount media", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Schedule Mode
        SectionCard("Schedule Mode") {
            TypeCard(Icons.Default.Autorenew, "Auto Daily Series", "Schedules this and all draft batches across upcoming days", scheduleType == ScheduleType.AUTO) { onScheduleTypeChanged(ScheduleType.AUTO) }
            Spacer(Modifier.height(8.dp))
            TypeCard(Icons.Default.Schedule, "One-Time Schedule", "Post this batch once on the selected date", scheduleType == ScheduleType.MANUAL) { onScheduleTypeChanged(ScheduleType.MANUAL) }
        }

        Spacer(Modifier.height(10.dp))

        // Target App
        SectionCard("Target App") {
            AppCard(Icons.Default.Send, "WhatsApp", if (hasWhatsAppInstalled) "Personal WhatsApp" else "Not installed", targetPackage == StatusTargetApps.WHATSAPP, hasWhatsAppInstalled) { onTargetPackageChanged(StatusTargetApps.WHATSAPP) }
            Spacer(Modifier.height(8.dp))
            AppCard(Icons.Default.Business, "WhatsApp Business", if (hasWhatsAppBusinessInstalled) "Business WhatsApp" else "Not installed", targetPackage == StatusTargetApps.WHATSAPP_BUSINESS, hasWhatsAppBusinessInstalled) { onTargetPackageChanged(StatusTargetApps.WHATSAPP_BUSINESS) }
        }

        Spacer(Modifier.height(10.dp))

        // Schedule Details
        SectionCard("Schedule Details") {
            SettingRow(Icons.Default.CalendarToday, "Start Date", startDate?.let { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it)) } ?: "Select date") { showDatePicker = true }
            Spacer(Modifier.height(8.dp))
            SettingRow(Icons.Default.AccessTime, "Time", if (time != null && amPm != null) "$time $amPm" else "Select time") { showTimePicker = true }
            Spacer(Modifier.height(8.dp))

            // Info
            Surface(color = if (isDailyRepeat) PrimaryLight else AccGreen.copy(alpha = 0.08f), shape = RoundedCornerShape(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(if (isDailyRepeat) Icons.Default.Repeat else Icons.Default.TipsAndUpdates, null, tint = if (isDailyRepeat) Primary else AccGreen, modifier = Modifier.size(18.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(if (isDailyRepeat) "Daily repeat enabled" else "Single batch scheduling", color = Txt, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (isDailyRepeat) "Starting from this batch, all remaining draft batches will be auto-scheduled one per day on consecutive days."
                            else "Only this batch will be scheduled on the selected date. No other batch will be affected.",
                            color = TxtSec, fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            SettingRow(
                icon = Icons.Default.Notifications,
                label = "Reminder",
                value = reminderMinutes?.let { "$it min before" } ?: "No reminder",
                iconContent = { ReminderLottieIcon() }
            ) { showReminderDialog = true }
        }

        Spacer(Modifier.height(10.dp))

        // Warning
        Surface(color = AccAmber.copy(alpha = 0.08f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.Info, null, tint = AccAmber, modifier = Modifier.size(18.dp))
                Text("Draft batches won't post automatically. Tap Save & Schedule to activate.", color = Color(0xFF92400E), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(Modifier.height(14.dp))

        // Actions
        Row(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 14.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f).height(44.dp), shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = TxtSec), border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)) {
                Text("Back", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
            Button(
                onClick = onSave, modifier = Modifier.weight(1f).height(44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary), shape = RoundedCornerShape(10.dp),
                enabled = startDate != null && time != null && amPm != null && ((targetPackage == StatusTargetApps.WHATSAPP && hasWhatsAppInstalled) || (targetPackage == StatusTargetApps.WHATSAPP_BUSINESS && hasWhatsAppBusinessInstalled))
            ) { Text("Save & Schedule", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        }
        Spacer(Modifier.height(16.dp))
    }

    // Dialogs
    if (showDatePicker) {
        val dps = rememberDatePickerState(initialSelectedDateMillis = startDate ?: System.currentTimeMillis())
        DatePickerDialog(onDismissRequest = { showDatePicker = false },
            confirmButton = { TextButton(onClick = { dps.selectedDateMillis?.let { onStartDateChanged(it) }; showDatePicker = false }) { Text("OK", fontWeight = FontWeight.Bold, color = Primary) } },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = TxtSec) } }
        ) { DatePicker(state = dps) }
    }
    if (showTimePicker) TimePickerDialog({ showTimePicker = false }) { h, m, ap -> onTimeChanged(String.format("%02d:%02d", h, m)); onAmPmChanged(ap); showTimePicker = false }
    if (showReminderDialog) ReminderPickerDialog(reminderMinutes, { showReminderDialog = false }) { mins -> onReminderMinutesChanged(mins); showReminderDialog = false }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), shadowElevation = 1.dp) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = TxtSec, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TypeCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, desc: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(color = if (isSelected) PrimaryLight else BgPage, shape = RoundedCornerShape(10.dp), onClick = onClick, border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, Primary) else androidx.compose.foundation.BorderStroke(1.dp, BorderLight)) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (isSelected) Primary else TxtSec, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Txt, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(desc, color = TxtSec, fontSize = 11.sp)
            }
            RadioButton(selected = isSelected, onClick = onClick, colors = RadioButtonDefaults.colors(selectedColor = Primary, unselectedColor = TxtSec))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, desc: String, isSelected: Boolean, isEnabled: Boolean, onClick: () -> Unit) {
    Surface(
        color = when { !isEnabled -> Color(0xFFF1F5F9); isSelected -> PrimaryLight; else -> BgPage },
        shape = RoundedCornerShape(10.dp), onClick = { if (isEnabled) onClick() },
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, Primary) else androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (isSelected) Primary else TxtSec, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = if (isEnabled) Txt else TxtSec, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(desc, color = TxtSec, fontSize = 11.sp)
            }
            RadioButton(selected = isSelected, onClick = { if (isEnabled) onClick() }, enabled = isEnabled, colors = RadioButtonDefaults.colors(selectedColor = Primary))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    iconContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Surface(color = BgPage, shape = RoundedCornerShape(10.dp), onClick = onClick, border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (iconContent != null) {
                iconContent()
            } else {
                Icon(icon, null, tint = Primary, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(label, color = TxtSec, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                Text(value, color = Txt, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            Icon(Icons.Default.ChevronRight, null, tint = TxtSec, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ReminderLottieIcon() {
    val composition by rememberLottieComposition(LottieCompositionSpec.Asset("reminder.json"))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = PrimaryLight,
        modifier = Modifier.size(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (composition != null) {
                LottieAnimation(
                    composition = composition,
                    progress = { progress },
                    modifier = Modifier.size(28.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun TimePickerDialog(onDismiss: () -> Unit, onConfirm: (Int, Int, String) -> Unit) {
    var hour by remember { mutableStateOf(10) }
    var minute by remember { mutableStateOf(0) }
    var amPm by remember { mutableStateOf("AM") }

    AlertDialog(onDismissRequest = onDismiss, containerColor = Color.White,
        title = { Text("Select Time", fontWeight = FontWeight.Bold, color = Txt, fontSize = 15.sp) },
        text = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { hour = if (hour == 12) 1 else hour + 1 }) { Icon(Icons.Default.KeyboardArrowUp, null, tint = Primary) }
                    Text(String.format("%02d", hour), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Txt)
                    IconButton(onClick = { hour = if (hour == 1) 12 else hour - 1 }) { Icon(Icons.Default.KeyboardArrowDown, null, tint = Primary) }
                }
                Text(":", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Txt)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { minute = (minute + 1) % 60 }) { Icon(Icons.Default.KeyboardArrowUp, null, tint = Primary) }
                    Text(String.format("%02d", minute), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Txt)
                    IconButton(onClick = { minute = if (minute == 0) 59 else minute - 1 }) { Icon(Icons.Default.KeyboardArrowDown, null, tint = Primary) }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { amPm = if (amPm == "AM") "PM" else "AM" }) { Icon(Icons.Default.KeyboardArrowUp, null, tint = Primary) }
                    Text(amPm, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Txt)
                    IconButton(onClick = { amPm = if (amPm == "AM") "PM" else "AM" }) { Icon(Icons.Default.KeyboardArrowDown, null, tint = Primary) }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(hour, minute, amPm) }) { Text("Set", fontWeight = FontWeight.Bold, color = Primary) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TxtSec) } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderPickerDialog(currentReminder: Int?, onDismiss: () -> Unit, onConfirm: (Int?) -> Unit) {
    val options = listOf(null to "No reminder", 5 to "5 min before", 10 to "10 min before", 15 to "15 min before", 30 to "30 min before", 60 to "1 hour before")
    AlertDialog(onDismissRequest = onDismiss, containerColor = Color.White,
        title = { Text("Set Reminder", fontWeight = FontWeight.Bold, color = Txt, fontSize = 15.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                options.forEach { (mins, label) ->
                    Surface(color = if (currentReminder == mins) PrimaryLight else BgPage, onClick = { onConfirm(mins) }, shape = RoundedCornerShape(8.dp), border = if (currentReminder == mins) androidx.compose.foundation.BorderStroke(1.dp, Primary) else androidx.compose.foundation.BorderStroke(1.dp, BorderLight)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(label, fontWeight = FontWeight.Medium, color = Txt, fontSize = 13.sp)
                            if (currentReminder == mins) Icon(Icons.Default.Check, null, tint = Primary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TxtSec) } }
    )
}
