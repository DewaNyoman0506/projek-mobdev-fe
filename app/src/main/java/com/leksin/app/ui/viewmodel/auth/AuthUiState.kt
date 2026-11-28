package com.leksin.app.ui.viewmodel.auth

sealed class AuthScreenState {
    object RoleSelection : AuthScreenState()
    object ParentLogin : AuthScreenState()
    object ParentRegister : AuthScreenState()
    object ChildOtp : AuthScreenState()

    data class Success(
        val role: String,
        val username: String,
    ) : AuthScreenState()
}

data class AuthUiState(
    val currentScreen: AuthScreenState = AuthScreenState.RoleSelection,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val otpSent: Boolean = false,
)