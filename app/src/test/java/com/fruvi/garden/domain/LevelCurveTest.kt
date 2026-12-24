package com.fruvi.garden.domain

import com.fruvi.garden.domain.model.LevelCurve
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelCurveTest {
    @Test fun `level thresholds`() {
        assertEquals(1, LevelCurve.levelForXp(0))
        assertEquals(1, LevelCurve.levelForXp(-50))
        assertEquals(1, LevelCurve.levelForXp(79))
        assertEquals(2, LevelCurve.levelForXp(80))
        assertEquals(3, LevelCurve.levelForXp(240))
        assertEquals(LevelCurve.MAX_LEVEL, LevelCurve.levelForXp(Long.MAX_VALUE / 2))
    }

    @Test fun `progress and remaining xp are consistent`() {
        assertEquals(0f, LevelCurve.progressInLevel(0), 0f)
        assertEquals(0.5f, LevelCurve.progressInLevel(40), 1e-4f)
        assertEquals(40, LevelCurve.xpToNextLevel(40))
        assertEquals(0, LevelCurve.xpToNextLevel(Long.MAX_VALUE / 2))
        for (xp in 0L..5000L step 37) {
            val p = LevelCurve.progressInLevel(xp)
            assertTrue(p in 0f..1f)
        }
    }
}
