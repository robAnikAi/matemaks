package com.matemaks.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matemaks.app.math.Tables
import kotlin.random.Random

@Composable
fun TableScreen() {
    var checking by remember { mutableStateOf(false) }
    var row by remember { mutableStateOf(7) }
    var column by remember { mutableStateOf(8) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TabChip("УЧИТЬ", !checking, Modifier.weight(1f)) { checking = false }
            TabChip("ПРОВЕРКА", checking, Modifier.weight(1f)) { checking = true }
        }

        if (checking) {
            QuizContent()
        } else {
            GridContent(row to column) { a, b ->
                row = a
                column = b
            }
        }
    }
}

@Composable
private fun GridContent(selected: Pair<Int, Int>, onSelect: (Int, Int) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp),
    ) {
        Spacer(Modifier.height(14.dp))

        Text(
            text = "Нажми на клетку — покажу, как посчитать её в уме.",
            fontFamily = Mono,
            fontSize = 10.sp,
            lineHeight = 16.sp,
            color = InkMuted,
        )

        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Spacer(Modifier.width(18.dp))
            Tables.range.forEach { b ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = b.toString(),
                        fontFamily = Mono,
                        fontSize = 10.sp,
                        color = InkMuted,
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        Tables.range.forEach { a ->
            Row(
                Modifier.fillMaxWidth().height(36.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    Modifier.width(18.dp).fillMaxHeight(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = a.toString(),
                        fontFamily = Mono,
                        fontSize = 10.sp,
                        color = InkMuted,
                    )
                }
                Tables.range.forEach { b ->
                    val isSelected = selected.first == a && selected.second == b
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(vertical = 2.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) Ink else PaperTint)
                            .clickable { onSelect(a, b) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = (a * b).toString(),
                            fontFamily = Mono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Paper else Ink,
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }

        Spacer(Modifier.height(16.dp))
        CellDetail(selected.first, selected.second)
        Spacer(Modifier.height(26.dp))
    }
}

@Composable
private fun CellDetail(a: Int, b: Int) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, Hairline, RoundedCornerShape(14.dp))
            .padding(14.dp),
    ) {
        Label("$a · $b")
        Spacer(Modifier.height(2.dp))
        Text(
            text = (a * b).toString(),
            fontFamily = Serif,
            fontSize = 44.sp,
            lineHeight = 48.sp,
            color = Ink,
        )
        Spacer(Modifier.height(8.dp))
        Rule()
        Spacer(Modifier.height(8.dp))
        Tables.hints(a, b).forEachIndexed { index, hint ->
            StepRow(index + 1, hint)
        }
    }
}

@Composable
private fun QuizContent() {
    var a by remember { mutableStateOf(Random.nextInt(2, 10)) }
    var b by remember { mutableStateOf(Random.nextInt(2, 10)) }
    var input by remember { mutableStateOf("") }
    var answered by remember { mutableStateOf(false) }
    var streak by remember { mutableStateOf(0) }
    var bestStreak by remember { mutableStateOf(0) }

    val correct = a * b
    val isRight = input.toIntOrNull() == correct

    fun next() {
        val nextA = Random.nextInt(2, 10)
        val nextB = Random.nextInt(2, 10)
        a = nextA
        b = nextB
        input = ""
        answered = false
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Label("ПРОВЕРКА ТАБЛИЦЫ")
            Text(
                text = "СЕРИЯ $streak · РЕКОРД $bestStreak",
                fontFamily = Mono,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (streak > 0) Correct else InkMuted,
            )
        }

        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$a · $b",
                    fontFamily = Serif,
                    fontSize = 60.sp,
                    lineHeight = 68.sp,
                    textAlign = TextAlign.Center,
                    color = Ink,
                )
                Spacer(Modifier.height(10.dp))
                when {
                    !answered -> {}
                    isRight -> Text(
                        text = "ВЕРНО",
                        fontFamily = Mono,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp,
                        color = Correct,
                    )
                    else -> Text(
                        text = "НЕВЕРНО · $a · $b = $correct",
                        fontFamily = Mono,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp,
                        color = Wrong,
                    )
                }
            }
        }

        if (!answered) {
            AnswerLine(input)
            Spacer(Modifier.height(12.dp))
            Keypad(
                onDigit = { digit ->
                    if (input.length < 3) input = if (input == "0") digit.toString() else input + digit
                },
                onSign = {},
                onBackspace = { input = input.dropLast(1) },
                showSign = false,
            )
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                text = "ПРОВЕРИТЬ",
                enabled = input.isNotEmpty(),
            ) {
                answered = true
                if (isRight) {
                    streak += 1
                    if (streak > bestStreak) bestStreak = streak
                } else {
                    streak = 0
                }
            }
        } else {
            Spacer(Modifier.height(6.dp))
            PrimaryButton(text = "ДАЛЬШЕ") { next() }
        }

        Spacer(Modifier.height(18.dp))
    }
}
