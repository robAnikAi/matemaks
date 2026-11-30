package com.matemaks.app.math

/** Подсказки к клетке таблицы умножения: как посчитать её в уме. */
object Tables {

    val range: IntRange = 2..9

    fun hints(a: Int, b: Int): List<String> {
        val product = a * b
        val hints = mutableListOf<String>()

        if (a == b) {
            hints += "Квадрат: $a · $a = $product"
        }
        if (b == 9 || a == 9) {
            val other = if (b == 9) a else b
            hints += "Через десяток: 9 · $other = ${other * 10} − $other = ${other * 9}"
        }
        if (b == 5 || a == 5) {
            val other = if (b == 5) a else b
            hints += "На 5: $other · 10 = ${other * 10}, пополам = ${other * 5}"
        }
        if (b % 2 == 0 && b > 2) {
            hints += "Удвоение: $a · $b = $a · ${b / 2} · 2 = ${a * (b / 2)} · 2 = $product"
        }
        if (b % 2 == 1 && b > 1) {
            hints += "Через соседа: $a · $b = $a · ${b - 1} + $a = ${a * (b - 1)} + $a = $product"
        }
        if (b == 8) {
            hints += "Дважды удвоить: $a · 2 = ${a * 2}, ещё раз = ${a * 4}, ещё раз = ${a * 8}"
        }
        hints += "Проверка делением: $product : $a = $b, $product : $b = $a"
        return hints
    }
}
