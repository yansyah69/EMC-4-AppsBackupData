package id.yans.emc4backup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.yans.emc4backup.BuildConfig
import id.yans.emc4backup.data.BackupArchive
import id.yans.emc4backup.data.JobProgress
import id.yans.emc4backup.data.ProbeStatus
import id.yans.emc4backup.ui.FoundPanel
import id.yans.emc4backup.ui.FoundSubColors
import id.yans.emc4backup.ui.FoundTopBar
import id.yans.emc4backup.ui.components.AppIcon
import id.yans.emc4backup.ui.components.JobBanner
import top.yukonga.miuix.kmp.basic.Text
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    probe: ProbeStatus,
    archives: List<BackupArchive>,
    selectedCount: Int,
    progress: JobProgress,
    onRefresh: () -> Unit,
    onOpenApps: () -> Unit,
    onOpenArchive: () -> Unit,
    onOpenLog: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismissResult: () -> Unit
) {
    val last = archives.firstOrNull()
    val ready = probe.root && probe.arm64 && probe.tarReady

    Column(modifier = modifier.fillMaxSize()) {
        FoundTopBar(
            title = "Found Sub",
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(FoundSubColors.AccentSoft)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = BuildConfig.VERSION_NAME,
                            color = FoundSubColors.Accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenSettings),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⚙", color = FoundSubColors.Text, fontSize = 20.sp)
                    }
                }
            }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp)
        ) {
            item { JobBanner(progress = progress, onDismiss = onDismissResult) }
            item {
                Text(
                    text = "Ringkasan",
                    color = FoundSubColors.Text,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(top = 8.dp, bottom = 10.dp)
                )
            }
            item {
                FoundPanel(modifier = Modifier.fillMaxWidth()) {
                    Text("Backup terakhir", color = FoundSubColors.Muted, fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (last == null) "Belum ada" else formatTime(last.createdAt),
                        color = FoundSubColors.Text,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (last == null) {
                            "Pilih aplikasi, lalu jalankan backup."
                        } else {
                            "${last.appCount} aplikasi · ${formatBytes(last.bytes)}"
                        },
                        color = FoundSubColors.Muted,
                        fontSize = 13.sp
                    )
                    if (last != null && last.apps.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            last.apps.take(6).forEach { app ->
                                AppIcon(
                                    packageName = app.packageName,
                                    labelHint = app.label.ifBlank { app.packageName },
                                    size = 32.dp
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
            item {
                FoundPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onRefresh)
                ) {
                    Text("Perangkat", color = FoundSubColors.Muted, fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (ready) "Siap dipakai" else "Belum siap",
                        color = FoundSubColors.Text,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(probe.message, color = FoundSubColors.Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusChip("Root", probe.root)
                        StatusChip("ARM64", probe.arm64)
                        StatusChip("Engine", probe.engine.isNotBlank())
                    }
                }
            }
            item {
                Text(
                    text = "Aksi cepat",
                    color = FoundSubColors.Text,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(top = 18.dp, bottom = 10.dp)
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionTile(
                        modifier = Modifier.weight(1f),
                        title = if (selectedCount > 0) "Backup $selectedCount" else "Backup aplikasi",
                        color = FoundSubColors.Pink,
                        onClick = onOpenApps
                    )
                    ActionTile(
                        modifier = Modifier.weight(1f),
                        title = "Restore",
                        color = FoundSubColors.Yellow,
                        onClick = onOpenArchive
                    )
                }
            }
            item { Spacer(Modifier.height(10.dp)) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionTile(
                        modifier = Modifier.weight(1f),
                        title = "Arsip",
                        color = FoundSubColors.Lilac,
                        onClick = onOpenArchive
                    )
                    ActionTile(
                        modifier = Modifier.weight(1f),
                        title = "Log",
                        color = FoundSubColors.Peach,
                        onClick = onOpenLog
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChip(label: String, ok: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(FoundSubColors.CardSoft)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (ok) FoundSubColors.Ok else FoundSubColors.Danger)
        )
        Spacer(Modifier.width(6.dp))
        Text(label, color = FoundSubColors.Text, fontSize = 12.sp)
    }
}

@Composable
private fun ActionTile(
    modifier: Modifier,
    title: String,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    FoundPanel(
        modifier = modifier
            .height(84.dp)
            .clickable(onClick = onClick),
        color = color,
        contentPadding = PaddingValues(16.dp)
    ) {
        Text(title, color = FoundSubColors.Text, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

internal fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format(Locale.US, "%.1f MB", mb)
    return String.format(Locale.US, "%.2f GB", mb / 1024.0)
}

internal fun formatTime(epochSec: Long): String {
    if (epochSec <= 0L) return "-"
    return SimpleDateFormat("dd MMM yyyy HH:mm", Locale("id", "ID")).format(Date(epochSec * 1000L))
}
