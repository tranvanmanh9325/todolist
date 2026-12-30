package io.github.tranvanmanh9325.todolist.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.tranvanmanh9325.todolist.R
import io.github.tranvanmanh9325.todolist.domain.monthCells
import io.github.tranvanmanh9325.todolist.domain.uiLocale
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale
import kotlinx.coroutines.launch

private val FieldShape = RoundedCornerShape(16.dp)
private val PaneShape = RoundedCornerShape(30.dp)

/** Locale for dates, matching the language the strings are shown in. */
@Composable
fun rememberUiLocale(): Locale {
    val device = LocalConfiguration.current.locales[0]
    return remember(device) { uiLocale(device) }
}

/**
 * A dialog on a thick pane. Dialog windows cannot sample the screen behind them, so the pane is
 * nearly opaque and keeps the rim that reads as glass.
 */
@Composable
fun GlassDialog(
    onDismiss: () -> Unit,
    confirm: String,
    onConfirm: () -> Unit,
    title: String? = null,
    confirmEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .clip(PaneShape)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = .96f))
                .border(1.dp, rim(), PaneShape)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            title?.let { Text(it, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
            Column(
                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content,
            )
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp, Alignment.End), Alignment.CenterVertically) {
                GlassChip(stringResource(R.string.common_cancel), selected = false, onClick = onDismiss)
                GlossyButton(confirm, onClick = onConfirm, enabled = confirmEnabled)
            }
        }
    }
}

/** A capsule that can stay selected: filters, quiet buttons. */
@Composable
fun GlassChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(if (selected) colors.secondaryContainer else colors.surface.copy(alpha = .7f))
            .border(1.dp, if (selected) Brush.linearGradient(listOf(colors.primary, colors.primary)) else rim(), CircleShape)
            .selectable(selected = selected, role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (selected) colors.primary else colors.onSurface, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun GlassTextField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, singleLine: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        shape = FieldShape,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = colors.onSurface.copy(alpha = .05f),
            focusedContainerColor = colors.onSurface.copy(alpha = .03f),
            unfocusedBorderColor = colors.onSurface.copy(alpha = .12f),
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/** The closed state of a dropdown, date or time: caption, value and a chevron. */
@Composable
fun GlassField(label: String, value: String, expanded: Boolean, onClick: () -> Unit, leading: (@Composable () -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(FieldShape)
            .background(colors.onSurface.copy(alpha = .06f))
            .border(1.dp, if (expanded) colors.primary else colors.onSurface.copy(alpha = .1f), FieldShape)
            .clickable(role = Role.DropdownList, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Text(value)
        }
        Icon(Icons.Default.KeyboardArrowDown, null, tint = colors.onSurfaceVariant)
    }
}

@Composable
fun GlassMenu(expanded: Boolean, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = .97f),
        tonalElevation = 0.dp,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, rim()),
        content = content,
    )
}

@Composable
fun GlassMenuItem(text: String, onClick: () -> Unit, selected: Boolean = false, leading: (@Composable () -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .padding(horizontal = 6.dp, vertical = 1.dp)
            .widthIn(min = 200.dp)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) colors.secondaryContainer else Color.Transparent)
            .selectable(selected = selected, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        leading?.invoke()
        Text(
            text,
            Modifier.weight(1f, fill = false),
            color = if (selected) colors.primary else colors.onSurface,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
        if (selected) Icon(Icons.Default.Check, null, Modifier.size(18.dp), tint = colors.primary)
    }
}

data class Choice<T>(val value: T, val label: String, val leading: (@Composable () -> Unit)? = null)

@Composable
fun <T> GlassSelect(label: String, selected: T, choices: List<Choice<T>>, onSelect: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val current = choices.firstOrNull { it.value == selected }
    Box {
        GlassField(label, current?.label.orEmpty(), open, { open = true }, current?.leading)
        GlassMenu(open, { open = false }) {
            choices.forEach { choice ->
                GlassMenuItem(choice.label, { open = false; onSelect(choice.value) }, choice.value == selected, choice.leading)
            }
        }
    }
}

