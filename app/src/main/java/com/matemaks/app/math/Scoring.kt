package com.matemaks.app.math

import kotlin.math.roundToInt

/** Одна попытка ответа на задание. */
data class Attempt(
    val problem: Problem,
    val given: Int?,
    val correct: Boolean,
    val seconds: Float,
    val timedOut: Boolean,
)

/** Итог сессии и оценка от 0 до 100. */
data class SessionResult(
    val score: Int,
    val attempts: List<Attempt>,
    val limitSeconds: Int,
    val difficulty: Difficulty,
) {
    val total: Int get() = attempts.size

    val correctCount: Int get() = attempts.count { it.correct }

    val accuracy: Float get() = if (total == 0) 0f else correctCount.toFloat() / total

    val avgSeconds: Float
        get() = if (total == 0) 0f else attempts.sumOf { it.seconds.toDouble() }.toFloat() / total

    /** Средняя доля сэкономленного времени по верным ответам, 0..1. */
    val speed: Float
        get() {
            val solved = attempts.filter { it.correct }
            if (solved.isEmpty()) return 0f
            val sum = solved.sumOf { ((1f - it.seconds / limitSeconds).coerceIn(0f, 1f)).toDouble() }
            return (sum / solved.size).toFloat()
        }

    val verdict: String
        get() = when {
            score >= 90 -> "Безупречно"
            score >= 75 -> "Отлично"
            score >= 60 -> "Хорошо"
            score >= 40 -> "Средне"
            else -> "Нужна практика"
        }

    val comment: String
        get() = when {
            score >= 90 -> "Скорость и точность на уровне. Пора брать сложность выше."
            score >= 75 -> "Уверенный результат. Ещё немного скорости — и будет сотня."
            score >= 60 -> "База есть. Загляни в разбор ошибок и повтори."
            score >= 40 -> "Половина пути. Тренируй те задания, где ошибался."
            else -> "Не спеши: лучше верно и чуть медленнее, чем быстро и мимо."
        }
}

object Scoring {

    private const val ACCURACY_WEIGHT = 0.7f
    private const val SPEED_WEIGHT = 0.3f

    fun evaluate(attempts: List<Attempt>, limitSeconds: Int, difficulty: Difficulty): SessionResult {
        val total = attempts.size
        val correct = attempts.count { it.correct }
        val accuracy = if (total == 0) 0f else correct.toFloat() / total
        val speed = if (correct == 0) {
            0f
        } else {
            attempts.filter { it.correct }
                .map { (1f - it.seconds / limitSeconds).coerceIn(0f, 1f) }
                .average()
                .toFloat()
        }
        val raw = (ACCURACY_WEIGHT * accuracy + SPEED_WEIGHT * speed) * 100f
        return SessionResult(
            score = raw.roundToInt().coerceIn(0, 100),
            attempts = attempts,
            limitSeconds = limitSeconds,
            difficulty = difficulty,
        )
    }
}
