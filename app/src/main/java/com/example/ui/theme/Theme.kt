package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = MintContainer,
    onPrimaryContainer = OnMintContainer,
    secondary = EmeraldDark,
    onSecondary = Color.White,
    secondaryContainer = MintContainerSoft,
    onSecondaryContainer = OnMintContainer,
    tertiary = ExpenseRed,
    onTertiary = Color.White,
    tertiaryContainer = ExpenseContainer,
    onTertiaryContainer = OnExpenseContainer,
    background = CanvasLight,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = InkSecondary,
    outline = MintBorder,
    outlineVariant = Color(0xFFE5EFE9),
    error = ExpenseRed,
    onError = Color.White,
    errorContainer = ExpenseContainer,
    onErrorContainer = OnExpenseContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldDarkPrimary,
    onPrimary = OnEmeraldDarkPrimary,
    primaryContainer = Color(0xFF0A472B),
    onPrimaryContainer = MintContainer,
    secondary = EmeraldLight,
    onSecondary = OnEmeraldDarkPrimary,
    secondaryContainer = SurfaceDarkElevated,
    onSecondaryContainer = InkDarkPrimary,
    tertiary = ExpenseDarkRed,
    onTertiary = Color(0xFF490006),
    tertiaryContainer = Color(0xFF4C1919),
    onTertiaryContainer = Color(0xFFFFDADA),
    background = CanvasDark,
    onBackground = InkDarkPrimary,
    surface = SurfaceDark,
    onSurface = InkDarkPrimary,
    surfaceVariant = SurfaceDarkElevated,
    onSurfaceVariant = InkDarkSecondary,
    outline = BorderDark,
    outlineVariant = Color(0xFF1D2F26),
    error = ExpenseDarkRed,
    onError = Color(0xFF490006)
)

val PesaTrackShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PesaTrackTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PesaTrackTypography,
        shapes = PesaTrackShapes,
        content = content
    )
}
