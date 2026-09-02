package com.example.fitnesstrackerapp

import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

class AuthUnitTest {

    @Test
    fun loginValidation_correctCredentials_returnsTrue() {
        val email = "student@test.com"
        val password = "password123"

        val isValid = email.contains("@") && password.length >= 6
        assertTrue(isValid)
    }

    @Test
    fun stepGoal_calculation_isCorrect() {
        val targetSteps = 10000
        val currentSteps = 4500
        val remainingSteps = targetSteps - currentSteps

        assertEquals(5500, remainingSteps)
    }
}