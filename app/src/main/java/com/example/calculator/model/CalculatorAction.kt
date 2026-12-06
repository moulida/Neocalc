package com.example.calculator.model

sealed interface CalculatorAction {
    data class Number(val digit: String) : CalculatorAction
    data class Operator(val symbol: String) : CalculatorAction
    data object Decimal : CalculatorAction
    data object Clear : CalculatorAction
    data object Delete : CalculatorAction
    data object Calculate : CalculatorAction
    data object Parentheses : CalculatorAction
    data object CloseParenthesis : CalculatorAction
    data object ToggleSign : CalculatorAction
    data object Percent : CalculatorAction
    data class Function(val name: String) : CalculatorAction
}

enum class CalculatorThemeMode {
    DARK_NEON,
    CYBER_PUNK,
    LIGHT_MINIMAL
}
