package com.leksin.app.ui.screens.auth

import android.os.SystemClock
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.leksin.app.domain.model.OtpStatus
import com.leksin.app.ui.components.LeksinAuthContainer
import com.leksin.app.ui.components.LeksinHeaderTitle
import com.leksin.app.ui.components.LeksinPillButton
import com.leksin.app.ui.components.LeksinPillTextField
import com.leksin.app.ui.theme.LeksinPrimary
import com.leksin.app.ui.theme.Spacing
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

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
    var isChangingEmail by remember { mutableStateOf(false) }
    var currentTime by remember {
        mutableLongStateOf(SystemClock.elapsedRealtime())
    }

    val expiryDeadline = remember(otpStatus) {
        SystemClock.elapsedRealtime() +
                (otpStatus?.expiresInSeconds ?: 0L) * 1_000L
    }

    val resendDeadline = remember(otpStatus, retryAfterSeconds) {
        val backendCooldown = otpStatus?.resendAvailableInSeconds ?: 0L
        val ipCooldown = retryAfterSeconds ?: 0L

        SystemClock.elapsedRealtime() +
                maxOf(backendCooldown, ipCooldown) * 1_000L
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = SystemClock.elapsedRealtime()
            delay(1_000.milliseconds)
        }
    }

    LaunchedEffect(emailChangeMessage) {
        if (emailChangeMessage != null) {
            isChangingEmail = false
            otpCode = ""
        }
    }

    val expiresIn = remainingSeconds(expiryDeadline, currentTime)
    val resendIn = remainingSeconds(resendDeadline, currentTime)
    val attemptsRemaining = otpStatus?.attemptsRemaining ?: 0
    val dailyRequestsRemaining = otpStatus?.dailyRequestsRemaining ?: 0

    val canVerify = !isLoading &&
            otpCode.length == 6 &&
            attemptsRemaining > 0 &&
            expiresIn > 0

    val canResend = !isLoading &&
            resendIn == 0L &&
            dailyRequestsRemaining > 0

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
            LeksinPillTextField(
                value = otpCode,
                onValueChange = {
                    otpCode = it.filter(Char::isDigit).take(6)
                },
                placeholder = "Kode OTP 6 digit",
                keyboardType = KeyboardType.Number,
                isError = errorMessage != null,
                supportingText = errorMessage,
            )

            Spacer(Modifier.height(Spacing.md))

            Text(
                text = when {
                    expiresIn > 0 ->
                        "Kode berlaku selama ${formatDuration(expiresIn)}"

                    else -> "Kode OTP telah kedaluwarsa"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = "Sisa percobaan: $attemptsRemaining",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = "Sisa permintaan OTP hari berjalan: $dailyRequestsRemaining",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Spacing.md))

            LeksinPillButton(
                text = if (isLoading) "Memverifikasi..." else "Verifikasi",
                enabled = canVerify,
                onClick = {
                    onVerifyClick(otpCode)
                },
            )

            Spacer(Modifier.height(Spacing.md))

            val resendLabel = when {
                dailyRequestsRemaining <= 0 ->
                    "Kuota OTP habis"

                resendIn > 0 ->
                    "Kirim ulang dalam ${formatDuration(resendIn)}"

                else ->
                    "Tidak menerima OTP? Kirim ulang"
            }

            Text(
                text = resendLabel,
                modifier = Modifier.clickable(
                    enabled = canResend,
                    onClick = {
                        onResendClick()
                    },
                ),
                color = if (canResend) {
                    LeksinPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                fontWeight = FontWeight.Bold,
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

private fun remainingSeconds(
    deadline: Long,
    currentTime: Long,
): Long {
    val remainingMillis = (deadline - currentTime).coerceAtLeast(0L)
    return (remainingMillis + 999L) / 1_000L
}

private fun formatDuration(seconds: Long): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60

    return "%02d:%02d".format(minutes, remainingSeconds)
}