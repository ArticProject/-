package com.example.model

import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter

enum class SchoolDay(
    val shortName: String,
    val displayName: String,
    val upperName: String,
    val dayOfWeek: DayOfWeek
) {
    MONDAY("ПН", "Понедельник", "ПОНЕДЕЛЬНИК", DayOfWeek.MONDAY),
    TUESDAY("ВТ", "Вторник", "ВТОРНИК", DayOfWeek.TUESDAY),
    WEDNESDAY("СР", "Среда", "СРЕДА", DayOfWeek.WEDNESDAY),
    THURSDAY("ЧТ", "Четверг", "ЧЕТВЕРГ", DayOfWeek.THURSDAY),
    FRIDAY("ПТ", "Пятница", "ПЯТНИЦА", DayOfWeek.FRIDAY);

    fun nextSchoolDay(): SchoolDay = when (this) {
        MONDAY -> TUESDAY
        TUESDAY -> WEDNESDAY
        WEDNESDAY -> THURSDAY
        THURSDAY -> FRIDAY
        FRIDAY -> MONDAY
    }

    companion object {
        fun fromDayOfWeek(dayOfWeek: DayOfWeek): SchoolDay? =
            entries.firstOrNull { it.dayOfWeek == dayOfWeek }

        fun currentOrNextSchoolDay(dayOfWeek: DayOfWeek): SchoolDay =
            fromDayOfWeek(dayOfWeek) ?: MONDAY
    }
}

data class LessonItem(
    val number: Int,
    val startTime: String,
    val endTime: String,
    val subject: String,
    val room: String = ""
) {
    fun startLocalTime(): LocalTime = LocalTime.parse(startTime, TIME_FORMATTER)
    fun endLocalTime(): LocalTime = LocalTime.parse(endTime, TIME_FORMATTER)

    companion object {
        val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("H:mm")
    }
}

object DefaultScheduleData {
    val defaultSchedules: Map<SchoolDay, List<LessonItem>> = mapOf(
        SchoolDay.MONDAY to listOf(
            LessonItem(1, "09:00", "09:45", "Информатика"),
            LessonItem(2, "10:05", "10:50", "Химия"),
            LessonItem(3, "11:00", "11:45", "Русский язык"),
            LessonItem(4, "11:55", "12:40", "Алгебра"),
            LessonItem(5, "12:50", "13:35", "Геометрия"),
            LessonItem(6, "13:45", "14:30", "История"),
            LessonItem(7, "14:50", "15:35", "Физика")
        ),
        SchoolDay.TUESDAY to listOf(
            LessonItem(1, "08:00", "08:45", "Биология"),
            LessonItem(2, "08:55", "09:40", "География"),
            LessonItem(3, "10:00", "10:45", "Алгебра"),
            LessonItem(4, "11:05", "11:50", "Русский язык"),
            LessonItem(5, "12:00", "12:45", "Геометрия"),
            LessonItem(6, "12:55", "13:40", "Труд (технология)"),
            LessonItem(7, "14:00", "14:45", "Ин. яз.")
        ),
        SchoolDay.WEDNESDAY to listOf(
            LessonItem(1, "08:00", "08:45", "Обществознание"),
            LessonItem(2, "08:55", "09:40", "Русский язык"),
            LessonItem(3, "10:00", "10:45", "Литература"),
            LessonItem(4, "11:05", "11:50", "Физика"),
            LessonItem(5, "12:00", "12:45", "Алгебра"),
            LessonItem(6, "12:55", "13:40", "Ин. яз."),
            LessonItem(7, "14:00", "14:45", "Вероятность и статистика")
        ),
        SchoolDay.THURSDAY to listOf(
            LessonItem(1, "08:00", "08:45", "ОБЗР"),
            LessonItem(2, "08:55", "09:40", "Физическая культура"),
            LessonItem(3, "10:00", "10:45", "Русский язык"),
            LessonItem(4, "11:05", "11:50", "География"),
            LessonItem(5, "12:00", "12:45", "Подгот. к ОГЭ по матем."),
            LessonItem(6, "12:55", "13:40", "Химия")
        ),
        SchoolDay.FRIDAY to listOf(
            LessonItem(1, "08:00", "08:45", "Ин. яз."),
            LessonItem(2, "08:55", "09:40", "Физика"),
            LessonItem(3, "10:00", "10:45", "История"),
            LessonItem(4, "11:05", "11:50", "Биология"),
            LessonItem(5, "12:00", "12:45", "Литература"),
            LessonItem(6, "12:55", "13:40", "Физическая культура")
        )
    )
}
