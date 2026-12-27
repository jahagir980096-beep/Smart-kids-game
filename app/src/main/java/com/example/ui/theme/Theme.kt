package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = BrandPink,
    onPrimary = Color(0xFFFFF4F8),
    primaryContainer = BrandPinkContainer,
    onPrimaryContainer = OnBrandPinkContainer,
    secondary = SunYellow,
    onSecondary = OnSunYellowContainer,
    secondaryContainer = SunYellowContainer,
    onSecondaryContainer = OnSunYellowContainer,
    tertiary = FreshMint,
    onTertiary = Color(0xFFF4FFF9),
    tertiaryContainer = FreshMintContainer,
    onTertiaryContainer = OnFreshMintContainer,
    error = CoralPinkDark,
    onError = Color(0xFFFFF4F8),
    errorContainer = CoralPinkContainer,
    onErrorContainer = OnCoralPinkContainer,
    background = SoftWhiteCanvas,
    onBackground = DeepInk,
    surface = PureCard,
    onSurface = DeepInk,
    surfaceVariant = SoftBlushSurface,
    onSurfaceVariant = MutedInk,
    outline = OutlineTint,
    outlineVariant = Color(0xFFE0C5D3),
)

private val DarkColorScheme = darkColorScheme(
    primary = NightPink,
    onPrimary = Color(0xFF470821),
    primaryContainer = NightPinkContainer,
    onPrimaryContainer = NightInk,
    secondary = NightYellow,
    onSecondary = Color(0xFF3A2600),
    secondaryContainer = NightYellowContainer,
    onSecondaryContainer = NightYellow,
    tertiary = NightMint,
    onTertiary = Color(0xFF003828),
    tertiaryContainer = NightMintContainer,
    onTertiaryContainer = NightMint,
    error = NightPink,
    onError = Color(0xFF470821),
    errorContainer = NightErrorContainer,
    onErrorContainer = Color(0xFFFFD8E4),
    background = NightCanvas,
    onBackground = NightInk,
    surface = NightCard,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = NightMutedInk,
    outline = Color(0xFF5A4566),
    outlineVariant = Color(0xFF382A44),
)

val PlayZoneShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

enum class ThemeMode(val code: String, val labelNe: String, val labelEn: String) {
    LIGHT("LIGHT", "हल्का गुलाबी", "Soft Pink"),
    DARK("DARK", "डार्क मोड", "Dark Mode"),
    SYSTEM("SYSTEM", "सिस्टम", "System");

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelNe

    companion object {
        fun fromCode(raw: String?): ThemeMode =
            entries.firstOrNull { it.code == raw } ?: LIGHT
    }
}

@Composable
fun MySmartSchoolTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PlayZoneShapes,
        content = content
    )
}
