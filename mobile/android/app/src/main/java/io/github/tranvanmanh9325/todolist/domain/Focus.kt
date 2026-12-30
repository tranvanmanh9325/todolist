package io.github.tranvanmanh9325.todolist.domain

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import kotlinx.serialization.Serializable

const val DEFAULT_FOCUS_MINUTES = 25
const val BREAK_MINUTES = 5

@Serializable
data class FocusTimer(
    val taskId: Long?,
    val title: String,
    val onBreak: Boolean,
    val totalMs: Long,
    /** Set while running; an absolute time keeps the timer right after the process is gone. */
    val endsAt: Long?,
    /** Time left while paused. */
    val leftMs: Long,
) {
    fun timeLeft(now: Long): Long = (endsAt?.let { it - now } ?: leftMs).coerceIn(0, leftMs)

    fun pause(now: Long) = copy(leftMs = timeLeft(now), endsAt = null)

    fun resume(now: Long) = copy(endsAt = now + leftMs)

    /** Whole minutes actually spent, which is what gets recorded. */
    fun spentMinutes(now: Long) = ((totalMs - timeLeft(now)) / 60_000).toInt()
}

fun focusTimer(taskId: Long?, title: String, minutes: Int, onBreak: Boolean, now: Long): FocusTimer {
    val total = minutes * 60_000L
    return FocusTimer(taskId, title, onBreak, total, now + total, total)
}

/** 04:59, or 1:04:59 from an hour up. */
fun clock(ms: Long): String {
    val seconds = (ms + 999) / 1000
    val rest = "%02d:%02d".format(seconds / 60 % 60, seconds % 60)
    return if (seconds >= 3600) "${seconds / 3600}:$rest" else rest
}

enum class TimeUnitName { MINUTES, HOURS, DAYS }

/** How far off a deadline is; negative once it has passed. Null when there is nothing to count. */
data class Countdown(val amount: Long, val unit: TimeUnitName)

fun countdown(dueDate: String, dueTime: String?, now: LocalDateTime = LocalDateTime.now()): Countdown? {
    val date = LocalDate.parse(dueDate)
    if (dueTime == null) {
        val days = ChronoUnit.DAYS.between(now.toLocalDate(), date)
        return if (days == 0L) null else Countdown(days, TimeUnitName.DAYS)
    }
    val seconds = Duration.between(now, date.atTime(LocalTime.parse(dueTime))).seconds
    val minutes = Math.floorDiv(seconds + 30, 60L)
    return when {
        kotlin.math.abs(minutes) < 60 -> Countdown(minutes, TimeUnitName.MINUTES)
        kotlin.math.abs(minutes) < 48 * 60 -> Countdown(minutes / 60, TimeUnitName.HOURS)
        else -> Countdown(minutes / 1440, TimeUnitName.DAYS)
    }
}
