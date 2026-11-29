package com.leksin.app.data.remote.api

import com.leksin.app.data.remote.dto.request.ChangeRegistrationEmailRequest
import com.leksin.app.data.remote.dto.request.ParentOtpRequest
import com.leksin.app.data.remote.dto.request.ParentOtpVerifyRequest
import com.leksin.app.data.remote.dto.response.OtpResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface ParentOtpApi {

    @POST("parent/auth/request-otp")
    suspend fun requestOtp(
        @Body request: ParentOtpRequest
    ): OtpResponseDto

    @POST("parent/auth/verify-otp")
    suspend fun verifyOtp(
        @Body request: ParentOtpVerifyRequest
    ): OtpResponseDto

    @POST("parent/auth/change-registration-email")
    suspend fun changeRegistrationEmail(
        @Body request: ChangeRegistrationEmailRequest
    ): OtpResponseDto
}