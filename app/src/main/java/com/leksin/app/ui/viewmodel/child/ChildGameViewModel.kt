package com.leksin.app.ui.viewmodel.child

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leksin.app.data.local.TokenManager
import com.leksin.app.domain.common.AppResult
import com.leksin.app.domain.model.game.GameType
import com.leksin.app.domain.repository.GameRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChildGameUiState(
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class ChildGameViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val tokenManager: TokenManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChildGameUiState())
    val uiState: StateFlow<ChildGameUiState> = _uiState.asStateFlow()

    fun recordSession(
        gameType: GameType,
        level: Int,
        durationSeconds: Int,
        attempts: Int,
        starsEarned: Int,
        completed: Boolean,
    ) {
        val childId = tokenManager.getUserId()

        if (childId.isNullOrBlank()) {
            showError("Sesi Anak tidak ditemukan. Silakan login kembali.")
            return
        }

        if (_uiState.value.isSubmitting) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                )
            }

            try {
                when (
                    val result = gameRepository.recordSession(
                        childId = childId,
                        gameType = gameType,
                        level = level,
                        durationSeconds = durationSeconds.coerceAtLeast(0),
                        attempts = attempts.coerceAtLeast(0),
                        starsEarned = starsEarned.coerceIn(0, 3),
                        completed = completed,
                    )
                ) {
                    is AppResult.Success -> Unit
                    is AppResult.Error -> showError(result.message)
                    is AppResult.Exception -> showError(result.message)
                }
            } finally {
                _uiState.update {
                    it.copy(isSubmitting = false)
                }
            }
        }
    }

    fun clearError() {
        _uiState.update {
            it.copy(errorMessage = null)
        }
    }

    private fun showError(message: String) {
        _uiState.update {
            it.copy(errorMessage = message)
        }
    }
}