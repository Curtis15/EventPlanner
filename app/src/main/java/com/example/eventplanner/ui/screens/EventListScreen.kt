package com.example.eventplanner.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eventplanner.data.Event
import com.example.eventplanner.data.EventRepository
import com.example.eventplanner.ui.EventEditViewModel
import com.example.eventplanner.ui.EventEditViewModelFactory
import com.example.eventplanner.ui.EventListViewModel
import com.example.eventplanner.ui.EventListViewModelFactory
import com.example.eventplanner.ui.components.EventCard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.forEach
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy")
private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a")

@Composable
fun EventListRoute(
    repository: EventRepository,
    onAddEvent: () -> Unit,
    onEditEvent: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: EventListViewModel = viewModel(
        factory = EventListViewModelFactory(repository)
    )

    EventListScreen(
        repository = repository,
        viewModel = viewModel,
        onAddEvent = onAddEvent,
        onEditEvent = onEditEvent,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventListScreen(
    repository: EventRepository,
    viewModel: EventListViewModel,
    onAddEvent: () -> Unit,
    onEditEvent: (Long) -> Unit,
    modifier: Modifier
) {
    val events by repository.allEvents.collectAsState(initial = emptyList())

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
            items(events, key = { it.id }) { event ->
                EventCard(
                    event = event,
                    onClick = { onEditEvent(event.id) },
                    onDelete = { viewModel.deleteEvent(event) }
                )
            }
        }
    }
}