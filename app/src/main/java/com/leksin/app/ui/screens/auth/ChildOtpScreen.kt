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
import androidx.compose.ui.text.input.KeyboardType
import com.leksin.app.ui.components.LeksinAuthContainer
import com.leksin.app.ui.components.LeksinHeaderTitle
import com.leksin.app.ui.components.LeksinPillButton
import com.leksin.app.ui.components.LeksinPillTextField
import com.leksin.app.ui.theme.LeksinPrimary
import com.leksin.app.ui.theme.Spacing

@Composable
fun ChildOtpScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
    onRequestOtpClick: (String, String) -> Unit,
    onVerifyOtpClick: (String, String, String) -> Unit,
    onEditIdentityClick: () -> Unit,
    isLoading: Boolean = false,
    otpSent: Boolean = false,
    errorMessage: String? = null,
) {
    var parentUsername by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }

    LeksinAuthContainer(modifier = modifier) {
        LeksinHeaderTitle(
            title = "Verifikasi Anak",
            onBackClick = onBackClick
        )

        Spacer(Modifier.height(Spacing.md))

        Text(
            text = if (otpSent) {
                "Masukkan kode OTP yang dikirim ke email Parent."
            } else {
                "Masukkan username Parent dan nickname Anak."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(Spacing.xl))

        if (!otpSent) {
            LeksinPillTextField(
                value = parentUsername,
                onValueChange = { parentUsername = it },
                placeholder = "Username Parent"
            )

            Spacer(Modifier.height(Spacing.md))

            LeksinPillTextField(
                value = nickname,
                onValueChange = { nickname = it },
                placeholder = "Nickname Anak",
                isError = errorMessage != null,
                supportingText = errorMessage
            )

            Spacer(Modifier.height(Spacing.xl))

            LeksinPillButton(
                text = if (isLoading) "Meminta OTP..." else "Minta OTP",
                enabled = !isLoading &&
                        parentUsername.isNotBlank() &&
                        nickname.isNotBlank(),
                onClick = {
                    onRequestOtpClick(parentUsername, nickname)
                }
            )
        } else {
            LeksinPillTextField(
                value = otpCode,
                onValueChange = {
                    otpCode = it.filter(Char::isDigit).take(6)
                },
                placeholder = "Kode OTP",
                keyboardType = KeyboardType.Number,
                isError = errorMessage != null,
                supportingText = errorMessage
            )

            Spacer(Modifier.height(Spacing.md))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Tidak menerima OTP? ",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "Kirim ulang",
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            onRequestOtpClick(parentUsername, nickname)
                        }
                    ),
                    color = LeksinPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(Spacing.md))

            Text(
                text = "Salah memasukkan identitas? Ubah username atau nickname.",
                modifier = Modifier.clickable {
                    otpCode = ""
                    onEditIdentityClick()
                },
                color = LeksinPrimary,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(Spacing.xl))

            LeksinPillButton(
                text = if (isLoading) "Memverifikasi..." else "Verifikasi",
                enabled = !isLoading && otpCode.length == 6,
                onClick = {
                    onVerifyOtpClick(
                        parentUsername,
                        nickname,
                        otpCode
                    )
                }
            )
        }
    }
}