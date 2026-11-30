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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matemaks.app.math.FastMath
import com.matemaks.app.math.Technique
import com.matemaks.app.math.Techniques

@Composable
fun TrainingScreen() {
    var open by remember { mutableStateOf<Int?>(null) }
    var query by remember { mutableStateOf("") }
    var outcome by remember { mutableStateOf<FastMath.Result?>(null) }
    val focus = LocalFocusManager.current

    fun solve() {
        outcome = FastMath.solve(query)
        focus.clearFocus()
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp),
    ) {
        Spacer(Modifier.height(16.dp))

        Text(
            text = "Приёмы, которые заменяют счёт в столбик.",
            fontFamily = Serif,
            fontSize = 19.sp,
            lineHeight = 25.sp,
            color = InkMuted,
        )

        Spacer(Modifier.height(14.dp))
        Label("ПРИЁМЫ · ${Techniques.all.size}")
        Spacer(Modifier.height(10.dp))

        Techniques.all.forEachIndexed { index, technique ->
            TechniqueCard(
                number = index + 1,
                technique = technique,
                expanded = open == index,
                onToggle = { open = if (open == index) null else index },
            )
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(14.dp))
        Rule()
        Spacer(Modifier.height(16.dp))

        Label("СВОЙ ПРИМЕР")
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Напиши любой пример из чисел, скобок и знаков + − · : — разберу его по действиям " +
                "и покажу, как посчитать в уме.",
            fontFamily = Mono,
            fontSize = 10.sp,
            lineHeight = 16.sp,
            color = InkMuted,
        )

        Spacer(Modifier.height(10.dp))

        BasicTextField(
            value = query,
            onValueChange = { query = it.take(40) },
            singleLine = true,
            textStyle = TextStyle(fontFamily = Serif, fontSize = 26.sp, color = Ink),
            cursorBrush = SolidColor(Accent),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { solve() }),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Column {
                    Row(
                        Modifier.fillMaxWidth().height(44.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = "например, 47 · 99",
                                fontFamily = Serif,
                                fontSize = 26.sp,
                                color = InkMuted.copy(alpha = 0.5f),
                            )
                        }
                        inner()
                    }
                    Rule(color = Ink.copy(alpha = 0.25f))
                }
            },
        )

        Spacer(Modifier.height(12.dp))

        PrimaryButton(text = "РАЗОБРАТЬ", enabled = query.isNotBlank()) { solve() }

        outcome?.let { value ->
            Spacer(Modifier.height(18.dp))
            Outcome(value)
        }

        Spacer(Modifier.height(26.dp))
    }
}

@Composable
private fun TechniqueCard(
    number: Int,
    technique: Technique,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (expanded) PaperTint else Paper.copy(alpha = 0f))
            .border(
                width = 1.dp,
                color = if (expanded) Accent else Hairline,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onToggle)
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Label(
                text = "${number.toString().padStart(2, '0')} · ${technique.tag}",
                color = if (expanded) Accent else InkMuted,
            )
            Text(
                text = if (expanded) "СВЕРНУТЬ" else "РАЗБОР",
                fontFamily = Mono,
                fontSize = 9.sp,
                letterSpacing = 1.2.sp,
                color = InkMuted,
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = technique.title,
            fontFamily = Serif,
            fontSize = 21.sp,
            lineHeight = 25.sp,
            color = Ink,
        )

        Spacer(Modifier.height(3.dp))

        Text(
            text = technique.rule,
            fontFamily = Mono,
            fontSize = 10.sp,
            lineHeight = 16.sp,
            color = InkMuted,
        )

        if (expanded) {
            Spacer(Modifier.height(10.dp))
            Rule()
            Spacer(Modifier.height(10.dp))
            Text(
                text = technique.example,
                fontFamily = Serif,
                fontSize = 28.sp,
                lineHeight = 32.sp,
                color = Ink,
            )
            Spacer(Modifier.height(6.dp))
            technique.steps.forEachIndexed { index, step ->
                StepRow(index + 1, step)
            }
        }
    }
}

@Composable
private fun Outcome(outcome: FastMath.Result) {
    when (outcome) {
        is FastMath.Result.Failed -> {
            Text(
                text = outcome.message,
                fontFamily = Serif,
                fontSize = 18.sp,
                lineHeight = 25.sp,
                color = Wrong,
            )
        }

        is FastMath.Result.Solved -> {
            Text(
                text = outcome.expression,
                fontFamily = Serif,
                fontSize = 19.sp,
                lineHeight = 24.sp,
                color = InkMuted,
            )
            Text(
                text = "= ${outcome.value}",
                fontFamily = Serif,
                fontSize = 46.sp,
                lineHeight = 52.sp,
                color = Ink,
            )
            Spacer(Modifier.height(6.dp))
            Rule()
            Spacer(Modifier.height(10.dp))
            Label("КАК СЧИТАТЬ БЫСТРО", color = Accent)
            Spacer(Modifier.height(4.dp))
            outcome.steps.forEachIndexed { index, step ->
                StepRow(index + 1, step)
            }
        }
    }
}
