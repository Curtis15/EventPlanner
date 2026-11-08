package com.example.eventplanner.notifications

import android.Manifest
import android.content.Context
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager

import androidx.core.app.NotificationManagerCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat


class NotificationHelper(private val context: Context){

    companion object{
        const val CHANNEL_ID = "event_reminder_channel"
        const val CHANNEL_NAME = "Event Reminders"

    }

    fun makeNotificationChannel(){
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

    fun displayNotification(title: String, message: String, notificationId: Int){
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) //will change in future just a temp
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return
        }

        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    }

}
