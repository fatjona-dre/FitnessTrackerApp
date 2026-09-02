package com.example.fitnesstrackerapp.data.local

import androidx.room.*

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun registerUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email AND passwordHash = :password LIMIT 1")
    suspend fun loginUser(email: String, password: String): UserEntity?

    @Update
    suspend fun updateUserProfile(user: UserEntity)
}