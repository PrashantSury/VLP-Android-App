package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Chai Light palette — taken verbatim from src/vlp/dashboard/static/css/themes.css
val ChaiLightBg = Color(0xFFFBF8F3)
val ChaiLightElevated = Color(0xFFFFFEFC)
val ChaiLightSidebar = Color(0xFFF8F3EA)
val ChaiLightHover = Color(0xFFF4ECE0)
val ChaiLightBorder = Color(0xFFE4DBD0)
val ChaiLightBorderStrong = Color(0xFFD8CEC3)
val ChaiLightText = Color(0xFF1A1715)
val ChaiLightTextMuted = Color(0xFF5C534A)
val ChaiLightTextSubtle = Color(0xFF6B6157)
val ChaiLightAccent = Color(0xFF8A5A12)
val ChaiLightAccentHover = Color(0xFF6E4710)
val ChaiLightOnAccent = Color(0xFFFFFEFC)
val ChaiLightSuccess = Color(0xFF15803D)
val ChaiLightSuccessBg = Color(0xFFEEF8F1)
val ChaiLightWarning = Color(0xFF7A4F0D)
val ChaiLightWarningBg = Color(0xFFF8EFE0)
val ChaiLightDanger = Color(0xFFB4232F)
val ChaiLightDangerBg = Color(0xFFFBECEB)
val ChaiLightInfo = Color(0xFF6B4A1F)

// Chai Dark palette — taken verbatim from src/vlp/dashboard/static/css/themes.css
val ChaiDarkBg = Color(0xFF0E0D0C)
val ChaiDarkElevated = Color(0xFF171513)
val ChaiDarkSidebar = Color(0xFF121110)
val ChaiDarkHover = Color(0xFF262220)
val ChaiDarkBorder = Color(0xFF2E2925)
val ChaiDarkBorderStrong = Color(0xFF3A332E)
val ChaiDarkText = Color(0xFFF3EEE8)
val ChaiDarkTextMuted = Color(0xFFBDB3A9)
val ChaiDarkTextSubtle = Color(0xFFA39A90)
val ChaiDarkAccent = Color(0xFFE3A85F)
val ChaiDarkAccentHover = Color(0xFFF3DFB8)
val ChaiDarkOnAccent = Color(0xFF1A1715)
val ChaiDarkSuccess = Color(0xFF4ADE80)
val ChaiDarkSuccessBg = Color(0xFF14301F)
val ChaiDarkWarning = Color(0xFFF3DFB8)
val ChaiDarkWarningBg = Color(0xFF3A2C17)
val ChaiDarkDanger = Color(0xFFF29BB3)
val ChaiDarkDangerBg = Color(0xFF3D1A24)
val ChaiDarkInfo = Color(0xFFF3DFB8)

@Immutable
data class VlpSemanticColors(
    val bg: Color,
    val bgElevated: Color,
    val bgSidebar: Color,
    val bgHover: Color,
    val border: Color,
    val borderStrong: Color,
    val text: Color,
    val textMuted: Color,
    val textSubtle: Color,
    val accent: Color,
    val accentHover: Color,
    val onAccent: Color,
    val success: Color,
    val successBg: Color,
    val warning: Color,
    val warningBg: Color,
    val danger: Color,
    val dangerBg: Color,
    val info: Color,
    val infoBg: Color,
    val isDark: Boolean,
)

val LightVlpColors = VlpSemanticColors(
    bg = ChaiLightBg,
    bgElevated = ChaiLightElevated,
    bgSidebar = ChaiLightSidebar,
    bgHover = ChaiLightHover,
    border = ChaiLightBorder,
    borderStrong = ChaiLightBorderStrong,
    text = ChaiLightText,
    textMuted = ChaiLightTextMuted,
    textSubtle = ChaiLightTextSubtle,
    accent = ChaiLightAccent,
    accentHover = ChaiLightAccentHover,
    onAccent = ChaiLightOnAccent,
    success = ChaiLightSuccess,
    successBg = ChaiLightSuccessBg,
    warning = ChaiLightWarning,
    warningBg = ChaiLightWarningBg,
    danger = ChaiLightDanger,
    dangerBg = ChaiLightDangerBg,
    info = ChaiLightInfo,
    infoBg = ChaiLightHover,
    isDark = false,
)

val DarkVlpColors = VlpSemanticColors(
    bg = ChaiDarkBg,
    bgElevated = ChaiDarkElevated,
    bgSidebar = ChaiDarkSidebar,
    bgHover = ChaiDarkHover,
    border = ChaiDarkBorder,
    borderStrong = ChaiDarkBorderStrong,
    text = ChaiDarkText,
    textMuted = ChaiDarkTextMuted,
    textSubtle = ChaiDarkTextSubtle,
    accent = ChaiDarkAccent,
    accentHover = ChaiDarkAccentHover,
    onAccent = ChaiDarkOnAccent,
    success = ChaiDarkSuccess,
    successBg = ChaiDarkSuccessBg,
    warning = ChaiDarkWarning,
    warningBg = ChaiDarkWarningBg,
    danger = ChaiDarkDanger,
    dangerBg = ChaiDarkDangerBg,
    info = ChaiDarkInfo,
    infoBg = ChaiDarkHover,
    isDark = true,
)

val LocalVlpColors = staticCompositionLocalOf { DarkVlpColors }
