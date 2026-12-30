package io.github.tranvanmanh9325.todolist.ui

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy

/** Coloured light behind everything: without it there is nothing for the glass to bend. */
@Composable
fun Aurora(modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    val base = MaterialTheme.colorScheme.background
    val lights = if (dark) {
        listOf(Color(0xFF7A1F3D), Color(0xFF1D3F8A), Color(0xFF4A2A86), Color(0xFF0F5C58))
    } else {
        listOf(Color(0xFFFF9AA8), Color(0xFF8FB8FF), Color(0xFFC7A6FF), Color(0xFF7FE3D0))
    }
    Canvas(modifier.fillMaxSize()) {
        drawRect(base)
        val centers = listOf(
            Offset(size.width * .1f, size.height * .12f),
            Offset(size.width * .95f, size.height * .22f),
            Offset(size.width * .8f, size.height * .85f),
            Offset(size.width * .05f, size.height * .78f),
        )
        lights.zip(centers).forEach { (color, center) ->
            val radius = size.maxDimension * .42f
            drawCircle(Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center, radius), radius, center)
        }
    }
}

/** Bright top edge fading downwards: the specular rim that makes a pane read as thick glass. */
@Composable
internal fun rim(): Brush {
    val strength = if (isSystemInDarkTheme()) .35f else .95f
    return Brush.verticalGradient(
        listOf(Color.White.copy(alpha = strength), Color.White.copy(alpha = .08f), Color.White.copy(alpha = strength * .5f)),
    )
}

/**
 * Liquid glass for controls and navigation: blur and edge refraction of [backdrop].
 * Blur needs Android 12 and refraction Android 13; older versions get a nearly opaque pane instead.
 */
@Composable
fun Modifier.glass(backdrop: Backdrop, shape: CornerBasedShape): Modifier {
    val alpha = if (Build.VERSION.SDK_INT >= 31) .55f else .92f
    val tint = MaterialTheme.colorScheme.surface.copy(alpha = alpha)
    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            vibrancy()
            blur(12.dp.toPx())
            lens(14.dp.toPx(), 28.dp.toPx())
        },
        onDrawSurface = { drawRect(tint) },
    ).border(1.dp, rim(), shape)
}

/** The content-layer material: translucent but readable, raised off the background. */
@Composable
fun Modifier.material(shape: CornerBasedShape): Modifier =
    shadow(10.dp, shape, ambientColor = Color(0x331E1E50), spotColor = Color(0x331E1E50))
        .clip(shape)
        .background(MaterialTheme.colorScheme.surface.copy(alpha = .86f))
        .border(1.dp, rim(), shape)

/** The primary action: a glossy capsule that sinks slightly while pressed. */
@Composable
fun GlossyButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val accent = MaterialTheme.colorScheme.primary
    Box(
        modifier
            .graphicsLayer {
                scaleX = if (pressed) .96f else 1f
                scaleY = scaleX
            }
            .alpha(if (enabled) 1f else .5f)
            // Modifier.alpha clips to the bounds, which would square off the shadow of a disabled button.
            .shadow(if (enabled) 10.dp else 0.dp, CircleShape, spotColor = accent)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(Color(0xFFFF5A5F), accent)))
            .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = .6f), Color.Transparent)), CircleShape)
            .clickable(interaction, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.SemiBold)
    }
}

/** A spherical checkbox inside a 48dp touch target. */
@Composable
fun CheckOrb(checked: Boolean, tone: Color, label: String, onToggle: () -> Unit) {
    val fill = if (checked) {
        Brush.radialGradient(listOf(Color(0xFF7FF0A8), Color(0xFF16833F)))
    } else {
        Brush.radialGradient(listOf(Color.White.copy(alpha = .6f), tone.copy(alpha = .18f)))
    }
    Box(
        Modifier
            .size(48.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(24.dp)
                .shadow(3.dp, CircleShape)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .background(fill)
                .border(2.dp, if (checked) Color.Transparent else tone, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) Text("✓", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
