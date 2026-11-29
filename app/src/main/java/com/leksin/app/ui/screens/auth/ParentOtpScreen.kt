package com.leksin.app.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
fun ParentOtpScreen(
    modifier: Modifier = Modifier,
    username: String,
    registeredEmail: String,
    isLoading: Boolean,
    errorMessage: String?,
    emailChangeMessage: String?,
    onBackClick: () -> Unit,
    onVerifyClick: (String) -> Unit,
    onResendClick: () -> Unit,
    onChangeEmailClick: (String) -> Unit,
) {
    var otpCode by remember { mutableStateOf("") }
    var newEmail by remember(registeredEmail) { mutableStateOf(registeredEmail) }
    var isChangingEmail by remember { mutableStateOf(false) }
    var localMessage by remember { mutableStateOf<String?>(null) }

    LeksinAuthContainer(modifier = modifier) {
        LeksinHeaderTitle(
            title = "Verifikasi Email",
            onBackClick = onBackClick
        )

        Spacer(Modifier.height(Spacing.md))

        Text(
            text = "Kode verifikasi dikirim ke email $registeredEmail untuk akun $username.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(Spacing.xl))

        if (isChangingEmail) {
            LeksinPillTextField(
                value = newEmail,
                onValueChange = { newEmail = it },
                placeholder = "Email baru",
                keyboardType = KeyboardType.Email,
                isError = errorMessage != null,
                supportingText = errorMessage
            )

            Spacer(Modifier.height(Spacing.md))

            LeksinPillButton(
                text = if (isLoading) "Menyimpan..." else "Simpan Email",
                enabled = !isLoading && newEmail.isNotBlank(),
                onClick = {
                    localMessage = null
                    onChangeEmailClick(newEmail)
                    isChangingEmail = false
                    otpCode = ""
                }
            )

            Spacer(Modifier.height(Spacing.md))

            Text(
                text = "Kembali ke verifikasi OTP",
                modifier = Modifier.clickable {
                    isChangingEmail = false
                },
                color = LeksinPrimary,
                fontWeight = FontWeight.Bold
            )
        } else {
            LeksinPillTextField(
                value = otpCode,
                onValueChange = {
                    otpCode = it.filter(Char::isDigit).take(6)
                },
                placeholder = "Kode OTP 6 digit",
                keyboardType = KeyboardType.Number,
                isError = errorMessage != null,
                supportingText = errorMessage
            )

            Spacer(Modifier.height(Spacing.md))

            LeksinPillButton(
                text = if (isLoading) "Memverifikasi..." else "Verifikasi",
                enabled = !isLoading && otpCode.length == 6,
                onClick = { onVerifyClick(otpCode) }
            )

            Spacer(Modifier.height(Spacing.md))

            Text(
                text = "Tidak menerima OTP? Kirim ulang",
                modifier = Modifier.clickable(
                    enabled = !isLoading,
                    onClick = onResendClick
                ),
                color = LeksinPrimary,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(Spacing.sm))

            Text(
                text = "Email salah? Ubah alamat email",
                modifier = Modifier.clickable(
                    enabled = !isLoading,
                    onClick = {
                        isChangingEmail = true
                        localMessage = null
                    }
                ),
                color = LeksinPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        localMessage?.let {
            Spacer(Modifier.height(Spacing.sm))
            Text(it, color = MaterialTheme.colorScheme.primary)
        }
    }
}