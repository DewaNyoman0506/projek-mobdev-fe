package com.leksin.app.ui.screens.child

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leksin.app.R
import com.leksin.app.domain.model.game.GameStage
import com.leksin.app.domain.model.game.GameType
import com.leksin.app.ui.components.BackArrowIcon
import com.leksin.app.ui.screens.child.tab.CatCollectionPrefs
import com.leksin.app.ui.theme.LeksinPrimary
import com.leksin.app.ui.theme.Spacing

@Composable
fun ChildLevelSelectionScreen(
    gameType: GameType,
    stages: List<GameStage>,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
    onBackClick: () -> Unit,
    onStageSelected: (GameStage) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val title = when (gameType) {
        GameType.WORD_SCRAMBLE -> "Susun Kata"
        GameType.HANDWRITING -> "Menulis"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFDFBEF))
            .padding(horizontal = Spacing.xl)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBackClick),
                shape = CircleShape,
                color = Color.White
            ) {
                Box(contentAlignment = Alignment.Center) {
                    BackArrowIcon(
                        tint = LeksinPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(Spacing.md))

            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = LeksinPrimary
            )
        }

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(Spacing.xl),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )

                    Spacer(modifier = Modifier.height(Spacing.md))

                    androidx.compose.material3.Button(
                        onClick = onRetry
                    ) {
                        Text("Coba Lagi")
                    }
                }
            }

            stages.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Belum ada level yang tersedia.")
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    itemsIndexed(
                        items = stages,
                        key = { _, stage -> stage.id }
                    ) { index, stage ->
                        val previousStage = stages.getOrNull(index - 1)

                        val unlocked = previousStage == null ||
                                CatCollectionPrefs.isUnlocked(
                                    context,
                                    getUnlockKey(gameType, previousStage)
                                )

                        StageSelectionItem(
                            stage = stage,
                            unlocked = unlocked,
                            onClick = {
                                if (unlocked) {
                                    onStageSelected(stage)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StageSelectionItem(
    stage: GameStage,
    unlocked: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = unlocked,
                onClick = onClick
            ),
        shape = RoundedCornerShape(24.dp),
        color = if (unlocked) Color.White else Color(0xFFE8E8E8),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(
                    id = if (unlocked) {
                        R.drawable.thing
                    } else {
                        R.drawable.thinglocked
                    }
                ),
                contentDescription = null,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.width(Spacing.lg))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Level ${stage.level} · ${stage.label}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (unlocked) LeksinPrimary else Color.Gray
                )

                Spacer(modifier = Modifier.height(Spacing.xs))

                Text(
                    text = stage.instruction,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray
                )
            }

            if (!unlocked) {
                Text(
                    text = "🔒",
                    fontSize = 20.sp
                )
            }
        }
    }
}

private fun getUnlockKey(
    gameType: GameType,
    stage: GameStage
): String {
    return when (gameType) {
        GameType.WORD_SCRAMBLE -> stage.label
        GameType.HANDWRITING -> "HANDWRITING_${stage.label}"
    }
}