@Composable
fun GlassCalendar(selected: LocalDate?, onSelect: (LocalDate) -> Unit) {
    val locale = rememberUiLocale()
    val colors = MaterialTheme.colorScheme
    var month by remember { mutableStateOf(YearMonth.from(selected ?: LocalDate.now())) }
    val firstDay = WeekFields.of(locale).firstDayOfWeek
    val fullDate = remember(locale) { DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale) }
    val title = remember(locale) {
        DateTimeFormatter.ofPattern(android.text.format.DateFormat.getBestDateTimePattern(locale, "yMMMM"), locale)
    }

    Column(Modifier.fillMaxWidth().clip(FieldShape).background(colors.onSurface.copy(alpha = .05f)).padding(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { month = month.minusMonths(1) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.calendar_previous))
            }
            Text(month.format(title), Modifier.weight(1f).semantics { heading() }, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
            IconButton(onClick = { month = month.plusMonths(1) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.calendar_next))
            }
        }
        Row(Modifier.fillMaxWidth()) {
            (0L..6L).forEach {
                Text(
                    firstDay.plus(it).getDisplayName(TextStyle.SHORT, locale),
                    Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
        monthCells(month, firstDay).chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    Box(Modifier.weight(1f).height(44.dp), contentAlignment = Alignment.Center) {
                        if (day == null) return@Box
                        val chosen = day == selected
                        val today = day == LocalDate.now()
                        Box(
                            Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (chosen) colors.primary else Color.Transparent)
                                .border(1.dp, if (today && !chosen) colors.primary else Color.Transparent, CircleShape)
                                .selectable(selected = chosen, role = Role.Button) { onSelect(day) }
                                .semantics { contentDescription = day.format(fullDate) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                day.dayOfMonth.toString(),
                                color = if (chosen) colors.onPrimary else if (today) colors.primary else colors.onSurface,
                                fontWeight = if (chosen || today) FontWeight.Bold else FontWeight.Normal,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** A column of numbers that snaps; the one in the middle band is the value. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Wheel(count: Int, value: Int, label: String, onChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    val state = rememberLazyListState(initialFirstVisibleItemIndex = value)
    val scope = rememberCoroutineScope()
    val latest by rememberUpdatedState(onChange)
    LaunchedEffect(state) {
        var scrolled = false
        snapshotFlow { state.isScrollInProgress }.collect { moving ->
            if (moving) scrolled = true else if (scrolled) latest(state.firstVisibleItemIndex)
        }
    }
    LazyColumn(
        modifier = modifier.height(132.dp).semantics { contentDescription = label },
        state = state,
        flingBehavior = rememberSnapFlingBehavior(state),
        contentPadding = PaddingValues(vertical = 44.dp),
    ) {
        items(count) { number ->
            val chosen = number == value
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .selectable(selected = chosen, role = Role.Button) {
                        latest(number)
                        scope.launch { state.animateScrollToItem(number) }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "%02d".format(number),
                    style = if (chosen) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
                    color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun GlassTimeWheel(time: LocalTime, onChange: (LocalTime) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val current by rememberUpdatedState(time)
    Box(Modifier.fillMaxWidth().clip(FieldShape).background(colors.onSurface.copy(alpha = .05f)), contentAlignment = Alignment.Center) {
        Box(Modifier.padding(horizontal = 24.dp).fillMaxWidth().height(44.dp).clip(CircleShape).background(colors.secondaryContainer))
        Row(Modifier.widthIn(max = 220.dp), verticalAlignment = Alignment.CenterVertically) {
            Wheel(24, time.hour, stringResource(R.string.time_hour), { onChange(current.withHour(it)) }, Modifier.weight(1f))
            Text(":", style = MaterialTheme.typography.titleLarge)
            Wheel(60, time.minute, stringResource(R.string.time_minute), { onChange(current.withMinute(it)) }, Modifier.weight(1f))
        }
    }
}
