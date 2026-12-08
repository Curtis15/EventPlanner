package com.example.eventplanner.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE events ADD COLUMN placeName TEXT")
        db.execSQL("ALTER TABLE events ADD COLUMN latitude REAL")
        db.execSQL("ALTER TABLE events ADD COLUMN longitude REAL")
    }
}
@Database(
    entities = [Event::class],
    version = 2,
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
                    )
                        .addMigrations(MIGRATION)
                        .build()

                INSTANCE = tempInstance

                tempInstance
            }
        }
    }
}