package com.fruvi.garden.domain.learning

import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.catalog.QuizCatalog
import com.fruvi.garden.domain.model.ColorFamily
import com.fruvi.garden.domain.model.FruitDef
import kotlin.random.Random

enum class LearningGame { RECOGNITION, COLORS, COUNTING, MATCH, SHADOWS, MEMORY, QUIZ }

enum class LearningDifficulty(val optionCount: Int, val questions: Int, val memoryPairs: Int) {
    EASY(optionCount = 3, questions = 6, memoryPairs = 3),
    MEDIUM(optionCount = 4, questions = 8, memoryPairs = 6),
    HARD(optionCount = 6, questions = 10, memoryPairs = 8),
}

/** One authored learning task. The task bank holds every task; sessions pick from it at random. */
sealed interface LearningTask {
    val game: LearningGame
    data class Recognize(val fruitId: String) : LearningTask { override val game = LearningGame.RECOGNITION }
    data class ColorOf(val fruitId: String) : LearningTask { override val game = LearningGame.COLORS }
    data class Count(val fruitId: String, val count: Int) : LearningTask { override val game = LearningGame.COUNTING }
    data class Match(val fruitId: String) : LearningTask { override val game = LearningGame.MATCH }
    data class Shadow(val fruitId: String) : LearningTask { override val game = LearningGame.SHADOWS }
    data class Quiz(val questionId: String) : LearningTask { override val game = LearningGame.QUIZ }
    data class MemoryBoard(val fruitIds: List<String>, val difficulty: LearningDifficulty) : LearningTask { override val game = LearningGame.MEMORY }
}

sealed interface LearningOption {
    data class Fruit(val fruitId: String) : LearningOption
    data class Number(val value: Int) : LearningOption
    data class Color(val family: ColorFamily) : LearningOption
}

data class LearningQuestion(val task: LearningTask, val options: List<LearningOption>, val correctIndex: Int) {
    val correct: LearningOption get() = options[correctIndex]
}

object LearningTaskBank {
    private val fruits = FruitCatalog.all

    val recognition = fruits.map { LearningTask.Recognize(it.id) }
    val colors = fruits.map { LearningTask.ColorOf(it.id) }
    /** Counts 1..15 spread over every fruit; difficulty filters the range. */
    val counting = fruits.mapIndexed { i, f -> LearningTask.Count(f.id, i % 15 + 1) }
    val matching = fruits.map { LearningTask.Match(it.id) }
    val shadows = fruits.map { LearningTask.Shadow(it.id) }
    val quiz = QuizCatalog.all.map { LearningTask.Quiz(it.id) }
    val memory: List<LearningTask.MemoryBoard> = LearningDifficulty.entries.flatMap { d ->
        (0 until 6).map { b ->
            val ids = (0 until d.memoryPairs).map { k -> fruits[(b * 5 + k * 7) % fruits.size].id }.distinct()
            LearningTask.MemoryBoard(ids, d)
        }
    }

    fun tasks(game: LearningGame): List<LearningTask> = when (game) {
        LearningGame.RECOGNITION -> recognition
        LearningGame.COLORS -> colors
        LearningGame.COUNTING -> counting
        LearningGame.MATCH -> matching
        LearningGame.SHADOWS -> shadows
        LearningGame.MEMORY -> memory
        LearningGame.QUIZ -> quiz
    }

    val total: Int get() = LearningGame.entries.sumOf { tasks(it).size }

    fun countRange(d: LearningDifficulty): IntRange = when (d) {
        LearningDifficulty.EASY -> 1..5
        LearningDifficulty.MEDIUM -> 1..10
        LearningDifficulty.HARD -> 4..15
    }

    /** Harder levels favour fruits that are less common in daily life. */
    fun eligible(task: LearningTask, d: LearningDifficulty): Boolean = when (task) {
        is LearningTask.Count -> task.count in countRange(d)
        is LearningTask.MemoryBoard -> task.difficulty == d
        is LearningTask.Recognize, is LearningTask.Shadow, is LearningTask.Match -> {
            val idx = FruitCatalog.indexOf.getValue(fruitOf(task)!!)
            when (d) { LearningDifficulty.EASY -> idx < 15; LearningDifficulty.MEDIUM -> idx < 24; LearningDifficulty.HARD -> true }
        }
        else -> true
    }

