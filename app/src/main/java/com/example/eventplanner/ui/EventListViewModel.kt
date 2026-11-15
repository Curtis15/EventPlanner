package com.example.eventplanner.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.eventplanner.data.Event
import com.example.eventplanner.data.EventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class EventListViewModel(
    private val repository: EventRepository
) : ViewModel() {

    val upcomingEvents : Flow<List<Event>> = repository.allEvents.map {
        events -> events.filter { it.time.isAfter(LocalDateTime.now())}
    }

    val pastEvents : Flow<List<Event>> = repository.allEvents.map {
        events -> events.filter { it.time.isBefore(LocalDateTime.now())}
    }

    // Delete the event the user selected.
    fun deleteEvent(event: Event) {
        viewModelScope.launch {
            repository.deleteEvent(event)
        }
    }
}

// Create the ViewModel with its repository.
fun EventListViewModelFactory(repository: EventRepository) =
    viewModelFactory {
        initializer {
            EventListViewModel(repository = repository)
        }
    }