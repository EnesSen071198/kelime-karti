package com.enes.kelimekarti.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Indigo = Color(0xFF4F46E5)
val Violet = Color(0xFF7C3AED)
val Flame = Color(0xFFF97316)
val Mint = Color(0xFF10B981)
val Amber = Color(0xFFF59E0B)
val Rose = Color(0xFFEF4444)

private val Light = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Violet,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF2E1065),
    tertiary = Flame,
    background = Color(0xFFF7F7FB),
    surface = Color.White,
    surfaceVariant = Color(0xFFF1F1F7),
)

private val Dark = darkColorScheme(
    primary = Color(0xFFA5B4FC),
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = Color(0xFF3730A3),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFFC4B5FD),
    secondaryContainer = Color(0xFF4C1D95),
    onSecondaryContainer = Color(0xFFEDE9FE),
    tertiary = Flame,
    background = Color(0xFF0F0F17),
    surface = Color(0xFF181824),
    surfaceVariant = Color(0xFF232333),
)

@Composable
fun KelimeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}

fun levelColor(level: String?): Color = when (level) {
    "A1" -> Color(0xFF22C55E)
    "A2" -> Color(0xFF84CC16)
    "B1" -> Color(0xFFEAB308)
    "B2" -> Color(0xFFF97316)
    "C1" -> Color(0xFFEF4444)
    "C2" -> Color(0xFFA21CAF)
    else -> Color(0xFF6B7280)
}

fun levelDescription(level: String): String = when (level) {
    "A1" -> "Başlangıç"
    "A2" -> "Temel"
    "B1" -> "Orta"
    "B2" -> "Orta üstü (YDS çekirdeği)"
    "C1" -> "İleri"
    "C2" -> "Uzman"
    else -> ""
}
