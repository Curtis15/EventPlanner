package com.example.eventplanner.ui

import android.location.Geocoder
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.eventplanner.data.Event
import com.example.eventplanner.data.EventRepository
import com.example.eventplanner.data.Repeat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class EventFormState(
    val name: String = "",
    val time: LocalDateTime = LocalDateTime.now().plusDays(1),
    val reminderTime: LocalDateTime = time.minusMinutes(15),
    val repeat: Repeat = Repeat.None,
    val placeName: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null
)

class EventEditViewModel(
    private val repository: EventRepository,
    private val geocoder: Geocoder
) : ViewModel() {
    var formState by mutableStateOf(EventFormState())
        private set

    var errorMessage by mutableStateOf("")
        private set

    var isSaving by mutableStateOf(false)
        private set

    var saveSuccessful by mutableStateOf(false)
        private set

    private var editingEventId: Long? = null

    fun onNameChange(newName: String) {
        formState = formState.copy(name = newName)
    }

    fun onEventDateChange(date: LocalDate) {
        setEventTime(LocalDateTime.of(date, formState.time.toLocalTime()))
    }

    fun onEventTimeChange(time: LocalTime) {
        setEventTime(LocalDateTime.of(formState.time.toLocalDate(), time))
    }

    private fun setEventTime(newTime: LocalDateTime) {
        val gap = Duration.between(formState.reminderTime, formState.time)
        formState = formState.copy(
            time = newTime,
            reminderTime = newTime.minus(gap)
        )
    }

    fun onReminderDateChange(date: LocalDate) {
        if (LocalDateTime.now() > formState.reminderTime) {
            formState = formState.copy(
                reminderTime = LocalDateTime.now().plusMinutes(15)
            )
        } else {
            formState = formState.copy(
                reminderTime = LocalDateTime.of(date, formState.reminderTime.toLocalTime())
            )
        }
    }

    fun onReminderTimeChange(time: LocalTime) {
        formState = formState.copy(
            reminderTime = LocalDateTime.of(formState.reminderTime.toLocalDate(), time)
        )
    }

    fun onRepeatChange(newRepeat: Repeat) {
        formState = formState.copy(
            repeat = newRepeat
        )
    }

    fun onPlaceChange(place: String) {
        formState = formState.copy(placeName = place)
    }

    fun loadEvent(event: Event) {
        editingEventId = event.id
        formState = EventFormState(
            name = event.name,
            time = event.time,
            reminderTime = event.reminderTime,
            repeat = event.repeat,
            placeName = event.placeName ?: "",
            latitude = event.latitude,
            longitude = event.longitude
        )
        errorMessage = ""
    }

    fun loadEventById(id: Long) {
        viewModelScope.launch {
            try {
                val event = repository.getEvent(id)
                if (event != null) {
                    loadEvent(event)
                } else {
                    errorMessage = "Event not found"
                }
            } catch (e: Exception) {
                errorMessage = "Could not load event"
            }
        }
    }

    fun validateEvent(): Boolean {
        errorMessage = ""

        if (formState.name.isBlank()) {
            errorMessage = "Please enter an event name"
            return false
        }
        if (!formState.time.isAfter(LocalDateTime.now())) {
            errorMessage = "Event date and time must be in the future"
            return false
        }
        if (formState.reminderTime.isAfter(formState.time)) {
            errorMessage = "Reminder must be before the event"
            return false
        }
        return true
    }

    private fun createEvent(): Event {
        return Event(
            id = editingEventId ?: 0L,
            name = formState.name.trim(),
            time = formState.time,
            reminderTime = formState.reminderTime,
            repeat = formState.repeat,
            placeName = formState.placeName.trim().ifBlank { null },
            latitude = formState.latitude,
            longitude = formState.longitude
        )
    }

    fun saveEvent() {
        if (isSaving || !validateEvent()) return

        val event = createEvent()
        isSaving = true

        viewModelScope.launch {
            try{
                var lat: Double? = null
                var lng: Double? = null
                val place = formState.placeName.trim()

                if (place.isNotEmpty()) {
                    val match = withContext(Dispatchers.IO) {
                        try {
                            @Suppress("DEPRECATION")
                            geocoder.getFromLocationName(place, 1)?.firstOrNull()
                        } catch (e: Exception) {
                            null
                        }
                    }
                    if (match == null) {
                        errorMessage = "Couldn't find that place"
                        return@launch
                    }
                    lat = match.latitude
                    lng = match.longitude
                }

                val event = createEvent().copy(latitude = lat, longitude = lng)

                if (editingEventId == null) {
                    editingEventId = repository.addEvent(event)
                } else {
                    repository.updateEvent(event)
                }
                saveSuccessful = true
            } catch (e: Exception) {
                errorMessage = "Could not save event"
            } finally {
                isSaving = false
            }
        }
    }
}

class EventEditViewModelFactory(
    private val repository: EventRepository,
    private val geocoder: Geocoder
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(
            EventEditViewModel::class.java
        )) {
            @Suppress("UNCHECKED_CAST")
            return EventEditViewModel(repository, geocoder) as T
        }
        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}
