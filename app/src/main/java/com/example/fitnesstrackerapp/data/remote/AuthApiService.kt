package com.example.fitnesstrackerapp.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class VerifyRequest(
    val email: String,
    val code: String
)

data class ForgotPasswordRequest(
    val email: String
)

data class ResetPasswordRequest(
    val email: String,
    val resetCode: String,
    val newPassword: String
)

interface AuthApiService {

    @POST("api/Auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): RegisterResponse

    @POST("api/Auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    @POST("api/Auth/verify")
    suspend fun verify(
        @Body request: VerifyRequest
    ): VerifyResponse

    @POST("api/Auth/forgot-password")
    suspend fun forgotPassword(
        @Body request: ForgotPasswordRequest
    ): ForgotPasswordResponse

    @POST("api/Auth/reset-password")
    suspend fun resetPassword(
        @Body request: ResetPasswordRequest
    ): VerifyResponse
}

data class VerifyResponse(
    val message: String
)

data class RegisterResponse(
    val message: String,
    val verificationCode: String
)

data class LoginResponse(
    val message: String,
    val id: Int,
    val username: String,
    val email: String
)

data class ForgotPasswordResponse(
    val message: String,
    val resetCode: String
)