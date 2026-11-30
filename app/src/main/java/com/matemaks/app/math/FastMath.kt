package com.matemaks.app.math

import java.util.Locale

/**
 * Точная дробь: все вычисления идут без плавающих ошибок.
 * Создавать только через [Frac.of], чтобы дробь была сокращена и знак стоял в числителе.
 */
class Frac internal constructor(val n: Long, val d: Long) {

    init {
        require(d > 0L) { "denominator must be positive" }
    }

    override fun equals(other: Any?): Boolean =
        other is Frac && other.n == n && other.d == d

    override fun hashCode(): Int = 31 * n.hashCode() + d.hashCode()

    override fun toString(): String = text()

    operator fun plus(other: Frac): Frac = of(n * other.d + other.n * d, d * other.d)

    operator fun minus(other: Frac): Frac = of(n * other.d - other.n * d, d * other.d)

    operator fun times(other: Frac): Frac = of(n * other.n, d * other.d)

    operator fun div(other: Frac): Frac {
        require(other.n != 0L) { "division by zero" }
        return of(n * other.d, d * other.n)
    }

    operator fun unaryMinus(): Frac = Frac(-n, d)

    val isInteger: Boolean get() = d == 1L

    fun text(): String {
        if (d == 1L) return n.toString().replace('-', '−')
        val scaled = n * 1000L
        if (scaled % d == 0L) {
            val raw = String.format(Locale.US, "%.3f", n.toDouble() / d)
            val trimmed = raw.trimEnd('0').trimEnd('.')
            return trimmed.replace('.', ',')
        }
        return "${n.toString().replace('-', '−')}/$d"
    }

    companion object {
        val ZERO = Frac(0L, 1L)
        val ONE = Frac(1L, 1L)

        fun of(n: Long, d: Long = 1L): Frac {
            require(d != 0L) { "division by zero" }
            var num = n
            var den = d
            if (den < 0L) {
                num = -num
                den = -den
            }
            var a = if (num < 0L) -num else num
            var b = den
            while (b != 0L) {
                val t = a % b
                a = b
                b = t
            }
            val divisor = if (a == 0L) 1L else a
            return Frac(num / divisor, den / divisor)
        }
    }
}

enum class Op(val symbol: String, val precedence: Int, val title: String) {
    PLUS("+", 1, "сложение"),
    MINUS("−", 1, "вычитание"),
    TIMES("·", 2, "умножение"),
    DIVIDE(":", 2, "деление"),
}

sealed interface Expr {
    data class Num(val value: Frac) : Expr
    data class Neg(val of: Expr) : Expr
    data class Bin(val op: Op, val left: Expr, val right: Expr) : Expr
}

class ParseException(message: String) : Exception(message)

/**
 * Разбор и «быстрый» разбор произвольного примера: считает точно и объясняет,
 * каким приёмом пример решается в уме.
 */
object FastMath {

    sealed interface Result {
        data class Solved(val expression: String, val value: String, val steps: List<String>) : Result
        data class Failed(val message: String) : Result
    }

    fun solve(raw: String): Result {
        val input = normalize(raw)
        if (input.isBlank()) {
            return Result.Failed("Напиши пример — например, 47 · 99 или (18 + 24) : 6.")
        }
        val expression = try {
            Parser(input).parse()
        } catch (error: ParseException) {
            return Result.Failed(error.message ?: "Не понял пример.")
        }
        if (countOps(expression) == 0) {
            return Result.Failed("Это просто число. Добавь действие: +, −, · или :.")
        }
        val value = try {
            evaluate(expression)
        } catch (error: ArithmeticException) {
            return Result.Failed("На ноль делить нельзя.")
        }
        val steps = buildList {
            if (countOps(expression) > 1) {
                add("Порядок действий: скобки, затем умножение и деление, потом сложение и вычитание.")
            }
            addAll(describe(expression))
            add("Ответ: ${value.text()}")
        }
        return Result.Solved(expression.render(), value.text(), steps)
    }

    // ---------------------------------------------------------------- разбор

    private fun describe(expression: Expr): List<String> = when {
        expression is Expr.Num -> listOf("Это уже готовое число: ${expression.value.text()}")
        expression is Expr.Bin && expression.left is Expr.Num && expression.right is Expr.Num ->
            singleOperation(expression)
        else -> sequential(expression)
    }

