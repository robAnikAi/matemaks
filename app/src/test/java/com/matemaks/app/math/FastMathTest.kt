package com.matemaks.app.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FastMathTest {

    private fun value(input: String): String {
        val result = FastMath.solve(input)
        assertTrue("expected solved for «$input», got $result", result is FastMath.Result.Solved)
        return (result as FastMath.Result.Solved).value
    }

    @Test
    fun respectsPrecedenceAndParentheses() {
        assertEquals("23", value("3 + 4 · 5"))
        assertEquals("14", value("(3 + 4) · 2"))
        assertEquals("70", value("100 − 60 : 2"))
        assertEquals("2", value("64 : 8 : 4"))
        assertEquals("11", value("2 + 3 · 4 − 3"))
    }

    @Test
    fun understandsTypedSymbols() {
        assertEquals("42", value("6×7"))
        assertEquals("42", value("84÷2"))
        assertEquals("42", value("40+2"))
        assertEquals("−3", value("3 − 2 · 3"))
        assertEquals("9", value("−3 · −3"))
    }

    @Test
    fun handlesFractionalResults() {
        assertEquals("3,5", value("7 : 2"))
        assertEquals("0,25", value("1 : 4"))
    }

    @Test
    fun explainsEveryStep() {
        val result = FastMath.solve("47 · 99") as FastMath.Result.Solved
        assertEquals("4653", result.value)
        assertTrue("steps: ${result.steps}", result.steps.size >= 2)
        assertTrue(result.steps.any { it.contains("99") })
        assertTrue(result.steps.last().startsWith("Ответ"))

        val chained = FastMath.solve("(18 + 24) : 6") as FastMath.Result.Solved
        assertEquals("7", chained.value)
        assertTrue("steps: ${chained.steps}", chained.steps.size >= 3)
    }

    @Test
    fun rejectsUnusableInput() {
        assertTrue(FastMath.solve("") is FastMath.Result.Failed)
        assertTrue(FastMath.solve("abc") is FastMath.Result.Failed)
        assertTrue(FastMath.solve("4 : 0") is FastMath.Result.Failed)
        assertTrue(FastMath.solve("(3 + 4") is FastMath.Result.Failed)
        assertTrue(FastMath.solve("7") is FastMath.Result.Failed)
    }
}
