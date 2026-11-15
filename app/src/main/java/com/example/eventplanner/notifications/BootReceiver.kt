package com.example.eventplanner.notifications

import android.content.Intent
import android.content.Context
import android.content.BroadcastReceiver
import com.example.eventplanner.EventPlannerApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver: BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) {
            return
        }

        val pending = goAsync()

        val repository = (context.applicationContext as EventPlannerApp).repository

        CoroutineScope(Dispatchers.IO).launch {
            try {
                repository.rescheduleAll()
            } finally {
                pending.finish()
            }
        }

    }
}