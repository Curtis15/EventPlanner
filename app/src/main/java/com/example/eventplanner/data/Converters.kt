package com.example.eventplanner.data

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class Converters {
    @TypeConverter
    fun fromLocalDateTime(dateTime: LocalDateTime) : Long? {
        return dateTime.atZone(ZoneId.systemDefault()).toInstant()?.toEpochMilli()
    }

    @TypeConverter
    fun toLocalDateTime(epochMillis: Long) : LocalDateTime {
        return epochMillis.let {
            LocalDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneId.systemDefault())
        }
    }
}