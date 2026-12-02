package com.aistudio.toonflow.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.toonflow.R
import com.aistudio.toonflow.data.model.StudioSettingsState
import com.aistudio.toonflow.data.model.ThemeMode

val DisplayFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

val BodyFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold)
)

val MonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium)
)

val CyanAccent = Color(0xFF25DCCC)
val VioletAccent = Color(0xFF765BD3)
val EmeraldSuccess = Color(0xFF22C55E)
val AmberWarning = Color(0xFFF59E0B)

@Composable
fun ToonflowTheme(
    settings: StudioSettingsState,
    content: @Composable () -> Unit
) {
    val useDark = when (settings.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val primary = Color(settings.primaryColorHex)
    val scale = settings.fontScalePercent / 100f
    val radius = settings.cornerRadiusDp.dp

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color(0xFF06131F),
            primaryContainer = primary.copy(alpha = 0.18f),
            onPrimaryContainer = primary.copy(alpha = 0.95f),
            secondary = CyanAccent,
            onSecondary = Color(0xFF041C1A),
            secondaryContainer = Color(0xFF132D33),
            onSecondaryContainer = CyanAccent,
            tertiary = VioletAccent,
            onTertiary = Color.White,
            background = Color(0xFF0B0E14),
            onBackground = Color(0xFFF1F5F9),
            surface = Color(0xFF12161F),
            onSurface = Color(0xFFF1F5F9),
            surfaceVariant = Color(0xFF1A202C),
            onSurfaceVariant = Color(0xFF94A3B8),
            surfaceContainerLowest = Color(0xFF080A0F),
            surfaceContainerLow = Color(0xFF10141C),
            surfaceContainer = Color(0xFF161B26),
            surfaceContainerHigh = Color(0xFF1E2432),
            surfaceContainerHighest = Color(0xFF262E3F),
            outline = Color(0xFF2D3748),
            outlineVariant = Color(0xFF1F2633),
            error = Color(0xFFEF4444),
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primary.copy(alpha = 0.14f),
            onPrimaryContainer = primary,
            secondary = Color(0xFF0D9488),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFCCFBF1),
            onSecondaryContainer = Color(0xFF134E4A),
            tertiary = VioletAccent,
            onTertiary = Color.White,
            background = Color(0xFFF5F7FB),
            onBackground = Color(0xFF0F172A),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color(0xFFE9EEF6),
            onSurfaceVariant = Color(0xFF475569),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF8FAFC),
            surfaceContainer = Color(0xFFF1F5F9),
            surfaceContainerHigh = Color(0xFFE2E8F0),
            surfaceContainerHighest = Color(0xFFD5DEE9),
            outline = Color(0xFFCBD5E1),
            outlineVariant = Color(0xFFE2E8F0),
            error = Color(0xFFDC2626),
            onError = Color.White
        )
    }

    val typography = Typography(
        displaySmall = TextStyle(
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (28 * scale).sp,
            lineHeight = (34 * scale).sp,
            letterSpacing = (-0.5).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (22 * scale).sp,
            lineHeight = (28 * scale).sp
        ),
        titleLarge = TextStyle(
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18 * scale).sp,
            lineHeight = (24 * scale).sp
        ),
        titleMedium = TextStyle(
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (15 * scale).sp,
            lineHeight = (21 * scale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (15 * scale).sp,
            lineHeight = (22 * scale).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (13.5 * scale).sp,
            lineHeight = (19 * scale).sp
        ),
        labelLarge = TextStyle(
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (13 * scale).sp,
            lineHeight = (18 * scale).sp
        ),
        labelMedium = TextStyle(
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11.5 * scale).sp,
            lineHeight = (16 * scale).sp
        ),
        labelSmall = TextStyle(
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (10.5 * scale).sp,
            lineHeight = (14 * scale).sp
        )
    )

    val shapes = Shapes(
        extraSmall = RoundedCornerShape((settings.cornerRadiusDp * 0.4f).dp),
        small = RoundedCornerShape((settings.cornerRadiusDp * 0.65f).dp),
        medium = RoundedCornerShape(radius),
        large = RoundedCornerShape((settings.cornerRadiusDp * 1.4f).dp),
        extraLarge = RoundedCornerShape((settings.cornerRadiusDp * 2f).dp)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = shapes,
        content = content
    )
}
