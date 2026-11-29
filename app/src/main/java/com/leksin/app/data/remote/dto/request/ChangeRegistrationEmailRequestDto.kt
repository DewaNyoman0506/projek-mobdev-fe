package com.leksin.app.data.remote.dto.request

import com.google.gson.annotations.SerializedName

data class ChangeRegistrationEmailRequest(
    @SerializedName("registrationToken")
    val registrationToken: String,

    @SerializedName("newEmail")
    val newEmail: String
)
