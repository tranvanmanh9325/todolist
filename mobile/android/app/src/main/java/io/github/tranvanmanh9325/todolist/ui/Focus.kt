package io.github.tranvanmanh9325.todolist.ui

import android.icu.text.RelativeDateTimeFormatter
import android.icu.util.ULocale
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.tranvanmanh9325.todolist.R
import io.github.tranvanmanh9325.todolist.data.DailyFocus
import io.github.tranvanmanh9325.todolist.domain.Countdown
import io.github.tranvanmanh9325.todolist.domain.DEFAULT_FOCUS_MINUTES
import io.github.tranvanmanh9325.todolist.domain.TimeUnitName
import io.github.tranvanmanh9325.todolist.domain.clock
import io.github.tranvanmanh9325.todolist.focus.FocusController
import io.github.tranvanmanh9325.todolist.focus.Sound
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.delay

private fun Sound.label() = when (this) {
    Sound.OFF -> R.string.sound_off
    Sound.RAIN -> R.string.sound_rain
    Sound.BROWN -> R.string.sound_brown
    Sound.WHITE -> R.string.sound_white
}

/** "in 3 days", "2 hours ago", in the language of the interface. */
fun Countdown.text(locale: Locale): String = RelativeDateTimeFormatter.getInstance(ULocale.forLocale(locale)).format(
    abs(amount).toDouble(),
    if (amount < 0) RelativeDateTimeFormatter.Direction.LAST else RelativeDateTimeFormatter.Direction.NEXT,
    when (unit) {
        TimeUnitName.MINUTES -> RelativeDateTimeFormatter.RelativeUnit.MINUTES
        TimeUnitName.HOURS -> RelativeDateTimeFormatter.RelativeUnit.HOURS
        TimeUnitName.DAYS -> RelativeDateTimeFormatter.RelativeUnit.DAYS
    },
)

/** The running timer: a ring, pause and stop, and the ambient sound. */
@Composable
fun FocusBar(focus: FocusController, modifier: Modifier = Modifier) {
    val timer = focus.timer ?: return
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(timer) {
        while (true) {
            now = System.currentTimeMillis()
            delay(250)
        }
    }
    val left = timer.timeLeft(now)
    val accent = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant
    Column(modifier.material(RoundedCornerShape(24.dp)).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(68.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(62.dp)) {
                    val stroke = Stroke(5.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(track, 0f, 360f, false, style = stroke)
                    drawArc(accent, -90f, 360f * (1 - left.toFloat() / timer.totalMs), false, style = stroke)
                }
                Text(clock(left), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            }
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text(stringResource(if (timer.onBreak) R.string.focus_break else R.string.focus_title), fontWeight = FontWeight.SemiBold)
                if (timer.title.isNotEmpty()) Text(timer.title, style = MaterialTheme.typography.bodySmall, maxLines = 2)
            }
            TextButton(onClick = focus::toggle) {
                Text(stringResource(if (timer.endsAt == null) R.string.focus_resume else R.string.focus_pause))
            }
            TextButton(onClick = focus::stop) { Text(stringResource(R.string.focus_stop)) }
        }
        if (!timer.onBreak) {
            var menu by remember { mutableStateOf(false) }
            Box {
                TextButton(onClick = { menu = true }) {
                    Text("${stringResource(R.string.focus_sound)}: ${stringResource(focus.sound.label())}")
                }
                GlassMenu(menu, { menu = false }) {
                    Sound.entries.forEach {
                        GlassMenuItem(stringResource(it.label()), { focus.choose(it); menu = false }, selected = it == focus.sound)
                    }
                }
            }
        }
    }
}

/** Focus minutes over the last seven days, with a button to start a session that has no task. */
@Composable
fun FocusStats(days: List<DailyFocus>, locale: Locale, onStart: () -> Unit) {
    val today = LocalDate.now()
    val week = (6L downTo 0L).map { offset ->
        val day = today.minusDays(offset)
        day to (days.firstOrNull { it.day == day.toString() }?.minutes ?: 0L)
    }
    val best = week.maxOf { it.second }.coerceAtLeast(1)
    Column(Modifier.fillMaxWidth().material(RoundedCornerShape(22.dp)).padding(14.dp), Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.focus_stats), fontWeight = FontWeight.SemiBold)
        Text(
            stringResource(R.string.focus_summary, week.last().second.toInt(), week.sumOf { it.second }.toInt()),
            style = MaterialTheme.typography.bodySmall,
        )
        Row(Modifier.fillMaxWidth().height(72.dp), verticalAlignment = Alignment.Bottom) {
            week.forEach { (day, minutes) ->
                val name = day.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
                val spoken = "$name: ${stringResource(R.string.task_minutes, minutes.toInt())}"
                Column(
                    Modifier.weight(1f).fillMaxHeight().clearAndSetSemantics { contentDescription = spoken },
                    Arrangement.Bottom,
                    Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.BottomCenter) {
                        val accent = MaterialTheme.colorScheme.primary
                        Canvas(Modifier.size(14.dp, 48.dp)) {
                            val bar = (size.height * minutes / best).coerceAtLeast(4.dp.toPx())
                            drawRoundRect(
                                accent,
                                Offset(0f, size.height - bar),
                                Size(size.width, bar),
                                androidx.compose.ui.geometry.CornerRadius(size.width / 2),
                            )
                        }
                    }
                    Text(name, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }
        }
        GlossyButton(stringResource(R.string.focus_startFor, DEFAULT_FOCUS_MINUTES), onClick = onStart, modifier = Modifier.fillMaxWidth())
    }
}
