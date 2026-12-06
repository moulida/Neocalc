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

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.calculator.ui.CalculatorScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0F1117)
                ) {
                    CalculatorScreen()
                }
            }
        }
    }
}
