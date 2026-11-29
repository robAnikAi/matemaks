package com.matemaks.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matemaks.app.game.GameViewModel
import com.matemaks.app.math.Difficulty
import com.matemaks.app.math.MathEngine

@Composable
fun HomeScreen(viewModel: GameViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(26.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.size(9.dp).background(Accent))
            Spacer(Modifier.width(8.dp))
            Label("ТРЕНАЖЁР · ${MathEngine.TASKS} ЗАДАНИЙ")
        }

        Spacer(Modifier.height(26.dp))

        Text(
            text = "Матемакс",
            fontFamily = Serif,
            fontSize = 58.sp,
            lineHeight = 62.sp,
            letterSpacing = (-1.5).sp,
            color = Ink,
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Считай в уме.\nДержи темп.",
            fontFamily = Serif,
            fontSize = 24.sp,
            lineHeight = 30.sp,
            color = InkMuted,
        )

        Spacer(Modifier.height(26.dp))
        Rule()
        Spacer(Modifier.height(18.dp))

        Label("СЛОЖНОСТЬ")
        Spacer(Modifier.height(12.dp))

        Difficulty.entries.forEach { level ->
            DifficultyRow(
                difficulty = level,
                selected = viewModel.difficulty == level,
                onClick = { viewModel.select(level) },
            )
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(18.dp))

        PrimaryButton(text = "НАЧАТЬ") { viewModel.start() }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Ответ вводится кнопками. Время на задание: ${viewModel.difficulty.seconds} с.",
            fontFamily = Mono,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            color = InkMuted,
        )

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun DifficultyRow(
    difficulty: Difficulty,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) AccentTint else Paper.copy(alpha = 0f))
            .border(
                width = 1.dp,
                color = if (selected) Accent else Hairline,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.border(1.dp, if (selected) Accent else Hairline, CircleShape).size(16.dp)) {}

        Column(Modifier.weight(1f)) {
            Text(
                text = difficulty.title,
                fontFamily = Serif,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                color = Ink,
            )
            Text(
                text = difficulty.subtitle,
                fontFamily = Mono,
                fontSize = 10.sp,
                lineHeight = 15.sp,
                color = InkMuted,
            )
        }

        Text(
            text = "${difficulty.seconds} с",
            fontFamily = Mono,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Accent else InkMuted,
        )
    }
}
