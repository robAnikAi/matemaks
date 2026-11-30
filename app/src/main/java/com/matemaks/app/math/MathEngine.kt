package com.matemaks.app.math

import kotlin.math.abs
import kotlin.random.Random

/** Уровень сложности: набор генераторов, подпись, время на задание и длина сессии. */
enum class Difficulty(
    val title: String,
    val subtitle: String,
    val seconds: Int,
    val tasks: Int,
) {
    EASY("Лёгкий", "Арифметика в уме: + − · :", 20, 15),
    MEDIUM("Средний", "Уравнения в одно действие", 30, 12),
    HARD("Сложный", "Уравнения в два-три действия", 45, 12),
    EXPERT("Эксперт", "Три действия, дроби, пропорции", 40, 10),
    MASTER("Мастер", "Квадратные уравнения и проценты", 50, 8),
}

/** Одно задание: текст, верный ответ и разбор по шагам. */
data class Problem(
    val prompt: String,
    val answer: Int,
    val steps: List<String>,
)

object MathEngine {

    private const val MINUS = "−"

    fun session(
        difficulty: Difficulty,
        count: Int = difficulty.tasks,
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
                Difficulty.EXPERT -> expert(random)
                Difficulty.MASTER -> master(random)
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

    private fun rootFactor(value: Int): String =
        if (value >= 0) "(x $MINUS $value)" else "(x + ${-value})"

    private fun gcd(a: Int, b: Int): Int {
        var x = abs(a)
        var y = abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return if (x == 0) 1 else x
    }

    private fun lcm(a: Int, b: Int): Int = a * b / gcd(a, b)

    /** Ненулевое целое из диапазона. */
    private fun nonZero(random: Random, from: Int, until: Int): Int {
        var value = random.nextInt(from, until)
        if (value == 0) value = if (from <= -1 && until > 1) -1 else 1
        return value
    }

    /** Разложение по десяткам для сложения. */
    private fun additive(a: Int, b: Int): List<String> {
        val tensA = a / 10 * 10
        val tensB = b / 10 * 10
        return listOf(
            "Разложим по разрядам: $a = $tensA + ${a - tensA}, $b = $tensB + ${b - tensB}",
            "Сложим десятки: $tensA + $tensB = ${tensA + tensB}",
            "Сложим единицы: ${a - tensA} + ${b - tensB} = ${a - tensA + b - tensB}",
            "Итог: ${tensA + tensB} + ${a - tensA + b - tensB} = ${a + b}",
        )
    }

    // ------------------------------------------------------------------ лёгкий

    private fun easy(random: Random): Problem = when (random.nextInt(5)) {
        0 -> {
            val a = random.nextInt(12, 90)
            val b = random.nextInt(12, 90)
            Problem(
                prompt = "$a + $b",
                answer = a + b,
                steps = additive(a, b),
            )
        }

        1 -> {
            val b = random.nextInt(12, 60)
            val a = b + random.nextInt(10, 50)
            val tensB = b / 10 * 10
            Problem(
                prompt = "$a $MINUS $b",
                answer = a - b,
                steps = listOf(
                    "Вычитаем по частям: $a $MINUS $b = $a $MINUS $tensB $MINUS ${b - tensB}",
                    "$a $MINUS $tensB = ${a - tensB}",
                    "${a - tensB} $MINUS ${b - tensB} = ${a - b}",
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

    // ---------------------------------------------------------------- эксперт

    private fun expert(random: Random): Problem = when (random.nextInt(6)) {
        0 -> {
            val a = random.nextInt(12, 40)
            val b = random.nextInt(3, 10)
            val c = random.nextInt(12, 60)
            val d = random.nextInt(2, 10)
            val product = a * b
            if (random.nextBoolean()) {
                Problem(
                    prompt = "$a · $b + $c $MINUS $d",
                    answer = product + c - d,
                    steps = listOf(
                        "Сначала умножение: $a · $b = $product",
                        "Прибавим $c: $product + $c = ${product + c}",
                        "Вычтем $d: ${product + c} $MINUS $d = ${product + c - d}",
                    ),
                )
            } else {
                Problem(
                    prompt = "$a · $b $MINUS $c + $d",
                    answer = product - c + d,
                    steps = listOf(
                        "Сначала умножение: $a · $b = $product",
                        "Вычтем $c: $product $MINUS $c = ${product - c}",
                        "Прибавим $d: ${product - c} + $d = ${product - c + d}",
                    ),
                )
            }
        }

        1 -> {
            val a = random.nextInt(3, 12)
            val b = random.nextInt(12, 40)
            val c = random.nextInt(3, 9)
            val d = random.nextInt(2, 20)
            val inner = a + b
            val product = inner * c
            Problem(
                prompt = "($a + $b) · $c $MINUS $d",
                answer = product - d,
                steps = listOf(
                    "Сначала скобки: $a + $b = $inner",
                    "Умножим: $inner · $c = $product",
                    "Вычтем $d: $product $MINUS $d = ${product - d}",
                ),
            )
        }

        2 -> {
            val a = random.nextInt(2, 6)
            var b = random.nextInt(3, 10)
            if (b == a) b += 1
            val common = lcm(a, b)
            val k = random.nextInt(2, 6)
            val x = common * k
            val c = x / a + x / b
            val sum = common / a + common / b
            Problem(
                prompt = "x : $a + x : $b = ${n(c)}",
                answer = x,
                steps = listOf(
                    "Общий знаменатель для $a и $b — это $common",
                    "x : $a = ${common / a}x : $common, x : $b = ${common / b}x : $common",
                    "Слева: ${sum}x : $common = ${n(c)}",
                    "Умножим на $common: ${sum}x = ${n(c * common)}",
                    "x = ${n(c * common)} : $sum = ${n(x)}",
                ),
            )
        }

        3 -> {
            val b = random.nextInt(2, 10)
            val k = random.nextInt(2, 9)
            val a = b * k
            val c = random.nextInt(2, 12)
            val x = k * c
            Problem(
                prompt = "$a : $b = x : $c",
                answer = x,
                steps = listOf(
                    "Произведение крайних равно произведению средних: $a · $c = $b · x",
                    "$a · $c = ${a * c}, значит $b · x = ${a * c}",
                    "x = ${a * c} : $b = $x",
                ),
            )
        }

        4 -> {
            val base = random.nextInt(3, 30) * 100
            val percent = listOf(15, 35, 45, 65, 85, 120).random(random)
            val one = base / 100
            Problem(
                prompt = "$percent% от $base",
                answer = one * percent,
                steps = listOf(
                    "1% — это $one",
                    "Умножим на $percent: $one · $percent = ${one * percent}",
                ),
            )
        }

        else -> {
            val b = random.nextInt(3, 10)
            val c = random.nextInt(2, 9)
            val q = random.nextInt(2, 15)
            val a = c * q
            Problem(
                prompt = "$a · $b : $c",
                answer = q * b,
                steps = listOf(
                    "Сначала разделим $a на $c: $a : $c = $q",
                    "Теперь умножим: $q · $b = ${q * b}",
                ),
            )
        }
    }

    // ----------------------------------------------------------------- мастер

    private fun master(random: Random): Problem = when (random.nextInt(5)) {
        0 -> {
            val r1 = random.nextInt(1, 9)
            var r2 = random.nextInt(1, 9)
            if (r2 == r1) r2 = if (r1 < 9) r1 + 1 else r1 - 1
            val b = r2 - r1
            val c = -r1 * r2
            val linear = when (b) {
                1 -> "+ x"
                -1 -> "$MINUS x"
                else -> "${withSign(b)}x"
            }
            Problem(
                prompt = "x² $linear ${withSign(c)} = 0, x > 0",
                answer = r1,
                steps = listOf(
                    "Теорема Виета: сумма корней ${n(-b)}, произведение ${n(c)}",
                    "Подходят ${n(r1)} и ${n(-r2)}: ${n(r1)} + ${n(-r2)} = ${n(r1 - r2)}, ${n(r1)} · ${n(-r2)} = ${n(c)}",
                    "Разложение: ${rootFactor(r1)}${rootFactor(-r2)} = 0",
                    "Нужен положительный корень: x = ${n(r1)}",
                ),
            )
        }

        1 -> {
            val (discount, num, den) = listOf(
                Triple(20, 4, 5),
                Triple(25, 3, 4),
                Triple(50, 1, 2),
            ).random(random)
            val k = random.nextInt(2, 9)
            val x = den * k
            val value = num * k
            val left = if (num == 1) "x : $den" else "${num}x : $den"
            val steps = mutableListOf(
                "Скидка $discount% — значит, от цены осталось ${100 - discount}%: это $num/$den от x",
                "Умножим обе части на $den: ${if (num == 1) "x" else "${num}x"} = ${n(value * den)}",
            )
            if (num != 1) {
                steps += "Разделим на $num: x = ${n(value * den)} : $num = ${n(x)}"
            }
            Problem(
                prompt = "$left = ${n(value)}",
                answer = x,
                steps = steps,
            )
        }

        2 -> {
            val a = random.nextInt(11, 16)
            val b = random.nextInt(3, 9)
            val square = a * a
            val cube = b * b * b
            Problem(
                prompt = "$a² + $b³",
                answer = square + cube,
                steps = listOf(
                    "$a² — это $a · $a = $square",
                    "$b³ — это $b · $b · $b = $cube",
                    "Сложим: $square + $cube = ${square + cube}",
                ),
            )
        }

        3 -> {
            val (a, b, c) = listOf(
                Triple(2, 3, 6),
                Triple(3, 6, 9),
                Triple(2, 5, 10),
                Triple(4, 6, 12),
                Triple(3, 4, 12),
            ).random(random)
            val common = lcm(lcm(a, b), c)
            val ca = common / a
            val cb = common / b
            val cc = common / c
            val sum = ca + cb + cc
            val k = random.nextInt(2, 6)
            val x = common * k
            val d = sum * k
            Problem(
                prompt = "x : $a + x : $b + x : $c = ${n(d)}",
                answer = x,
                steps = listOf(
                    "Общий знаменатель для $a, $b и $c — это $common",
                    "x : $a = ${ca}x : $common, x : $b = ${cb}x : $common, x : $c = ${cc}x : $common",
                    "Слева: ${sum}x : $common = ${n(d)}",
                    "Умножим на $common: ${sum}x = ${n(d * common)}",
                    "x = ${n(d * common)} : $sum = ${n(x)}",
                ),
            )
        }

        else -> {
            val c = random.nextInt(3, 10)
            val d = random.nextInt(3, 10)
            val divisor = (2..9).filter { c * d % it == 0 }.random(random)
            val a = random.nextInt(12, 31)
            val b = random.nextInt(3, 10)
            val product = a * b
            val quotient = c * d / divisor
            Problem(
                prompt = "$a · $b + $c · $d : $divisor",
                answer = product + quotient,
                steps = listOf(
                    "Сначала умножения: $a · $b = $product, $c · $d = ${c * d}",
                    "Потом деление: ${c * d} : $divisor = $quotient",
                    "Сложим: $product + $quotient = ${product + quotient}",
                ),
            )
        }
    }
}
