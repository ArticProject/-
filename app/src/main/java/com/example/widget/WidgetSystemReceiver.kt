package com.example.widget

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.ScheduleRepository

class WidgetSystemReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == LockScreenNotificationManager.ACTION_DISABLE_LOCK_SCREEN) {
            ScheduleRepository(context).setLockScreenEnabled(false)
            LockScreenNotificationManager.cancel(context)
            WidgetUpdateScheduler.scheduleNextUpdate(context)
            return
        }

        if (
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
        ) {
            ScheduleWidgetProvider.updateAllWidgets(context)
            LockScreenNotificationManager.sync(context)
            WidgetUpdateScheduler.scheduleNextUpdate(context)
        }
    }
}
