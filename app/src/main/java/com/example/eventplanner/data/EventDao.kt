package com.example.eventplanner.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Insert
    suspend fun insert(event: Event) : Long

    @Update
    suspend fun update(event: Event)

    @Delete
    suspend fun delete(event: Event)

    @Query("SELECT * FROM events ORDER BY time ASC")
    fun getAll(): Flow<List<Event>>

    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun getByID(id: Long): Event?

    @Query("SELECT * FROM events ORDER BY time ASC")
    suspend fun getAllOnce(): List<Event>

    @Query("SELECT * FROM events WHERE time > :now ORDER BY time ASC")
    fun getUpcoming(now: Long): Flow<List<Event>>

}