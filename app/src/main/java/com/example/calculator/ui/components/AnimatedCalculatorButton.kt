package com.example.calculator.ui.components

import android.view.SoundEffectConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class ButtonVariant {
    NUMBER,
    OPERATOR,
    FUNCTION,
    EQUALS,
    SCIENTIFIC
}

@Composable
fun AnimatedCalculatorButton(
    text: String,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.NUMBER,
    isActiveOperator: Boolean = false,
    isIosTheme: Boolean = true,
    isPill: Boolean = false,
    alignment: Alignment = Alignment.Center,
    contentPaddingStart: Dp = 0.dp,
    fontSize: TextUnit = 28.sp,
    cornerRadius: Dp = 24.dp,
    testTag: String = "calc_btn_$text",
    hapticEnabled: Boolean = true,
    soundEnabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    var isPressedState by remember { mutableStateOf(false) }

    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnLongClick by rememberUpdatedState(onLongClick)
    val currentHapticEnabled by rememberUpdatedState(hapticEnabled)
    val currentSoundEnabled by rememberUpdatedState(soundEnabled)

    // Spring animation for smooth tactile press feel
    val animatedScale by animateFloatAsState(
        targetValue = if (isPressedState) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "button_scale"
    )

    val animatedElevation by animateDpAsState(
        targetValue = if (isIosTheme) 0.dp else if (isPressedState) 1.dp else 4.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "button_elevation"
    )

    val buttonColors = if (isIosTheme) {
        getIosColorsForVariant(variant, isActiveOperator, isPressedState)
    } else {
        getNeoColorsForVariant(variant, isActiveOperator, isPressedState)
    }

    val animatedBorderColor by animateColorAsState(
        targetValue = buttonColors.borderColor,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "border_color"
    )

    val shape = if (isIosTheme) {
        if (isPill) RoundedCornerShape(100.dp) else CircleShape
    } else {
        RoundedCornerShape(cornerRadius)
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 42.dp)
            .graphicsLayer {
                scaleX = animatedScale
                scaleY = animatedScale
            }
            .then(
                if (!isIosTheme) {
                    Modifier.shadow(
                        elevation = animatedElevation,
                        shape = shape,
                        ambientColor = buttonColors.shadowColor,
                        spotColor = buttonColors.shadowColor
                    )
                } else Modifier
            )
            .clip(shape)
            .background(brush = buttonColors.backgroundBrush)
            .then(
                if (!isIosTheme) {
                    Modifier.border(
                        border = BorderStroke(
                            width = if (isActiveOperator || isPressedState) 1.5.dp else 1.dp,
                            color = animatedBorderColor
                        ),
                        shape = shape
                    )
                } else Modifier
            )
            .semantics {
                role = Role.Button
                contentDescription = text
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressedState = true
                        if (currentHapticEnabled) {
                            try {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            } catch (_: Exception) {}
                        }
                        if (currentSoundEnabled) {
                            try {
                                view.playSoundEffect(SoundEffectConstants.CLICK)
                            } catch (_: Exception) {}
                        }
                        tryAwaitRelease()
                        isPressedState = false
                    },
                    onLongPress = {
                        currentOnLongClick?.let { longClick ->
                            if (currentHapticEnabled) {
                                try {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                } catch (_: Exception) {}
                            }
                            longClick()
                        }
                    },
                    onTap = {
                        currentOnClick()
                    }
                )
            }
            .testTag(testTag),
        contentAlignment = alignment
    ) {
        // Specular highlight only on Neo theme
        if (!isIosTheme) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        if (isPressedState) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.15f),
                                radius = size.maxDimension / 1.5f,
                                center = Offset(size.width / 2f, size.height / 2f)
                            )
                        }
                    }
            )
        }

        Text(
            text = text,
            color = buttonColors.contentColor,
            fontSize = fontSize,
            fontWeight = if (isIosTheme) {
                if (variant == ButtonVariant.FUNCTION) FontWeight.Normal else FontWeight.Medium
            } else {
                if (variant == ButtonVariant.NUMBER) FontWeight.SemiBold else FontWeight.Bold
            },
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(start = contentPaddingStart, end = 4.dp, top = 2.dp, bottom = 2.dp)
        )
    }
}

private data class ButtonColorScheme(
    val backgroundBrush: Brush,
    val contentColor: Color,
    val borderColor: Color = Color.Transparent,
    val shadowColor: Color = Color.Transparent
)

