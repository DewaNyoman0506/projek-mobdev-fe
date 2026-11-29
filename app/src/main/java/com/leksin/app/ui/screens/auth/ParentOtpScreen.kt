package com.leksin.app.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.leksin.app.domain.model.OtpStatus
import com.leksin.app.ui.components.LeksinAuthContainer
import com.leksin.app.ui.components.LeksinHeaderTitle
import com.leksin.app.ui.components.LeksinOtpVerificationPanel
import com.leksin.app.ui.components.LeksinPillButton
import com.leksin.app.ui.components.LeksinPillTextField
import com.leksin.app.ui.theme.LeksinPrimary
import com.leksin.app.ui.theme.Spacing

@Composable
fun ParentOtpScreen(
    modifier: Modifier = Modifier,
    username: String,
    registeredEmail: String,
    otpStatus: OtpStatus?,
    retryAfterSeconds: Long?,
    isLoading: Boolean,
    errorMessage: String?,
    emailChangeMessage: String?,
    onBackClick: () -> Unit,
    onVerifyClick: (String) -> Unit,
    onResendClick: () -> Unit,
    onChangeEmailClick: (String) -> Unit,
) {
    var otpCode by remember { mutableStateOf("") }

    var newEmail by remember(registeredEmail) {
        mutableStateOf(registeredEmail)
    }

    var isChangingEmail by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(emailChangeMessage) {
        if (emailChangeMessage != null) {
            isChangingEmail = false
            otpCode = ""
        }
    }

    LeksinAuthContainer(modifier = modifier) {
        LeksinHeaderTitle(
            title = "Verifikasi Email",
            onBackClick = onBackClick,
        )

        Spacer(Modifier.height(Spacing.md))

        Text(
            text = "Kode verifikasi dikirim ke $registeredEmail untuk akun $username.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(Spacing.xl))

        if (isChangingEmail) {
            LeksinPillTextField(
                value = newEmail,
                onValueChange = { newEmail = it },
                placeholder = "Email baru",
                keyboardType = KeyboardType.Email,
                isError = errorMessage != null,
                supportingText = errorMessage,
            )

            Spacer(Modifier.height(Spacing.md))

            LeksinPillButton(
                text = if (isLoading) "Menyimpan..." else "Simpan Email",
                enabled = !isLoading && newEmail.isNotBlank(),
                onClick = {
                    onChangeEmailClick(newEmail)
                },
            )

            Spacer(Modifier.height(Spacing.md))

            Text(
                text = "Kembali ke verifikasi OTP",
                modifier = Modifier.clickable {
                    isChangingEmail = false
                },
                color = LeksinPrimary,
                fontWeight = FontWeight.Bold,
            )
        } else {
            LeksinOtpVerificationPanel(
                otpCode = otpCode,
                onOtpCodeChange = {
                    otpCode = it
                },
                otpStatus = otpStatus,
                retryAfterSeconds = retryAfterSeconds,
                isLoading = isLoading,
                errorMessage = errorMessage,
                onVerifyClick = {
                    onVerifyClick(otpCode)
                },
                onResendClick = onResendClick,
            )

            Spacer(Modifier.height(Spacing.md))

            Text(
                text = "Email salah? Ubah alamat email",
                modifier = Modifier.clickable(
                    enabled = !isLoading,
                    onClick = {
                        isChangingEmail = true
                    },
                ),
                color = LeksinPrimary,
                fontWeight = FontWeight.Bold,
            )

            if (emailChangeMessage != null) {
                Spacer(Modifier.height(Spacing.sm))

                Text(
                    text = emailChangeMessage,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}