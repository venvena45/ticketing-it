package com.it.support.ticketing.models

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginData(
    val token: String = "",
    val user: User = User()
)

data class LoginResponse(
    val token: String = "",
    val user: User = User(),
    val data: LoginData? = null
)

data class User(
    val id: Int = 0,
    val name: String = "",
    val email: String = "",
    val role: String = "USER",
    val division: String? = null,
    val nip: String = "-",
    val phone: String = "-",
    val hospitalName: String = "RS Condong Catur",
    val department: String = "Instalasi Rawat Inap & Bangsal",
    val defaultRoom: String = "Rawat Inap Lt. 3",
    val totalTickets: Int = 0,
    val resolvedSlaPercent: String = "100%",
    val responseRating: Float = 5.0f
)
