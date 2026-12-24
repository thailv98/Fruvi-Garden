package com.fruvi.garden.feature.gameplay

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.fruvi.garden.R
import com.fruvi.garden.core.designsystem.BalooFamily
import com.fruvi.garden.core.designsystem.drawFlower
import com.fruvi.garden.core.designsystem.drawFruit
import com.fruvi.garden.core.designsystem.drawFruitHalf
import com.fruvi.garden.core.designsystem.drawHazard
import com.fruvi.garden.core.gameengine.FloatTextKind
import com.fruvi.garden.core.gameengine.GameEngine
import kotlinx.coroutines.isActive

/**
 * Renders the engine every frame. The frame counter is read only inside the draw lambda,
 * so each frame invalidates drawing alone, never recomposition.
 */
@Composable
fun GameCanvas(
    engine: GameEngine,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean,
    darkTheme: Boolean,
) {
    var frame by remember { mutableLongStateOf(0L) }
    val measurer = rememberTextMeasurer(cacheSize = 32)
    val perfectLabel = stringResource(R.string.float_perfect)
    val comboLabel = stringResource(R.string.float_combo)
    val missLabel = stringResource(R.string.float_miss)
    val labels = remember(perfectLabel, comboLabel, missLabel) { FloatLabels(perfectLabel, comboLabel, missLabel) }
    val textCache = remember { HashMap<String, TextLayoutResult>() }
    val description = stringResource(if (engine.config.tapMode) R.string.cd_game_area_tap else R.string.cd_game_area)

    LaunchedEffect(engine) {
        var last = 0L
        while (isActive) {
            withFrameNanos { now ->
                if (last != 0L) engine.update((now - last) / 1_000_000_000f)
                last = now
                frame = now
            }
        }
    }

    Canvas(
        modifier
            .semantics { contentDescription = description }
            .onSizeChanged { engine.setViewport(it.width.toFloat(), it.height.toFloat()) }
            .pointerInput(engine) {
                awaitPointerEventScope {
                    var activeId: PointerId? = null
                    while (true) {
                        val event = awaitPointerEvent()
                        for (change in event.changes) {
                            val pos = change.position
                            val wasDown = !change.previousPressed && change.pressed
                            when {
                                wasDown && activeId == null -> {
                                    activeId = change.id
                                    engine.onTouchDown(pos.x, pos.y)
                                }
                                wasDown && engine.config.tapMode -> engine.tapAt(pos.x, pos.y)
                                change.id == activeId && change.pressed -> engine.onTouchMove(pos.x, pos.y)
                                change.id == activeId && !change.pressed -> {
                                    engine.onTouchUp()
                                    activeId = null
                                }
                            }
                            change.consume()
                        }
                    }
                }
            },
    ) {
        @Suppress("UNUSED_EXPRESSION") frame
        drawArena(darkTheme)
        drawEngine(engine, measurer, labels, textCache, reducedMotion)
    }
}

private class FloatLabels(val perfect: String, val comboPattern: String, val miss: String)

private fun DrawScope.drawArena(dark: Boolean) {
    val top = if (dark) Color(0xFF1D2B52) else Color(0xFF8ED9F8)
    val bottom = if (dark) Color(0xFF2B4A3A) else Color(0xFFE5F8D2)
    drawRect(Brush.verticalGradient(listOf(top, bottom)))
    val w = size.width
    val h = size.height
    drawCircle(Color.White.copy(alpha = if (dark) 0.06f else 0.35f), w * 0.5f, Offset(w * 0.15f, h * 0.2f))
    drawCircle(Color.White.copy(alpha = if (dark) 0.05f else 0.25f), w * 0.35f, Offset(w * 0.95f, h * 0.45f))
    val grass = if (dark) Color(0xFF2F6B3A) else Color(0xFF7ED36A)
    drawRect(grass, Offset(0f, h * 0.94f), androidx.compose.ui.geometry.Size(w, h * 0.06f))
    for (i in 0 until 6) drawFlower(Offset(w * (0.08f + i * 0.17f), h * 0.955f), w * 0.012f, if (i % 2 == 0) Color(0xFFFF8FA5) else Color.White)
}

