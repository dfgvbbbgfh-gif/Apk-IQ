package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel
import com.example.ui.components.AppRoutes
import com.example.ui.components.IraqiBottomNavigationBar
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasbeehScreen
import com.example.ui.theme.AthanIraqTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: MainViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val todaySchedule by viewModel.todaySchedule.collectAsStateWithLifecycle()
            val dateSummary by viewModel.dateSummary.collectAsStateWithLifecycle()
            val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
            val nextPrayer by viewModel.nextPrayer.collectAsStateWithLifecycle()
            val quranState by viewModel.quranUiState.collectAsStateWithLifecycle()
            val audioState by viewModel.audioState.collectAsStateWithLifecycle()
            val tasbeehState by viewModel.tasbeehState.collectAsStateWithLifecycle()
            val dhikrProgress by viewModel.dhikrProgress.collectAsStateWithLifecycle()
            val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
            val isUpdatingGps by viewModel.isUpdatingGps.collectAsStateWithLifecycle()

            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route ?: AppRoutes.HOME

            val notificationPermLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
                onResult = { }
            )

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            LaunchedEffect(statusMessage) {
                val msg = statusMessage
                if (!msg.isNullOrBlank()) {
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearStatusMessage()
                }
            }

            AthanIraqTheme(
                themeMode = settings.themeMode,
                fontSizeOption = settings.fontSizeOption
            ) {
                val navigateTopTab: (String) -> Unit = { route ->
                    navController.navigate(route) {
                        popUpTo(AppRoutes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        IraqiBottomNavigationBar(
                            currentRoute = currentRoute,
                            onNavigate = navigateTopTab
                        )
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.HOME,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable(AppRoutes.HOME) {
                            HomeScreen(
                                settings = settings,
                                schedule = todaySchedule,
                                dateSummary = dateSummary,
                                clockPair = viewModel.formattedCurrentClock(),
                                nowMillis = nowMillis,
                                nextPrayer = nextPrayer,
                                formatRemaining = viewModel::formatRemainingForEntry,
                                onOpenSettings = { navController.navigate(AppRoutes.SETTINGS) },
                                onToggleMasterAlarm = viewModel::setMasterAlarmEnabled,
                                onTogglePrayerAlarm = viewModel::setPrayerAlarmEnabled,
                                onChangePreAthanMinutes = viewModel::setPreAthanMinutes,
                                onTestAthan = viewModel::triggerTestAthan,
                                onStopAthan = viewModel::stopTestAthan
                            )
                        }

                        composable(AppRoutes.CALENDAR) {
                            CalendarScreen(dateSummary = dateSummary)
                        }

                        composable(AppRoutes.QURAN) {
                            QuranScreen(
                                quranState = quranState,
                                audioState = audioState,
                                fontSizeOption = settings.fontSizeOption,
                                onOpenSurah = viewModel::openSurah,
                                onCloseSurah = viewModel::closeSurah,
                                onPlaySurahAudio = viewModel::playSurahAudio,
                                onTogglePlayPause = viewModel.audioPlayer::togglePlayPause,
                                onStopAudio = viewModel.audioPlayer::stop,
                                onSeekAudio = viewModel.audioPlayer::seekTo,
                                onSelectReciter = viewModel::selectQuranReciter
                            )
                        }

                        composable(AppRoutes.QIBLA) {
                            QiblaScreen(
                                settings = settings,
                                qiblaBearingDeg = viewModel.getQiblaBearing(),
                                distanceKm = viewModel.getDistanceToMakkahKm()
                            )
                        }

                        composable(AppRoutes.MORE) {
                            MoreScreen(onNavigate = { route -> navController.navigate(route) })
                        }

                        composable(AppRoutes.ADHKAR) {
                            AdhkarScreen(
                                dhikrProgress = dhikrProgress,
                                onIncrementDhikr = viewModel::incrementDhikr,
                                onResetAll = viewModel::resetAllDhikr,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.TASBEEH) {
                            TasbeehScreen(
                                tasbeehState = tasbeehState,
                                onIncrement = viewModel::incrementTasbeeh,
                                onResetCurrent = viewModel::resetTasbeehCurrent,
                                onSelectPhrase = viewModel::selectTasbeehPhrase,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.DUAS) {
                            DuasScreen(
                                onBack = { navController.popBackStack() },
                                onCopied = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                            )
                        }

                        composable(AppRoutes.SETTINGS) {
                            val app = application as AthanIraqApp
                            SettingsScreen(
                                settings = settings,
                                audioState = audioState,
                                isUpdatingGps = isUpdatingGps,
                                canScheduleExactAlarms = app.alarmScheduler.canScheduleExactAlarms(),
                                onSelectCity = viewModel::selectCity,
                                onRequestGpsLocation = viewModel::updateLocationFromGps,
                                onSelectMethod = viewModel::setCalculationMethod,
                                onSelectMadhhab = viewModel::setAsrMadhhab,
                                onChangePreAthanMinutes = viewModel::setPreAthanMinutes,
                                onToggleDailyRepeat = viewModel::setDailyRepeatEnabled,
                                onSelectMuadhin = viewModel::setMuadhinVoice,
                                onPreviewMuadhin = viewModel.audioPlayer::previewMuadhin,
                                onSelectAlertTone = viewModel::setAlertTone,
                                onPreviewAlertTone = viewModel.audioPlayer::playAlertTone,
                                onStopAudioPreview = viewModel.audioPlayer::stop,
                                onTestFullAthan = viewModel::triggerTestAthan,
                                onSelectThemeMode = viewModel::setThemeMode,
                                onSelectFontSize = viewModel::setFontSizeOption,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
