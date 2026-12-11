package com.example.eventplanner.ui.screens

import android.location.Geocoder
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eventplanner.data.EventRepository
import com.example.eventplanner.ui.EventEditViewModel
import com.example.eventplanner.ui.EventEditViewModelFactory
import com.example.eventplanner.ui.components.DatePickerDocked
import com.example.eventplanner.ui.components.DialPickerBox
import com.example.eventplanner.ui.components.NameBox
import com.example.eventplanner.ui.components.Place
import com.example.eventplanner.ui.components.RepeatDropDown

//import com.example.eventplanner.ui.components.ReminderDropDown


/**
 * Call the route rather than the screen.
 */
@Composable
fun AddEditEventRoute(
    repository: EventRepository,
    eventId: Long?,
    onDone: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    /**
     * Implemented before the push was approved for the viewModel, so
     * there may be bugs, hopefully
     */
    val context = LocalContext.current
    val viewModel: EventEditViewModel = viewModel(
        factory = EventEditViewModelFactory(repository, Geocoder(context.applicationContext))
    )

    /**
     * I don't think that loadEventById(eventId) exists currently,
     * but it needs to so that we can access events from the event list
     */
    LaunchedEffect(eventId) {
        if (eventId != null) viewModel.loadEventById(eventId)
    }

    AddEditEventScreen(
        viewModel = viewModel,
        onDone = onDone,
        onCancel = onCancel,
        modifier = modifier
    )
}

@Composable
fun AddEditEventScreen(
    viewModel: EventEditViewModel,
    onDone: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier
) {
    val form = viewModel.formState

    LaunchedEffect(viewModel.saveSuccessful) {
        if (viewModel.saveSuccessful) onDone()
    }

    Surface(
        modifier = modifier.fillMaxWidth().padding(8.dp),
        shape = RectangleShape,
        shadowElevation = 3.dp
    ) {
        Column(modifier = modifier.fillMaxWidth()) {
            NameBox(
                name = form.name,
                onNameChange = viewModel::onNameChange
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                DatePickerDocked(
                    label = "Event Date",
                    date = form.time.toLocalDate(),
                    onDateChange = viewModel::onEventDateChange,
                    Modifier.weight(0.55f))
                DialPickerBox(
                    label = "Time",
                    time = form.time.toLocalTime(),
                    onTimeChange = viewModel::onEventTimeChange,
                    Modifier.weight(0.45f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                DatePickerDocked(
                    label = "Reminder Date",
                    date = form.reminderTime.toLocalDate(),
                    onDateChange = viewModel::onReminderDateChange,
                    Modifier.weight(0.55f)
                )
                DialPickerBox(
                    label = "Time",
                    time = form.reminderTime.toLocalTime(),
                    onTimeChange = viewModel::onReminderTimeChange,
                    Modifier.weight(0.45f)
                )
            }
            RepeatDropDown(
                label = "Repeat Schedule",
                selected = form.repeat,
                onSelected = viewModel::onRepeatChange
            )
            Place(
                place = form.placeName,
                onPlaceChange = viewModel::onPlaceChange
            )
            if (viewModel.errorMessage.isNotEmpty()) {
                Text(
                    text = viewModel.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Button(
                onClick = viewModel::saveEvent,
                enabled = !viewModel.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(if (viewModel.isSaving) "Saving..." else "Save")
            }

            Button(
                onClick = onCancel,
                enabled = !viewModel.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(if (viewModel.isSaving) "Can't Cancel Right Now" else "Cancel")
            }
        }
    }
}