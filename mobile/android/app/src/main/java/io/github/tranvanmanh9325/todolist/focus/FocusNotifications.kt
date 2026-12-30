package io.github.tranvanmanh9325.todolist.focus

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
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
import io.github.tranvanmanh9325.todolist.domain.FocusTimer
import java.util.concurrent.TimeUnit

private const val CHANNEL = "focus"
private const val WORK = "focus-end"
private const val RUNNING = 1001
private const val DONE = 1002
private const val TITLE = "title"
private const val BODY = "body"

private fun Context.allowed() = Build.VERSION.SDK_INT < 33 ||
    ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

private fun Context.builder(importance: Int, id: String): NotificationCompat.Builder {
    getSystemService(NotificationManager::class.java)
        .createNotificationChannel(NotificationChannel(id, getString(R.string.focus_title), importance))
    return NotificationCompat.Builder(this, id).setSmallIcon(R.drawable.ic_launcher)
}

// Every notify below is behind allowed(), which lint cannot follow.
@SuppressLint("MissingPermission")
class FocusEndWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val context = applicationContext
        if (context.allowed()) {
            val notification = context.builder(NotificationManager.IMPORTANCE_HIGH, "$CHANNEL-done")
                .setContentTitle(inputData.getString(TITLE))
                .setContentText(inputData.getString(BODY))
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(context).notify(DONE, notification)
        }
        return Result.success()
    }
}

/**
 * While the timer runs the system draws a live countdown in the shade, without the app staying awake.
 * The "finished" alert goes through WorkManager, so it can arrive late while the device dozes.
 */
@SuppressLint("MissingPermission")
fun Context.showFocusNotifications(timer: FocusTimer?) {
    val manager = NotificationManagerCompat.from(this)
    val work = WorkManager.getInstance(this)
    val endsAt = timer?.endsAt
    val left = endsAt?.let { it - System.currentTimeMillis() } ?: 0
    if (timer == null || left <= 0) {
        manager.cancel(RUNNING)
        work.cancelUniqueWork(WORK)
        return
    }
    val label = getString(if (timer.onBreak) R.string.focus_break else R.string.focus_title)
    if (allowed()) {
        manager.cancel(DONE)
        val notification = builder(NotificationManager.IMPORTANCE_LOW, CHANNEL)
            .setContentTitle(label)
            .setContentText(timer.title)
            .setWhen(endsAt!!)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setTimeoutAfter(left)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
        manager.notify(RUNNING, notification)
    }
    val done = getString(if (timer.onBreak) R.string.focus_breakDone else R.string.focus_done)
    work.enqueueUniqueWork(
        WORK,
        ExistingWorkPolicy.REPLACE,
        OneTimeWorkRequestBuilder<FocusEndWorker>()
            .setInitialDelay(left, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(TITLE to done, BODY to timer.title))
            .build(),
    )
}