    private fun singleOperation(bin: Expr.Bin): List<String> {
        val left = (bin.left as Expr.Num).value
        val right = (bin.right as Expr.Num).value
        if (left.isInteger && right.isInteger) {
            val trick = tricks(bin.op, left.n, right.n)
            if (trick.isNotEmpty()) return trick
        }
        val value = apply(bin.op, left, right) ?: throw ArithmeticException()
        return listOf("Считаем: ${left.text()} ${bin.op.symbol} ${right.text()} = ${value.text()}")
    }

    private fun sequential(root: Expr): List<String> {
        val steps = ArrayList<String>()
        var current = root
        var guard = 0
        while (guard++ < 16) {
            val reduced = reduceOnce(current) ?: break
            steps += "${reduced.text}. Остаётся: ${reduced.expr.render()}"
            current = reduced.expr
        }
        if (steps.isEmpty()) {
            val value = evaluate(root)
            steps += "Считаем: ${root.render()} = ${value.text()}"
        }
        return steps
    }

    private data class Reduction(val expr: Expr, val text: String)

    private fun reduceOnce(expression: Expr): Reduction? = when (expression) {
        is Expr.Num -> null
        is Expr.Neg -> {
            val inner = expression.of
            if (inner is Expr.Num) {
                Reduction(
                    Expr.Num(-inner.value),
                    "Меняем знак: ${inner.value.text()} → ${(-inner.value).text()}",
                )
            } else {
                null
            }
        }
        is Expr.Bin -> {
            val left = expression.left
            val right = expression.right
            if (left is Expr.Num && right is Expr.Num) {
                val value = apply(expression.op, left.value, right.value) ?: throw ArithmeticException()
                Reduction(
                    Expr.Num(value),
                    "Сначала ${expression.op.title}: ${left.value.text()} ${expression.op.symbol} ${right.value.text()} = ${value.text()}",
                )
            } else {
                val fromLeft = reduceOnce(left)
                if (fromLeft != null) {
                    Reduction(Expr.Bin(expression.op, fromLeft.expr, right), fromLeft.text)
                } else {
                    val fromRight = reduceOnce(right) ?: return null
                    Reduction(Expr.Bin(expression.op, left, fromRight.expr), fromRight.text)
                }
            }
        }
    }

    // ---------------------------------------------------------------- приёмы

    private fun tricks(op: Op, a: Long, b: Long): List<String> = when (op) {
        Op.PLUS -> if (a >= 0 && b >= 0) addTricks(a, b) else emptyList()
        Op.MINUS -> if (a >= 0 && b >= 0 && a >= b) subtractTricks(a, b) else emptyList()
        Op.TIMES -> if (a >= 0 && b >= 0) multiplyTricks(a, b) else emptyList()
        Op.DIVIDE -> if (b > 0) divideTricks(a, b) else emptyList()
    }

    private fun addTricks(a: Long, b: Long): List<String> {
        if (b == 0L) return listOf("Второе слагаемое — ноль: остаётся $a")
        if (a == 0L) return listOf("Первое слагаемое — ноль: остаётся $b")
        val unitsA = (a % 10).toInt()
        val unitsB = (b % 10).toInt()
        if (b >= 10 && unitsB >= 8) {
            val up = b + (10 - unitsB)
            return listOf(
                "Округлим $b до $up: $a + $up = ${a + up}",
                "Прибавили лишние ${up - b}: ${a + up} − ${up - b} = ${a + b}",
            )
        }
        if (a >= 10 && unitsA >= 8) {
            val up = a + (10 - unitsA)
            return listOf(
                "Округлим $a до $up: $up + $b = ${up + b}",
                "Лишние ${up - a} уберём: ${up + b} − ${up - a} = ${a + b}",
            )
        }
        if (unitsB == 0) {
            return listOf("В $b одни десятки: $a + ${b / 10 * 10} = ${a + b}")
        }
        if (unitsA + unitsB >= 10) {
            val round = a + (10 - unitsA)
            return listOf(
                "Доведём $a до круглого $round: $round + $b = ${round + b}",
                "Прибавили лишние ${round - a}: ${round + b} − ${round - a} = ${a + b}",
            )
        }
        val tensA = a / 10 * 10
        val tensB = b / 10 * 10
        return listOf(
            "Разложим: $a = $tensA + $unitsA, $b = $tensB + $unitsB",
            "Десятки: $tensA + $tensB = ${tensA + tensB}",
            "Единицы: $unitsA + $unitsB = ${unitsA + unitsB}",
            "Итог: ${tensA + tensB} + ${unitsA + unitsB} = ${a + b}",
        )
    }

