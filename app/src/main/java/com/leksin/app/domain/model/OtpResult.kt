package com.leksin.app.domain.model

data class OtpResult(
    val message: String,
    val otp: OtpStatus? = null,
)