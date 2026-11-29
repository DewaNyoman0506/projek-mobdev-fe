package com.leksin.app.ui.components

import android.os.SystemClock
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.leksin.app.domain.model.OtpStatus
import com.leksin.app.ui.theme.LeksinPrimary
import com.leksin.app.ui.theme.Spacing
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun LeksinOtpVerificationPanel(
    otpCode: String,
    onOtpCodeChange: (String) -> Unit,
    otpStatus: OtpStatus?,
    retryAfterSeconds: Long?,
    isLoading: Boolean,
    errorMessage: String?,
    onVerifyClick: () -> Unit,
    onResendClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var currentTime by remember {
        mutableLongStateOf(SystemClock.elapsedRealtime())
    }

    val resendDeadline = remember(otpStatus, retryAfterSeconds) {
        val backendCooldown = otpStatus?.resendAvailableInSeconds ?: 0L
        val retryCooldown = retryAfterSeconds ?: 0L

        SystemClock.elapsedRealtime() +
                maxOf(backendCooldown, retryCooldown) * 1_000L
    }

    LaunchedEffect(resendDeadline) {
        while (true) {
            currentTime = SystemClock.elapsedRealtime()

            if (currentTime >= resendDeadline) {
                break
            }

            delay(1_000L.milliseconds)
        }
    }

    val remainingMillis = (resendDeadline - currentTime).coerceAtLeast(0L)
    val resendIn = (remainingMillis + 999L) / 1_000L
    val requestLimitReached = otpStatus?.dailyRequestsRemaining == 0

    Column(modifier = modifier) {
        LeksinOtpField(
            value = otpCode,
            onValueChange = onOtpCodeChange,
            isError = errorMessage != null,
            supportingText = errorMessage,
        )

        Spacer(Modifier.height(Spacing.md))

        LeksinPillButton(
            text = if (isLoading) "Memverifikasi..." else "Verifikasi",
            enabled = !isLoading && otpCode.length == 6,
            onClick = onVerifyClick,
        )

        Spacer(Modifier.height(Spacing.sm))

        when {
            requestLimitReached -> {
                Text(
                    text = "Batas permintaan OTP telah tercapai. Coba lagi setelah batas waktu berakhir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            resendIn > 0L -> {
                Text(
                    text = "Kirim ulang tersedia dalam ${formatCooldown(resendIn)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            else -> {
                TextButton(
                    enabled = !isLoading,
                    onClick = onResendClick,
                ) {
                    Text(
                        text = "Tidak menerima OTP? Kirim ulang",
                        color = LeksinPrimary,
                    )
                }
            }
        }
    }
}

private fun formatCooldown(seconds: Long): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60

    return "%02d:%02d".format(minutes, remainingSeconds)
}