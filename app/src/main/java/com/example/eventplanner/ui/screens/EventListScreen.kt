package com.example.eventplanner.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eventplanner.data.Event
import com.example.eventplanner.data.EventRepository
import com.example.eventplanner.ui.EventListViewModel
import com.example.eventplanner.ui.EventListViewModelFactory
import com.example.eventplanner.ui.components.EventCard

@Composable
fun EventListRoute(
    repository: EventRepository,
    onAddEvent: () -> Unit,
    onEditEvent: (Long) -> Unit,
) {
    val viewModel: EventListViewModel = viewModel(
        factory = EventListViewModelFactory(repository)
    )

    EventListScreen(
        viewModel = viewModel,
        onAddEvent = onAddEvent,
        onEditEvent = onEditEvent,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventListScreen(
    viewModel: EventListViewModel,
    onAddEvent: () -> Unit,
    onEditEvent: (Long) -> Unit,
) {
    var eventToDelete by remember { mutableStateOf<Event?>(null) }
    val upcoming by viewModel.upcomingEvents.collectAsState(initial = emptyList())
    val past by viewModel.pastEvents.collectAsState(initial = emptyList())

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("My Events")} ) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddEvent) {
                Icon(Icons.Default.Add, contentDescription = "Add Event")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Upcoming Events", style = MaterialTheme.typography.titleMedium)}

            items(upcoming, key = { it.id }) { event ->
                EventCard(
                    event = event,
                    onClick = { onEditEvent(event.id) },
                    onDelete = { eventToDelete = event }
                )
            }

            item { Text("Passed Events", style = MaterialTheme.typography.titleMedium)}

            items(past, key = { it.id }) { event ->
                EventCard(
                    event = event,
                    onClick = { onEditEvent(event.id) },
                    onDelete = { eventToDelete = event }
                )
            }

        }
        eventToDelete?.let { event ->
            AlertDialog(
                onDismissRequest = { eventToDelete = null },
                icon = { Icon(Icons.Default.Delete, contentDescription = null) },
                title = { Text("Delete event?") },
                text = { Text("Event \"${event.name}\" and its reminder will be permanently deleted.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteEvent(event)
                            eventToDelete = null
                        }
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { eventToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}