package com.leksin.app.ui.screens.child.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leksin.app.R
import com.leksin.app.domain.model.game.GameStageDefinition
import com.leksin.app.ui.components.BackArrowIcon
import com.leksin.app.ui.theme.LeksinPrimary
import com.leksin.app.ui.theme.Spacing

@Composable
fun ChildLevelSelectionScreen(
    stages: List<GameStageDefinition>,
    onBackClick: () -> Unit,
    onStageSelected: (GameStageDefinition) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFDFBEF)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .padding(horizontal = Spacing.xxl, vertical = Spacing.lg),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, LeksinPrimary, CircleShape)
                    .clickable(
                        interactionSource = remember {
                            MutableInteractionSource()
                        },
                        indication = null,
                        onClick = onBackClick,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                BackArrowIcon(
                    tint = LeksinPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFFD5E952)),
            contentAlignment = Alignment.Center,
        ) {
            stages.forEach { stage ->
                PodiumNode(
                    stage = stage,
                    onClick = {
                        if (stage.isUnlocked) {
                            onStageSelected(stage)
                        }
                    },
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
    }
}

@Composable
fun PodiumNode(
    stage: GameStageDefinition,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val xDp = (stage.xOffsetFraction * 140).dp
    val yDp = ((stage.yFraction - 0.5f) * 580).dp

    Box(
        modifier = modifier
            .offset(x = xDp, y = yDp)
            .size(96.dp)
            .clickable(
                enabled = stage.isUnlocked,
                interactionSource = remember {
                    MutableInteractionSource()
                },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(
                id = if (stage.isUnlocked) {
                    R.drawable.thing
                } else {
                    R.drawable.thinglocked
                },
            ),
            contentDescription = "Stage ${stage.label}",
            modifier = Modifier.fillMaxSize(),
        )

        Text(
            text = stage.label,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Black,
                fontSize = 36.sp,
            ),
            color = if (stage.isUnlocked) Color.White else Color.DarkGray,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-8).dp),
        )
    }
}