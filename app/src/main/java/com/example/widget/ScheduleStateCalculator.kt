package com.example.widget

import com.example.model.LessonItem
import com.example.model.SchoolDay
import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

sealed interface WidgetScheduleState {
    val headerLeft: String
    val headerRight: String
    val title: String
    val subtitle: String
    val nextLessons: List<LessonItem>
    val footerNote: String?

    data class InLesson(
        val day: SchoolDay,
        val currentLesson: LessonItem,
        val totalLessons: Int,
        val remainingMinutes: Long,
        val progressPercent: Int,
        override val headerLeft: String,
        override val headerRight: String,
        override val title: String,
        override val subtitle: String,
        override val nextLessons: List<LessonItem>,
        override val footerNote: String?
    ) : WidgetScheduleState

    data class InBreak(
        val day: SchoolDay,
        val nextLesson: LessonItem,
        val minutesUntilNext: Long,
        override val headerLeft: String,
        override val headerRight: String,
        override val title: String,
        override val subtitle: String,
        override val nextLessons: List<LessonItem>
    ) : WidgetScheduleState {
        override val footerNote: String? = null
    }

    data class BeforeSchool(
        val day: SchoolDay,
        val firstLesson: LessonItem,
        val minutesUntilFirst: Long,
        override val headerLeft: String,
        override val headerRight: String,
        override val title: String,
        override val subtitle: String,
        override val nextLessons: List<LessonItem>
    ) : WidgetScheduleState {
        override val footerNote: String? = null
    }

    data class NextSchoolDay(
        val nextDay: SchoolDay,
        val firstLesson: LessonItem,
        override val headerLeft: String,
        override val headerRight: String,
        override val title: String,
        override val subtitle: String,
        override val nextLessons: List<LessonItem>
    ) : WidgetScheduleState {
        override val footerNote: String? = null
    }
}

object ScheduleStateCalculator {

