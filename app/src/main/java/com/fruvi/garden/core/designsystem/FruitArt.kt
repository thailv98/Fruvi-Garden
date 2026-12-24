package com.fruvi.garden.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.fruvi.garden.domain.model.FruitPattern
import com.fruvi.garden.domain.model.FruitShape
import com.fruvi.garden.domain.model.FruitVisual
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Original procedural fruit illustrations. Every fruit is drawn from its [FruitVisual] spec in a
 * unit coordinate system (radius 1) and scaled, so paths are built once and reused every frame.
 */
object FruitPaths {
    val circle: Path by lazy { Path().apply { addOval(androidx.compose.ui.geometry.Rect(-1f, -1f, 1f, 1f)) } }
    val oval: Path by lazy { Path().apply { addOval(androidx.compose.ui.geometry.Rect(-1.1f, -0.82f, 1.1f, 0.82f)) } }
    val kiwi: Path by lazy { Path().apply { addOval(androidx.compose.ui.geometry.Rect(-1.05f, -0.85f, 1.05f, 0.85f)) } }
    val papaya: Path by lazy { Path().apply { addOval(androidx.compose.ui.geometry.Rect(-0.72f, -1.15f, 0.72f, 1.15f)) } }
    val pineapple: Path by lazy { Path().apply { addOval(androidx.compose.ui.geometry.Rect(-0.78f, -0.7f, 0.78f, 1.1f)) } }
    val mango: Path by lazy {
        Path().apply {
            moveTo(-0.95f, 0.1f)
            cubicTo(-1.0f, -0.75f, 0.2f, -1.05f, 0.8f, -0.55f)
            cubicTo(1.25f, -0.1f, 0.95f, 0.9f, 0.05f, 0.92f)
            cubicTo(-0.55f, 0.95f, -0.92f, 0.6f, -0.95f, 0.1f)
            close()
        }
    }
    val banana: Path by lazy {
        Path().apply {
            moveTo(-1.05f, -0.55f)
            cubicTo(-0.75f, 0.75f, 0.75f, 0.85f, 1.1f, -0.35f)
            cubicTo(0.95f, -0.2f, 0.85f, -0.05f, 0.75f, 0.0f)
            cubicTo(0.3f, 0.35f, -0.4f, 0.3f, -0.8f, -0.5f)
            close()
        }
    }
    val strawberry: Path by lazy {
        Path().apply {
            moveTo(0f, 1.05f)
            cubicTo(-1.25f, 0.35f, -1.1f, -0.85f, 0f, -0.72f)
            cubicTo(1.1f, -0.85f, 1.25f, 0.35f, 0f, 1.05f)
            close()
        }
    }
    val pear: Path by lazy {
        Path().apply {
            moveTo(0f, -1.0f)
            cubicTo(0.45f, -1.0f, 0.45f, -0.45f, 0.55f, -0.2f)
            cubicTo(1.05f, 0.15f, 1.0f, 1.0f, 0f, 1.0f)
            cubicTo(-1.0f, 1.0f, -1.05f, 0.15f, -0.55f, -0.2f)
            cubicTo(-0.45f, -0.45f, -0.45f, -1.0f, 0f, -1.0f)
            close()
        }
    }
    val avocado: Path by lazy {
        Path().apply {
            moveTo(0f, -1.05f)
            cubicTo(0.55f, -1.05f, 0.6f, -0.35f, 0.75f, -0.05f)
            cubicTo(1.05f, 0.5f, 0.75f, 1.05f, 0f, 1.05f)
            cubicTo(-0.75f, 1.05f, -1.05f, 0.5f, -0.75f, -0.05f)
            cubicTo(-0.6f, -0.35f, -0.55f, -1.05f, 0f, -1.05f)
            close()
        }
    }
    val teardrop: Path by lazy {
        Path().apply {
            moveTo(0f, -1.1f)
            cubicTo(0.35f, -0.75f, 1.0f, -0.2f, 0.95f, 0.35f)
            cubicTo(0.9f, 0.9f, 0.45f, 1.05f, 0f, 1.05f)
            cubicTo(-0.45f, 1.05f, -0.9f, 0.9f, -0.95f, 0.35f)
            cubicTo(-1.0f, -0.2f, -0.35f, -0.75f, 0f, -1.1f)
            close()
        }
    }
    val star: Path by lazy {
        Path().apply {
            val points = 5
            for (i in 0 until points * 2) {
                val r = if (i % 2 == 0) 1.05f else 0.55f
                val a = (i * PI / points - PI / 2).toFloat()
                val x = cos(a) * r
                val y = sin(a) * r
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
    }
    val dragon: Path by lazy { Path().apply { addOval(androidx.compose.ui.geometry.Rect(-0.85f, -1.0f, 0.85f, 1.0f)) } }
    val leaf: Path by lazy {
        Path().apply {
            moveTo(0f, 0f)
            cubicTo(0.15f, -0.25f, 0.5f, -0.3f, 0.62f, -0.12f)
            cubicTo(0.45f, 0.05f, 0.2f, 0.1f, 0f, 0f)
            close()
        }
    }
    val crown: Path by lazy {
        Path().apply {
            moveTo(-0.45f, -0.62f)
            lineTo(-0.5f, -0.95f); lineTo(-0.25f, -0.75f)
            lineTo(0f, -1.02f); lineTo(0.25f, -0.75f)
            lineTo(0.5f, -0.95f); lineTo(0.45f, -0.62f)
            close()
        }
    }

    fun body(shape: FruitShape): Path = when (shape) {
        FruitShape.OVAL -> oval
        FruitShape.BANANA -> banana
        FruitShape.STRAWBERRY -> strawberry
        FruitShape.PINEAPPLE -> pineapple
        FruitShape.KIWI -> kiwi
        FruitShape.PEAR -> pear
        FruitShape.AVOCADO -> avocado
        FruitShape.PAPAYA -> papaya
        FruitShape.STAR -> star
        FruitShape.DRAGON -> dragon
        FruitShape.MANGO -> mango
        FruitShape.TEARDROP -> teardrop
        else -> circle
    }
}

private val OUTLINE = Color(0x33000000)
private val HIGHLIGHT = Color(0x66FFFFFF)
private val STEM = Color(0xFF6B4A2B)
private val LEAF = Color(0xFF4CAF50)
private val LEAF_DARK = Color(0xFF2E7D32)

private fun c(v: Long) = Color(v)

/** Draws a whole fruit centred at [center] with [radius] pixels. */
fun DrawScope.drawFruit(
    visual: FruitVisual,
    center: Offset,
    radius: Float,
    rotationDeg: Float = 0f,
    alpha: Float = 1f,
    silhouette: Color? = null,
) {
    withTransform({
        translate(center.x, center.y)
        rotate(rotationDeg, Offset.Zero)
        scale(radius, radius, Offset.Zero)
    }) {
        drawFruitUnit(visual, alpha, silhouette)
    }
}

/** Draws one sliced half; the cut line is horizontal in the half's local frame. */
fun DrawScope.drawFruitHalf(visual: FruitVisual, center: Offset, radius: Float, rotationDeg: Float, side: Int, alpha: Float = 1f) {
    withTransform({
        translate(center.x, center.y)
        rotate(rotationDeg, Offset.Zero)
        scale(radius, radius, Offset.Zero)
    }) {
        val top = if (side > 0) -1.6f else 0f
        val bottom = if (side > 0) 0f else 1.6f
        clipRect(-1.6f, top, 1.6f, bottom) {
            drawFruitUnit(visual, alpha, null)
            clipPath(FruitPaths.body(visual.shape)) {
                drawOval(c(visual.flesh), topLeft = Offset(-0.95f, -0.32f), size = Size(1.9f, 0.64f), alpha = alpha)
                drawOval(c(visual.seed), topLeft = Offset(-0.18f, -0.08f), size = Size(0.36f, 0.16f), alpha = alpha * 0.8f)
            }
        }
    }
}

/** The spiky hazard ("thorn burr") used in Classic and Challenge modes. */
fun DrawScope.drawHazard(center: Offset, radius: Float, rotationDeg: Float) {
    withTransform({
        translate(center.x, center.y)
        rotate(rotationDeg, Offset.Zero)
        scale(radius, radius, Offset.Zero)
    }) {
        val spikes = 12
        for (i in 0 until spikes) {
            val a = (i * 2 * PI / spikes).toFloat()
            drawLine(Color(0xFF5D4037), Offset(cos(a) * 0.6f, sin(a) * 0.6f), Offset(cos(a) * 1.15f, sin(a) * 1.15f), 0.16f, StrokeCap.Round)
        }
        drawCircle(Brush.radialGradient(listOf(Color(0xFF8D6E63), Color(0xFF4E342E)), Offset(-0.3f, -0.3f), 1.2f), 0.8f, Offset.Zero)
        drawCircle(Color(0xFFFF5252), 0.86f, Offset.Zero, style = Stroke(0.1f))
        drawLine(Color.White, Offset(-0.3f, -0.3f), Offset(0.3f, 0.3f), 0.14f, StrokeCap.Round)
        drawLine(Color.White, Offset(0.3f, -0.3f), Offset(-0.3f, 0.3f), 0.14f, StrokeCap.Round)
    }
}

private fun DrawScope.drawFruitUnit(v: FruitVisual, alpha: Float, silhouette: Color?) {
    val body = silhouette ?: c(v.body)
    val shade = silhouette ?: c(v.bodyShade)
    val bodyBrush: Brush = if (silhouette != null) Brush.linearGradient(listOf(silhouette, silhouette))
    else Brush.radialGradient(listOf(body, shade), center = Offset(-0.35f, -0.4f), radius = 1.7f)
    val stem = silhouette ?: STEM
    val leaf = silhouette ?: LEAF
    val leafDark = silhouette ?: LEAF_DARK

    when (v.shape) {
        FruitShape.GRAPES -> {
            drawLine(stem, Offset(0f, -0.95f), Offset(0.05f, -1.2f), 0.1f, StrokeCap.Round, alpha = alpha)
            if (v.leaf) drawPath(FruitPaths.leaf, leaf, alpha = alpha)
            val rows = listOf(4, 3, 2, 1)
            var y = -0.55f
            rows.forEach { n ->
                val startX = -(n - 1) * 0.3f
                for (i in 0 until n) {
                    val p = Offset(startX + i * 0.6f, y)
                    drawCircle(bodyBrush, 0.34f, p, alpha = alpha)
                    if (silhouette == null) drawCircle(HIGHLIGHT, 0.09f, p + Offset(-0.1f, -0.12f), alpha = alpha)
                }
                y += 0.48f
            }
            return
        }
        FruitShape.CHERRY -> {
            val left = Offset(-0.45f, 0.38f)
            val right = Offset(0.5f, 0.48f)
            val stemPath = Path().apply {
                moveTo(left.x, left.y - 0.4f); quadraticTo(-0.2f, -0.6f, 0.05f, -1.05f)
                moveTo(right.x, right.y - 0.4f); quadraticTo(0.35f, -0.5f, 0.05f, -1.05f)
            }
            drawPath(stemPath, stem, alpha = alpha, style = Stroke(0.09f, cap = StrokeCap.Round))
            if (v.leaf) withTransform({ translate(0.05f, -1.0f) }) { drawPath(FruitPaths.leaf, leaf, alpha = alpha) }
            listOf(left, right).forEach { p ->
                drawCircle(Brush.radialGradient(listOf(body, shade), p + Offset(-0.15f, -0.15f), 0.7f), 0.5f, p, alpha = alpha)
                if (silhouette == null) drawOval(HIGHLIGHT, p + Offset(-0.3f, -0.3f), Size(0.22f, 0.14f), alpha = alpha)
            }
            return
        }
        FruitShape.DRUPE -> {
            drawCircle(bodyBrush, 0.95f, Offset(0f, 0.05f), alpha = alpha)
            if (silhouette == null) {
                for (ring in 0..2) {
                    val count = 5 + ring * 4
                    val rr = 0.22f + ring * 0.3f
                    for (i in 0 until count) {
                        val a = (i * 2 * PI / count + ring).toFloat()
                        val p = Offset(cos(a) * rr, sin(a) * rr + 0.05f)
                        drawCircle(body, 0.2f, p, alpha = alpha)
                        drawCircle(HIGHLIGHT, 0.06f, p + Offset(-0.06f, -0.06f), alpha = alpha)
                    }
                }
            }
            drawPath(FruitPaths.crown, leafDark, alpha = alpha)
            return
        }
        else -> Unit
    }

    val path = FruitPaths.body(v.shape)

    // Accessories drawn behind the body.
    when (v.shape) {
        FruitShape.PINEAPPLE -> {
            for (i in -2..2) {
                withTransform({ rotate(i * 16f, Offset(0f, -0.6f)) }) {
                    val leafPath = Path().apply {
                        moveTo(-0.14f, -0.55f); lineTo(0f, -1.35f + kotlin.math.abs(i) * 0.12f); lineTo(0.14f, -0.55f); close()
                    }
                    drawPath(leafPath, if (i % 2 == 0) leaf else leafDark, alpha = alpha)
                }
            }
        }
        FruitShape.DRAGON -> Unit
        else -> Unit
    }

    drawPath(path, bodyBrush, alpha = alpha)

    if (silhouette == null) {
        clipPath(path) {
            drawPattern(v)
            if (v.shape == FruitShape.MANGO) {
                drawCircle(Color(v.bodyShade).copy(alpha = 0.45f), 0.8f, Offset(0.6f, -0.5f), alpha = alpha)
            }
            if (v.shape == FruitShape.PAPAYA) {
                drawCircle(Color(v.bodyShade).copy(alpha = 0.6f), 0.9f, Offset(0.3f, 0.7f), alpha = alpha)
            }
        }
        drawPath(path, OUTLINE, alpha = alpha, style = Stroke(0.05f))
        // Glossy highlight.
        drawOval(HIGHLIGHT, Offset(-0.62f, -0.62f), Size(0.42f, 0.26f), alpha = alpha)
    }

    // Accessories drawn on top of the body.
    when (v.shape) {
        FruitShape.STRAWBERRY -> drawStarCrown(leaf, leafDark, Offset(0f, -0.72f), 0.5f, alpha)
        FruitShape.SMALL_BERRY -> drawStarCrown(silhouette ?: c(v.seed), silhouette ?: c(v.bodyShade), Offset(0f, -0.78f), 0.3f, alpha)
        FruitShape.POMEGRANATE -> drawPath(FruitPaths.crown, shade, alpha = alpha)
        FruitShape.DRAGON -> {
            val scaleColor = silhouette ?: c(v.patternColor)
            for (i in 0 until 7) {
                val a = (i * 2 * PI / 7 - PI / 2).toFloat()
                val base = Offset(cos(a) * 0.72f, sin(a) * 0.85f)
                val tip = Offset(cos(a) * 1.12f, sin(a) * 1.2f)
                val p = Path().apply {
                    moveTo(base.x - 0.16f, base.y); lineTo(tip.x, tip.y); lineTo(base.x + 0.16f, base.y); close()
                }
                drawPath(p, scaleColor, alpha = alpha)
            }
        }
        FruitShape.COCONUT -> if (silhouette == null) {
            listOf(Offset(-0.22f, -0.45f), Offset(0.22f, -0.45f), Offset(0f, -0.2f)).forEach {
                drawCircle(c(v.seed), 0.1f, it, alpha = alpha)
            }
        }
        FruitShape.BANANA -> {
            drawCircle(stem, 0.08f, Offset(-0.98f, -0.55f), alpha = alpha)
            drawCircle(stem, 0.06f, Offset(1.08f, -0.36f), alpha = alpha)
        }
        FruitShape.OVAL -> {
            drawCircle(shade, 0.1f, Offset(1.08f, 0f), alpha = alpha)
            drawCircle(shade, 0.08f, Offset(-1.08f, 0f), alpha = alpha)
        }
        FruitShape.ROUND, FruitShape.PEAR, FruitShape.LYCHEE, FruitShape.WATERMELON, FruitShape.TEARDROP,
        FruitShape.MANGO, FruitShape.AVOCADO, FruitShape.PAPAYA, FruitShape.KIWI, FruitShape.STAR -> {
            if (v.leaf || v.shape == FruitShape.ROUND || v.shape == FruitShape.PEAR) {
                val topY = when (v.shape) {
                    FruitShape.PEAR, FruitShape.AVOCADO -> -1.0f
                    FruitShape.TEARDROP -> -1.08f
                    FruitShape.MANGO -> -0.85f
                    else -> -0.95f
                }
                drawLine(stem, Offset(0f, topY + 0.08f), Offset(0.08f, topY - 0.22f), 0.1f, StrokeCap.Round, alpha = alpha)
                if (v.leaf) withTransform({ translate(0.06f, topY - 0.1f) }) { drawPath(FruitPaths.leaf, leaf, alpha = alpha) }
            }
        }
        else -> Unit
    }
}

private fun DrawScope.drawStarCrown(color: Color, dark: Color, at: Offset, size: Float, alpha: Float) {
    val p = Path()
    val n = 5
    for (i in 0 until n * 2) {
        val r = if (i % 2 == 0) size else size * 0.35f
        val a = (i * PI / n - PI / 2).toFloat()
        val x = at.x + cos(a) * r
        val y = at.y + sin(a) * r * 0.55f
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, color, alpha = alpha)
    drawCircle(dark, size * 0.18f, at, alpha = alpha)
}

private fun DrawScope.drawPattern(v: FruitVisual) {
    val pc = c(v.patternColor)
    when (v.pattern) {
        FruitPattern.NONE -> Unit
        FruitPattern.STRIPES -> for (i in -3..3) {
            val x = i * 0.32f
            val stripe = Path().apply {
                moveTo(x, -1.1f)
                cubicTo(x + 0.12f, -0.4f, x - 0.12f, 0.4f, x, 1.1f)
            }
            drawPath(stripe, pc, style = Stroke(0.12f, cap = StrokeCap.Round))
        }
        FruitPattern.DOTS -> DOTS.forEach { drawCircle(pc, 0.045f, it) }
        FruitPattern.SPECKLES -> DOTS.forEachIndexed { i, p -> if (i % 2 == 0) drawCircle(pc, 0.035f, p * 1.05f) }
        FruitPattern.NET -> {
            for (i in -4..4) {
                drawLine(pc, Offset(-1.2f, i * 0.28f - 0.6f), Offset(1.2f, i * 0.28f + 0.6f), 0.035f)
                drawLine(pc, Offset(-1.2f, i * 0.28f + 0.6f), Offset(1.2f, i * 0.28f - 0.6f), 0.035f)
            }
        }
        FruitPattern.FUZZ -> DOTS.forEach { drawLine(pc, it, it + Offset(0.05f, 0.04f), 0.03f) }
        FruitPattern.SCALES -> for (i in -4..4) {
            drawLine(pc, Offset(-1.2f, i * 0.3f - 0.9f), Offset(1.2f, i * 0.3f + 0.9f), 0.05f)
            drawLine(pc, Offset(-1.2f, i * 0.3f + 0.9f), Offset(1.2f, i * 0.3f - 0.9f), 0.05f)
        }
        FruitPattern.BUMPS -> DOTS.forEach { drawCircle(Color(v.bodyShade).copy(alpha = 0.5f), 0.07f, it) }
    }
}

/** Fixed pseudo-random dot positions inside the unit circle (deterministic so frames don't flicker). */
private val DOTS: List<Offset> = buildList {
    var seed = 12345L
    fun next(): Float {
        seed = (seed * 1103515245L + 12345L) and 0x7fffffffL
        return (seed % 10000L) / 10000f
    }
    while (size < 34) {
        val x = next() * 2f - 1f
        val y = next() * 2f - 1f
        if (x * x + y * y < 0.85f) add(Offset(x, y))
    }
}

/** Composable fruit illustration for menus, cards and learning games. */
@Composable
fun FruitImage(
    visual: FruitVisual,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    silhouette: Color? = null,
    rotation: Float = 0f,
) {
    val semanticsModifier = if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier
    Canvas(modifier.then(semanticsModifier)) {
        val r = size.minDimension / 2f * 0.78f
        drawFruit(visual, Offset(size.width / 2f, size.height / 2f + r * 0.08f), r, rotation, silhouette = silhouette)
    }
}

/** Small helper used by the smoothie blender and results to tint a cup. */
fun blendColors(colors: List<Long>): Color {
    if (colors.isEmpty()) return Color(0xFFFFB6C1)
    var r = 0f; var g = 0f; var b = 0f
    colors.forEach { col ->
        val cc = Color(col)
        r += cc.red; g += cc.green; b += cc.blue
    }
    val n = colors.size
    return Color(r / n, g / n, b / n, 1f)
}
