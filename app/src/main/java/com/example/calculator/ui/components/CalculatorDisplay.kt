package com.example.calculator.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.viewmodel.CalculatorUiState
import kotlin.math.abs

@Composable
fun CalculatorDisplay(
    uiState: CalculatorUiState,
    onToggleDegreeMode: () -> Unit,
    onToggleScientific: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenConverter: () -> Unit,
    onToggleHaptic: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleTheme: () -> Unit,
    onSwipeDelete: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var cumulativeDrag by remember { mutableFloatStateOf(0f) }
    val currentOnSwipeDelete by rememberUpdatedState(onSwipeDelete)

    LaunchedEffect(uiState.expression) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(
                if (uiState.isIosTheme) RoundedCornerShape(0.dp)
                else RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .background(
                if (uiState.isIosTheme) {
                    Brush.verticalGradient(listOf(Color.Black, Color.Black))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFF13151B), Color(0xFF0F1117)))
                }
            )
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Row 1: Theme switcher on left, utility action icons on right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Theme segmented control: [ iOS | Neo ]
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (uiState.isIosTheme) Color(0xFF1C1C1E) else Color(0xFF1E2430),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onToggleTheme() }
                    .testTag("theme_toggle_segmented")
            ) {
                Row(
                    modifier = Modifier.padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // iOS Option Pill
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = if (uiState.isIosTheme) Color(0xFF3A3A3C) else Color.Transparent
                    ) {
                        Text(
                            text = "iOS",
                            color = if (uiState.isIosTheme) Color.White else Color(0xFF8E8E93),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    // Neo Option Pill
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = if (!uiState.isIosTheme) Color(0xFF0284C7) else Color.Transparent
                    ) {
                        Text(
                            text = "Neo",
                            color = if (!uiState.isIosTheme) Color.White else Color(0xFF8E8E93),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Right utility icons: Sound, Vibrate, Converter, History, About
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.size(36.dp).testTag("sound_toggle")
                ) {
                    Icon(
                        imageVector = if (uiState.soundFeedbackEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeMute,
                        contentDescription = "Toggle Sound",
                        tint = if (uiState.soundFeedbackEnabled) {
                            if (uiState.isIosTheme) Color(0xFFFF9F0A) else Color(0xFF38BDF8)
                        } else Color(0xFF64748B),
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(
                    onClick = onToggleHaptic,
                    modifier = Modifier.size(36.dp).testTag("haptic_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Default.Vibration,
                        contentDescription = "Toggle Haptics",
                        tint = if (uiState.hapticFeedbackEnabled) {
                            if (uiState.isIosTheme) Color(0xFFFF9F0A) else Color(0xFFFF9F1C)
                        } else Color(0xFF64748B),
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(
                    onClick = onOpenConverter,
                    modifier = Modifier.size(36.dp).testTag("converter_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "Unit Converter",
                        tint = Color(0xFFE2E8F0),
                        modifier = Modifier.size(21.dp)
                    )
                }

                IconButton(
                    onClick = onOpenHistory,
                    modifier = Modifier.size(36.dp).testTag("history_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (uiState.history.isNotEmpty()) {
                                Badge(
                                    containerColor = Color(0xFFFF9F0A),
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = uiState.history.size.coerceAtMost(99).toString(),
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Calculation History",
                            tint = Color(0xFFE2E8F0),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onOpenAbout,
                    modifier = Modifier.size(36.dp).testTag("about_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "About & Copyright",
                        tint = if (uiState.isIosTheme) Color(0xFFFF9F0A) else Color(0xFF38BDF8),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Row 2: DEG/RAD & SCI mode chips with generous breathing room
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (uiState.isIosTheme) Color(0xFF1C1C1E) else Color(0xFF1F2430),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleDegreeMode() }
                    .testTag("deg_rad_toggle")
            ) {
                Text(
                    text = if (uiState.isDegreeMode) "DEG" else "RAD",
                    color = if (uiState.isIosTheme) Color(0xFFFF9F0A) else Color(0xFF38BDF8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (uiState.isScientificExpanded) {
                    if (uiState.isIosTheme) Color(0xFFFF9F0A) else Color(0xFF312E81)
                } else {
                    if (uiState.isIosTheme) Color(0xFF1C1C1E) else Color(0xFF1F2430)
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleScientific() }
                    .testTag("scientific_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = "Scientific Mode",
                        tint = if (uiState.isScientificExpanded) {
                            if (uiState.isIosTheme) Color.Black else Color(0xFFA5B4FC)
                        } else {
                            Color(0xFF8E8E93)
                        },
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "SCI",
                        color = if (uiState.isScientificExpanded) {
                            if (uiState.isIosTheme) Color.Black else Color(0xFFA5B4FC)
                        } else {
                            Color(0xFF8E8E93)
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(if (uiState.isScientificExpanded) 8.dp else if (uiState.isIosTheme) 20.dp else 14.dp))

        // Main Display with Swipe-to-Delete Gesture
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { cumulativeDrag = 0f },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            cumulativeDrag += dragAmount
                            if (abs(cumulativeDrag) > 30f) {
                                currentOnSwipeDelete()
                                cumulativeDrag = 0f
                            }
                        }
                    )
                }
                .clickable {
                    if (uiState.expression.isNotEmpty()) {
                        copyToClipboard(context, uiState.expression, "Copied")
                    }
                }
                .testTag("expression_display"),
            contentAlignment = Alignment.CenterEnd
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val displayExpr = if (uiState.expression.isEmpty()) "0" else uiState.expression

                val fontSize = when {
                    uiState.isScientificExpanded -> if (displayExpr.length > 10) 28.sp else 40.sp
                    displayExpr.length <= 6 -> if (uiState.isIosTheme) 68.sp else 46.sp
                    displayExpr.length <= 8 -> if (uiState.isIosTheme) 52.sp else 38.sp
                    displayExpr.length <= 11 -> if (uiState.isIosTheme) 42.sp else 32.sp
                    else -> 32.sp
                }

                Text(
                    text = displayExpr,
                    color = if (uiState.expression.isEmpty()) Color(0xFF666666) else Color.White,
                    fontSize = fontSize,
                    fontWeight = if (uiState.isIosTheme) FontWeight.Light else FontWeight.Medium,
                    letterSpacing = (-0.5).sp,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.End,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Live preview, error message, or swipe-to-delete gesture hint
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage,
                    color = Color(0xFFF87171),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("error_message")
                )
            } else if (uiState.liveResult.isNotEmpty() && uiState.liveResult != uiState.expression) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier
                        .clickable { copyToClipboard(context, uiState.liveResult, "Copied") }
                        .testTag("live_preview_result")
                ) {
                    Text(
                        text = "= ",
                        color = Color(0xFF8E8E93),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Normal
                    )
                    Text(
                        text = uiState.liveResult,
                        color = if (uiState.isIosTheme) Color(0xFFFF9F0A) else Color(0xFF38BDF8),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else if (uiState.expression.isNotEmpty()) {
                Text(
                    text = "Swipe to delete",
                    color = Color(0xFF555555),
                    fontSize = 11.sp,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String, toastMsg: String) {
    try {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Calculator", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
    } catch (_: Exception) {}
}
