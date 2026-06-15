package com.skincare.tracker.ui.skinlog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.skincare.tracker.data.repository.breakoutLabel
import com.skincare.tracker.data.repository.irritationLabel
import com.skincare.tracker.ui.theme.SliderTrackHigh
import com.skincare.tracker.ui.theme.SliderTrackLow
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as JavaTextStyle
import java.time.temporal.WeekFields
import java.util.Locale

private val DATE_FORMATTER = DateTimeFormatter.ofPattern("MMMM d, yyyy")

/** "Skin Log": ingredient chips, irritation/breakout sliders, and notes for the selected day. */
@Composable
fun SkinLogScreen(viewModel: SkinLogViewModel) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val dailyLog by viewModel.dailyLog.collectAsState()

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            ScreenTitle()

            DateNavigationRow(
                selectedDate = selectedDate,
                onPreviousDay = { viewModel.selectDate(selectedDate.minusDays(1)) },
                onNextDay = { viewModel.selectDate(selectedDate.plusDays(1)) }
            )

            WeekStrip(selectedDate = selectedDate, onSelectDate = viewModel::selectDate)

            ActiveIngredientsSection(
                ingredients = dailyLog?.activeIngredients.orEmpty(),
                onIngredientsChange = viewModel::updateActiveIngredients
            )

            SeveritySection(
                title = "Irritation Level",
                value = dailyLog?.irritation ?: 0,
                labelFor = ::irritationLabel,
                onValueChange = viewModel::updateIrritation
            )

            SeveritySection(
                title = "Breakouts",
                value = dailyLog?.breakout ?: 0,
                labelFor = ::breakoutLabel,
                onValueChange = viewModel::updateBreakout
            )

            NotesSection(
                notes = dailyLog?.notes.orEmpty(),
                onNotesChange = viewModel::updateNotes
            )
        }
    }
}

@Composable
private fun ScreenTitle() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "Skin Log", style = MaterialTheme.typography.headlineMedium)
        Icon(imageVector = Icons.Filled.DateRange, contentDescription = null)
    }
}

@Composable
private fun DateNavigationRow(selectedDate: LocalDate, onPreviousDay: () -> Unit, onNextDay: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPreviousDay) {
            Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "Previous day")
        }
        Text(text = selectedDate.format(DATE_FORMATTER), style = MaterialTheme.typography.titleMedium)
        IconButton(onClick = onNextDay) {
            Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "Next day")
        }
    }
}

@Composable
private fun WeekStrip(selectedDate: LocalDate, onSelectDate: (LocalDate) -> Unit) {
    val firstDayOfWeek = WeekFields.of(Locale.getDefault()).firstDayOfWeek
    val startOfWeek = selectedDate.with(java.time.temporal.TemporalAdjusters.previousOrSame(firstDayOfWeek))
    val daysOfWeek = (0..6).map { startOfWeek.plusDays(it.toLong()) }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        daysOfWeek.forEach { date ->
            DayOfWeekCell(date = date, isSelected = date == selectedDate, onClick = { onSelectDate(date) })
        }
    }
}

@Composable
private fun DayOfWeekCell(date: LocalDate, isSelected: Boolean, onClick: () -> Unit) {
    val dayInitial = date.dayOfWeek.getDisplayName(JavaTextStyle.NARROW, Locale.getDefault())
    val background = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val textColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = dayInitial, style = MaterialTheme.typography.labelSmall)
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(background)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(text = date.dayOfMonth.toString(), color = textColor, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ActiveIngredientsSection(ingredients: List<String>, onIngredientsChange: (List<String>) -> Unit) {
    var newIngredient by remember { mutableStateOf("") }
    var isAdding by remember { mutableStateOf(false) }

    SectionCard(title = "Active Ingredients") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ingredients.forEach { ingredient ->
                AssistChip(
                    onClick = { onIngredientsChange(ingredients - ingredient) },
                    label = { Text(ingredient) },
                    trailingIcon = { Icon(Icons.Filled.Close, contentDescription = "Remove $ingredient", modifier = Modifier.size(16.dp)) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                )
            }
        }

        if (isAdding) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = newIngredient,
                    onValueChange = { newIngredient = it },
                    label = { Text("Ingredient") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = {
                        if (newIngredient.isNotBlank()) {
                            onIngredientsChange(ingredients + newIngredient.trim())
                        }
                        newIngredient = ""
                        isAdding = false
                    },
                    label = { Text("Add") }
                )
                AssistChip(
                    onClick = {
                        newIngredient = ""
                        isAdding = false
                    },
                    label = { Text("Cancel") }
                )
            }
        } else {
            AssistChip(
                onClick = { isAdding = true },
                label = { Text("+ Add Ingredient") },
                leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeveritySection(title: String, value: Int, labelFor: (Int) -> String, onValueChange: (Int) -> Unit) {
    SectionCard(title = title, showInfoIcon = true, trailingLabel = labelFor(value)) {
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = 0f..SEVERITY_RANGE_MAX,
            steps = SEVERITY_STEPS,
            colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary),
            track = { GradientSliderTrack(it) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Renders the slider's filled track as a green-to-red gradient, clipped to the current value. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GradientSliderTrack(sliderState: SliderState) {
    val range = sliderState.valueRange
    val fraction = ((sliderState.value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(SLIDER_TRACK_HEIGHT)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .height(SLIDER_TRACK_HEIGHT)
                .background(Brush.horizontalGradient(listOf(SliderTrackLow, SliderTrackHigh)))
        )
    }
}

private const val SEVERITY_RANGE_MAX = 5f
private const val SEVERITY_STEPS = 4
private val SLIDER_TRACK_HEIGHT = 8.dp

@Composable
private fun NotesSection(notes: String, onNotesChange: (String) -> Unit) {
    SectionCard(title = "Notes") {
        OutlinedTextField(
            value = notes,
            onValueChange = onNotesChange,
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    showInfoIcon: Boolean = false,
    trailingLabel: String? = null,
    content: @Composable () -> Unit
) {
    Card(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                    if (showInfoIcon) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                trailingLabel?.let { label ->
                    Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            content()
        }
    }
}
