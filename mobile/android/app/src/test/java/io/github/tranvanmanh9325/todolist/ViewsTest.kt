package io.github.tranvanmanh9325.todolist

import io.github.tranvanmanh9325.todolist.data.Task
import io.github.tranvanmanh9325.todolist.domain.TaskView
import io.github.tranvanmanh9325.todolist.domain.reminderAt
import io.github.tranvanmanh9325.todolist.domain.select
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ViewsTest {
    private val today = LocalDate.of(2026, 12, 31)
    private val tasks = listOf(
        Task(1, "a", dueDate = "2026-12-30"),
        Task(2, "b", dueDate = "2026-12-31", projectId = 7),
        Task(3, "c", dueDate = "2027-01-05"),
        Task(4, "Buy MILK", completedAt = "2026-12-31T00:00:00Z"),
    )

    private fun ids(view: TaskView, query: String = "", projectId: Long? = null) =
        tasks.select(view, query, projectId, today).map { it.id }

    @Test
    fun filtersEachView() {
        assertEquals(listOf(1L, 2L), ids(TaskView.TODAY))
        assertEquals(listOf(3L), ids(TaskView.UPCOMING))
        assertEquals(listOf(1L, 3L), ids(TaskView.INBOX))
        assertEquals(listOf(4L), ids(TaskView.COMPLETED))
        assertEquals(listOf(2L), ids(TaskView.INBOX, projectId = 7))
        assertEquals(listOf(4L), ids(TaskView.INBOX, query = "milk"))
    }

    @Test
    fun reminderCanFallOnThePreviousDay() {
        val task = Task(1, "a", dueDate = "2027-01-01", dueTime = "00:10:00", reminderMinutes = 30)
        assertEquals(LocalDateTime.of(2026, 12, 31, 23, 40), task.reminderAt())
        assertNull(Task(2, "b", dueDate = "2027-01-01").reminderAt())
    }
}