    fun fruitOf(task: LearningTask): String? = when (task) {
        is LearningTask.Recognize -> task.fruitId
        is LearningTask.ColorOf -> task.fruitId
        is LearningTask.Count -> task.fruitId
        is LearningTask.Match -> task.fruitId
        is LearningTask.Shadow -> task.fruitId
        is LearningTask.Quiz -> QuizCatalog.all.first { it.id == task.questionId }.answerFruitId
        is LearningTask.MemoryBoard -> null
    }
}

/** Builds randomized question rounds. Pure, so it is fully unit tested. */
object LearningGenerator {
    fun session(game: LearningGame, difficulty: LearningDifficulty, random: Random): List<LearningQuestion> {
        require(game != LearningGame.MEMORY) { "Memory uses MemoryGame boards" }
        val pool = LearningTaskBank.tasks(game).filter { LearningTaskBank.eligible(it, difficulty) }.shuffled(random)
        return pool.take(difficulty.questions).map { build(it, difficulty, random) }
    }

    fun memoryBoard(difficulty: LearningDifficulty, random: Random): LearningTask.MemoryBoard =
        LearningTaskBank.memory.filter { it.difficulty == difficulty }.random(random)

    fun build(task: LearningTask, difficulty: LearningDifficulty, random: Random): LearningQuestion {
        val n = difficulty.optionCount
        val (correct, others) = when (task) {
            is LearningTask.ColorOf -> {
                val family = FruitCatalog.require(task.fruitId).colorFamily
                LearningOption.Color(family) to ColorFamily.entries.filter { it != family }.shuffled(random).map { LearningOption.Color(it) }
            }
            is LearningTask.Count -> {
                val range = LearningTaskBank.countRange(difficulty)
                val near = ((task.count - 3)..(task.count + 3)).filter { it >= 1 && it != task.count }.shuffled(random)
                val far = (range.first..range.last + 3).filter { it != task.count && it !in near }.shuffled(random)
                LearningOption.Number(task.count) to (near + far).map { LearningOption.Number(it) }
            }
            else -> {
                val target = FruitCatalog.require(LearningTaskBank.fruitOf(task)!!)
                LearningOption.Fruit(target.id) to fruitDistractors(target, difficulty, random).map { LearningOption.Fruit(it.id) }
            }
        }
        val options = (listOf(correct) + others.distinct().take(n - 1)).shuffled(random)
        return LearningQuestion(task, options, options.indexOf(correct))
    }

    /** Hard rounds use look-alike fruits of the same colour family as distractors. */
    private fun fruitDistractors(target: FruitDef, d: LearningDifficulty, random: Random): List<FruitDef> {
        val rest = FruitCatalog.all.filter { it.id != target.id }.shuffled(random)
        return if (d == LearningDifficulty.HARD) rest.sortedBy { if (it.colorFamily == target.colorFamily) 0 else 1 } else rest
    }
}

/** Memory card matching. Cards hold fruit ids; two face-up cards are compared on the second flip. */
class MemoryGame(board: LearningTask.MemoryBoard, random: Random) {
    val cards: List<String> = (board.fruitIds + board.fruitIds).shuffled(random)
    val pairs: Int = board.fruitIds.size
    private val matched = BooleanArray(cards.size)
    private var firstPick: Int? = null
    private var pending: Pair<Int, Int>? = null
    var moves = 0; private set
    var mismatches = 0; private set

    enum class FlipResult { FIRST, MATCH, MISMATCH, IGNORED }

    fun isMatched(i: Int) = matched[i]
    fun isFaceUp(i: Int) = matched[i] || firstPick == i || pending?.let { it.first == i || it.second == i } == true
    val isComplete: Boolean get() = matched.all { it }
    val hasPendingMismatch: Boolean get() = pending != null

    fun flip(i: Int): FlipResult {
        if (i !in cards.indices || matched[i] || pending != null || firstPick == i) return FlipResult.IGNORED
        val first = firstPick
        if (first == null) { firstPick = i; return FlipResult.FIRST }
        moves++
        firstPick = null
        return if (cards[first] == cards[i]) {
            matched[first] = true; matched[i] = true
            FlipResult.MATCH
        } else {
            mismatches++
            pending = first to i
            FlipResult.MISMATCH
        }
    }

    /** Turns a mismatched pair face down again (called after a short delay). */
    fun hideMismatch() { pending = null }

    /** Score out of [pairs]: every two extra mismatches cost one point. */
    val score: Int get() = (pairs - mismatches / 2).coerceIn(0, pairs)
    val perfect: Boolean get() = isComplete && mismatches == 0
}
