package com.leksin.app.ui.viewmodel.auth

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val parentUsername: String = "",
    val parentEmail: String = "",
    val registrationToken: String? = null,
    val registrationTokenExpiresIn: Long = 0,
    val childOtpSent: Boolean = false,
    val emailChangeMessage: String? = null,
)

sealed interface AuthNavigationEvent {
    data object ParentOtp : AuthNavigationEvent
    data object ParentLogin : AuthNavigationEvent
    data object RoleSelection : AuthNavigationEvent
    data class Dashboard(val role: String) : AuthNavigationEvent
}