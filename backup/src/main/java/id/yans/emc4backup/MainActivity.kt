package id.yans.emc4backup

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import id.yans.emc4backup.data.AppCatalog
import id.yans.emc4backup.data.AppLog
import id.yans.emc4backup.data.BackupArchive
import id.yans.emc4backup.data.BackupEngine
import id.yans.emc4backup.data.BackupPrefs
import id.yans.emc4backup.data.BackupSettings
import id.yans.emc4backup.data.InstalledApp
import id.yans.emc4backup.data.ProbeStatus
import id.yans.emc4backup.service.BackupJobService
import id.yans.emc4backup.ui.FoundBackground
import id.yans.emc4backup.ui.screens.AppsScreen
import id.yans.emc4backup.ui.screens.ArchiveScreen
import id.yans.emc4backup.ui.screens.HomeScreen
import id.yans.emc4backup.ui.screens.LogScreen
import id.yans.emc4backup.ui.screens.SettingsScreen
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

class MainActivity : ComponentActivity() {

    private val notifyPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotifyPermission()
        setContent {
            val controller = remember {
                ThemeController(
                    ColorSchemeMode.Dark,
                    keyColor = Color(0xFF3DDCFF)
                )
            }
            CompositionLocalProvider(
                LocalNavigationEventDispatcherOwner provides (this as NavigationEventDispatcherOwner)
            ) {
                MiuixTheme(controller = controller) {
                    FoundBackground {
                        Box(Modifier.fillMaxSize().systemBarsPadding()) {
                            BackupRoot(onNeedNotifyPermission = { requestNotifyPermission() })
                        }
                    }
                }
            }
        }
    }

    private fun requestNotifyPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notifyPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

private enum class BackupPage {
    HOME, APPS, ARCHIVE, LOG, SETTINGS
}

@Composable
private fun BackupRoot(onNeedNotifyPermission: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf(BackupPage.HOME) }
    var settings by remember { mutableStateOf(BackupPrefs.load(context)) }
    var probe by remember { mutableStateOf(ProbeStatus()) }
    var apps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var archives by remember { mutableStateOf<List<BackupArchive>>(emptyList()) }
    var selected by remember { mutableStateOf(setOf<String>()) }
    val progress by BackupEngine.progress.collectAsStateWithLifecycle()
    val logs by AppLog.entries.collectAsStateWithLifecycle()

    fun persist(next: BackupSettings) {
        settings = next
        BackupPrefs.save(context, next)
    }

    fun refresh() {
        scope.launch {
            probe = BackupEngine.probe(context)
            apps = AppCatalog.load(context, settings.flags.includeSystemApps)
            archives = BackupEngine.listArchives(settings.backupRoot)
        }
    }

    LaunchedEffect(settings.flags.includeSystemApps, settings.backupRoot) {
        refresh()
    }

    LaunchedEffect(progress.finished, progress.running) {
        if (progress.finished && !progress.running) {
            archives = BackupEngine.listArchives(settings.backupRoot)
            apps = AppCatalog.load(context, settings.flags.includeSystemApps)
        }
    }

    BackHandler(enabled = page != BackupPage.HOME) {
        page = BackupPage.HOME
    }

    val contentModifier = Modifier.fillMaxSize()
    when (page) {
        BackupPage.HOME -> HomeScreen(
            modifier = contentModifier,
            probe = probe,
            archives = archives,
            selectedCount = selected.size,
            progress = progress,
            onRefresh = { refresh() },
            onOpenApps = { page = BackupPage.APPS },
            onOpenArchive = { page = BackupPage.ARCHIVE },
            onOpenLog = { page = BackupPage.LOG },
            onOpenSettings = { page = BackupPage.SETTINGS },
            onDismissResult = { BackupEngine.resetProgress() }
        )
        BackupPage.APPS -> AppsScreen(
            modifier = contentModifier,
            apps = apps,
            selected = selected,
            rootReady = probe.root && probe.arm64 && probe.tarReady,
            jobRunning = progress.running,
            progress = progress,
            onBack = { page = BackupPage.HOME },
            onToggle = { pkg ->
                selected = if (pkg in selected) selected - pkg else selected + pkg
            },
            onSelectVisible = { visible -> selected = selected + visible },
            onClear = { selected = emptySet() },
            onBackup = {
                if (selected.isNotEmpty() && !progress.running) {
                    onNeedNotifyPermission()
                    BackupJobService.startBackup(context, selected.toList())
                }
            }
        )
        BackupPage.ARCHIVE -> ArchiveScreen(
            modifier = contentModifier,
            archives = archives,
            jobRunning = progress.running,
            progress = progress,
            onBack = { page = BackupPage.HOME },
            onRestore = { archive, packages ->
                if (!progress.running) {
                    onNeedNotifyPermission()
                    BackupJobService.startRestore(context, archive.path, packages)
                }
            },
            onDelete = { archive ->
                scope.launch {
                    BackupEngine.deleteArchive(context, archive)
                    archives = BackupEngine.listArchives(settings.backupRoot)
                }
            },
            onRefresh = { refresh() }
        )
        BackupPage.LOG -> LogScreen(
            modifier = contentModifier,
            entries = logs,
            onBack = { page = BackupPage.HOME }
        )
        BackupPage.SETTINGS -> SettingsScreen(
            modifier = contentModifier,
            settings = settings,
            probe = probe,
            onBack = { page = BackupPage.HOME },
            onChange = { persist(it) }
        )
    }
}
