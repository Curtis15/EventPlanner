package com.example.eventplanner.notifications

import android.content.Intent
import android.content.Context
import android.content.BroadcastReceiver
import java.time.LocalDateTime
import java.time.ZoneId
import com.example.eventplanner.data.Repeat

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

        val repeatStr = intent.getStringExtra("EVENT_REPEAT")
        val currentReminderTimeStr = intent.getStringExtra("REMINDER_TIME")

        if(repeatStr != null && currentReminderTimeStr != null){
            val repeat = Repeat.valueOf(repeatStr)
            val currentReminderTime = LocalDateTime.parse(currentReminderTimeStr)

            if(repeat != Repeat.None){
                val nextReminderTime = calculateNextTime(currentReminderTime, repeat)

                if(nextReminderTime != null){
                    val scheduler = ReminderScheduler(context)
                    scheduler.cancelReminder(eventId)

                    val nextTimeInMillis = nextReminderTime.atZone(
                        ZoneId.systemDefault()).toInstant().toEpochMilli()
                    scheduler.scheduleReminder(
                        eventId = eventId,
                        eventTitle = eventTitle,
                        reminderTimeInMillis = nextTimeInMillis,
                        repeat = repeatStr,
                        reminderTimeString = nextReminderTime.toString())

                }
            }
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
}
