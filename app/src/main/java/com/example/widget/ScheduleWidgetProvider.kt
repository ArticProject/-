package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.ScheduleRepository
import com.example.model.CardTimeSubtitleMode
import com.example.model.DividerLineStyle
import com.example.model.ProgressBarStyle
import com.example.model.TimerBadgeStyle
import com.example.model.WidgetStyleConfig
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.ceil
import kotlin.math.roundToInt

class ScheduleWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == WidgetUpdateScheduler.ACTION_WIDGET_MINUTE_TICK) {
            updateAllWidgets(context)
            LockScreenNotificationManager.sync(context)
            WidgetUpdateScheduler.scheduleNextUpdate(context)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        updateAllWidgets(context)
        WidgetUpdateScheduler.scheduleNextUpdate(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            updateAppWidget(context, appWidgetManager, appWidgetId, options)
        }
        WidgetUpdateScheduler.scheduleNextUpdate(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateAppWidget(context, appWidgetManager, appWidgetId, newOptions)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WidgetUpdateScheduler.cancelUpdates(context)
    }

    companion object {
        private val CLOCK_FORMATTER = DateTimeFormatter.ofPattern("HH:mm")
        private val NEXT_ROW_IDS = listOf(
            Triple(R.id.row_next_1, R.id.tv_next_time_1, R.id.tv_next_subject_1),
            Triple(R.id.row_next_2, R.id.tv_next_time_2, R.id.tv_next_subject_2),
            Triple(R.id.row_next_3, R.id.tv_next_time_3, R.id.tv_next_subject_3),
            Triple(R.id.row_next_4, R.id.tv_next_time_4, R.id.tv_next_subject_4),
            Triple(R.id.row_next_5, R.id.tv_next_time_5, R.id.tv_next_subject_5),
            Triple(R.id.row_next_6, R.id.tv_next_time_6, R.id.tv_next_subject_6)
        )

        fun updateAllWidgets(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(
                ComponentName(appContext, ScheduleWidgetProvider::class.java)
            )
            for (id in ids) {
                val options = manager.getAppWidgetOptions(id)
                updateAppWidget(appContext, manager, id, options)
            }
        }

        private fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            options: Bundle?
        ) {
            val repository = ScheduleRepository(context)
            val style = repository.getWidgetStyle()
            val now = LocalDateTime.now(repository.getActiveZoneId())
            val state = ScheduleStateCalculator.calculate(
                now = now,
                schedules = repository.getAllSchedules()
            )

            val minWidthDp = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 260)
                ?.coerceAtLeast(140) ?: 260
            val minHeightDp = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 140)
                ?.coerceAtLeast(90) ?: 140

            val autoMaxNext = when {
                minHeightDp >= 210 -> 6
                minHeightDp >= 175 -> 5
                minHeightDp >= 135 -> 4
                else -> 3
            }
            val maxVisibleNext = if (style.maxNextLessons >= 0) {
                style.maxNextLessons.coerceIn(0, 6)
            } else {
                autoMaxNext
            }

            val views = RemoteViews(context.packageName, R.layout.widget_schedule)

            views.setImageViewBitmap(
                R.id.iv_widget_bg,
                createBackgroundBitmap(minWidthDp, minHeightDp, style)
            )

            val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
            val hPadPx = ((if (style.compactPadding) 11f else 15f) * density).roundToInt()
            val vPadPx = ((if (style.compactPadding) 8f else 12f) * density).roundToInt()
            views.setViewPadding(R.id.widget_content, hPadPx, vPadPx, hPadPx, vPadPx)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val launchPendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, launchPendingIntent)

            val titleColor = style.resolvedTitleColorHex().toInt()
            val secondaryColor = style.resolvedSecondaryColorHex().toInt()
            val mutedColor = style.resolvedMutedColorHex().toInt()
            val dividerColor = style.resolvedDividerColorHex().toInt()
            val accentColor = style.resolvedAccentHex().toInt()

            // Live dot
            if (style.showLiveDot && state is WidgetScheduleState.InLesson) {
                views.setViewVisibility(R.id.iv_live_dot, View.VISIBLE)
                views.setImageViewBitmap(R.id.iv_live_dot, createLiveDotBitmap(accentColor))
            } else {
                views.setViewVisibility(R.id.iv_live_dot, View.GONE)
            }

            // Header Left
            if (style.showHeaderStatus) {
                views.setViewVisibility(R.id.tv_status_left, View.VISIBLE)
                val leftText = if (style.showLiveClockInHeader) {
                    "${now.format(CLOCK_FORMATTER)} • ${state.headerLeft}"
                } else {
                    state.headerLeft
                }
                views.setTextViewText(R.id.tv_status_left, leftText)
                views.setTextColor(R.id.tv_status_left, mutedColor)
            } else {
                views.setViewVisibility(R.id.tv_status_left, View.INVISIBLE)
            }

            // Timer Badge (Plain vs Glass Pill + Compact/Percent formatting)
            val rightText = formatTimerText(state, style)
            views.setTextViewText(R.id.tv_status_right, rightText)
            views.setTextColor(
                R.id.tv_status_right,
                if (state is WidgetScheduleState.InLesson) accentColor else secondaryColor
            )
            if (style.timerBadgeStyle == TimerBadgeStyle.GLASS_PILL) {
                views.setViewVisibility(R.id.iv_timer_pill_bg, View.VISIBLE)
                views.setImageViewBitmap(
                    R.id.iv_timer_pill_bg,
                    createPillBitmap(accentColor, dividerColor, style.isLightSurface())
                )
                val pH = (8f * density).roundToInt()
                val pV = (2f * density).roundToInt()
                views.setViewPadding(R.id.tv_status_right, pH, pV, pH, pV)
            } else {
                views.setViewVisibility(R.id.iv_timer_pill_bg, View.GONE)
                views.setViewPadding(R.id.tv_status_right, 0, 0, 0, 0)
            }

            // Main Subject Title
            views.setTextViewText(R.id.tv_subject_title, state.title)
            views.setTextColor(R.id.tv_subject_title, titleColor)
            views.setTextViewTextSize(
                R.id.tv_subject_title,
                TypedValue.COMPLEX_UNIT_SP,
                style.titleSize.sp
            )

            // Subtitle Time + Classroom if set
            val activeRoom = when (state) {
                is WidgetScheduleState.InLesson -> state.currentLesson.room
                is WidgetScheduleState.InBreak -> state.nextLesson.room
                is WidgetScheduleState.BeforeSchool -> state.firstLesson.room
                is WidgetScheduleState.NextSchoolDay -> state.firstLesson.room
            }
            val roomSuffix = if (activeRoom.isNotBlank()) " • каб. $activeRoom" else ""
            when (style.timeSubtitleMode) {
                CardTimeSubtitleMode.HIDDEN -> {
                    if (activeRoom.isNotBlank()) {
                        views.setViewVisibility(R.id.tv_subject_time, View.VISIBLE)
                        views.setTextViewText(R.id.tv_subject_time, "каб. $activeRoom")
                        views.setTextColor(R.id.tv_subject_time, mutedColor)
                    } else {
                        views.setViewVisibility(R.id.tv_subject_time, View.GONE)
                    }
                }
                CardTimeSubtitleMode.UNTIL -> {
                    views.setViewVisibility(R.id.tv_subject_time, View.VISIBLE)
                    val endPart = state.subtitle.substringAfter("—").trim()
                    val base = if (endPart.isNotEmpty() && endPart != state.subtitle) {
                        "до $endPart"
                    } else {
                        state.subtitle
                    }
                    views.setTextViewText(R.id.tv_subject_time, "$base$roomSuffix")
                    views.setTextColor(R.id.tv_subject_time, mutedColor)
                }
                CardTimeSubtitleMode.RANGE -> {
                    views.setViewVisibility(R.id.tv_subject_time, View.VISIBLE)
                    views.setTextViewText(R.id.tv_subject_time, "${state.subtitle}$roomSuffix")
                    views.setTextColor(R.id.tv_subject_time, mutedColor)
                }
            }

            // Progress Bar
            if (state is WidgetScheduleState.InLesson && style.showProgressBar) {
                views.setViewVisibility(R.id.iv_progress_bar, View.VISIBLE)
                views.setImageViewBitmap(
                    R.id.iv_progress_bar,
                    createProgressBitmap(
                        percent = state.progressPercent,
                        trackColor = dividerColor,
                        fillColor = accentColor,
                        progressStyle = style.progressStyle
                    )
                )
            } else {
                views.setViewVisibility(R.id.iv_progress_bar, View.GONE)
            }

            // Upcoming rows & Divider
            val footerNote = state.footerNote
            val visibleLessons = if (footerNote == null) state.nextLessons.take(maxVisibleNext) else emptyList()
            val showDivider = style.dividerStyle != DividerLineStyle.NONE &&
                (footerNote != null || visibleLessons.isNotEmpty())

            if (showDivider) {
                views.setViewVisibility(R.id.view_divider, View.VISIBLE)
                views.setImageViewBitmap(
                    R.id.view_divider,
                    createDividerBitmap(dividerColor, accentColor, style.dividerStyle)
                )
            } else {
                views.setViewVisibility(R.id.view_divider, View.GONE)
            }

            if (footerNote != null) {
                views.setViewVisibility(R.id.tv_footer_note, View.VISIBLE)
                views.setTextViewText(R.id.tv_footer_note, footerNote)
                views.setTextColor(R.id.tv_footer_note, mutedColor)
                NEXT_ROW_IDS.forEach { (rowId, _, _) ->
                    views.setViewVisibility(rowId, View.GONE)
                }
            } else {
                views.setViewVisibility(R.id.tv_footer_note, View.GONE)
                NEXT_ROW_IDS.forEachIndexed { index, (rowId, timeId, subjectId) ->
                    val item = visibleLessons.getOrNull(index)
                    if (item != null) {
                        views.setViewVisibility(rowId, View.VISIBLE)
                        views.setViewVisibility(timeId, if (style.showNextTimes) View.VISIBLE else View.GONE)
                        views.setTextViewText(timeId, item.startTime)
                        views.setTextColor(timeId, mutedColor)
                        views.setTextViewTextSize(timeId, TypedValue.COMPLEX_UNIT_SP, (style.nextListSize.sp - 1f).coerceAtLeast(10f))
                        val itemTitle = if (item.room.isNotBlank()) {
                            "${item.subject} (${item.room})"
                        } else {
                            item.subject
                        }
                        val subjectText = if (style.showNextNumbers) {
                            "${item.number}. $itemTitle"
                        } else {
                            itemTitle
                        }
                        views.setTextViewText(subjectId, subjectText)
                        views.setTextColor(subjectId, secondaryColor)
                        views.setTextViewTextSize(subjectId, TypedValue.COMPLEX_UNIT_SP, style.nextListSize.sp)
                    } else {
                        views.setViewVisibility(rowId, View.GONE)
                    }
                }
            }

            // Custom Tagline on Card
            val tagline = style.customTagline.trim()
            if (tagline.isNotEmpty()) {
                views.setViewVisibility(R.id.tv_custom_tagline, View.VISIBLE)
                views.setTextViewText(R.id.tv_custom_tagline, tagline)
                views.setTextColor(R.id.tv_custom_tagline, mutedColor)
            } else {
                views.setViewVisibility(R.id.tv_custom_tagline, View.GONE)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun formatTimerText(state: WidgetScheduleState, style: WidgetStyleConfig): String {
            return when (state) {
                is WidgetScheduleState.InLesson -> {
                    val base = if (style.compactTimerText) {
                        "${state.remainingMinutes}м"
                    } else {
                        "осталось ${state.remainingMinutes} мин"
                    }
                    if (style.showPercentInTimer) "$base • ${state.progressPercent}%" else base
                }
                is WidgetScheduleState.InBreak -> {
                    if (style.compactTimerText) "${state.minutesUntilNext}м" else state.headerRight
                }
                is WidgetScheduleState.BeforeSchool -> state.headerRight
                is WidgetScheduleState.NextSchoolDay -> state.headerRight
            }
        }

        private fun createBackgroundBitmap(
            widthDp: Int,
            heightDp: Int,
            style: WidgetStyleConfig
        ): Bitmap {
            val scale = (460f / widthDp.toFloat()).coerceIn(1f, 1.8f)
            val w = (widthDp * scale).roundToInt().coerceAtLeast(100)
            val h = (heightDp * scale).roundToInt().coerceAtLeast(60)
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val radius = style.cornerRadiusDp * scale
            val strokePx = if (style.showBorder) (style.borderWidthDp * scale).coerceAtLeast(1f) else 0f
            val inset = strokePx / 2f
            val rect = RectF(inset, inset, w - inset, h - inset)

            val alpha = ((style.bgOpacityPercent / 100f) * 255f).roundToInt().coerceIn(0, 255)
            val startRgb = style.resolvedCardColorHex().toInt() and 0x00FFFFFF
            val startColor = (alpha shl 24) or startRgb

            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.FILL
                if (style.useGradientBg) {
                    val endRgb = style.resolvedGradientEndHex().toInt() and 0x00FFFFFF
                    val endColor = (alpha shl 24) or endRgb
                    shader = LinearGradient(
                        0f,
                        0f,
                        w.toFloat(),
                        h.toFloat(),
                        startColor,
                        endColor,
                        Shader.TileMode.CLAMP
                    )
                } else {
                    color = startColor
                }
            }
            canvas.drawRoundRect(rect, radius, radius, fillPaint)

            val clipPath = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }
            canvas.save()
            canvas.clipPath(clipPath)

            // Ambient Accent Orb Glow inside card
            if (style.ambientGlow && style.ambientGlowPercent > 0) {
                val glowAlpha = (style.ambientGlowPercent / 100f) * 0.42f
                val accentInt = style.resolvedAccentHex().toInt()
                val orbX = w * 0.86f
                val orbY = h * 0.14f
                val orbRadius = (w * 0.65f).coerceAtLeast(80f)
                val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        orbX,
                        orbY,
                        orbRadius,
                        withAlpha(accentInt, glowAlpha),
                        Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawCircle(orbX, orbY, orbRadius, orbPaint)
            }

            if (style.liquidGlass) {
                val gloss = (style.glassGlossPercent / 100f).coerceIn(0f, 1f)

                val topSheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f,
                        0f,
                        0f,
                        h * 0.48f,
                        withAlpha(Color.WHITE, 0.28f * gloss),
                        Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, w.toFloat(), h * 0.48f, topSheenPaint)

                val diagSweepPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f,
                        0f,
                        w * 0.65f,
                        h * 0.62f,
                        withAlpha(Color.WHITE, 0.16f * gloss),
                        Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), diagSweepPaint)

                val bottomRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f,
                        h * 0.78f,
                        0f,
                        h.toFloat(),
                        Color.TRANSPARENT,
                        withAlpha(Color.WHITE, 0.12f * gloss),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, h * 0.78f, w.toFloat(), h.toFloat(), bottomRimPaint)
            }

            canvas.restore()

            if (style.showBorder && strokePx > 0f) {
                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.style = Paint.Style.STROKE
                    strokeWidth = strokePx
                    if (style.liquidGlass) {
                        val gloss = (style.glassGlossPercent / 100f).coerceIn(0f, 1f)
                        val lightSurface = style.isLightSurface()
                        val endEdge = if (lightSurface) {
                            withAlpha(0xFF9CB0CF.toInt(), (0.28f + 0.30f * gloss).coerceAtMost(0.70f))
                        } else {
                            withAlpha(Color.WHITE, (0.14f + 0.36f * gloss).coerceAtMost(0.70f))
                        }
                        shader = LinearGradient(
                            0f,
                            0f,
                            w.toFloat(),
                            h.toFloat(),
                            intArrayOf(
                                withAlpha(Color.WHITE, (0.30f + 0.65f * gloss).coerceAtMost(0.96f)),
                                withAlpha(Color.WHITE, if (lightSurface) 0.45f else 0.14f),
                                endEdge
                            ),
                            floatArrayOf(0f, 0.5f, 1f),
                            Shader.TileMode.CLAMP
                        )
                    } else {
                        color = style.preset.borderColorHex.toInt()
                    }
                }
                canvas.drawRoundRect(rect, radius, radius, borderPaint)
            }

            return bitmap
        }

        private fun createLiveDotBitmap(accentColor: Int): Bitmap {
            val size = 24
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val c = size / 2f
            val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(accentColor, 0.36f)
            }
            canvas.drawCircle(c, c, c, haloPaint)
            val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColor
            }
            canvas.drawCircle(c, c, c * 0.55f, corePaint)
            return bitmap
        }

        private fun createPillBitmap(accentColor: Int, dividerColor: Int, isLight: Boolean): Bitmap {
            val w = 140
            val h = 40
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val rect = RectF(1.5f, 1.5f, w - 1.5f, h - 1.5f)
            val radius = h / 2f
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isLight) withAlpha(accentColor, 0.14f) else withAlpha(accentColor, 0.16f)
            }
            canvas.drawRoundRect(rect, radius, radius, fillPaint)
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.STROKE
                strokeWidth = 2f
                color = withAlpha(if (isLight) accentColor else Color.WHITE, 0.28f)
            }
            canvas.drawRoundRect(rect, radius, radius, strokePaint)
            return bitmap
        }

        private fun createDividerBitmap(
            dividerColor: Int,
            accentColor: Int,
            style: DividerLineStyle
        ): Bitmap {
            val w = 260
            val h = 3
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            when (style) {
                DividerLineStyle.SOLID -> {
                    val p = Paint().apply { color = dividerColor }
                    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
                }
                DividerLineStyle.GRADIENT -> {
                    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(
                            0f,
                            0f,
                            w.toFloat(),
                            0f,
                            intArrayOf(
                                withAlpha(accentColor, 0.45f),
                                dividerColor,
                                Color.TRANSPARENT
                            ),
                            floatArrayOf(0f, 0.6f, 1f),
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
                }
                DividerLineStyle.DASHED -> {
                    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = dividerColor
                        strokeWidth = h.toFloat()
                        pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
                    }
                    canvas.drawLine(0f, h / 2f, w.toFloat(), h / 2f, p)
                }
                DividerLineStyle.NONE -> Unit
            }
            return bitmap
        }

        private fun createProgressBitmap(
            percent: Int,
            trackColor: Int,
            fillColor: Int,
            progressStyle: ProgressBarStyle
        ): Bitmap {
            val w = 260
            val h = if (progressStyle == ProgressBarStyle.GLOW) 10 else 6
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val clamped = percent.coerceIn(0, 100)

            when (progressStyle) {
                ProgressBarStyle.SOLID -> {
                    val radius = h / 2f
                    val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = trackColor }
                    canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), radius, radius, trackPaint)
                    if (clamped > 0) {
                        val fillWidth = (w * (clamped / 100f)).coerceAtLeast(h.toFloat())
                        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor }
                        canvas.drawRoundRect(RectF(0f, 0f, fillWidth, h.toFloat()), radius, radius, fillPaint)
                    }
                }

                ProgressBarStyle.SEGMENTED -> {
                    val segments = 10
                    val gap = 4f
                    val segWidth = (w - gap * (segments - 1)) / segments
                    val filledCount = ceil((clamped / 100.0) * segments).toInt().coerceIn(0, segments)
                    val radius = h / 2f
                    val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = trackColor }
                    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor }
                    for (i in 0 until segments) {
                        val left = i * (segWidth + gap)
                        val r = RectF(left, 0f, left + segWidth, h.toFloat())
                        canvas.drawRoundRect(r, radius, radius, if (i < filledCount) fillPaint else trackPaint)
                    }
                }

                ProgressBarStyle.GLOW -> {
                    val trackTop = 3f
                    val trackBottom = h - 3f
                    val trackRadius = (trackBottom - trackTop) / 2f
                    val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = trackColor }
                    canvas.drawRoundRect(RectF(0f, trackTop, w.toFloat(), trackBottom), trackRadius, trackRadius, trackPaint)
                    if (clamped > 0) {
                        val fillWidth = (w * (clamped / 100f)).coerceAtLeast(h.toFloat())
                        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = withAlpha(fillColor, 0.35f)
                        }
                        canvas.drawRoundRect(RectF(0f, 0f, fillWidth, h.toFloat()), h / 2f, h / 2f, glowPaint)

                        val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor }
                        canvas.drawRoundRect(RectF(0f, trackTop, fillWidth, trackBottom), trackRadius, trackRadius, corePaint)
                    }
                }
            }
            return bitmap
        }

        private fun withAlpha(color: Int, alphaFraction: Float): Int {
            val a = (alphaFraction.coerceIn(0f, 1f) * 255f).roundToInt()
            return (a shl 24) or (color and 0x00FFFFFF)
        }
    }
}
