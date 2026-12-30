package io.github.tranvanmanh9325.todolist.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.tranvanmanh9325.todolist.R
import io.github.tranvanmanh9325.todolist.data.Project
import io.github.tranvanmanh9325.todolist.data.Task
import io.github.tranvanmanh9325.todolist.data.TaskInput
import java.time.LocalDate
import java.time.LocalTime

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
    val context = LocalContext.current
    val repeats = listOf(
        "NONE" to R.string.repeat_NONE, "DAILY" to R.string.repeat_DAILY, "WEEKDAYS" to R.string.repeat_WEEKDAYS,
        "WEEKLY" to R.string.repeat_WEEKLY, "MONTHLY" to R.string.repeat_MONTHLY, "YEARLY" to R.string.repeat_YEARLY,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(enabled = input.title.isNotBlank(), onClick = { onSave(input) }) { Text(stringResource(R.string.common_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(input.title, { input = input.copy(title = it.take(500)) }, label = { Text(stringResource(R.string.task_title)) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    input.description.orEmpty(),
                    { input = input.copy(description = it.take(5000).ifEmpty { null }) },
                    label = { Text(stringResource(R.string.task_description)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(
                    onClick = {
                        val date = input.dueDate?.let(LocalDate::parse) ?: LocalDate.now()
                        DatePickerDialog(context, { _, y, m, d -> input = input.copy(dueDate = LocalDate.of(y, m + 1, d).toString()) }, date.year, date.monthValue - 1, date.dayOfMonth).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(input.dueDate ?: stringResource(R.string.task_date)) }
                if (input.dueDate != null) {
                    OutlinedButton(
                        onClick = {
                            val time = input.dueTime?.let(LocalTime::parse) ?: LocalTime.of(9, 0)
                            TimePickerDialog(context, { _, h, m -> input = input.copy(dueTime = LocalTime.of(h, m).toString()) }, time.hour, time.minute, true).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(input.dueTime?.take(5) ?: stringResource(R.string.task_time)) }
                    TextButton(onClick = { input = input.copy(dueDate = null, dueTime = null, repeatRule = "NONE", reminderMinutes = null) }) {
                        Text("${stringResource(R.string.task_date)}: ${stringResource(R.string.task_none)}")
                    }
                    Choice(
                        label = stringResource(repeats.first { it.first == input.repeatRule }.second),
                        options = repeats.map { it.first to stringResource(it.second) },
                        onSelect = { input = input.copy(repeatRule = it) },
                    )
                }
                if (input.dueTime != null) {
                    val none = stringResource(R.string.task_none)
                    val atTime = stringResource(R.string.task_atTime)
                    val before = listOf(10, 30, 60, 120, 1440).map { it to stringResource(R.string.task_minutesBefore, it) }
                    val options = listOf<Pair<Int?, String>>(null to none, 0 to atTime) + before
                    Choice(
                        label = "${stringResource(R.string.task_reminder)}: ${options.firstOrNull { it.first == input.reminderMinutes }?.second ?: none}",
                        options = options,
                        onSelect = { input = input.copy(reminderMinutes = it) },
                    )
                }
                Choice(
                    label = "${stringResource(R.string.task_priority)}: P${input.priority}",
                    options = (1..4).map { it to "P$it" },
                    onSelect = { input = input.copy(priority = it) },
                )
                val inbox = stringResource(R.string.nav_inbox)
                Choice(
                    label = projects.firstOrNull { it.id == input.projectId }?.name ?: inbox,
                    options = listOf<Pair<Long?, String>>(null to inbox) + projects.map { it.id to it.name },
                    onSelect = { input = input.copy(projectId = it) },
                )
            }
        },
    )
}

@Composable
private fun <T> Choice(label: String, options: List<Pair<T, String>>, onSelect: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth()) { Text(label) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { (value, text) ->
                DropdownMenuItem(text = { Text(text) }, onClick = { open = false; onSelect(value) })
            }
        }
    }
}
