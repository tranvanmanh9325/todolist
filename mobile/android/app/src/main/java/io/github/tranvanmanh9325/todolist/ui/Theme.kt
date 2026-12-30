package io.github.tranvanmanh9325.todolist.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import io.github.tranvanmanh9325.todolist.R

private val Red = Color(0xFFDC2626)

@Composable
fun TodoTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) {
        darkColorScheme(primary = Color(0xFFF05252), secondaryContainer = Color(0xFF3D2222))
    } else {
        lightColorScheme(primary = Red, secondaryContainer = Color(0xFFFDECEA))
    }
    MaterialTheme(colorScheme = colors, content = content)
}

@Composable
fun errorText(code: String): String = stringResource(
    when (code) {
        "NETWORK" -> R.string.error_NETWORK
        "BAD_CREDENTIALS" -> R.string.error_BAD_CREDENTIALS
        "EMAIL_TAKEN" -> R.string.error_EMAIL_TAKEN
        "CODE_INVALID" -> R.string.error_CODE_INVALID
        "RESET_TOKEN_INVALID" -> R.string.error_RESET_TOKEN_INVALID
        "RATE_LIMITED" -> R.string.error_RATE_LIMITED
        "VALIDATION_FAILED" -> R.string.error_VALIDATION_FAILED
        "CONFLICT" -> R.string.error_CONFLICT
        else -> R.string.error_UNKNOWN
    },
)
