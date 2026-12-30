package io.github.tranvanmanh9325.todolist.domain

import io.github.tranvanmanh9325.todolist.data.Task
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class TaskView { INBOX, TODAY, UPCOMING, COMPLETED }

private val byDue = compareBy<Task>({ it.dueDate ?: "9999" }, { it.dueTime ?: "99" }, { it.priority }, { it.id })

fun List<Task>.select(view: TaskView, query: String = "", projectId: Long? = null, today: LocalDate = LocalDate.now()): List<Task> {
    val needle = query.trim()
    if (needle.isNotEmpty()) {
        return filter { it.title.contains(needle, true) || it.description?.contains(needle, true) == true }.sortedWith(byDue)
    }
    if (projectId != null) return filter { it.completedAt == null && it.projectId == projectId }.sortedWith(byDue)
    val now = today.toString()
    return when (view) {
        TaskView.INBOX -> filter { it.completedAt == null && it.projectId == null }.sortedWith(byDue)
        TaskView.TODAY -> filter { it.completedAt == null && it.dueDate != null && it.dueDate <= now }.sortedWith(byDue)
        TaskView.UPCOMING -> filter { it.completedAt == null && it.dueDate != null && it.dueDate > now }.sortedWith(byDue)
        TaskView.COMPLETED -> filter { it.completedAt != null }.sortedByDescending { it.completedAt }
    }
}

fun Task.reminderAt(): LocalDateTime? {
    val date = dueDate ?: return null
    val time = dueTime ?: return null
    val minutes = reminderMinutes ?: return null
    return LocalDate.parse(date).atTime(LocalTime.parse(time)).minusMinutes(minutes.toLong())
}
