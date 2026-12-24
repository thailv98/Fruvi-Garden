package com.fruvi.garden.domain.catalog

enum class ChallengeObjective { SCORE, SLICE_FRUIT, COMBO, PERFECT, SLICE_ANY }

data class ChallengeLevel(
    val number: Int,
    val objective: ChallengeObjective,
    val target: Int,
    val fruitId: String? = null,
    val timeLimitSec: Int,
    val maxMistakes: Int,
    /** Fruits that may appear in this level (always contains [fruitId] when set). */
    val fruitPool: List<String>,
    val hazards: Boolean,
) {
    val coinReward: Int get() = 30 + number * 10
    val xpReward: Int get() = 20 + number * 8
}

object ChallengeCatalog {
    private val basic = listOf("apple", "banana", "orange", "strawberry", "watermelon", "lemon")
    private val mid = basic + listOf("grapes", "peach", "pear", "cherry", "kiwi", "pineapple")
    private val wide = mid + listOf("mango", "blueberry", "plum", "coconut", "melon", "apricot")

    val levels: List<ChallengeLevel> = listOf(
        ChallengeLevel(1, ChallengeObjective.SLICE_ANY, 15, null, 45, 5, basic, false),
        ChallengeLevel(2, ChallengeObjective.SLICE_FRUIT, 6, "apple", 45, 5, basic, false),
        ChallengeLevel(3, ChallengeObjective.SCORE, 250, null, 45, 5, basic, false),
        ChallengeLevel(4, ChallengeObjective.COMBO, 3, null, 50, 5, basic, false),
        ChallengeLevel(5, ChallengeObjective.SLICE_FRUIT, 8, "watermelon", 50, 4, basic, true),
        ChallengeLevel(6, ChallengeObjective.PERFECT, 3, null, 50, 4, basic, false),
        ChallengeLevel(7, ChallengeObjective.SCORE, 450, null, 50, 4, mid, true),
        ChallengeLevel(8, ChallengeObjective.SLICE_FRUIT, 8, "grapes", 50, 4, mid, true),
        ChallengeLevel(9, ChallengeObjective.SLICE_ANY, 35, null, 50, 4, mid, true),
        ChallengeLevel(10, ChallengeObjective.COMBO, 4, null, 55, 4, mid, true),
        ChallengeLevel(11, ChallengeObjective.SLICE_FRUIT, 10, "cherry", 55, 3, mid, true),
        ChallengeLevel(12, ChallengeObjective.PERFECT, 6, null, 55, 3, mid, true),
        ChallengeLevel(13, ChallengeObjective.SCORE, 700, null, 55, 3, mid, true),
        ChallengeLevel(14, ChallengeObjective.SLICE_FRUIT, 10, "kiwi", 55, 3, wide, true),
        ChallengeLevel(15, ChallengeObjective.COMBO, 5, null, 60, 3, wide, true),
        ChallengeLevel(16, ChallengeObjective.SLICE_ANY, 55, null, 60, 3, wide, true),
        ChallengeLevel(17, ChallengeObjective.SLICE_FRUIT, 12, "mango", 60, 3, wide, true),
        ChallengeLevel(18, ChallengeObjective.PERFECT, 10, null, 60, 2, wide, true),
        ChallengeLevel(19, ChallengeObjective.SCORE, 1000, null, 60, 2, wide, true),
        ChallengeLevel(20, ChallengeObjective.COMBO, 6, null, 60, 2, wide, true),
    )

    fun level(number: Int): ChallengeLevel = levels[(number - 1).coerceIn(0, levels.lastIndex)]
}
