package com.leksin.app.ui.screens.child.game

import android.os.SystemClock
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leksin.app.R
import com.leksin.app.data.local.GameImageMapper
import com.leksin.app.domain.model.game.GameStageDefinition
import com.leksin.app.ui.components.BackArrowIcon
import com.leksin.app.ui.components.LeksinPillButton
import com.leksin.app.ui.screens.child.StreakManager
import com.leksin.app.ui.screens.child.tab.CatCollectionPrefs
import com.leksin.app.ui.theme.LeksinPrimary
import com.leksin.app.ui.theme.Spacing

@Composable
fun ChildGameStageScreen(
    stage: GameStageDefinition,
    onBackClick: () -> Unit,
    onSessionFinished: (
        level: Int,
        durationSeconds: Int,
        attempts: Int,
        starsEarned: Int,
        completed: Boolean,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val targetWord = stage.targetWord.orEmpty().uppercase()
    val letters = stage.scrambledChars.map { it.first() }

    val imageResource = GameImageMapper.getImageResource(
        stage.targetImage
    )

    var hearts by remember(stage.stageId) {
        mutableIntStateOf(3)
    }

    var attempts by remember(stage.stageId) {
        mutableIntStateOf(0)
    }

    var startedAt by remember(stage.stageId) {
        mutableLongStateOf(SystemClock.elapsedRealtime())
    }

    var hasReported by remember(stage.stageId) {
        mutableStateOf(false)
    }

    val selectedTiles = remember(stage.stageId) {
        mutableStateListOf<Int?>().apply {
            repeat(targetWord.length) {
                add(null)
            }
        }
    }

    var feedbackMessage by remember {
        mutableStateOf<String?>(null)
    }

    var showWinDialog by remember {
        mutableStateOf(false)
    }

    var showGameOverDialog by remember {
        mutableStateOf(false)
    }

    fun resetGame() {
        hearts = 3
        attempts = 0
        hasReported = false
        startedAt = SystemClock.elapsedRealtime()
        selectedTiles.indices.forEach {
            selectedTiles[it] = null
        }
        feedbackMessage = null
    }

    fun reportSession(completed: Boolean) {
        if (hasReported || attempts == 0) return

        hasReported = true

        val duration = (
                (SystemClock.elapsedRealtime() - startedAt) / 1_000L
                ).toInt()

        onSessionFinished(
            stage.level,
            duration,
            attempts,
            if (completed) hearts.coerceIn(0, 3) else 0,
            completed,
        )
    }

    fun leaveGame() {
        reportSession(completed = false)
        onBackClick()
    }

    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        Image(
            painter = painterResource(R.drawable.gradien),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    color = Color.White,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(onClick = ::leaveGame),
                        contentAlignment = Alignment.Center,
                    ) {
                        BackArrowIcon(
                            tint = LeksinPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    repeat(3) { index ->
                        Text(
                            text = if (index < hearts) "❤️" else "🖤",
                            fontSize = 24.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(Spacing.xl))

            Surface(
                modifier = Modifier.size(150.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 4.dp,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(imageResource),
                        contentDescription = "Gambar ${stage.targetWord}",
                        modifier = Modifier.size(110.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
            }

            Spacer(Modifier.height(Spacing.xl))

            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                selectedTiles.forEachIndexed { index, tileIndex ->
                    val letter = tileIndex?.let(letters::get)

                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(enabled = letter != null) {
                                selectedTiles[index] = null
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (letter == null) {
                            Color(0xFFD3D3E0)
                        } else {
                            LeksinPrimary
                        },
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = letter?.toString().orEmpty(),
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            feedbackMessage?.let {
                Spacer(Modifier.height(Spacing.sm))

                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(Modifier.height(Spacing.xl))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFFFCE1A3),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(Spacing.md),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    letters.indices.chunked(3).forEach { rowIndices ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                        ) {
                            rowIndices.forEach { tileIndex ->
                                val letter = letters[tileIndex]
                                val isUsed = tileIndex in selectedTiles

                                Surface(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clickable(enabled = !isUsed) {
                                            val emptySlot = selectedTiles.indexOfFirst {
                                                it == null
                                            }

                                            if (emptySlot >= 0) {
                                                selectedTiles[emptySlot] = tileIndex
                                                feedbackMessage = null
                                            }
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isUsed) Color.LightGray else Color.White,
                                    shadowElevation = 2.dp,
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = letter.toString(),
                                            color = LeksinPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 22.sp,
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(Spacing.sm))
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            LeksinPillButton(
                text = "JAWAB!",
                modifier = Modifier.fillMaxWidth(),
                enabled = !hasReported,
                onClick = {
                    val answer = selectedTiles.joinToString("") { index ->
                        index?.let { letters[it].toString() }.orEmpty()
                    }

                    if (answer.length != targetWord.length) {
                        feedbackMessage = "Lengkapi semua huruf!"
                        return@LeksinPillButton
                    }

                    attempts++

                    if (answer.equals(targetWord, ignoreCase = true)) {
                        CatCollectionPrefs.unlockStage(context, stage.stageId)
                        StreakManager.recordDailyActivity(context)
                        reportSession(completed = true)
                        showWinDialog = true
                    } else {
                        hearts--

                        if (hearts <= 0) {
                            reportSession(completed = false)
                            showGameOverDialog = true
                        } else {
                            feedbackMessage = "Belum tepat. Coba lagi!"
                            selectedTiles.indices.forEach {
                                selectedTiles[it] = null
                            }
                        }
                    }
                },
            )
        }
    }

    if (showWinDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Hore! Benar 🎉") },
            text = {
                Text("Kamu berhasil menyusun kata $targetWord.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWinDialog = false
                        onBackClick()
                    },
                ) {
                    Text("Kembali ke Peta")
                }
            },
        )
    }

    if (showGameOverDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Nyawa Habis") },
            text = {
                Text("Jangan menyerah. Kamu bisa mencoba lagi.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showGameOverDialog = false
                        resetGame()
                    },
                ) {
                    Text("Coba Lagi")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showGameOverDialog = false
                        onBackClick()
                    },
                ) {
                    Text("Kembali")
                }
            },
        )
    }
}