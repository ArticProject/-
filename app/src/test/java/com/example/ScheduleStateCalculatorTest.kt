package com.example

import com.example.model.DefaultScheduleData
import com.example.model.SchoolDay
import com.example.widget.ScheduleStateCalculator
import com.example.widget.WidgetScheduleState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class ScheduleStateCalculatorTest {

    private val schedules = DefaultScheduleData.defaultSchedules

    @Test
    fun mondayBeforeSchoolShows0900Start() {
        // Monday 2026-11-30 at 08:30
        val now = LocalDateTime.of(2026, 11, 30, 8, 30, 0)
        val state = ScheduleStateCalculator.calculate(now, schedules)

        assertTrue(state is WidgetScheduleState.BeforeSchool)
        val before = state as WidgetScheduleState.BeforeSchool
        assertEquals(SchoolDay.MONDAY, before.day)
        assertEquals("ПОНЕДЕЛЬНИК • ДО УРОКОВ", before.headerLeft)
        assertEquals("через 30 мин", before.headerRight)
        assertEquals("Информатика", before.title)
        assertEquals("09:00 — 09:45", before.subtitle)
        assertEquals(6, before.nextLessons.size)
    }

    @Test
    fun tuesdayInFirstLessonShowsRemainingMinutes() {
        // Tuesday 2026-12-01 at 08:15
        val now = LocalDateTime.of(2026, 12, 1, 8, 15, 0)
        val state = ScheduleStateCalculator.calculate(now, schedules)

        assertTrue(state is WidgetScheduleState.InLesson)
        val inLesson = state as WidgetScheduleState.InLesson
        assertEquals("ВТОРНИК • УРОК 1/7", inLesson.headerLeft)
        assertEquals("осталось 30 мин", inLesson.headerRight)
        assertEquals("Биология", inLesson.title)
        assertEquals("08:00 — 08:45", inLesson.subtitle)
        assertEquals(null, inLesson.footerNote)
        assertEquals("География", inLesson.nextLessons.first().subject)
    }

    @Test
    fun wednesdayBreakShowsNextLesson() {
        // Wednesday 2026-12-02 at 09:50 (between 2nd 09:40 and 3rd 10:00)
        val now = LocalDateTime.of(2026, 12, 2, 9, 50, 0)
        val state = ScheduleStateCalculator.calculate(now, schedules)

        assertTrue(state is WidgetScheduleState.InBreak)
        val inBreak = state as WidgetScheduleState.InBreak
        assertEquals("СРЕДА • ПЕРЕМЕНА", inBreak.headerLeft)
        assertEquals("урок через 10 мин", inBreak.headerRight)
        assertEquals("Далее: Литература", inBreak.title)
        assertEquals("10:00 — 10:45", inBreak.subtitle)
        assertEquals("Физика", inBreak.nextLessons.first().subject)
    }

    @Test
    fun thursdayLastLessonShowsGoHomeNote() {
        // Thursday 2026-12-03 at 13:10 (6th lesson 12:55-13:40 Химия)
        val now = LocalDateTime.of(2026, 12, 3, 13, 10, 0)
        val state = ScheduleStateCalculator.calculate(now, schedules)

        assertTrue(state is WidgetScheduleState.InLesson)
        val inLesson = state as WidgetScheduleState.InLesson
        assertEquals("ЧЕТВЕРГ • УРОК 6/6", inLesson.headerLeft)
        assertEquals("Химия", inLesson.title)
        assertEquals("После этого урока домой", inLesson.footerNote)
    }

    @Test
    fun fridayEveningSwitchesToMonday() {
        // Friday 2026-12-04 at 14:00
        val now = LocalDateTime.of(2026, 12, 4, 14, 0, 0)
        val state = ScheduleStateCalculator.calculate(now, schedules)

        assertTrue(state is WidgetScheduleState.NextSchoolDay)
        val next = state as WidgetScheduleState.NextSchoolDay
        assertEquals(SchoolDay.MONDAY, next.nextDay)
        assertEquals("ДАЛЕЕ • ПОНЕДЕЛЬНИК", next.headerLeft)
        assertEquals("1-й в 09:00", next.headerRight)
        assertEquals("Информатика", next.title)
    }

    @Test
    fun sundaySwitchesToMonday() {
        // Sunday 2026-12-06 at 12:00
        val now = LocalDateTime.of(2026, 12, 6, 12, 0, 0)
        val state = ScheduleStateCalculator.calculate(now, schedules)

        assertTrue(state is WidgetScheduleState.NextSchoolDay)
        val next = state as WidgetScheduleState.NextSchoolDay
        assertEquals(SchoolDay.MONDAY, next.nextDay)
        assertEquals("ДАЛЕЕ • ПОНЕДЕЛЬНИК", next.headerLeft)
        assertEquals("1-й в 09:00", next.headerRight)
    }
}
