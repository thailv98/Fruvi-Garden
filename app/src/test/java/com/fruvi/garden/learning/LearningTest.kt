package com.fruvi.garden.learning

import com.fruvi.garden.core.common.FakeTimeProvider
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.learning.LearningDifficulty
import com.fruvi.garden.domain.learning.LearningGame
import com.fruvi.garden.domain.learning.LearningGenerator
import com.fruvi.garden.domain.learning.LearningOption
import com.fruvi.garden.domain.learning.LearningTask
import com.fruvi.garden.domain.learning.LearningTaskBank
import com.fruvi.garden.domain.learning.MemoryGame
import com.fruvi.garden.feature.parent.ParentGateLogic
import com.fruvi.garden.feature.twoplayer.TwoPlayerRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LearningTest {
    private val quizGames = LearningGame.entries.filter { it != LearningGame.MEMORY }

    @Test fun `task bank has at least 100 tasks across seven games`() {
        assertEquals(7, LearningGame.entries.size)
        assertTrue("total=${LearningTaskBank.total}", LearningTaskBank.total >= 100)
        LearningGame.entries.forEach { assertTrue(it.name, LearningTaskBank.tasks(it).isNotEmpty()) }
    }

    @Test fun `every session has valid unique options with the answer present`() {
        for (game in quizGames) for (d in LearningDifficulty.entries) repeat(20) { seed ->
            val questions = LearningGenerator.session(game, d, Random(seed))
            assertEquals("$game $d", d.questions, questions.size)
            assertEquals(questions.size, questions.map { it.task }.toSet().size) // no repeats in a round
            questions.forEach { q ->
                assertEquals(d.optionCount, q.options.size)
                assertEquals(q.options.size, q.options.toSet().size)
                assertTrue(q.correctIndex in q.options.indices)
                when (val t = q.task) {
                    is LearningTask.Count -> assertEquals(LearningOption.Number(t.count), q.correct)
                    is LearningTask.ColorOf -> assertEquals(LearningOption.Color(FruitCatalog.require(t.fruitId).colorFamily), q.correct)
                    else -> assertEquals(LearningOption.Fruit(LearningTaskBank.fruitOf(t)!!), q.correct)
                }
            }
        }
    }

    @Test fun `sessions are randomized`() {
        val a = LearningGenerator.session(LearningGame.RECOGNITION, LearningDifficulty.MEDIUM, Random(1)).map { it.task }
        val b = LearningGenerator.session(LearningGame.RECOGNITION, LearningDifficulty.MEDIUM, Random(2)).map { it.task }
        assertNotEquals(a, b)
        val same = LearningGenerator.session(LearningGame.RECOGNITION, LearningDifficulty.MEDIUM, Random(1)).map { it.task }
        assertEquals(a, same)
    }

    @Test fun `difficulty controls counting range and options`() {
        repeat(30) { seed ->
            LearningGenerator.session(LearningGame.COUNTING, LearningDifficulty.EASY, Random(seed)).forEach {
                assertTrue((it.task as LearningTask.Count).count in 1..5)
                it.options.forEach { o -> assertTrue((o as LearningOption.Number).value >= 1) }
            }
        }
        assertTrue(LearningDifficulty.HARD.optionCount > LearningDifficulty.EASY.optionCount)
    }

    @Test fun `memory board pairs match and game completes`() {
        LearningDifficulty.entries.forEach { d ->
            val g = MemoryGame(LearningGenerator.memoryBoard(d, Random(3)), Random(4))
            assertEquals(d.memoryPairs, g.pairs)
            assertEquals(d.memoryPairs * 2, g.cards.size)
            // Perfect play: flip each card with its twin.
            val done = mutableSetOf<Int>()
            g.cards.indices.forEach { i ->
                if (i in done) return@forEach
                val twin = g.cards.indices.first { it != i && g.cards[it] == g.cards[i] }
                assertEquals(MemoryGame.FlipResult.FIRST, g.flip(i))
                assertEquals(MemoryGame.FlipResult.MATCH, g.flip(twin))
                done += setOf(i, twin)
            }
            assertTrue(g.isComplete)
            assertTrue(g.perfect)
            assertEquals(g.pairs, g.score)
        }
    }

    @Test fun `memory mismatch blocks flips until hidden and lowers score`() {
        val g = MemoryGame(LearningGenerator.memoryBoard(LearningDifficulty.EASY, Random(1)), Random(2))
        val a = 0
        val wrong = g.cards.indices.first { it != a && g.cards[it] != g.cards[a] }
        g.flip(a)
        assertEquals(MemoryGame.FlipResult.MISMATCH, g.flip(wrong))
        assertTrue(g.isFaceUp(wrong))
        assertEquals(MemoryGame.FlipResult.IGNORED, g.flip(2.coerceAtMost(g.cards.lastIndex)))
        g.hideMismatch()
        assertFalse(g.isFaceUp(wrong))
        assertEquals(MemoryGame.FlipResult.IGNORED, g.flip(99))
        assertEquals(1, g.mismatches)
        assertFalse(g.perfect)
    }

    @Test fun `parent gate passes on right answer and locks after three wrong`() {
        val time = FakeTimeProvider()
        val gate = ParentGateLogic(time, Random(5))
        assertEquals(ParentGateLogic.Result.PASSED, gate.submit((gate.a * gate.b).toString()))
        assertEquals(ParentGateLogic.Result.WRONG, gate.submit("1"))
        assertEquals(ParentGateLogic.Result.WRONG, gate.submit("abc"))
        assertEquals(ParentGateLogic.Result.LOCKED, gate.submit(""))
        assertEquals(ParentGateLogic.Result.LOCKED, gate.submit((gate.a * gate.b).toString()))
        time.now += ParentGateLogic.LOCK_MS + 1
        assertEquals(ParentGateLogic.Result.PASSED, gate.submit((gate.a * gate.b).toString()))
        assertTrue(gate.a * gate.b >= 18) // not trivially easy for young children
    }

    @Test fun `two player winner`() {
        assertEquals(1, TwoPlayerRules.winner(10, 5))
        assertEquals(2, TwoPlayerRules.winner(3, 9))
        assertEquals(0, TwoPlayerRules.winner(7, 7))
    }
}