    private fun subtractTricks(a: Long, b: Long): List<String> {
        if (b == 0L) return listOf("Вычитать нечего: остаётся $a")
        val unitsB = (b % 10).toInt()
        if (b >= 10 && unitsB >= 6) {
            val down = b - unitsB
            return listOf(
                "Округлим $b до $down: $a − $down = ${a - down}",
                "Вычли на $unitsB меньше — ответ больше: ${a - down} + $unitsB = ${a - b}",
            )
        }
        val tensB = b / 10 * 10
        if (tensB == 0L) return listOf("По таблице сложения: $a − $b = ${a - b}")
        return listOf(
            "Вычтем десятки: $a − $tensB = ${a - tensB}",
            "Потом единицы: ${a - tensB} − $unitsB = ${a - b}",
        )
    }

    private fun multiplyTricks(a: Long, b: Long): List<String> {
        if (a == 0L || b == 0L) return listOf("Умножение на ноль даёт ноль")
        specialMult(b, a)?.let { return it }
        specialMult(a, b)?.let { return it }
        if (b in 2L..10L) {
            return listOf("По таблице умножения: $b · $a = ${a * b}")
        }
        if (b > 10 && b % 10 == 9L) {
            val up = b + 1
            return listOf(
                "Округлим $b до $up: $a · $up = ${a * up}",
                "Лишние $a уберём: ${a * up} − $a = ${a * b}",
            )
        }
        if (b % 10 == 0L) {
            return listOf(
                "Разложим: $b = ${b / 10} · 10",
                "$a · ${b / 10} = ${a * (b / 10)}, потом ×10: ${a * b}",
            )
        }
        if (b in 11L..99L) {
            val tens = b / 10 * 10
            val units = b % 10
            return listOf(
                "Разложим $b = $tens + $units",
                "$a · $tens = ${a * tens}",
                "$a · $units = ${a * units}",
                "Сложим: ${a * tens} + ${a * units} = ${a * b}",
            )
        }
        return emptyList()
    }

    private fun specialMult(multiplier: Long, other: Long): List<String>? = when (multiplier) {
        5L -> listOf(
            "На 5 — это ×10 и пополам: $other · 10 = ${other * 10}",
            "${other * 10} : 2 = ${other * 5}",
        )
        9L -> listOf("На 9 — это ×10 минус само число: ${other * 10} − $other = ${other * 9}")
        11L -> if (other < 10L) {
            listOf("На 11 однозначное число просто удваивается цифрой: $other$other")
        } else {
            listOf("На 11 — это ×10 плюс само число: ${other * 10} + $other = ${other * 11}")
        }
        15L -> listOf(
            "На 15 — это ×10 плюс половина от этого: ${other * 10} + ${other * 5} = ${other * 15}",
        )
        25L -> listOf("На 25 — это ×100 и :4: ${other * 100} : 4 = ${other * 25}")
        50L -> listOf("На 50 — это ×100 и :2: ${other * 100} : 2 = ${other * 50}")
        99L -> listOf("На 99 — это ×100 минус само число: ${other * 100} − $other = ${other * 99}")
        101L -> listOf("На 101 — это ×100 плюс само число: ${other * 100} + $other = ${other * 101}")
        100L -> listOf("Просто допишем два нуля: $other · 100 = ${other * 100}")
        else -> null
    }

    private fun divideTricks(a: Long, b: Long): List<String> {
        if (a % b != 0L) return emptyList()
        val quotient = a / b
        return when (b) {
            2L -> listOf("Делим пополам: $a : 2 = $quotient")
            5L -> listOf(
                "Делить на 5 — это ×2 и :10: $a · 2 = ${a * 2}",
                "${a * 2} : 10 = $quotient",
            )
            25L -> listOf(
                "Делить на 25 — это ×4 и :100: $a · 4 = ${a * 4}",
                "${a * 4} : 100 = $quotient",
            )
            10L -> listOf("Уберём ноль: $a : 10 = $quotient")
            in 2L..12L -> listOf(
                "По таблице умножения: $b · $quotient = $a",
                "Значит, $a : $b = $quotient",
            )
            else -> listOf(
                "Проверим умножением: $quotient · $b = $a",
                "Значит, $a : $b = $quotient",
            )
        }
    }

