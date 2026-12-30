package io.github.tranvanmanh9325.todolist.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.tranvanmanh9325.todolist.R
import io.github.tranvanmanh9325.todolist.data.Task
import io.github.tranvanmanh9325.todolist.domain.TaskView
import io.github.tranvanmanh9325.todolist.domain.select

private fun TaskView.label() = when (this) {
    TaskView.INBOX -> R.string.nav_inbox
    TaskView.TODAY -> R.string.nav_today
    TaskView.UPCOMING -> R.string.nav_upcoming
    TaskView.COMPLETED -> R.string.nav_completed
}

/** The editor target: a task being edited, or null for a new one. */
private data class Editing(val task: Task?)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(model: TasksViewModel) {
    var view by rememberSaveable { mutableStateOf(TaskView.TODAY) }
    var projectId by rememberSaveable { mutableStateOf<Long?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var editing by remember { mutableStateOf<Editing?>(null) }
    var menu by remember { mutableStateOf(false) }
    var confirmDeleteAccount by remember { mutableStateOf(false) }
    var newProject by rememberSaveable { mutableStateOf<String?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { model.refresh() }
    val visible = model.tasks.select(view, query, projectId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = { model.refresh() }) { Icon(Icons.Default.Refresh, stringResource(R.string.common_retry)) }
                    Box {
                        IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, stringResource(R.string.nav_settings)) }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(text = { Text(stringResource(R.string.project_new)) }, onClick = { menu = false; newProject = "" })
                            DropdownMenuItem(text = { Text(stringResource(R.string.nav_logout)) }, onClick = { menu = false; model.logout() })
                            DropdownMenuItem(text = { Text(stringResource(R.string.settings_deleteAccount)) }, onClick = { menu = false; confirmDeleteAccount = true })
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = Editing(null) }) { Icon(Icons.Default.Add, stringResource(R.string.nav_addTask)) }
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (model.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(stringResource(R.string.nav_search)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskView.entries.forEach {
                    FilterChip(selected = projectId == null && view == it, onClick = { view = it; projectId = null }, label = { Text(stringResource(it.label())) })
                }
                model.projects.forEach {
                    FilterChip(selected = projectId == it.id, onClick = { projectId = it.id }, label = { Text(it.name) })
                }
            }
            model.error?.let { Text(errorText(it), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
            if (visible.isEmpty() && !model.loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(if (view == TaskView.COMPLETED) R.string.empty_none else R.string.empty_title))
                }
            }
            LazyColumn(Modifier.fillMaxSize()) {
                items(visible, key = { it.id }) { task ->
                    ListItem(
                        modifier = Modifier.clickable { editing = Editing(task) },
                        leadingContent = { Checkbox(checked = task.completedAt != null, onCheckedChange = { model.toggle(task) }) },
                        headlineContent = {
                            Text(task.title, textDecoration = if (task.completedAt != null) TextDecoration.LineThrough else null)
                        },
                        supportingContent = {
                            val meta = listOfNotNull(task.dueDate, task.dueTime?.take(5), if (task.priority < 4) "P${task.priority}" else null)
                            if (meta.isNotEmpty()) Text(meta.joinToString(" · "))
                        },
                        trailingContent = {
                            IconButton(onClick = { model.delete(task) }) { Icon(Icons.Default.Delete, stringResource(R.string.task_delete)) }
                        },
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    editing?.let { target ->
        TaskEditor(
            task = target.task,
            projects = model.projects,
            defaultProjectId = projectId,
            defaultToday = view == TaskView.TODAY && projectId == null,
            onDismiss = { editing = null },
            onSave = { input -> model.save(target.task?.id, input); editing = null },
        )
    }

    newProject?.let { name ->
        AlertDialog(
            onDismissRequest = { newProject = null },
            title = { Text(stringResource(R.string.project_new)) },
            text = { OutlinedTextField(name, { newProject = it.take(100) }, singleLine = true, label = { Text(stringResource(R.string.project_name)) }) },
            confirmButton = {
                TextButton(enabled = name.isNotBlank(), onClick = { model.createProject(name.trim()); newProject = null }) { Text(stringResource(R.string.common_save)) }
            },
            dismissButton = { TextButton(onClick = { newProject = null }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }

    if (confirmDeleteAccount) {
        AlertDialog(
            onDismissRequest = { confirmDeleteAccount = false },
            text = { Text(stringResource(R.string.settings_deleteConfirm)) },
            confirmButton = { TextButton(onClick = { confirmDeleteAccount = false; model.deleteAccount() }) { Text(stringResource(R.string.task_delete)) } },
            dismissButton = { TextButton(onClick = { confirmDeleteAccount = false }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
}
