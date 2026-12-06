package com.example.calculator.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.model.CalculatorAction

@Composable
fun ScientificKeypad(
    isExpanded: Boolean,
    isIosTheme: Boolean,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    onAction: (CalculatorAction) -> Unit,
    buttonHeight: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isExpanded,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Row 1: sin, cos, tan, ln, log
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScientificButton("sin", 1f, buttonHeight, isIosTheme, hapticEnabled, soundEnabled) {
                    onAction(CalculatorAction.Function("sin"))
                }
                ScientificButton("cos", 1f, buttonHeight, isIosTheme, hapticEnabled, soundEnabled) {
                    onAction(CalculatorAction.Function("cos"))
                }
                ScientificButton("tan", 1f, buttonHeight, isIosTheme, hapticEnabled, soundEnabled) {
                    onAction(CalculatorAction.Function("tan"))
                }
                ScientificButton("ln", 1f, buttonHeight, isIosTheme, hapticEnabled, soundEnabled) {
                    onAction(CalculatorAction.Function("ln"))
                }
                ScientificButton("log", 1f, buttonHeight, isIosTheme, hapticEnabled, soundEnabled) {
                    onAction(CalculatorAction.Function("log"))
                }
            }

            // Row 2: √, x², xʸ, π, e
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScientificButton("√", 1f, buttonHeight, isIosTheme, hapticEnabled, soundEnabled) {
                    onAction(CalculatorAction.Function("sqrt"))
                }
                ScientificButton("x²", 1f, buttonHeight, isIosTheme, hapticEnabled, soundEnabled) {
                    onAction(CalculatorAction.Function("square"))
                }
                ScientificButton("xʸ", 1f, buttonHeight, isIosTheme, hapticEnabled, soundEnabled) {
                    onAction(CalculatorAction.Function("power"))
                }
                ScientificButton("π", 1f, buttonHeight, isIosTheme, hapticEnabled, soundEnabled) {
                    onAction(CalculatorAction.Function("pi"))
                }
                ScientificButton("e", 1f, buttonHeight, isIosTheme, hapticEnabled, soundEnabled) {
                    onAction(CalculatorAction.Function("e"))
                }
            }

            // Row 3: (, ), x!, 1/x, ∛
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScientificButton("(", 1f, buttonHeight, isIosTheme, hapticEnabled, soundEnabled) {
                    onAction(CalculatorAction.Parentheses)
                }
                ScientificButton(")", 1f, buttonHeight, isIosTheme, hapticEnabled, soundEnabled) {
                    onAction(CalculatorAction.CloseParenthesis)
                }
                ScientificButton("x!", 1f, buttonHeight, isIosTheme, hapticEnabled, soundEnabled) {
                    onAction(CalculatorAction.Function("factorial"))
                }
                ScientificButton("1/x", 1f, buttonHeight, isIosTheme, hapticEnabled, soundEnabled) {
                    onAction(CalculatorAction.Function("inverse"))
                }
                ScientificButton("∛", 1f, buttonHeight, isIosTheme, hapticEnabled, soundEnabled) {
                    onAction(CalculatorAction.Function("cbrt"))
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.ScientificButton(
    text: String,
    weight: Float,
    buttonHeight: Dp,
    isIosTheme: Boolean,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    onClick: () -> Unit
) {
    AnimatedCalculatorButton(
        text = text,
        modifier = Modifier
            .weight(weight)
            .height(buttonHeight),
        variant = ButtonVariant.SCIENTIFIC,
        isIosTheme = isIosTheme,
        fontSize = 15.sp,
        cornerRadius = 14.dp,
        testTag = "sci_btn_$text",
        hapticEnabled = hapticEnabled,
        soundEnabled = soundEnabled,
        onClick = onClick
    )
}
