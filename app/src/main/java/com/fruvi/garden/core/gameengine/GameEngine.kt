package com.fruvi.garden.core.gameengine

import com.fruvi.garden.domain.catalog.ChallengeObjective
import com.fruvi.garden.domain.model.FruitDef
import com.fruvi.garden.domain.model.GameMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

enum class GameEventKind { SLICE, PERFECT, COMBO, MISS, HAZARD, GAME_OVER, WIN, STREAK }

fun interface GameEventListener {
    fun onEvent(kind: GameEventKind, value: Int)
}

/** Lightweight HUD snapshot; emitted only when it changes. */
data class HudState(
    val score: Int = 0,
    val lives: Int? = null,
    val maxLives: Int? = null,
    val secondsLeft: Int? = null,
    val combo: Int = 0,
    val mistakes: Int = 0,
    val objectiveProgress: Int = 0,
    val objectiveTarget: Int = 0,
    val isOver: Boolean = false,
    val won: Boolean = false,
    val paused: Boolean = false,
)

/** Pooled entity classes. They are mutable on purpose: the engine reuses instances to avoid GC churn. */
class FlyingFruit {
    var active = false
    var fruitIndex = 0
    var hazard = false
    var x = 0f; var y = 0f; var vx = 0f; var vy = 0f
    var r = 0f; var rotation = 0f; var spin = 0f
}

class FruitHalf {
    var active = false
    var fruitIndex = 0
    var x = 0f; var y = 0f; var vx = 0f; var vy = 0f
    var r = 0f; var rotation = 0f; var spin = 0f
    var side = 1
    var cutAngle = 0f
    var life = 0f
}

class Particle {
    var active = false
    var x = 0f; var y = 0f; var vx = 0f; var vy = 0f
    var life = 0f; var maxLife = 1f; var size = 1f
    var color = 0L
}

class Splat {
    var active = false
    var x = 0f; var y = 0f; var r = 0f
    var life = 0f; var color = 0L
}

enum class FloatTextKind { POINTS, COMBO, PERFECT, MISS }

class FloatText {
    var active = false
    var x = 0f; var y = 0f
    var life = 0f
    var value = 0
    var kind = FloatTextKind.POINTS
}

/**
 * Reusable Fruit Slice engine. Pure Kotlin: no Android dependencies so it is fully unit tested.
 * Coordinates are canvas pixels; [setViewport] must be called before [update].
 */
