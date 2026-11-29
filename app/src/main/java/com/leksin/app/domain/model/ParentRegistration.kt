package com.leksin.app.domain.model

data class ParentRegistration(
    val id: String,
    val username: String,
    val email: String,
    val registrationToken: String,
    val registrationTokenExpiresIn: Long,
    val otp: OtpStatus,
)