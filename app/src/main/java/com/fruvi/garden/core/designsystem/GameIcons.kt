package com.fruvi.garden.core.designsystem

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.fruvi.garden.R
import com.fruvi.garden.domain.model.ColorFamily
import com.fruvi.garden.domain.model.Rarity
import kotlin.math.cos
import kotlin.math.sin

/** Hand-drawn vector icons used across the game (all original). */
enum class GameIcon { HOME, PLAY, SMOOTHIE, GARDEN, COLLECTION, SETTINGS, BOOK, TROPHY, MISSION, PROFILE, MUSIC, TWO_PLAYER, LOCK, PARENT, WATER, INFO, SHIELD }

@Composable
fun GameIconView(icon: GameIcon, modifier: Modifier, tint: Color = FruviColors.Cocoa, accent: Color = FruviColors.Strawberry) {
    Canvas(modifier) { drawGameIcon(icon, tint, accent) }
}

fun DrawScope.drawGameIcon(icon: GameIcon, tint: Color, accent: Color) {
    val w = size.width
    val h = size.height
    val s = size.minDimension
    val stroke = s * 0.09f
    when (icon) {
        GameIcon.HOME -> {
            val roof = Path().apply { moveTo(w * 0.1f, h * 0.5f); lineTo(w * 0.5f, h * 0.12f); lineTo(w * 0.9f, h * 0.5f); close() }
            drawPath(roof, accent)
            drawRoundRect(tint, Offset(w * 0.22f, h * 0.45f), Size(w * 0.56f, h * 0.45f), CornerRadius(s * 0.08f))
            drawRoundRect(FruviColors.Lemon, Offset(w * 0.42f, h * 0.6f), Size(w * 0.16f, h * 0.3f), CornerRadius(s * 0.05f))
        }
        GameIcon.PLAY -> {
            drawCircle(accent, s * 0.42f, center)
            val p = Path().apply { moveTo(w * 0.4f, h * 0.3f); lineTo(w * 0.72f, h * 0.5f); lineTo(w * 0.4f, h * 0.7f); close() }
            drawPath(p, Color.White)
        }
        GameIcon.SMOOTHIE -> {
            val cup = Path().apply { moveTo(w * 0.22f, h * 0.3f); lineTo(w * 0.78f, h * 0.3f); lineTo(w * 0.68f, h * 0.92f); lineTo(w * 0.32f, h * 0.92f); close() }
            drawPath(cup, accent)
            drawRect(Color.White.copy(alpha = 0.4f), Offset(w * 0.3f, h * 0.36f), Size(w * 0.08f, h * 0.45f))
            drawLine(tint, Offset(w * 0.58f, h * 0.36f), Offset(w * 0.7f, h * 0.06f), stroke, StrokeCap.Round)
            drawRoundRect(tint, Offset(w * 0.16f, h * 0.24f), Size(w * 0.68f, h * 0.1f), CornerRadius(s * 0.05f))
        }
        GameIcon.GARDEN -> {
            drawRoundRect(FruviColors.Soil, Offset(w * 0.12f, h * 0.68f), Size(w * 0.76f, h * 0.24f), CornerRadius(s * 0.1f))
            drawLine(FruviColors.LeafDark, Offset(w * 0.5f, h * 0.7f), Offset(w * 0.5f, h * 0.35f), stroke, StrokeCap.Round)
            val l1 = Path().apply { moveTo(w * 0.5f, h * 0.45f); cubicTo(w * 0.2f, h * 0.45f, w * 0.15f, h * 0.2f, w * 0.22f, h * 0.15f); cubicTo(w * 0.4f, h * 0.18f, w * 0.5f, h * 0.3f, w * 0.5f, h * 0.45f) }
            val l2 = Path().apply { moveTo(w * 0.5f, h * 0.38f); cubicTo(w * 0.8f, h * 0.38f, w * 0.85f, h * 0.12f, w * 0.78f, h * 0.08f); cubicTo(w * 0.6f, h * 0.1f, w * 0.5f, h * 0.22f, w * 0.5f, h * 0.38f) }
            drawPath(l1, FruviColors.Leaf); drawPath(l2, FruviColors.Leaf)
        }
        GameIcon.COLLECTION -> {
            drawRoundRect(FruviColors.Soil, Offset(w * 0.12f, h * 0.45f), Size(w * 0.76f, h * 0.45f), CornerRadius(s * 0.1f))
            drawArc(tint, 180f, 180f, false, Offset(w * 0.25f, h * 0.15f), Size(w * 0.5f, h * 0.6f), style = Stroke(stroke))
            drawCircle(accent, s * 0.12f, Offset(w * 0.38f, h * 0.45f))
            drawCircle(FruviColors.Orange, s * 0.12f, Offset(w * 0.6f, h * 0.43f))
            for (i in 1..3) drawLine(FruviColors.SoilDark, Offset(w * 0.12f, h * (0.45f + i * 0.11f)), Offset(w * 0.88f, h * (0.45f + i * 0.11f)), s * 0.03f)
        }
        GameIcon.SETTINGS -> {
            for (i in 0 until 8) {
                val a = (i * Math.PI / 4).toFloat()
                drawLine(tint, center, center + Offset(cos(a) * s * 0.44f, sin(a) * s * 0.44f), s * 0.16f, StrokeCap.Round)
            }
            drawCircle(tint, s * 0.3f, center)
            drawCircle(Color.White, s * 0.12f, center)
        }
        GameIcon.BOOK -> {
            drawRoundRect(accent, Offset(w * 0.15f, h * 0.15f), Size(w * 0.7f, h * 0.72f), CornerRadius(s * 0.08f))
            drawRect(Color.White, Offset(w * 0.24f, h * 0.2f), Size(w * 0.56f, h * 0.58f))
            for (i in 0..3) drawLine(tint.copy(alpha = 0.5f), Offset(w * 0.32f, h * (0.3f + i * 0.12f)), Offset(w * 0.72f, h * (0.3f + i * 0.12f)), s * 0.04f)
        }
        GameIcon.TROPHY -> {
            val cup = Path().apply { moveTo(w * 0.25f, h * 0.15f); lineTo(w * 0.75f, h * 0.15f); cubicTo(w * 0.75f, h * 0.55f, w * 0.6f, h * 0.6f, w * 0.5f, h * 0.6f); cubicTo(w * 0.4f, h * 0.6f, w * 0.25f, h * 0.55f, w * 0.25f, h * 0.15f) }
            drawPath(cup, FruviColors.Coin)
            drawArc(FruviColors.CoinDark, 90f, 180f, false, Offset(w * 0.1f, h * 0.2f), Size(w * 0.3f, h * 0.25f), style = Stroke(stroke))
            drawArc(FruviColors.CoinDark, -90f, 180f, false, Offset(w * 0.6f, h * 0.2f), Size(w * 0.3f, h * 0.25f), style = Stroke(stroke))
            drawRect(FruviColors.CoinDark, Offset(w * 0.45f, h * 0.6f), Size(w * 0.1f, h * 0.15f))
            drawRoundRect(tint, Offset(w * 0.28f, h * 0.75f), Size(w * 0.44f, h * 0.13f), CornerRadius(s * 0.04f))
        }
        GameIcon.MISSION -> {
            drawRoundRect(Color.White, Offset(w * 0.18f, h * 0.12f), Size(w * 0.64f, h * 0.78f), CornerRadius(s * 0.08f))
            drawRoundRect(tint, Offset(w * 0.18f, h * 0.12f), Size(w * 0.64f, h * 0.78f), CornerRadius(s * 0.08f), style = Stroke(s * 0.06f))
            for (i in 0..2) {
                val y = h * (0.3f + i * 0.2f)
                drawLine(FruviColors.Leaf, Offset(w * 0.28f, y), Offset(w * 0.34f, y + h * 0.06f), s * 0.06f, StrokeCap.Round)
                drawLine(FruviColors.Leaf, Offset(w * 0.34f, y + h * 0.06f), Offset(w * 0.44f, y - h * 0.05f), s * 0.06f, StrokeCap.Round)
                drawLine(tint.copy(alpha = 0.5f), Offset(w * 0.5f, y), Offset(w * 0.72f, y), s * 0.05f, StrokeCap.Round)
            }
        }
        GameIcon.PROFILE -> {
            drawCircle(accent, s * 0.2f, Offset(w * 0.5f, h * 0.35f))
            drawArc(tint, 180f, 180f, true, Offset(w * 0.18f, h * 0.58f), Size(w * 0.64f, h * 0.6f))
        }
        GameIcon.MUSIC -> {
            drawLine(tint, Offset(w * 0.42f, h * 0.75f), Offset(w * 0.42f, h * 0.18f), stroke)
            drawLine(tint, Offset(w * 0.78f, h * 0.65f), Offset(w * 0.78f, h * 0.1f), stroke)
            drawLine(tint, Offset(w * 0.42f, h * 0.18f), Offset(w * 0.78f, h * 0.1f), stroke * 1.6f)
            drawCircle(accent, s * 0.14f, Offset(w * 0.3f, h * 0.76f))
            drawCircle(accent, s * 0.14f, Offset(w * 0.66f, h * 0.66f))
        }
        GameIcon.TWO_PLAYER -> {
            drawCircle(accent, s * 0.14f, Offset(w * 0.32f, h * 0.32f))
            drawCircle(FruviColors.Sky, s * 0.14f, Offset(w * 0.68f, h * 0.32f))
            drawArc(accent, 180f, 180f, true, Offset(w * 0.1f, h * 0.52f), Size(w * 0.44f, h * 0.44f))
            drawArc(FruviColors.Sky, 180f, 180f, true, Offset(w * 0.46f, h * 0.52f), Size(w * 0.44f, h * 0.44f))
        }
        GameIcon.LOCK -> {
            drawArc(tint, 180f, 180f, false, Offset(w * 0.3f, h * 0.15f), Size(w * 0.4f, h * 0.45f), style = Stroke(stroke))
            drawRoundRect(tint, Offset(w * 0.22f, h * 0.42f), Size(w * 0.56f, h * 0.45f), CornerRadius(s * 0.08f))
            drawCircle(Color.White, s * 0.06f, Offset(w * 0.5f, h * 0.62f))
        }
        GameIcon.PARENT -> {
            drawCircle(tint, s * 0.16f, Offset(w * 0.36f, h * 0.28f))
            drawArc(tint, 180f, 180f, true, Offset(w * 0.1f, h * 0.48f), Size(w * 0.52f, h * 0.52f))
            drawCircle(accent, s * 0.1f, Offset(w * 0.72f, h * 0.48f))
            drawArc(accent, 180f, 180f, true, Offset(w * 0.56f, h * 0.62f), Size(w * 0.32f, h * 0.36f))
        }
        GameIcon.WATER -> {
            val drop = Path().apply { moveTo(w * 0.5f, h * 0.1f); cubicTo(w * 0.85f, h * 0.5f, w * 0.85f, h * 0.9f, w * 0.5f, h * 0.9f); cubicTo(w * 0.15f, h * 0.9f, w * 0.15f, h * 0.5f, w * 0.5f, h * 0.1f) }
            drawPath(drop, FruviColors.Sky)
            drawCircle(Color.White.copy(alpha = 0.6f), s * 0.08f, Offset(w * 0.4f, h * 0.6f))
        }
        GameIcon.INFO -> {
            drawCircle(FruviColors.Sky, s * 0.45f, center)
            drawCircle(Color.White, s * 0.06f, Offset(w * 0.5f, h * 0.3f))
            drawLine(Color.White, Offset(w * 0.5f, h * 0.45f), Offset(w * 0.5f, h * 0.72f), stroke, StrokeCap.Round)
        }
        GameIcon.SHIELD -> {
            val p = Path().apply { moveTo(w * 0.5f, h * 0.08f); lineTo(w * 0.85f, h * 0.22f); cubicTo(w * 0.85f, h * 0.6f, w * 0.7f, h * 0.8f, w * 0.5f, h * 0.92f); cubicTo(w * 0.3f, h * 0.8f, w * 0.15f, h * 0.6f, w * 0.15f, h * 0.22f); close() }
            drawPath(p, FruviColors.Leaf)
            drawLine(Color.White, Offset(w * 0.35f, h * 0.5f), Offset(w * 0.47f, h * 0.62f), stroke, StrokeCap.Round)
            drawLine(Color.White, Offset(w * 0.47f, h * 0.62f), Offset(w * 0.67f, h * 0.38f), stroke, StrokeCap.Round)
        }
    }
}

