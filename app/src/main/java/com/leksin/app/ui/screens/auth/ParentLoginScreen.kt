package com.leksin.app.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.leksin.app.ui.components.LeksinAuthContainer
import com.leksin.app.ui.components.LeksinHeaderTitle
import com.leksin.app.ui.components.LeksinPillButton
import com.leksin.app.ui.components.LeksinPillTextField
import com.leksin.app.ui.theme.LeksinPrimary
import com.leksin.app.ui.theme.Spacing

@Composable
fun ParentLoginScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onLoginClick: (username: String, password: String) -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LeksinAuthContainer(modifier = modifier) {
        LeksinHeaderTitle(
            title = "Log In",
            onBackClick = onBackClick
        )

        Spacer(Modifier.height(Spacing.xs))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Belum memiliki akun? ",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Daftar",
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onNavigateToRegister
                ),
                color = LeksinPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(Spacing.xl))

        LeksinPillTextField(
            value = username,
            onValueChange = { username = it },
            placeholder = "Username",
            isError = errorMessage != null
        )

        Spacer(Modifier.height(Spacing.md))

        LeksinPillTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = "Password",
            isPassword = true,
            isError = errorMessage != null,
            supportingText = errorMessage
        )

        Spacer(Modifier.height(Spacing.xl))

        LeksinPillButton(
            text = if (isLoading) "Loading..." else "Masuk",
            enabled = !isLoading &&
                    username.isNotBlank() &&
                    password.isNotBlank(),
            onClick = { onLoginClick(username, password) }
        )
    }
}