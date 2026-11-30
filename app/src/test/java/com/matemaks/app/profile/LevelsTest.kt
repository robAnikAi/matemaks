package com.matemaks.app.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelsTest {

    @Test
    fun levelUpHappensExactlyAtTheThreshold() {
        var total = 0
        for (level in 1..12) {
            assertTrue(Levels.sizeOf(level) > 0)
            total += Levels.sizeOf(level)
            assertEquals(level + 1, Levels.infoFor(total).level)
            assertEquals(0, Levels.infoFor(total).intoLevel)
            assertEquals(level, Levels.infoFor(total - 1).level)
            assertEquals(Levels.sizeOf(level) - 1, Levels.infoFor(total - 1).intoLevel)
        }
    }

    @Test
    fun firstLevelStartsEmpty() {
        val info = Levels.infoFor(0)
        assertEquals(1, info.level)
        assertEquals("Новичок", info.title)
        assertEquals(0f, info.progress, 0.001f)
        assertEquals(Levels.sizeOf(1), info.remaining)
    }

    @Test
    fun progressStaysInRange() {
        listOf(0, 40, 99, 100, 240, 640, 5000).forEach { xp ->
            val info = Levels.infoFor(xp)
            assertTrue(info.progress in 0f..1f)
            assertTrue(info.remaining >= 0)
            assertTrue(info.level >= 1)
            assertTrue(info.title.isNotBlank())
        }
    }
}
