package com.example.eventplanner.notifications

import android.content.Intent
import android.content.Context
import android.content.BroadcastReceiver
import com.example.eventplanner.EventPlannerApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val eventTitle = intent.getStringExtra("EVENT_TITLE") ?: "Upcoming Event"
        val eventId = intent.getIntExtra("EVENT_ID", 0)

        val notificationHelper = NotificationHelper(context)
        notificationHelper.displayNotification(
            title = "Event Reminder",
            message = "Your event '$eventTitle' is about to begin.",
            notificationId = eventId
        )

        val pending = goAsync()

        val repository = (context.applicationContext as EventPlannerApp).repository

        CoroutineScope(Dispatchers.IO).launch {
            try {
                repository.reminderCalled(eventId.toLong())
            } finally {
                pending.finish()
            }
        }
    }
}
