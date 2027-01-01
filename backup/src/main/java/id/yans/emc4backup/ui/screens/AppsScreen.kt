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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.yans.emc4backup.data.InstalledApp
import id.yans.emc4backup.data.JobProgress
import id.yans.emc4backup.ui.FoundSubColors
import id.yans.emc4backup.ui.FoundTopBar
import id.yans.emc4backup.ui.components.AppIcon
import id.yans.emc4backup.ui.components.JobBanner
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton

@Composable
fun AppsScreen(
    modifier: Modifier = Modifier,
    apps: List<InstalledApp>,
    selected: Set<String>,
    rootReady: Boolean,
    jobRunning: Boolean,
    progress: JobProgress,
    onBack: () -> Unit,
    onToggle: (String) -> Unit,
    onSelectVisible: (Set<String>) -> Unit,
    onClear: () -> Unit,
    onBackup: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(apps, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) apps else apps.filter {
            it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        FoundTopBar(
            title = "Pilih aplikasi",
            subtitle = "${selected.size}/${apps.size}",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            item { JobBanner(progress = progress, onDismiss = {}) }
            item {
                InputField(
                    query = query,
                    onQueryChange = { query = it },
                    onSearch = { },
                    expanded = false,
                    onExpandedChange = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    label = "Cari nama atau paket"
                )
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        text = "Pilih semua",
                        onClick = { onSelectVisible(filtered.map { it.packageName }.toSet()) }
                    )
                    TextButton(text = "Kosongkan", onClick = onClear)
                }
            }
            if (filtered.isEmpty()) {
                item {
                    Text(
                        text = "Tidak ada aplikasi yang cocok.",
                        color = FoundSubColors.Muted,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
            items(filtered, key = { it.packageName }) { app ->
                val checked = app.packageName in selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(app.packageName) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIcon(packageName = app.packageName, labelHint = app.label, size = 44.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.label, color = FoundSubColors.Text, fontSize = 17.sp, maxLines = 1)
                        Text(
                            text = app.packageName + if (app.systemApp) " · sistem" else "",
                            color = FoundSubColors.Muted,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    }
                    Checkbox(
                        state = if (checked) ToggleableState.On else ToggleableState.Off,
                        onClick = { onToggle(app.packageName) }
                    )
                }
            }
        }
        val enabled = rootReady && selected.isNotEmpty() && !jobRunning
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(50))
                .background(if (enabled) FoundSubColors.Accent else FoundSubColors.Line)
                .clickable(enabled = enabled, onClick = onBackup)
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = when {
                    !rootReady -> "Root ARM64 belum siap"
                    jobRunning -> "Backup sedang berjalan"
                    selected.isEmpty() -> "Pilih aplikasi dulu"
                    else -> "Lanjut · ${selected.size}"
                },
                color = if (enabled) FoundSubColors.Background else FoundSubColors.Muted,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
