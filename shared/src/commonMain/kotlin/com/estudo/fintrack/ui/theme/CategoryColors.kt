package com.estudo.fintrack.ui.theme


import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun categoryColor(name: String): Color {
    val dark = isSystemInDarkTheme()
    return when (name) {
        "Comida" -> if (dark) Color(0xFF5AA9FF) else Color(0xFF2F7FD6)
        "Hogar" -> if (dark) Color(0xFF4DD0E1) else Color(0xFF0E8FA3)
        "Ocio" -> if (dark) Color(0xFFE07BD0) else Color(0xFFB4479F)
        "Salud" -> if (dark) Color(0xFFCDB590) else Color(0xFF8C7448)
        "Transporte" -> if (dark) Color(0xFF8C9BB5) else Color(0xFF5E6C86)
        "Nómina" -> incomeColor()
        else -> if (dark) Color(0xFF6B6E76) else Color(0xFF9A9CA3)
    }
}