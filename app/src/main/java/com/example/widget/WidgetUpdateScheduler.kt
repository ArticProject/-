package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.ScheduleRepository
import java.time.LocalDateTime
import java.time.ZoneId

object WidgetUpdateScheduler {

    const val ACTION_WIDGET_MINUTE_TICK = "com.example.ACTION_WIDGET_MINUTE_TICK"
    private const val REQUEST_CODE_TICK = 4102

    fun scheduleNextUpdate(context: Context) {
        val appContext = context.applicationContext
        val appWidgetManager = AppWidgetManager.getInstance(appContext)
        val widgetIds = appWidgetManager.getAppWidgetIds(
            ComponentName(appContext, ScheduleWidgetProvider::class.java)
        )
        val repository = ScheduleRepository(appContext)
        val lockScreenActive = repository.getLockScreenEnabled() &&
            LockScreenNotificationManager.hasNotificationPermission(appContext)
        if (widgetIds.isEmpty() && !lockScreenActive) {
            cancelUpdates(appContext)
            return
        }

        val zoneId = repository.getActiveZoneId()
        val now = LocalDateTime.now(zoneId)
        val nextTrigger = ScheduleStateCalculator.calculateNextUpdateTime(
            now = now,
            schedules = repository.getAllSchedules()
        )
        // Add a 150ms buffer past the minute boundary so LocalDateTime.now() cleanly crosses :00
        val triggerAtMillis = nextTrigger
            .atZone(zoneId)
            .toInstant()
            .toEpochMilli() + 150L

        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = createTickPendingIntent(appContext)

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canExact) {
            try {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
                return
            } catch (_: SecurityException) {
                // Fallback below
            }
        }

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    fun cancelUpdates(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(createTickPendingIntent(appContext))
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }

    private fun createTickPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ScheduleWidgetProvider::class.java).apply {
            action = ACTION_WIDGET_MINUTE_TICK
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_TICK,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