private fun getIosColorsForVariant(
    variant: ButtonVariant,
    isActiveOperator: Boolean,
    isPressed: Boolean
): ButtonColorScheme {
    return when (variant) {
        ButtonVariant.NUMBER -> {
            val bg = if (isPressed) Color(0xFF737373) else Color(0xFF333333)
            ButtonColorScheme(
                backgroundBrush = SolidColor(bg),
                contentColor = Color.White
            )
        }

        ButtonVariant.FUNCTION -> {
            val bg = if (isPressed) Color(0xFFD9D9D9) else Color(0xFFA5A5A5)
            ButtonColorScheme(
                backgroundBrush = SolidColor(bg),
                contentColor = Color.Black
            )
        }

        ButtonVariant.OPERATOR, ButtonVariant.EQUALS -> {
            if (isActiveOperator) {
                // In iOS, active operator button inverts to white background with orange symbol
                val bg = if (isPressed) Color(0xFFE5E5E5) else Color.White
                ButtonColorScheme(
                    backgroundBrush = SolidColor(bg),
                    contentColor = Color(0xFFFF9F0A)
                )
            } else {
                val bg = if (isPressed) Color(0xFFFBC78D) else Color(0xFFFF9F0A)
                ButtonColorScheme(
                    backgroundBrush = SolidColor(bg),
                    contentColor = Color.White
                )
            }
        }

        ButtonVariant.SCIENTIFIC -> {
            val bg = if (isPressed) Color(0xFF424242) else Color(0xFF212121)
            ButtonColorScheme(
                backgroundBrush = SolidColor(bg),
                contentColor = Color.White
            )
        }
    }
}

private fun getNeoColorsForVariant(
    variant: ButtonVariant,
    isActiveOperator: Boolean,
    isPressed: Boolean
): ButtonColorScheme {
    return when (variant) {
        ButtonVariant.NUMBER -> {
            val baseBg1 = if (isPressed) Color(0xFF262A34) else Color(0xFF1E222A)
            val baseBg2 = if (isPressed) Color(0xFF1C2028) else Color(0xFF161920)
            ButtonColorScheme(
                backgroundBrush = Brush.verticalGradient(listOf(baseBg1, baseBg2)),
                contentColor = Color(0xFFF1F5F9),
                borderColor = if (isPressed) Color(0xFF38BDF8).copy(alpha = 0.5f) else Color(0xFF2A313E),
                shadowColor = Color(0x60000000)
            )
        }

        ButtonVariant.OPERATOR -> {
            if (isActiveOperator) {
                ButtonColorScheme(
                    backgroundBrush = Brush.linearGradient(
                        listOf(Color(0xFFFF8A00), Color(0xFFFF5500))
                    ),
                    contentColor = Color.White,
                    borderColor = Color(0xFFFFD180),
                    shadowColor = Color(0x80FF7700)
                )
            } else {
                val baseBg1 = if (isPressed) Color(0xFFFF9500) else Color(0xFF2B2220)
                val baseBg2 = if (isPressed) Color(0xFFFF7A00) else Color(0xFF231B1A)
                ButtonColorScheme(
                    backgroundBrush = if (isPressed) {
                        Brush.linearGradient(listOf(Color(0xFFFF9500), Color(0xFFFF6F00)))
                    } else {
                        Brush.verticalGradient(listOf(baseBg1, baseBg2))
                    },
                    contentColor = if (isPressed) Color.White else Color(0xFFFF9F1C),
                    borderColor = if (isPressed) Color(0xFFFF9F1C) else Color(0xFF5E3922),
                    shadowColor = Color(0x60FF9500)
                )
            }
        }

        ButtonVariant.FUNCTION -> {
            val baseBg1 = if (isPressed) Color(0xFF2D3748) else Color(0xFF222834)
            val baseBg2 = if (isPressed) Color(0xFF212936) else Color(0xFF1A1F2A)
            ButtonColorScheme(
                backgroundBrush = Brush.verticalGradient(listOf(baseBg1, baseBg2)),
                contentColor = Color(0xFF38BDF8),
                borderColor = if (isPressed) Color(0xFF38BDF8) else Color(0xFF2C394E),
                shadowColor = Color(0x600284C7)
            )
        }

        ButtonVariant.EQUALS -> {
            val grad1 = if (isPressed) Color(0xFFFF6D00) else Color(0xFFFF8500)
            val grad2 = if (isPressed) Color(0xFFE65100) else Color(0xFFFF5100)
            ButtonColorScheme(
                backgroundBrush = Brush.linearGradient(listOf(grad1, grad2)),
                contentColor = Color.White,
                borderColor = Color(0xFFFFC046),
                shadowColor = Color(0x90FF6D00)
            )
        }

        ButtonVariant.SCIENTIFIC -> {
            val baseBg1 = if (isPressed) Color(0xFF2A2E3B) else Color(0xFF1B1E28)
            val baseBg2 = if (isPressed) Color(0xFF1E212B) else Color(0xFF14161F)
            ButtonColorScheme(
                backgroundBrush = Brush.verticalGradient(listOf(baseBg1, baseBg2)),
                contentColor = Color(0xFFA5B4FC),
                borderColor = if (isPressed) Color(0xFFA5B4FC) else Color(0xFF2D3345),
                shadowColor = Color(0x406366F1)
            )
        }
    }
}
