package com.message.bulksend.autorespond.statusscheduled.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.message.bulksend.autorespond.statusscheduled.models.BatchStatus
import com.message.bulksend.autorespond.statusscheduled.models.ScheduleType
import com.message.bulksend.autorespond.statusscheduled.models.StatusBatch
import com.message.bulksend.autorespond.statusscheduled.models.StatusTargetApps
import java.text.SimpleDateFormat
import java.util.*

// ── White + Blue palette ────────────────────────────────────
private val BgPage = Color(0xFFF8FAFC)
private val BgCard = Color.White
private val BgMuted = Color(0xFFF1F5F9)
private val BorderLight = Color(0xFFE2E8F0)
private val Primary = Color(0xFF2563EB)
private val PrimaryLight = Color(0xFFDBEAFE)
private val Txt = Color(0xFF0F172A)
private val TxtSec = Color(0xFF64748B)
private val AccGreen = Color(0xFF10B981)
private val AccAmber = Color(0xFFF59E0B)
private val AccRed = Color(0xFFEF4444)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusBatchListScreen(
    batches: List<StatusBatch>,
    globalTargetPackage: String,
    onGlobalTargetPackageChanged: (String) -> Unit,
    onBatchClick: (StatusBatch) -> Unit,
    onDeleteBatch: (StatusBatch) -> Unit,
    onPostNow: (StatusBatch) -> Unit,
    onScheduleBatch: (StatusBatch) -> Unit,
    onCancelSchedule: (StatusBatch) -> Unit,
    onAddBatch: () -> Unit,
    canAddMore: Boolean
) {
    var showAppDropdown by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(BgPage)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            // ── Header ────────────────────────────────────────
            Surface(color = Primary, modifier = Modifier.fillMaxWidth(), shadowElevation = 4.dp) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Status Scheduler", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("${batches.size} / 30 batches", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            // App selector
                            Box {
                                Surface(shape = RoundedCornerShape(10.dp), color = Color.White.copy(alpha = 0.2f), modifier = Modifier.clickable { showAppDropdown = true }) {
                                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.Send, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Text(if (globalTargetPackage == StatusTargetApps.WHATSAPP_BUSINESS) "WA Biz" else "WhatsApp", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Icon(Icons.Default.ArrowDropDown, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                                DropdownMenu(expanded = showAppDropdown, onDismissRequest = { showAppDropdown = false }, modifier = Modifier.background(Color.White)) {
                                    DropdownMenuItem(text = { Text("WhatsApp", fontSize = 13.sp, color = Txt) }, leadingIcon = { Icon(Icons.Default.Send, null, tint = AccGreen, modifier = Modifier.size(16.dp)) }, onClick = { onGlobalTargetPackageChanged(StatusTargetApps.WHATSAPP); showAppDropdown = false })
                                    DropdownMenuItem(text = { Text("WhatsApp Business", fontSize = 13.sp, color = Txt) }, leadingIcon = { Icon(Icons.Default.Business, null, tint = AccAmber, modifier = Modifier.size(16.dp)) }, onClick = { onGlobalTargetPackageChanged(StatusTargetApps.WHATSAPP_BUSINESS); showAppDropdown = false })
                                }
                            }

                            if (!canAddMore) {
                                Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                                    Text("Limit", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }
                    BatchProgressBar(batches)
                }
            }

            // ── Timeline ──────────────────────────────────────
            if (batches.isNotEmpty()) BatchTimelineGraph(batches)

            // ── List ──────────────────────────────────────────
            if (batches.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(bottom = 80.dp), contentAlignment = Alignment.Center) { EmptyState() }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(batches) { batch ->
                        CompactBatchCard(batch, onClick = { onBatchClick(batch) }, onDelete = { onDeleteBatch(batch) }, onPostNow = { onPostNow(batch) }, onSchedule = { onScheduleBatch(batch) }, onCancelSchedule = { onCancelSchedule(batch) })
                    }
                }
            }
        }

        if (canAddMore) {
            FloatingActionButton(
                onClick = onAddBatch,
                modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(bottom = 24.dp, end = 18.dp),
                containerColor = Primary, contentColor = Color.White, shape = CircleShape
            ) { Icon(Icons.Default.Add, "Add Batch", modifier = Modifier.size(26.dp)) }
        }
    }
}

