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
import androidx.compose.ui.unit.dp
import id.yans.emc4backup.data.BackupArchive
import id.yans.emc4backup.data.JobProgress
import id.yans.emc4backup.data.ProbeStatus
import id.yans.emc4backup.ui.FoundHeader
import id.yans.emc4backup.ui.FoundPanel
import id.yans.emc4backup.ui.FoundSubColors
import id.yans.emc4backup.ui.components.AppIcon
import id.yans.emc4backup.ui.components.JobBanner
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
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
    onDismissResult: () -> Unit
) {
    val last = archives.firstOrNull()
    val ready = probe.root && probe.arm64 && probe.tarReady

    Column(modifier = modifier.fillMaxSize()) {
        FoundHeader(
            title = "Found Sub",
            subtitle = if (ready) "Cadangan data aplikasi, siap dipakai" else "Menunggu root ARM64"
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item { JobBanner(progress = progress, onDismiss = onDismissResult) }

            item {
                FoundPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        text = if (ready) "Sistem siap" else "Belum siap",
                        color = if (ready) FoundSubColors.Ok else FoundSubColors.Magenta
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(text = probe.message, color = FoundSubColors.Muted)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusChip("Root", probe.root)
                        StatusChip("ARM64", probe.arm64)
                        StatusChip(probe.engine.ifBlank { "Engine" }, probe.engine.isNotBlank())
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(text = "Periksa ulang", onClick = onRefresh)
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActionTile(
                        modifier = Modifier.weight(1f),
                        title = if (selectedCount > 0) "Backup $selectedCount" else "Backup",
                        summary = if (selectedCount > 0) "Aplikasi terpilih" else "Pilih aplikasi",
                        accent = FoundSubColors.Cyan,
                        onClick = onOpenApps
                    )
                    ActionTile(
                        modifier = Modifier.weight(1f),
                        title = "Restore",
                        summary = "${archives.size} arsip",
                        accent = FoundSubColors.Magenta,
                        onClick = onOpenArchive
                    )
                }
            }

            item {
                Text(
                    text = "Arsip terakhir",
                    color = FoundSubColors.Muted,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
            item {
                FoundPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable(onClick = onOpenArchive)
                ) {
                    if (last == null) {
                        Text("Belum ada cadangan", color = FoundSubColors.Text)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Pilih aplikasi, lalu jalankan backup.",
                            color = FoundSubColors.Muted
                        )
                    } else {
                        Text(last.id, color = FoundSubColors.Text)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${last.appCount} aplikasi · ${formatBytes(last.bytes)} · ${formatTime(last.createdAt)}",
                            color = FoundSubColors.Muted
                        )
                        if (last.apps.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                last.apps.take(6).forEach { app ->
                                    AppIcon(
                                        packageName = app.packageName,
                                        labelHint = app.label.ifBlank { app.packageName },
                                        size = 36.dp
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

@Composable
private fun StatusChip(label: String, ok: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(FoundSubColors.PanelRaised)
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
        Text(label, color = FoundSubColors.Text)
    }
}

@Composable
private fun ActionTile(
    modifier: Modifier,
    title: String,
    summary: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    FoundPanel(
        modifier = modifier
            .height(118.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(accent)
        )
        Spacer(Modifier.height(14.dp))
        Text(text = title, color = FoundSubColors.Text)
        Spacer(Modifier.height(6.dp))
        Text(text = summary, color = FoundSubColors.Muted)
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
