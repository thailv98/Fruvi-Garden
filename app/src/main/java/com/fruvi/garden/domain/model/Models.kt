package com.fruvi.garden.domain.model

import androidx.annotation.StringRes

/** Rarity tiers. Drives unlock price, seed price, growth time and recipe rewards. */
enum class Rarity(val unlockPrice: Int, val seedPrice: Int, val growMinutes: Int, val harvestCoins: Int) {
    COMMON(unlockPrice = 80, seedPrice = 10, growMinutes = 5, harvestCoins = 20),
    UNCOMMON(unlockPrice = 160, seedPrice = 20, growMinutes = 10, harvestCoins = 40),
    RARE(unlockPrice = 300, seedPrice = 35, growMinutes = 20, harvestCoins = 75),
    EPIC(unlockPrice = 500, seedPrice = 50, growMinutes = 30, harvestCoins = 110),
    LEGENDARY(unlockPrice = 800, seedPrice = 80, growMinutes = 45, harvestCoins = 170),
}

/** Simple colour families used by the learning games. */
enum class ColorFamily { RED, ORANGE, YELLOW, GREEN, BLUE, PURPLE, PINK, BROWN }

/** Silhouette archetypes used by the procedural fruit renderer. */
enum class FruitShape {
    ROUND, OVAL, BANANA, STRAWBERRY, WATERMELON, PINEAPPLE, GRAPES, CHERRY, KIWI,
    SMALL_BERRY, PEAR, AVOCADO, PAPAYA, DRUPE, STAR, DRAGON, MANGO, TEARDROP, COCONUT, POMEGRANATE, LYCHEE,
}

/** Surface decoration drawn on top of the fruit body. */
enum class FruitPattern { NONE, STRIPES, DOTS, SPECKLES, NET, FUZZ, SCALES, BUMPS }

/** Pure visual description of a fruit; colours are ARGB longs so the model stays UI-agnostic. */
data class FruitVisual(
    val shape: FruitShape,
    val body: Long,
    val bodyShade: Long,
    val flesh: Long,
    val seed: Long,
    val pattern: FruitPattern = FruitPattern.NONE,
    val patternColor: Long = 0x33000000,
    val leaf: Boolean = true,
    val sizeScale: Float = 1f,
)

/** Data-driven definition of one fruit. */
data class FruitDef(
    val id: String,
    @StringRes val nameRes: Int,
    @StringRes val descriptionRes: Int,
    @StringRes val funFactRes: Int,
    val pronunciation: String,
    val rarity: Rarity,
    val unlockLevel: Int,
    val score: Int,
    val juiceColor: Long,
    val colorFamily: ColorFamily,
    val visual: FruitVisual,
)

data class RecipeDef(
    val id: String,
    @StringRes val nameRes: Int,
    val ingredients: Set<String>,
) {
    val tier: Int get() = ingredients.size
}

/** Statistic keys tracked by the progression system. */
enum class Stat {
    FRUITS_SLICED, GAMES_PLAYED, BEST_COMBO, PERFECT_SLICES, BEST_CLASSIC, BEST_TIME_ATTACK, BEST_RELAX, BEST_TAP,
    TAP_POPS, RELAX_SESSIONS, CHALLENGE_CLEARED, SMOOTHIES_MADE, HARVESTS, PLANTS_PLANTED, WATERINGS,
    QUIZ_CORRECT, LEARNING_SESSIONS, LEARNING_GAMES_TRIED, TWO_PLAYER_GAMES, MISSIONS_CLAIMED, COINS_EARNED,
    MUSIC_NOTES, ENCYCLOPEDIA_VIEWED, MEMORY_PERFECT,
}

enum class AchievementCondition { STAT_AT_LEAST, LEVEL_AT_LEAST, FRUITS_UNLOCKED, RECIPES_DISCOVERED, PLOTS_OWNED, DECORATIONS_OWNED }

data class AchievementDef(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    val condition: AchievementCondition,
    val stat: Stat? = null,
    val target: Long,
    val coins: Int,
    val xp: Int,
    val iconFruit: String,
)

enum class MissionType(val stat: Stat?) {
    SLICE_FRUITS(Stat.FRUITS_SLICED),
    PLAY_GAMES(Stat.GAMES_PLAYED),
    PERFECT_SLICES(Stat.PERFECT_SLICES),
    MAKE_SMOOTHIES(Stat.SMOOTHIES_MADE),
    HARVEST(Stat.HARVESTS),
    WATER_PLANTS(Stat.WATERINGS),
    QUIZ_CORRECT(Stat.QUIZ_CORRECT),
    LEARNING_SESSIONS(Stat.LEARNING_SESSIONS),
    TAP_POPS(Stat.TAP_POPS),
}

data class MissionDef(
    val id: String,
    val type: MissionType,
    val target: Int,
    val coins: Int,
    val xp: Int,
)

data class DailyMission(
    val def: MissionDef,
    val dateKey: String,
    val progress: Int,
    val claimed: Boolean,
) {
    val completed: Boolean get() = progress >= def.target
    val fraction: Float get() = (progress.toFloat() / def.target).coerceIn(0f, 1f)
}

data class DecorationDef(val id: String, @StringRes val nameRes: Int, val price: Int, val kind: DecorationKind)

enum class DecorationKind { FENCE, FLOWERS, MUSHROOM, POND, SCARECROW, BIRDHOUSE, LANTERN, BENCH, ROCKS, WINDMILL }

data class PlayerProfile(
    val name: String,
    val avatarFruit: String,
    val coins: Long,
    val xp: Long,
) {
    val level: Int get() = LevelCurve.levelForXp(xp)
}

/** XP curve: reaching level L requires 40 * (L-1) * L total XP. Capped at [MAX_LEVEL]. */
object LevelCurve {
    const val MAX_LEVEL = 50

    fun totalXpForLevel(level: Int): Long {
        val l = level.coerceIn(1, MAX_LEVEL).toLong()
        return 40L * (l - 1) * l
    }

    fun levelForXp(xp: Long): Int {
        if (xp <= 0) return 1
        var level = 1
        while (level < MAX_LEVEL && totalXpForLevel(level + 1) <= xp) level++
        return level
    }

    /** Progress inside the current level in [0,1]. */
    fun progressInLevel(xp: Long): Float {
        val level = levelForXp(xp)
        if (level >= MAX_LEVEL) return 1f
        val start = totalXpForLevel(level)
        val end = totalXpForLevel(level + 1)
        return ((xp - start).toFloat() / (end - start)).coerceIn(0f, 1f)
    }

    fun xpToNextLevel(xp: Long): Long {
        val level = levelForXp(xp)
        if (level >= MAX_LEVEL) return 0
        return totalXpForLevel(level + 1) - xp
    }
}

/** A reward granted exactly once per unique key. */
data class Reward(val coins: Int, val xp: Int)

enum class GameMode { CLASSIC, TIME_ATTACK, RELAX, CHALLENGE, TAP, TWO_PLAYER }
