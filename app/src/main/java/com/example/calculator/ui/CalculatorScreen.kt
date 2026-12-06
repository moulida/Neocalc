/*
 * NeoCalc - Calculator Application
 *
 * Author: Refat
 * Website: https://refat-alam.moulida86.workers.dev
 * Year: 2026
 *
 * © 2026 Refat (refat-alam.moulida86.workers.dev). All Rights Reserved.
 * Unauthorized copying, distribution, or re-uploading is strictly prohibited.
 */

package com.example.calculator.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calculator.model.CalculatorAction
import com.example.calculator.ui.components.AboutDialog
import com.example.calculator.ui.components.AnimatedCalculatorButton
import com.example.calculator.ui.components.ButtonVariant
import com.example.calculator.ui.components.CalculatorDisplay
import com.example.calculator.ui.components.HistorySheet
import com.example.calculator.ui.components.ScientificKeypad
import com.example.calculator.ui.components.UnitConverterSheet
import com.example.calculator.viewmodel.CalculatorViewModel

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var isAboutOpen by remember { mutableStateOf(false) }

    val screenBgColor by animateColorAsState(
        targetValue = if (uiState.isIosTheme) Color.Black else Color(0xFF0F1117),
        label = "screen_bg_anim"
    )

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(screenBgColor),
        containerColor = screenBgColor
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isCompactHeight = maxHeight < 660.dp || uiState.isScientificExpanded

            val buttonSpacing = when {
                uiState.isScientificExpanded -> 8.dp
                uiState.isIosTheme -> 12.dp
                else -> 10.dp
            }
            val buttonHeight = when {
                uiState.isScientificExpanded && maxHeight < 680.dp -> 50.dp
                uiState.isScientificExpanded -> 56.dp
                maxHeight < 620.dp -> 54.dp
                uiState.isIosTheme -> 70.dp
                else -> 64.dp
            }
            val sciButtonHeight = if (maxHeight < 680.dp) 38.dp else 44.dp

            val numFontSize = when {
                uiState.isScientificExpanded -> 24.sp
                uiState.isIosTheme -> 32.sp
                else -> 26.sp
            }
            val opFontSize = when {
                uiState.isScientificExpanded -> 26.sp
                uiState.isIosTheme -> 36.sp
                else -> 28.sp
            }
            val fnFontSize = when {
                uiState.isScientificExpanded -> 22.sp
                uiState.isIosTheme -> 28.sp
                else -> 22.sp
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 500.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top display section (Expression, live preview, toolbar with iOS/Neo switch)
                CalculatorDisplay(
                    uiState = uiState,
                    onToggleDegreeMode = { viewModel.toggleDegreeMode() },
                    onToggleScientific = { viewModel.toggleScientific() },
                    onOpenHistory = { viewModel.setHistorySheetOpen(true) },
                    onOpenConverter = { viewModel.setConverterSheetOpen(true) },
                    onToggleHaptic = { viewModel.toggleHapticFeedback() },
                    onToggleSound = { viewModel.toggleSoundFeedback() },
                    onToggleTheme = { viewModel.toggleThemeMode() },
                    onSwipeDelete = { viewModel.deleteLastDigit() },
                    onOpenAbout = { isAboutOpen = true }
                )

                if (!isCompactHeight) {
                    Spacer(modifier = Modifier.weight(1f))
                } else {
                    Spacer(modifier = Modifier.weight(1f, fill = false))
                }

                // Scientific expandable keypad
                ScientificKeypad(
                    isExpanded = uiState.isScientificExpanded,
                    isIosTheme = uiState.isIosTheme,
                    hapticEnabled = uiState.hapticFeedbackEnabled,
                    soundEnabled = uiState.soundFeedbackEnabled,
                    onAction = { viewModel.onAction(it) },
                    buttonHeight = sciButtonHeight
                )

                // Keypad Layout (Authentic iOS circular grid or Neo rounded grid)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (uiState.isIosTheme) 14.dp else 16.dp,
                            vertical = if (isCompactHeight) 8.dp else 12.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(buttonSpacing)
                ) {
                    val clearText = if (uiState.expression.isNotEmpty()) "C" else "AC"

                    // Row 1: Clear (AC/C), ±, %, ÷
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
                    ) {
                        AnimatedCalculatorButton(
                            text = clearText,
                            modifier = Modifier.weight(1f).height(buttonHeight),
                            variant = ButtonVariant.FUNCTION,
                            isIosTheme = uiState.isIosTheme,
                            fontSize = fnFontSize,
                            testTag = "btn_clear",
                            hapticEnabled = uiState.hapticFeedbackEnabled,
                            soundEnabled = uiState.soundFeedbackEnabled,
                            onClick = { viewModel.onAction(CalculatorAction.Clear) }
                        )

                        AnimatedCalculatorButton(
                            text = "±",
                            modifier = Modifier.weight(1f).height(buttonHeight),
                            variant = ButtonVariant.FUNCTION,
                            isIosTheme = uiState.isIosTheme,
                            fontSize = fnFontSize,
                            testTag = "btn_sign",
                            hapticEnabled = uiState.hapticFeedbackEnabled,
                            soundEnabled = uiState.soundFeedbackEnabled,
                            onClick = { viewModel.onAction(CalculatorAction.ToggleSign) }
                        )

                        AnimatedCalculatorButton(
                            text = "%",
                            modifier = Modifier.weight(1f).height(buttonHeight),
                            variant = ButtonVariant.FUNCTION,
                            isIosTheme = uiState.isIosTheme,
                            fontSize = fnFontSize,
                            testTag = "btn_percent",
                            hapticEnabled = uiState.hapticFeedbackEnabled,
                            soundEnabled = uiState.soundFeedbackEnabled,
                            onClick = { viewModel.onAction(CalculatorAction.Percent) }
                        )

                        AnimatedCalculatorButton(
                            text = "÷",
                            modifier = Modifier.weight(1f).height(buttonHeight),
                            variant = ButtonVariant.OPERATOR,
                            isActiveOperator = uiState.activeOperator == "÷" || uiState.activeOperator == "/",
                            isIosTheme = uiState.isIosTheme,
                            fontSize = opFontSize,
                            testTag = "btn_divide",
                            hapticEnabled = uiState.hapticFeedbackEnabled,
                            soundEnabled = uiState.soundFeedbackEnabled,
                            onClick = { viewModel.onAction(CalculatorAction.Operator("÷")) }
                        )
                    }

                    // Row 2: 7, 8, 9, ×
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
                    ) {
                        listOf("7", "8", "9").forEach { digit ->
                            AnimatedCalculatorButton(
                                text = digit,
                                modifier = Modifier.weight(1f).height(buttonHeight),
                                variant = ButtonVariant.NUMBER,
                                isIosTheme = uiState.isIosTheme,
                                fontSize = numFontSize,
                                testTag = "btn_$digit",
                                hapticEnabled = uiState.hapticFeedbackEnabled,
                                soundEnabled = uiState.soundFeedbackEnabled,
                                onClick = { viewModel.onAction(CalculatorAction.Number(digit)) }
                            )
                        }

                        AnimatedCalculatorButton(
                            text = "×",
                            modifier = Modifier.weight(1f).height(buttonHeight),
                            variant = ButtonVariant.OPERATOR,
                            isActiveOperator = uiState.activeOperator == "×" || uiState.activeOperator == "*",
                            isIosTheme = uiState.isIosTheme,
                            fontSize = opFontSize,
                            testTag = "btn_multiply",
                            hapticEnabled = uiState.hapticFeedbackEnabled,
                            soundEnabled = uiState.soundFeedbackEnabled,
                            onClick = { viewModel.onAction(CalculatorAction.Operator("×")) }
                        )
                    }

                    // Row 3: 4, 5, 6, −
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
                    ) {
                        listOf("4", "5", "6").forEach { digit ->
                            AnimatedCalculatorButton(
                                text = digit,
                                modifier = Modifier.weight(1f).height(buttonHeight),
                                variant = ButtonVariant.NUMBER,
                                isIosTheme = uiState.isIosTheme,
                                fontSize = numFontSize,
                                testTag = "btn_$digit",
                                hapticEnabled = uiState.hapticFeedbackEnabled,
                                soundEnabled = uiState.soundFeedbackEnabled,
                                onClick = { viewModel.onAction(CalculatorAction.Number(digit)) }
                            )
                        }

                        AnimatedCalculatorButton(
                            text = "−",
                            modifier = Modifier.weight(1f).height(buttonHeight),
                            variant = ButtonVariant.OPERATOR,
                            isActiveOperator = uiState.activeOperator == "−" || uiState.activeOperator == "-",
                            isIosTheme = uiState.isIosTheme,
                            fontSize = opFontSize,
                            testTag = "btn_subtract",
                            hapticEnabled = uiState.hapticFeedbackEnabled,
                            soundEnabled = uiState.soundFeedbackEnabled,
                            onClick = { viewModel.onAction(CalculatorAction.Operator("−")) }
                        )
                    }

                    // Row 4: 1, 2, 3, +
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
                    ) {
                        listOf("1", "2", "3").forEach { digit ->
                            AnimatedCalculatorButton(
                                text = digit,
                                modifier = Modifier.weight(1f).height(buttonHeight),
                                variant = ButtonVariant.NUMBER,
                                isIosTheme = uiState.isIosTheme,
                                fontSize = numFontSize,
                                testTag = "btn_$digit",
                                hapticEnabled = uiState.hapticFeedbackEnabled,
                                soundEnabled = uiState.soundFeedbackEnabled,
                                onClick = { viewModel.onAction(CalculatorAction.Number(digit)) }
                            )
                        }

                        AnimatedCalculatorButton(
                            text = "+",
                            modifier = Modifier.weight(1f).height(buttonHeight),
                            variant = ButtonVariant.OPERATOR,
                            isActiveOperator = uiState.activeOperator == "+",
                            isIosTheme = uiState.isIosTheme,
                            fontSize = opFontSize,
                            testTag = "btn_add",
                            hapticEnabled = uiState.hapticFeedbackEnabled,
                            soundEnabled = uiState.soundFeedbackEnabled,
                            onClick = { viewModel.onAction(CalculatorAction.Operator("+")) }
                        )
                    }

                    // Row 5:
                    // In iOS mode: 0 spans 2 columns (pill shaped with 0 on left), then ., then =
                    // In Neo mode: 0, ., ⌫, =
                    if (uiState.isIosTheme) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
                        ) {
                            AnimatedCalculatorButton(
                                text = "0",
                                modifier = Modifier.weight(2f).height(buttonHeight),
                                variant = ButtonVariant.NUMBER,
                                isIosTheme = true,
                                isPill = true,
                                alignment = Alignment.CenterStart,
                                contentPaddingStart = 32.dp,
                                fontSize = numFontSize,
                                testTag = "btn_0",
                                hapticEnabled = uiState.hapticFeedbackEnabled,
                                soundEnabled = uiState.soundFeedbackEnabled,
                                onClick = { viewModel.onAction(CalculatorAction.Number("0")) }
                            )

                            AnimatedCalculatorButton(
                                text = ".",
                                modifier = Modifier.weight(1f).height(buttonHeight),
                                variant = ButtonVariant.NUMBER,
                                isIosTheme = true,
                                fontSize = numFontSize,
                                testTag = "btn_decimal",
                                hapticEnabled = uiState.hapticFeedbackEnabled,
                                soundEnabled = uiState.soundFeedbackEnabled,
                                onClick = { viewModel.onAction(CalculatorAction.Decimal) }
                            )

                            AnimatedCalculatorButton(
                                text = "=",
                                modifier = Modifier.weight(1f).height(buttonHeight),
                                variant = ButtonVariant.EQUALS,
                                isIosTheme = true,
                                fontSize = opFontSize,
                                testTag = "btn_calculate",
                                hapticEnabled = uiState.hapticFeedbackEnabled,
                                soundEnabled = uiState.soundFeedbackEnabled,
                                onClick = { viewModel.onAction(CalculatorAction.Calculate) }
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
                        ) {
                            AnimatedCalculatorButton(
                                text = "0",
                                modifier = Modifier.weight(1f).height(buttonHeight),
                                variant = ButtonVariant.NUMBER,
                                isIosTheme = false,
                                fontSize = numFontSize,
                                testTag = "btn_0",
                                hapticEnabled = uiState.hapticFeedbackEnabled,
                                soundEnabled = uiState.soundFeedbackEnabled,
                                onClick = { viewModel.onAction(CalculatorAction.Number("0")) }
                            )

                            AnimatedCalculatorButton(
                                text = ".",
                                modifier = Modifier.weight(1f).height(buttonHeight),
                                variant = ButtonVariant.NUMBER,
                                isIosTheme = false,
                                fontSize = numFontSize,
                                testTag = "btn_decimal",
                                hapticEnabled = uiState.hapticFeedbackEnabled,
                                soundEnabled = uiState.soundFeedbackEnabled,
                                onClick = { viewModel.onAction(CalculatorAction.Decimal) }
                            )

                            AnimatedCalculatorButton(
                                text = "⌫",
                                modifier = Modifier.weight(1f).height(buttonHeight),
                                variant = ButtonVariant.FUNCTION,
                                isIosTheme = false,
                                fontSize = fnFontSize,
                                testTag = "btn_backspace",
                                hapticEnabled = uiState.hapticFeedbackEnabled,
                                soundEnabled = uiState.soundFeedbackEnabled,
                                onLongClick = { viewModel.onAction(CalculatorAction.Clear) },
                                onClick = { viewModel.onAction(CalculatorAction.Delete) }
                            )

                            AnimatedCalculatorButton(
                                text = "=",
                                modifier = Modifier.weight(1f).height(buttonHeight),
                                variant = ButtonVariant.EQUALS,
                                isIosTheme = false,
                                fontSize = opFontSize,
                                testTag = "btn_calculate",
                                hapticEnabled = uiState.hapticFeedbackEnabled,
                                soundEnabled = uiState.soundFeedbackEnabled,
                                onClick = { viewModel.onAction(CalculatorAction.Calculate) }
                            )
                        }
                    }
                }
            }

            // Calculation History Sheet
            HistorySheet(
                isOpen = uiState.isHistorySheetOpen,
                history = uiState.history,
                onDismiss = { viewModel.setHistorySheetOpen(false) },
                onRestoreExpression = { viewModel.restoreExpression(it) },
                onRestoreResult = { viewModel.restoreResult(it) },
                onClearHistory = { viewModel.clearHistory() }
            )

            // Unit Converter Sheet
            UnitConverterSheet(
                isOpen = uiState.isConverterSheetOpen,
                onDismiss = { viewModel.setConverterSheetOpen(false) }
            )

            // About & Copyright Dialog
            AboutDialog(
                isOpen = isAboutOpen,
                onDismiss = { isAboutOpen = false }
            )
        }
    }
}
