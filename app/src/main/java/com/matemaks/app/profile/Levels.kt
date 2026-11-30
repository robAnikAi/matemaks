package com.matemaks.app.profile

/** Уровень игрока и сколько опыта осталось до следующего. */
data class LevelInfo(
    val level: Int,
    val title: String,
    val xp: Int,
    val intoLevel: Int,
    val levelSize: Int,
) {
    val progress: Float
        get() = if (levelSize <= 0) 0f else (intoLevel.toFloat() / levelSize).coerceIn(0f, 1f)

    val remaining: Int get() = (levelSize - intoLevel).coerceAtLeast(0)
}

/** Пороги опыта: на N-м уровне нужно 100 + 40·(N−1) XP. */
object Levels {

    private val titles = listOf(
        "Новичок",
        "Счётчик",
        "Скорый ум",
        "Мастер счёта",
        "Виртуоз",
        "Гроссмейстер",
    )

    fun sizeOf(level: Int): Int = 100 + 40 * (level.coerceAtLeast(1) - 1)

    fun titleFor(level: Int): String = when {
        level <= 2 -> titles[0]
        level <= 4 -> titles[1]
        level <= 6 -> titles[2]
        level <= 9 -> titles[3]
        level <= 14 -> titles[4]
        else -> titles[5]
    }

    fun infoFor(xp: Int): LevelInfo {
        var remaining = xp.coerceAtLeast(0)
        var level = 1
        while (remaining >= sizeOf(level) && level < 200) {
            remaining -= sizeOf(level)
            level++
        }
        return LevelInfo(
            level = level,
            title = titleFor(level),
            xp = xp.coerceAtLeast(0),
            intoLevel = remaining,
            levelSize = sizeOf(level),
        )
    }
}
