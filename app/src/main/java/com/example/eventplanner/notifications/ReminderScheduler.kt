package com.example.eventplanner.notifications

import android.os.Build
import android.app.PendingIntent
import android.app.AlarmManager
import android.content.Context
import android.content.Intent


class ReminderScheduler(private val context:Context){

    fun scheduleReminder(eventId: Int, eventTitle: String, reminderTimeInMillis: Long,
                        repeat: String, reminderTimeString: String){
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as
                AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply{
            putExtra("EVENT_TITLE", eventTitle)
            putExtra("EVENT_ID", eventId)
            putExtra("EVENT_REPEAT", repeat)
            putExtra("REMINDER_TIME", reminderTimeString)

        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            eventId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S){

            if(alarmManager.canScheduleExactAlarms()){
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    reminderTimeInMillis,
                    pendingIntent)

            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    reminderTimeInMillis,
                    pendingIntent
                )
            }
        }else{
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                reminderTimeInMillis,
                pendingIntent)
        }
    }

    fun cancelReminder(eventID: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as
                AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            eventID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        alarmManager.cancel(pendingIntent)
    }
}
