package com.example.widget

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.ScheduleRepository
import java.time.LocalDateTime
import java.time.ZoneId

object LockScreenNotificationManager {

    const val CHANNEL_ID = "bell_live_status"
    const val NOTIFICATION_ID = 7021
    const val ACTION_DISABLE_LOCK_SCREEN = "com.example.ACTION_DISABLE_LOCK_SCREEN"

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun sync(context: Context) {
        val appContext = context.applicationContext
        val repository = ScheduleRepository(appContext)
        if (!repository.getLockScreenEnabled()) {
            cancel(appContext)
            return
        }
        if (!hasNotificationPermission(appContext)) {
            return
        }

        ensureChannel(appContext)

        val zoneId = repository.getActiveZoneId()
        val now = LocalDateTime.now(zoneId)
        val state = ScheduleStateCalculator.calculate(now, repository.getAllSchedules())
        val content = buildContent(now, zoneId, state)

        val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            appContext,
            7022,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val disableIntent = Intent(appContext, WidgetSystemReceiver::class.java).apply {
            action = ACTION_DISABLE_LOCK_SCREEN
        }
        val disablePendingIntent = PendingIntent.getBroadcast(
            appContext,
            7023,
            disableIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = buildNotification(
            context = appContext,
            content = content,
            openIntent = openPendingIntent,
            disableIntent = disablePendingIntent
        )

        postNotification(appContext, notification)
    }

    fun cancel(context: Context) {
        NotificationManagerCompat.from(context.applicationContext).cancel(NOTIFICATION_ID)
    }

    @SuppressLint("MissingPermission")
    private fun postNotification(context: Context, notification: Notification) {
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked concurrently
        }
    }

