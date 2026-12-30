package io.github.tranvanmanh9325.todolist.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.tranvanmanh9325.todolist.R

private val Red = Color(0xFFC81E3A)

@Composable
fun TodoTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) {
        darkColorScheme(
            primary = Color(0xFFFF6B7A),
            secondaryContainer = Color(0xFF4A2230),
            background = Color(0xFF0B0C14),
            surface = Color(0xFF1D1E2A),
            surfaceContainerHigh = Color(0xF2232433),
        )
    } else {
        lightColorScheme(
            primary = Red,
            secondaryContainer = Color(0xFFFDE3E7),
            background = Color(0xFFEEF0F8),
            surface = Color.White,
            surfaceContainerHigh = Color(0xF2F8F8FD),
        )
    }
    MaterialTheme(
        colorScheme = colors,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(14.dp),
            small = RoundedCornerShape(16.dp),
            medium = RoundedCornerShape(20.dp),
            extraLarge = RoundedCornerShape(32.dp),
        ),
    ) {
        // No screen is wrapped in a Surface, so without this unstyled text stays black in dark mode.
        CompositionLocalProvider(LocalContentColor provides colors.onBackground, content = content)
    }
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
