package com.sonora.audio

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sonora.audio.ui.screens.CustomizationScreen
import com.sonora.audio.ui.screens.EqualizerScreen
import com.sonora.audio.ui.screens.HomeScreen
import com.sonora.audio.ui.screens.NowPlayingScreen
import com.sonora.audio.ui.screens.PresetsScreen
import com.sonora.audio.ui.screens.SettingsScreen
import com.sonora.audio.ui.screens.TwsStudioScreen
import com.sonora.audio.ui.screens.VisualizerScreen
import com.sonora.audio.ui.theme.SonoraBackdrop
import com.sonora.audio.ui.theme.SonoraColors
import com.sonora.audio.ui.theme.SonoraTheme
import com.sonora.audio.viewmodel.SonoraViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SonoraViewModel by viewModels()

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.startForegroundEngine()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestRuntimePermissions()

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            SonoraTheme(themeConfig = state.theme) {
                SonoraAppShell(viewModel = viewModel, state = state)
            }
        }
    }

    private fun requestRuntimePermissions() {
        val perms = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms += Manifest.permission.POST_NOTIFICATIONS
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            perms += Manifest.permission.BLUETOOTH_CONNECT
        }
        permissionLauncher.launch(perms.toTypedArray())
    }
}

@Composable
private fun SonoraAppShell(
    viewModel: SonoraViewModel,
    state: com.sonora.audio.model.SonoraUiState
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "home"
    val showBottomBar = currentRoute in listOf("home", "equalizer", "tws", "themes", "settings")

    val tabOrder = listOf("home", "equalizer", "tws", "themes", "settings")

    fun goTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun go(route: String) {
        if (route in tabOrder) goTab(route)
        else navController.navigate(route) { launchSingleTop = true }
    }

    SonoraBackdrop(theme = state.theme) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                if (showBottomBar) {
                    SonoraBottomBar(
                        currentRoute = currentRoute,
                        accent = state.theme.accentColor,
                        onSelect = { go(it) }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = "home",
                    enterTransition = {
                        val fromIdx = tabOrder.indexOf(initialState.destination.route)
                        val toIdx = tabOrder.indexOf(targetState.destination.route)
                        if (fromIdx != -1 && toIdx != -1 && fromIdx != toIdx) {
                            val dir = if (toIdx > fromIdx) AnimatedContentTransitionScope.SlideDirection.Start
                                else AnimatedContentTransitionScope.SlideDirection.End
                            slideIntoContainer(
                                towards = dir,
                                animationSpec = tween(260, easing = FastOutSlowInEasing),
                                initialOffset = { (it * 0.22f).toInt() }
                            ) + fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                scaleIn(initialScale = 0.97f, animationSpec = tween(260, easing = FastOutSlowInEasing))
                        } else {
                            slideIntoContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                                animationSpec = tween(250, easing = FastOutSlowInEasing),
                                initialOffset = { (it * 0.18f).toInt() }
                            ) + fadeIn(tween(210))
                        }
                    },
                    exitTransition = {
                        val fromIdx = tabOrder.indexOf(initialState.destination.route)
                        val toIdx = tabOrder.indexOf(targetState.destination.route)
                        if (fromIdx != -1 && toIdx != -1 && fromIdx != toIdx) {
                            val dir = if (toIdx > fromIdx) AnimatedContentTransitionScope.SlideDirection.Start
                                else AnimatedContentTransitionScope.SlideDirection.End
                            slideOutOfContainer(
                                towards = dir,
                                animationSpec = tween(220, easing = FastOutSlowInEasing),
                                targetOffset = { (it * 0.14f).toInt() }
                            ) + fadeOut(tween(180)) +
                                scaleOut(targetScale = 0.98f, animationSpec = tween(220))
                        } else {
                            fadeOut(tween(180)) + scaleOut(targetScale = 0.98f, animationSpec = tween(200))
                        }
                    },
                    popEnterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(250, easing = FastOutSlowInEasing),
                            initialOffset = { (it * 0.18f).toInt() }
                        ) + fadeIn(tween(210))
                    },
                    popExitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(220, easing = FastOutSlowInEasing),
                            targetOffset = { (it * 0.20f).toInt() }
                        ) + fadeOut(tween(180))
                    }
                ) {
                    composable("home") {
                        HomeScreen(
                            state = state,
                            onNavigate = { go(it) },
                            onBannerStyleChange = { idx ->
                                viewModel.updateThemeConfig { it.copy(bannerStyleIndex = idx) }
                            },
                            onTogglePlayPause = viewModel::mediaPlayPause,
                            onSkipNext = viewModel::mediaNext
                        )
                    }
                    composable("equalizer") {
                        EqualizerScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onToggleMaster = viewModel::toggleMaster,
                            onSelectBandCount = viewModel::setBandCount,
                            onBandGainChange = viewModel::setBandGain,
                            onMorphGains = viewModel::setAllBandGains,
                            onPreampChange = viewModel::setPreamp,
                            onToggleBassBoost = viewModel::toggleBassBoost,
                            onBassStrengthChange = viewModel::setBassBoostStrength,
                            onToggleVirtualizer = viewModel::toggleVirtualizer,
                            onVirtualizerStrengthChange = viewModel::setVirtualizerStrength,
                            onReset = viewModel::resetEq,
                            onSavePreset = viewModel::saveCustomPreset,
                            onOpenPresets = { go("presets") }
                        )
                    }
                    composable("visualizer") {
                        VisualizerScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onOpenSettings = { go("settings") },
                            onModeChange = viewModel::setVisualizerMode,
                            onHueChange = viewModel::setVisualizerHue,
                            onSpeedChange = viewModel::setVisualizerSpeed,
                            onSensitivityChange = viewModel::setVisualizerSensitivity
                        )
                    }
                    composable("now_playing") {
                        NowPlayingScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onPlayPause = viewModel::mediaPlayPause,
                            onNext = viewModel::mediaNext,
                            onPrev = viewModel::mediaPrevious,
                            onSeek = viewModel::mediaSeek,
                            onToggleBassBoost = viewModel::toggleBassBoost,
                            onOpenEq = { go("equalizer") }
                        )
                    }
                    composable("tws") {
                        TwsStudioScreen(
                            state = state,
                            onSelectQuickMode = viewModel::applyTwsQuickMode,
                            onApplyTwsProfile = viewModel::applyTwsProfile,
                            onResetToNormal = viewModel::resetTwsToNormal,
                            onOpenEq = { go("equalizer") }
                        )
                    }
                    composable("themes") {
                        CustomizationScreen(
                            state = state,
                            onUpdateTheme = viewModel::updateThemeConfig,
                            onResetTheme = viewModel::resetThemeToDefault,
                            onSaveTheme = viewModel::saveThemeNow
                        )
                    }
                    composable("presets") {
                        PresetsScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onApplyPreset = viewModel::applyPreset,
                            onCreateCustomPreset = viewModel::saveCustomPreset,
                            onExportShortCode = viewModel::exportShortPresetCode,
                            onImportShortCode = viewModel::importShortPresetCode
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onToggleGlobalMix = viewModel::setGlobalMixFallback,
                            onToggleLimiter = viewModel::toggleLimiter,
                            onToggleAutoTws = viewModel::setAutoApplyTws,
                            onTogglePersistentNotification = viewModel::setPersistentNotification,
                            onExportJson = viewModel::exportBackupJson,
                            onImportJson = viewModel::importBackupJson,
                            onNavigate = { go(it) }
                        )
                    }
                }
            }
        }
    }
}

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

@Composable
private fun SonoraBottomBar(
    currentRoute: String,
    accent: Color,
    onSelect: (String) -> Unit
) {
    val tabs = listOf(
        NavTab("home", "Home", Icons.Rounded.Home),
        NavTab("equalizer", "EQ", Icons.Rounded.Equalizer),
        NavTab("tws", "Studio", Icons.Rounded.Headphones),
        NavTab("themes", "Themes", Icons.Rounded.Palette),
        NavTab("settings", "Settings", Icons.Rounded.Settings)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xEE08090E))
            .border(0.8.dp, SonoraColors.Hairline)
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { tab ->
            val selected = currentRoute == tab.route
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelect(tab.route) }
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 3.dp)
                        .size(width = 18.dp, height = 2.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) accent else Color.Transparent)
                )
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    tint = if (selected) accent else SonoraColors.TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = tab.label,
                    color = if (selected) Color.White else SonoraColors.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}
