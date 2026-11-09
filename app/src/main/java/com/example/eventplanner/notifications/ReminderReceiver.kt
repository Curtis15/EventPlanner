package com.example.eventplanner.notifications

import android.content.Intent
import android.content.Context
import android.content.BroadcastReceiver

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent){
        val eventTitle = intent.getStringExtra("EVENT_TITLE") ?: "Upcoming Event"
        val eventId = intent.getIntExtra("EVENT_ID", 0)

        val notificationHelper = NotificationHelper(context)
        notificationHelper.displayNotification(
            title = "Event Reminder",
            message = "Your event '$eventTitle' is about to begin.",
            notificationId = eventId

        )

    }

}