@Composable
private fun BatchProgressBar(batches: List<StatusBatch>) {
    val draft = batches.count { it.status == BatchStatus.DRAFT }
    val scheduled = batches.count { it.status == BatchStatus.SCHEDULED }
    val posted = batches.count { it.status == BatchStatus.POSTED }
    val failed = batches.count { it.status == BatchStatus.FAILED }
    val posting = batches.count { it.status == BatchStatus.POSTING }
    val total = batches.size.coerceAtLeast(1)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp))) {
            if (posted > 0) Box(Modifier.weight(posted.toFloat() / total).fillMaxHeight().background(AccGreen))
            if (scheduled > 0) Box(Modifier.weight(scheduled.toFloat() / total).fillMaxHeight().background(Color.White))
            if (posting > 0) Box(Modifier.weight(posting.toFloat() / total).fillMaxHeight().background(AccAmber))
            if (failed > 0) Box(Modifier.weight(failed.toFloat() / total).fillMaxHeight().background(AccRed))
            if (draft > 0) Box(Modifier.weight(draft.toFloat() / total).fillMaxHeight().background(Color.White.copy(alpha = 0.3f)))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (posted > 0) LegendDot(AccGreen, "$posted Posted")
            if (scheduled > 0) LegendDot(Color.White, "$scheduled Sched")
            if (posting > 0) LegendDot(AccAmber, "$posting Active")
            if (failed > 0) LegendDot(AccRed, "$failed Fail")
            if (draft > 0) LegendDot(Color.White.copy(alpha = 0.5f), "$draft Draft")
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
        Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun BatchTimelineGraph(batches: List<StatusBatch>) {
    val dateFormat = SimpleDateFormat("dd MMM", Locale.getDefault())
    val sorted = batches.filter { it.status in listOf(BatchStatus.SCHEDULED, BatchStatus.DRAFT) }.sortedBy { it.scheduledAt ?: it.createdAt }.take(7)
    if (sorted.isEmpty()) return

    Surface(color = BgCard, modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp).heightIn(max = 168.dp), shape = RoundedCornerShape(12.dp), shadowElevation = 1.dp) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Upcoming Schedule", color = TxtSec, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            sorted.forEachIndexed { index, batch ->
                val isLast = index == sorted.lastIndex
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(18.dp)) {
                        val dotColor = if (batch.status == BatchStatus.SCHEDULED) Primary else TxtSec
                        Box(Modifier.size(10.dp).clip(CircleShape).background(dotColor).border(2.dp, dotColor.copy(alpha = 0.3f), CircleShape))
                        if (!isLast) Box(Modifier.width(2.dp).height(22.dp).background(BorderLight))
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = if (isLast) 0.dp else 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Batch #${batch.id}  •  ${batch.mediaList.size} media", color = Txt, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text(batch.scheduledAt?.let { dateFormat.format(Date(it)) } ?: batch.startDate?.let { dateFormat.format(Date(it)) } ?: "Draft", color = TxtSec, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(Icons.Default.Schedule, null, tint = Primary.copy(alpha = 0.4f), modifier = Modifier.size(64.dp))
        Text("No batches yet", color = Txt, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text("Tap + to create your first batch", color = TxtSec, fontSize = 13.sp)
    }
}

