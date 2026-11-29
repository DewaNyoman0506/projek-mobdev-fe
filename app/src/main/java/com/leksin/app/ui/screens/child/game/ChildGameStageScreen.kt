package com.leksin.app.ui.screens.child.game

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leksin.app.R
import com.leksin.app.data.mapper.GameImageMapper
import com.leksin.app.domain.model.game.GameStage
import com.leksin.app.ui.components.BackArrowIcon
import com.leksin.app.ui.components.LeksinPillButton
import com.leksin.app.ui.screens.child.StreakManager
import com.leksin.app.ui.screens.child.tab.CatCollectionPrefs
import com.leksin.app.ui.theme.LeksinPrimary
import com.leksin.app.ui.theme.Spacing

@Composable
fun ChildGameStageScreen(
    stage: GameStage,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val targetWord = stage.targetWord
    val letters = stage.scrambledLetters

    val selectedTileIds = remember(stage.id) {
        mutableStateListOf<Int?>().apply {
            repeat(targetWord.length) {
                add(null)
            }
        }
    }

    var hearts by remember(stage.id) {
        mutableIntStateOf(3)
    }

    var showWinDialog by remember {
        mutableStateOf(false)
    }

    var showGameOverDialog by remember {
        mutableStateOf(false)
    }

    var feedbackMessage by remember {
        mutableStateOf<String?>(null)
    }

    val slotSize = when {
        targetWord.length >= 6 -> 42.dp
        targetWord.length >= 5 -> 48.dp
        else -> 54.dp
    }

    val tileSize = if (letters.size > 6) 44.dp else 50.dp
    val tileFontSize = if (letters.size > 6) 18.sp else 22.sp

    fun clearAnswer() {
        selectedTileIds.indices.forEach { index ->
            selectedTileIds[index] = null
        }
    }

    fun retryStage() {
        hearts = 3
        clearAnswer()
        feedbackMessage = null
        showGameOverDialog = false
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(R.drawable.gradien),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Spacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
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

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { index ->
                        Image(
                            painter = painterResource(
                                if (index < hearts) {
                                    R.drawable.heart
                                } else {
                                    R.drawable.takenheart
                                }
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.lg))

            Text(
                text = "Level ${stage.level}",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = LeksinPrimary
            )

            Text(
                text = stage.instruction,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(Spacing.lg))

            Surface(
                modifier = Modifier.size(150.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(
                            GameImageMapper.getImageResource(stage.targetImage)
                        ),
                        contentDescription = "Gambar target ${stage.targetWord}",
                        modifier = Modifier.size(110.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.lg))

            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                selectedTileIds.forEachIndexed { index, tileId ->
                    val selectedLetter = tileId?.let { letters[it] }

                    Surface(
                        modifier = Modifier.size(slotSize),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedLetter != null) {
                            LeksinPrimary
                        } else {
                            Color(0xFFD3D3E0)
                        },
                        shadowElevation = 2.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(enabled = tileId != null) {
                                    selectedTileIds[index] = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedLetter != null) {
                                Text(
                                    text = selectedLetter.toString(),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            if (feedbackMessage != null) {
                Spacer(modifier = Modifier.height(Spacing.sm))

                Text(
                    text = feedbackMessage.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(Spacing.lg))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFFFCE1A3).copy(alpha = 0.9f),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(Spacing.md),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    letters.indices.chunked(3).forEach { rowIndices ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            rowIndices.forEach { tileIndex ->
                                val isUsed = selectedTileIds.contains(tileIndex)

                                LetterTileItem(
                                    letter = letters[tileIndex],
                                    isUsed = isUsed,
                                    tileSize = tileSize,
                                    fontSize = tileFontSize,
                                    onClick = {
                                        if (!isUsed) {
                                            val emptySlot = selectedTileIds.indexOfFirst {
                                                it == null
                                            }

                                            if (emptySlot >= 0) {
                                                selectedTileIds[emptySlot] = tileIndex
                                                feedbackMessage = null
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            LeksinPillButton(
                text = "JAWAB!",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (selectedTileIds.any { it == null }) {
                        feedbackMessage = "Lengkapi semua huruf!"
                        return@LeksinPillButton
                    }

                    val currentWord = selectedTileIds
                        .mapNotNull { it?.let(letters::get) }
                        .joinToString("")

                    if (currentWord == targetWord) {
                        CatCollectionPrefs.unlockStage(
                            context,
                            stage.label
                        )
                        StreakManager.recordDailyActivity(context)
                        showWinDialog = true
                    } else {
                        hearts--

                        if (hearts <= 0) {
                            showGameOverDialog = true
                        } else {
                            feedbackMessage = "Belum tepat. Coba lagi."
                            clearAnswer()
                        }
                    }
                }
            )
        }
    }

    if (showWinDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text("Hore! Benar 🎉")
            },
            text = {
                Text(
                    "Kamu berhasil menyusun kata $targetWord."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWinDialog = false
                        onBackClick()
                    }
                ) {
                    Text("Kembali ke Level")
                }
            }
        )
    }

    if (showGameOverDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text("Nyawa Habis 💔")
            },
            text = {
                Text("Jangan menyerah. Coba lagi, ya!")
            },
            confirmButton = {
                TextButton(
                    onClick = { retryStage() }
                ) {
                    Text("Coba Lagi")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showGameOverDialog = false
                        onBackClick()
                    }
                ) {
                    Text("Kembali")
                }
            }
        )
    }
}

@Composable
private fun LetterTileItem(
    letter: Char,
    isUsed: Boolean,
    tileSize: Dp,
    fontSize: TextUnit,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(tileSize)
            .clickable(
                enabled = !isUsed,
                onClick = onClick
            ),
        shape = RoundedCornerShape(14.dp),
        color = if (isUsed) Color(0xFFE0E0E0) else Color.White,
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = letter.toString(),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize
                ),
                color = if (isUsed) Color.Gray else LeksinPrimary
            )
        }
    }
}