package com.fruvi.garden.feature.smoothie

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import com.fruvi.garden.core.designsystem.FruviColors
import com.fruvi.garden.core.designsystem.drawFruit
import com.fruvi.garden.domain.model.FruitVisual
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Original smoothie cup illustration: tapered glass, swirl, straw and a fruit garnish. */
fun DrawScope.drawSmoothieCup(liquid: Color, garnish: FruitVisual?, fill: Float = 1f, swirlPhase: Float = 0f) {
    val w = size.width
    val h = size.height
    val top = h * 0.22f
    val bottom = h * 0.95f
    val cup = Path().apply {
        moveTo(w * 0.2f, top)
        lineTo(w * 0.8f, top)
        lineTo(w * 0.7f, bottom)
        quadraticTo(w * 0.5f, bottom + h * 0.03f, w * 0.3f, bottom)
        close()
    }
    // Straw behind the liquid.
    rotate(14f, Offset(w * 0.58f, top)) {
        drawRoundRect(FruviColors.Strawberry, Offset(w * 0.55f, h * 0.02f), Size(w * 0.07f, h * 0.6f), CornerRadius(w * 0.03f))
        for (i in 0 until 4) {
            drawRect(Color.White.copy(alpha = 0.8f), Offset(w * 0.55f, h * (0.06f + i * 0.08f)), Size(w * 0.07f, h * 0.03f))
        }
    }
    drawPath(cup, Color.White.copy(alpha = 0.55f))
    clipPath(cup) {
        val level = bottom - (bottom - top - h * 0.04f) * fill.coerceIn(0f, 1f)
        drawRect(Brush.verticalGradient(listOf(liquid.copy(alpha = 0.92f), liquid), startY = level, endY = bottom), Offset(0f, level), Size(w, bottom - level + h * 0.05f))
        // Creamy swirl
        val swirl = Path()
        val steps = 24
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val x = w * (0.22f + 0.56f * t)
            val y = level + h * 0.05f + sin((t * 4f + swirlPhase) * PI.toFloat()) * h * 0.02f
            if (i == 0) swirl.moveTo(x, y) else swirl.lineTo(x, y)
        }
        drawPath(swirl, Color.White.copy(alpha = 0.45f), style = Stroke(h * 0.025f))
        for (i in 0 until 5) {
            val bx = w * (0.32f + 0.09f * i)
            val by = level + (bottom - level) * (0.3f + 0.12f * ((i * 37) % 5))
            drawCircle(Color.White.copy(alpha = 0.35f), h * 0.018f, Offset(bx, by))
        }
    }
    drawPath(cup, Color.White.copy(alpha = 0.9f), style = Stroke(w * 0.025f))
    drawLine(Color.White.copy(alpha = 0.7f), Offset(w * 0.27f, top + h * 0.08f), Offset(w * 0.33f, bottom - h * 0.1f), strokeWidth = w * 0.03f)
    if (garnish != null) drawFruit(garnish, Offset(w * 0.24f, top - h * 0.02f), w * 0.12f, -20f)
}

/** Blender with a jar, lid and spinning blades; [spin] in degrees, [fill] liquid level 0..1. */
fun DrawScope.drawBlender(liquid: Color, fill: Float, spin: Float, pieces: List<FruitVisual>, drop: Float, shake: Float) {
    val w = size.width
    val h = size.height
    val dx = shake * w * 0.01f
    val jar = Rect(w * 0.22f + dx, h * 0.12f, w * 0.78f + dx, h * 0.72f)
    val jarPath = Path().apply {
        moveTo(jar.left, jar.top)
        lineTo(jar.right, jar.top)
        lineTo(jar.right - w * 0.06f, jar.bottom)
        lineTo(jar.left + w * 0.06f, jar.bottom)
        close()
    }
    // Base
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFF8FA5), Color(0xFFE8456A))), Offset(w * 0.2f + dx, h * 0.72f), Size(w * 0.6f, h * 0.24f), CornerRadius(w * 0.06f))
    drawCircle(Color.White, w * 0.05f, Offset(w * 0.5f + dx, h * 0.84f))
    drawCircle(FruviColors.Lemon, w * 0.03f, Offset(w * 0.5f + dx, h * 0.84f))
    drawPath(jarPath, Color.White.copy(alpha = 0.45f))
    clipPath(jarPath) {
        val level = jar.bottom - jar.height * fill.coerceIn(0f, 1f)
        drawRect(liquid, Offset(0f, level), Size(w, jar.bottom - level))
        // Vortex
        if (fill > 0.05f) {
            for (i in 0 until 3) {
                val a = (spin + i * 120f) * (PI.toFloat() / 180f)
                val cx = w * 0.5f + dx + cos(a) * w * 0.16f
                val cy = level + (jar.bottom - level) * 0.5f + sin(a) * h * 0.03f
                drawCircle(Color.White.copy(alpha = 0.3f), w * 0.04f, Offset(cx, cy))
            }
        }
        // Pieces whirling inside
        pieces.forEachIndexed { i, v ->
            val a = (spin * (1f + i * 0.15f) + i * 72f) * (PI.toFloat() / 180f)
            val startY = jar.top - h * 0.15f
            val restY = jar.bottom - h * 0.1f - (i % 3) * h * 0.06f
            val y = startY + (restY - startY) * (drop - i * 0.12f).coerceIn(0f, 1f)
            val x = w * 0.5f + dx + cos(a) * w * 0.12f * (if (fill > 0.1f) 1f else 0.3f)
            drawFruit(v, Offset(x, y), w * 0.075f * (1f - fill * 0.6f), spin + i * 40f, alpha = (1f - fill * 0.9f).coerceIn(0f, 1f))
        }
    }
    drawPath(jarPath, Color.White, style = Stroke(w * 0.02f))
    // Blades
    rotate(spin, Offset(w * 0.5f + dx, jar.bottom - h * 0.03f)) {
        drawLine(Color(0xFF9AA7B0), Offset(w * 0.42f + dx, jar.bottom - h * 0.03f), Offset(w * 0.58f + dx, jar.bottom - h * 0.03f), strokeWidth = w * 0.02f)
    }
    // Lid
    drawRoundRect(Color(0xFF7FD8FF), Offset(jar.left - w * 0.02f, jar.top - h * 0.05f), Size(jar.width + w * 0.04f, h * 0.06f), CornerRadius(w * 0.03f))
    drawRoundRect(Color(0xFF2FA4DD), Offset(w * 0.45f + dx, jar.top - h * 0.09f), Size(w * 0.1f, h * 0.05f), CornerRadius(w * 0.02f))
}
