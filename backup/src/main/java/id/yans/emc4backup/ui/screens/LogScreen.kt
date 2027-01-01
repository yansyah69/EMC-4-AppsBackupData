package id.yans.emc4backup.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import id.yans.emc4backup.data.AppLog
import id.yans.emc4backup.data.LogEntry
import id.yans.emc4backup.ui.FoundHeader
import id.yans.emc4backup.ui.FoundPanel
import id.yans.emc4backup.ui.FoundSubColors
import id.yans.emc4backup.ui.components.AppIcon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton

@Composable
fun LogScreen(
    modifier: Modifier = Modifier,
    entries: List<LogEntry>
) {
    val clipboard = LocalClipboardManager.current
    val newestFirst = remember(entries) { entries.asReversed() }

    Column(modifier = modifier.fillMaxSize()) {
        FoundHeader(
            title = "Log",
            subtitle = "${entries.size} catatan"
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                text = "Salin",
                onClick = { clipboard.setText(AnnotatedString(AppLog.exportText())) }
            )
            TextButton(
                text = "Kosongkan",
                onClick = { AppLog.clear() }
            )
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            if (newestFirst.isEmpty()) {
                item {
                    FoundPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text("Belum ada log", color = FoundSubColors.Text)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Setiap backup, restore, dan error akan tercatat di sini.",
                            color = FoundSubColors.Muted
                        )
                    }
                }
            }
            items(newestFirst, key = { "${it.timestamp}-${it.action}-${it.packageName}-${it.message.hashCode()}" }) { entry ->
                LogRow(entry)
            }
        }
    }
}

@Composable
private fun LogRow(entry: LogEntry) {
    val accent = when (entry.level) {
        "ERROR", "CRASH" -> FoundSubColors.Danger
        "WARN" -> FoundSubColors.Magenta
        else -> FoundSubColors.Cyan
    }
    FoundPanel(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(42.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent)
            )
            Spacer(Modifier.width(10.dp))
            if (entry.packageName.isNotBlank()) {
                AppIcon(
                    packageName = entry.packageName,
                    labelHint = entry.label.ifBlank { entry.packageName },
                    size = 36.dp
                )
                Spacer(Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.label.ifBlank { entry.action },
                    color = FoundSubColors.Text,
                    maxLines = 1
                )
                Text(
                    text = "${entry.formattedTime()} · ${entry.level} · ${entry.action}",
                    color = accent
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = entry.message,
                    color = FoundSubColors.Muted
                )
            }
        }
    }
}
