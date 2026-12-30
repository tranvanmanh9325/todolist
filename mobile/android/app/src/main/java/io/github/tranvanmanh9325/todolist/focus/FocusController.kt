package io.github.tranvanmanh9325.todolist.focus

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import io.github.tranvanmanh9325.todolist.domain.BREAK_MINUTES
import io.github.tranvanmanh9325.todolist.domain.DEFAULT_FOCUS_MINUTES
import io.github.tranvanmanh9325.todolist.domain.FocusTimer
import io.github.tranvanmanh9325.todolist.domain.focusTimer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

private const val TIMER = "timer"
private const val SOUND = "sound"

/** The one running focus timer. It survives process death; [record] is called with the minutes spent. */
class FocusController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val record: (taskId: Long?, minutes: Int, finishedAt: Long) -> Unit,
) {
    private val prefs = context.getSharedPreferences("focus", Context.MODE_PRIVATE)
    private val ambient = Ambient()
    private var finishing: Job? = null

    var timer by mutableStateOf(
        prefs.getString(TIMER, null)?.let { runCatching { Json.decodeFromString<FocusTimer>(it) }.getOrNull() },
    )
        private set
    var sound by mutableStateOf(Sound.entries.firstOrNull { it.name == prefs.getString(SOUND, null) } ?: Sound.OFF)
        private set

    init {
        watch()
        play()
    }

    fun start(taskId: Long?, title: String, minutes: Int?) {
        stop()
        set(focusTimer(taskId, title, minutes ?: DEFAULT_FOCUS_MINUTES, false, System.currentTimeMillis()))
    }

    fun toggle() {
        val current = timer ?: return
        val now = System.currentTimeMillis()
        set(if (current.endsAt == null) current.resume(now) else current.pause(now))
    }

    fun stop() {
        val current = timer ?: return
        val now = System.currentTimeMillis()
        set(null)
        if (!current.onBreak && current.spentMinutes(now) >= 1) record(current.taskId, current.spentMinutes(now), now)
    }

    fun choose(next: Sound) {
        sound = next
        prefs.edit { putString(SOUND, next.name) }
        play()
    }

    /** Signing out: nothing is recorded, and the next account starts clean. */
    fun clear() = set(null)

    fun release() = ambient.stop()

    private fun set(next: FocusTimer?) {
        timer = next
        prefs.edit { if (next == null) remove(TIMER) else putString(TIMER, Json.encodeToString(next)) }
        context.showFocusNotifications(next)
        watch()
        play()
    }

    private fun play() {
        val current = timer
        ambient.play(if (current?.endsAt != null && !current.onBreak) sound else Sound.OFF)
    }

    private fun watch() {
        finishing?.cancel()
        val current = timer ?: return
        val endsAt = current.endsAt ?: return
        finishing = scope.launch {
            delay(endsAt - System.currentTimeMillis())
            finishing = null
            // The break waits for the user to start it. Set directly, so the "finished" alert is left alone.
            val next = if (current.onBreak) {
                null
            } else {
                focusTimer(current.taskId, current.title, BREAK_MINUTES, true, 0).copy(endsAt = null)
            }
            timer = next
            prefs.edit { if (next == null) remove(TIMER) else putString(TIMER, Json.encodeToString(next)) }
            ambient.stop()
            if (!current.onBreak) record(current.taskId, (current.totalMs / 60_000).toInt(), endsAt)
        }
    }
}
