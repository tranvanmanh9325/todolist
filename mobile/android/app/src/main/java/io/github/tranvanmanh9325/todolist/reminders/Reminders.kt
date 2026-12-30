package io.github.tranvanmanh9325.todolist.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import io.github.tranvanmanh9325.todolist.R
import io.github.tranvanmanh9325.todolist.data.Task
import io.github.tranvanmanh9325.todolist.domain.reminderAt
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

private const val CHANNEL = "reminders"
private const val TAG = "reminder"
private const val TITLE = "title"

class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val context = applicationContext
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED &&
            android.os.Build.VERSION.SDK_INT >= 33
        ) {
            return Result.success()
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL, context.getString(R.string.task_reminder), NotificationManager.IMPORTANCE_HIGH),
        )
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(inputData.getString(TITLE))
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(id.hashCode(), notification)
        return Result.success()
    }
}

/** Replaces all scheduled reminders with the ones implied by the latest task list. Timing is inexact. */
fun scheduleReminders(context: Context, tasks: List<Task>) {
    val work = WorkManager.getInstance(context)
    work.cancelAllWorkByTag(TAG)
    val now = LocalDateTime.now()
    tasks.filter { it.completedAt == null }.forEach { task ->
        val at = task.reminderAt()?.takeIf { it.isAfter(now) } ?: return@forEach
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(Duration.between(now, at).toMillis(), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(TITLE to task.title))
            .addTag(TAG)
            .build()
        work.enqueueUniqueWork("task-${task.id}", ExistingWorkPolicy.REPLACE, request)
    }
}

fun cancelReminders(context: Context) {
    WorkManager.getInstance(context).cancelAllWorkByTag(TAG)
}
