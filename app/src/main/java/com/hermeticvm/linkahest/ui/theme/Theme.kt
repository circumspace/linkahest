package com.hermeticvm.linkahest.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.hermeticvm.linkahest.data.models.ThemeModes
import com.hermeticvm.linkahest.data.models.UserSettings

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(40.dp)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF6B3FA0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEEDCFF),
    onPrimaryContainer = Color(0xFF270057),
    secondary = Color(0xFF2E6B42),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFB2F2C0),
    onSecondaryContainer = Color(0xFF00210C),
    tertiary = Color(0xFF9A4058),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9DF),
    onTertiaryContainer = Color(0xFF3F0017),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFEF7FF),
    onBackground = Color(0xFF1D1A20),
    surface = Color(0xFFFEF7FF),
    onSurface = Color(0xFF1D1A20),
    surfaceVariant = Color(0xFFE8E0EB),
    onSurfaceVariant = Color(0xFF4A4550),
    outline = Color(0xFF7B7581),
    outlineVariant = Color(0xFFCCC4D0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8F1FA),
    surfaceContainer = Color(0xFFF2EBF4),
    surfaceContainerHigh = Color(0xFFECE5EE),
    surfaceContainerHighest = Color(0xFFE7E0E9)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFD8BBFF),
    onPrimary = Color(0xFF3D0B6F),
    primaryContainer = Color(0xFF532987),
    onPrimaryContainer = Color(0xFFEEDCFF),
    secondary = Color(0xFF96D5A5),
    onSecondary = Color(0xFF00391A),
    secondaryContainer = Color(0xFF13522C),
    onSecondaryContainer = Color(0xFFB2F2C0),
    tertiary = Color(0xFFFFB1C1),
    onTertiary = Color(0xFF5E112B),
    tertiaryContainer = Color(0xFF7C2941),
    onTertiaryContainer = Color(0xFFFFD9DF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF151218),
    onBackground = Color(0xFFE7E0E9),
    surface = Color(0xFF151218),
    onSurface = Color(0xFFE7E0E9),
    surfaceVariant = Color(0xFF4A4550),
    onSurfaceVariant = Color(0xFFCCC4D0),
    outline = Color(0xFF958E9A),
    outlineVariant = Color(0xFF4A4550),
    surfaceContainerLowest = Color(0xFF0F0D13),
    surfaceContainerLow = Color(0xFF1D1A20),
    surfaceContainer = Color(0xFF211E24),
    surfaceContainerHigh = Color(0xFF2C292F),
    surfaceContainerHighest = Color(0xFF37333A)
)

fun ColorScheme.toPureBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0B0B0C),
    surfaceContainer = Color(0xFF111113),
    surfaceContainerHigh = Color(0xFF19191B),
    surfaceContainerHighest = Color(0xFF222225),
    surfaceBright = Color(0xFF2A2A2D),
    inverseOnSurface = Color.Black
)

val supportsDynamicColor: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@Composable
fun isAppInDarkTheme(themeMode: String): Boolean = when (themeMode) {
    ThemeModes.LIGHT -> false
    ThemeModes.DARK -> true
    else -> isSystemInDarkTheme()
}

@Composable
fun LinkahestTheme(
    themeMode: String = ThemeModes.SYSTEM,
    dynamicColor: Boolean = true,
    pureBlackDark: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = isAppInDarkTheme(themeMode)
    val context = LocalContext.current
    val baseScheme = when {
        dynamicColor && supportsDynamicColor ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkColors
        else -> LightColors
    }
    val colorScheme = if (darkTheme && pureBlackDark) baseScheme.toPureBlack() else baseScheme

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = AppShapes,
        typography = Typography,
        content = content
    )
}

@Composable
fun LinkahestTheme(settings: UserSettings?, content: @Composable () -> Unit) {
    val resolved = settings ?: UserSettings()
    LinkahestTheme(
        themeMode = resolved.themeMode,
        dynamicColor = resolved.dynamicColor,
        pureBlackDark = resolved.pureBlackDark,
        content = content
    )
}
