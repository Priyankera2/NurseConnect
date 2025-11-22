package com.example.nursedoctorconnect.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "doctors")
data class Doctor(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val specialization: String,
    val hospital: String,
    val phoneNumber: String,
    val email: String,
    val rating: Float,
    val profileImage: String? = null,
    val isOnline: Boolean = false
)