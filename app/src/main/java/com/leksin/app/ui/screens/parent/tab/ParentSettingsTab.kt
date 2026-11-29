package com.leksin.app.ui.screens.parent.tab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.leksin.app.ui.theme.Spacing
import com.leksin.app.ui.viewmodel.parent.ParentUiState

@Composable
fun ParentSettingTab(
    state: ParentUiState,
    onUpdateEmail: (String) -> Unit,
    onUpdateMusicVolume: (Float) -> Unit,
    onUpdateSfxVolume: (Float) -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var email by remember(state.parent?.email) {
        mutableStateOf(state.parent?.email.orEmpty())
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(
            text = "Pengaturan Akun",
            style = MaterialTheme.typography.headlineSmall,
        )

        Text(
            text = "Username",
            style = MaterialTheme.typography.labelLarge,
        )

        Text(
            text = state.parent?.username.orEmpty(),
            style = MaterialTheme.typography.bodyLarge,
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email") },
            singleLine = true,
        )

        Button(
            onClick = { onUpdateEmail(email) },
            enabled = email.isNotBlank() &&
                    email != state.parent?.email &&
                    !state.isSubmitting,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Perbarui Email")
        }

        state.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        state.successMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.primary)
        }

        Spacer(Modifier.height(Spacing.md))

        Text("Music", style = MaterialTheme.typography.titleMedium)

        Slider(
            value = state.musicVolume,
            onValueChange = onUpdateMusicVolume,
            valueRange = 0f..1f,
        )

        Text("SFX", style = MaterialTheme.typography.titleMedium)

        Slider(
            value = state.sfxVolume,
            onValueChange = onUpdateSfxVolume,
            valueRange = 0f..1f,
        )

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onLogoutClick,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Keluar")
        }
    }
}