package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val TurfDarkColorScheme = darkColorScheme(
    primary = LavenderAccent,
    onPrimary = DeepPlum,
    primaryContainer = RoyalMauve,
    onPrimaryContainer = Color.White,
    secondary = RoyalMauve,
    onSecondary = Color.White,
    secondaryContainer = PlumSurfaceDark,
    onSecondaryContainer = LavenderAccent,
    background = DeepPlumDarker,
    onBackground = Color.White,
    surface = DeepPlum,
    onSurface = Color.White,
    surfaceVariant = PlumSurfaceDark,
    onSurfaceVariant = Color(0xFFD5CEDB),
    outline = Color(0xFF4B3857)
)

private val TurfLightColorScheme = lightColorScheme(
    primary = RoyalMauve,
    onPrimary = Color.White,
    primaryContainer = SoftLavenderBg,
    onPrimaryContainer = DeepPlum,
    secondary = DeepPlum,
    onSecondary = Color.White,
    secondaryContainer = LavenderAccent,
    onSecondaryContainer = DeepPlum,
    tertiary = EmeraldFresh,
    background = Color.White,
    onBackground = InkDark,
    surface = Color.White,
    onSurface = InkDark,
    surfaceVariant = SoftLavenderSurface,
    onSurfaceVariant = InkMuted,
    outline = SubtleBorder
)

val TurfPulseShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TurfPulseTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> TurfDarkColorScheme
        else -> TurfLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TurfPulseTypography,
        shapes = TurfPulseShapes,
        content = content
    )
}
