package com.example.calculator.viewmodel

import androidx.lifecycle.ViewModel
import com.example.calculator.engine.ExpressionEvaluator
import com.example.calculator.model.CalculatorAction
import com.example.calculator.model.HistoryItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CalculatorUiState(
    val expression: String = "",
    val liveResult: String = "",
    val finalResult: String = "",
    val activeOperator: String? = null,
    val isDegreeMode: Boolean = true,
    val isScientificExpanded: Boolean = false,
    val isHistorySheetOpen: Boolean = false,
    val isConverterSheetOpen: Boolean = false,
    val isIosTheme: Boolean = true,
    val history: List<HistoryItem> = emptyList(),
    val errorMessage: String? = null,
    val hapticFeedbackEnabled: Boolean = true,
    val soundFeedbackEnabled: Boolean = true
)

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun onAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.Number -> handleNumber(action.digit)
            is CalculatorAction.Operator -> handleOperator(action.symbol)
            is CalculatorAction.Decimal -> handleDecimal()
            is CalculatorAction.Clear -> handleClear()
            is CalculatorAction.Delete -> handleDelete()
            is CalculatorAction.Calculate -> handleCalculate()
            is CalculatorAction.Parentheses -> handleParentheses()
            is CalculatorAction.CloseParenthesis -> handleCloseParenthesis()
            is CalculatorAction.ToggleSign -> handleToggleSign()
            is CalculatorAction.Percent -> handlePercent()
            is CalculatorAction.Function -> handleFunction(action.name)
        }
    }

    private fun handleNumber(digit: String) {
        _uiState.update { state ->
            val expr = state.expression
            val newExpr = if (state.finalResult.isNotEmpty() && expr == state.finalResult) {
                // Starting fresh after calculation
                digit
            } else if (expr.isNotEmpty() && (expr.last() == 'π' || expr.last() == 'e' || expr.last() == ')')) {
                // Prevent constant or closing parenthesis merging into a digit
                "$expr×$digit"
            } else {
                expr + digit
            }
            val live = ExpressionEvaluator.livePreview(newExpr, state.isDegreeMode)
            state.copy(
                expression = newExpr,
                liveResult = live,
                activeOperator = null,
                errorMessage = null,
                finalResult = ""
            )
        }
    }

    private fun handleOperator(symbol: String) {
        _uiState.update { state ->
            var expr = state.expression

            // If empty expression and user enters minus, treat as unary negative
            if (expr.isEmpty()) {
                return@update if (symbol == "−" || symbol == "-") {
                    state.copy(expression = "−", activeOperator = symbol, errorMessage = null)
                } else {
                    state
                }
            }

            // Do not replace a standalone leading unary minus with another binary operator
            if (expr == "−" || expr == "-") {
                return@update state
            }

            // After an opening parenthesis, only allow minus as unary negation
            if (expr.last() == '(') {
                return@update if (symbol == "−" || symbol == "-") {
                    state.copy(expression = "$expr−", activeOperator = null, errorMessage = null)
                } else {
                    state
                }
            }

            // Replace trailing operator if one already exists (unless it leaves invalid unary state)
            val lastChar = expr.last().toString()
            val operators = listOf("+", "−", "-", "×", "*", "÷", "/", "^")
            if (operators.contains(lastChar)) {
                val withoutLast = expr.dropLast(1)
                if (withoutLast.isEmpty() || withoutLast.last() == '(') {
                    return@update state
                }
                expr = withoutLast + symbol
            } else {
                expr += symbol
            }

            val live = ExpressionEvaluator.livePreview(expr, state.isDegreeMode)
            state.copy(
                expression = expr,
                activeOperator = symbol,
                liveResult = live,
                errorMessage = null,
                finalResult = ""
            )
        }
    }

    private fun handleDecimal() {
        _uiState.update { state ->
            val expr = state.expression
            if (state.finalResult.isNotEmpty() && expr == state.finalResult) {
                return@update state.copy(expression = "0.", finalResult = "", liveResult = "")
            }

            // Check if current number segment already has a decimal
            val lastNumberSegment = expr.split('+', '−', '-', '×', '*', '÷', '/', '(', '^').lastOrNull() ?: ""
            if (lastNumberSegment.contains('.')) {
                return@update state
            }

            val newExpr = if (expr.isEmpty() || expr.last() in listOf('+', '−', '-', '×', '*', '÷', '/', '(', '^')) {
                expr + "0."
            } else if (expr.last() == 'π' || expr.last() == 'e' || expr.last() == ')') {
                expr + "×0."
            } else {
                expr + "."
            }

            val live = ExpressionEvaluator.livePreview(newExpr, state.isDegreeMode)
            state.copy(expression = newExpr, liveResult = live, errorMessage = null)
        }
    }

    private fun handleClear() {
        _uiState.update {
            it.copy(
                expression = "",
                liveResult = "",
                finalResult = "",
                activeOperator = null,
                errorMessage = null
            )
        }
    }

    fun deleteLastDigit() {
        handleDelete()
    }

    private fun handleDelete() {
        _uiState.update { state ->
            var expr = state.expression
            if (expr.isEmpty()) return@update state

            val multiCharTokens = listOf(
                "sin(", "cos(", "tan(", "asin(", "acos(", "atan(",
                "log(", "ln(", "sqrt(", "abs(", "√(", "∛(", "^(-1)"
            )
            val matchedToken = multiCharTokens.firstOrNull { expr.endsWith(it) }

            expr = if (matchedToken != null) {
                expr.dropLast(matchedToken.length)
            } else {
                expr.dropLast(1)
            }

            val live = ExpressionEvaluator.livePreview(expr, state.isDegreeMode)
            state.copy(
                expression = expr,
                liveResult = live,
                activeOperator = null,
                errorMessage = null,
                finalResult = ""
            )
        }
    }

    private fun handleCalculate() {
        val state = _uiState.value
        val expr = state.expression
        if (expr.isBlank()) return

        val result = ExpressionEvaluator.evaluate(expr, state.isDegreeMode)
        if (result.errorMessage != null) {
            _uiState.update {
                it.copy(errorMessage = result.errorMessage, activeOperator = null)
            }
        } else {
            val formatted = result.formattedResult
            val historyEntry = HistoryItem(
                expression = expr,
                result = formatted
            )
            _uiState.update {
                it.copy(
                    expression = formatted,
                    finalResult = formatted,
                    liveResult = "",
                    activeOperator = null,
                    errorMessage = null,
                    history = listOf(historyEntry) + it.history
                )
            }
        }
    }

    private fun handleParentheses() {
        _uiState.update { state ->
            val expr = state.expression
            val openCount = expr.count { it == '(' }
            val closeCount = expr.count { it == ')' }

            val newExpr = if (expr.isEmpty()) {
                "("
            } else {
                val last = expr.last()
                val canClose = openCount > closeCount && (last.isDigit() || last == ')' || last == 'π' || last == 'e')
                if (canClose) {
                    expr + ")"
                } else if (last.isDigit() || last == ')' || last == 'π' || last == 'e') {
                    expr + "×("
                } else {
                    expr + "("
                }
            }

            val live = ExpressionEvaluator.livePreview(newExpr, state.isDegreeMode)
            state.copy(expression = newExpr, liveResult = live, errorMessage = null, finalResult = "")
        }
    }

    private fun handleCloseParenthesis() {
        _uiState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) return@update state
            val openCount = expr.count { it == '(' }
            val closeCount = expr.count { it == ')' }
            val last = expr.last()
            val canClose = openCount > closeCount && (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!')
            if (!canClose) return@update state

            val newExpr = "$expr)"
            val live = ExpressionEvaluator.livePreview(newExpr, state.isDegreeMode)
            state.copy(expression = newExpr, liveResult = live, errorMessage = null, finalResult = "")
        }
    }

    private fun handleToggleSign() {
        _uiState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) {
                return@update state.copy(expression = "−")
            }

            // Support comma-formatted numbers, scientific notation, constants, or parenthesized groups
            val regex = Regex("([0-9.,]+(?:[eE][+-]?[0-9]+)?|π|e|\\([^)]+\\))$")
            val match = regex.find(expr)
            if (match != null) {
                val segment = match.value
                val prefix = expr.substring(0, match.range.first)
                val newExpr = if (prefix.endsWith("−") || prefix.endsWith("-")) {
                    prefix.dropLast(1) + segment
                } else if (prefix.endsWith("+")) {
                    prefix.dropLast(1) + "−" + segment
                } else {
                    prefix + "−" + segment
                }
                val live = ExpressionEvaluator.livePreview(newExpr, state.isDegreeMode)
                state.copy(expression = newExpr, liveResult = live, errorMessage = null)
            } else {
                state
            }
        }
    }

    private fun handlePercent() {
        _uiState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) return@update state

            val regex = Regex("([0-9.,]+(?:[eE][+-]?[0-9]+)?)$")
            val match = regex.find(expr)
            if (match != null) {
                val cleanNum = match.value.replace(",", "")
                val numVal = cleanNum.toDoubleOrNull() ?: return@update state
                val prefix = expr.substring(0, match.range.first)

                val newNum = if (prefix.endsWith("+") || prefix.endsWith("−") || prefix.endsWith("-")) {
                    val baseMatch = Regex("([0-9.,]+(?:[eE][+-]?[0-9]+)?)[+−-]$").find(prefix)
                    val baseVal = baseMatch?.groupValues?.get(1)?.replace(",", "")?.toDoubleOrNull()
                    if (baseVal != null) {
                        baseVal * (numVal / 100.0)
                    } else {
                        numVal / 100.0
                    }
                } else {
                    numVal / 100.0
                }

                val formattedNum = ExpressionEvaluator.formatResult(newNum)
                val newExpr = prefix + formattedNum
                val live = ExpressionEvaluator.livePreview(newExpr, state.isDegreeMode)
                state.copy(expression = newExpr, liveResult = live, errorMessage = null)
            } else {
                state
            }
        }
    }

    private fun handleFunction(funcName: String) {
        _uiState.update { state ->
            val expr = state.expression
            val toAppend = when (funcName) {
                "sin" -> "sin("
                "cos" -> "cos("
                "tan" -> "tan("
                "asin" -> "asin("
                "acos" -> "acos("
                "atan" -> "atan("
                "ln" -> "ln("
                "log" -> "log("
                "sqrt" -> "√("
                "cbrt" -> "∛("
                "pi" -> "π"
                "e" -> "e"
                "power" -> "^"
                "square" -> "^2"
                "cube" -> "^3"
                "factorial" -> "!"
                "inverse" -> "^(-1)"
                else -> "$funcName("
            }

            if ((toAppend.startsWith("^") || toAppend == "!") &&
                (expr.isEmpty() || expr.last() in listOf('+', '−', '-', '×', '*', '÷', '/', '(', '^'))
            ) {
                return@update state
            }

            val prefix = if (expr.isNotEmpty() && (expr.last().isDigit() || expr.last() == ')' || expr.last() == 'π' || expr.last() == 'e') && !toAppend.startsWith("^") && !toAppend.startsWith("!")) {
                "×"
            } else {
                ""
            }

            val newExpr = expr + prefix + toAppend
            val live = ExpressionEvaluator.livePreview(newExpr, state.isDegreeMode)
            state.copy(expression = newExpr, liveResult = live, errorMessage = null, finalResult = "")
        }
    }

    fun toggleThemeMode() {
        _uiState.update { it.copy(isIosTheme = !it.isIosTheme) }
    }

    fun setIosTheme(enabled: Boolean) {
        _uiState.update { it.copy(isIosTheme = enabled) }
    }

    fun toggleDegreeMode() {
        _uiState.update {
            val newMode = !it.isDegreeMode
            val live = ExpressionEvaluator.livePreview(it.expression, newMode)
            it.copy(isDegreeMode = newMode, liveResult = live)
        }
    }

    fun toggleScientific() {
        _uiState.update { it.copy(isScientificExpanded = !it.isScientificExpanded) }
    }

    fun setScientificExpanded(expanded: Boolean) {
        _uiState.update { it.copy(isScientificExpanded = expanded) }
    }

    fun toggleHistorySheet() {
        _uiState.update { it.copy(isHistorySheetOpen = !it.isHistorySheetOpen) }
    }

    fun setHistorySheetOpen(open: Boolean) {
        _uiState.update { it.copy(isHistorySheetOpen = open) }
    }

    fun toggleConverterSheet() {
        _uiState.update { it.copy(isConverterSheetOpen = !it.isConverterSheetOpen) }
    }

    fun setConverterSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isConverterSheetOpen = open) }
    }

    fun clearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun restoreExpression(historyItem: HistoryItem) {
        _uiState.update {
            it.copy(
                expression = historyItem.expression,
                liveResult = historyItem.result,
                isHistorySheetOpen = false,
                errorMessage = null,
                finalResult = ""
            )
        }
    }

    fun restoreResult(historyItem: HistoryItem) {
        _uiState.update {
            it.copy(
                expression = historyItem.result,
                finalResult = historyItem.result,
                liveResult = "",
                isHistorySheetOpen = false,
                errorMessage = null
            )
        }
    }

    fun toggleHapticFeedback() {
        _uiState.update { it.copy(hapticFeedbackEnabled = !it.hapticFeedbackEnabled) }
    }

    fun toggleSoundFeedback() {
        _uiState.update { it.copy(soundFeedbackEnabled = !it.soundFeedbackEnabled) }
    }
}
