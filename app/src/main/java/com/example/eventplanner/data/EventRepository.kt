package com.example.eventplanner.data

import com.example.eventplanner.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime


class EventRepository(private val eventDao: EventDao, private val scheduler: ReminderScheduler) {
    private val converters = Converters()

    val allEvents: Flow<List<Event>> = eventDao.getAll()

    fun getUpcoming(now: Long): Flow<List<Event>> {
        return eventDao.getUpcoming(now)
    }

    suspend fun getEvent(id: Long) : Event? {
        return eventDao.getByID(id)
    }

    private fun scheduleIfFuture(event: Event) {
        if (event.reminderTime.isBefore(LocalDateTime.now())) {
            return
        }

        val eventID = event.id.toInt()

        scheduler.scheduleReminder(
            eventID,
            event.name,
            converters.fromLocalDateTime(event.reminderTime),
            event.repeat.name,
            event.reminderTime.toString()
        )
    }

    suspend fun addEvent(event: Event) : Long {
        val tempID = eventDao.insert(event)

        scheduleIfFuture(event.copy(id = tempID))

        return tempID
    }

    suspend fun updateEvent(event: Event) {
        eventDao.update(event)

        scheduler.cancelReminder(event.id.toInt())

        scheduleIfFuture(event)
    }

    suspend fun deleteEvent(event: Event) {
        scheduler.cancelReminder(event.id.toInt())

        eventDao.delete(event)
    }

    suspend fun rescheduleAll() {
        val events = eventDao.getAllOnce()

        events.forEach { event ->
            scheduleIfFuture(event)
        }
    }


}