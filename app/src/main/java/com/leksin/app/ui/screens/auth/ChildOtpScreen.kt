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
import com.leksin.app.domain.model.OtpStatus
import com.leksin.app.ui.components.LeksinAuthContainer
import com.leksin.app.ui.components.LeksinHeaderTitle
import com.leksin.app.ui.components.LeksinOtpVerificationPanel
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
    otpStatus: OtpStatus? = null,
    retryAfterSeconds: Long? = null,
    errorMessage: String? = null,
) {
    var parentUsername by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }

    LeksinAuthContainer(modifier = modifier) {
        LeksinHeaderTitle(
            title = "Verifikasi Anak",
            onBackClick = onBackClick,
        )

        Spacer(Modifier.height(Spacing.md))

        Text(
            text = if (otpSent) {
                "Masukkan kode OTP yang dikirim ke email Parent."
            } else {
                "Masukkan username Parent dan nama panggilan Anak."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(Spacing.xl))

        if (!otpSent) {
            LeksinPillTextField(
                value = parentUsername,
                onValueChange = { parentUsername = it },
                placeholder = "Username Parent",
            )

            Spacer(Modifier.height(Spacing.md))

            LeksinPillTextField(
                value = nickname,
                onValueChange = { nickname = it },
                placeholder = "Nama Anak",
                isError = errorMessage != null,
                supportingText = errorMessage,
            )

            Spacer(Modifier.height(Spacing.xl))

            LeksinPillButton(
                text = if (isLoading) "Meminta OTP..." else "Minta OTP",
                enabled = !isLoading &&
                        parentUsername.isNotBlank() &&
                        nickname.isNotBlank(),
                onClick = {
                    onRequestOtpClick(parentUsername, nickname)
                },
            )
        } else {
            LeksinOtpVerificationPanel(
                otpCode = otpCode,
                onOtpCodeChange = { otpCode = it },
                otpStatus = otpStatus,
                retryAfterSeconds = retryAfterSeconds,
                isLoading = isLoading,
                errorMessage = errorMessage,
                onVerifyClick = {
                    onVerifyOtpClick(
                        parentUsername,
                        nickname,
                        otpCode,
                    )
                },
                onResendClick = {
                    onRequestOtpClick(parentUsername, nickname)
                },
            )

            Spacer(Modifier.height(Spacing.md))

            Text(
                text = "Salah memasukkan identitas? Ubah username atau nama Anak.",
                modifier = Modifier.clickable {
                    otpCode = ""
                    onEditIdentityClick()
                },
                color = LeksinPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}