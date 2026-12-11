package com.example.eventplanner.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.eventplanner.data.Event
import com.example.eventplanner.data.Repeat
import com.example.eventplanner.ui.theme.EventPlannerTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val dateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a")

@Composable
fun EventCard(
    event: Event,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
    ) {
    Card(
        onClick,
        modifier
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(event.name, style = MaterialTheme.typography.titleMedium)
                Text("Event time: ${event.time.format(dateTimeFormatter)}")
                Text("Reminder time: ${event.reminderTime.format(dateTimeFormatter)}")
                if (event.repeat != Repeat.None) {
                    Text("Repeats: ${event.repeat.toString()}", style = MaterialTheme.typography.bodySmall)
                }
                event.placeName?.let { Text("Address: $it") }
            }
            IconButton(onDelete) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete event")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EventCardPreview() {
    EventPlannerTheme() {
        EventCard(
            Event(
                name = "Church",
                time = LocalDateTime.now().plusDays(1),
                reminderTime = LocalDateTime.now().plusDays(1).minusHours(1),
                repeat = Repeat.Weekly
            ),
            onClick = {},
            onDelete = {}
        )
    }
}
