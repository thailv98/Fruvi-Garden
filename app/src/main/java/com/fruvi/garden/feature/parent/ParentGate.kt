package com.fruvi.garden.feature.parent

import com.fruvi.garden.core.common.TimeProvider
import kotlin.random.Random

/**
 * Grown-up gate: a multiplication question children are unlikely to solve, with a short
 * cool-down after repeated wrong answers. Pure and unit tested.
 */
class ParentGateLogic(private val time: TimeProvider, private val random: Random = Random.Default) {
    var a = 0; private set
    var b = 0; private set
    var wrongAttempts = 0; private set
    private var lockedUntil = 0L

    init { newQuestion() }

    fun newQuestion() {
        a = random.nextInt(6, 13)
        b = random.nextInt(3, 10)
    }

    fun lockRemainingMs(): Long = (lockedUntil - time.nowMillis()).coerceAtLeast(0)

    enum class Result { PASSED, WRONG, LOCKED }

    fun submit(answer: String): Result {
        if (lockRemainingMs() > 0) return Result.LOCKED
        val value = answer.trim().toIntOrNull()
        if (value == a * b) {
            wrongAttempts = 0
            return Result.PASSED
        }
        wrongAttempts++
        newQuestion()
        if (wrongAttempts >= MAX_ATTEMPTS) {
            wrongAttempts = 0
            lockedUntil = time.nowMillis() + LOCK_MS
            return Result.LOCKED
        }
        return Result.WRONG
    }

    companion object {
        const val MAX_ATTEMPTS = 3
        const val LOCK_MS = 30_000L
    }
}
