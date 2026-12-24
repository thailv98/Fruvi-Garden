package com.fruvi.garden.domain

import com.fruvi.garden.domain.catalog.AchievementCatalog
import com.fruvi.garden.domain.catalog.ChallengeCatalog
import com.fruvi.garden.domain.catalog.ChallengeObjective
import com.fruvi.garden.domain.catalog.DecorationCatalog
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.catalog.MissionCatalog
import com.fruvi.garden.domain.catalog.QuizCatalog
import com.fruvi.garden.domain.catalog.RecipeCatalog
import com.fruvi.garden.domain.model.AchievementCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {
    @Test fun `at least thirty unique fruits with valid data`() {
        val fruits = FruitCatalog.all
        assertTrue(fruits.size >= 30)
        assertEquals(fruits.size, fruits.map { it.id }.toSet().size)
        fruits.forEach {
            assertTrue(it.score > 0)
            assertTrue(it.unlockLevel >= 1)
            assertTrue(it.pronunciation.isNotBlank())
            assertTrue(it.visual.sizeScale > 0f)
        }
        assertTrue(FruitCatalog.starterIds.size >= 5)
    }

    @Test fun `at least fifty unique recipes using real fruits with 2 to 5 ingredients`() {
        val recipes = RecipeCatalog.all
        assertTrue(recipes.size >= 50)
        assertEquals(recipes.size, recipes.map { it.id }.toSet().size)
        assertEquals(recipes.size, recipes.map { it.ingredients }.toSet().size)
        recipes.forEach { r ->
            assertTrue(r.ingredients.size in 2..5)
            r.ingredients.forEach { assertNotNull("${r.id}/$it", FruitCatalog.byId(it)) }
        }
    }

    @Test fun `recipe matching is order independent and exact`() {
        assertEquals("sunrise_splash", RecipeCatalog.match(listOf("mango", "orange"))?.id)
        assertEquals("sunrise_splash", RecipeCatalog.match(listOf("orange", "mango"))?.id)
        assertNull(RecipeCatalog.match(listOf("orange", "mango", "apple")))
        assertNull(RecipeCatalog.match(listOf("orange")))
        assertNull(RecipeCatalog.match(emptyList()))
    }

    @Test fun `at least thirty achievements with sane conditions`() {
        val all = AchievementCatalog.all
        assertTrue(all.size >= 30)
        assertEquals(all.size, all.map { it.id }.toSet().size)
        all.forEach {
            if (it.condition == AchievementCondition.STAT_AT_LEAST) assertNotNull(it.id, it.stat)
            assertTrue(it.target > 0)
            assertNotNull(FruitCatalog.byId(it.iconFruit))
        }
        assertEquals(RecipeCatalog.all.size.toLong(), AchievementCatalog.byId("recipes_all")!!.target)
        assertEquals(FruitCatalog.all.size.toLong(), AchievementCatalog.byId("fruits_all")!!.target)
        assertEquals(ChallengeCatalog.levels.size.toLong(), AchievementCatalog.byId("challenge_20")!!.target)
    }

    @Test fun `challenge levels are numbered and reference pool fruits`() {
        ChallengeCatalog.levels.forEachIndexed { i, l ->
            assertEquals(i + 1, l.number)
            if (l.objective == ChallengeObjective.SLICE_FRUIT) assertTrue(l.fruitId in l.fruitPool)
            l.fruitPool.forEach { assertNotNull(FruitCatalog.byId(it)) }
        }
    }

    @Test fun `daily missions are deterministic per day and have distinct types`() {
        val a = MissionCatalog.missionsFor("2026-12-24")
        val b = MissionCatalog.missionsFor("2026-12-24")
        assertEquals(a, b)
        assertEquals(MissionCatalog.MISSIONS_PER_DAY, a.size)
        assertEquals(a.size, a.map { it.type }.toSet().size)
        val days = (1..28).map { MissionCatalog.missionsFor("2027-02-%02d".format(it)) }.toSet()
        assertTrue("missions should vary between days", days.size > 5)
    }

    @Test fun `quiz answers and decorations are valid`() {
        QuizCatalog.all.forEach { assertNotNull(FruitCatalog.byId(it.answerFruitId)) }
        assertEquals(QuizCatalog.all.size, QuizCatalog.all.map { it.id }.toSet().size)
        assertTrue(DecorationCatalog.all.size >= 8)
        assertEquals(DecorationCatalog.all.size, DecorationCatalog.all.map { it.id }.toSet().size)
    }

    /** Strings such as "+%d coins" or "Slice %d fruits" are not plurals because these counts are always above 1. */
    @Test fun `counts shown with plural nouns are always above one`() {
        com.fruvi.garden.domain.model.Rarity.entries.forEach {
            assertTrue(it.unlockPrice > 1 && it.harvestCoins > 1 && it.growMinutes > 1)
        }
        com.fruvi.garden.domain.catalog.MissionCatalog.pool.forEach { assertTrue(it.id, it.coins > 1 && it.xp > 1) }
        com.fruvi.garden.domain.catalog.ChallengeCatalog.levels.forEach { assertTrue("level ${it.number}", it.target > 1) }
        assertTrue(com.fruvi.garden.data.repository.SmoothieRules.MIN_INGREDIENTS > 1)
    }
}
