package com.fruvi.garden.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.fruvi.garden.R

/** Fruvi Garden brand palette. */
object FruviColors {
    val Leaf = Color(0xFF4CBF5A)
    val LeafDark = Color(0xFF2E8B3E)
    val Sky = Color(0xFF5EC8F2)
    val SkyLight = Color(0xFFBDEBFF)
    val Strawberry = Color(0xFFFF5C7A)
    val Orange = Color(0xFFFF9A2E)
    val Lemon = Color(0xFFFFD84A)
    val Cream = Color(0xFFFFF8E7)
    val Cocoa = Color(0xFF4A3426)
    val Grape = Color(0xFF8E5BD6)
    val Mint = Color(0xFF7FE0C4)
    val Coin = Color(0xFFFFC22E)
    val CoinDark = Color(0xFFE08E00)
    val Soil = Color(0xFF9A6A43)
    val SoilDark = Color(0xFF6E4A2C)
    val Ink = Color(0xFF2D2A32)
    val White = Color(0xFFFFFFFF)
    val Night = Color(0xFF1E2A3A)
    val NightCard = Color(0xFF2A3A4E)
}

@Immutable
data class FruviPalette(
    val background: Brush,
    val card: Color,
    val cardBorder: Color,
    val text: Color,
    val textMuted: Color,
    val skyTop: Color,
    val skyBottom: Color,
    val hill: Color,
    val hillFar: Color,
    val isDark: Boolean,
)

private val LightPalette = FruviPalette(
    background = Brush.verticalGradient(listOf(Color(0xFFBDEBFF), Color(0xFFE8FAD9))),
    card = Color(0xFFFFFFFF),
    cardBorder = Color(0xFFFFE2A8),
    text = FruviColors.Ink,
    textMuted = Color(0xFF6B6474),
    skyTop = Color(0xFF7FD3F7),
    skyBottom = Color(0xFFD9F5FF),
    hill = Color(0xFF7ED36A),
    hillFar = Color(0xFFA8E38C),
    isDark = false,
)

private val DarkPalette = FruviPalette(
    background = Brush.verticalGradient(listOf(Color(0xFF1B2440), Color(0xFF233B33))),
    card = FruviColors.NightCard,
    cardBorder = Color(0xFF3E5470),
    text = Color(0xFFF5F1E8),
    textMuted = Color(0xFFB8C0CC),
    skyTop = Color(0xFF1D2B52),
    skyBottom = Color(0xFF3B4F7A),
    hill = Color(0xFF2F6B3A),
    hillFar = Color(0xFF3F7F48),
    isDark = true,
)

val LocalFruviPalette = staticCompositionLocalOf { LightPalette }
val LocalReducedMotion = staticCompositionLocalOf { false }

val BalooFamily = FontFamily(
    Font(R.font.baloo_500, FontWeight.Medium),
    Font(R.font.baloo_500, FontWeight.Normal),
    Font(R.font.baloo_700, FontWeight.Bold),
    Font(R.font.baloo_700, FontWeight.SemiBold),
    Font(R.font.baloo_800, FontWeight.ExtraBold),
    Font(R.font.baloo_800, FontWeight.Black),
)

private val FruviTypography = Typography().let { base ->
    fun TextStyle.baloo() = copy(fontFamily = BalooFamily)
    Typography(
        displayLarge = base.displayLarge.baloo().copy(fontWeight = FontWeight.ExtraBold),
        displayMedium = base.displayMedium.baloo().copy(fontWeight = FontWeight.ExtraBold),
        displaySmall = base.displaySmall.baloo().copy(fontWeight = FontWeight.ExtraBold),
        headlineLarge = base.headlineLarge.baloo().copy(fontWeight = FontWeight.ExtraBold),
        headlineMedium = base.headlineMedium.baloo().copy(fontWeight = FontWeight.ExtraBold),
        headlineSmall = base.headlineSmall.baloo().copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.baloo().copy(fontWeight = FontWeight.Bold, fontSize = 22.sp),
        titleMedium = base.titleMedium.baloo().copy(fontWeight = FontWeight.Bold),
        titleSmall = base.titleSmall.baloo().copy(fontWeight = FontWeight.Bold),
        bodyLarge = base.bodyLarge.baloo(),
        bodyMedium = base.bodyMedium.baloo(),
        bodySmall = base.bodySmall.baloo(),
        labelLarge = base.labelLarge.baloo().copy(fontWeight = FontWeight.Bold, fontSize = 16.sp),
        labelMedium = base.labelMedium.baloo().copy(fontWeight = FontWeight.Bold),
        labelSmall = base.labelSmall.baloo().copy(fontWeight = FontWeight.Bold),
    )
}

@Composable
fun FruviTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = FruviColors.Leaf, onPrimary = Color.White,
            secondary = FruviColors.Orange, tertiary = FruviColors.Strawberry,
            background = FruviColors.Night, surface = FruviColors.NightCard,
            onBackground = Color(0xFFF5F1E8), onSurface = Color(0xFFF5F1E8),
        )
    } else {
        lightColorScheme(
            primary = FruviColors.LeafDark, onPrimary = Color.White,
            secondary = FruviColors.Orange, tertiary = FruviColors.Strawberry,
            background = FruviColors.Cream, surface = Color.White,
            onBackground = FruviColors.Ink, onSurface = FruviColors.Ink,
        )
    }
    CompositionLocalProvider(
        LocalFruviPalette provides if (darkTheme) DarkPalette else LightPalette,
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(colorScheme = scheme, typography = FruviTypography, content = content)
    }
}

object Fruvi {
    val palette: FruviPalette
        @Composable get() = LocalFruviPalette.current
    val reducedMotion: Boolean
        @Composable get() = LocalReducedMotion.current
}
