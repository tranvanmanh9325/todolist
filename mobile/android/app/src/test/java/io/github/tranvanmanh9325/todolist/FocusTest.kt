package io.github.tranvanmanh9325.todolist

import io.github.tranvanmanh9325.todolist.domain.Countdown
import io.github.tranvanmanh9325.todolist.domain.TimeUnitName
import io.github.tranvanmanh9325.todolist.domain.clock
import io.github.tranvanmanh9325.todolist.domain.countdown
import io.github.tranvanmanh9325.todolist.domain.focusTimer
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private const val MINUTE = 60_000L

class FocusTest {
    @Test fun pausedTimeIsNotCounted() {
        val paused = focusTimer(null, "", 25, false, 0).pause(10 * MINUTE)
        assertEquals(15 * MINUTE, paused.timeLeft(60 * MINUTE))
        val resumed = paused.resume(60 * MINUTE)
        assertEquals(10 * MINUTE, resumed.timeLeft(65 * MINUTE))
        assertEquals(15, resumed.spentMinutes(65 * MINUTE))
        assertEquals(25, resumed.spentMinutes(999 * MINUTE))
        assertEquals("1:04:01", clock(64 * MINUTE + 500))
    }

    @Test fun countdownPicksAUnitThatFits() {
        val now = LocalDateTime.of(2026, 12, 30, 9, 0)
        assertEquals(Countdown(45, TimeUnitName.MINUTES), countdown("2026-12-30", "09:45", now))
        assertEquals(Countdown(-2, TimeUnitName.HOURS), countdown("2026-12-30", "07:00:00", now))
        assertEquals(Countdown(6, TimeUnitName.DAYS), countdown("2027-01-05", "09:00", now))
        assertEquals(Countdown(3, TimeUnitName.DAYS), countdown("2027-01-02", null, now))
        assertNull(countdown("2026-12-30", null, now))
    }
}
