package com.matemaks.app.ui

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matemaks.app.R
import com.matemaks.app.game.GameViewModel
import com.matemaks.app.game.Phase
import com.matemaks.app.math.Attempt
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val problem = viewModel.current ?: return
    val limitMs = viewModel.limitMs
    var tick by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }

    LaunchedEffect(viewModel.index, viewModel.phase) {
        tick = SystemClock.elapsedRealtime()
        while (viewModel.phase == Phase.ANSWERING) {
            val now = SystemClock.elapsedRealtime()
            tick = now
            if (now - viewModel.taskStart >= limitMs) {
                viewModel.timeOut()
                break
            }
            delay(50)
        }
    }

    val elapsed = (tick - viewModel.taskStart).coerceIn(0L, limitMs)
    val fraction = 1f - elapsed.toFloat() / limitMs
    val urgent = fraction <= 0.25f
    val secondsLeft = ((limitMs - elapsed + 999L) / 1000L).toInt()

    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Label(
                "ЗАДАНИЕ ${(viewModel.index + 1).toString().padStart(2, '0')} / ${viewModel.problems.size}",
            )
            Text(
                text = "$secondsLeft с",
                fontFamily = Mono,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (urgent) Wrong else InkMuted,
            )
        }

        Spacer(Modifier.height(9.dp))

        Box(Modifier.fillMaxWidth().height(3.dp).background(Ink.copy(alpha = 0.09f))) {
            Box(
                Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(if (urgent) Wrong else Ink),
            )
        }

        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val attempt = viewModel.attempts.lastOrNull()
            if (viewModel.phase == Phase.FEEDBACK && attempt != null) {
                FeedbackPanel(attempt)
            } else {
                Equation(prompt = problem.prompt, hint = if (problem.prompt.contains('x')) "найди x" else null)
            }
        }

        if (viewModel.phase == Phase.ANSWERING) {
            AnswerLine(viewModel.input)
            Spacer(Modifier.height(14.dp))
            Keypad(
                onDigit = viewModel::digit,
                onSign = viewModel::toggleSign,
                onBackspace = viewModel::backspace,
            )
            Spacer(Modifier.height(14.dp))
            PrimaryButton(
                text = "ПРОВЕРИТЬ",
                enabled = viewModel.input.toIntOrNull() != null,
            ) { viewModel.submit() }
        } else {
            PrimaryButton(
                text = if (viewModel.index + 1 >= viewModel.problems.size) "ПОКАЗАТЬ ИТОГ" else "ДАЛЬШЕ",
            ) { viewModel.next() }
        }

        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun Equation(prompt: String, hint: String?) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
    ) {
        val size = when {
            prompt.length > 26 -> 28.sp
            prompt.length > 18 -> 34.sp
            prompt.length > 12 -> 42.sp
            else -> 50.sp
        }
        Text(
            text = prompt,
            fontFamily = Serif,
            fontSize = size,
            lineHeight = size * 1.2f,
            textAlign = TextAlign.Center,
            color = Ink,
        )
        if (hint != null) {
            Spacer(Modifier.height(10.dp))
            Label(hint.uppercase())
        }
    }
}

@Composable
private fun AnswerLine(value: String) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(50.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Label("ОТВЕТ")
            Text(
                text = if (value.isEmpty()) "—" else value.replace('-', '−'),
                fontFamily = Serif,
                fontSize = 34.sp,
                color = if (value.isEmpty()) InkMuted.copy(alpha = 0.45f) else Ink,
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Ink.copy(alpha = 0.18f)))
    }
}

@Composable
private fun Keypad(
    onDigit: (Char) -> Unit,
    onSign: () -> Unit,
    onBackspace: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(listOf('1', '2', '3'), listOf('4', '5', '6'), listOf('7', '8', '9')).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { digit ->
                    KeySurface(Modifier.weight(1f), { onDigit(digit) }) { DigitText(digit) }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KeySurface(Modifier.weight(1f), onSign) {
                Text("±", fontFamily = Mono, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            }
            KeySurface(Modifier.weight(1f), { onDigit('0') }) { DigitText('0') }
            KeySurface(Modifier.weight(1f), onBackspace) {
                Icon(
                    painter = painterResource(R.drawable.ic_backspace),
                    contentDescription = "Стереть",
                    tint = Ink,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun FeedbackPanel(attempt: Attempt) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 4.dp, bottom = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            StatusChip(attempt)
            Text(
                text = "${formatSeconds(attempt.seconds)} с",
                fontFamily = Mono,
                fontSize = 11.sp,
                color = InkMuted,
            )
        }

        Spacer(Modifier.height(16.dp))
        Label("ПРАВИЛЬНЫЙ ОТВЕТ")
        Spacer(Modifier.height(4.dp))
        Text(
            text = attempt.problem.answer.toString().replace('-', '−'),
            fontFamily = Serif,
            fontSize = 44.sp,
            lineHeight = 48.sp,
            color = if (attempt.correct) Correct else Ink,
        )

        if (!attempt.correct) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = when {
                    attempt.timedOut -> "Время вышло, ответ не засчитан"
                    attempt.given == null -> "Ответ не введён"
                    else -> "Твой ответ: ${attempt.given.toString().replace('-', '−')}"
                },
                fontFamily = Mono,
                fontSize = 11.sp,
                color = InkMuted,
            )
            Spacer(Modifier.height(18.dp))
            Label("РАЗБОР")
            Spacer(Modifier.height(6.dp))
            attempt.problem.steps.forEachIndexed { index, step ->
                StepRow(index + 1, step)
            }
        } else {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Засчитано. Дальше — быстрее.",
                fontFamily = Mono,
                fontSize = 11.sp,
                color = InkMuted,
            )
        }
    }
}

@Composable
private fun StatusChip(attempt: Attempt) {
    val label = when {
        attempt.correct -> "ВЕРНО"
        attempt.timedOut -> "ВРЕМЯ ВЫШЛО"
        else -> "НЕВЕРНО"
    }
    val color = if (attempt.correct) Correct else Wrong
    val tint = if (attempt.correct) CorrectTint else WrongTint
    Text(
        text = label,
        fontFamily = Mono,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.4.sp,
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(tint)
            .padding(horizontal = 8.dp, vertical = 5.dp),
    )
}

@Composable
private fun StepRow(index: Int, text: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Text(
            text = index.toString().padStart(2, '0'),
            fontFamily = Mono,
            fontSize = 10.sp,
            color = Accent,
            modifier = Modifier.width(26.dp).padding(top = 4.dp),
        )
        Text(
            text = text,
            fontFamily = Serif,
            fontSize = 17.sp,
            lineHeight = 23.sp,
            color = Ink,
        )
    }
}

fun formatSeconds(seconds: Float): String = String.format(Locale.US, "%.1f", seconds)
