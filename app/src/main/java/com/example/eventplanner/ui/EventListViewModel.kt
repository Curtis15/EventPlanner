package com.example.eventplanner.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.eventplanner.data.Event
import com.example.eventplanner.data.EventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class EventListViewModel(
    private val repository: EventRepository
) : ViewModel() {

    // Get events after the current time.
    val allEvents: Flow<List<Event>> =
        repository.getUpcoming(System.currentTimeMillis())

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