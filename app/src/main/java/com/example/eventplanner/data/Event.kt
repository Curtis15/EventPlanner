package com.example.eventplanner.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity("events")
data class Event(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    var name: String,
    var time: LocalDateTime,
    var reminderTime: LocalDateTime,
    var repeat: Repeat,
    var placeName: String? = null,
    var latitude: Double? = null,
    var longitude: Double? = null
)
