package com.example

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.ScheduleScreen
import com.example.ui.ScheduleViewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.widget.ScheduleWidgetProvider
import com.example.widget.WidgetUpdateScheduler
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: ScheduleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }
            val coroutineScope = rememberCoroutineScope()

            val notificationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
            ) { granted ->
                viewModel.refreshTimeAndSystemStatus()
                if (granted) {
                    viewModel.setLockScreenEnabled(true)
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Таймер на экране блокировки включён")
                    }
                } else {
                    viewModel.setLockScreenEnabled(false)
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Разрешите уведомления в настройках для показа на экране блокировки")
                    }
                }
            }

            androidx.compose.runtime.LaunchedEffect(uiState.appDarkMode) {
                enableEdgeToEdge(
                    statusBarStyle = if (uiState.appDarkMode) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (uiState.appDarkMode) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
            }

            // Sync lock screen notification immediately if already permitted & enabled
            androidx.compose.runtime.LaunchedEffect(
                uiState.lockScreenEnabled,
                uiState.hasNotificationPermission
            ) {
                if (uiState.lockScreenEnabled && uiState.hasNotificationPermission) {
                    com.example.widget.LockScreenNotificationManager.sync(this@MainActivity)
                }
            }

            MyApplicationTheme(darkTheme = uiState.appDarkMode) {
                ScheduleScreen(
                    uiState = uiState,
                    snackbarHostState = snackbarHostState,
                    onSelectDay = viewModel::selectDay,
                    onEditLessonSave = viewModel::updateLesson,
                    onResetSchedule = {
                        viewModel.resetToDefault()
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(getString(R.string.msg_schedule_reset))
                        }
                    },
                    onUpdateWidgetStyle = viewModel::updateWidgetStyle,
                    onResetWidgetStyle = {
                        viewModel.resetWidgetStyle()
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Стиль виджета сброшен")
                        }
                    },
                    onPinWidget = {
                        val requested = requestPinScheduleWidget()
                        coroutineScope.launch {
                            val msg = if (requested) {
                                getString(R.string.msg_widget_pinned)
                            } else {
                                getString(R.string.msg_widget_pin_unsupported)
                            }
                            snackbarHostState.showSnackbar(msg)
                        }
                    },
                    onToggleMoscowTime = viewModel::toggleMoscowTime,
                    onToggleAppDarkMode = viewModel::toggleAppDarkMode,
                    onToggleLockScreen = { enabled ->
                        if (enabled) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !com.example.widget.LockScreenNotificationManager.hasNotificationPermission(this@MainActivity)
                            ) {
                                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.setLockScreenEnabled(true)
                            }
                        } else {
                            viewModel.setLockScreenEnabled(false)
                        }
                    },
                    onRequestBackgroundAndAlarms = {
                        if (!uiState.canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            openExactAlarmSettings()
                        } else {
                            openBatteryOptimizationSettings()
                        }
                    },
                    onOpenExactAlarmSettings = ::openExactAlarmSettings,
                    onOpenBatterySettings = ::openBatteryOptimizationSettings
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshTimeAndSystemStatus()
        ScheduleWidgetProvider.updateAllWidgets(this)
        com.example.widget.LockScreenNotificationManager.sync(this)
        WidgetUpdateScheduler.scheduleNextUpdate(this)
    }

    private fun requestPinScheduleWidget(): Boolean {
        val manager = AppWidgetManager.getInstance(this)
        if (!manager.isRequestPinAppWidgetSupported) return false

        val provider = ComponentName(this, ScheduleWidgetProvider::class.java)
        val callbackIntent = Intent(this, ScheduleWidgetProvider::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
        }
        val successCallback = PendingIntent.getBroadcast(
            this,
            901,
            callbackIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return manager.requestPinAppWidget(provider, null, successCallback)
    }

    private fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:$packageName")
            }
            try {
                startActivity(intent)
                return
            } catch (_: Exception) {
                // Fallback to app details
            }
        }
        openAppDetailsSettings()
    }

    private fun openBatteryOptimizationSettings() {
        val directIntent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:$packageName")
        }
        try {
            startActivity(directIntent)
            return
        } catch (_: Exception) {
            // Fallback to general battery optimization settings
        }
        try {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        } catch (_: Exception) {
            openAppDetailsSettings()
        }
    }

    private fun openAppDetailsSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
        }
        startActivity(intent)
    }
}
