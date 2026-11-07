package com.example.eventplanner.notifications

import andriod.content.Intent
import andriod.Context
import andriod.BroadcastReceiver

class ReminderReceiver :BroadcastReciver(){

    override fun onReceive(context: Context, intent: Intent){
        val eventTitle = inent.getStringExtra(" EVENT_TITLE") ?: " Upcoming Event"
        val eventId = intent.getIntExtra(" EVENT_ID", 0)


        val notificationHelper = NotificationHelper(context)
        notificationHelper.displayNotification(
            title = " Event Reminder",
            message = " Your event '$eventTitle' is about to begin.",
            notificationId = eventId

        )

    }

}
