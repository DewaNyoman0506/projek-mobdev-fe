package com.leksin.app.ui.viewmodel.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leksin.app.domain.model.game.GameStage
import com.leksin.app.domain.model.game.GameType
import com.leksin.app.domain.repository.GameStageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GameStageUiState(
    val gameType: GameType? = null,
    val stages: List<GameStage> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class GameStageViewModel @Inject constructor(
    private val repository: GameStageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameStageUiState())
    val uiState: StateFlow<GameStageUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null
    private var requestedGameType: GameType? = null

    fun loadStages(gameType: GameType) {
        if (requestedGameType == gameType) {
            return
        }

        requestedGameType = gameType
        observeJob?.cancel()

        observeJob = viewModelScope.launch {
            repository.observeStages(gameType)
                .onStart {
                    _uiState.value = GameStageUiState(
                        gameType = gameType,
                        isLoading = true
                    )
                }
                .catch { exception ->
                    _uiState.value = GameStageUiState(
                        gameType = gameType,
                        errorMessage = exception.message
                            ?: "Gagal memuat level."
                    )
                }
                .collect { stages ->
                    _uiState.value = GameStageUiState(
                        gameType = gameType,
                        stages = stages,
                        isLoading = false
                    )
                }
        }
    }

    fun retry(gameType: GameType) {
        requestedGameType = null
        loadStages(gameType)
    }
}