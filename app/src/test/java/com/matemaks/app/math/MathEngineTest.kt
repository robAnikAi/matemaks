package com.matemaks.app.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

class MathEngineTest {

    @Test
    fun sessionsHaveExpectedSizeAndUniquePrompts() {
        Difficulty.entries.forEach { difficulty ->
            repeat(40) { seed ->
                val tasks = MathEngine.session(difficulty, random = Random(seed))
                assertEquals("size for $difficulty", difficulty.tasks.toLong(), tasks.size.toLong())
                assertEquals(tasks.size, tasks.map { it.prompt }.toSet().size)
                tasks.forEach { task ->
                    assertTrue("empty prompt", task.prompt.isNotBlank())
                    assertTrue("no steps for ${task.prompt}", task.steps.isNotEmpty())
                    assertTrue("absurd answer for ${task.prompt}: ${task.answer}", abs(task.answer) < 5000)
                    assertSolved(task)
                }
            }
        }
    }

    @Test
    fun everyGeneratedTaskHoldsForItsAnswer() {
        Difficulty.entries.forEach { difficulty ->
            repeat(80) { seed ->
                MathEngine.session(difficulty, 12, Random(seed)).forEach { task ->
                    assertSolved(task)
                }
            }
        }
    }

    @Test
    fun scoreRewardsAccuracyAndSpeed() {
        val difficulty = Difficulty.MEDIUM
        val limit = difficulty.seconds

        fun attempt(correct: Boolean, seconds: Float) = Attempt(
            problem = Problem("1 + 1", 2, listOf("шаг")),
            given = if (correct) 2 else 3,
            correct = correct,
            seconds = seconds,
            timedOut = false,
        )

        val slowPerfect = Scoring.evaluate(List(12) { attempt(true, limit.toFloat()) }, limit, difficulty)
        assertEquals(70, slowPerfect.score)

        val fastPerfect = Scoring.evaluate(List(12) { attempt(true, 0f) }, limit, difficulty)
        assertEquals(100, fastPerfect.score)

        val halfCorrect = Scoring.evaluate(List(12) { index -> attempt(index % 2 == 0, limit / 2f) }, limit, difficulty)
        assertTrue("half score was ${halfCorrect.score}", halfCorrect.score in 40..70)

        val allWrong = Scoring.evaluate(List(12) { attempt(false, 1f) }, limit, difficulty)
        assertEquals(0, allWrong.score)
    }

    // ------------------------------------------------------------ проверки

    private fun assertSolved(problem: Problem) {
        var prompt = problem.prompt.trim()

        if (prompt.contains("% от")) {
            val match = Regex("""(\d+)% от (\d+)""").find(prompt)
                ?: throw AssertionError("не разобрал проценты: $prompt")
            val percent = match.groupValues[1].toInt()
            val base = match.groupValues[2].toInt()
            assertEquals("$prompt → ${problem.answer}", (base * percent / 100).toLong(), problem.answer.toLong())
            return
        }

        prompt = prompt.replace(", x > 0", "").trim()
        prompt = expandPowers(prompt)

        if (!prompt.contains("=")) {
            val value = Expression(prompt, 0.0).value()
            assertEquals("$prompt → ${problem.answer}", problem.answer.toDouble(), value, 1e-6)
            return
        }

        val sides = prompt.split("=")
        assertEquals("prompt $prompt split into ${sides.size} parts", 2L, sides.size.toLong())
        val left = Expression(sides[0], problem.answer.toDouble()).value()
        val rightSide = Expression(sides[1], problem.answer.toDouble()).value()
        assertEquals("$prompt with x=${problem.answer}: $left vs $rightSide", left, rightSide, 1e-6)
    }

    private fun expandPowers(input: String): String {
        var text = input
        text = Regex("""(\d+|x)\s*²""").replace(text) { "(${it.groupValues[1]}*${it.groupValues[1]})" }
        text = Regex("""(\d+|x)\s*³""").replace(text) { match ->
            val base = match.groupValues[1]
            "($base*$base*$base)"
        }
        return text
    }

    private class Expression(expression: String, private val x: Double) {
        private val tokens = tokenize(expression)
        private var position = 0

        fun value(): Double = expr()

        private fun expr(): Double {
            var result = term()
            while (position < tokens.size && (tokens[position] == "+" || tokens[position] == "-")) {
                val op = tokens[position++]
                val rhs = term()
                result = if (op == "+") result + rhs else result - rhs
            }
            return result
        }

        private fun term(): Double {
            var result = factor()
            while (position < tokens.size && (tokens[position] == "*" || tokens[position] == "/")) {
                val op = tokens[position++]
                val rhs = factor()
                result = if (op == "*") result * rhs else result / rhs
            }
            return result
        }

        private fun factor(): Double {
            if (position >= tokens.size) return 0.0
            val token = tokens[position]
            if (token == "-") {
                position++
                return -factor()
            }
            position++
            return when (token) {
                "(" -> {
                    val inner = expr()
                    if (position < tokens.size && tokens[position] == ")") position++
                    inner
                }
                "x" -> x
                else -> token.toDouble()
            }
        }

        private companion object {
            fun tokenize(input: String): List<String> {
                val text = input
                    .replace("−", "-")
                    .replace("·", "*")
                    .replace(":", "/")
                val out = mutableListOf<String>()
                var i = 0
                while (i < text.length) {
                    val c = text[i]
                    when {
                        c.isWhitespace() -> i++
                        c.isDigit() -> {
                            var j = i
                            while (j < text.length && text[j].isDigit()) j++
                            out.add(text.substring(i, j))
                            i = j
                            val next = text.getOrNull(i)
                            if (next == 'x' || next == '(') out.add("*")
                        }
                        c == 'x' -> {
                            out.add("x")
                            i++
                            if (text.getOrNull(i) == '(' || text.getOrNull(i)?.isDigit() == true) out.add("*")
                        }
                        c == '(' || c == ')' -> {
                            out.add(c.toString())
                            i++
                        }
                        c == '+' || c == '-' || c == '*' || c == '/' -> {
                            out.add(c.toString())
                            i++
                        }
                        else -> i++
                    }
                }
                return out
            }
        }
    }
}
