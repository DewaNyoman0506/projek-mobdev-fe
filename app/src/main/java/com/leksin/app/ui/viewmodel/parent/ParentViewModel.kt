package com.leksin.app.ui.viewmodel.parent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leksin.app.data.local.SettingsDataStore
import com.leksin.app.data.local.TokenManager
import com.leksin.app.domain.common.AppResult
import com.leksin.app.domain.model.game.GameHistory
import com.leksin.app.domain.model.game.GameProgress
import com.leksin.app.domain.repository.ChildRepository
import com.leksin.app.domain.repository.GameRepository
import com.leksin.app.domain.repository.ParentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ParentViewModel @Inject constructor(
    private val parentRepository: ParentRepository,
    private val childRepository: ChildRepository,
    private val gameRepository: GameRepository,
    private val tokenManager: TokenManager,
    private val settingsDataStore: SettingsDataStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ParentUiState())
    val uiState: StateFlow<ParentUiState> = _uiState.asStateFlow()

    init {
        observeSettings()
        loadDashboard()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settingsDataStore.settings.collect { settings ->
                _uiState.update {
                    it.copy(
                        musicVolume = settings.musicVolume,
                        sfxVolume = settings.sfxVolume,
                    )
                }
            }
        }
    }

    fun updateMusicVolume(value: Float) {
        viewModelScope.launch {
            settingsDataStore.setMusicVolume(value)
        }
    }

    fun updateSfxVolume(value: Float) {
        viewModelScope.launch {
            settingsDataStore.setSfxVolume(value)
        }
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            val username = tokenManager.getUsername()

            if (username.isNullOrBlank()) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Sesi Parent tidak ditemukan. Silakan login kembali."
                    )
                }
                return@launch
            }

            val profileResult = parentRepository.getProfile(username)
            val childrenResult = childRepository.getChildren()

            if (profileResult !is AppResult.Success) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = profileResult.errorMessage()
                    )
                }
                return@launch
            }

            if (childrenResult !is AppResult.Success) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        parent = profileResult.data,
                        errorMessage = childrenResult.errorMessage()
                    )
                }
                return@launch
            }

            val children = childrenResult.data
            val histories = mutableMapOf<String, List<GameHistory>>()
            val progresses = mutableMapOf<String, GameProgress>()
            val failures = mutableListOf<String>()

            coroutineScope {
                children.map { child ->
                    async {
                        val historyResult = gameRepository.getHistory(child.id)
                        val progressResult = gameRepository.getProgress(child.id)

                        synchronized(histories) {
                            if (historyResult is AppResult.Success) {
                                histories[child.id] = historyResult.data
                            } else {
                                failures += "Riwayat ${child.nickname}: ${historyResult.errorMessage()}"
                            }
                        }

                        synchronized(progresses) {
                            if (progressResult is AppResult.Success) {
                                progresses[child.id] = progressResult.data
                            } else {
                                failures += "Progres ${child.nickname}: ${progressResult.errorMessage()}"
                            }
                        }
                    }
                }.awaitAll()
            }

            val previousSelection = _uiState.value.selectedChildId
            val selectedChildId = children
                .firstOrNull { it.id == previousSelection }
                ?.id
                ?: children.firstOrNull()?.id

            _uiState.update {
                it.copy(
                    isLoading = false,
                    parent = profileResult.data,
                    children = children,
                    selectedChildId = selectedChildId,
                    histories = histories,
                    progresses = progresses,
                    errorMessage = failures.takeIf { messages -> messages.isNotEmpty() }
                        ?.joinToString("\n")
                )
            }
        }
    }

    fun selectChild(childId: String) {
        if (_uiState.value.children.none { it.id == childId }) return

        _uiState.update {
            it.copy(selectedChildId = childId)
        }
    }

    fun createChild(nickname: String) {
        val normalizedNickname = nickname.trim()

        if (normalizedNickname.isBlank()) {
            showError("Nama anak tidak boleh kosong.")
            return
        }

        submit {
            when (val result = childRepository.createChild(normalizedNickname)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            children = it.children + result.data,
                            selectedChildId = result.data.id,
                            successMessage = "Profil anak berhasil dibuat.",
                            errorMessage = null
                        )
                    }
                    loadDashboard()
                }

                is AppResult.Error -> showError(result.message)
                is AppResult.Exception -> showError(result.message)
            }
        }
    }

    fun updateChild(childId: String, nickname: String) {
        val normalizedNickname = nickname.trim()

        if (normalizedNickname.isBlank()) {
            showError("Nama anak tidak boleh kosong.")
            return
        }

        submit {
            when (val result = childRepository.updateChild(childId, normalizedNickname)) {
                is AppResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            children = state.children.map {
                                if (it.id == childId) result.data else it
                            },
                            successMessage = "Profil anak berhasil diperbarui.",
                            errorMessage = null
                        )
                    }
                }

                is AppResult.Error -> showError(result.message)
                is AppResult.Exception -> showError(result.message)
            }
        }
    }

    fun deleteChild(childId: String) {
        submit {
            when (val result = childRepository.deleteChild(childId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            children = it.children.filterNot { child -> child.id == childId },
                            selectedChildId = if (it.selectedChildId == childId) {
                                it.children.firstOrNull { child -> child.id != childId }?.id
                            } else {
                                it.selectedChildId
                            },
                            histories = it.histories - childId,
                            progresses = it.progresses - childId,
                            successMessage = "Profil anak berhasil dihapus.",
                            errorMessage = null
                        )
                    }
                    loadDashboard()
                }

                is AppResult.Error -> showError(result.message)
                is AppResult.Exception -> showError(result.message)
            }
        }
    }

    fun updateEmail(email: String) {
        val normalizedEmail = email.trim()

        if (normalizedEmail.isBlank()) {
            showError("Email tidak boleh kosong.")
            return
        }

        submit {
            when (val result =
                parentRepository.updateProfile(email = normalizedEmail, username = null)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            parent = result.data,
                            successMessage = "Email diperbarui. Verifikasi email diperlukan sebelum login berikutnya.",
                            errorMessage = null
                        )
                    }
                }

                is AppResult.Error -> showError(result.message)
                is AppResult.Exception -> showError(result.message)
            }
        }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(errorMessage = null, successMessage = null)
        }
    }

    private fun submit(block: suspend () -> Unit) {
        if (_uiState.value.isSubmitting) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                block()
            } finally {
                _uiState.update {
                    it.copy(isSubmitting = false)
                }
            }
        }
    }

    private fun showError(message: String) {
        _uiState.update {
            it.copy(errorMessage = message, successMessage = null)
        }
    }

    private fun <T> AppResult<T>.errorMessage(): String {
        return when (this) {
            is AppResult.Error -> message
            is AppResult.Exception -> message
            is AppResult.Success -> ""
        }
    }
}