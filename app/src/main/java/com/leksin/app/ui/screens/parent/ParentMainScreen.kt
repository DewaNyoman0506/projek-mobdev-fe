package com.leksin.app.ui.screens.parent

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.leksin.app.ui.components.LeksinNavItem
import com.leksin.app.ui.components.LeksinNavigationBar
import com.leksin.app.ui.screens.parent.tab.ParentChildTab
import com.leksin.app.ui.screens.parent.tab.ParentHomeTab
import com.leksin.app.ui.screens.parent.tab.ParentSettingTab
import com.leksin.app.ui.screens.parent.tab.ParentStatisticsTab
import com.leksin.app.ui.viewmodel.parent.ParentViewModel

@Composable
fun ParentMainScreen(
    modifier: Modifier = Modifier,
    onLogoutClick: () -> Unit,
    viewModel: ParentViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var selectedTab by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableIntStateOf(0)
    }

    val navItems = listOf(
        LeksinNavItem("Home", Icons.Filled.Home),
        LeksinNavItem("Statistics", Icons.Filled.PieChart),
        LeksinNavItem("Child", Icons.Filled.ChildCare),
        LeksinNavItem("Settings", Icons.Filled.Settings)
    )

    Column(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
        ) {
            when {
                state.isLoading && state.parent == null -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    when (selectedTab) {
                        0 -> ParentHomeTab(
                            state = state,
                            onOpenChildren = { selectedTab = 2 }
                        )

                        1 -> ParentStatisticsTab(
                            state = state,
                            onSelectChild = viewModel::selectChild
                        )

                        2 -> ParentChildTab(
                            state = state,
                            onCreateChild = viewModel::createChild,
                            onUpdateChild = viewModel::updateChild,
                            onDeleteChild = viewModel::deleteChild
                        )

                        3 -> ParentSettingTab(
                            state = state,
                            onUpdateEmail = viewModel::updateEmail,
                            onUpdateMusicVolume = viewModel::updateMusicVolume,
                            onUpdateSfxVolume = viewModel::updateSfxVolume,
                            onLogoutClick = onLogoutClick,
                        )
                    }
                }
            }
        }

        LeksinNavigationBar(
            items = navItems,
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it }
        )
    }
}