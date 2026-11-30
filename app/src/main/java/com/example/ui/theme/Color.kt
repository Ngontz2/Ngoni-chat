package com.example.ui.theme

import androidx.compose.ui.graphics.Color

val NgoniBg = Color(0xFF0B0710)
val NgoniSurface = Color(0xFF171021)
val NgoniSurfaceVariant = Color(0xFF241A35)
val NgoniLine = Color(0x17FFFFFF)
val NgoniText = Color(0xFFFFF8EC)
val NgoniMuted = Color(0xFFA99DBA)
val NgoniGold = Color(0xFFFFC145)
val NgoniOrange = Color(0xFFFF6B3D)
val NgoniGreen = Color(0xFF10C98F)
val NgoniRed = Color(0xFFFF4D6D)
val NgoniDarkInk = Color(0xFF1A1020)

val AvatarPaletteHex = listOf(
    "#FFC145",
    "#10C98F",
    "#FF5A5F",
    "#7C6CFF",
    "#FF8A3D",
    "#2EC4F1"
)

fun parseHexColor(hex: String, fallback: Color = NgoniGold): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(fallback)
}
