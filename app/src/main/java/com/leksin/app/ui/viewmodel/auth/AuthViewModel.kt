package com.leksin.app.ui.viewmodel.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leksin.app.domain.common.AppResult
import com.leksin.app.domain.repository.AuthRepository
import com.leksin.app.domain.repository.ChildAuthRepository
import com.leksin.app.domain.repository.ParentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val parentRepository: ParentRepository,
    private val childAuthRepository: ChildAuthRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val navigationChannel = Channel<AuthNavigationEvent>(Channel.BUFFERED)
    val navigationEvents = navigationChannel.receiveAsFlow()

    fun registerParent(
        username: String,
        email: String,
        password: String
    ) {
        execute {
            when (
                val result = parentRepository.register(
                    username = username.trim(),
                    password = password,
                    email = email.trim()
                )
            ) {
                is AppResult.Success -> {
                    val registration = result.data

                    _uiState.update {
                        it.copy(
                            parentUsername = registration.username,
                            parentEmail = registration.email,
                            registrationToken = registration.registrationToken,
                            registrationTokenExpiresIn =
                                registration.registrationTokenExpiresIn,
                            errorMessage = null
                        )
                    }

                    navigationChannel.send(AuthNavigationEvent.ParentOtp)
                }

                is AppResult.Error -> showError(result.message)
                is AppResult.Exception -> showError(result.message)
            }
        }
    }

    fun verifyParentOtp(code: String) {
        val username = _uiState.value.parentUsername

        if (username.isBlank()) {
            showError("Username tidak ditemukan. Silakan ulangi registrasi.")
            return
        }

        execute {
            when (val result = parentRepository.verifyOtp(username, code)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(errorMessage = null) }
                    navigationChannel.send(AuthNavigationEvent.ParentLogin)
                }

                is AppResult.Error -> showError(result.message)
                is AppResult.Exception -> showError(result.message)
            }
        }
    }

    fun resendParentOtp() {
        val username = _uiState.value.parentUsername

        if (username.isBlank()) {
            showError("Username tidak ditemukan.")
            return
        }

        execute {
            when (val result = parentRepository.requestOtp(username)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(errorMessage = null)
                    }
                }

                is AppResult.Error -> showError(result.message)
                is AppResult.Exception -> showError(result.message)
            }
        }
    }

    fun changeRegistrationEmail(newEmail: String) {
        _uiState.update {
            it.copy(emailChangeMessage = null)
        }

        val token = _uiState.value.registrationToken

        if (token.isNullOrBlank()) {
            showError("Token registrasi tidak tersedia. Silakan registrasi ulang.")
            return
        }

        execute {
            when (
                val result = parentRepository.changeRegistrationEmail(
                    registrationToken = token,
                    newEmail = newEmail.trim()
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            parentEmail = newEmail.trim(),
                            emailChangeMessage =
                                "Email berhasil diperbarui. OTP baru telah dikirim.",
                            errorMessage = null
                        )
                    }
                }

                is AppResult.Error -> showError(result.message)
                is AppResult.Exception -> showError(result.message)
            }
        }
    }

    fun loginParent(username: String, password: String) {
        execute {
            when (
                val result = parentRepository.login(
                    username = username.trim(),
                    password = password
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(errorMessage = null) }
                    navigationChannel.send(
                        AuthNavigationEvent.Dashboard(result.data.role)
                    )
                }

                is AppResult.Error -> showError(result.message)
                is AppResult.Exception -> showError(result.message)
            }
        }
    }

    fun requestChildOtp(parentUsername: String, nickname: String) {
        execute {
            when (
                val result = childAuthRepository.requestOtp(
                    parentUsername = parentUsername.trim(),
                    nickname = nickname.trim()
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            childOtpSent = true,
                            errorMessage = null
                        )
                    }
                }

                is AppResult.Error -> showError(result.message)
                is AppResult.Exception -> showError(result.message)
            }
        }
    }

    fun verifyChildOtp(
        parentUsername: String,
        nickname: String,
        code: String
    ) {
        execute {
            when (
                val result = childAuthRepository.verifyOtp(
                    parentUsername = parentUsername.trim(),
                    nickname = nickname.trim(),
                    code = code
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(errorMessage = null) }
                    navigationChannel.send(
                        AuthNavigationEvent.Dashboard(result.data.role)
                    )
                }

                is AppResult.Error -> showError(result.message)
                is AppResult.Exception -> showError(result.message)
            }
        }
    }

    fun resetChildOtp() {
        _uiState.update {
            it.copy(
                childOtpSent = false,
                errorMessage = null
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun logout() {
        execute {
            when (val result = authRepository.logout()) {
                is AppResult.Success -> {
                    _uiState.value = AuthUiState()
                    navigationChannel.send(AuthNavigationEvent.RoleSelection)
                }

                is AppResult.Error -> {
                    _uiState.value = AuthUiState()
                    navigationChannel.send(AuthNavigationEvent.RoleSelection)
                }

                is AppResult.Exception -> {
                    _uiState.value = AuthUiState()
                    navigationChannel.send(AuthNavigationEvent.RoleSelection)
                }
            }
        }
    }

    private fun execute(block: suspend () -> Unit) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                block()
            } catch (exception: Exception) {
                showError(exception.message ?: "Terjadi kesalahan.")
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun showError(message: String) {
        _uiState.update {
            it.copy(errorMessage = message)
        }
    }
}