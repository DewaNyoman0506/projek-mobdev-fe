package com.leksin.app.data.remote.dto.response

import com.google.gson.annotations.SerializedName
import com.leksin.app.domain.model.OtpStatus

data class OtpStatusDto(
    @SerializedName("expiresInSeconds")
    val expiresInSeconds: Long,

    @SerializedName("resendAvailableInSeconds")
    val resendAvailableInSeconds: Long,

    @SerializedName("attemptsRemaining")
    val attemptsRemaining: Int,

    @SerializedName("dailyRequestsRemaining")
    val dailyRequestsRemaining: Int,
) {
    fun toDomain() = OtpStatus(
        expiresInSeconds = expiresInSeconds,
        resendAvailableInSeconds = resendAvailableInSeconds,
        attemptsRemaining = attemptsRemaining,
        dailyRequestsRemaining = dailyRequestsRemaining,
    )
}

data class OtpResponseDto(
    @SerializedName("message")
    val message: String,

    @SerializedName("otp")
    val otp: OtpStatusDto? = null,
)