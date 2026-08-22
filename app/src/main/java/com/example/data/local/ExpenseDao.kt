package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ExpenseEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Query("SELECT * FROM events WHERE deletedAt IS NULL ORDER BY timestamp DESC")
    fun getAllActiveEvents(): Flow<List<ExpenseEvent>>

    @Query("SELECT * FROM events WHERE deletedAt IS NULL AND timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp DESC")
    fun getEventsBetween(startTime: Long, endTime: Long): Flow<List<ExpenseEvent>>

    @Query("SELECT * FROM events WHERE id = :id LIMIT 1")
    suspend fun getEventById(id: String): ExpenseEvent?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: ExpenseEvent)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<ExpenseEvent>)

    @Update
    suspend fun updateEvent(event: ExpenseEvent)

    @Query("UPDATE events SET deletedAt = :deletedAt, updatedAt = :updatedAt, syncStatus = 'pending' WHERE id = :id")
    suspend fun softDeleteEvent(id: String, deletedAt: Long = System.currentTimeMillis(), updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE events SET deletedAt = NULL, updatedAt = :updatedAt, syncStatus = 'pending' WHERE id = :id")
    suspend fun restoreEvent(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun hardDeleteEvent(id: String)

    @Query("DELETE FROM events")
    suspend fun deleteAllEvents()

    @Query("SELECT COUNT(*) FROM events WHERE deletedAt IS NULL")
    suspend fun getActiveEventsCount(): Int
}
