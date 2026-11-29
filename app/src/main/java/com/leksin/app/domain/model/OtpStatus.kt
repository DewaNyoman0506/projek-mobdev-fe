package com.leksin.app.domain.model

data class OtpStatus(
    val expiresInSeconds: Long,
    val resendAvailableInSeconds: Long,
    val attemptsRemaining: Int,
    val dailyRequestsRemaining: Int,
)