package io.github.tranvanmanh9325.todolist

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.tranvanmanh9325.todolist.ui.AuthScreen
import io.github.tranvanmanh9325.todolist.ui.AuthViewModel
import io.github.tranvanmanh9325.todolist.ui.TasksScreen
import io.github.tranvanmanh9325.todolist.ui.TasksViewModel
import io.github.tranvanmanh9325.todolist.ui.TodoTheme

class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 && savedInstanceState == null) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        val app = application as TodoApp
        setContent {
            TodoTheme {
                val signedIn by app.repository.signedIn.collectAsStateWithLifecycle()
                if (signedIn) {
                    TasksScreen(viewModel { TasksViewModel(app) })
                } else {
                    AuthScreen(viewModel { AuthViewModel(app.repository) })
                }
            }
        }
    }
}
