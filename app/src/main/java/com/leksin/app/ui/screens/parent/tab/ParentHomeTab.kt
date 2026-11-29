package com.leksin.app.ui.screens.parent.tab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.leksin.app.domain.model.game.GameHistory
import com.leksin.app.ui.components.LeksinStatCard
import com.leksin.app.ui.components.MeanStarCard
import com.leksin.app.ui.components.MeanTryCard
import com.leksin.app.ui.components.PlayTimeCard
import com.leksin.app.ui.components.StageCard
import com.leksin.app.ui.theme.LeksinPrimary
import com.leksin.app.ui.theme.Spacing
import com.leksin.app.ui.viewmodel.parent.ParentUiState

@Composable
fun ParentHomeTab(
    state: ParentUiState,
    onOpenChildren: () -> Unit,
    modifier: Modifier = Modifier
) {
    val histories = state.allHistory
    val completedStages = histories
        .filter { it.completed }
        .distinctBy { it.gameType to it.level }

    val bestAttempts = histories
        .groupBy { it.gameType to it.level }
        .values
        .mapNotNull { sessions ->
            sessions.filter { it.completed }
                .minWithOrNull(
                    compareByDescending<GameHistory> { it.starsEarned }
                        .thenBy { it.attempts }
                )
        }

    val totalMinutes = histories.sumOf { it.durationSeconds } / 60
    val averageStars = bestAttempts
        .takeIf { it.isNotEmpty() }
        ?.map { it.starsEarned }
        ?.average() ?: 0.0
    val averageAttempts = bestAttempts
        .takeIf { it.isNotEmpty() }
        ?.map { it.attempts }
        ?.average() ?: 0.0
    val currentStreak = state.progresses.values.maxOfOrNull { it.currentStreak } ?: 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFDFBEF))
            .padding(Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.xl)
    ) {
        Text(
            text = "Halo, ${state.parent?.username.orEmpty()}!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = LeksinPrimary
        )

        if (state.children.isEmpty()) {
            LeksinStatCard(
                label = "Belum ada profil anak",
                value = "0",
                unit = "anak terdaftar",
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Tambahkan profil anak agar LEKSIN dapat mencatat dan menampilkan perkembangan belajarnya.",
                style = MaterialTheme.typography.bodyLarge
            )

            Button(
                onClick = onOpenChildren,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Tambahkan Anak")
            }
        } else {
            Text(
                text = "Ringkasan seluruh anak",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                PlayTimeCard(
                    minutes = totalMinutes,
                    modifier = Modifier.weight(1f).aspectRatio(1f)
                )
                StageCard(
                    done = completedStages.size,
                    total = histories.distinctBy { it.gameType to it.level }.size,
                    modifier = Modifier.weight(1f).aspectRatio(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                MeanStarCard(
                    mean = averageStars,
                    modifier = Modifier.weight(1f).aspectRatio(1f)
                )
                MeanTryCard(
                    mean = averageAttempts,
                    modifier = Modifier.weight(1f).aspectRatio(1f)
                )
            }

            LeksinStatCard(
                label = "Streak terpanjang saat ini",
                value = currentStreak.toString(),
                unit = "hari",
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Statistik dihitung dari seluruh sesi permainan yang tercatat. Stage dihitung satu kali per mode dan level.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        state.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }
}