package com.leksin.app.ui.screens.parent.tab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.leksin.app.domain.model.game.GameHistory
import com.leksin.app.ui.theme.LeksinPrimary
import com.leksin.app.ui.theme.Spacing
import com.leksin.app.ui.viewmodel.parent.ParentUiState

@Composable
fun ParentStatisticsTab(
    state: ParentUiState,
    onSelectChild: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val histories = state.selectedHistory
    val uniqueStages = histories.distinctBy { it.gameType to it.level }
    val completedStages = histories
        .filter { it.completed }
        .distinctBy { it.gameType to it.level }

    val progressByMode = histories
        .groupBy { it.gameType }
        .mapValues { (_, sessions) ->
            sessions.filter { it.completed }
                .distinctBy { it.level }
                .size
        }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFDFBEF))
            .verticalScroll(rememberScrollState())
            .padding(Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Text(
            text = "Statistik Belajar",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = LeksinPrimary
        )

        if (state.children.isEmpty()) {
            Text("Belum ada profil anak. Tambahkan profil anak untuk melihat statistik.")
            return@Column
        }

        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            state.children.forEach { child ->
                FilterChip(
                    selected = child.id == state.selectedChildId,
                    onClick = { onSelectChild(child.id) },
                    label = { Text(child.nickname) }
                )
            }
        }

        Text(
            text = "Progres ${state.selectedChild?.nickname.orEmpty()}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        val progress = state.selectedProgress

        if (progress == null && state.selectedChildId !in state.progresses) {
            Text(
                text = "Data progres belum tersedia. Muat ulang dashboard untuk mencoba kembali.",
                color = MaterialTheme.colorScheme.error
            )
        } else {
            StatisticRow(
                label = "Level tertinggi",
                value = progress?.highestLevel?.toString() ?: "0"
            )
            StatisticRow(
                label = "Total bintang",
                value = progress?.totalStars?.toString() ?: "0"
            )
            StatisticRow(
                label = "Streak saat ini",
                value = "${progress?.currentStreak ?: 0} hari"
            )
            StatisticRow(
                label = "Streak terpanjang",
                value = "${progress?.longestStreak ?: 0} hari"
            )
        }

        Spacer(Modifier.height(Spacing.sm))

        Text(
            text = "Progres per Mode",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        if (histories.isEmpty()) {
            Text("Belum ada sesi permainan yang tercatat.")
        } else {
            histories.groupBy { it.gameType }.forEach { (gameType, sessions) ->
                val completed = sessions
                    .filter { it.completed }
                    .distinctBy { it.level }
                    .size
                val total = sessions.distinctBy { it.level }.size
                val ratio = if (total > 0) completed.toFloat() / total else 0f

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    shadowElevation = Spacing.xs
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        Text(
                            text = gameType.name.replace('_', ' '),
                            fontWeight = FontWeight.Bold
                        )
                        Text("$completed dari $total stage selesai")
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(Spacing.sm))

        Text(
            text = "Riwayat Sesi",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        histories.sortedByDescending { it.playedAt }.forEach { history ->
            SessionHistoryItem(history)
        }

        state.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun StatisticRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Text(value, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SessionHistoryItem(history: GameHistory) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(Modifier.padding(Spacing.md)) {
            Text(
                text = "${history.gameType.name.replace('_', ' ')} · Level ${history.level}",
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${history.starsEarned} bintang · ${history.attempts} percobaan · ${history.durationSeconds} detik"
            )
            Text(
                text = if (history.completed) "Selesai" else "Belum selesai",
                color = if (history.completed) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
            Text(
                text = history.playedAt,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}