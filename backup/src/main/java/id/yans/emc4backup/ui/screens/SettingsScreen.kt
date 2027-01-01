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
import id.yans.emc4backup.data.BackupSettings
import id.yans.emc4backup.data.ProbeStatus
import id.yans.emc4backup.data.SpeedMode
import id.yans.emc4backup.ui.FoundHeader
import id.yans.emc4backup.ui.FoundPanel
import id.yans.emc4backup.ui.FoundSubColors
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    settings: BackupSettings,
    probe: ProbeStatus,
    onChange: (BackupSettings) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        FoundHeader(
            title = "Setelan",
            subtitle = "Kecepatan, cakupan data, dan stabilitas"
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Text(
                    text = "Mode kecepatan",
                    color = FoundSubColors.Muted,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
            item {
                FoundPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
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
                    color = FoundSubColors.Muted,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
            item {
                FoundPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    SwitchPreference(
                        title = "Sertakan APK",
                        summary = "Pasang ulang aplikasi jika belum ada saat restore",
                        checked = settings.flags.includeApk,
                        onCheckedChange = {
                            onChange(settings.copy(flags = settings.flags.copy(includeApk = it)))
                        }
                    )
                    SwitchPreference(
                        title = "Sertakan cache",
                        summary = "Cache tidak dibutuhkan untuk menjaga sesi login",
                        checked = settings.flags.includeCache,
                        onCheckedChange = {
                            onChange(settings.copy(flags = settings.flags.copy(includeCache = it)))
                        }
                    )
                    SwitchPreference(
                        title = "Data eksternal",
                        summary = "Android/data milik aplikasi",
                        checked = settings.flags.includeExternal,
                        onCheckedChange = {
                            onChange(settings.copy(flags = settings.flags.copy(includeExternal = it)))
                        }
                    )
                    SwitchPreference(
                        title = "File OBB",
                        summary = "Paket ekspansi game",
                        checked = settings.flags.includeObb,
                        onCheckedChange = {
                            onChange(settings.copy(flags = settings.flags.copy(includeObb = it)))
                        }
                    )
                    SwitchPreference(
                        title = "Media aplikasi",
                        summary = "Android/media",
                        checked = settings.flags.includeMedia,
                        onCheckedChange = {
                            onChange(settings.copy(flags = settings.flags.copy(includeMedia = it)))
                        }
                    )
                    SwitchPreference(
                        title = "Tampilkan aplikasi sistem",
                        summary = "Hati-hati: restore aplikasi sistem bisa mengganggu ROM",
                        checked = settings.flags.includeSystemApps,
                        onCheckedChange = {
                            onChange(settings.copy(flags = settings.flags.copy(includeSystemApps = it)))
                        }
                    )
                }
            }

            item {
                Text(
                    text = "Stabilitas",
                    color = FoundSubColors.Muted,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
            item {
                FoundPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "Aplikasi dihentikan sebelum backup dan restore. Data login ditulis kembali ke folder aplikasi yang sama.",
                        color = FoundSubColors.Text
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Arsip baru masuk ke penyimpanan Found Sub. Cadangan lama tetap bisa dipulihkan.",
                        color = FoundSubColors.Muted
                    )
                    Text(
                        text = "Engine ${probe.engine.ifBlank { "1.1.3" }} · ARM64",
                        color = FoundSubColors.Muted
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Setelah factory reset, sebagian aplikasi yang memakai Android Keystore tetap meminta masuk ulang karena kunci perangkat ikut terhapus.",
                        color = FoundSubColors.Muted
                    )
                }
            }
        }
    }
}
