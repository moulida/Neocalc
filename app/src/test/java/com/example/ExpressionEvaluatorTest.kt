package com.example

import com.example.calculator.engine.ExpressionEvaluator
import com.example.calculator.model.CalculatorAction
import com.example.calculator.viewmodel.CalculatorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExpressionEvaluatorTest {

    @Test
    fun testBasicArithmetic() {
        val res = ExpressionEvaluator.evaluate("2 + 3 × 4")
        assertEquals(14.0, res.value!!, 1e-9)
        assertEquals("14", res.formattedResult)
    }

    @Test
    fun testOrderOfOperationsWithParentheses() {
        val res = ExpressionEvaluator.evaluate("(2 + 3) × 4")
        assertEquals(20.0, res.value!!, 1e-9)
        assertEquals("20", res.formattedResult)
    }

    @Test
    fun testDecimalsAndPrecision() {
        val res = ExpressionEvaluator.evaluate("0.1 + 0.2")
        assertEquals("0.3", res.formattedResult)
    }

    @Test
    fun testTrigonometryInDegrees() {
        val res = ExpressionEvaluator.evaluate("sin(30)", isDegreeMode = true)
        assertEquals(0.5, res.value!!, 1e-6)
        assertEquals("0.5", res.formattedResult)
    }

    @Test
    fun testPowerAndRoots() {
        val resPower = ExpressionEvaluator.evaluate("2^3")
        assertEquals(8.0, resPower.value!!, 1e-9)

        val resSqrt = ExpressionEvaluator.evaluate("√16")
        assertEquals(4.0, resSqrt.value!!, 1e-9)

        val resFact = ExpressionEvaluator.evaluate("5!")
        assertEquals(120.0, resFact.value!!, 1e-9)
    }

    @Test
    fun testScientificNotationAndEulerConstant() {
        val sciRes = ExpressionEvaluator.evaluate("1e12 + 5")
        assertEquals(1000000000005.0, sciRes.value!!, 1e-3)

        val tinySciRes = ExpressionEvaluator.evaluate("1e-7 × 10")
        assertEquals(1e-6, tinySciRes.value!!, 1e-12)

        val eulerRes = ExpressionEvaluator.evaluate("e + 1")
        assertEquals(Math.E + 1.0, eulerRes.value!!, 1e-9)

        val twoEulerRes = ExpressionEvaluator.evaluate("2×e")
        assertEquals(2.0 * Math.E, twoEulerRes.value!!, 1e-9)
    }

    @Test
    fun testPiAndPostfixPercentage() {
        val piRes = ExpressionEvaluator.evaluate("2π")
        assertEquals(2.0 * Math.PI, piRes.value!!, 1e-9)

        val pctRes = ExpressionEvaluator.evaluate("50%")
        assertEquals(0.5, pctRes.value!!, 1e-9)
    }

    @Test
    fun testLivePreview() {
        val preview = ExpressionEvaluator.livePreview("25 × 4 + 10")
        assertEquals("110", preview)
    }

    @Test
    fun testDivisionByZero() {
        val res = ExpressionEvaluator.evaluate("10 ÷ 0")
        assertNotNull(res.errorMessage)
    }

    @Test
    fun testViewModelCommaToggleSignAndPercent() {
        val vm = CalculatorViewModel()
        vm.onAction(CalculatorAction.Number("5"))
        vm.onAction(CalculatorAction.Number("0"))
        vm.onAction(CalculatorAction.Number("0"))
        vm.onAction(CalculatorAction.Operator("×"))
        vm.onAction(CalculatorAction.Number("2"))
        vm.onAction(CalculatorAction.Calculate)

        assertEquals("1,000", vm.uiState.value.expression)

        vm.onAction(CalculatorAction.ToggleSign)
        assertEquals("−1,000", vm.uiState.value.expression)

        vm.onAction(CalculatorAction.ToggleSign)
        assertEquals("1,000", vm.uiState.value.expression)

        vm.onAction(CalculatorAction.Percent)
        assertEquals("10", vm.uiState.value.expression)
    }

    @Test
    fun testViewModelUnaryMinusAndPiDigitGuard() {
        val vm = CalculatorViewModel()
        vm.onAction(CalculatorAction.Operator("−"))
        vm.onAction(CalculatorAction.Operator("×"))
        assertEquals("−", vm.uiState.value.expression)

        vm.onAction(CalculatorAction.Clear)
        vm.onAction(CalculatorAction.Function("pi"))
        vm.onAction(CalculatorAction.Number("2"))
        assertEquals("π×2", vm.uiState.value.expression)
    }
}
