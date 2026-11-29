package com.leksin.app.ui.screens.child

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.ui.platform.LocalContext
import com.leksin.app.data.local.GameStageCatalog
import com.leksin.app.domain.model.game.GameStageDefinition
import com.leksin.app.domain.model.game.GameType
import com.leksin.app.ui.components.LeksinNavItem
import com.leksin.app.ui.components.LeksinNavigationBar
import com.leksin.app.ui.screens.child.game.ChildGameStageScreen
import com.leksin.app.ui.screens.child.game.ChildLevelSelectionScreen
import com.leksin.app.ui.screens.child.game.ScanLetterScreen
import com.leksin.app.ui.screens.child.tab.ChildCollectionsTab
import com.leksin.app.ui.screens.child.tab.ChildHomeTab
import com.leksin.app.ui.screens.child.tab.ChildSettingsTab
import com.leksin.app.ui.screens.child.tab.ChildStreaksTab
import com.leksin.app.ui.viewmodel.child.ChildGameViewModel

@Composable
fun ChildMainScreen(
    modifier: Modifier = Modifier,
    onStartGameSession: (String) -> Unit = {},
    onLogoutClick: () -> Unit = {},
    gameViewModel: ChildGameViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val catalog = remember(context) {
        GameStageCatalog(context)
    }

    var selectedTab by remember {
        mutableIntStateOf(0)
    }

    var selectedGameType by remember {
        mutableStateOf(GameType.WORD_SCRAMBLE)
    }

    var showLevelSelection by remember {
        mutableStateOf(false)
    }

    var selectedStage by remember {
        mutableStateOf<GameStageDefinition?>(null)
    }

    val stages = remember(selectedGameType) {
        catalog.getStages(selectedGameType)
    }

    val navItems = listOf(
        LeksinNavItem("Home", Icons.Filled.Home),
        LeksinNavItem("Collections", Icons.AutoMirrored.Filled.List),
        LeksinNavItem("Streaks", Icons.Filled.DateRange),
        LeksinNavItem("Settings", Icons.Filled.Settings),
    )

    when {
        showLevelSelection -> {
            ChildLevelSelectionScreen(
                stages = stages,
                modifier = modifier,
                onBackClick = {
                    showLevelSelection = false
                },
                onStageSelected = { stage ->
                    if (!stage.isUnlocked) return@ChildLevelSelectionScreen

                    selectedStage = stage
                    showLevelSelection = false
                    onStartGameSession(stage.stageId)
                },
            )
        }

        selectedStage != null &&
                selectedGameType == GameType.WORD_SCRAMBLE -> {
            val stage = selectedStage!!

            ChildGameStageScreen(
                stage = stage,
                modifier = modifier,
                onBackClick = {
                    selectedStage = null
                },
                onSessionFinished = { level, duration, attempts, stars, completed ->
                    gameViewModel.recordSession(
                        gameType = GameType.WORD_SCRAMBLE,
                        level = level,
                        durationSeconds = duration,
                        attempts = attempts,
                        starsEarned = stars,
                        completed = completed,
                    )
                },
            )
        }

        selectedStage != null &&
                selectedGameType == GameType.HANDWRITING -> {
            val stage = selectedStage!!

            ScanLetterScreen(
                stage = stage,
                modifier = modifier,
                onBackClick = {
                    selectedStage = null
                },
                onSessionFinished = { level, duration, attempts, stars, completed ->
                    gameViewModel.recordSession(
                        gameType = GameType.HANDWRITING,
                        level = level,
                        durationSeconds = duration,
                        attempts = attempts,
                        starsEarned = stars,
                        completed = completed,
                    )
                },
            )
        }

        else -> {
            Column(
                modifier = modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                ) {
                    when (selectedTab) {
                        0 -> ChildHomeTab(
                            onPlayClick = {
                                selectedGameType = GameType.WORD_SCRAMBLE
                                showLevelSelection = true
                            },
                            onScanClick = {
                                selectedGameType = GameType.HANDWRITING
                                showLevelSelection = true
                            },
                        )

                        1 -> ChildCollectionsTab()

                        2 -> ChildStreaksTab()

                        3 -> ChildSettingsTab(
                            onLogoutClick = onLogoutClick,
                        )
                    }
                }

                LeksinNavigationBar(
                    items = navItems,
                    selectedIndex = selectedTab,
                    onSelect = {
                        selectedTab = it
                    },
                )
            }
        }
    }
}