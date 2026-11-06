package com.example.eventplanner.data

import java.time.LocalDateTime

data class Event(
    var name: String,
    var time: LocalDateTime,
    var reminderTime: LocalDateTime,
    var repeat: Repeat
)
