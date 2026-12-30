package io.github.tranvanmanh9325.todolist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import io.github.tranvanmanh9325.todolist.R
import io.github.tranvanmanh9325.todolist.data.Task
import io.github.tranvanmanh9325.todolist.domain.TaskView
import io.github.tranvanmanh9325.todolist.domain.countdown
import io.github.tranvanmanh9325.todolist.domain.select

private fun TaskView.label() = when (this) {
    TaskView.INBOX -> R.string.nav_inbox
    TaskView.TODAY -> R.string.nav_today
    TaskView.UPCOMING -> R.string.nav_upcoming
    TaskView.COMPLETED -> R.string.nav_completed
}

private fun TaskView.icon() = when (this) {
    TaskView.INBOX -> Icons.Default.Email
    TaskView.TODAY -> Icons.Default.DateRange
    TaskView.UPCOMING -> Icons.AutoMirrored.Filled.List
    TaskView.COMPLETED -> Icons.Default.CheckCircle
}

internal fun priorityColor(priority: Int, dark: Boolean) = when (priority) {
    1 -> if (dark) Color(0xFFFF8A85) else Color(0xFFC0262F)
    2 -> if (dark) Color(0xFFFFBC5C) else Color(0xFF9A5A00)
    3 -> if (dark) Color(0xFF8DBCFF) else Color(0xFF1D56B8)
    else -> if (dark) Color(0xFFB6B6C6) else Color(0xFF53535F)
}

/** System bar insets plus the room the floating bars take. */
@Composable
private fun PaddingValues.plus(top: Dp, bottom: Dp): PaddingValues {
    val direction = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(direction) + 16.dp,
        top = calculateTopPadding() + top,
        end = calculateEndPadding(direction) + 16.dp,
        bottom = calculateBottomPadding() + bottom,
    )
}

/** The editor target: a task being edited, or null for a new one. */
private data class Editing(val task: Task?)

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
    val locale = rememberUiLocale()

    // The aurora and the list are captured together, so the floating bars refract whatever scrolls under them.
    val backdrop = rememberLayerBackdrop()
    val dark = isSystemInDarkTheme()
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().layerBackdrop(backdrop)) {
            Aurora()
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = WindowInsets.safeDrawing.asPaddingValues().plus(top = 84.dp, bottom = if (model.focus.timer == null) 172.dp else 310.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(stringResource(R.string.nav_search)) },
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        singleLine = true,
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = .7f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (model.projects.isNotEmpty()) {
                    item {
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            model.projects.forEach {
                                GlassChip(it.name, selected = projectId == it.id, onClick = { projectId = if (projectId == it.id) null else it.id })
                            }
                        }
                    }
                }
                if (view == TaskView.TODAY && projectId == null && query.isBlank()) {
                    item { FocusStats(model.focusDays, locale) { model.focus.start(null, "", null) } }
                }
                if (model.loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                model.error?.let { item { Text(errorText(it), color = MaterialTheme.colorScheme.error) } }
                if (visible.isEmpty() && !model.loading) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(top = 64.dp), contentAlignment = Alignment.Center) {
                            Text(
                                stringResource(if (view == TaskView.COMPLETED) R.string.empty_none else R.string.empty_title),
                                Modifier.material(RoundedCornerShape(24.dp)).padding(24.dp),
                            )
                        }
                    }
                }
                items(visible, key = { it.id }) { task ->
                    val done = task.completedAt != null
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .material(RoundedCornerShape(22.dp))
                            .clickable { editing = Editing(task) }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CheckOrb(done, priorityColor(task.priority, dark), stringResource(if (done) R.string.task_reopen else R.string.task_complete)) {
                            model.toggle(task)
                        }
                        Column(Modifier.weight(1f).padding(horizontal = 6.dp)) {
                            Text(task.title, fontWeight = FontWeight.Medium, textDecoration = if (done) TextDecoration.LineThrough else null)
                            val left = if (done) null else task.dueDate?.let { countdown(it, task.dueTime) }?.text(locale)
                            val meta = listOfNotNull(task.dueDate, task.dueTime?.take(5), left, if (task.priority < 4) "P${task.priority}" else null)
                            if (meta.isNotEmpty()) {
                                Text(meta.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (!done) {
                            IconButton(onClick = { model.focus.start(task.id, task.title, task.durationMinutes) }) {
                                Icon(Icons.Default.PlayArrow, stringResource(R.string.focus_start))
                            }
                        }
                        IconButton(onClick = { model.delete(task) }) { Icon(Icons.Default.Delete, stringResource(R.string.task_delete)) }
                    }
                }
            }
        }

        Row(
            Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(view.label()),
                Modifier.glass(backdrop, CircleShape).padding(horizontal = 20.dp, vertical = 10.dp),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Row(Modifier.glass(backdrop, CircleShape).padding(horizontal = 4.dp)) {
                IconButton(onClick = { model.refresh() }) { Icon(Icons.Default.Refresh, stringResource(R.string.common_retry)) }
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, stringResource(R.string.nav_settings)) }
                    GlassMenu(menu, { menu = false }) {
                        GlassMenuItem(stringResource(R.string.project_new), { menu = false; newProject = "" })
                        GlassMenuItem(stringResource(R.string.nav_logout), { menu = false; model.logout() })
                        GlassMenuItem(stringResource(R.string.settings_deleteAccount), { menu = false; confirmDeleteAccount = true })
                    }
                }
            }
        }

        Column(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(12.dp).widthIn(max = 480.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FocusBar(model.focus, Modifier.fillMaxWidth())
            GlossyButton("＋ ${stringResource(R.string.nav_addTask)}", onClick = { editing = Editing(null) })
            Row(Modifier.fillMaxWidth().glass(backdrop, CircleShape).padding(6.dp)) {
                TaskView.entries.forEach { entry ->
                    val selected = projectId == null && view == entry
                    val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                            .selectable(selected = selected, role = Role.Tab) { view = entry; projectId = null }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(entry.icon(), null, tint = color)
                        Text(stringResource(entry.label()), color = color, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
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
        GlassDialog(
            onDismiss = { newProject = null },
            title = stringResource(R.string.project_new),
            confirm = stringResource(R.string.common_save),
            confirmEnabled = name.isNotBlank(),
            onConfirm = { model.createProject(name.trim()); newProject = null },
        ) {
            GlassTextField(name, { newProject = it.take(100) }, stringResource(R.string.project_name), singleLine = true)
        }
    }

    if (confirmDeleteAccount) {
        GlassDialog(
            onDismiss = { confirmDeleteAccount = false },
            title = stringResource(R.string.settings_deleteConfirm),
            confirm = stringResource(R.string.settings_deleteAccount),
            onConfirm = { confirmDeleteAccount = false; model.deleteAccount() },
        )
    }
}
