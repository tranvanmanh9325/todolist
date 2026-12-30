package io.github.tranvanmanh9325.todolist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.tranvanmanh9325.todolist.R
import io.github.tranvanmanh9325.todolist.data.Project
import io.github.tranvanmanh9325.todolist.data.Task
import io.github.tranvanmanh9325.todolist.data.TaskInput
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun TaskEditor(
    task: Task?,
    projects: List<Project>,
    defaultProjectId: Long?,
    defaultToday: Boolean,
    onDismiss: () -> Unit,
    onSave: (TaskInput) -> Unit,
) {
    var input by remember {
        mutableStateOf(
            task?.toInput() ?: TaskInput(
                title = "",
                projectId = defaultProjectId,
                dueDate = if (defaultToday) LocalDate.now().toString() else null,
            ),
        )
    }
    val repeats = listOf(
        "NONE" to R.string.repeat_NONE, "DAILY" to R.string.repeat_DAILY, "WEEKDAYS" to R.string.repeat_WEEKDAYS,
        "WEEKLY" to R.string.repeat_WEEKLY, "MONTHLY" to R.string.repeat_MONTHLY, "YEARLY" to R.string.repeat_YEARLY,
    )
    var picking by remember { mutableStateOf<Picking?>(null) }
    val toggle = { target: Picking -> picking = if (picking == target) null else target }
    val locale = rememberUiLocale()
    val none = stringResource(R.string.task_none)

    GlassDialog(
        onDismiss = onDismiss,
        confirm = stringResource(R.string.common_save),
        confirmEnabled = input.title.isNotBlank(),
        onConfirm = { onSave(input) },
    ) {
        GlassTextField(input.title, { input = input.copy(title = it.take(500)) }, stringResource(R.string.task_title))
        GlassTextField(
            input.description.orEmpty(),
            { input = input.copy(description = it.take(5000).ifEmpty { null }) },
            stringResource(R.string.task_description),
        )

        val date = input.dueDate?.let(LocalDate::parse)
        GlassField(
            label = stringResource(R.string.task_date),
            value = date?.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)) ?: none,
            expanded = picking == Picking.DATE,
            onClick = { toggle(Picking.DATE) },
        )
        if (picking == Picking.DATE) {
            GlassCalendar(date) { input = input.copy(dueDate = it.toString()); picking = null }
        }
        if (date != null) {
            GlassField(
                label = stringResource(R.string.task_time),
                value = input.dueTime?.take(5) ?: none,
                expanded = picking == Picking.TIME,
                onClick = {
                    if (input.dueTime == null) input = input.copy(dueTime = "09:00")
                    toggle(Picking.TIME)
                },
            )
            if (picking == Picking.TIME) {
                GlassTimeWheel(input.dueTime?.let(LocalTime::parse) ?: LocalTime.of(9, 0)) { input = input.copy(dueTime = it.toString()) }
            }
            GlassChip("${stringResource(R.string.common_clear)}: ${stringResource(R.string.task_date)}", selected = false, onClick = {
                picking = null
                input = input.copy(dueDate = null, dueTime = null, repeatRule = "NONE", reminderMinutes = null)
            })
            GlassSelect(
                label = stringResource(R.string.task_repeat),
                selected = input.repeatRule,
                choices = repeats.map { Choice(it.first, stringResource(it.second)) },
                onSelect = { input = input.copy(repeatRule = it) },
            )
        }
        if (input.dueTime != null) {
            val atTime = stringResource(R.string.task_atTime)
            val before = listOf(10, 30, 60, 120, 1440).map { Choice<Int?>(it, stringResource(R.string.task_minutesBefore, it)) }
            GlassSelect(
                label = stringResource(R.string.task_reminder),
                selected = input.reminderMinutes,
                choices = listOf(Choice<Int?>(null, none), Choice<Int?>(0, atTime)) + before,
                onSelect = { input = input.copy(reminderMinutes = it) },
            )
        }
        val dark = isSystemInDarkTheme()
        GlassSelect(
            label = stringResource(R.string.task_priority),
            selected = input.priority,
            choices = (1..4).map { Choice(it, "P$it", { Dot(priorityColor(it, dark)) }) },
            onSelect = { input = input.copy(priority = it) },
        )
        val inbox = stringResource(R.string.nav_inbox)
        GlassSelect(
            label = stringResource(R.string.task_project),
            selected = input.projectId,
            choices = listOf(Choice<Long?>(null, inbox)) + projects.map { Choice<Long?>(it.id, it.name) },
            onSelect = { input = input.copy(projectId = it) },
        )
    }
}

private enum class Picking { DATE, TIME }

@Composable
private fun Dot(color: Color) {
    Box(Modifier.size(12.dp).background(color, CircleShape))
}
