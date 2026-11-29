package com.matemaks.app.math

import kotlin.math.abs
import kotlin.random.Random

/** Уровень сложности: набор генераторов, подпись и время на одно задание. */
enum class Difficulty(
    val title: String,
    val subtitle: String,
    val seconds: Int,
) {
    EASY("Лёгкий", "Арифметика в уме: + − · :", 20),
    MEDIUM("Средний", "Уравнения в одно действие", 30),
    HARD("Сложный", "Уравнения в два-три действия", 45),
}

/** Одно задание: текст, верный ответ и разбор по шагам. */
data class Problem(
    val prompt: String,
    val answer: Int,
    val steps: List<String>,
)

object MathEngine {

    const val TASKS = 12

    private const val MINUS = "−"

    fun session(
        difficulty: Difficulty,
        count: Int = TASKS,
        random: Random = Random.Default,
    ): List<Problem> {
        val problems = ArrayList<Problem>(count)
        var guard = 0
        while (problems.size < count && guard < count * 80) {
            guard++
            val problem = when (difficulty) {
                Difficulty.EASY -> easy(random)
                Difficulty.MEDIUM -> medium(random)
                Difficulty.HARD -> hard(random)
            }
            if (problems.none { it.prompt == problem.prompt }) {
                problems += problem
            }
        }
        return problems
    }

    // ---------------------------------------------------------------- утилиты

    private fun n(value: Int): String = if (value < 0) "$MINUS${-value}" else value.toString()

    private fun withSign(value: Int): String = if (value < 0) "$MINUS ${-value}" else "+ $value"

    private fun coef(value: Int, variable: String = "x"): String = when (value) {
        1 -> variable
        -1 -> "$MINUS$variable"
        else -> "${n(value)}$variable"
    }

    private fun oppositeSign(value: Int): String = if (value > 0) MINUS else "+"

    /** Ненулевое целое из диапазона. */
    private fun nonZero(random: Random, from: Int, until: Int): Int {
        var value = random.nextInt(from, until)
        if (value == 0) value = if (from <= -1 && until > 1) -1 else 1
        return value
    }

    // ------------------------------------------------------------------ лёгкий

    private fun easy(random: Random): Problem = when (random.nextInt(5)) {
        0 -> {
            val a = random.nextInt(12, 90)
            val b = random.nextInt(12, 90)
            val sum = a + b
            val tensA = a / 10 * 10
            val tensB = b / 10 * 10
            Problem(
                prompt = "$a + $b",
                answer = sum,
                steps = listOf(
                    "Разложим числа по разрядам: $a = $tensA + ${a - tensA}, $b = $tensB + ${b - tensB}",
                    "Сложим десятки: $tensA + $tensB = ${tensA + tensB}",
                    "Сложим единицы: ${a - tensA} + ${b - tensB} = ${a - tensA + b - tensB}",
                    "Итог: ${tensA + tensB} + ${a - tensA + b - tensB} = $sum",
                ),
            )
        }

        1 -> {
            val b = random.nextInt(12, 60)
            val a = b + random.nextInt(10, 50)
            val diff = a - b
            val tensB = b / 10 * 10
            Problem(
                prompt = "$a $MINUS $b",
                answer = diff,
                steps = listOf(
                    "Вычитаем по частям: $a $MINUS $b = $a $MINUS $tensB $MINUS ${b - tensB}",
                    "$a $MINUS $tensB = ${a - tensB}",
                    "${a - tensB} $MINUS ${b - tensB} = $diff",
                ),
            )
        }

        2 -> {
            val a = random.nextInt(3, 10)
            val b = random.nextInt(3, 10)
            val extra = 10 - b
            Problem(
                prompt = "$a · $b",
                answer = a * b,
                steps = listOf(
                    "Умножим на 10: $a · 10 = ${a * 10}",
                    "Уберём лишнее: $a · $extra = ${a * extra}",
                    "${a * 10} $MINUS ${a * extra} = ${a * b}",
                ),
            )
        }

        3 -> {
            val b = random.nextInt(3, 10)
            val x = random.nextInt(3, 10)
            val c = b * x
            Problem(
                prompt = "$c : $b",
                answer = x,
                steps = listOf(
                    "Ищем число, которое при умножении на $b даёт $c",
                    "По таблице умножения: $b · $x = $c",
                    "Значит, $c : $b = $x",
                ),
            )
        }

        else -> {
            val a = random.nextInt(3, 10)
            val b = random.nextInt(3, 10)
            val product = a * b
            val c = random.nextInt(5, 40)
            if (random.nextBoolean()) {
                Problem(
                    prompt = "$a · $b + $c",
                    answer = product + c,
                    steps = listOf(
                        "Сначала умножение: $a · $b = $product",
                        "Потом сложение: $product + $c = ${product + c}",
                    ),
                )
            } else {
                val minus = random.nextInt(5, product)
                Problem(
                    prompt = "$a · $b $MINUS $minus",
                    answer = product - minus,
                    steps = listOf(
                        "Сначала умножение: $a · $b = $product",
                        "Потом вычитание: $product $MINUS $minus = ${product - minus}",
                    ),
                )
            }
        }
    }

    // ----------------------------------------------------------------- средний

