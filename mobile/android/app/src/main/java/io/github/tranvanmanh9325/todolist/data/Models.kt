package io.github.tranvanmanh9325.todolist.data

import kotlinx.serialization.Serializable

@Serializable
data class User(val id: Long, val name: String, val email: String, val avatarUrl: String? = null, val hasPassword: Boolean = true)

@Serializable
data class Session(val accessToken: String, val expiresIn: Long, val refreshToken: String? = null, val user: User)

@Serializable
data class TaskInput(
    val title: String,
    val description: String? = null,
    val projectId: Long? = null,
    val priority: Int = 4,
    /** yyyy-MM-dd */
    val dueDate: String? = null,
    /** HH:mm[:ss] */
    val dueTime: String? = null,
    val durationMinutes: Int? = null,
    val repeatRule: String = "NONE",
    val reminderMinutes: Int? = null,
)

@Serializable
data class Task(
    val id: Long,
    val title: String,
    val description: String? = null,
    val projectId: Long? = null,
    val priority: Int = 4,
    val dueDate: String? = null,
    val dueTime: String? = null,
    val durationMinutes: Int? = null,
    val repeatRule: String = "NONE",
    val reminderMinutes: Int? = null,
    val completedAt: String? = null,
) {
    fun toInput() = TaskInput(title, description, projectId, priority, dueDate, dueTime, durationMinutes, repeatRule, reminderMinutes)
}

@Serializable
data class DailyFocus(val day: String, val minutes: Long, val sessions: Long)

@Serializable
data class FocusInput(val taskId: Long?, val minutes: Int, val day: String)

@Serializable
data class Project(val id: Long, val name: String, val color: String)

@Serializable
data class Credentials(val email: String, val password: String)

@Serializable
data class GoogleToken(val idToken: String)

@Serializable
data class Registration(val name: String, val email: String, val password: String)

@Serializable
data class RefreshRequest(val refreshToken: String)

@Serializable
data class EmailRequest(val email: String)

@Serializable
data class VerifyRequest(val email: String, val code: String)

@Serializable
data class VerifyResponse(val resetToken: String)

@Serializable
data class ResetRequest(val resetToken: String, val password: String)

@Serializable
data class ProjectInput(val name: String, val color: String)

@Serializable
data class Problem(val code: String? = null)