private fun DrawScope.drawEngine(
    engine: GameEngine,
    measurer: TextMeasurer,
    labels: FloatLabels,
    cache: HashMap<String, TextLayoutResult>,
    reducedMotion: Boolean,
) {
    val fruits = engine.fruits
    for (s in engine.splats) {
        if (!s.active) continue
        val color = Color(s.color).copy(alpha = 0.35f * s.life)
        drawCircle(color, s.r, Offset(s.x, s.y))
        drawCircle(color, s.r * 0.4f, Offset(s.x + s.r * 0.9f, s.y + s.r * 0.3f))
        drawCircle(color, s.r * 0.3f, Offset(s.x - s.r * 0.8f, s.y - s.r * 0.5f))
    }
    for (h in engine.halves) {
        if (!h.active) continue
        drawFruitHalf(fruits[h.fruitIndex].visual, Offset(h.x, h.y), h.r, h.rotation, h.side, alpha = (h.life / 0.6f).coerceIn(0f, 1f))
    }
    for (f in engine.flying) {
        if (!f.active) continue
        if (f.hazard) drawHazard(Offset(f.x, f.y), f.r, f.rotation)
        else drawFruit(fruits[f.fruitIndex].visual, Offset(f.x, f.y), f.r, if (reducedMotion) 0f else f.rotation)
    }
    for (p in engine.particles) {
        if (!p.active) continue
        val a = (p.life / p.maxLife).coerceIn(0f, 1f)
        drawCircle(Color(p.color).copy(alpha = a), p.size * (0.6f + 0.4f * a), Offset(p.x, p.y))
    }
    // Swipe trail.
    val n = GameEngine.TRAIL_SIZE
    var idx = engine.trailHead
    var prevX = 0f
    var prevY = 0f
    var hasPrev = false
    for (k in 0 until n) {
        val age = engine.trailAge[idx]
        if (age <= GameEngine.TRAIL_LIFETIME) {
            val x = engine.trailX[idx]
            val y = engine.trailY[idx]
            if (hasPrev) {
                val t = 1f - age / GameEngine.TRAIL_LIFETIME
                drawLine(Color.White.copy(alpha = 0.9f * t), Offset(prevX, prevY), Offset(x, y), 14f * t + 2f, StrokeCap.Round)
                drawLine(Color(0xFFFFF59D).copy(alpha = 0.7f * t), Offset(prevX, prevY), Offset(x, y), 5f * t + 1f, StrokeCap.Round)
            }
            prevX = x; prevY = y; hasPrev = true
        } else {
            hasPrev = false
        }
        idx = (idx - 1 + n) % n
    }
    for (t in engine.texts) {
        if (!t.active) continue
        val label = when (t.kind) {
            FloatTextKind.POINTS -> "+${t.value}"
            FloatTextKind.PERFECT -> "${labels.perfect} +${t.value}"
            FloatTextKind.COMBO -> String.format(labels.comboPattern, t.value)
            FloatTextKind.MISS -> labels.miss
        }
        val color = when (t.kind) {
            FloatTextKind.POINTS -> Color.White
            FloatTextKind.PERFECT -> Color(0xFFFFE14D)
            FloatTextKind.COMBO -> Color(0xFFFF8FA5)
            FloatTextKind.MISS -> Color(0xFFFF5252)
        }
        val key = "${t.kind}|$label"
        val layout = cache.getOrPut(key) {
            if (cache.size > 40) cache.clear()
            measurer.measure(
                label,
                TextStyle(
                    fontFamily = BalooFamily, fontWeight = FontWeight.ExtraBold,
                    fontSize = if (t.kind == FloatTextKind.COMBO) 34.sp else 24.sp, color = color,
                    shadow = androidx.compose.ui.graphics.Shadow(Color(0x99000000), Offset(2f, 3f), 4f),
                ),
            )
        }
        val alpha = (t.life / 0.9f).coerceIn(0f, 1f)
        drawText(layout, topLeft = Offset(t.x - layout.size.width / 2f, t.y - layout.size.height / 2f), alpha = alpha)
    }
}
