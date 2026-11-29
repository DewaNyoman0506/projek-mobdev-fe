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
                            registrationTokenExpiresIn = registration.registrationTokenExpiresIn,
                            otpStatus = registration.otp,
                            otpRetryAfterSeconds = null,
                            errorMessage = null,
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

                is AppResult.Error -> handleOtpError(result)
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
                        it.copy(
                            otpStatus = result.data.otp ?: it.otpStatus,
                            otpRetryAfterSeconds = null,
                            errorMessage = null,
                        )
                    }
                }

                is AppResult.Error -> handleOtpError(result)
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
                            otpStatus = result.data.otp ?: it.otpStatus,
                            otpRetryAfterSeconds = null,
                            emailChangeMessage = result.data.message,
                            errorMessage = null,
                        )
                    }
                }

                is AppResult.Error -> handleOtpError(result)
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
                            childOtpStatus = result.data.otp ?: it.childOtpStatus,
                            childOtpRetryAfterSeconds = null,
                            errorMessage = null,
                        )
                    }
                }

                is AppResult.Error -> handleOtpError(result, isChildOtp = true)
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

                is AppResult.Error -> handleOtpError(result, isChildOtp = true)
                is AppResult.Exception -> showError(result.message)
            }
        }
    }

    fun resetChildOtp() {
        _uiState.update {
            it.copy(
                childOtpSent = false,
                childOtpStatus = null,
                childOtpRetryAfterSeconds = null,
                errorMessage = null,
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun logout() {
        execute {
            authRepository.logout()

            _uiState.value = AuthUiState()
            navigationChannel.send(AuthNavigationEvent.RoleSelection)
        }
    }

    fun getCurrentRole(): String? {
        return authRepository.getCurrentRole()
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
            } catch (exception: kotlinx.coroutines.CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showError(exception.message ?: "Terjadi kesalahan.")
            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    private fun showError(message: String) {
        _uiState.update {
            it.copy(errorMessage = message)
        }
    }

    private fun handleOtpError(
        result: AppResult.Error,
        isChildOtp: Boolean = false,
    ) {
        val otpStatus = result.problemDetail?.otp

        _uiState.update { state ->
            if (isChildOtp) {
                state.copy(
                    childOtpStatus = otpStatus ?: state.childOtpStatus,
                    childOtpRetryAfterSeconds = result.retryAfterSeconds,
                    errorMessage = otpErrorMessage(result),
                )
            } else {
                state.copy(
                    otpStatus = otpStatus ?: state.otpStatus,
                    otpRetryAfterSeconds = result.retryAfterSeconds,
                    errorMessage = otpErrorMessage(result),
                )
            }
        }
    }

    private fun otpErrorMessage(result: AppResult.Error): String {
        return when (result.problemDetail?.code) {
            "OTP_RESEND_COOLDOWN" ->
                "Kode OTP baru saja dikirim. Tunggu sebentar sebelum meminta ulang."

            "OTP_DAILY_LIMIT" ->
                "Batas permintaan OTP telah tercapai. Coba lagi setelah batas waktu berakhir."

            "IP_RATE_LIMIT" ->
                "Terlalu banyak permintaan dari jaringan ini. Coba lagi nanti."

            else -> result.message
        }
    }
}