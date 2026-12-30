package io.github.tranvanmanh9325.todolist.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.tranvanmanh9325.todolist.TodoApp
import io.github.tranvanmanh9325.todolist.data.Project
import io.github.tranvanmanh9325.todolist.data.ProjectInput
import io.github.tranvanmanh9325.todolist.data.Task
import io.github.tranvanmanh9325.todolist.data.TaskInput
import io.github.tranvanmanh9325.todolist.data.errorCode
import io.github.tranvanmanh9325.todolist.data.orThrow
import io.github.tranvanmanh9325.todolist.reminders.cancelReminders
import io.github.tranvanmanh9325.todolist.reminders.scheduleReminders
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class TasksViewModel(private val app: TodoApp) : ViewModel() {
    private val repository = app.repository

    var tasks by mutableStateOf<List<Task>>(emptyList())
        private set
    var projects by mutableStateOf<List<Project>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun refresh() = run {}

    fun save(id: Long?, input: TaskInput) = run {
        if (id == null) repository.api.create(input) else repository.api.update(id, input)
    }

    fun toggle(task: Task) = run {
        if (task.completedAt == null) repository.api.complete(task.id) else repository.api.reopen(task.id)
    }

    fun delete(task: Task) = run { repository.api.delete(task.id).orThrow() }

    fun createProject(name: String) = run { repository.api.createProject(ProjectInput(name, "#DC2626")) }

    fun logout() = viewModelScope.launch {
        cancelReminders(app)
        repository.logout()
    }

    fun deleteAccount() = run(reload = false) {
        cancelReminders(app)
        repository.deleteAccount()
    }

    /** Runs a write, then reloads so the screen always shows server state. */
    private fun run(reload: Boolean = true, action: suspend () -> Unit) {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                action()
                if (reload) {
                    tasks = repository.api.tasks()
                    projects = repository.api.projects()
                    scheduleReminders(app, tasks)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = errorCode(e)
            } finally {
                loading = false
            }
        }
    }
}
