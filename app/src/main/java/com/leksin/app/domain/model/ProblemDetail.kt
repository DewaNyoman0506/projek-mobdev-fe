package com.leksin.app.domain.model

import com.google.gson.annotations.SerializedName

/**
 * Standard Spring Boot RFC 7807 ProblemDetail error format.
 */
data class ProblemDetail(
    @SerializedName("type")
    val type: String? = null,

    @SerializedName("title")
    val title: String? = null,

    @SerializedName("status")
    val status: Int? = null,

    @SerializedName("detail")
    val detail: String? = null,

    @SerializedName("timestamp")
    val timestamp: String? = null,

    @SerializedName("errors")
    val errors: Map<String, String>? = null,

    @SerializedName("code")
    val code: String? = null,

    @SerializedName("otp")
    val otp: OtpStatus? = null,
)
