package id.yans.emc4backup.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.yans.emc4backup.data.BackupSettings
import id.yans.emc4backup.data.ProbeStatus
import id.yans.emc4backup.data.SpeedMode
import id.yans.emc4backup.ui.FoundPanel
import id.yans.emc4backup.ui.FoundSubColors
import id.yans.emc4backup.ui.FoundTopBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    settings: BackupSettings,
    probe: ProbeStatus,
    onBack: () -> Unit,
    onChange: (BackupSettings) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        FoundTopBar(title = "Setelan", subtitle = "Backup, restore, dan tampilan", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)
        ) {
            item {
                Text(
                    text = "Backup",
                    color = FoundSubColors.Accent,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            item {
                FoundPanel(
                    modifier = Modifier.fillMaxWidth(),
                    color = FoundSubColors.CardSoft,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    RadioButtonPreference(
                        title = SpeedMode.KILAT.label,
                        selected = settings.speedMode == SpeedMode.KILAT,
                        onClick = { onChange(settings.copy(speedMode = SpeedMode.KILAT)) },
                        summary = SpeedMode.KILAT.summary
                    )
                    RadioButtonPreference(
                        title = SpeedMode.TURBO.label,
                        selected = settings.speedMode == SpeedMode.TURBO,
                        onClick = { onChange(settings.copy(speedMode = SpeedMode.TURBO)) },
                        summary = SpeedMode.TURBO.summary
                    )
                }
            }
            item {
                Text(
                    text = "Cakupan data",
                    color = FoundSubColors.Accent,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
            }
            item {
                FoundPanel(
                    modifier = Modifier.fillMaxWidth(),
                    color = FoundSubColors.CardSoft,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    SwitchPreference(
                        title = "Sertakan APK",
                        summary = "Pasang ulang aplikasi jika belum ada saat restore",
                        checked = settings.flags.includeApk,
                        onCheckedChange = { onChange(settings.copy(flags = settings.flags.copy(includeApk = it))) }
                    )
                    SwitchPreference(
                        title = "Sertakan cache",
                        summary = "Cache tidak dibutuhkan untuk menjaga sesi login",
                        checked = settings.flags.includeCache,
                        onCheckedChange = { onChange(settings.copy(flags = settings.flags.copy(includeCache = it))) }
                    )
                    SwitchPreference(
                        title = "Data eksternal",
                        summary = "Android/data milik aplikasi",
                        checked = settings.flags.includeExternal,
                        onCheckedChange = { onChange(settings.copy(flags = settings.flags.copy(includeExternal = it))) }
                    )
                    SwitchPreference(
                        title = "File OBB",
                        summary = "Paket ekspansi game",
                        checked = settings.flags.includeObb,
                        onCheckedChange = { onChange(settings.copy(flags = settings.flags.copy(includeObb = it))) }
                    )
                    SwitchPreference(
                        title = "Media aplikasi",
                        summary = "Android/media",
                        checked = settings.flags.includeMedia,
                        onCheckedChange = { onChange(settings.copy(flags = settings.flags.copy(includeMedia = it))) }
                    )
                    SwitchPreference(
                        title = "Tampilkan aplikasi sistem",
                        summary = "Hati-hati: restore aplikasi sistem bisa mengganggu ROM",
                        checked = settings.flags.includeSystemApps,
                        onCheckedChange = { onChange(settings.copy(flags = settings.flags.copy(includeSystemApps = it))) }
                    )
                }
            }
            item {
                Spacer(Modifier.height(16.dp))
                FoundPanel(modifier = Modifier.fillMaxWidth(), color = FoundSubColors.Card) {
                    Text("Found Sub menjaga folder data aplikasi saat restore.", color = FoundSubColors.Text)
                    Spacer(Modifier.height(6.dp))
                    Text("Engine ${probe.engine.ifBlank { "1.1.3" }} · ARM64", color = FoundSubColors.Muted)
                }
            }
        }
    }
}
