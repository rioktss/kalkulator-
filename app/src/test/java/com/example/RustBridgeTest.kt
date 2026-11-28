package com.example

import com.example.core.RustBridge
import com.example.core.RustResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RustBridgeTest {

    @Test
    fun `rust bridge loads and evaluates precedence accurately`() {
        assertTrue(RustBridge.isAvailable())
        val result = RustBridge.evaluate("2 + 3 × 4", "DEG", 0.0, 10)
        assertTrue(result is RustResult.Success)
        assertEquals("14", (result as RustResult.Success).data.formatted)
    }

    @Test
    fun `rust bridge evaluates scientific and trigonometric expressions`() {
        val sinDeg = RustBridge.evaluate("sin(30)", "DEG", 0.0, 10) as RustResult.Success
        assertEquals("0.5", sinDeg.data.formatted)

        val cosRad = RustBridge.evaluate("cos(pi)", "RAD", 0.0, 10) as RustResult.Success
        assertEquals("-1", cosRad.data.formatted)

        val fact = RustBridge.evaluate("5!", "DEG", 0.0, 10) as RustResult.Success
        assertEquals("120", fact.data.formatted)
    }

    @Test
    fun `rust bridge translates division by zero and invalid syntax safely`() {
        val divZero = RustBridge.evaluate("10 ÷ 0", "DEG", 0.0, 10)
        assertTrue(divZero is RustResult.Error)
        assertEquals("DIVISION_BY_ZERO", (divZero as RustResult.Error).code)

        val invalid = RustBridge.evaluate("2 + * 3", "DEG", 0.0, 10)
        assertTrue(invalid is RustResult.Error)
        assertEquals("SYNTAX_ERROR", (invalid as RustResult.Error).code)
    }

    @Test
    fun `rust bridge handles memory and unit conversions`() {
        RustBridge.memoryOp("MC", 0.0, 10)
        val ms = RustBridge.memoryOp("MS", 12.5, 10) as RustResult.Success
        assertTrue(ms.data.hasValue)
        assertEquals("12.5", ms.data.formatted)

        val mPlus = RustBridge.memoryOp("M+", 7.5, 10) as RustResult.Success
        assertEquals("20", mPlus.data.formatted)

        val mMinus = RustBridge.memoryOp("M-", 5.0, 10) as RustResult.Success
        assertEquals("15", mMinus.data.formatted)

        val mc = RustBridge.memoryOp("MC", 0.0, 10) as RustResult.Success
        assertTrue(!mc.data.hasValue)

        val temp = RustBridge.convertUnit("temperature", "c", "f", 100.0, 10) as RustResult.Success
        assertEquals("212", temp.data.formatted)
    }
}