    private fun medium(random: Random): Problem = when (random.nextInt(4)) {
        0 -> {
            val a = random.nextInt(2, 10)
            val x = nonZero(random, -9, 10)
            val b = a * x
            Problem(
                prompt = "${coef(a)} = ${n(b)}",
                answer = x,
                steps = listOf(
                    "Разделим обе части на $a: x = ${n(b)} : $a",
                    "x = ${n(x)}",
                ),
            )
        }

        1 -> {
            val x = nonZero(random, -12, 13)
            val b = nonZero(random, -15, 16)
            val c = x + b
            Problem(
                prompt = "x ${withSign(b)} = ${n(c)}",
                answer = x,
                steps = listOf(
                    "Перенесём ${n(b)} вправо: x = ${n(c)} ${oppositeSign(b)} ${abs(b)}",
                    "x = ${n(x)}",
                ),
            )
        }

        2 -> {
            val a = random.nextInt(2, 10)
            val x = nonZero(random, -9, 10)
            val b = nonZero(random, -12, 13)
            val c = a * x + b
            Problem(
                prompt = "${coef(a)} ${withSign(b)} = ${n(c)}",
                answer = x,
                steps = listOf(
                    "Перенесём ${n(b)} вправо: ${coef(a)} = ${n(c)} ${oppositeSign(b)} ${abs(b)}",
                    "${coef(a)} = ${n(c - b)}",
                    "Разделим обе части на $a: x = ${n(c - b)} : $a",
                    "x = ${n(x)}",
                ),
            )
        }

        else -> {
            val a = random.nextInt(2, 7)
            val quotient = nonZero(random, -8, 9)
            val x = a * quotient
            val b = nonZero(random, -10, 11)
            val c = quotient + b
            Problem(
                prompt = "x : $a ${withSign(b)} = ${n(c)}",
                answer = x,
                steps = listOf(
                    "Перенесём ${n(b)} вправо: x : $a = ${n(c)} ${oppositeSign(b)} ${abs(b)}",
                    "x : $a = ${n(quotient)}",
                    "Умножим обе части на $a: x = ${n(quotient)} · $a",
                    "x = ${n(x)}",
                ),
            )
        }
    }

    // ----------------------------------------------------------------- сложный

    private fun hard(random: Random): Problem = when (random.nextInt(6)) {
        0 -> {
            val a = random.nextInt(2, 7)
            val x = nonZero(random, -8, 9)
            val b = nonZero(random, -9, 10)
            val c = a * (x + b)
            Problem(
                prompt = "$a(x ${withSign(b)}) = ${n(c)}",
                answer = x,
                steps = listOf(
                    "Разделим обе части на $a: x ${withSign(b)} = ${n(x + b)}",
                    "Перенесём ${n(b)} вправо: x = ${n(x + b)} ${oppositeSign(b)} ${abs(b)}",
                    "x = ${n(x)}",
                ),
            )
        }

        1 -> {
            val x = nonZero(random, -8, 9)
            val a = random.nextInt(3, 10)
            val c = random.nextInt(1, a)
            val b = nonZero(random, -12, 13)
            val d = (a - c) * x + b
            Problem(
                prompt = "${coef(a)} ${withSign(b)} = ${coef(c)} ${withSign(d)}",
                answer = x,
                steps = listOf(
                    "Перенесём x влево, числа вправо: ${coef(a)} $MINUS ${coef(c)} = ${n(d)} ${oppositeSign(b)} ${abs(b)}",
                    "${coef(a - c)} = ${n(d - b)}",
                    "Разделим обе части на ${a - c}: x = ${n(d - b)} : ${a - c}",
                    "x = ${n(x)}",
                ),
            )
        }

        2 -> {
            val b = random.nextInt(2, 6)
            val c = nonZero(random, -5, 7)
            val a = nonZero(random, -6, 7)
            val x = b * c - a
            Problem(
                prompt = "(x ${withSign(a)}) : $b = ${n(c)}",
                answer = x,
                steps = listOf(
                    "Умножим обе части на $b: x ${withSign(a)} = ${n(c)} · $b",
                    "x ${withSign(a)} = ${n(b * c)}",
                    "Перенесём ${n(a)} вправо: x = ${n(b * c)} ${oppositeSign(a)} ${abs(a)}",
                    "x = ${n(x)}",
                ),
            )
        }

        3 -> {
            val percent = listOf(10, 20, 25, 50).random(random)
            val base = random.nextInt(1, 10) * 100
            val onePercent = base / 100
            Problem(
                prompt = "$percent% от $base",
                answer = onePercent * percent,
                steps = listOf(
                    "1% — это сотая часть числа: $base : 100 = $onePercent",
                    "Нам нужно $percent%: $onePercent · $percent = ${onePercent * percent}",
                ),
            )
        }

        4 -> {
            val root = random.nextInt(2, 13)
            Problem(
                prompt = "x² = ${root * root}, x > 0",
                answer = root,
                steps = listOf(
                    "Квадрат — это число, умноженное само на себя",
                    "$root · $root = ${root * root}",
                    "x = $root",
                ),
            )
        }

        else -> {
            val x = nonZero(random, -8, 9)
            val a = random.nextInt(3, 9)
            val c = random.nextInt(1, a)
            val d = nonZero(random, -7, 8)
            val b = c * d - (a - c) * x
            Problem(
                prompt = "${coef(a)} ${withSign(b)} = $c(x ${withSign(d)})",
                answer = x,
                steps = listOf(
                    "Раскроем скобки: ${coef(a)} ${withSign(b)} = ${coef(c)} ${withSign(c * d)}",
                    "Перенесём x влево, числа вправо: ${coef(a)} $MINUS ${coef(c)} = ${n(c * d)} ${oppositeSign(b)} ${abs(b)}",
                    "${coef(a - c)} = ${n((a - c) * x)}",
                    "Разделим обе части на ${a - c}: x = ${n(x)}",
                ),
            )
        }
    }
}
