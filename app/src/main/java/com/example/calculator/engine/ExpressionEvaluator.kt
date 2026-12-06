package com.example.calculator.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.*

data class EvaluationResult(
    val value: Double?,
    val formattedResult: String,
    val errorMessage: String? = null
)

object ExpressionEvaluator {

    private val symbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = ','
        decimalSeparator = '.'
    }

    private val standardFormatter = DecimalFormat("#,##0.##########", symbols).apply {
        isGroupingUsed = true
        maximumFractionDigits = 10
    }

    private val scientificFormatter = DecimalFormat("0.######E0", symbols)

    /**
     * Evaluates a mathematical expression string.
     * @param rawExpr e.g. "12 + 5 × 3", "sin(30) + √16"
     * @param isDegreeMode whether trigonometric functions use degrees
     */
    fun evaluate(rawExpr: String, isDegreeMode: Boolean = true): EvaluationResult {
        val sanitized = sanitize(rawExpr)
        if (sanitized.isBlank()) {
            return EvaluationResult(null, "")
        }

        return try {
            val parser = Parser(sanitized, isDegreeMode)
            val result = parser.parse()

            if (result.isNaN()) {
                EvaluationResult(null, "Error", "Undefined")
            } else if (result.isInfinite()) {
                EvaluationResult(null, "Error", "Cannot divide by zero")
            } else {
                EvaluationResult(result, formatResult(result))
            }
        } catch (e: ArithmeticException) {
            EvaluationResult(null, "Error", e.message ?: "Math Error")
        } catch (e: Exception) {
            EvaluationResult(null, "Error", "Invalid syntax")
        }
    }

    /**
     * Attempts a quick live preview evaluation.
     * Returns formatted preview or empty string if incomplete expression.
     */
    fun livePreview(rawExpr: String, isDegreeMode: Boolean = true): String {
        val sanitized = sanitize(rawExpr)
        if (sanitized.isBlank() || sanitized.matches(Regex("^-?[0-9,.]+([eE][+-]?[0-9]+)?$"))) {
            return ""
        }

        // Try auto-closing open parentheses for live preview
        var candidate = sanitized
        val openCount = candidate.count { it == '(' }
        val closeCount = candidate.count { it == ')' }
        if (openCount > closeCount) {
            candidate += ")".repeat(openCount - closeCount)
        }

        // Remove trailing operator if user just pressed it
        while (candidate.isNotEmpty() && candidate.last() in listOf('+', '-', '*', '/', '^', '(', '.')) {
            candidate = candidate.dropLast(1)
        }

        if (candidate.isBlank()) return ""

        return try {
            val parser = Parser(candidate, isDegreeMode)
            val result = parser.parse()
            if (!result.isNaN() && !result.isInfinite()) {
                formatResult(result)
            } else {
                ""
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun formatResult(value: Double): String {
        if (value.isNaN()) return "NaN"
        if (value.isInfinite()) return if (value > 0) "∞" else "-∞"

        val rounded = roundToPrecision(value, 10)
        val normalized = if (rounded == 0.0) 0.0 else rounded
        val absVal = abs(normalized)
        return if ((absVal >= 1e12 || (absVal > 0 && absVal < 1e-6)) && absVal != 0.0) {
            scientificFormatter.format(normalized).replace("E", "e")
        } else {
            standardFormatter.format(normalized)
        }
    }

    private fun roundToPrecision(value: Double, precision: Int): Double {
        return try {
            BigDecimal(value.toString())
                .round(MathContext(precision, RoundingMode.HALF_UP))
                .stripTrailingZeros()
                .toDouble()
        } catch (e: Exception) {
            val factor = 10.0.pow(precision.toDouble())
            (value * factor).roundToLong() / factor
        }
    }

    private fun sanitize(expr: String): String {
        return expr
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(",", "")
            .replace(" ", "")
    }

    private class Parser(val input: String, val isDegreeMode: Boolean) {
        var pos = -1
        var ch = ' '

        fun nextChar() {
            pos++
            ch = if (pos < input.length) input[pos] else '\u0000'
        }

        fun eat(charToEat: Char): Boolean {
            while (ch == ' ') nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            if (ch != '\u0000') throw IllegalArgumentException("Unexpected character: $ch")
            return x
        }

        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                when {
                    eat('+') -> x += parseTerm()
                    eat('-') -> x -= parseTerm()
                    else -> return x
                }
            }
        }

        fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                when {
                    eat('*') -> x *= parseFactor()
                    eat('/') -> {
                        val divisor = parseFactor()
                        if (divisor == 0.0) throw ArithmeticException("Division by zero")
                        x /= divisor
                    }
                    eat('%') -> {
                        // Postfix percentage if followed by end, operator, or ')'; otherwise modulo
                        if (ch == '\u0000' || ch == '+' || ch == '-' || ch == '*' || ch == '/' || ch == ')') {
                            x /= 100.0
                        } else {
                            val factor = parseFactor()
                            if (factor == 0.0) throw ArithmeticException("Division by zero")
                            x %= factor
                        }
                    }
                    // Implicit multiplication (e.g. 2(3), 2sin(30), 2π)
                    ch in '0'..'9' || ch == '(' || ch in 'a'..'z' || ch == '√' || ch == '∛' || ch == 'π' -> {
                        x *= parseFactor()
                    }
                    else -> return x
                }
            }
        }

        fun parseFactor(): Double {
            if (eat('+')) return +parseFactor()
            if (eat('-')) return -parseFactor()

            var x: Double
            val startPos = this.pos

            if (eat('(')) {
                x = parseExpression()
                if (!eat(')')) throw IllegalArgumentException("Missing closing parenthesis")
            } else if (eat('√')) {
                val arg = parseFactor()
                if (arg < 0) throw ArithmeticException("Negative square root")
                x = sqrt(arg)
            } else if (eat('∛')) {
                val arg = parseFactor()
                x = cbrt(arg)
            } else if (eat('π')) {
                x = Math.PI
            } else if ((ch in '0'..'9') || ch == '.') {
                while ((ch in '0'..'9') || ch == '.') nextChar()
                // Support scientific notation (e.g. 1e12, 2.5e-7, 1E+4)
                if ((ch == 'e' || ch == 'E') && isExponentStart()) {
                    nextChar()
                    if (ch == '+' || ch == '-') nextChar()
                    while (ch in '0'..'9') nextChar()
                }
                x = input.substring(startPos, this.pos).toDouble()
            } else if (ch in 'a'..'z') {
                while (ch in 'a'..'z') nextChar()
                val func = input.substring(startPos, this.pos)
                if (func == "e") {
                    x = Math.E
                } else {
                    val arg = parseFactor()
                    x = when (func) {
                        "sin" -> {
                            val rad = if (isDegreeMode) Math.toRadians(arg) else arg
                            val res = sin(rad)
                            if (abs(res) < 1e-12) 0.0 else res
                        }
                        "cos" -> {
                            val rad = if (isDegreeMode) Math.toRadians(arg) else arg
                            val res = cos(rad)
                            if (abs(res) < 1e-12) 0.0 else res
                        }
                        "tan" -> {
                            val rad = if (isDegreeMode) Math.toRadians(arg) else arg
                            val res = tan(rad)
                            if (abs(cos(rad)) < 1e-12) throw ArithmeticException("Undefined tan")
                            res
                        }
                        "asin" -> {
                            if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Domain error")
                            val res = asin(arg)
                            if (isDegreeMode) Math.toDegrees(res) else res
                        }
                        "acos" -> {
                            if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Domain error")
                            val res = acos(arg)
                            if (isDegreeMode) Math.toDegrees(res) else res
                        }
                        "atan" -> {
                            val res = atan(arg)
                            if (isDegreeMode) Math.toDegrees(res) else res
                        }
                        "ln" -> {
                            if (arg <= 0) throw ArithmeticException("Non-positive logarithm")
                            ln(arg)
                        }
                        "log" -> {
                            if (arg <= 0) throw ArithmeticException("Non-positive logarithm")
                            log10(arg)
                        }
                        "abs" -> abs(arg)
                        "sqrt" -> {
                            if (arg < 0) throw ArithmeticException("Negative square root")
                            sqrt(arg)
                        }
                        else -> throw IllegalArgumentException("Unknown function: $func")
                    }
                }
            } else {
                throw IllegalArgumentException("Unexpected: $ch")
            }

            // Power and factorial chain
            while (true) {
                if (eat('^')) {
                    x = x.pow(parseFactor())
                } else if (eat('!')) {
                    if (x < 0 || x != floor(x) || x > 170) {
                        throw ArithmeticException("Invalid factorial input")
                    }
                    var fact = 1.0
                    for (i in 2..x.toInt()) {
                        fact *= i
                    }
                    x = fact
                } else {
                    break
                }
            }

            return x
        }

        private fun isExponentStart(): Boolean {
            val nextIdx = pos + 1
            if (nextIdx >= input.length) return false
            val nextChar = input[nextIdx]
            if (nextChar in '0'..'9') return true
            if ((nextChar == '+' || nextChar == '-') && nextIdx + 1 < input.length) {
                return input[nextIdx + 1] in '0'..'9'
            }
            return false
        }
    }
}
