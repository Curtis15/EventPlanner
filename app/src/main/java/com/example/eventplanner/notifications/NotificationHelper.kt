package com.example.eventplanner.notifications

import andriod.os.Build
import andriod.content.Context
import andriod.app.NotificationChannel
import andriod.app.NotificationManager

import andriodx.core.app.NotificationMangerCompat
import andriodx.core.app.NotificationCompat



object NotificationHelper{

    companion object{
        const val CHANNEL_ID = " event_reminder_channel "
        const val CHANNEL_NAME = " Event Reminders "

    }

    fun makeNotificationChannel(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.o){
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH

            ).apply{
                description = "Shows all reminders for the upcoming events"

            }

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as
                    NotificationManager
            manager.createNotificationChannel(channel)

        }

    }

    fun displayNotification(title: String, message: String, notificationId: Int){
        val builder = NotificationCompat. Builder(context, CHANNEL_ID)
            .setSmallIcon(andriod.R.drawable.ic_dialog_info) //will change in future just a temp
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

    }

}
