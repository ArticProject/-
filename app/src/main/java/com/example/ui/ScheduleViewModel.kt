package com.example.ui

import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.PowerManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ScheduleRepository
import com.example.model.LessonItem
import com.example.model.SchoolDay
import com.example.model.WidgetStyleConfig
import com.example.widget.LockScreenNotificationManager
import com.example.widget.ScheduleStateCalculator
import com.example.widget.ScheduleWidgetProvider
import com.example.widget.WidgetScheduleState
import com.example.widget.WidgetUpdateScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.LocalTime

data class ScheduleUiState(
    val selectedDay: SchoolDay,
    val schedules: Map<SchoolDay, List<LessonItem>>,
    val liveState: WidgetScheduleState,
    val widgetStyle: WidgetStyleConfig,
    val hasCustomizations: Boolean,
    val useMoscowTime: Boolean,
    val appDarkMode: Boolean,
    val lockScreenEnabled: Boolean,
    val hasNotificationPermission: Boolean,
    val canExactAlarm: Boolean,
    val isBatteryOptimizationIgnored: Boolean,
    val pinnedWidgetCount: Int
)

class ScheduleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ScheduleRepository(application)

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(15_000L)
                refreshTimeAndSystemStatus()
            }
        }
    }

    private fun buildInitialState(): ScheduleUiState {
        val now = LocalDateTime.now(repository.getActiveZoneId())
        val schedules = repository.getAllSchedules()
        return ScheduleUiState(
            selectedDay = SchoolDay.currentOrNextSchoolDay(now.dayOfWeek),
            schedules = schedules,
            liveState = ScheduleStateCalculator.calculate(now, schedules),
            widgetStyle = repository.getWidgetStyle(),
            hasCustomizations = repository.hasCustomizations(),
            useMoscowTime = repository.getUseMoscowTime(),
            appDarkMode = repository.getAppDarkMode(),
            lockScreenEnabled = repository.getLockScreenEnabled(),
            hasNotificationPermission = LockScreenNotificationManager.hasNotificationPermission(getApplication()),
            canExactAlarm = WidgetUpdateScheduler.canScheduleExactAlarms(getApplication()),
            isBatteryOptimizationIgnored = checkBatteryOptimizationIgnored(),
            pinnedWidgetCount = getPinnedWidgetCount()
        )
    }

    fun setLockScreenEnabled(enabled: Boolean) {
        repository.setLockScreenEnabled(enabled)
        _uiState.update {
            it.copy(
                lockScreenEnabled = enabled,
                hasNotificationPermission = LockScreenNotificationManager.hasNotificationPermission(getApplication())
            )
        }
        syncWidgets()
    }

    fun toggleAppDarkMode() {
        val next = !repository.getAppDarkMode()
        repository.setAppDarkMode(next)
        _uiState.update { it.copy(appDarkMode = next) }
    }

    fun selectDay(day: SchoolDay) {
        _uiState.update { it.copy(selectedDay = day) }
    }

    fun toggleMoscowTime() {
        val nextValue = !repository.getUseMoscowTime()
        repository.setUseMoscowTime(nextValue)
        val now = LocalDateTime.now(repository.getActiveZoneId())
        _uiState.update { state ->
            state.copy(
                useMoscowTime = nextValue,
                selectedDay = SchoolDay.currentOrNextSchoolDay(now.dayOfWeek),
                liveState = ScheduleStateCalculator.calculate(now, state.schedules)
            )
        }
        syncWidgets()
    }

    fun updateWidgetStyle(transform: (WidgetStyleConfig) -> WidgetStyleConfig) {
        val updated = transform(_uiState.value.widgetStyle)
        repository.saveWidgetStyle(updated)
        _uiState.update { it.copy(widgetStyle = updated) }
        ScheduleWidgetProvider.updateAllWidgets(getApplication())
    }

    fun resetWidgetStyle() {
        val defaults = repository.resetWidgetStyle()
        _uiState.update { it.copy(widgetStyle = defaults) }
        ScheduleWidgetProvider.updateAllWidgets(getApplication())
    }

    fun updateLesson(
        day: SchoolDay,
        lessonNumber: Int,
        newSubject: String,
        newStartTime: String,
        newEndTime: String,
        newRoom: String = ""
    ): Boolean {
        val parsedStart = parseTimeOrNull(newStartTime) ?: return false
        val parsedEnd = parseTimeOrNull(newEndTime) ?: return false
        if (!parsedStart.isBefore(parsedEnd)) return false

        val normalizedStart = formatTime(parsedStart)
        val normalizedEnd = formatTime(parsedEnd)
        val updated = repository.updateLesson(
            day = day,
            lessonNumber = lessonNumber,
            newSubject = newSubject,
            newStartTime = normalizedStart,
            newEndTime = normalizedEnd,
            newRoom = newRoom
        )
        val now = LocalDateTime.now(repository.getActiveZoneId())
        _uiState.update {
            it.copy(
                schedules = updated,
                liveState = ScheduleStateCalculator.calculate(now, updated),
                hasCustomizations = repository.hasCustomizations()
            )
        }
        syncWidgets()
        return true
    }

    fun resetToDefault() {
        val defaults = repository.resetToDefault()
        val now = LocalDateTime.now(repository.getActiveZoneId())
        _uiState.update {
            it.copy(
                schedules = defaults,
                liveState = ScheduleStateCalculator.calculate(now, defaults),
                hasCustomizations = false
            )
        }
        syncWidgets()
    }

    fun refreshTimeAndSystemStatus() {
        val now = LocalDateTime.now(repository.getActiveZoneId())
        _uiState.update { state ->
            state.copy(
                liveState = ScheduleStateCalculator.calculate(now, state.schedules),
                useMoscowTime = repository.getUseMoscowTime(),
                lockScreenEnabled = repository.getLockScreenEnabled(),
                hasNotificationPermission = LockScreenNotificationManager.hasNotificationPermission(getApplication()),
                canExactAlarm = WidgetUpdateScheduler.canScheduleExactAlarms(getApplication()),
                isBatteryOptimizationIgnored = checkBatteryOptimizationIgnored(),
                pinnedWidgetCount = getPinnedWidgetCount()
            )
        }
    }

    private fun syncWidgets() {
        val ctx = getApplication<Application>()
        ScheduleWidgetProvider.updateAllWidgets(ctx)
        LockScreenNotificationManager.sync(ctx)
        WidgetUpdateScheduler.scheduleNextUpdate(ctx)
    }

    private fun checkBatteryOptimizationIgnored(): Boolean {
        val ctx = getApplication<Application>()
        val pm = ctx.getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(ctx.packageName)
    }

    private fun getPinnedWidgetCount(): Int {
        val ctx = getApplication<Application>()
        val manager = AppWidgetManager.getInstance(ctx)
        return manager.getAppWidgetIds(
            ComponentName(ctx, ScheduleWidgetProvider::class.java)
        ).size
    }

    private fun parseTimeOrNull(raw: String): LocalTime? = try {
        val parts = raw.trim().split(":")
        if (parts.size != 2) null
        else LocalTime.of(parts[0].toInt(), parts[1].toInt())
    } catch (_: Exception) {
        null
    }

    private fun formatTime(time: LocalTime): String =
        "%02d:%02d".format(time.hour, time.minute)
}
