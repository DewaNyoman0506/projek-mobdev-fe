package com.leksin.app.ui.viewmodel.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.leksin.app.domain.common.AppResult
import com.leksin.app.domain.repository.AuthRepository
import com.leksin.app.domain.repository.ChildAuthRepository
import com.leksin.app.domain.repository.ParentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val parentRepository: ParentRepository,
    private val childAuthRepository: ChildAuthRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentScreen: AuthScreenState
        get() = _uiState.value.currentScreen

    val isLoading: Boolean
        get() = _uiState.value.isLoading

    val errorMessage: String?
        get() = _uiState.value.errorMessage

    val otpSent: Boolean
        get() = _uiState.value.otpSent

    fun navigateTo(screen: AuthScreenState) {
        _uiState.update {
            it.copy(
                currentScreen = screen,
                errorMessage = null,
            )
        }
    }

    fun loginParent(username: String, password: String) {
        viewModelScope.launch {
            setLoading(true)

            when (val result = parentRepository.login(username, password)) {
                is AppResult.Success -> {
                    showAuthenticatedUser(result.data.role, result.data.username)
                }

                is AppResult.Error -> {
                    showError(result.message)
                }

                is AppResult.Exception -> {
                    showError(result.message)
                }
            }
        }
    }

    fun registerParent(
        username: String,
        email: String,
        password: String,
    ) {
        viewModelScope.launch {
            setLoading(true)

            when (val result = parentRepository.register(username, password, email)) {
                is AppResult.Success -> {
                    loginAfterRegistration(username, password)
                }

                is AppResult.Error -> {
                    showError(result.message)
                }

                is AppResult.Exception -> {
                    showError(result.message)
                }
            }
        }
    }

    private suspend fun loginAfterRegistration(
        username: String,
        password: String,
    ) {
        when (val result = parentRepository.login(username, password)) {
            is AppResult.Success -> {
                showAuthenticatedUser(result.data.role, result.data.username)
            }

            is AppResult.Error -> {
                showError(
                    "Registrasi berhasil, tetapi login otomatis gagal: ${result.message}"
                )
            }

            is AppResult.Exception -> {
                showError(
                    "Registrasi berhasil, tetapi login otomatis gagal: ${result.message}"
                )
            }
        }
    }

    fun requestChildOtp(
        parentUsername: String,
        nickname: String,
    ) {
        viewModelScope.launch {
            setLoading(true)

            when (
                val result = childAuthRepository.requestOtp(
                    parentUsername = parentUsername,
                    nickname = nickname,
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            otpSent = true,
                            errorMessage = null,
                        )
                    }
                }

                is AppResult.Error -> {
                    showError(result.message)
                }

                is AppResult.Exception -> {
                    showError(result.message)
                }
            }
        }
    }

    fun verifyChildOtp(
        parentUsername: String,
        nickname: String,
        code: String,
    ) {
        viewModelScope.launch {
            setLoading(true)

            when (
                val result = childAuthRepository.verifyOtp(
                    parentUsername = parentUsername,
                    nickname = nickname,
                    code = code,
                )
            ) {
                is AppResult.Success -> {
                    showAuthenticatedUser(result.data.role, result.data.username)
                }

                is AppResult.Error -> {
                    showError(result.message)
                }

                is AppResult.Exception -> {
                    showError(result.message)
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun logout() {
        viewModelScope.launch {
            setLoading(true)
            authRepository.logout()

            _uiState.value = AuthUiState(
                currentScreen = AuthScreenState.RoleSelection,
            )
        }
    }

    private fun showAuthenticatedUser(
        role: String,
        username: String,
    ) {
        _uiState.value = AuthUiState(
            currentScreen = AuthScreenState.Success(
                role = role,
                username = username,
            )
        )
    }

    private fun setLoading(isLoading: Boolean) {
        _uiState.update {
            it.copy(
                isLoading = isLoading,
                errorMessage = null,
            )
        }
    }

    private fun showError(message: String) {
        _uiState.update {
            it.copy(
                isLoading = false,
                errorMessage = message,
            )
        }
    }

    companion object {
        fun factory(
            parentRepository: ParentRepository,
            childAuthRepository: ChildAuthRepository,
            authRepository: AuthRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(
                    parentRepository,
                    childAuthRepository,
                    authRepository,
                ) as T
            }
        }
    }
}
