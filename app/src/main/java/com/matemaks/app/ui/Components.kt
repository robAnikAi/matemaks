package com.matemaks.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matemaks.app.R

/** Мелкая типографская сетка на фоне — вместо плоской заливки. */
@Composable
fun PaperBackground(modifier: Modifier = Modifier) {
    val line = Color(0x0D15191C)
    Canvas(modifier) {
        val step = 28.dp.toPx()
        var x = 0f
        while (x <= size.width) {
            drawLine(line, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            x += step
        }
        var y = 0f
        while (y <= size.height) {
            drawLine(line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += step
        }
    }
}

@Composable
fun Label(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = InkMuted,
) {
    Text(
        text = text,
        modifier = modifier,
        fontFamily = Mono,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.6.sp,
        fontWeight = FontWeight.SemiBold,
        color = color,
    )
}

@Composable
fun Rule(modifier: Modifier = Modifier, color: Color = Hairline) {
    Box(modifier.fillMaxWidth().height(1.dp).background(color))
}

@Composable
fun VerticalRule(modifier: Modifier = Modifier, color: Color = Hairline) {
    Box(modifier.width(1.dp).height(34.dp).background(color))
}

@Composable
fun PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val background = if (enabled) Ink else Ink.copy(alpha = 0.22f)
    Box(
        modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontFamily = Mono,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            letterSpacing = 1.6.sp,
            color = Paper,
        )
    }
}

@Composable
fun TextAction(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontFamily = Mono,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            color = InkMuted,
        )
    }
}

@Composable
fun KeySurface(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(PaperTint)
            .border(1.dp, Hairline, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun DigitText(value: Char) {
    Text(
        text = value.toString(),
        fontFamily = Mono,
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        color = Ink,
    )
}

@Composable
fun BackspaceIcon() {
    Icon(
        painter = painterResource(R.drawable.ic_backspace),
        contentDescription = "Стереть",
        tint = Ink,
        modifier = Modifier.size(22.dp),
    )
}

@Composable
fun AnswerLine(value: String, modifier: Modifier = Modifier, label: String = "ОТВЕТ") {
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(50.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Label(label)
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
fun Keypad(
    onDigit: (Char) -> Unit,
    onSign: () -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier,
    showSign: Boolean = true,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(listOf('1', '2', '3'), listOf('4', '5', '6'), listOf('7', '8', '9')).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { digit ->
                    KeySurface(Modifier.weight(1f), { onDigit(digit) }) { DigitText(digit) }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (showSign) {
                KeySurface(Modifier.weight(1f), onSign) {
                    Text(
                        text = "±",
                        fontFamily = Mono,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Ink,
                    )
                }
            }
            KeySurface(Modifier.weight(1f), { onDigit('0') }) { DigitText('0') }
            KeySurface(Modifier.weight(1f), onBackspace) { BackspaceIcon() }
        }
    }
}

@Composable
fun StepRow(index: Int, text: String) {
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

@Composable
fun LevelBar(progress: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(4.dp)
            .background(Ink.copy(alpha = 0.1f), RoundedCornerShape(2.dp)),
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(Accent, RoundedCornerShape(2.dp)),
        )
    }
}

@Composable
fun TabChip(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) Ink else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (selected) Ink else Hairline,
                shape = RoundedCornerShape(10.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontFamily = Mono,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Paper else InkMuted,
        )
    }
}
