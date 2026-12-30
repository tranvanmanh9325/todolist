package io.github.tranvanmanh9325.todolist.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

/** The days of [month] in weeks starting on [firstDay]; `null` marks a cell outside the month. */
fun monthCells(month: YearMonth, firstDay: DayOfWeek): List<LocalDate?> {
    val leading = (month.atDay(1).dayOfWeek.value - firstDay.value + 7) % 7
    val cells = List<LocalDate?>(leading) { null } + (1..month.lengthOfMonth()).map(month::atDay)
    return cells + List<LocalDate?>((7 - cells.size % 7) % 7) { null }
}

/** The locale for month and weekday names: the device's if the app speaks it, else English like the strings. */
fun uiLocale(device: Locale): Locale {
    val traditional = device.script == "Hant" || (device.script.isEmpty() && device.country in setOf("TW", "HK", "MO"))
    val supported = device.language in setOf("en", "vi", "ko", "ja") || (device.language == "zh" && !traditional)
    return if (supported) device else Locale.ENGLISH
}
