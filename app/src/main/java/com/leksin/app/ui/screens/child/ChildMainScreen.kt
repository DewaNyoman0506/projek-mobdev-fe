package com.leksin.app.ui.screens.child

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.leksin.app.domain.model.game.GameStage
import com.leksin.app.domain.model.game.GameType
import com.leksin.app.ui.components.LeksinNavItem
import com.leksin.app.ui.components.LeksinNavigationBar
import com.leksin.app.ui.viewmodel.game.GameStageViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import com.leksin.app.ui.screens.child.game.ChildGameStageScreen
import com.leksin.app.ui.screens.child.game.ScanLetterScreen
import com.leksin.app.ui.screens.child.tab.CatCollectionPrefs
import com.leksin.app.ui.screens.child.tab.ChildCollectionsTab
import com.leksin.app.ui.screens.child.tab.ChildHomeTab
import com.leksin.app.ui.screens.child.tab.ChildSettingsTab
import com.leksin.app.ui.screens.child.tab.ChildStreaksTab

@Composable
fun ChildMainScreen(
    modifier: Modifier = Modifier,
    onStartGameSession: (String) -> Unit = {},
    onLogoutClick: () -> Unit = {},
    viewModel: GameStageViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedGameType by remember {
        mutableStateOf<GameType?>(null)
    }
    var selectedStage by remember {
        mutableStateOf<GameStage?>(null)
    }

    LaunchedEffect(selectedGameType) {
        selectedGameType?.let(viewModel::loadStages)
    }

    val navItems = listOf(
        LeksinNavItem("Home", Icons.Filled.Home),
        LeksinNavItem("Collections", Icons.AutoMirrored.Filled.List),
        LeksinNavItem("Streaks", Icons.Filled.DateRange),
        LeksinNavItem("Settings", Icons.Filled.Settings)
    )

    when {
        selectedStage != null -> {
            val stage = selectedStage!!

            when (stage.gameType) {
                GameType.WORD_SCRAMBLE -> {
                    ChildGameStageScreen(
                        stage = stage,
                        modifier = modifier,
                        onBackClick = {
                            selectedStage = null
                        }
                    )
                }

                GameType.HANDWRITING -> {
                    ScanLetterScreen(
                        modifier = modifier,
                        expectedLetter = stage.targetWord.firstOrNull(),
                        instruction = stage.instruction,
                        onBackClick = {
                            selectedStage = null
                        },
                        onCorrect = {
                            CatCollectionPrefs.unlockStage(
                                context,
                                "HANDWRITING_${stage.label}"
                            )
                            StreakManager.recordDailyActivity(context)
                        }
                    )
                }
            }
        }

        selectedGameType != null -> {
            ChildLevelSelectionScreen(
                gameType = selectedGameType!!,
                stages = uiState.stages,
                isLoading = uiState.isLoading,
                errorMessage = uiState.errorMessage,
                onRetry = {
                    viewModel.retry(selectedGameType!!)
                },
                onBackClick = {
                    selectedGameType = null
                },
                onStageSelected = { stage ->
                    selectedStage = stage
                    onStartGameSession(stage.id)
                },
                modifier = modifier
            )
        }

        else -> {
            Column(
                modifier = modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    when (selectedTab) {
                        0 -> ChildHomeTab(
                            onPlayClick = {
                                selectedGameType = GameType.WORD_SCRAMBLE
                            },
                            onScanClick = {
                                selectedGameType = GameType.HANDWRITING
                            }
                        )

                        1 -> ChildCollectionsTab()
                        2 -> ChildStreaksTab()
                        3 -> ChildSettingsTab(
                            onLogoutClick = onLogoutClick
                        )
                    }
                }

                LeksinNavigationBar(
                    items = navItems,
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it }
                )
            }
        }
    }
}