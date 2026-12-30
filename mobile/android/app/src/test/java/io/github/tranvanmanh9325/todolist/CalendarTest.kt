package io.github.tranvanmanh9325.todolist

import io.github.tranvanmanh9325.todolist.domain.monthCells
import io.github.tranvanmanh9325.todolist.domain.uiLocale
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

class CalendarTest {
    private val december = YearMonth.of(2026, 12) // the 1st is a Tuesday

    @Test
    fun weeksStartOnTheLocalFirstDay() {
        val monday = monthCells(december, DayOfWeek.MONDAY)
        val sunday = monthCells(december, DayOfWeek.SUNDAY)
        assertEquals(LocalDate.of(2026, 12, 1), monday[1])
        assertEquals(LocalDate.of(2026, 12, 1), sunday[2])
        assertEquals(35, monday.size)
        assertEquals(31, sunday.filterNotNull().size)
        assertEquals(0, sunday.size % 7)
    }

    @Test
    fun unsupportedLanguagesGetEnglishNames() {
        assertEquals(Locale.ENGLISH, uiLocale(Locale.FRANCE))
        assertEquals(Locale.ENGLISH, uiLocale(Locale.TAIWAN))
        assertEquals(Locale.CHINA, uiLocale(Locale.CHINA))
        assertEquals(Locale.forLanguageTag("vi-VN"), uiLocale(Locale.forLanguageTag("vi-VN")))
    }
}
