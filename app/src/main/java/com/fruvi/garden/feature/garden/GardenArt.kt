package com.fruvi.garden.feature.garden

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.fruvi.garden.core.designsystem.FruviColors
import com.fruvi.garden.core.designsystem.drawFlower
import com.fruvi.garden.core.designsystem.drawFruit
import com.fruvi.garden.domain.model.DecorationKind
import com.fruvi.garden.domain.model.FruitVisual
import com.fruvi.garden.domain.model.PlantStage
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Stem = Color(0xFF3FA34D)
private val LeafLight = Color(0xFF7BD66F)

/** Soil bed with a plant drawn for its growth stage. [sway] is a small angle in degrees. */
fun DrawScope.drawPlot(stage: PlantStage, fruit: FruitVisual?, level: Int, sway: Float = 0f, progress: Float = 0f) {
    val w = size.width
    val h = size.height
    // Raised wooden bed; trim colour shows the plot level.
    val trim = when (level) { 1 -> Color(0xFFB07A4A); 2 -> Color(0xFFC0C6CC); 3 -> FruviColors.Coin; 4 -> FruviColors.Mint; else -> FruviColors.Grape }
    drawRoundRect(trim, Offset(w * 0.04f, h * 0.66f), Size(w * 0.92f, h * 0.3f), CornerRadius(w * 0.08f))
    drawRoundRect(Brush.verticalGradient(listOf(FruviColors.Soil, FruviColors.SoilDark), startY = h * 0.62f, endY = h * 0.9f), Offset(w * 0.08f, h * 0.62f), Size(w * 0.84f, h * 0.26f), CornerRadius(w * 0.07f))
    for (i in 0 until 5) drawCircle(Color(0x33000000), w * 0.018f, Offset(w * (0.18f + i * 0.16f), h * (0.7f + (i % 2) * 0.08f)))
    val base = Offset(w * 0.5f, h * 0.66f)
    rotate(sway, base) {
        when (stage) {
            PlantStage.EMPTY -> {
                drawLine(Color(0x33000000), Offset(w * 0.3f, h * 0.72f), Offset(w * 0.7f, h * 0.72f), strokeWidth = w * 0.02f)
            }
            PlantStage.SEED -> {
                drawOval(Color(0xFF6E4A2C), Offset(w * 0.44f, h * 0.6f), Size(w * 0.12f, h * 0.08f))
                drawOval(Color(0xFFE8C78F), Offset(w * 0.46f, h * 0.6f), Size(w * 0.06f, h * 0.04f))
            }
            PlantStage.SPROUT -> {
                drawLine(Stem, base, base + Offset(0f, -h * 0.16f), strokeWidth = w * 0.035f)
                drawLeaf(base + Offset(0f, -h * 0.15f), w * 0.12f, -40f)
                drawLeaf(base + Offset(0f, -h * 0.15f), w * 0.12f, 220f)
            }
            PlantStage.GROWING -> {
                drawLine(Stem, base, base + Offset(0f, -h * 0.32f), strokeWidth = w * 0.04f)
                drawLeaf(base + Offset(0f, -h * 0.12f), w * 0.15f, -30f)
                drawLeaf(base + Offset(0f, -h * 0.2f), w * 0.15f, 210f)
                drawLeaf(base + Offset(0f, -h * 0.31f), w * 0.13f, -70f)
                drawLeaf(base + Offset(0f, -h * 0.31f), w * 0.13f, 250f)
            }
            PlantStage.MATURE, PlantStage.HARVEST -> {
                drawLine(Stem, base, base + Offset(0f, -h * 0.36f), strokeWidth = w * 0.045f)
                val bush = base + Offset(0f, -h * 0.4f)
                drawCircle(Color(0xFF2E8B3E), w * 0.26f, bush + Offset(0f, h * 0.02f))
                drawCircle(Stem, w * 0.22f, bush + Offset(-w * 0.12f, 0f))
                drawCircle(Stem, w * 0.22f, bush + Offset(w * 0.12f, 0f))
                drawCircle(LeafLight, w * 0.18f, bush + Offset(0f, -h * 0.08f))
                if (fruit != null) {
                    val spots = listOf(Offset(-0.16f, 0.02f), Offset(0.15f, -0.02f), Offset(0f, -0.1f))
                    val r = if (stage == PlantStage.HARVEST) w * 0.1f else w * 0.05f
                    spots.forEach { o -> drawFruit(fruit, bush + Offset(o.x * w, o.y * h), r, 0f, alpha = if (stage == PlantStage.HARVEST) 1f else 0.85f) }
                }
                if (stage == PlantStage.HARVEST) {
                    for (i in 0 until 4) {
                        val a = (i * 90f + 45f) * PI.toFloat() / 180f
                        drawSparkle(bush + Offset(cos(a) * w * 0.34f, sin(a) * h * 0.28f), w * 0.04f)
                    }
                }
            }
        }
    }
    if (stage != PlantStage.EMPTY && stage != PlantStage.HARVEST) {
        // Tiny progress ring
        drawArc(Color(0x33000000), -90f, 360f, false, Offset(w * 0.78f, h * 0.04f), Size(w * 0.18f, w * 0.18f), style = Stroke(w * 0.035f))
        drawArc(FruviColors.Leaf, -90f, 360f * progress, false, Offset(w * 0.78f, h * 0.04f), Size(w * 0.18f, w * 0.18f), style = Stroke(w * 0.035f))
    }
}

