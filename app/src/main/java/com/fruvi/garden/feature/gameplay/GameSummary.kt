package com.fruvi.garden.feature.gameplay

import com.fruvi.garden.core.gameengine.GameResult
import com.fruvi.garden.domain.model.GameMode
import com.fruvi.garden.domain.repository.GameRecordOutcome

/**
 * Everything the Results screen shows, encoded into the navigation route so results survive
 * process death without re-granting rewards (rewards are granted before navigating).
 */
data class GameSummary(
    val mode: GameMode,
    val score: Int,
    val sliced: Int,
    val perfect: Int,
    val combo: Int,
    val duration: Int,
    val coins: Int,
    val xp: Int,
    val newBest: Boolean,
    val levelBefore: Int,
    val levelAfter: Int,
    val challengeLevel: Int,
    val won: Boolean,
    val granted: Boolean,
    val unlocked: List<String>,
    val topFruits: List<Pair<String, Int>>,
) {
    fun encode(): String = listOf(
        "m" to mode.name, "s" to score, "sl" to sliced, "p" to perfect, "c" to combo, "d" to duration,
        "co" to coins, "x" to xp, "nb" to b(newBest), "lb" to levelBefore, "la" to levelAfter,
        "cl" to challengeLevel, "w" to b(won), "g" to b(granted),
        "u" to unlocked.joinToString("."),
        "f" to topFruits.joinToString(".") { "${it.first}-${it.second}" },
    ).joinToString("~") { "${it.first}=${it.second}" }

    companion object {
        private fun b(v: Boolean) = if (v) 1 else 0

        fun from(result: GameResult, outcome: GameRecordOutcome) = GameSummary(
            mode = result.mode,
            score = result.score,
            sliced = result.fruitsSliced,
            perfect = result.perfectSlices,
            combo = result.maxCombo,
            duration = result.durationSec,
            coins = outcome.reward.coins,
            xp = outcome.reward.xp,
            newBest = outcome.newBest,
            levelBefore = outcome.levelBefore,
            levelAfter = outcome.levelAfter,
            challengeLevel = result.challengeLevel ?: 0,
            won = result.challengeWon,
            granted = outcome.newlyGranted,
            unlocked = outcome.newlyUnlockedFruits,
            topFruits = result.slicedByFruit.entries.sortedByDescending { it.value }.take(6).map { it.key to it.value },
        )

        /** Decodes a summary; malformed input yields null so the screen can show a safe fallback. */
        fun decode(raw: String?): GameSummary? = runCatching {
            val map = raw!!.split("~").associate { part ->
                val idx = part.indexOf('=')
                part.substring(0, idx) to part.substring(idx + 1)
            }
            fun i(k: String) = map[k]?.toIntOrNull() ?: 0
            fun list(k: String) = map[k].orEmpty().split(".").filter { it.isNotBlank() }
            GameSummary(
                mode = GameMode.valueOf(map.getValue("m")),
                score = i("s"), sliced = i("sl"), perfect = i("p"), combo = i("c"), duration = i("d"),
                coins = i("co"), xp = i("x"), newBest = i("nb") == 1, levelBefore = i("lb"), levelAfter = i("la"),
                challengeLevel = i("cl"), won = i("w") == 1, granted = i("g") == 1,
                unlocked = list("u"),
                topFruits = list("f").mapNotNull { e ->
                    val dash = e.lastIndexOf('-')
                    if (dash <= 0) null else e.substring(0, dash) to (e.substring(dash + 1).toIntOrNull() ?: 0)
                },
            )
        }.getOrNull()
    }
}
