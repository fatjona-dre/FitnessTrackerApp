package com.example.fitnesstrackerapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val email: String,
    val passwordHash: String,
    val weightKg: Float = 70f,
    val heightCm: Float = 175f,
    val age: Int = 22,
    val totalStepsToday: Int = 0,
    val waterMlToday: Int = 0
)