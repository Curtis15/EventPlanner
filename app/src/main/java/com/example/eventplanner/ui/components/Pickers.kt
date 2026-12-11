package com.example.eventplanner.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.eventplanner.R
import com.example.eventplanner.data.Repeat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy")
private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a")

private fun LocalDate.toPickerMillis(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
private fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

@Composable
fun NameBox(
    name: String,
    onNameChange: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = name,
            onNameChange,
            label = { Text("Event Name") },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialPicker(
    initialTime: LocalTime,
    onConfirm: (TimePickerState) -> Unit,
    onDismiss: () -> Unit,
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = false,
    )

    Surface(
        shape = RectangleShape,
        shadowElevation = 3.dp
    ) {
        Column {
            TimePicker(
                state = timePickerState,
            )
            Row() {
                Button(onClick = onDismiss) {
                    Text("Dismiss picker")
                }
                Button(onClick = { onConfirm(timePickerState) }) {
                    Text("Confirm selection")
                }
            }
        }
    }
}

@Composable
fun DatePickerDocked(
    label: String,
    date: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = 8.dp)
    ) {
        OutlinedTextField(
            value = date.format(dateFormatter),
            onValueChange = { },
            label = { Text(label) },
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = {showDatePicker = !showDatePicker}) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Select Date"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        )
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = date.toPickerMillis()
            )

            LaunchedEffect(datePickerState.selectedDateMillis) {
                val picked = datePickerState.selectedDateMillis?.toLocalDate()
                    ?: return@LaunchedEffect
                if (picked != date) {
                    onDateChange(picked)
                    showDatePicker = false
                }
            }
            Popup (
                onDismissRequest = { showDatePicker = false },
                alignment = Alignment.TopStart,
                properties = PopupProperties(
                    focusable = true
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = 64.dp)
                        .shadow(elevation = 4.dp)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp)
                ) {
                    DatePicker(
                        state = datePickerState,
                        showModeToggle = false
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialPickerBox(
    label: String,
    time: LocalTime,
    onTimeChange: (LocalTime) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.padding(start = 8.dp, top = 16.dp, bottom = 16.dp, end = 16.dp)
    ) {
        OutlinedTextField(
            value = time.format(timeFormatter),
            onValueChange = { },
            label = { Text(label) },
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { showPicker = !showPicker }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_schedule),
                        contentDescription = "Select Time For Event"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        )
        if (showPicker) {
            Dialog(onDismissRequest = { showPicker = false }) {
                DialPicker(
                    initialTime = time,
                    onConfirm = { state ->
                        onTimeChange(LocalTime.of(state.hour, state.minute))
                        showPicker = false
                    },
                    onDismiss = {
                        showPicker = false
                    }
                )
            }
        }
    }
}

@Composable
fun RepeatDropDown(
    label: String,
    selected: Repeat,
    onSelected: (Repeat) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = selected.toString(),
            onValueChange = { },
            label = { Text(label) },
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = {expanded = !expanded}) {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Select Reminder Schedule"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            Repeat.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.toString()) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
@Composable
fun Place(
    place: String,
    onPlaceChange: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = place,
            onPlaceChange,
            label = { Text("Place Address") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        )
    }
}