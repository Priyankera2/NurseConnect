package com.example.nursedoctorconnect.data.database.dao

import androidx.room.*
import com.example.nursedoctorconnect.data.database.entities.Message
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE (senderId = :nurseId AND receiverId = :doctorId) OR (senderId = :doctorId AND receiverId = :nurseId) ORDER BY timestamp")
    fun getMessagesForChat(nurseId: Int, doctorId: Int): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message): Long

    @Query("SELECT * FROM messages WHERE senderId = :nurseId OR receiverId = :nurseId ORDER BY timestamp DESC")
    fun getAllMessagesForNurse(nurseId: Int): Flow<List<Message>>

    @Query("SELECT * FROM messages WHERE senderId = :nurseId OR receiverId = :nurseId ORDER BY timestamp DESC LIMIT 1")
    fun getLatestMessageForNurse(nurseId: Int): Flow<Message?>
}