package com.leksin.app.ui.screens.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leksin.app.ui.theme.LeksinPrimary
import com.leksin.app.ui.theme.LeksinTheme
import com.leksin.app.ui.theme.Spacing

@Preview(showBackground = true)
@Composable
fun ParentSettingPreview() {
    LeksinTheme {
        ParentSettingTab()
    }
}

@Composable
fun ParentSettingTab(
    modifier: Modifier = Modifier,
    onLogoutClick: () -> Unit = {},
){
    var musicVolume by remember { mutableFloatStateOf(0.7f) }
    var sfxVolume by remember { mutableFloatStateOf(0.9f) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFDFBEF))
            .padding(Spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header title card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = LeksinPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(Spacing.xxl))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = androidx.compose.foundation.BorderStroke(1.5.dp, LeksinPrimary),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.xxl)
            ) {
                Text(
                    text = "Music",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = LeksinPrimary
                )
                Spacer(modifier = Modifier.height(Spacing.xs))
                Slider(
                    value = musicVolume,
                    onValueChange = { musicVolume = it },
                    colors = SliderDefaults.colors(
                        thumbColor = LeksinPrimary,
                        activeTrackColor = LeksinPrimary,
                        inactiveTrackColor = LeksinPrimary.copy(alpha = 0.3f)
                    )
                )

                Spacer(modifier = Modifier.height(Spacing.xl))

                Text(
                    text = "SFX",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = LeksinPrimary
                )
                Spacer(modifier = Modifier.height(Spacing.xs))
                Slider(
                    value = sfxVolume,
                    onValueChange = { sfxVolume = it },
                    colors = SliderDefaults.colors(
                        thumbColor = LeksinPrimary,
                        activeTrackColor = LeksinPrimary,
                        inactiveTrackColor = LeksinPrimary.copy(alpha = 0.3f)
                    )
                )

                Spacer(Modifier.height(Spacing.xxl))

                Button(
                    onClick = onLogoutClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Keluar")
                }
            }
        }
    }
}