    private fun ensureChannel(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val existing = nm.getNotificationChannel(CHANNEL_ID)
        if (existing != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Звонки на экране блокировки",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Живой отсчёт до звонка, следующий урок и кабинет на экране блокировки"
            setSound(null, null)
            enableVibration(false)
            enableLights(false)
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        nm.createNotificationChannel(channel)
    }

    private fun buildNotification(
        context: Context,
        content: LockScreenContent,
        openIntent: PendingIntent,
        disableIntent: PendingIntent
    ): Notification {
        if (Build.VERSION.SDK_INT >= 36) {
            try {
                val builder = Notification.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_bell_notification)
                    .setContentTitle(content.title)
                    .setContentText(content.body)
                    .setSubText(content.subText)
                    .setOngoing(true)
                    .setOnlyAlertOnce(true)
                    .setColor(Color.parseColor("#007AFF"))
                    .setVisibility(Notification.VISIBILITY_PUBLIC)
                    .setCategory(Notification.CATEGORY_PROGRESS)
                    .setContentIntent(openIntent)
                    .setRequestPromotedOngoing(true)
                    .setShortCriticalText(content.shortChip)
                    .addAction(
                        Notification.Action.Builder(
                            null,
                            "Скрыть",
                            disableIntent
                        ).build()
                    )

                if (content.targetBellEpochMillis != null) {
                    builder
                        .setShowWhen(true)
                        .setWhen(content.targetBellEpochMillis)
                        .setUsesChronometer(true)
                        .setChronometerCountDown(true)
                } else {
                    builder.setShowWhen(false)
                }

                if (content.progressPercent != null) {
                    val progressStyle = Notification.ProgressStyle()
                        .setStyledByProgress(true)
                        .setProgress(content.progressPercent.coerceIn(0, 100))
                    builder.setStyle(progressStyle)
                } else {
                    builder.setStyle(Notification.BigTextStyle().bigText(content.bigText))
                }

                return builder.build()
            } catch (_: Throwable) {
                // Fall back to NotificationCompat below on SDK/ROM builds without minor API 36 methods
            }
        }

        val extras = android.os.Bundle().apply {
            putBoolean("android.requestPromotedOngoing", true)
            putString("android.shortCriticalText", content.shortChip)
        }

        val compat = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_bell_notification)
            .setContentTitle(content.title)
            .setContentText(content.body)
            .setSubText(content.subText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setColor(Color.parseColor("#007AFF"))
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openIntent)
            .addExtras(extras)
            .addAction(0, "Скрыть", disableIntent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content.bigText))

        if (content.targetBellEpochMillis != null) {
            compat
                .setShowWhen(true)
                .setWhen(content.targetBellEpochMillis)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
        } else {
            compat.setShowWhen(false)
        }

        if (content.progressPercent != null) {
            compat.setProgress(100, content.progressPercent.coerceIn(0, 100), false)
        }

        return compat.build()
    }

    private fun buildContent(
        now: LocalDateTime,
        zoneId: ZoneId,
        state: WidgetScheduleState
    ): LockScreenContent {
        return when (state) {
            is WidgetScheduleState.InLesson -> {
                val next = state.nextLessons.firstOrNull()
                val curRoom = formatRoomSuffix(state.currentLesson.room)
                val targetMillis = now.toLocalDate()
                    .atTime(state.currentLesson.endLocalTime())
                    .atZone(zoneId)
                    .toInstant()
                    .toEpochMilli()

                val nextLine = if (next != null) {
                    "След.: ${next.subject} (${next.startTime})${formatRoomSuffix(next.room)}"
                } else {
                    "Последний урок • после звонка домой"
                }

                val bigText = buildString {
                    append("До звонка: ${state.remainingMinutes} мин (конец в ${state.currentLesson.endTime})")
                    if (state.currentLesson.room.isNotBlank()) {
                        append("\nСейчас: ${state.currentLesson.subject} • каб. ${state.currentLesson.room}")
                    }
                    if (next != null) {
                        append("\nСлед. урок: ${next.subject} в ${next.startTime} • ${formatRoomLabel(next.room)}")
                    } else {
                        append("\nПосле этого урока домой")
                    }
                }

                LockScreenContent(
                    title = "${state.currentLesson.subject}$curRoom • ${state.remainingMinutes} мин до звонка",
                    body = nextLine,
                    bigText = bigText,
                    subText = "Урок ${state.currentLesson.number}/${state.totalLessons}",
                    shortChip = "${state.remainingMinutes}м",
                    targetBellEpochMillis = targetMillis,
                    progressPercent = state.progressPercent
                )
            }

            is WidgetScheduleState.InBreak -> {
                val targetMillis = now.toLocalDate()
                    .atTime(state.nextLesson.startLocalTime())
                    .atZone(zoneId)
                    .toInstant()
                    .toEpochMilli()

                val roomSuffix = formatRoomSuffix(state.nextLesson.room)
                val body = "След.: ${state.nextLesson.subject} в ${state.nextLesson.startTime}$roomSuffix"
                val bigText = "До звонка на урок: ${state.minutesUntilNext} мин\n" +
                    "След. урок: ${state.nextLesson.subject} (${state.nextLesson.startTime})\n" +
                    formatRoomLabel(state.nextLesson.room)

                LockScreenContent(
                    title = "Перемена • ${state.minutesUntilNext} мин до звонка",
                    body = body,
                    bigText = bigText,
                    subText = state.day.displayName,
                    shortChip = "${state.minutesUntilNext}м",
                    targetBellEpochMillis = targetMillis,
                    progressPercent = null
                )
            }

            is WidgetScheduleState.BeforeSchool -> {
                val targetMillis = if (state.minutesUntilFirst <= 120L) {
                    now.toLocalDate()
                        .atTime(state.firstLesson.startLocalTime())
                        .atZone(zoneId)
                        .toInstant()
                        .toEpochMilli()
                } else {
                    null
                }
                val roomSuffix = formatRoomSuffix(state.firstLesson.room)
                LockScreenContent(
                    title = "До 1-го урока • ${state.headerRight}",
                    body = "${state.firstLesson.subject} в ${state.firstLesson.startTime}$roomSuffix",
                    bigText = "1-й урок: ${state.firstLesson.subject} (${state.firstLesson.startTime})\n" +
                        formatRoomLabel(state.firstLesson.room),
                    subText = state.day.displayName,
                    shortChip = state.firstLesson.startTime,
                    targetBellEpochMillis = targetMillis,
                    progressPercent = null
                )
            }

            is WidgetScheduleState.NextSchoolDay -> {
                val roomSuffix = formatRoomSuffix(state.firstLesson.room)
                LockScreenContent(
                    title = "Уроки закончились • ${state.nextDay.displayName}",
                    body = "1-й урок: ${state.firstLesson.subject} в ${state.firstLesson.startTime}$roomSuffix",
                    bigText = "Следующий день: ${state.nextDay.displayName}\n" +
                        "1-й урок: ${state.firstLesson.subject} в ${state.firstLesson.startTime}\n" +
                        formatRoomLabel(state.firstLesson.room),
                    subText = "Расписание",
                    shortChip = state.firstLesson.startTime,
                    targetBellEpochMillis = null,
                    progressPercent = null
                )
            }
        }
    }

    private fun formatRoomSuffix(room: String): String =
        if (room.isNotBlank()) " • каб. $room" else ""

    private fun formatRoomLabel(room: String): String =
        if (room.isNotBlank()) "Кабинет: $room" else "Кабинет не указан"

    private data class LockScreenContent(
        val title: String,
        val body: String,
        val bigText: String,
        val subText: String,
        val shortChip: String,
        val targetBellEpochMillis: Long?,
        val progressPercent: Int?
    )
}
