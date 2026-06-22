package com.message.bulksend.autorespond.statusscheduled.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.message.bulksend.autorespond.statusscheduled.models.MediaItem
import com.message.bulksend.autorespond.statusscheduled.models.MediaType

private val BgPage = Color(0xFFF8FAFC)
private val Primary = Color(0xFF2563EB)
private val PrimaryLight = Color(0xFFDBEAFE)
private val Txt = Color(0xFF0F172A)
private val TxtSec = Color(0xFF64748B)
private val AccGreen = Color(0xFF10B981)
private val AccRed = Color(0xFFEF4444)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaPickerScreen(
    selectedMedia: List<MediaItem>,
    onMediaAdded: (Uri, MediaType) -> Unit,
    onMediaRemoved: (MediaItem) -> Unit,
    onDelayChanged: (MediaItem, Int) -> Unit,
    onBack: () -> Unit,
    onSaveDraft: () -> Unit,
    onScheduleNext: () -> Unit
) {
    val context = LocalContext.current
    var showVideoSizeError by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            try { context.contentResolver.takePersistableUriPermission(it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            onMediaAdded(it, MediaType.IMAGE)
        }
    }
    val videoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            try { context.contentResolver.takePersistableUriPermission(it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            val size = context.contentResolver.openFileDescriptor(it, "r")?.statSize ?: 0
            if (size > 16 * 1024 * 1024) showVideoSizeError = true else onMediaAdded(it, MediaType.VIDEO)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(BgPage).statusBarsPadding()) {
        // Header
        Surface(color = Primary, modifier = Modifier.fillMaxWidth(), shadowElevation = 4.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(20.dp)) }
                    Column {
                        Text("Add Media", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("${selectedMedia.size} items selected", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                }
            }
        }

        // Info
        Surface(color = PrimaryLight, modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp), shape = RoundedCornerShape(10.dp)) {
            Text("You can create up to 30 batches. Draft batches stay saved until you schedule them.", color = Primary, fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
        }

        // Grid
        LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f).padding(horizontal = 14.dp), contentPadding = PaddingValues(top = 6.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { AddMediaCard(Icons.Default.Image, "Image") { imagePickerLauncher.launch(arrayOf("image/*")) } }
            item { AddMediaCard(Icons.Default.VideoLibrary, "Video") { videoPickerLauncher.launch(arrayOf("video/*")) } }
            items(selectedMedia) { media -> MediaItemCard(media, { onMediaRemoved(media) }, { d -> onDelayChanged(media, d) }) }
        }

        // Bottom
        if (selectedMedia.isNotEmpty()) {
            Surface(color = Color.White, shadowElevation = 8.dp) {
                Row(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 14.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onSaveDraft, modifier = Modifier.weight(1f).height(46.dp), shape = RoundedCornerShape(10.dp), border = androidx.compose.foundation.BorderStroke(1.5.dp, Primary), colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)) {
                        Icon(Icons.Default.Save, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("Save Draft", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(onClick = onScheduleNext, modifier = Modifier.weight(1f).height(46.dp), colors = ButtonDefaults.buttonColors(containerColor = Primary), shape = RoundedCornerShape(10.dp)) {
                        Text("Schedule", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showVideoSizeError) {
        AlertDialog(onDismissRequest = { showVideoSizeError = false }, containerColor = Color.White,
            title = { Text("Video Too Large", fontWeight = FontWeight.Bold, color = Txt, fontSize = 15.sp) },
            text = { Text("Video must be less than 16 MB.", color = TxtSec, fontSize = 13.sp) },
            confirmButton = { TextButton(onClick = { showVideoSizeError = false }) { Text("OK", fontWeight = FontWeight.Bold, color = Primary) } }
        )
    }
}

@Composable
private fun AddMediaCard(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().aspectRatio(1f), shape = RoundedCornerShape(12.dp), color = Color.White, onClick = onClick, shadowElevation = 1.dp, border = androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryLight)) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(color = PrimaryLight, shape = RoundedCornerShape(10.dp)) { Icon(icon, null, tint = Primary, modifier = Modifier.padding(12.dp).size(28.dp)) }
                Text(label, color = Primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MediaItemCard(media: MediaItem, onRemove: () -> Unit, onDelayChanged: (Int) -> Unit) {
    var showDelayDialog by remember { mutableStateOf(false) }
    Surface(modifier = Modifier.fillMaxWidth().aspectRatio(1f), shape = RoundedCornerShape(12.dp), color = Color.White, shadowElevation = 1.dp) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(model = media.uri, contentDescription = null, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)))
            Surface(color = if (media.type == MediaType.VIDEO) AccRed.copy(alpha = 0.9f) else AccGreen.copy(alpha = 0.9f), shape = RoundedCornerShape(6.dp), modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
                Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (media.type == MediaType.VIDEO) Icons.Default.VideoLibrary else Icons.Default.Image, null, tint = Color.White, modifier = Modifier.size(11.dp))
                    Text(if (media.type == MediaType.VIDEO) "VID" else "IMG", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            IconButton(onClick = onRemove, modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(28.dp)) {
                Surface(color = Color.Black.copy(alpha = 0.5f), shape = RoundedCornerShape(6.dp)) { Icon(Icons.Default.Close, "Remove", tint = Color.White, modifier = Modifier.size(18.dp).padding(3.dp)) }
            }
            Column(modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().background(Color.Black.copy(alpha = 0.65f)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(media.name, color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${media.size / 1024}KB", color = Color.White.copy(alpha = 0.7f), fontSize = 9.sp)
                    Surface(color = Primary.copy(alpha = 0.8f), shape = RoundedCornerShape(5.dp), modifier = Modifier.clickable { showDelayDialog = true }) {
                        Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, null, tint = Color.White, modifier = Modifier.size(10.dp))
                            Text("${media.delayMinutes}m", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
    if (showDelayDialog) DelayPickerDialog(media.delayMinutes, { showDelayDialog = false }, { d -> onDelayChanged(d); showDelayDialog = false })
}

@Composable
private fun DelayPickerDialog(currentDelay: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    var sel by remember { mutableStateOf(currentDelay) }
    AlertDialog(onDismissRequest = onDismiss, containerColor = Color.White,
        title = { Text("Set Delay", fontWeight = FontWeight.Bold, color = Txt, fontSize = 15.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Delay before posting this media:", color = TxtSec, fontSize = 13.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (sel > 0) sel-- }, modifier = Modifier.size(40.dp).background(Primary, RoundedCornerShape(10.dp))) { Icon(Icons.Default.Remove, "−", tint = Color.White) }
                    Text("$sel min", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Txt, modifier = Modifier.weight(1f))
                    IconButton(onClick = { if (sel < 1440) sel++ }, modifier = Modifier.size(40.dp).background(Primary, RoundedCornerShape(10.dp))) { Icon(Icons.Default.Add, "+", tint = Color.White) }
                }
                Text("Max: 24 hours (1440 min)", fontSize = 11.sp, color = TxtSec)
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(sel) }) { Text("Set", fontWeight = FontWeight.Bold, color = Primary) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TxtSec) } }
    )
}
