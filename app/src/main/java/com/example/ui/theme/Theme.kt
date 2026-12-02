package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class AppExtendedColors(
    val mathPrimary: Color = MathNavy,
    val mathPrimaryDark: Color = MathNavyDark,
    val mathBackground: Color = MathChalkBackground,
    val mathSurface: Color = MathCardSurface,
    val mathKeySurface: Color = MathKeySurface,
    val mathOperatorSurface: Color = MathOperatorSurface,
    val mathAccent: Color = MathAmberAccent,
    val mathInk: Color = MathInk,
    val mathMutedInk: Color = MathMutedInk,
    val trafficGreen: Color = TrafficGreen,
    val trafficGreenBg: Color = TrafficGreenBg,
    val trafficYellow: Color = TrafficYellow,
    val trafficYellowBg: Color = TrafficYellowBg,
    val trafficRed: Color = TrafficRed,
    val trafficRedBg: Color = TrafficRedBg,
    val sakhiTealSoft: Color = SakhiTealSoft,
    val sakhiTealSurface: Color = SakhiTealSurface,
    val sakhiCoralSoft: Color = SakhiCoralSoft
)

val LocalAppExtendedColors = staticCompositionLocalOf { AppExtendedColors() }

private val SakhiLightColorScheme = lightColorScheme(
    primary = SakhiTealPrimary,
    onPrimary = Color.White,
    primaryContainer = SakhiTealSoft,
    onPrimaryContainer = SakhiWarmInk,
    secondary = SakhiCoralSecondary,
    onSecondary = Color.White,
    secondaryContainer = SakhiCoralSoft,
    onSecondaryContainer = SakhiWarmInk,
    tertiary = MathAmberAccent,
    onTertiary = Color.White,
    background = SakhiCreamBackground,
    onBackground = SakhiWarmInk,
    surface = SakhiCardWhite,
    onSurface = SakhiWarmInk,
    surfaceVariant = SakhiTealSurface,
    onSurfaceVariant = SakhiMutedInk,
    outline = SakhiOutline
)

private val MathBuddyLightColorScheme = lightColorScheme(
    primary = MathNavy,
    onPrimary = Color.White,
    primaryContainer = MathOperatorSurface,
    onPrimaryContainer = MathNavyDark,
    secondary = MathAmberAccent,
    onSecondary = Color.White,
    background = MathChalkBackground,
    onBackground = MathInk,
    surface = MathCardSurface,
    onSurface = MathInk,
    surfaceVariant = MathKeySurface,
    onSurfaceVariant = MathMutedInk,
    outline = Color(0xFFCBD5E1)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MathBuddyAppTheme(
    inPrivateVault: Boolean = false,
    content: @Composable () -> Unit
) {
    val scheme = if (inPrivateVault) SakhiLightColorScheme else MathBuddyLightColorScheme
    CompositionLocalProvider(LocalAppExtendedColors provides AppExtendedColors()) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MathBuddyAppTheme(inPrivateVault = false, content = content)
}
