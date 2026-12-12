package com.example.eventplanner.data

import com.example.eventplanner.notifications.GeofenceScheduler
import com.example.eventplanner.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime


class EventRepository(private val eventDao: EventDao,
                      private val scheduler: ReminderScheduler,
                      private val geofenceScheduler: GeofenceScheduler
) {
    private val converters = Converters()

    val allEvents: Flow<List<Event>> = eventDao.getAll()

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
            converters.fromLocalDateTime(event.reminderTime)
        )
    }

    suspend fun addEvent(event: Event, geofence: GeofenceScheduler) : Long {
        val tempID = eventDao.insert(event)

        scheduleIfFuture(event.copy(id = tempID))

        geofence.addGeofence(event)

        return tempID
    }

    suspend fun updateEvent(event: Event, geofence: GeofenceScheduler) {
        eventDao.update(event)

        scheduler.cancelReminder(event.id.toInt())

        scheduleIfFuture(event)

        geofence.addGeofence(event)
    }

    suspend fun deleteEvent(event: Event, geofence: GeofenceScheduler) {
        scheduler.cancelReminder(event.id.toInt())

        geofence.removeGeofence(event.id)

        eventDao.delete(event)
    }

    suspend fun rescheduleAll() {
        val events = eventDao.getAllOnce()

        events.forEach { event ->
            scheduleIfFuture(event)
        }
    }

    private fun calculateNextTime(currentTime: LocalDateTime,
                                  repeat: Repeat): LocalDateTime?{
        return when(repeat){
            Repeat.Daily -> currentTime.plusDays(1)
            Repeat.Weekly -> currentTime.plusWeeks(1)
            Repeat.BiWeekly -> currentTime.plusWeeks(2)
            Repeat.Monthly -> currentTime.plusMonths(1)
            Repeat.Yearly -> currentTime.plusYears(1)
            else -> null

        }
    }
    suspend fun reminderCalled(eventID: Long, geofence: GeofenceScheduler) {
        val event = getEvent(eventID)
        if (event == null) { return }

        val nextEvent = calculateNextTime(event.time, event.repeat) ?: return
        val nextRemind = calculateNextTime(event.reminderTime, event.repeat) ?: return

        updateEvent(event.copy(time = nextEvent, reminderTime = nextRemind), geofence)
    }

}