package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

val MuktaFontFamily = FontFamily(
    Font(R.font.mukta_regular, FontWeight.Normal),
    Font(R.font.mukta_regular, FontWeight.Medium),
    Font(R.font.mukta_bold, FontWeight.SemiBold),
    Font(R.font.mukta_bold, FontWeight.Bold),
    Font(R.font.mukta_bold, FontWeight.ExtraBold),
)

val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.Bold),
)

val VlpTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = MuktaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = MuktaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = MuktaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = MuktaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 23.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = MuktaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = MuktaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = MuktaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = MuktaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = MuktaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = MuktaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = MuktaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    ),
)

val VlpShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

private val DarkColorScheme = darkColorScheme(
    primary = ChaiDarkAccent,
    onPrimary = ChaiDarkOnAccent,
    primaryContainer = ChaiDarkWarningBg,
    onPrimaryContainer = ChaiDarkWarning,
    secondary = ChaiDarkTextMuted,
    onSecondary = ChaiDarkBg,
    secondaryContainer = ChaiDarkHover,
    onSecondaryContainer = ChaiDarkText,
    tertiary = ChaiDarkSuccess,
    onTertiary = ChaiDarkBg,
    tertiaryContainer = ChaiDarkSuccessBg,
    onTertiaryContainer = ChaiDarkSuccess,
    background = ChaiDarkBg,
    onBackground = ChaiDarkText,
    surface = ChaiDarkElevated,
    onSurface = ChaiDarkText,
    surfaceVariant = ChaiDarkHover,
    onSurfaceVariant = ChaiDarkTextMuted,
    surfaceContainerLowest = ChaiDarkBg,
    surfaceContainerLow = ChaiDarkSidebar,
    surfaceContainer = ChaiDarkElevated,
    surfaceContainerHigh = ChaiDarkHover,
    surfaceContainerHighest = ChaiDarkBorderStrong,
    outline = ChaiDarkBorder,
    outlineVariant = ChaiDarkBorderStrong,
    error = ChaiDarkDanger,
    onError = ChaiDarkBg,
    errorContainer = ChaiDarkDangerBg,
    onErrorContainer = ChaiDarkDanger,
)

private val LightColorScheme = lightColorScheme(
    primary = ChaiLightAccent,
    onPrimary = ChaiLightOnAccent,
    primaryContainer = ChaiLightWarningBg,
    onPrimaryContainer = ChaiLightWarning,
    secondary = ChaiLightTextMuted,
    onSecondary = ChaiLightElevated,
    secondaryContainer = ChaiLightHover,
    onSecondaryContainer = ChaiLightText,
    tertiary = ChaiLightSuccess,
    onTertiary = ChaiLightElevated,
    tertiaryContainer = ChaiLightSuccessBg,
    onTertiaryContainer = ChaiLightSuccess,
    background = ChaiLightBg,
    onBackground = ChaiLightText,
    surface = ChaiLightElevated,
    onSurface = ChaiLightText,
    surfaceVariant = ChaiLightHover,
    onSurfaceVariant = ChaiLightTextMuted,
    surfaceContainerLowest = ChaiLightElevated,
    surfaceContainerLow = ChaiLightSidebar,
    surfaceContainer = ChaiLightElevated,
    surfaceContainerHigh = ChaiLightHover,
    surfaceContainerHighest = ChaiLightBorderStrong,
    outline = ChaiLightBorder,
    outlineVariant = ChaiLightBorderStrong,
    error = ChaiLightDanger,
    onError = ChaiLightElevated,
    errorContainer = ChaiLightDangerBg,
    onErrorContainer = ChaiLightDanger,
)

@Composable
fun VlpTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkVlpColors else LightVlpColors

    CompositionLocalProvider(LocalVlpColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VlpTypography,
            shapes = VlpShapes,
            content = content,
        )
    }
}

object VlpColors {
    val current: VlpSemanticColors
        @Composable get() = LocalVlpColors.current
}
