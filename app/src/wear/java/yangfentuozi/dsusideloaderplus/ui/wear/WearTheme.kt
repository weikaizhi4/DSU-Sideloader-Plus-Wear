/*
 * Wear Material 3 theme for DSU Sideloader Plus.
 *
 * The screen structure, chrome and component set follow the Wear manager UI of
 * BakaSU (https://github.com/Hanhanawa/BakaSU, wear_manager branch), Copyright (C) 2026
 * Hanhan_awa, licensed under GPL-3.0. See THIRD_PARTY_NOTICES.md.
 */

package yangfentuozi.dsusideloaderplus.ui.wear

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.MotionScheme
import androidx.wear.compose.material3.Typography

/**
 * A dark Wear palette. Dynamic colour reuses the watch's system accent/neutral tones when the
 * platform provides them (API 31+); otherwise the DSU blue palette is used.
 */
@Composable
fun wearColorScheme(dynamicColor: Boolean = true): ColorScheme {
    if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && isSystemInDarkTheme()) {
        val accent = colorResource(android.R.color.system_accent1_200)
        val accentDim = colorResource(android.R.color.system_accent1_400)
        val accentContainer = colorResource(android.R.color.system_accent1_700)
        val neutral = colorResource(android.R.color.system_neutral1_100)
        val neutralVariant = colorResource(android.R.color.system_neutral1_300)
        return baseScheme(
            primary = accent,
            primaryDim = accentDim,
            primaryContainer = accentContainer,
            onPrimary = colorResource(android.R.color.system_accent1_900),
            onPrimaryContainer = colorResource(android.R.color.system_accent1_100),
            secondary = colorResource(android.R.color.system_accent2_200),
            secondaryDim = colorResource(android.R.color.system_accent2_400),
            secondaryContainer = colorResource(android.R.color.system_accent2_700),
            onSecondary = colorResource(android.R.color.system_accent2_900),
            onSecondaryContainer = colorResource(android.R.color.system_accent2_100),
            tertiary = colorResource(android.R.color.system_accent3_200),
            tertiaryDim = colorResource(android.R.color.system_accent3_400),
            tertiaryContainer = colorResource(android.R.color.system_accent3_700),
            onTertiary = colorResource(android.R.color.system_accent3_900),
            onTertiaryContainer = colorResource(android.R.color.system_accent3_100),
            surfaceLow = colorResource(android.R.color.system_neutral1_900),
            surface = colorResource(android.R.color.system_neutral1_800),
            surfaceHigh = colorResource(android.R.color.system_neutral1_700),
            onSurface = neutral,
            onSurfaceVariant = neutralVariant,
            outline = colorResource(android.R.color.system_neutral1_500),
            outlineVariant = colorResource(android.R.color.system_neutral1_700),
            error = Color(0xFFFFB4AB),
            errorDim = Color(0xFFD98B84),
            errorContainer = Color(0xFF5C1A18),
            onError = Color(0xFF690005),
            onErrorContainer = Color(0xFFFFDAD6),
        )
    }
    return baseScheme(
        primary = Color(0xFF8ED5FF),
        primaryDim = Color(0xFF4FA8D8),
        primaryContainer = Color(0xFF0B4F6E),
        onPrimary = Color(0xFF00344A),
        onPrimaryContainer = Color(0xFFC9E7FF),
        secondary = Color(0xFFB8C8D4),
        secondaryDim = Color(0xFF8FA3B3),
        secondaryContainer = Color(0xFF3A4A57),
        onSecondary = Color(0xFF23313B),
        onSecondaryContainer = Color(0xFFD4E4F1),
        tertiary = Color(0xFFB5D6B0),
        tertiaryDim = Color(0xFF8FB58B),
        tertiaryContainer = Color(0xFF2F4A2E),
        onTertiary = Color(0xFF1B331B),
        onTertiaryContainer = Color(0xFFD1F2CB),
        surfaceLow = Color(0xFF10171C),
        surface = Color(0xFF161F26),
        surfaceHigh = Color(0xFF1E2A33),
        onSurface = Color(0xFFE1E8EE),
        onSurfaceVariant = Color(0xFFA9BAC7),
        outline = Color(0xFF7A8B98),
        outlineVariant = Color(0xFF3C4A55),
        error = Color(0xFFFFB4AB),
        errorDim = Color(0xFFD98B84),
        errorContainer = Color(0xFF5C1A18),
        onError = Color(0xFF690005),
        onErrorContainer = Color(0xFFFFDAD6),
    )
}

private fun baseScheme(
    primary: Color,
    primaryDim: Color,
    primaryContainer: Color,
    onPrimary: Color,
    onPrimaryContainer: Color,
    secondary: Color,
    secondaryDim: Color,
    secondaryContainer: Color,
    onSecondary: Color,
    onSecondaryContainer: Color,
    tertiary: Color,
    tertiaryDim: Color,
    tertiaryContainer: Color,
    onTertiary: Color,
    onTertiaryContainer: Color,
    surfaceLow: Color,
    surface: Color,
    surfaceHigh: Color,
    onSurface: Color,
    onSurfaceVariant: Color,
    outline: Color,
    outlineVariant: Color,
    error: Color,
    errorDim: Color,
    errorContainer: Color,
    onError: Color,
    onErrorContainer: Color,
) = ColorScheme(
    primary = primary,
    primaryDim = primaryDim,
    primaryContainer = primaryContainer,
    onPrimary = onPrimary,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    secondaryDim = secondaryDim,
    secondaryContainer = secondaryContainer,
    onSecondary = onSecondary,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    tertiaryDim = tertiaryDim,
    tertiaryContainer = tertiaryContainer,
    onTertiary = onTertiary,
    onTertiaryContainer = onTertiaryContainer,
    surfaceContainerLow = surfaceLow,
    surfaceContainer = surface,
    surfaceContainerHigh = surfaceHigh,
    onSurface = onSurface,
    onSurfaceVariant = onSurfaceVariant,
    outline = outline,
    outlineVariant = outlineVariant,
    background = Color.Black,
    onBackground = onSurface,
    error = error,
    errorDim = errorDim,
    errorContainer = errorContainer,
    onError = onError,
    onErrorContainer = onErrorContainer,
)

/** Wear type scale with slightly tighter title tracking for long image names. */
private val WearTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 40.sp, lineHeight = 46.sp),
    displayMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 34.sp, lineHeight = 40.sp),
    displaySmall = TextStyle(fontWeight = FontWeight.W400, fontSize = 28.sp, lineHeight = 34.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W500, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W500, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.W500, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.W500, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W500, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W500, fontSize = 11.sp, lineHeight = 15.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.W400, fontSize = 12.sp, lineHeight = 16.sp),
    bodyExtraSmall = TextStyle(fontWeight = FontWeight.W400, fontSize = 11.sp, lineHeight = 14.sp),
)

@Composable
fun DsuWearTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = wearColorScheme(),
        typography = WearTypography,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
