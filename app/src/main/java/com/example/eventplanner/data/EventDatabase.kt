package com.example.eventplanner.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [Event::class],
    version = 1,
    exportSchema = false
)

@TypeConverters(Converters::class)

abstract class EventDatabase : RoomDatabase() {
    abstract fun eventDao() : EventDao

    companion object {
        @Volatile
        private var INSTANCE: EventDatabase? = null

        fun getDatabase(context: Context) : EventDatabase {

            return INSTANCE ?: synchronized(this) {
                val tempInstance =
                    Room.databaseBuilder(
                        context.applicationContext,
                        EventDatabase::class.java,
                        "event_database"
                    ).build()

                INSTANCE = tempInstance

                tempInstance
            }
        }
    }
}