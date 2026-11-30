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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matemaks.app.game.GameViewModel
import com.matemaks.app.game.HomeTab
import com.matemaks.app.math.Difficulty

@Composable
fun HomeScreen(viewModel: GameViewModel) {
    var editingName by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 22.dp)) {
            Spacer(Modifier.height(20.dp))
            Header(viewModel) { editingName = true }
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HomeTab.entries.forEach { tab ->
                    TabChip(
                        text = tab.title,
                        selected = viewModel.tab == tab,
                        modifier = Modifier.weight(1f),
                    ) { viewModel.openTab(tab) }
                }
            }
            Spacer(Modifier.height(10.dp))
            Rule()
        }

        when (viewModel.tab) {
            HomeTab.PLAY -> PlayTab(viewModel)
            HomeTab.TRAIN -> TrainingScreen()
            HomeTab.TABLE -> TableScreen()
        }
    }

    if (editingName) {
        NicknameDialog(viewModel) { editingName = false }
    }
}

@Composable
private fun Header(viewModel: GameViewModel, onEditName: () -> Unit) {
    val level = viewModel.level

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.size(9.dp).background(Accent))
            Spacer(Modifier.width(8.dp))
            Label("МАТЕМАКС")
        }
        Text(
            text = "УР. ${level.level} · ${level.title.uppercase()}",
            fontFamily = Mono,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            color = Accent,
        )
    }

    Spacer(Modifier.height(16.dp))

    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onEditName),
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text = viewModel.displayName,
            fontFamily = Serif,
            fontSize = 34.sp,
            lineHeight = 38.sp,
            color = Ink,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "ИЗМЕНИТЬ",
            fontFamily = Mono,
            fontSize = 9.sp,
            letterSpacing = 1.2.sp,
            color = InkMuted,
            modifier = Modifier.padding(bottom = 7.dp),
        )
    }

    Spacer(Modifier.height(5.dp))

    Text(
        text = "${level.intoLevel} / ${level.levelSize} XP · до ${level.level + 1} уровня ${level.remaining}",
        fontFamily = Mono,
        fontSize = 10.sp,
        color = InkMuted,
    )

    Spacer(Modifier.height(7.dp))
    LevelBar(level.progress)
}

@Composable
private fun PlayTab(viewModel: GameViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp),
    ) {
        Spacer(Modifier.height(16.dp))

        Text(
            text = "Выбери сложность и держи темп.",
            fontFamily = Serif,
            fontSize = 19.sp,
            lineHeight = 25.sp,
            color = InkMuted,
        )

        Spacer(Modifier.height(16.dp))

        Difficulty.entries.forEach { level ->
            DifficultyRow(
                difficulty = level,
                selected = viewModel.difficulty == level,
                onClick = { viewModel.select(level) },
            )
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(12.dp))

        PrimaryButton(text = "НАЧАТЬ") { viewModel.start() }

        Spacer(Modifier.height(10.dp))

        Text(
            text = "${viewModel.difficulty.tasks} заданий · ${viewModel.difficulty.seconds} с на ответ. " +
                "Ответ вводится кнопками, без клавиатуры.",
            fontFamily = Mono,
            fontSize = 10.sp,
            lineHeight = 16.sp,
            color = InkMuted,
        )

        if (viewModel.best > 0) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Лучший результат: ${viewModel.best} / 100",
                fontFamily = Mono,
                fontSize = 10.sp,
                color = InkMuted,
            )
        }

        Spacer(Modifier.height(26.dp))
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

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${difficulty.seconds} с",
                fontFamily = Mono,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Accent else InkMuted,
            )
            Text(
                text = "${difficulty.tasks} заданий",
                fontFamily = Mono,
                fontSize = 9.sp,
                color = InkMuted,
            )
        }
    }
}

@Composable
private fun NicknameDialog(viewModel: GameViewModel, onClose: () -> Unit) {
    var draft by remember { mutableStateOf(viewModel.nickname) }

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Paper,
        title = {
            Text(
                text = "Как тебя зовут?",
                fontFamily = Serif,
                fontSize = 22.sp,
                color = Ink,
            )
        },
        text = {
            Column {
                Label("ИМЯ · ДО 16 СИМВОЛОВ")
                Spacer(Modifier.height(8.dp))
                BasicTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 16) draft = it },
                    singleLine = true,
                    textStyle = TextStyle(fontFamily = Serif, fontSize = 22.sp, color = Ink),
                    cursorBrush = SolidColor(Accent),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                )
                Rule()
            }
        },
        confirmButton = {
            TextButton(onClick = {
                viewModel.saveNickname(draft)
                onClose()
            }) {
                Text(
                    text = "СОХРАНИТЬ",
                    fontFamily = Mono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Accent,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) {
                Text(
                    text = "ОТМЕНА",
                    fontFamily = Mono,
                    fontSize = 12.sp,
                    color = InkMuted,
                )
            }
        },
    )
}
