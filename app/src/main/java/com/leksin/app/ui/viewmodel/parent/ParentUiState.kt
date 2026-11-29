package com.leksin.app.ui.viewmodel.parent

import com.leksin.app.domain.model.Child
import com.leksin.app.domain.model.Parent
import com.leksin.app.domain.model.game.GameHistory
import com.leksin.app.domain.model.game.GameProgress

data class ParentUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val parent: Parent? = null,
    val children: List<Child> = emptyList(),
    val selectedChildId: String? = null,
    val histories: Map<String, List<GameHistory>> = emptyMap(),
    val progresses: Map<String, GameProgress> = emptyMap(),
    val musicVolume: Float = 0.7f,
    val sfxVolume: Float = 0.9f,
    val errorMessage: String? = null,
    val successMessage: String? = null,
) {
    val selectedChild: Child?
        get() = children.firstOrNull {
            it.id == selectedChildId
        }

    val selectedHistory: List<GameHistory>
        get() = selectedChildId
            ?.let { histories[it].orEmpty() }
            .orEmpty()

    val selectedProgress: GameProgress?
        get() = selectedChildId?.let {
            progresses[it]
        }

    val allHistory: List<GameHistory>
        get() = histories.values.flatten()
}