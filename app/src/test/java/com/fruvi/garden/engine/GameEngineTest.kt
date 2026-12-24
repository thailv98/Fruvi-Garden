package com.fruvi.garden.engine

import com.fruvi.garden.core.gameengine.GameEngine
import com.fruvi.garden.core.gameengine.GameEventKind
import com.fruvi.garden.core.gameengine.ModeConfig
import com.fruvi.garden.domain.catalog.ChallengeCatalog
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.model.GameMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {
    private val pool = FruitCatalog.all.take(6)
    private val events = mutableListOf<GameEventKind>()

    private fun engine(mode: GameMode, hazards: Boolean = false, level: Int = 1, seed: Long = 42): GameEngine {
        val challenge = if (mode == GameMode.CHALLENGE) ChallengeCatalog.level(level) else null
        val fruits = challenge?.fruitPool?.mapNotNull { FruitCatalog.byId(it) } ?: pool
        return GameEngine(ModeConfig.forMode(mode, hazards, challenge), fruits, seed) { k, _ -> events += k }.also {
            it.setViewport(1080f, 1920f)
        }
    }

    /** Places a non-hazard fruit at a known position, mid-air and rising. */
    private fun GameEngine.placeFruit(x: Float, y: Float, index: Int = 0): Int {
        val f = assertNotNullFruit(spawnOne())
        f.hazard = false
        f.fruitIndex = index
        f.x = x; f.y = y; f.vy = -500f; f.vx = 0f
        return flying.indexOf(f)
    }

    private fun assertNotNullFruit(f: com.fruvi.garden.core.gameengine.FlyingFruit?) = requireNotNull(f)

    @Test fun `spawned fruit starts below the screen inside horizontal bounds and rises`() {
        val e = engine(GameMode.CLASSIC)
        repeat(50) {
            val f = e.spawnOne() ?: return@repeat
            assertTrue(f.y > 1920f)
            assertTrue(f.x in 0f..1080f)
            assertTrue(f.vy < 0f)
            f.active = false
        }
    }

    @Test fun `spawned fruit reaches apex inside the visible area`() {
        val e = engine(GameMode.CLASSIC)
        val f = e.spawnOne()!!
        var minY = f.y
        repeat(400) { e.update(1f / 60f); if (f.active) minY = minOf(minY, f.y) }
        assertTrue("apex $minY", minY < 1920f * 0.7f && minY > 0f)
    }

    @Test fun `swipe through fruit slices it and scores`() {
        val e = engine(GameMode.CLASSIC)
        e.placeFruit(500f, 800f)
        e.onTouchDown(300f, 800f)
        e.onTouchMove(700f, 800f)
        assertEquals(1, e.fruitsSliced)
        assertTrue(e.score > 0)
        assertEquals(1, e.perfectSlices)
        assertTrue(events.contains(GameEventKind.PERFECT))
        assertTrue(e.particles.any { it.active })
        assertEquals(2, e.halves.count { it.active })
    }

    @Test fun `swipe that misses does nothing and off-centre slice is not perfect`() {
        val e = engine(GameMode.CLASSIC)
        e.placeFruit(500f, 800f)
        val r = e.flying.first { it.active }.r
        e.onTouchDown(300f, 800f - r * 3)
        e.onTouchMove(700f, 800f - r * 3)
        assertEquals(0, e.fruitsSliced)
        e.onTouchMove(700f, 800f - r * 0.8f)
        e.onTouchMove(300f, 800f - r * 0.8f)
        assertEquals(1, e.fruitsSliced)
        assertEquals(0, e.perfectSlices)
    }

    @Test fun `multi slice in one swipe builds combo and awards bonus on release`() {
        val e = engine(GameMode.CLASSIC)
        e.placeFruit(300f, 800f); e.placeFruit(500f, 800f); e.placeFruit(700f, 800f)
        e.onTouchDown(100f, 800f)
        e.onTouchMove(900f, 800f)
        assertEquals(3, e.combo)
        assertEquals(3, e.maxCombo)
        val before = e.score
        e.onTouchUp()
        assertEquals(before + 30, e.score)
        assertEquals(0, e.combo)
    }

    @Test fun `a fruit cannot be sliced twice`() {
        val e = engine(GameMode.CLASSIC)
        e.placeFruit(500f, 800f)
        e.onTouchDown(300f, 800f)
        e.onTouchMove(700f, 800f)
        e.onTouchMove(300f, 800f)
        e.onTouchMove(700f, 800f)
        assertEquals(1, e.fruitsSliced)
    }

    @Test fun `classic loses a life per missed fruit and ends after three`() {
        val e = engine(GameMode.CLASSIC)
        repeat(3) {
            val f = e.spawnOne()!!
            f.hazard = false
            f.y = 1920f + f.r + 10f; f.vy = 100f
            e.update(1f / 60f)
        }
        assertTrue(e.isOver)
        assertFalse(e.won)
        assertEquals(0, e.lives)
        assertEquals(3, e.missed)
    }

    @Test fun `hazard costs a life in classic`() {
        val e = engine(GameMode.CLASSIC, hazards = true)
        val f = e.spawnOne()!!
        f.hazard = true; f.x = 500f; f.y = 800f
        e.onTouchDown(300f, 800f); e.onTouchMove(700f, 800f)
        assertEquals(2, e.lives)
        assertTrue(events.contains(GameEventKind.HAZARD))
        assertEquals(0, e.fruitsSliced)
    }

    @Test fun `time attack ends when the timer expires`() {
        val e = engine(GameMode.TIME_ATTACK)
        repeat(60 * 61) { e.update(1f / 60f) }
        assertTrue(e.isOver)
        assertEquals(0, e.hud.value.secondsLeft)
    }

    @Test fun `relax never fails and only ends on finish`() {
        val e = engine(GameMode.RELAX)
        repeat(60 * 200) { e.update(1f / 60f) }
        assertFalse(e.isOver)
        assertEquals(null, e.lives)
        e.finish()
        assertTrue(e.isOver)
        assertTrue(e.won)
    }

    @Test fun `relax spawns no hazards even when allowed`() {
        val e = engine(GameMode.RELAX, hazards = true)
        repeat(60 * 120) { e.update(1f / 60f) }
        assertTrue(e.flying.none { it.active && it.hazard })
    }

    @Test fun `tap mode pops the nearest fruit within the enlarged radius`() {
        val e = engine(GameMode.TAP)
        e.placeFruit(500f, 800f)
        val r = e.flying.first { it.active }.r
        assertTrue(e.tapAt(500f + r * 1.2f, 800f))
        assertEquals(1, e.fruitsSliced)
        assertFalse(e.tapAt(500f, 800f))
    }

    @Test fun `rapid repeated touches are safe`() {
        val e = engine(GameMode.TAP)
        repeat(500) { i ->
            e.onTouchDown((i * 37 % 1080).toFloat(), (i * 53 % 1920).toFloat())
            e.onTouchUp()
            e.update(1f / 120f)
        }
        assertTrue(e.score >= 0)
    }

    @Test fun `pause freezes the simulation and input`() {
        val e = engine(GameMode.TIME_ATTACK)
        e.update(0.5f)
        val elapsed = e.elapsed
        e.pause()
        repeat(100) { e.update(0.05f) }
        assertEquals(elapsed, e.elapsed, 0f)
        e.placeFruit(500f, 800f)
        e.onTouchDown(300f, 800f); e.onTouchMove(700f, 800f)
        assertEquals(0, e.fruitsSliced)
        e.resume()
        e.update(0.05f)
        assertTrue(e.elapsed > elapsed)
    }

    @Test fun `large frame gaps are clamped to avoid tunnelling after resume`() {
        val e = engine(GameMode.TIME_ATTACK)
        e.update(10f)
        assertEquals(GameEngine.MAX_DT, e.elapsed, 1e-4f)
    }

    @Test fun `object pools never exceed capacity`() {
        val e = engine(GameMode.CLASSIC)
        repeat(100) { e.spawnOne() }
        assertEquals(GameEngine.MAX_FRUITS, e.activeFruitCount())
        e.onTouchDown(0f, 0f)
        for (y in 0..1920 step 20) e.onTouchMove(if (y % 40 == 0) 0f else 1080f, y.toFloat())
        assertTrue(e.activeParticleCount() <= GameEngine.MAX_PARTICLES)
    }

    @Test fun `challenge objective completion wins the level`() {
        val e = engine(GameMode.CHALLENGE, level = 1) // slice 15 fruits
        repeat(15) {
            e.placeFruit(500f, 800f)
            e.onTouchDown(300f, 800f); e.onTouchMove(700f, 800f); e.onTouchUp()
        }
        assertTrue(e.isOver)
        assertTrue(e.won)
        assertTrue(e.result().challengeWon)
    }

    @Test fun `challenge fails when mistakes exceed the limit`() {
        val e = engine(GameMode.CHALLENGE, level = 1)
        val limit = ChallengeCatalog.level(1).maxMistakes
        repeat(limit + 1) {
            val f = e.spawnOne()!!
            f.hazard = false
            f.y = 1920f + f.r + 10f; f.vy = 100f
            e.update(1f / 60f)
        }
        assertTrue(e.isOver)
        assertFalse(e.won)
    }

    @Test fun `challenge times out without objective`() {
        val e = engine(GameMode.CHALLENGE, level = 3)
        repeat(60 * 50) { e.update(1f / 60f) }
        assertTrue(e.isOver)
        assertFalse(e.result().challengeWon)
    }

    @Test fun `result tracks sliced fruit per id`() {
        val e = engine(GameMode.RELAX)
        e.placeFruit(500f, 800f, index = 2)
        e.onTouchDown(300f, 800f); e.onTouchMove(700f, 800f)
        val r = e.result()
        assertEquals(mapOf(pool[2].id to 1), r.slicedByFruit)
    }

    @Test fun `same seed gives identical spawn sequence for fair two player rounds`() {
        val a = engine(GameMode.TWO_PLAYER, seed = 7)
        val b = engine(GameMode.TWO_PLAYER, seed = 7)
        repeat(300) { a.update(1f / 60f); b.update(1f / 60f) }
        val pa = a.flying.filter { it.active }.map { it.x to it.fruitIndex }
        val pb = b.flying.filter { it.active }.map { it.x to it.fruitIndex }
        assertEquals(pa, pb)
        assertNotNull(a.hud.value.secondsLeft)
    }
}
