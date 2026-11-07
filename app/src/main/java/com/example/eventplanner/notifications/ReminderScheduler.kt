package com.example.eventplanner.notifications

import andriod.os.Build
import andriod.app.PendingIntent
import andriod.app.AlarmManager
import andriod.content.Context
import andriod.content.Intent


class ReminderScheduler(private val context:Context){

    fun scheduleReminder(eventId: Int, eventTitle: String, remiderTimeInMillis: Long){
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as
                AlarmManage
        val intent = Intent(context, ReminderReceiver::class.java).apply{
            putExtra(" EVENT_TITLE", eventTitle)
            putExtra(" EVENT_ID", eventId)

        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            eventId,
            intent,
            PendingIent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S){

            if(alarmManager.canScheduleExactAlarms()){
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    reminderTimeInMillis,
                    pendingIntent)

            }
        }else{
            alarmManager.setExactAndALLowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                reminderTimeInMillis,
                pendingIntent)
        }
    }
}