    fun calculate(
        now: LocalDateTime,
        schedules: Map<SchoolDay, List<LessonItem>>
    ): WidgetScheduleState {
        val today = SchoolDay.fromDayOfWeek(now.dayOfWeek)
        val nowTime = now.toLocalTime()

        if (today != null) {
            val todayLessons = schedules[today].orEmpty().sortedBy { it.number }
            if (todayLessons.isNotEmpty()) {
                val firstLesson = todayLessons.first()
                val firstStart = firstLesson.startLocalTime()

                // State 3: Before first lesson today
                if (nowTime.isBefore(firstStart)) {
                    val minsUntil = ceilMinutes(Duration.between(nowTime, firstStart).seconds)
                    return WidgetScheduleState.BeforeSchool(
                        day = today,
                        firstLesson = firstLesson,
                        minutesUntilFirst = minsUntil,
                        headerLeft = "${today.upperName} • ДО УРОКОВ",
                        headerRight = formatUntil(minsUntil),
                        title = firstLesson.subject,
                        subtitle = "${firstLesson.startTime} — ${firstLesson.endTime}",
                        nextLessons = todayLessons.drop(1)
                    )
                }

                // Check active lesson or break between lessons
                for (index in todayLessons.indices) {
                    val lesson = todayLessons[index]
                    val start = lesson.startLocalTime()
                    val end = lesson.endLocalTime()

                    // State 1: Currently in lesson
                    if (!nowTime.isBefore(start) && nowTime.isBefore(end)) {
                        val totalSeconds = Duration.between(start, end).seconds.coerceAtLeast(1L)
                        val elapsedSeconds = Duration.between(start, nowTime).seconds.coerceIn(0L, totalSeconds)
                        val remainingSeconds = (totalSeconds - elapsedSeconds).coerceAtLeast(1L)
                        val remainingMinutes = ceilMinutes(remainingSeconds)
                        val progressPercent = ((elapsedSeconds * 100L) / totalSeconds).toInt().coerceIn(0, 100)
                        val upcoming = todayLessons.drop(index + 1)

                        return WidgetScheduleState.InLesson(
                            day = today,
                            currentLesson = lesson,
                            totalLessons = todayLessons.size,
                            remainingMinutes = remainingMinutes,
                            progressPercent = progressPercent,
                            headerLeft = "${today.upperName} • УРОК ${lesson.number}/${todayLessons.size}",
                            headerRight = "осталось $remainingMinutes мин",
                            title = lesson.subject,
                            subtitle = "${lesson.startTime} — ${lesson.endTime}",
                            nextLessons = upcoming,
                            footerNote = if (upcoming.isEmpty()) "После этого урока домой" else null
                        )
                    }

                    // State 2: Break before next lesson
                    val nextLesson = todayLessons.getOrNull(index + 1)
                    if (nextLesson != null) {
                        val nextStart = nextLesson.startLocalTime()
                        if (!nowTime.isBefore(end) && nowTime.isBefore(nextStart)) {
                            val minsUntil = ceilMinutes(Duration.between(nowTime, nextStart).seconds)
                            return WidgetScheduleState.InBreak(
                                day = today,
                                nextLesson = nextLesson,
                                minutesUntilNext = minsUntil,
                                headerLeft = "${today.upperName} • ПЕРЕМЕНА",
                                headerRight = "урок через $minsUntil мин",
                                title = "Далее: ${nextLesson.subject}",
                                subtitle = "${nextLesson.startTime} — ${nextLesson.endTime}",
                                nextLessons = todayLessons.drop(index + 2)
                            )
                        }
                    }
                }
            }
        }

        // State 4: School ended for today or weekend -> show next school day
        val nextDay = findNextSchoolDay(today, schedules)
        val nextLessons = schedules[nextDay].orEmpty().sortedBy { it.number }
        val firstNext = nextLessons.first()
        return WidgetScheduleState.NextSchoolDay(
            nextDay = nextDay,
            firstLesson = firstNext,
            headerLeft = "ДАЛЕЕ • ${nextDay.upperName}",
            headerRight = "1-й в ${firstNext.startTime}",
            title = firstNext.subject,
            subtitle = "${firstNext.startTime} — ${firstNext.endTime}",
            nextLessons = nextLessons.drop(1)
        )
    }

    fun calculateNextUpdateTime(
        now: LocalDateTime,
        schedules: Map<SchoolDay, List<LessonItem>>
    ): LocalDateTime {
        val state = calculate(now, schedules)
        val nextMinuteBoundary = now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(1)

        return when (state) {
            is WidgetScheduleState.InLesson,
            is WidgetScheduleState.InBreak,
            is WidgetScheduleState.BeforeSchool -> nextMinuteBoundary

            is WidgetScheduleState.NextSchoolDay -> {
                // Roll over cleanly right after midnight so the day name and "ДО УРОКОВ" update promptly
                val midnight = now.toLocalDate().plusDays(1).atStartOfDay().plusSeconds(1)
                val thirtyMinsLater = now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(30)
                if (midnight.isBefore(thirtyMinsLater)) midnight else thirtyMinsLater
            }
        }
    }

    private fun findNextSchoolDay(
        today: SchoolDay?,
        schedules: Map<SchoolDay, List<LessonItem>>
    ): SchoolDay {
        var candidate = today?.nextSchoolDay() ?: SchoolDay.MONDAY
        repeat(SchoolDay.entries.size) {
            if (!schedules[candidate].isNullOrEmpty()) {
                return candidate
            }
            candidate = candidate.nextSchoolDay()
        }
        return SchoolDay.MONDAY
    }

    private fun ceilMinutes(seconds: Long): Long =
        ((seconds + 59L) / 60L).coerceAtLeast(1L)

    private fun formatUntil(minutes: Long): String {
        return if (minutes < 60L) {
            "через $minutes мин"
        } else {
            val h = minutes / 60L
            val m = minutes % 60L
            if (m == 0L) "через $h ч" else "через $h ч $m мин"
        }
    }
}
