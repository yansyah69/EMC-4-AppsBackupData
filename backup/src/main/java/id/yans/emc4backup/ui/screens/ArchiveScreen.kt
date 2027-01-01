package id.yans.emc4backup.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.yans.emc4backup.data.BackupArchive
import id.yans.emc4backup.data.JobProgress
import id.yans.emc4backup.ui.FoundPanel
import id.yans.emc4backup.ui.FoundSubColors
import id.yans.emc4backup.ui.FoundTopBar
import id.yans.emc4backup.ui.components.AppIcon
import id.yans.emc4backup.ui.components.JobBanner
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.overlay.OverlayDialog

@Composable
fun ArchiveScreen(
    modifier: Modifier = Modifier,
    archives: List<BackupArchive>,
    jobRunning: Boolean,
    progress: JobProgress,
    onBack: () -> Unit,
    onRestore: (BackupArchive, List<String>) -> Unit,
    onDelete: (BackupArchive) -> Unit,
    onRefresh: () -> Unit
) {
    var pendingRestore by remember { mutableStateOf<BackupArchive?>(null) }
    var pendingDelete by remember { mutableStateOf<BackupArchive?>(null) }
    val restoreSummary = pendingRestore?.let {
        "Data ${it.appCount} aplikasi akan dikembalikan. Aplikasi dihentikan dulu agar sesi login tetap utuh."
    } ?: "Data aplikasi akan dikembalikan dari arsip ini."
    val deleteSummary = pendingDelete?.id ?: "Arsip ini akan dihapus."

    Column(modifier = modifier.fillMaxSize()) {
        FoundTopBar(
            title = "Restore",
            subtitle = "${archives.size} cadangan tersimpan",
            onBack = onBack,
            trailing = { TextButton(text = "Muat", onClick = onRefresh) }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp)
        ) {
            item { JobBanner(progress = progress, onDismiss = {}) }
            if (archives.isEmpty()) {
                item {
                    FoundPanel(modifier = Modifier.fillMaxWidth()) {
                        Text("Belum ada arsip", color = FoundSubColors.Text, fontSize = 18.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("Hasil backup Found Sub tersimpan di perangkat ini.", color = FoundSubColors.Muted)
                    }
                }
            }
            items(archives, key = { it.path }) { archive ->
                FoundPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    color = FoundSubColors.CardSoft
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(formatTime(archive.createdAt), color = FoundSubColors.Text, fontSize = 18.sp)
                            Text(archive.id, color = FoundSubColors.Muted, maxLines = 1)
                        }
                        Text(formatBytes(archive.bytes), color = FoundSubColors.Accent)
                    }
                    Spacer(Modifier.height(12.dp))
                    if (archive.apps.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(archive.apps, key = { it.packageName }) { app ->
                                AppIcon(
                                    packageName = app.packageName,
                                    labelHint = app.label.ifBlank { app.packageName },
                                    size = 36.dp
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = archive.apps.joinToString(", ") { it.label.ifBlank { it.packageName } },
                            color = FoundSubColors.Muted,
                            maxLines = 2
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { pendingRestore = archive },
                            enabled = !jobRunning,
                            colors = ButtonDefaults.buttonColorsPrimary(),
                            modifier = Modifier.weight(1f)
                        ) { Text("Restore") }
                        Button(
                            onClick = { pendingDelete = archive },
                            enabled = !jobRunning,
                            modifier = Modifier.weight(1f)
                        ) { Text("Hapus") }
                    }
                }
            }
        }
    }

    OverlayDialog(
        title = "Pulihkan cadangan?",
        summary = restoreSummary,
        show = pendingRestore != null,
        onDismissRequest = { pendingRestore = null }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(text = "Batal", onClick = { pendingRestore = null }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(4.dp))
            TextButton(
                text = "Restore",
                onClick = {
                    val archive = pendingRestore
                    pendingRestore = null
                    if (archive != null) onRestore(archive, archive.apps.map { it.packageName })
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.textButtonColorsPrimary()
            )
        }
    }

    OverlayDialog(
        title = "Hapus arsip?",
        summary = deleteSummary,
        show = pendingDelete != null,
        onDismissRequest = { pendingDelete = null }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(text = "Batal", onClick = { pendingDelete = null }, modifier = Modifier.weight(1f))
            TextButton(
                text = "Hapus",
                onClick = {
                    val archive = pendingDelete
                    pendingDelete = null
                    if (archive != null) onDelete(archive)
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.textButtonColorsPrimary()
            )
        }
    }
}
