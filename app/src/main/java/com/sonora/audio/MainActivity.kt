package com.sonora.audio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sonora.audio.audio.SonoraAudioEngine
import com.sonora.audio.player.MediaStoreScanner
import com.sonora.audio.player.PlayerViewModel
import com.sonora.audio.ui.EffectsTab
import com.sonora.audio.ui.EqualizerTab
import com.sonora.audio.ui.HomeTab
import com.sonora.audio.ui.PlayerTab
import com.sonora.audio.ui.PresetsTab
import com.sonora.audio.ui.SettingsSheetContent
import com.sonora.audio.ui.VisualizerTab
import com.sonora.audio.ui.theme.AccentPalette
import com.sonora.audio.ui.theme.LocalSonoraColors
import com.sonora.audio.ui.theme.SonoraTheme
import com.sonora.audio.ui.theme.SurfaceMode

private data class NavTab(val label: String, val icon: ImageVector)

private val NAV_TABS = listOf(
    NavTab("Home", Icons.Rounded.Home),
    NavTab("EQ", Icons.Rounded.GraphicEq),
    NavTab("FX", Icons.Rounded.Tune),
    NavTab("Presets", Icons.Rounded.AutoAwesome),
    NavTab("Viz", Icons.Rounded.Equalizer),
    NavTab("Player", Icons.Rounded.MusicNote)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SonoraRoot() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SonoraRoot() {
    val context = LocalContext.current
    val playerVm: PlayerViewModel = viewModel()
    val dspState by SonoraAudioEngine.state.collectAsStateWithLifecycle()
    val playerState by playerVm.state.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var surfaceMode by remember { mutableStateOf(SurfaceMode.DARK) }
    var accentPalette by remember { mutableStateOf(AccentPalette.CYAN) }
    var batterySaver by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    val audioPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> playerVm.onPermissionResult(granted) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    SonoraTheme(surfaceMode = surfaceMode, accentPalette = accentPalette) {
        val c = LocalSonoraColors.current
        Scaffold(
            containerColor = c.background,
            bottomBar = {
                NavigationBar(containerColor = c.surface) {
                    NAV_TABS.forEachIndexed { idx, tab ->
                        NavigationBarItem(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            icon = { Icon(tab.icon, tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(c.background)
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                when (selectedTab) {
                    0 -> HomeTab(
                        dsp = dspState,
                        player = playerState,
                        onOpenSettings = { showSettings = true },
                        onGoPlayer = { selectedTab = 5 },
                        onTogglePlay = playerVm::togglePlayPause,
                        onNext = playerVm::skipNext
                    )
                    1 -> EqualizerTab(dsp = dspState)
                    2 -> EffectsTab(dsp = dspState)
                    3 -> PresetsTab(dsp = dspState)
                    4 -> VisualizerTab(batterySaver = batterySaver)
                    5 -> PlayerTab(
                        state = playerState,
                        onRequestPermission = { audioPermLauncher.launch(MediaStoreScanner.requiredPermission()) },
                        onRefresh = playerVm::refreshLibrary,
                        onPlayAt = playerVm::playTrackAt,
                        onTogglePlay = playerVm::togglePlayPause,
                        onNext = playerVm::skipNext,
                        onPrev = playerVm::skipPrev,
                        onSeek = playerVm::seekTo,
                        onShuffle = playerVm::toggleShuffle,
                        onRepeat = playerVm::toggleRepeatOne,
                        onSpeed = playerVm::cycleSpeed
                    )
                }
            }

            if (showSettings) {
                ModalBottomSheet(
                    onDismissRequest = { showSettings = false },
                    containerColor = c.surfaceElevated
                ) {
                    SettingsSheetContent(
                        surfaceMode = surfaceMode,
                        accentPalette = accentPalette,
                        batterySaver = batterySaver,
                        onSurfaceChange = { surfaceMode = it },
                        onAccentChange = { accentPalette = it },
                        onBatterySaverChange = { batterySaver = it }
                    )
                }
            }
        }
    }
}
