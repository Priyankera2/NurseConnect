package com.example.nursedoctorconnect.data.database.dao

import androidx.room.*
import com.example.nursedoctorconnect.data.database.entities.User

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email AND password = :password")
    suspend fun login(email: String, password: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun register(user: User): Long

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: Int): User?

    @Query("SELECT * FROM users ORDER BY id DESC LIMIT 1")
    suspend fun getLastRegisteredUser(): User?
}