private fun DrawScope.drawLeaf(at: Offset, len: Float, angle: Float) {
    rotate(angle, at) {
        val p = Path().apply {
            moveTo(at.x, at.y)
            quadraticTo(at.x + len * 0.5f, at.y - len * 0.45f, at.x + len, at.y)
            quadraticTo(at.x + len * 0.5f, at.y + len * 0.45f, at.x, at.y)
            close()
        }
        drawPath(p, LeafLight)
        drawLine(Stem, at, at + Offset(len * 0.9f, 0f), strokeWidth = len * 0.08f)
    }
}

private fun DrawScope.drawSparkle(c: Offset, r: Float) {
    val p = Path().apply {
        moveTo(c.x, c.y - r); lineTo(c.x + r * 0.25f, c.y - r * 0.25f); lineTo(c.x + r, c.y)
        lineTo(c.x + r * 0.25f, c.y + r * 0.25f); lineTo(c.x, c.y + r); lineTo(c.x - r * 0.25f, c.y + r * 0.25f)
        lineTo(c.x - r, c.y); lineTo(c.x - r * 0.25f, c.y - r * 0.25f); close()
    }
    drawPath(p, Color(0xFFFFF3A0))
}

/** Original garden decoration art, drawn in a unit box filling the canvas. */
fun DrawScope.drawDecoration(kind: DecorationKind) {
    val w = size.width
    val h = size.height
    val wood = Color(0xFFB07A4A)
    val woodDark = Color(0xFF7E5230)
    when (kind) {
        DecorationKind.FENCE -> {
            for (i in 0 until 4) {
                val x = w * (0.1f + i * 0.22f)
                val post = Path().apply { moveTo(x, h * 0.9f); lineTo(x, h * 0.35f); lineTo(x + w * 0.08f, h * 0.25f); lineTo(x + w * 0.16f, h * 0.35f); lineTo(x + w * 0.16f, h * 0.9f); close() }
                drawPath(post, Color.White); drawPath(post, Color(0xFFD9C9B0), style = Stroke(w * 0.015f))
            }
            drawRect(Color.White, Offset(w * 0.05f, h * 0.5f), Size(w * 0.9f, h * 0.07f))
            drawRect(Color.White, Offset(w * 0.05f, h * 0.72f), Size(w * 0.9f, h * 0.07f))
        }
        DecorationKind.FLOWERS -> {
            listOf(Offset(0.25f, 0.55f) to FruviColors.Strawberry, Offset(0.5f, 0.4f) to FruviColors.Grape, Offset(0.75f, 0.58f) to FruviColors.Orange).forEach { (o, c) ->
                drawLine(Stem, Offset(o.x * w, o.y * h), Offset(o.x * w, h * 0.92f), strokeWidth = w * 0.03f)
                drawFlower(Offset(o.x * w, o.y * h), w * 0.08f, c)
            }
        }
        DecorationKind.MUSHROOM -> {
            drawRoundRect(Color(0xFFFFF1D6), Offset(w * 0.4f, h * 0.5f), Size(w * 0.2f, h * 0.4f), CornerRadius(w * 0.06f))
            drawArc(FruviColors.Strawberry, 180f, 180f, true, Offset(w * 0.15f, h * 0.2f), Size(w * 0.7f, h * 0.65f))
            listOf(Offset(0.35f, 0.38f), Offset(0.55f, 0.3f), Offset(0.68f, 0.42f)).forEach { drawCircle(Color.White, w * 0.05f, Offset(it.x * w, it.y * h)) }
        }
        DecorationKind.POND -> {
            drawOval(Color(0xFF9A6A43), Offset(w * 0.05f, h * 0.45f), Size(w * 0.9f, h * 0.45f))
            drawOval(Brush.verticalGradient(listOf(FruviColors.SkyLight, FruviColors.Sky)), Offset(w * 0.1f, h * 0.49f), Size(w * 0.8f, h * 0.37f))
            drawOval(Color.White.copy(alpha = 0.5f), Offset(w * 0.25f, h * 0.55f), Size(w * 0.2f, h * 0.06f))
            drawCircle(Stem, w * 0.08f, Offset(w * 0.68f, h * 0.68f))
            drawFlower(Offset(w * 0.68f, h * 0.66f), w * 0.04f, Color(0xFFFFB6C1))
        }
        DecorationKind.SCARECROW -> {
            drawLine(woodDark, Offset(w * 0.5f, h * 0.3f), Offset(w * 0.5f, h * 0.95f), strokeWidth = w * 0.05f)
            drawLine(woodDark, Offset(w * 0.18f, h * 0.48f), Offset(w * 0.82f, h * 0.48f), strokeWidth = w * 0.045f)
            drawRoundRect(FruviColors.Sky, Offset(w * 0.32f, h * 0.42f), Size(w * 0.36f, h * 0.3f), CornerRadius(w * 0.05f))
            drawCircle(Color(0xFFFFE0A3), w * 0.13f, Offset(w * 0.5f, h * 0.27f))
            drawCircle(FruviColors.Cocoa, w * 0.018f, Offset(w * 0.45f, h * 0.26f)); drawCircle(FruviColors.Cocoa, w * 0.018f, Offset(w * 0.55f, h * 0.26f))
            drawArc(FruviColors.Cocoa, 20f, 140f, false, Offset(w * 0.44f, h * 0.25f), Size(w * 0.12f, h * 0.07f), style = Stroke(w * 0.015f))
            drawRect(FruviColors.Orange, Offset(w * 0.3f, h * 0.12f), Size(w * 0.4f, h * 0.05f))
            drawRect(FruviColors.Orange, Offset(w * 0.38f, h * 0.03f), Size(w * 0.24f, h * 0.1f))
        }
        DecorationKind.BIRDHOUSE -> {
            drawLine(woodDark, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f, h * 0.95f), strokeWidth = w * 0.05f)
            drawRect(FruviColors.Lemon, Offset(w * 0.3f, h * 0.3f), Size(w * 0.4f, h * 0.3f))
            val roof = Path().apply { moveTo(w * 0.22f, h * 0.32f); lineTo(w * 0.5f, h * 0.1f); lineTo(w * 0.78f, h * 0.32f); close() }
            drawPath(roof, FruviColors.Strawberry)
            drawCircle(FruviColors.Cocoa, w * 0.06f, Offset(w * 0.5f, h * 0.43f))
        }
        DecorationKind.LANTERN -> {
            drawLine(woodDark, Offset(w * 0.5f, h * 0.15f), Offset(w * 0.5f, h * 0.95f), strokeWidth = w * 0.04f)
            drawCircle(Color(0x55FFE680), w * 0.28f, Offset(w * 0.5f, h * 0.35f))
            drawRoundRect(FruviColors.Lemon, Offset(w * 0.38f, h * 0.22f), Size(w * 0.24f, h * 0.28f), CornerRadius(w * 0.06f))
            drawRoundRect(FruviColors.Strawberry, Offset(w * 0.35f, h * 0.18f), Size(w * 0.3f, h * 0.06f), CornerRadius(w * 0.03f))
        }
        DecorationKind.BENCH -> {
            drawRoundRect(wood, Offset(w * 0.1f, h * 0.35f), Size(w * 0.8f, h * 0.12f), CornerRadius(w * 0.03f))
            drawRoundRect(wood, Offset(w * 0.1f, h * 0.55f), Size(w * 0.8f, h * 0.1f), CornerRadius(w * 0.03f))
            listOf(0.16f, 0.78f).forEach { x -> drawRect(woodDark, Offset(w * x, h * 0.65f), Size(w * 0.06f, h * 0.28f)) }
        }
        DecorationKind.ROCKS -> {
            drawOval(Color(0xFF9AA7B0), Offset(w * 0.1f, h * 0.55f), Size(w * 0.45f, h * 0.35f))
            drawOval(Color(0xFFB9C3CA), Offset(w * 0.42f, h * 0.45f), Size(w * 0.45f, h * 0.45f))
            drawOval(Color(0xFF7F8B94), Offset(w * 0.3f, h * 0.7f), Size(w * 0.3f, h * 0.22f))
            drawCircle(Stem, w * 0.05f, Offset(w * 0.8f, h * 0.86f))
        }
        DecorationKind.WINDMILL -> {
            val tower = Path().apply { moveTo(w * 0.38f, h * 0.95f); lineTo(w * 0.44f, h * 0.35f); lineTo(w * 0.56f, h * 0.35f); lineTo(w * 0.62f, h * 0.95f); close() }
            drawPath(tower, Color.White); drawPath(tower, Color(0xFFD9C9B0), style = Stroke(w * 0.015f))
            val hub = Offset(w * 0.5f, h * 0.33f)
            for (i in 0 until 4) {
                rotate(i * 90f + 20f, hub) {
                    drawRoundRect(FruviColors.Strawberry, Offset(hub.x - w * 0.04f, hub.y - h * 0.3f), Size(w * 0.08f, h * 0.28f), CornerRadius(w * 0.03f))
                }
            }
            drawCircle(FruviColors.Lemon, w * 0.04f, hub)
        }
    }
}
