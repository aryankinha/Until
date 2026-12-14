package com.untilstudio.until.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.untilstudio.until.R

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
)

val InterDisplay = FontFamily(
    Font(R.font.inter_display_regular, FontWeight.Normal),
    Font(R.font.inter_display_medium, FontWeight.Medium),
    Font(R.font.inter_display_semibold, FontWeight.SemiBold),
)

@Immutable
data class UntilColors(
    val dark: Boolean,
    val background: Color,
    val surface: Color,
    val raised: Color,
    val text: Color,
    val secondary: Color,
    val tertiary: Color,
    val hairline: Color,
    val fill: Color,
    val accent: Color,
    val onAccent: Color,
    val danger: Color,
    val wallpaperTop: Color,
    val wallpaperBottom: Color,
)

val LightColors = UntilColors(
    dark = false,
    background = Color(0xFFF7F6F2),
    surface = Color(0xFFFCFBF8),
    raised = Color(0xFFFFFFFF),
    text = Color(0xFF171714),
    secondary = Color(0xFF5B5852),
    tertiary = Color(0xFF66625A),
    hairline = Color(0x1A171714),
    fill = Color(0x0F171714),
    accent = Color(0xFF171714),
    onAccent = Color(0xFFF7F6F2),
    danger = Color(0xFFA64533),
    wallpaperTop = Color(0xFFDED8CF),
    wallpaperBottom = Color(0xFFB9BDBB),
)

val DarkColors = UntilColors(
    dark = true,
    background = Color(0xFF0C0C0B),
    surface = Color(0xFF161615),
    raised = Color(0xFF1D1D1C),
    text = Color(0xFFF3F2ED),
    secondary = Color(0xFFABA7A0),
    tertiary = Color(0xFF95918A),
    hairline = Color(0x1FFFFFFF),
    fill = Color(0x14FFFFFF),
    accent = Color(0xFFF3F2ED),
    onAccent = Color(0xFF0C0C0B),
    danger = Color(0xFFD98674),
    wallpaperTop = Color(0xFF23262A),
    wallpaperBottom = Color(0xFF0F1112),
)

val LocalUntilColors = staticCompositionLocalOf { LightColors }

/**
 * A deliberately small accent set. Each tone has a light- and dark-background
 * variant for the app, plus a fixed ink value used on the widget where the
 * wallpaper (not the app theme) is the background.
 */
enum class Tone(
    val key: String,
    val label: String,
    val light: Color,
    val dark: Color,
    val fixed: Color,
) {
    Ink("ink", "Ink", Color(0xFF171714), Color(0xFFF3F2ED), Color(0xFF171714)),
    Slate("slate", "Slate", Color(0xFF46525F), Color(0xFFAFBBC7), Color(0xFF46525F)),
    Moss("moss", "Moss", Color(0xFF4E5D40), Color(0xFFAFBF9B), Color(0xFF4E5D40)),
    Clay("clay", "Clay", Color(0xFF8C4B34), Color(0xFFD8A28B), Color(0xFF8C4B34)),
    Ocean("ocean", "Ocean", Color(0xFF2F5A6E), Color(0xFF9DC2D4), Color(0xFF2F5A6E)),
    Plum("plum", "Plum", Color(0xFF5B3E5D), Color(0xFFC8ACCA), Color(0xFF5B3E5D));

    fun color(dark: Boolean): Color = if (dark) this.dark else light

    companion object {
        fun from(key: String?): Tone = entries.firstOrNull { it.key == key } ?: Ink
    }
}

object UntilType {
    val wordmark = TextStyle(
        fontFamily = InterDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.035).em,
    )

    val screenTitle = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.01).em,
    )

    val rowTitle = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.015).em,
    )

    val rowMeta = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 16.sp,
        letterSpacing = (0.005).em,
    )

    val rowNumber = TextStyle(
        fontFamily = InterDisplay,
        fontWeight = FontWeight.Medium,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.04).em,
        fontFeatureSettings = "tnum",
    )

    val rowPrefix = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = (0.02).em,
        fontFeatureSettings = "tnum",
    )

    val heroNumber = TextStyle(
        fontFamily = InterDisplay,
        fontWeight = FontWeight.Medium,
        fontSize = 80.sp,
        lineHeight = 84.sp,
        letterSpacing = (-0.05).em,
        fontFeatureSettings = "tnum",
    )

    val heroPrefix = TextStyle(
        fontFamily = InterDisplay,
        fontWeight = FontWeight.Medium,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.02).em,
        fontFeatureSettings = "tnum",
    )

    val heroUnit = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.01).em,
    )

    val heroTitle = TextStyle(
        fontFamily = InterDisplay,
        fontWeight = FontWeight.Medium,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.03).em,
    )

    val eyebrow = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = (0.13).em,
    )

    val field = TextStyle(
        fontFamily = InterDisplay,
        fontWeight = FontWeight.Medium,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.035).em,
    )

    val body = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.005).em,
    )

    val action = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.005).em,
    )

    val button = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.005).em,
    )

    val option = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = (0.0).em,
    )

    val calendarMonth = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.015).em,
    )

    val calendarDay = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = (0.0).em,
        fontFeatureSettings = "tnum",
    )
}

@Composable
fun UntilTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val colors = if (dark) DarkColors else LightColors
    val scheme = if (dark) {
        darkColorScheme(
            primary = colors.text,
            onPrimary = colors.onAccent,
            background = colors.background,
            onBackground = colors.text,
            surface = colors.surface,
            onSurface = colors.text,
            surfaceVariant = colors.raised,
            onSurfaceVariant = colors.secondary,
            outline = colors.hairline,
            error = colors.danger,
        )
    } else {
        lightColorScheme(
            primary = colors.text,
            onPrimary = colors.onAccent,
            background = colors.background,
            onBackground = colors.text,
            surface = colors.surface,
            onSurface = colors.text,
            surfaceVariant = colors.raised,
            onSurfaceVariant = colors.secondary,
            outline = colors.hairline,
            error = colors.danger,
        )
    }
    CompositionLocalProvider(LocalUntilColors provides colors) {
        MaterialTheme(
            colorScheme = scheme,
            typography = Typography(
                bodyLarge = UntilType.body,
                bodyMedium = UntilType.body,
                labelLarge = UntilType.action,
            ),
            content = content,
        )
    }
}
