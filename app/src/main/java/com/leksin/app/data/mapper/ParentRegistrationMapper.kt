package com.leksin.app.data.mapper

import com.leksin.app.data.remote.dto.response.ParentRegistrationResponse
import com.leksin.app.domain.model.ParentRegistration

fun ParentRegistrationResponse.toDomain(): ParentRegistration {
    return ParentRegistration(
        id = id,
        username = username,
        email = email,
        registrationToken = registrationToken,
        registrationTokenExpiresIn = registrationTokenExpiresIn,
        otp = otp.toDomain(),
    )
}