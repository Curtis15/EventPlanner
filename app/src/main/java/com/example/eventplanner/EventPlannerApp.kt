package com.example.eventplanner

import android.app.Application
import com.example.eventplanner.data.EventDatabase
import com.example.eventplanner.data.EventRepository
import com.example.eventplanner.notifications.GeofenceScheduler
import com.example.eventplanner.notifications.NotificationHelper
import com.example.eventplanner.notifications.ReminderScheduler

class EventPlannerApp : Application() {
    val repository : EventRepository by lazy {
        val eventDao = EventDatabase.getDatabase(this).eventDao()
        val scheduler = ReminderScheduler(this)
        EventRepository(eventDao, scheduler, GeofenceScheduler(this))
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper(this).makeNotificationChannel()
    }
}