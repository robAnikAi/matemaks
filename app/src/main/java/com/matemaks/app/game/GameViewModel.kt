package com.matemaks.app.game

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.matemaks.app.math.Attempt
import com.matemaks.app.math.Difficulty
import com.matemaks.app.math.MathEngine
import com.matemaks.app.math.Problem
import com.matemaks.app.math.Scoring
import com.matemaks.app.math.SessionResult

enum class Screen { HOME, PLAY, RESULT }

enum class Phase { ANSWERING, FEEDBACK }

class GameViewModel : ViewModel() {

    var screen by mutableStateOf(Screen.HOME)
        private set

    var difficulty by mutableStateOf(Difficulty.EASY)
        private set

    var problems by mutableStateOf<List<Problem>>(emptyList())
        private set

    var index by mutableStateOf(0)
        private set

    var input by mutableStateOf("")
        private set

    var phase by mutableStateOf(Phase.ANSWERING)
        private set

    var attempts by mutableStateOf<List<Attempt>>(emptyList())
        private set

    var taskStart by mutableStateOf(SystemClock.elapsedRealtime())
        private set

    var result by mutableStateOf<SessionResult?>(null)
        private set

    val current: Problem? get() = problems.getOrNull(index)

    val limitMs: Long get() = difficulty.seconds * 1000L

    fun select(value: Difficulty) {
        if (screen == Screen.HOME) difficulty = value
    }

    fun start() {
        problems = MathEngine.session(difficulty)
        index = 0
        input = ""
        attempts = emptyList()
        result = null
        phase = Phase.ANSWERING
        taskStart = SystemClock.elapsedRealtime()
        screen = Screen.PLAY
    }

    fun digit(value: Char) {
        if (phase != Phase.ANSWERING) return
        if (input.filter { it.isDigit() }.length >= 4) return
        input = when (input) {
            "" -> value.toString()
            "0" -> value.toString()
            "-0" -> "-$value"
            else -> input + value
        }
    }

    fun toggleSign() {
        if (phase != Phase.ANSWERING) return
        input = when {
            input.startsWith("-") -> input.substring(1)
            input.isEmpty() -> "-"
            else -> "-$input"
        }
    }

    fun backspace() {
        if (phase != Phase.ANSWERING) return
        input = input.dropLast(1)
    }

    fun submit() {
        if (phase != Phase.ANSWERING) return
        val value = input.toIntOrNull() ?: return
        record(value, timedOut = false)
    }

    fun timeOut() {
        if (phase != Phase.ANSWERING) return
        record(null, timedOut = true)
    }

    private fun record(value: Int?, timedOut: Boolean) {
        val problem = current ?: return
        val elapsed = (SystemClock.elapsedRealtime() - taskStart).coerceAtLeast(0L) / 1000f
        val limit = difficulty.seconds.toFloat()
        attempts = attempts + Attempt(
            problem = problem,
            given = value,
            correct = value != null && value == problem.answer,
            seconds = if (timedOut) limit else elapsed.coerceIn(0f, limit),
            timedOut = timedOut,
        )
        phase = Phase.FEEDBACK
    }

    fun next() {
        if (index + 1 >= problems.size) {
            result = Scoring.evaluate(attempts, difficulty.seconds, difficulty)
            screen = Screen.RESULT
            return
        }
        index += 1
        input = ""
        phase = Phase.ANSWERING
        taskStart = SystemClock.elapsedRealtime()
    }

    fun restart() = start()

    fun home() {
        screen = Screen.HOME
    }
}
