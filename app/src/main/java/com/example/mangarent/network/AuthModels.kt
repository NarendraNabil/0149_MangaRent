package com.example.mangarent.network

import com.example.mangarent.model.User

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    val role: String = "member"
)

data class RefreshRequest(
    val refreshToken: String
)

data class LoginData(
    val accessToken: String,
    val refreshToken: String,
    val user: User
)

data class RefreshData(
    val accessToken: String
)
