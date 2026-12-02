package com.example.data

import android.content.Context
import com.example.model.DefaultScheduleData
import com.example.model.LessonItem
import com.example.model.SchoolDay
import org.json.JSONArray
import org.json.JSONObject

class ScheduleRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getAllSchedules(): Map<SchoolDay, List<LessonItem>> {
        val raw = prefs.getString(KEY_CUSTOM_SCHEDULE, null)
            ?: return DefaultScheduleData.defaultSchedules

        return try {
            val root = JSONObject(raw)
            SchoolDay.entries.associateWith { day ->
                val dayArray = root.optJSONArray(day.name)
                if (dayArray == null) {
                    DefaultScheduleData.defaultSchedules[day].orEmpty()
                } else {
                    val list = mutableListOf<LessonItem>()
                    for (i in 0 until dayArray.length()) {
                        val obj = dayArray.getJSONObject(i)
                        list.add(
                            LessonItem(
                                number = obj.getInt("number"),
                                startTime = obj.getString("startTime"),
                                endTime = obj.getString("endTime"),
                                subject = obj.getString("subject"),
                                room = obj.optString("room", "")
                            )
                        )
                    }
                    list.sortedBy { it.number }
                }
            }
        } catch (_: Exception) {
            DefaultScheduleData.defaultSchedules
        }
    }

    fun getScheduleForDay(day: SchoolDay): List<LessonItem> =
        getAllSchedules()[day].orEmpty()

    fun updateLesson(
        day: SchoolDay,
        lessonNumber: Int,
        newSubject: String,
        newStartTime: String,
        newEndTime: String,
        newRoom: String = ""
    ): Map<SchoolDay, List<LessonItem>> {
        val current = getAllSchedules().toMutableMap()
        val updatedDayLessons = current[day].orEmpty().map { lesson ->
            if (lesson.number == lessonNumber) {
                lesson.copy(
                    subject = newSubject.trim().ifEmpty { lesson.subject },
                    startTime = newStartTime.trim(),
                    endTime = newEndTime.trim(),
                    room = newRoom.trim()
                )
            } else {
                lesson
            }
        }
        current[day] = updatedDayLessons
        saveSchedules(current)
        return current
    }

    fun resetToDefault(): Map<SchoolDay, List<LessonItem>> {
        prefs.edit().remove(KEY_CUSTOM_SCHEDULE).apply()
        return DefaultScheduleData.defaultSchedules
    }

    fun hasCustomizations(): Boolean = prefs.contains(KEY_CUSTOM_SCHEDULE)

    fun getUseMoscowTime(): Boolean = prefs.getBoolean(KEY_USE_MOSCOW_TIME, false)

    fun setUseMoscowTime(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_USE_MOSCOW_TIME, enabled).apply()
    }

    fun getActiveZoneId(): java.time.ZoneId =
        if (getUseMoscowTime()) java.time.ZoneId.of("Europe/Moscow")
        else java.time.ZoneId.systemDefault()

    fun getAppDarkMode(): Boolean = prefs.getBoolean(KEY_APP_DARK_MODE, false)

    fun setAppDarkMode(dark: Boolean) {
        prefs.edit().putBoolean(KEY_APP_DARK_MODE, dark).apply()
    }

    fun getLockScreenEnabled(): Boolean = prefs.getBoolean(KEY_LOCK_SCREEN_ENABLED, true)

    fun setLockScreenEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LOCK_SCREEN_ENABLED, enabled).apply()
    }

    fun getWidgetStyle(): com.example.model.WidgetStyleConfig {
        val raw = prefs.getString(KEY_WIDGET_STYLE, null)
            ?: return com.example.model.WidgetStyleConfig()
        return try {
            val obj = JSONObject(raw)
            val preset = runCatching {
                com.example.model.WidgetThemePreset.valueOf(obj.optString("preset", "FROST_LIGHT"))
            }.getOrDefault(com.example.model.WidgetThemePreset.FROST_LIGHT)
            val accent = runCatching {
                com.example.model.AccentColorOption.valueOf(obj.optString("accentOption", "AUTO"))
            }.getOrDefault(com.example.model.AccentColorOption.AUTO)
            val titleSize = runCatching {
                com.example.model.WidgetTitleSize.valueOf(obj.optString("titleSize", "STANDARD"))
            }.getOrDefault(com.example.model.WidgetTitleSize.STANDARD)
            val nextListSize = runCatching {
                com.example.model.NextListSize.valueOf(obj.optString("nextListSize", "MEDIUM"))
            }.getOrDefault(com.example.model.NextListSize.MEDIUM)
            val textColorMode = runCatching {
                com.example.model.WidgetTextColorMode.valueOf(obj.optString("textColorMode", "AUTO"))
            }.getOrDefault(com.example.model.WidgetTextColorMode.AUTO)
            val progressStyle = runCatching {
                com.example.model.ProgressBarStyle.valueOf(obj.optString("progressStyle", "GLOW"))
            }.getOrDefault(com.example.model.ProgressBarStyle.GLOW)
            val dividerStyle = runCatching {
                com.example.model.DividerLineStyle.valueOf(obj.optString("dividerStyle", "GRADIENT"))
            }.getOrDefault(com.example.model.DividerLineStyle.GRADIENT)
            val timerBadgeStyle = runCatching {
                com.example.model.TimerBadgeStyle.valueOf(obj.optString("timerBadgeStyle", "GLASS_PILL"))
            }.getOrDefault(com.example.model.TimerBadgeStyle.GLASS_PILL)
            val timeSubtitleMode = runCatching {
                com.example.model.CardTimeSubtitleMode.valueOf(obj.optString("timeSubtitleMode", "RANGE"))
            }.getOrDefault(com.example.model.CardTimeSubtitleMode.RANGE)

            val customColor = if (obj.has("customCardColorHex") && !obj.isNull("customCardColorHex")) {
                obj.getLong("customCardColorHex")
            } else {
                null
            }
            val customGradEnd = if (obj.has("customGradientEndHex") && !obj.isNull("customGradientEndHex")) {
                obj.getLong("customGradientEndHex")
            } else {
                null
            }

            com.example.model.WidgetStyleConfig(
                preset = preset,
                customCardColorHex = customColor,
                customGradientEndHex = customGradEnd,
                useGradientBg = obj.optBoolean("useGradientBg", true),
                liquidGlass = obj.optBoolean("liquidGlass", true),
                glassGlossPercent = obj.optInt("glassGlossPercent", 80).coerceIn(0, 100),
                ambientGlow = obj.optBoolean("ambientGlow", true),
                ambientGlowPercent = obj.optInt("ambientGlowPercent", 34).coerceIn(0, 100),
                bgOpacityPercent = obj.optInt("bgOpacityPercent", 76).coerceIn(0, 100),
                cornerRadiusDp = obj.optInt("cornerRadiusDp", 26).coerceIn(0, 32),
                borderWidthDp = obj.optDouble("borderWidthDp", 1.5).toFloat().coerceIn(0.5f, 3f),
                showBorder = obj.optBoolean("showBorder", true),
                showProgressBar = obj.optBoolean("showProgressBar", true),
                progressStyle = progressStyle,
                dividerStyle = dividerStyle,
                timerBadgeStyle = timerBadgeStyle,
                timeSubtitleMode = timeSubtitleMode,
                accentOption = accent,
                textColorMode = textColorMode,
                titleSize = titleSize,
                nextListSize = nextListSize,
                maxNextLessons = obj.optInt("maxNextLessons", -1),
                compactPadding = obj.optBoolean("compactPadding", false),
                showHeaderStatus = obj.optBoolean("showHeaderStatus", true),
                showLiveDot = obj.optBoolean("showLiveDot", true),
                showPercentInTimer = obj.optBoolean("showPercentInTimer", false),
                compactTimerText = obj.optBoolean("compactTimerText", false),
                showNextTimes = obj.optBoolean("showNextTimes", true),
                showNextNumbers = obj.optBoolean("showNextNumbers", false),
                showLiveClockInHeader = obj.optBoolean("showLiveClockInHeader", false),
                customTagline = obj.optString("customTagline", "")
            )
        } catch (_: Exception) {
            com.example.model.WidgetStyleConfig()
        }
    }

    fun saveWidgetStyle(style: com.example.model.WidgetStyleConfig) {
        val obj = JSONObject().apply {
            put("preset", style.preset.name)
            if (style.customCardColorHex != null) put("customCardColorHex", style.customCardColorHex)
            if (style.customGradientEndHex != null) put("customGradientEndHex", style.customGradientEndHex)
            put("useGradientBg", style.useGradientBg)
            put("liquidGlass", style.liquidGlass)
            put("glassGlossPercent", style.glassGlossPercent)
            put("ambientGlow", style.ambientGlow)
            put("ambientGlowPercent", style.ambientGlowPercent)
            put("bgOpacityPercent", style.bgOpacityPercent)
            put("cornerRadiusDp", style.cornerRadiusDp)
            put("borderWidthDp", style.borderWidthDp.toDouble())
            put("showBorder", style.showBorder)
            put("showProgressBar", style.showProgressBar)
            put("progressStyle", style.progressStyle.name)
            put("dividerStyle", style.dividerStyle.name)
            put("timerBadgeStyle", style.timerBadgeStyle.name)
            put("timeSubtitleMode", style.timeSubtitleMode.name)
            put("accentOption", style.accentOption.name)
            put("textColorMode", style.textColorMode.name)
            put("titleSize", style.titleSize.name)
            put("nextListSize", style.nextListSize.name)
            put("maxNextLessons", style.maxNextLessons)
            put("compactPadding", style.compactPadding)
            put("showHeaderStatus", style.showHeaderStatus)
            put("showLiveDot", style.showLiveDot)
            put("showPercentInTimer", style.showPercentInTimer)
            put("compactTimerText", style.compactTimerText)
            put("showNextTimes", style.showNextTimes)
            put("showNextNumbers", style.showNextNumbers)
            put("showLiveClockInHeader", style.showLiveClockInHeader)
            put("customTagline", style.customTagline)
        }
        prefs.edit().putString(KEY_WIDGET_STYLE, obj.toString()).apply()
    }

    fun resetWidgetStyle(): com.example.model.WidgetStyleConfig {
        prefs.edit().remove(KEY_WIDGET_STYLE).apply()
        return com.example.model.WidgetStyleConfig()
    }

    private fun saveSchedules(schedules: Map<SchoolDay, List<LessonItem>>) {
        val root = JSONObject()
        schedules.forEach { (day, lessons) ->
            val arr = JSONArray()
            lessons.forEach { lesson ->
                arr.put(
                    JSONObject().apply {
                        put("number", lesson.number)
                        put("startTime", lesson.startTime)
                        put("endTime", lesson.endTime)
                        put("subject", lesson.subject)
                        put("room", lesson.room)
                    }
                )
            }
            root.put(day.name, arr)
        }
        prefs.edit().putString(KEY_CUSTOM_SCHEDULE, root.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "schedule_prefs"
        private const val KEY_CUSTOM_SCHEDULE = "custom_schedule_json"
        private const val KEY_USE_MOSCOW_TIME = "use_moscow_time"
        private const val KEY_APP_DARK_MODE = "app_dark_mode"
        private const val KEY_LOCK_SCREEN_ENABLED = "lock_screen_enabled"
        private const val KEY_WIDGET_STYLE = "widget_style_json"
    }
}
