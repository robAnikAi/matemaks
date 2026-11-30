package com.matemaks.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matemaks.app.game.GameViewModel
import com.matemaks.app.math.Attempt
import kotlin.math.roundToInt

@Composable
fun ResultScreen(viewModel: GameViewModel) {
    val result = viewModel.result ?: return

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(22.dp))

        Label("РЕЗУЛЬТАТ · ${result.difficulty.title.uppercase()}")

        Spacer(Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = result.score.toString(),
                fontFamily = Serif,
                fontSize = 92.sp,
                lineHeight = 96.sp,
                color = Ink,
            )
            Text(
                text = "/ 100",
                fontFamily = Mono,
                fontSize = 13.sp,
                color = InkMuted,
                modifier = Modifier.padding(start = 10.dp, bottom = 18.dp),
            )
        }

        Text(
            text = result.verdict,
            fontFamily = Serif,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            color = Ink,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = result.comment,
            fontFamily = Mono,
            fontSize = 11.sp,
            lineHeight = 18.sp,
            color = InkMuted,
        )

        Spacer(Modifier.height(22.dp))
        Rule()
        Spacer(Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            StatCell("ТОЧНОСТЬ", "${result.correctCount}/${result.total}", Modifier.weight(1f))
            VerticalRule()
            StatCell("СРЕДНЕЕ", "${formatSeconds(result.avgSeconds)} с", Modifier.weight(1f))
            VerticalRule()
            StatCell("ТЕМП", "${(result.speed * 100).roundToInt()}%", Modifier.weight(1f))
        }

        Spacer(Modifier.height(14.dp))
        Rule()

        Spacer(Modifier.height(14.dp))
        XpBlock(viewModel)

        Spacer(Modifier.height(20.dp))
        Label("ЗАДАНИЯ")
        Spacer(Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            result.attempts.chunked(6).forEachIndexed { rowIndex, row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEachIndexed { columnIndex, attempt ->
                        TaskCell(
                            number = rowIndex * 6 + columnIndex + 1,
                            attempt = attempt,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(6 - row.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = "Оценка: 70% — точность ответов, 30% — скорость решения.",
            fontFamily = Mono,
            fontSize = 10.sp,
            lineHeight = 16.sp,
            color = InkMuted,
        )

        Spacer(Modifier.height(22.dp))

        PrimaryButton(text = "ЕЩЁ РАЗ") { viewModel.restart() }
        TextAction("НА ГЛАВНУЮ") { viewModel.home() }

        Spacer(Modifier.height(26.dp))
    }
}

@Composable
private fun XpBlock(viewModel: GameViewModel) {
    val level = viewModel.level

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Label("ОПЫТ")
            Spacer(Modifier.height(4.dp))
            Text(
                text = "+${viewModel.lastGain} XP",
                fontFamily = Serif,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                color = Ink,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "УР. ${level.level} · ${level.title}",
                fontFamily = Mono,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Accent,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${level.intoLevel} / ${level.levelSize} XP",
                fontFamily = Mono,
                fontSize = 9.sp,
                color = InkMuted,
            )
        }
    }

    Spacer(Modifier.height(8.dp))
    LevelBar(level.progress)

    viewModel.leveledUpTo?.let { newLevel ->
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Новый уровень: $newLevel · ${viewModel.level.title}",
            fontFamily = Mono,
            fontSize = 10.sp,
            color = Correct,
        )
    }
}

@Composable
private fun StatCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 8.dp)) {
        Text(
            text = label,
            fontFamily = Mono,
            fontSize = 9.sp,
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.SemiBold,
            color = InkMuted,
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = value,
            fontFamily = Serif,
            fontSize = 22.sp,
            lineHeight = 24.sp,
            color = Ink,
        )
    }
}

@Composable
private fun TaskCell(number: Int, attempt: Attempt, modifier: Modifier = Modifier) {
    val background = if (attempt.correct) CorrectTint else WrongTint
    val textColor = if (attempt.correct) Correct else Wrong
    Box(
        modifier
            .height(34.dp)
            .background(background, RoundedCornerShape(8.dp))
            .border(1.dp, textColor.copy(alpha = 0.25f), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = number.toString().padStart(2, '0'),
            fontFamily = Mono,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
        )
    }
}
