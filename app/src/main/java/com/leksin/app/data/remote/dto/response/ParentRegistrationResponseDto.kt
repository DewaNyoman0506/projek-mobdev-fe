package com.leksin.app.data.remote.dto.response

import com.google.gson.annotations.SerializedName

data class ParentRegistrationResponse(
    @SerializedName("id")
    val id: String,

    @SerializedName("username")
    val username: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("registrationToken")
    val registrationToken: String,

    @SerializedName("registrationTokenExpiresIn")
    val registrationTokenExpiresIn: Long,

    @SerializedName("otp")
    val otp: OtpStatusDto,
)