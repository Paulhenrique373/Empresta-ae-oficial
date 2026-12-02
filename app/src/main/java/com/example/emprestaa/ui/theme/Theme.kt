package com.example.emprestaa.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** true quando "Contraste alto" está ligado; usado onde o app aplica transparência fixa em cores. */
val LocalAltoContraste = compositionLocalOf { false }

private val LightColorScheme = lightColorScheme(
    primary = BrandNavy,
    onPrimary = BrandWhite,
    primaryContainer = SoftBlue,
    onPrimaryContainer = BrandNavy,
    secondary = BrandYellow,
    onSecondary = BrandNavy,
    secondaryContainer = Color(0xFFFFF2C9),
    onSecondaryContainer = Color(0xFF3D2B00),
    tertiary = InfoBlue,
    onTertiary = BrandWhite,
    error = ErrorRed,
    onError = BrandWhite,
    errorContainer = Color(0xFFFBE3E1),
    onErrorContainer = Color(0xFF5C100C),
    background = LightBackground,
    onBackground = TextPrimary,
    surface = LightSurface,
    onSurface = TextPrimary,
    surfaceVariant = SoftBlue,
    onSurfaceVariant = TextSecondary,
    outline = FieldBorder,
    outlineVariant = BorderNeutral,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF9FBFE),
    surfaceContainer = Color(0xFFF1F5FA),
    surfaceContainerHigh = Color(0xFFEBF0F7),
    surfaceContainerHighest = Color(0xFFE5EBF4),
    inverseSurface = TextPrimary,
    inverseOnSurface = LightBackground,
    inversePrimary = BrandYellow
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = Color(0xFFEAF2FC),
    secondary = BrandYellow,
    onSecondary = Color(0xFF302200),
    secondaryContainer = Color(0xFF5A4300),
    onSecondaryContainer = Color(0xFFFFE7A0),
    tertiary = Color(0xFF9BB8D8),
    onTertiary = Color(0xFF102640),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF5C1A16),
    onErrorContainer = Color(0xFFFFDAD6),
    background = DarkBackground,
    onBackground = Color(0xFFF0F4F9),
    surface = DarkSurface,
    onSurface = Color(0xFFF0F4F9),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = Color(0xFF6F89A5),
    outlineVariant = Color(0xFF344D67)
)

// Esquemas de alto contraste preservam a identidade e reforçam leitura e contornos.
private val HighContrastLightColorScheme = lightColorScheme(
    primary = Color(0xFF06234A), onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE8F7), onPrimaryContainer = Color(0xFF00152F),
    secondary = Color(0xFFFFC928), onSecondary = Color(0xFF171000),
    secondaryContainer = Color(0xFFFFE9A3), onSecondaryContainer = Color(0xFF211700),
    tertiary = Color(0xFF365D85), onTertiary = Color.White,
    error = Color(0xFF9B1C13), onError = Color.White,
    errorContainer = Color(0xFFFFE3E0), onErrorContainer = Color(0xFF410002),
    background = Color.White, onBackground = Color.Black,
    surface = Color.White, onSurface = Color.Black,
    surfaceVariant = Color(0xFFE7EEF7), onSurfaceVariant = Color(0xFF172B43),
    outline = Color(0xFF34465B), outlineVariant = Color(0xFF34465B)
)

private val HighContrastDarkColorScheme = darkColorScheme(
    primary = Color(0xFFBBD7F7), onPrimary = Color(0xFF001A31),
    primaryContainer = Color(0xFF244D7A), onPrimaryContainer = Color.White,
    secondary = Color(0xFFFFD54F), onSecondary = Color(0xFF171000),
    secondaryContainer = Color(0xFF624A00), onSecondaryContainer = Color.White,
    tertiary = Color(0xFFB8D7F5), onTertiary = Color(0xFF001A31),
    error = Color(0xFFFFB4AB), onError = Color(0xFF410002),
    errorContainer = Color(0xFF5C1A16), onErrorContainer = Color.White,
    background = Color(0xFF000D1A), onBackground = Color.White,
    surface = Color(0xFF07182B), onSurface = Color.White,
    surfaceVariant = Color(0xFF183653), onSurfaceVariant = Color(0xFFE4EDF7),
    outline = Color(0xFFD1E2F4), outlineVariant = Color(0xFFB7CFE8)
)

// Cantos em escala única: tudo que o Material desenha (botões, chips, diálogos, menus) segue o mesmo ritmo.
private val EmprestaShapesTheme = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EmprestaAêTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    altoContraste: Boolean = false,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalAltoContraste provides altoContraste) {
        MaterialTheme(
            colorScheme = when {
                altoContraste && darkTheme -> HighContrastDarkColorScheme
                altoContraste -> HighContrastLightColorScheme
                darkTheme -> DarkColorScheme
                else -> LightColorScheme
            },
            typography = Typography,
            shapes = EmprestaShapesTheme,
            content = content
        )
    }
}