@Composable
private fun CompactBatchCard(batch: StatusBatch, onClick: () -> Unit, onDelete: () -> Unit, onPostNow: () -> Unit, onSchedule: () -> Unit, onCancelSchedule: () -> Unit) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val (statusColor, statusLabel) = statusInfo(batch.status)
    val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    val scheduleStr = batch.scheduledAt?.let { dateFormat.format(Date(it)) } ?: batch.startDate?.let { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it)) }

    Surface(color = BgCard, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), shadowElevation = 1.dp) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(statusColor))
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(6.dp), color = PrimaryLight) {
                            Text("#${batch.id}", color = Primary, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                        }
                        Icon(if (batch.scheduleType == ScheduleType.AUTO) Icons.Default.Autorenew else Icons.Default.Schedule, null, tint = TxtSec, modifier = Modifier.size(14.dp))
                        Text("${batch.mediaList.size} media", color = TxtSec, fontSize = 12.sp)
                        Surface(shape = RoundedCornerShape(5.dp), color = if (batch.targetPackage == StatusTargetApps.WHATSAPP_BUSINESS) AccAmber.copy(alpha = 0.12f) else AccGreen.copy(alpha = 0.1f)) {
                            Text(if (batch.targetPackage == StatusTargetApps.WHATSAPP_BUSINESS) "WA Biz" else "WA", color = if (batch.targetPackage == StatusTargetApps.WHATSAPP_BUSINESS) AccAmber else AccGreen, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(shape = RoundedCornerShape(5.dp), color = statusColor.copy(alpha = 0.1f)) {
                            Text(statusLabel, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                        }
                        IconButton(onClick = { showDeleteDialog = true }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Delete, "Delete", tint = TxtSec.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                        }
                    }
                }
                if (scheduleStr != null || batch.time != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccessTime, null, tint = TxtSec, modifier = Modifier.size(12.dp))
                        Text(scheduleStr ?: "${batch.time} ${batch.amPm ?: ""}", color = TxtSec, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                when (batch.status) {
                    BatchStatus.DRAFT -> Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ActionChip("Post Now", Icons.AutoMirrored.Filled.Send, AccGreen, Modifier.weight(1f), onPostNow)
                        ActionChip(if (batch.startDate != null && batch.time != null) "Schedule" else "Set Schedule", Icons.Default.Schedule, Primary, Modifier.weight(1f), onSchedule)
                    }
                    BatchStatus.SCHEDULED -> Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ActionChip("Post Now", Icons.AutoMirrored.Filled.Send, AccGreen, Modifier.weight(1f), onPostNow)
                        ActionChip("Cancel", Icons.Default.Cancel, AccRed, Modifier.weight(1f), onCancelSchedule)
                    }
                    BatchStatus.FAILED -> ActionChip("Resume", Icons.Default.Refresh, AccAmber, Modifier.fillMaxWidth(), onPostNow)
                    else -> {}
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(onDismissRequest = { showDeleteDialog = false }, containerColor = Color.White,
            title = { Text("Delete Batch #${batch.id}?", fontWeight = FontWeight.Bold, color = Txt, fontSize = 15.sp) },
            text = { Text("This will permanently delete all media in this batch.", color = TxtSec, fontSize = 13.sp) },
            confirmButton = { TextButton(onClick = { onDelete(); showDeleteDialog = false }) { Text("Delete", color = AccRed, fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel", color = TxtSec) } }
        )
    }
}

@Composable
private fun ActionChip(label: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(shape = RoundedCornerShape(8.dp), color = color.copy(alpha = 0.1f), modifier = modifier.clickable(onClick = onClick)) {
        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = color, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(5.dp))
            Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

private fun statusInfo(status: BatchStatus): Pair<Color, String> = when (status) {
    BatchStatus.DRAFT -> Pair(Color(0xFF94A3B8), "Draft")
    BatchStatus.SCHEDULED -> Pair(Color(0xFF2563EB), "Scheduled")
    BatchStatus.POSTING -> Pair(Color(0xFFF59E0B), "Posting")
    BatchStatus.POSTED -> Pair(Color(0xFF10B981), "Posted")
    BatchStatus.FAILED -> Pair(Color(0xFFEF4444), "Failed")
}
