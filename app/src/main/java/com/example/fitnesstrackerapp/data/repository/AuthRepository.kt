package com.example.fitnesstrackerapp.data.repository

import com.example.fitnesstrackerapp.data.local.UserDao
import com.example.fitnesstrackerapp.data.local.UserEntity

class AuthRepository(private val userDao: UserDao) {
    suspend fun registerUser(user: UserEntity) {
        userDao.registerUser(user)
    }

    suspend fun loginUser(email: String, password: String): UserEntity? {
        return userDao.loginUser(email, password)
    }
}