class GameEngine(
    val config: ModeConfig,
    val fruits: List<FruitDef>,
    seed: Long = System.nanoTime(),
    private val listener: GameEventListener = GameEventListener { _, _ -> },
) {
    init {
        require(fruits.isNotEmpty()) { "Engine needs at least one fruit" }
    }

    private val random = Random(seed)

    val flying = Array(MAX_FRUITS) { FlyingFruit() }
    val halves = Array(MAX_FRUITS * 2) { FruitHalf() }
    val particles = Array(MAX_PARTICLES) { Particle() }
    val splats = Array(MAX_SPLATS) { Splat() }
    val texts = Array(MAX_TEXTS) { FloatText() }

    /** Swipe trail ring buffer (x, y, age). */
    val trailX = FloatArray(TRAIL_SIZE)
    val trailY = FloatArray(TRAIL_SIZE)
    val trailAge = FloatArray(TRAIL_SIZE) { Float.MAX_VALUE }
    var trailHead = 0
        private set

    var width = 0f; private set
    var height = 0f; private set
    var elapsed = 0f; private set
    var paused = false; private set
    var isOver = false; private set
    var won = false; private set

    var score = 0; private set
    var lives: Int? = config.lives; private set
    var mistakes = 0; private set
    var fruitsSliced = 0; private set
    var perfectSlices = 0; private set
    var missed = 0; private set
    var combo = 0; private set
    var maxCombo = 0; private set
    var streak = 0; private set
    private val slicedCounts = IntArray(fruits.size)

    private var spawnTimer = 0.6f
    private var lastSliceTime = -10f
    private var touching = false
    private var lastTouchX = 0f
    private var lastTouchY = 0f
    private var finishedManually = false

    private val _hud = MutableStateFlow(initialHud())
    val hud: StateFlow<HudState> = _hud.asStateFlow()

    private fun initialHud() = HudState(
        lives = config.lives,
        maxLives = config.lives,
        secondsLeft = config.durationSec?.toInt(),
        objectiveTarget = config.challenge?.target ?: 0,
    )

    fun setViewport(w: Float, h: Float) {
        width = w
        height = h
    }

    val baseRadius: Float
        get() = min(width, height * 0.62f) * 0.085f * if (config.tapMode) 1.25f else 1f

    private val gravity: Float get() = height * 1.15f * config.gravityScale

    fun pause() {
        if (!isOver) {
            paused = true
            touching = false
            publishHud()
        }
    }

    fun resume() {
        paused = false
        publishHud()
    }

    /** Ends the round on request (used by Relax mode's Finish button and the pause menu). */
    fun finish() {
        if (isOver) return
        finishedManually = true
        endGame(win = config.mode == GameMode.RELAX)
    }

    fun update(rawDt: Float) {
        if (paused || isOver || width <= 0f || height <= 0f) return
        val dt = rawDt.coerceIn(0f, MAX_DT)
        elapsed += dt
        val level = if (config.progressive) Difficulty.level(elapsed) else 0

        spawnTimer -= dt
        if (spawnTimer <= 0f) {
            spawnWave(level)
            spawnTimer = Difficulty.spawnInterval(level, config.baseSpawnInterval) * (0.8f + random.nextFloat() * 0.4f)
        }

        val g = gravity
        for (f in flying) {
            if (!f.active) continue
            f.vy += g * dt
            f.x += f.vx * dt
            f.y += f.vy * dt
            f.rotation += f.spin * dt
            if (f.x < f.r && f.vx < 0) f.vx = -f.vx * 0.6f
            if (f.x > width - f.r && f.vx > 0) f.vx = -f.vx * 0.6f
            if (f.vy > 0 && f.y - f.r > height) {
                f.active = false
                if (!f.hazard) onMissed(f)
            }
        }
        for (h in halves) {
            if (!h.active) continue
            h.vy += g * dt
            h.x += h.vx * dt
            h.y += h.vy * dt
            h.rotation += h.spin * dt
            h.life -= dt
            if (h.life <= 0f || h.y - h.r > height) h.active = false
        }
        for (p in particles) {
            if (!p.active) continue
            p.vy += g * 0.6f * dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.life -= dt
            if (p.life <= 0f) p.active = false
        }
        for (s in splats) {
            if (!s.active) continue
            s.life -= dt * 0.35f
            if (s.life <= 0f) s.active = false
        }
        for (t in texts) {
            if (!t.active) continue
            t.y -= height * 0.08f * dt
            t.life -= dt
            if (t.life <= 0f) t.active = false
        }
        for (i in 0 until TRAIL_SIZE) if (trailAge[i] != Float.MAX_VALUE) trailAge[i] += dt

        if (!touching && combo > 0 && elapsed - lastSliceTime > ScoreRules.COMBO_WINDOW_SEC) closeCombo()

        config.durationSec?.let { duration ->
            if (elapsed >= duration) {
                endGame(win = config.challenge?.let { objectiveReached() } ?: true)
            }
        }
        publishHud()
    }

    // region touch input
    fun onTouchDown(x: Float, y: Float) {
        if (paused || isOver) return
        touching = true
        lastTouchX = x
        lastTouchY = y
        addTrailPoint(x, y)
        if (config.tapMode) tapAt(x, y)
    }

    fun onTouchMove(x: Float, y: Float) {
        if (paused || isOver || !touching) return
        if (!config.tapMode) sliceAlong(lastTouchX, lastTouchY, x, y)
        lastTouchX = x
        lastTouchY = y
        addTrailPoint(x, y)
    }

    fun onTouchUp() {
        touching = false
        if (combo > 0) closeCombo()
    }

    private fun addTrailPoint(x: Float, y: Float) {
        trailHead = (trailHead + 1) % TRAIL_SIZE
        trailX[trailHead] = x
        trailY[trailHead] = y
        trailAge[trailHead] = 0f
    }

    /** Slices every fruit crossed by the swipe segment. Returns number of fruits sliced. */
    fun sliceAlong(ax: Float, ay: Float, bx: Float, by: Float): Int {
        if (paused || isOver) return 0
        var count = 0
        val segLen = sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay))
        if (segLen < 1f) return 0
        val angle = kotlin.math.atan2(by - ay, bx - ax)
        for (f in flying) {
            if (!f.active) continue
            val d = Geometry.distancePointToSegment(f.x, f.y, ax, ay, bx, by)
            if (d <= f.r) {
                val perfect = d <= f.r * ScoreRules.PERFECT_RADIUS_FRACTION
                hitFruit(f, perfect, angle)
                count++
                if (isOver) break
            }
        }
        return count
    }

    /** Tap-mode hit test with an enlarged, child-friendly touch area. */
    fun tapAt(x: Float, y: Float): Boolean {
        if (paused || isOver) return false
        var best: FlyingFruit? = null
        var bestDist = Float.MAX_VALUE
        for (f in flying) {
            if (!f.active) continue
            val dx = x - f.x
            val dy = y - f.y
            val dist = sqrt(dx * dx + dy * dy)
            if (dist <= f.r * TAP_RADIUS_FACTOR && dist < bestDist) {
                best = f
                bestDist = dist
            }
        }
        val target = best ?: return false
        hitFruit(target, bestDist <= target.r * 0.4f, random.nextFloat() * PI.toFloat())
        if (!touching || config.tapMode) closeCombo()
        return true
    }
    // endregion

    private fun hitFruit(f: FlyingFruit, perfect: Boolean, cutAngle: Float) {
        f.active = false
        if (f.hazard) {
            spawnParticles(f.x, f.y, 0xFF5D4037, 14, f.r)
            mistakes++
            streak = 0
            combo = 0
            addText(f.x, f.y, 0, FloatTextKind.MISS)
            listener.onEvent(GameEventKind.HAZARD, 0)
            lives?.let { lives = it - 1 }
            checkFailure()
            return
        }
        val def = fruits[f.fruitIndex]
        combo = if (elapsed - lastSliceTime <= ScoreRules.COMBO_WINDOW_SEC || combo == 0) combo + 1 else 1
        if (config.tapMode) combo = 1
        lastSliceTime = elapsed
        if (combo > maxCombo) maxCombo = combo
        val points = ScoreRules.pointsForSlice(def.score, combo, perfect)
        score += points
        fruitsSliced++
        slicedCounts[f.fruitIndex]++
        if (perfect) perfectSlices++
        streak++
        if (config.mode == GameMode.TIME_ATTACK || config.mode == GameMode.TWO_PLAYER) {
            val bonus = ScoreRules.streakBonus(streak)
            if (bonus > 0) {
                score += bonus
                listener.onEvent(GameEventKind.STREAK, bonus)
            }
        }
        spawnHalves(f, cutAngle)
        spawnParticles(f.x, f.y, def.juiceColor, if (perfect) 22 else 14, f.r)
        spawnSplat(f.x, f.y, f.r, def.juiceColor)
        addText(f.x, f.y - f.r, points, if (perfect) FloatTextKind.PERFECT else FloatTextKind.POINTS)
        listener.onEvent(if (perfect) GameEventKind.PERFECT else GameEventKind.SLICE, points)
        if (config.challenge != null && objectiveReached()) endGame(win = true)
    }

    private fun closeCombo() {
        val bonus = ScoreRules.comboEndBonus(combo)
        if (bonus > 0 && !isOver) {
            score += bonus
            addText(width / 2f, height * 0.3f, combo, FloatTextKind.COMBO)
            listener.onEvent(GameEventKind.COMBO, combo)
            if (config.challenge != null && objectiveReached()) endGame(win = true)
        }
        combo = 0
    }

    private fun onMissed(f: FlyingFruit) {
        missed++
        streak = 0
        when (config.mode) {
            GameMode.CLASSIC -> {
                lives?.let { lives = it - 1 }
                addText(f.x.coerceIn(width * 0.1f, width * 0.9f), height * 0.9f, 0, FloatTextKind.MISS)
                listener.onEvent(GameEventKind.MISS, 0)
                checkFailure()
            }
            GameMode.CHALLENGE -> {
                mistakes++
                addText(f.x.coerceIn(width * 0.1f, width * 0.9f), height * 0.9f, 0, FloatTextKind.MISS)
                listener.onEvent(GameEventKind.MISS, 0)
                checkFailure()
            }
            else -> Unit // Relax, Tap, Time Attack: no penalty for missed fruit.
        }
    }

    private fun checkFailure() {
        val l = lives
        if (l != null && l <= 0) endGame(win = false)
        val challenge = config.challenge
        if (challenge != null && mistakes > challenge.maxMistakes) endGame(win = false)
    }

    fun objectiveProgress(): Int {
        val c = config.challenge ?: return 0
        return when (c.objective) {
            ChallengeObjective.SCORE -> score
            ChallengeObjective.SLICE_ANY -> fruitsSliced
            ChallengeObjective.PERFECT -> perfectSlices
            ChallengeObjective.COMBO -> maxCombo
            ChallengeObjective.SLICE_FRUIT -> {
                val idx = fruits.indexOfFirst { it.id == c.fruitId }
                if (idx >= 0) slicedCounts[idx] else 0
            }
        }
    }

    private fun objectiveReached(): Boolean {
        val c = config.challenge ?: return false
        return objectiveProgress() >= c.target
    }

    private fun endGame(win: Boolean) {
        if (isOver) return
        isOver = true
        won = win
        touching = false
        listener.onEvent(if (win) GameEventKind.WIN else GameEventKind.GAME_OVER, score)
        publishHud()
    }

    private fun publishHud() {
        val duration = config.durationSec
        _hud.value = HudState(
            score = score,
            lives = lives,
            maxLives = config.lives,
            secondsLeft = duration?.let { kotlin.math.ceil((it - elapsed).coerceAtLeast(0f)).toInt() },
            combo = combo,
            mistakes = mistakes,
            objectiveProgress = objectiveProgress(),
            objectiveTarget = config.challenge?.target ?: 0,
            isOver = isOver,
            won = won,
            paused = paused,
        )
    }

    fun result(): GameResult = GameResult(
        mode = config.mode,
        score = score,
        fruitsSliced = fruitsSliced,
        perfectSlices = perfectSlices,
        maxCombo = maxCombo,
        missed = missed,
        durationSec = elapsed.toInt(),
        slicedByFruit = buildMap {
            slicedCounts.forEachIndexed { i, c -> if (c > 0) put(fruits[i].id, c) }
        },
        challengeLevel = config.challenge?.number,
        challengeWon = config.challenge != null && won && !finishedManually,
    )

    // region spawning
    private fun spawnWave(level: Int) {
        val burst = 1 + random.nextInt(Difficulty.maxBurst(level))
        repeat(burst) { spawnOne(level) }
    }

    /** Visible for tests: spawns one fruit (or hazard) and returns it, or null when the pool is full. */
    fun spawnOne(level: Int = 0): FlyingFruit? {
        val slot = flying.firstOrNull { !it.active } ?: return null
        val hazard = config.hazards && random.nextFloat() < Difficulty.hazardChance(level)
        val index = pickFruitIndex()
        val def = fruits[index]
        val r = baseRadius * (if (hazard) 0.9f else def.visual.sizeScale.coerceIn(0.75f, 1.3f))
        val g = gravity
        val apex = height * (0.38f + random.nextFloat() * 0.42f)
        val speed = Difficulty.speedFactor(level)
        val vy = -sqrt(2f * g * apex) * speed.coerceAtMost(1.15f)
        val x = width * (0.15f + random.nextFloat() * 0.7f)
        val flight = 2f * abs(vy) / g
        val targetX = width * (0.25f + random.nextFloat() * 0.5f)
        val vx = ((targetX - x) / flight) * (0.6f + random.nextFloat() * 0.8f)
        slot.apply {
            active = true
            fruitIndex = index
            this.hazard = hazard
            this.x = x
            this.y = height + r
            this.vx = vx
            this.vy = vy
            this.r = r
            rotation = random.nextFloat() * 360f
            spin = (random.nextFloat() - 0.5f) * 240f
        }
        return slot
    }

    private fun pickFruitIndex(): Int {
        val target = config.challenge?.fruitId
        if (target != null && random.nextFloat() < 0.38f) {
            val idx = fruits.indexOfFirst { it.id == target }
            if (idx >= 0) return idx
        }
        return random.nextInt(fruits.size)
    }

    private fun spawnHalves(f: FlyingFruit, cutAngle: Float) {
        var made = 0
        for (h in halves) {
            if (h.active) continue
            val side = if (made == 0) 1 else -1
            val nx = -sin(cutAngle) * side
            val ny = cos(cutAngle) * side
            h.active = true
            h.fruitIndex = f.fruitIndex
            h.x = f.x
            h.y = f.y
            h.vx = f.vx * 0.5f + nx * baseRadius * 3f
            h.vy = f.vy * 0.4f + ny * baseRadius * 3f - baseRadius * 2f
            h.r = f.r
            h.rotation = f.rotation
            h.spin = side * 180f
            h.side = side
            h.cutAngle = cutAngle * 180f / PI.toFloat()
            h.life = 2.2f
            made++
            if (made == 2) return
        }
    }

    private fun spawnParticles(x: Float, y: Float, color: Long, count: Int, r: Float) {
        var made = 0
        for (p in particles) {
            if (p.active) continue
            val a = random.nextFloat() * 2f * PI.toFloat()
            val s = r * (2f + random.nextFloat() * 6f)
            p.active = true
            p.x = x; p.y = y
            p.vx = cos(a) * s
            p.vy = sin(a) * s - r * 2f
            p.maxLife = 0.45f + random.nextFloat() * 0.45f
            p.life = p.maxLife
            p.size = r * (0.08f + random.nextFloat() * 0.14f)
            p.color = color
            if (++made >= count) return
        }
    }

    private fun spawnSplat(x: Float, y: Float, r: Float, color: Long) {
        val slot = splats.firstOrNull { !it.active } ?: splats.minByOrNull { it.life } ?: return
        slot.active = true
        slot.x = x; slot.y = y
        slot.r = r * (1.1f + random.nextFloat() * 0.5f)
        slot.life = 1f
        slot.color = color
    }

    private fun addText(x: Float, y: Float, value: Int, kind: FloatTextKind) {
        val slot = texts.firstOrNull { !it.active } ?: return
        slot.active = true
        slot.x = x; slot.y = y
        slot.value = value
        slot.kind = kind
        slot.life = 0.9f
    }
    // endregion

    fun activeFruitCount(): Int = flying.count { it.active }
    fun activeParticleCount(): Int = particles.count { it.active }

    companion object {
        const val MAX_FRUITS = 16
        const val MAX_PARTICLES = 220
        const val MAX_SPLATS = 14
        const val MAX_TEXTS = 12
        const val TRAIL_SIZE = 14
        const val TRAIL_LIFETIME = 0.18f
        const val MAX_DT = 1f / 20f
        const val TAP_RADIUS_FACTOR = 1.35f
    }
}