fun rarityColor(rarity: Rarity): Color = when (rarity) {
    Rarity.COMMON -> Color(0xFF7CB342)
    Rarity.UNCOMMON -> Color(0xFF29B6F6)
    Rarity.RARE -> Color(0xFF8E5BD6)
    Rarity.EPIC -> Color(0xFFFF7043)
    Rarity.LEGENDARY -> Color(0xFFFFB300)
}

@StringRes
fun rarityName(rarity: Rarity): Int = when (rarity) {
    Rarity.COMMON -> R.string.rarity_common
    Rarity.UNCOMMON -> R.string.rarity_uncommon
    Rarity.RARE -> R.string.rarity_rare
    Rarity.EPIC -> R.string.rarity_epic
    Rarity.LEGENDARY -> R.string.rarity_legendary
}

@StringRes
fun colorFamilyName(family: ColorFamily): Int = when (family) {
    ColorFamily.RED -> R.string.color_red
    ColorFamily.ORANGE -> R.string.color_orange
    ColorFamily.YELLOW -> R.string.color_yellow
    ColorFamily.GREEN -> R.string.color_green
    ColorFamily.BLUE -> R.string.color_blue
    ColorFamily.PURPLE -> R.string.color_purple
    ColorFamily.PINK -> R.string.color_pink
    ColorFamily.BROWN -> R.string.color_brown
}

fun colorFamilySwatch(family: ColorFamily): Color = when (family) {
    ColorFamily.RED -> Color(0xFFE53935)
    ColorFamily.ORANGE -> Color(0xFFFF9800)
    ColorFamily.YELLOW -> Color(0xFFFFEB3B)
    ColorFamily.GREEN -> Color(0xFF43A047)
    ColorFamily.BLUE -> Color(0xFF3F51B5)
    ColorFamily.PURPLE -> Color(0xFF8E24AA)
    ColorFamily.PINK -> Color(0xFFFF4FA3)
    ColorFamily.BROWN -> Color(0xFF8D6E63)
}
