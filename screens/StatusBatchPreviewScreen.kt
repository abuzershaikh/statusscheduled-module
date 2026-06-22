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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.message.bulksend.autorespond.statusscheduled.models.BatchStatus
import com.message.bulksend.autorespond.statusscheduled.models.MediaItem
import com.message.bulksend.autorespond.statusscheduled.models.MediaType
import com.message.bulksend.autorespond.statusscheduled.models.ScheduleType
import com.message.bulksend.autorespond.statusscheduled.models.StatusBatch
import com.message.bulksend.autorespond.statusscheduled.models.StatusTargetApps
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BgPage = Color(0xFFF8FAFC)
private val Primary = Color(0xFF2563EB)
private val PrimaryLight = Color(0xFFDBEAFE)
private val Txt = Color(0xFF0F172A)
private val TxtSec = Color(0xFF64748B)
private val AccGreen = Color(0xFF10B981)
private val AccRed = Color(0xFFEF4444)
private val AccAmber = Color(0xFFF59E0B)
private val BorderLight = Color(0xFFE2E8F0)

@Composable
fun StatusBatchPreviewScreen(
    batch: StatusBatch,
    onBack: () -> Unit,
    onSchedule: () -> Unit,
    onPostNow: () -> Unit,
    onCancelSchedule: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val createdAtText = dateFormat.format(Date(batch.createdAt))
    val scheduledText = if (batch.startDate != null && batch.time != null && batch.amPm != null)
        "${dateFormat.format(Date(batch.startDate))} at ${batch.time} ${batch.amPm}" else "Not scheduled yet"

    Column(modifier = Modifier.fillMaxSize().background(BgPage).statusBarsPadding().verticalScroll(rememberScrollState())) {
        // Header
        Surface(color = Primary, modifier = Modifier.fillMaxWidth(), shadowElevation = 4.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(20.dp)) }
                    Column {
                        Text("Batch #${batch.id}", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("Created $createdAtText", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PBadge(batch.status.name, sColor(batch.status))
                    PBadge(if (batch.scheduleType == ScheduleType.AUTO) "AUTO" else "ONE-TIME", Color.White)
                    PBadge("${batch.mediaList.size} MEDIA", Color.White)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Details
        Surface(color = Color.White, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), shadowElevation = 1.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DRow(Icons.Default.Send, "Target App", StatusTargetApps.displayName(batch.targetPackage))
                DRow(if (batch.scheduleType == ScheduleType.AUTO) Icons.Default.Autorenew else Icons.Default.Schedule, "Mode", if (batch.scheduleType == ScheduleType.AUTO) "Auto daily series" else "One-time schedule")
                DRow(Icons.Default.CalendarToday, "Scheduled For", scheduledText)
                DRow(Icons.Default.Repeat, "Repeat", if (batch.scheduleType == ScheduleType.AUTO) "1 batch per day, auto queue" else "No repeat")
                DRow(Icons.Default.Notifications, "Reminder", batch.reminderMinutes?.let { "$it min before" } ?: "No reminder")
            }
        }

        Spacer(Modifier.height(8.dp))

        // Status info
        Surface(color = sColor(batch.status).copy(alpha = 0.08f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
            Text(
                when (batch.status) {
                    BatchStatus.DRAFT -> "This batch is saved as a draft. It won't post until you schedule or post it."
                    BatchStatus.SCHEDULED -> "This batch is ready and will run at the assigned date and time."
                    BatchStatus.POSTING -> "This batch is currently being posted."
                    BatchStatus.POSTED -> "This batch has been posted. You can re-post or reschedule."
                    BatchStatus.FAILED -> "This batch stopped during posting. You can retry or reschedule."
                },
                color = Txt, fontSize = 12.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }

        Spacer(Modifier.height(10.dp))
        Text("Media Preview", color = TxtSec, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(6.dp))

        batch.mediaList.forEachIndexed { index, media ->
            PMCard(media, "Media ${index + 1}", if (media.delayMinutes > 0) "${media.delayMinutes} min delay" else "No delay")
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(6.dp))

        // Actions
        when (batch.status) {
            BatchStatus.SCHEDULED -> ActBtns("Post Now", AccGreen, onPostNow, "Cancel", AccRed, onCancelSchedule)
            BatchStatus.POSTING -> ActBtns("Back", Primary, onBack, "Delete", AccRed, onDelete)
            else -> ActBtns("Post Now", AccGreen, onPostNow, if (batch.startDate != null && batch.time != null && batch.amPm != null) "Update Schedule" else "Set Schedule", Primary, onSchedule)
        }

        OutlinedButton(onClick = onDelete, modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 14.dp, vertical = 8.dp).height(42.dp), shape = RoundedCornerShape(10.dp), border = androidx.compose.foundation.BorderStroke(1.dp, AccRed.copy(alpha = 0.4f)), colors = ButtonDefaults.outlinedButtonColors(contentColor = AccRed)) {
            Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("Delete Batch", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ActBtns(p: String, pc: Color, op: () -> Unit, s: String, sc: Color, os: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = op, modifier = Modifier.weight(1f).height(42.dp), colors = ButtonDefaults.buttonColors(containerColor = pc), shape = RoundedCornerShape(10.dp)) { Text(p, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        Button(onClick = os, modifier = Modifier.weight(1f).height(42.dp), colors = ButtonDefaults.buttonColors(containerColor = sc), shape = RoundedCornerShape(10.dp)) { Text(s, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun PMCard(media: MediaItem, label: String, delayText: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), shadowElevation = 1.dp) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 10f)) {
                AsyncImage(model = media.uri, contentDescription = media.name, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)), contentScale = ContentScale.Crop)
                Surface(color = if (media.type == MediaType.VIDEO) AccRed.copy(alpha = 0.9f) else AccGreen.copy(alpha = 0.9f), shape = RoundedCornerShape(6.dp), modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
                    Row(modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (media.type == MediaType.VIDEO) Icons.Default.VideoLibrary else Icons.Default.Image, null, tint = Color.White, modifier = Modifier.size(11.dp))
                        Text(if (media.type == MediaType.VIDEO) "VID" else "IMG", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(label, color = Txt, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(media.name, color = TxtSec, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("${media.size / 1024} KB", color = TxtSec, fontSize = 10.sp)
                    Text(delayText, color = TxtSec, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun DRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Primary, modifier = Modifier.size(18.dp))
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(title, color = TxtSec, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            Text(value, color = Txt, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun PBadge(text: String, color: Color) {
    Surface(color = color.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
        Text(text, color = color, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
}

private fun sColor(status: BatchStatus): Color = when (status) {
    BatchStatus.DRAFT -> Color(0xFF94A3B8)
    BatchStatus.SCHEDULED -> Color(0xFF2563EB)
    BatchStatus.POSTING -> Color(0xFFF59E0B)
    BatchStatus.POSTED -> Color(0xFF10B981)
    BatchStatus.FAILED -> Color(0xFFEF4444)
}