    // ---------------------------------------------------------------- счёт

    fun evaluate(expression: Expr): Frac = when (expression) {
        is Expr.Num -> expression.value
        is Expr.Neg -> -evaluate(expression.of)
        is Expr.Bin -> apply(expression.op, evaluate(expression.left), evaluate(expression.right))
            ?: throw ArithmeticException("division by zero")
    }

    private fun apply(op: Op, left: Frac, right: Frac): Frac? = when (op) {
        Op.PLUS -> left + right
        Op.MINUS -> left - right
        Op.TIMES -> left * right
        Op.DIVIDE -> if (right.n == 0L) null else left / right
    }

    private fun countOps(expression: Expr): Int = when (expression) {
        is Expr.Num -> 0
        is Expr.Neg -> countOps(expression.of)
        is Expr.Bin -> 1 + countOps(expression.left) + countOps(expression.right)
    }

    // ---------------------------------------------------------------- запись

    fun Expr.render(parentPrecedence: Int = 0): String = when (this) {
        is Expr.Num -> value.text()
        is Expr.Neg -> {
            val text = "−${of.render(3)}"
            if (parentPrecedence > 2) "($text)" else text
        }
        is Expr.Bin -> {
            val precedence = op.precedence
            val leftText = left.render(precedence)
            val rightText = right.render(
                if (op == Op.MINUS || op == Op.DIVIDE) precedence + 1 else precedence,
            )
            val text = "$leftText ${op.symbol} $rightText"
            if (precedence < parentPrecedence) "($text)" else text
        }
    }

    // ---------------------------------------------------------------- ввод

    fun normalize(raw: String): String = raw
        .replace('−', '-')
        .replace('–', '-')
        .replace('—', '-')
        .replace('×', '*')
        .replace('·', '*')
        .replace('∙', '*')
        .replace('÷', '/')
        .trim()
        .removeSuffix("=")
        .trim()

    private class Parser(private val source: String) {
        private var position = 0

        fun parse(): Expr {
            val expression = expression()
            skip()
            if (position < source.length) {
                throw ParseException("Лишний символ «${source[position]}». Нужны числа, + − · : и скобки.")
            }
            return expression
        }

        private fun expression(): Expr {
            var left = term()
            while (true) {
                skip()
                val symbol = peek() ?: return left
                left = when (symbol) {
                    '+' -> {
                        position++
                        Expr.Bin(Op.PLUS, left, term())
                    }
                    '-' -> {
                        position++
                        Expr.Bin(Op.MINUS, left, term())
                    }
                    else -> return left
                }
            }
        }

        private fun term(): Expr {
            var left = unary()
            while (true) {
                skip()
                val symbol = peek() ?: return left
                val op = when (symbol) {
                    '*', 'x', 'X' -> Op.TIMES
                    '/', ':' -> Op.DIVIDE
                    else -> return left
                }
                position++
                left = Expr.Bin(op, left, unary())
            }
        }

        private fun unary(): Expr {
            skip()
            val symbol = peek() ?: throw ParseException("Пример обрывается на знаке.")
            return when (symbol) {
                '-' -> {
                    position++
                    Expr.Neg(unary())
                }
                '+' -> {
                    position++
                    unary()
                }
                else -> atom()
            }
        }

        private fun atom(): Expr {
            skip()
            val symbol = peek() ?: throw ParseException("Не хватает числа в конце примера.")
            if (symbol == '(') {
                position++
                val inner = expression()
                skip()
                if (peek() != ')') throw ParseException("Не закрыта скобка.")
                position++
                return inner
            }
            if (!symbol.isDigit()) {
                throw ParseException("«$symbol» здесь не к месту. Нужны числа, + − · : и скобки.")
            }
            val start = position
            while (position < source.length && source[position].isDigit()) position++
            val digits = source.substring(start, position)
            if (digits.length > 7) throw ParseException("Слишком большое число: $digits")
            return Expr.Num(Frac.of(digits.toLong()))
        }

        private fun skip() {
            while (position < source.length && source[position].isWhitespace()) position++
        }

        private fun peek(): Char? = if (position < source.length) source[position] else null
    }
}
