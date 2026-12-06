package com.example.calculator.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat

enum class ConverterCategory(val title: String, val units: List<String>) {
    LENGTH("Length", listOf("Meters (m)", "Kilometers (km)", "Centimeters (cm)", "Feet (ft)", "Inches (in)", "Miles (mi)", "Yards (yd)")),
    MASS("Mass", listOf("Kilograms (kg)", "Grams (g)", "Pounds (lb)", "Ounces (oz)", "Milligrams (mg)", "Stones (st)")),
    TEMPERATURE("Temp", listOf("Celsius (°C)", "Fahrenheit (°F)", "Kelvin (K)")),
    DATA("Data", listOf("Megabytes (MB)", "Gigabytes (GB)", "Terabytes (TB)", "Kilobytes (KB)", "Bytes (B)")),
    SPEED("Speed", listOf("km/h", "mph", "m/s", "knots"))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterSheet(
    isOpen: Boolean,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember { mutableStateOf(ConverterCategory.LENGTH) }
    var inputValue by remember { mutableStateOf("1") }
    var fromUnit by remember { mutableStateOf(selectedCategory.units[0]) }
    var toUnit by remember { mutableStateOf(selectedCategory.units[1]) }

    var fromExpanded by remember { mutableStateOf(false) }
    var toExpanded by remember { mutableStateOf(false) }

    val resultValue = remember(inputValue, fromUnit, toUnit, selectedCategory) {
        val num = inputValue.toDoubleOrNull() ?: 0.0
        convertUnits(num, fromUnit, toUnit, selectedCategory)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF161922),
        contentColor = Color(0xFFF1F5F9),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF334155))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            // Title
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Unit Converter",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Category selector tabs
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ConverterCategory.entries) { category ->
                    val isSelected = category == selectedCategory
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) Color(0xFF0284C7) else Color(0xFF222836),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                selectedCategory = category
                                fromUnit = category.units[0]
                                toUnit = category.units[1]
                            }
                            .testTag("converter_cat_${category.name}")
                    ) {
                        Text(
                            text = category.title,
                            color = if (isSelected) Color.White else Color(0xFF94A3B8),
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Input card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF1E222F),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF2D3546), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("FROM", fontSize = 11.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                        if (selectedCategory == ConverterCategory.TEMPERATURE) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF2B3242),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        inputValue = if (inputValue.startsWith("-")) {
                                            inputValue.drop(1)
                                        } else if (inputValue.isEmpty()) {
                                            "-"
                                        } else {
                                            "-$inputValue"
                                        }
                                    }
                                    .testTag("converter_sign_btn")
                            ) {
                                Text(
                                    text = "±",
                                    color = Color(0xFF38BDF8),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedTextField(
                            value = inputValue,
                            onValueChange = { inputValue = it },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF38BDF8),
                                unfocusedBorderColor = Color.Transparent
                            ),
                            textStyle = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("converter_input_field")
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        ExposedDropdownMenuBox(
                            expanded = fromExpanded,
                            onExpandedChange = { fromExpanded = it }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF2B3242),
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                            ) {
                                Text(
                                    text = fromUnit.split(" ")[0],
                                    color = Color(0xFF38BDF8),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                            ExposedDropdownMenu(
                                expanded = fromExpanded,
                                onDismissRequest = { fromExpanded = false },
                                modifier = Modifier.background(Color(0xFF1E222F))
                            ) {
                                selectedCategory.units.forEach { unit ->
                                    DropdownMenuItem(
                                        text = { Text(unit, color = Color.White) },
                                        onClick = {
                                            fromUnit = unit
                                            fromExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Swap button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = {
                        val temp = fromUnit
                        fromUnit = toUnit
                        toUnit = temp
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2A3142))
                        .testTag("converter_swap_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = "Swap units",
                        tint = Color(0xFFFF9500),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Output card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF1E222F),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF2D3546), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("TO", fontSize = 11.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = resultValue,
                            color = Color(0xFFFF9500),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("converter_result_text")
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        ExposedDropdownMenuBox(
                            expanded = toExpanded,
                            onExpandedChange = { toExpanded = it }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF2B3242),
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                            ) {
                                Text(
                                    text = toUnit.split(" ")[0],
                                    color = Color(0xFFFF9500),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                            ExposedDropdownMenu(
                                expanded = toExpanded,
                                onDismissRequest = { toExpanded = false },
                                modifier = Modifier.background(Color(0xFF1E222F))
                            ) {
                                selectedCategory.units.forEach { unit ->
                                    DropdownMenuItem(
                                        text = { Text(unit, color = Color.White) },
                                        onClick = {
                                            toUnit = unit
                                            toExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

private fun convertUnits(value: Double, from: String, to: String, category: ConverterCategory): String {
    val formatter = DecimalFormat("#,##0.######")
    if (from == to) return formatter.format(value)

    val converted = when (category) {
        ConverterCategory.LENGTH -> {
            val toMeters = when {
                from.startsWith("Meters") -> value
                from.startsWith("Kilometers") -> value * 1000.0
                from.startsWith("Centimeters") -> value / 100.0
                from.startsWith("Feet") -> value * 0.3048
                from.startsWith("Inches") -> value * 0.0254
                from.startsWith("Miles") -> value * 1609.344
                from.startsWith("Yards") -> value * 0.9144
                else -> value
            }
            when {
                to.startsWith("Meters") -> toMeters
                to.startsWith("Kilometers") -> toMeters / 1000.0
                to.startsWith("Centimeters") -> toMeters * 100.0
                to.startsWith("Feet") -> toMeters / 0.3048
                to.startsWith("Inches") -> toMeters / 0.0254
                to.startsWith("Miles") -> toMeters / 1609.344
                to.startsWith("Yards") -> toMeters / 0.9144
                else -> toMeters
            }
        }

        ConverterCategory.MASS -> {
            val toKg = when {
                from.startsWith("Kilograms") -> value
                from.startsWith("Grams") -> value / 1000.0
                from.startsWith("Pounds") -> value * 0.45359237
                from.startsWith("Ounces") -> value * 0.0283495
                from.startsWith("Milligrams") -> value / 1000000.0
                from.startsWith("Stones") -> value * 6.35029
                else -> value
            }
            when {
                to.startsWith("Kilograms") -> toKg
                to.startsWith("Grams") -> toKg * 1000.0
                to.startsWith("Pounds") -> toKg / 0.45359237
                to.startsWith("Ounces") -> toKg / 0.0283495
                to.startsWith("Milligrams") -> toKg * 1000000.0
                to.startsWith("Stones") -> toKg / 6.35029
                else -> toKg
            }
        }

        ConverterCategory.TEMPERATURE -> {
            val toC = when {
                from.startsWith("Celsius") -> value
                from.startsWith("Fahrenheit") -> (value - 32.0) * 5.0 / 9.0
                from.startsWith("Kelvin") -> value - 273.15
                else -> value
            }
            when {
                to.startsWith("Celsius") -> toC
                to.startsWith("Fahrenheit") -> (toC * 9.0 / 5.0) + 32.0
                to.startsWith("Kelvin") -> toC + 273.15
                else -> toC
            }
        }

        ConverterCategory.DATA -> {
            val toMB = when {
                from.startsWith("Megabytes") -> value
                from.startsWith("Gigabytes") -> value * 1024.0
                from.startsWith("Terabytes") -> value * 1024.0 * 1024.0
                from.startsWith("Kilobytes") -> value / 1024.0
                from.startsWith("Bytes") -> value / (1024.0 * 1024.0)
                else -> value
            }
            when {
                to.startsWith("Megabytes") -> toMB
                to.startsWith("Gigabytes") -> toMB / 1024.0
                to.startsWith("Terabytes") -> toMB / (1024.0 * 1024.0)
                to.startsWith("Kilobytes") -> toMB * 1024.0
                to.startsWith("Bytes") -> toMB * (1024.0 * 1024.0)
                else -> toMB
            }
        }

        ConverterCategory.SPEED -> {
            val toKmh = when {
                from == "km/h" -> value
                from == "mph" -> value * 1.60934
                from == "m/s" -> value * 3.6
                from == "knots" -> value * 1.852
                else -> value
            }
            when {
                to == "km/h" -> toKmh
                to == "mph" -> toKmh / 1.60934
                to == "m/s" -> toKmh / 3.6
                to == "knots" -> toKmh / 1.852
                else -> toKmh
            }
        }
    }

    val normalized = if (converted == 0.0) 0.0 else converted
    return formatter.format(normalized)
}
