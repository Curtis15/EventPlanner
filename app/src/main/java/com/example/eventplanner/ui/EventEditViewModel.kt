package com.example.eventplanner.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.eventplanner.data.Event
import com.example.eventplanner.data.EventRepository
import com.example.eventplanner.data.Repeat
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime

data class EventFormState(
    val name: String = "",
    val time: LocalDateTime = LocalDateTime.now().plusDays(1),
    val reminderMinutes: Int = 15,
    val repeat: Repeat = Repeat.None
)

class EventEditViewModel(
    private val repository: EventRepository
) : ViewModel() {
    var formState by mutableStateOf(EventFormState())
        private set

    var errorMessage by mutableStateOf("")
        private set

    private var editingEventId: Long? = null

    fun onNameChange(newName: String) {
        formState = formState.copy(name = newName)
    }

    fun onTimeChange(newTime: LocalDateTime) {
        formState = formState.copy(time = newTime)
    }

    fun onReminderChange(minutes: Int) {
        formState = formState.copy(
            reminderMinutes = minutes
        )
    }

    fun onRepeatChange(newRepeat: Repeat) {
        formState = formState.copy(
            repeat = newRepeat
        )
    }

    fun loadEvent(event: Event) {
        editingEventId = event.id

        val minutes = Duration.between(
            event.reminderTime,
            event.time
        ).toMinutes().toInt()

        formState = EventFormState(
            name = event.name,
            time = event.time,
            reminderMinutes = minutes,
            repeat = event.repeat
        )
        errorMessage = ""
    }

    fun validateEvent(): Boolean {
        errorMessage = ""

        if (formState.name.isBlank()){
            errorMessage = "Please enter an event name"
            return false
        }

        if (!formState.time.isAfter(LocalDateTime.now())) {
            errorMessage = "Event data and time must be in the future"
            return false
        }
        if (formState.reminderMinutes < 0) {
            errorMessage = "Reminder time cannot be negative"
            return false
        }
        return true
    }

    private fun createEvent(): Event {
        val reminderTime = formState.time.minusMinutes(
            formState.reminderMinutes.toLong()
        )

        return Event(
            id = editingEventId ?: 0L,
            name = formState.name.trim(),
            time = formState.time,
            reminderTime = reminderTime,
            repeat = formState.repeat
        )
    }

    fun saveEvent() {
        if (!validateEvent()) {
            return
        }

        val event = createEvent()

        viewModelScope.launch {
            try{
                if (editingEventId == null) {
                    val newId = repository.addEvent(event)
                    editingEventId = newId
                } else {
                    repository.updateEvent(event)
                }
            } catch (e: Exception) {
                errorMessage = "Could not save event"
            }
        }
    }

    fun loadEventById(id: Long) {
        viewModelScope.launch {
            try{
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

}

class EventEditViewModelFactory(
    private val repository: EventRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(
            EventEditViewModel::class.java
        )) {
            @Suppress("UNCHECKED_CAST")
            return EventEditViewModel(repository) as T
        }
        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}
