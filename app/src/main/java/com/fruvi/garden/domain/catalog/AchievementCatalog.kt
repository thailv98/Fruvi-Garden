package com.fruvi.garden.domain.catalog

import com.fruvi.garden.R
import com.fruvi.garden.domain.model.AchievementCondition
import com.fruvi.garden.domain.model.AchievementDef
import com.fruvi.garden.domain.model.Stat

object AchievementCatalog {
    val all: List<AchievementDef> = listOf(
        AchievementDef("first_slice", R.string.ach_first_slice_title, R.string.ach_first_slice_desc, AchievementCondition.STAT_AT_LEAST, Stat.FRUITS_SLICED, 1, 20, 10, "apple"),
        AchievementDef("slicer_100", R.string.ach_slicer_100_title, R.string.ach_slicer_100_desc, AchievementCondition.STAT_AT_LEAST, Stat.FRUITS_SLICED, 100, 60, 40, "orange"),
        AchievementDef("slicer_1000", R.string.ach_slicer_1000_title, R.string.ach_slicer_1000_desc, AchievementCondition.STAT_AT_LEAST, Stat.FRUITS_SLICED, 1000, 200, 120, "watermelon"),
        AchievementDef("slicer_5000", R.string.ach_slicer_5000_title, R.string.ach_slicer_5000_desc, AchievementCondition.STAT_AT_LEAST, Stat.FRUITS_SLICED, 5000, 500, 300, "dragonfruit"),
        AchievementDef("combo_5", R.string.ach_combo_5_title, R.string.ach_combo_5_desc, AchievementCondition.STAT_AT_LEAST, Stat.BEST_COMBO, 5, 50, 30, "cherry"),
        AchievementDef("combo_10", R.string.ach_combo_10_title, R.string.ach_combo_10_desc, AchievementCondition.STAT_AT_LEAST, Stat.BEST_COMBO, 10, 150, 80, "strawberry"),
        AchievementDef("perfect_10", R.string.ach_perfect_10_title, R.string.ach_perfect_10_desc, AchievementCondition.STAT_AT_LEAST, Stat.PERFECT_SLICES, 10, 50, 30, "kiwi"),
        AchievementDef("perfect_100", R.string.ach_perfect_100_title, R.string.ach_perfect_100_desc, AchievementCondition.STAT_AT_LEAST, Stat.PERFECT_SLICES, 100, 200, 120, "starfruit"),
        AchievementDef("games_10", R.string.ach_games_10_title, R.string.ach_games_10_desc, AchievementCondition.STAT_AT_LEAST, Stat.GAMES_PLAYED, 10, 60, 40, "banana"),
        AchievementDef("games_50", R.string.ach_games_50_title, R.string.ach_games_50_desc, AchievementCondition.STAT_AT_LEAST, Stat.GAMES_PLAYED, 50, 200, 120, "pineapple"),
        AchievementDef("classic_1000", R.string.ach_classic_1000_title, R.string.ach_classic_1000_desc, AchievementCondition.STAT_AT_LEAST, Stat.BEST_CLASSIC, 1000, 120, 80, "apple"),
        AchievementDef("time_800", R.string.ach_time_800_title, R.string.ach_time_800_desc, AchievementCondition.STAT_AT_LEAST, Stat.BEST_TIME_ATTACK, 800, 120, 80, "lemon"),
        AchievementDef("relax_5", R.string.ach_relax_5_title, R.string.ach_relax_5_desc, AchievementCondition.STAT_AT_LEAST, Stat.RELAX_SESSIONS, 5, 80, 50, "melon"),
        AchievementDef("tap_200", R.string.ach_tap_200_title, R.string.ach_tap_200_desc, AchievementCondition.STAT_AT_LEAST, Stat.TAP_POPS, 200, 100, 60, "blueberry"),
        AchievementDef("challenge_5", R.string.ach_challenge_5_title, R.string.ach_challenge_5_desc, AchievementCondition.STAT_AT_LEAST, Stat.CHALLENGE_CLEARED, 5, 120, 80, "plum"),
        AchievementDef("challenge_20", R.string.ach_challenge_20_title, R.string.ach_challenge_20_desc, AchievementCondition.STAT_AT_LEAST, Stat.CHALLENGE_CLEARED, 20, 500, 300, "pomegranate"),
        AchievementDef("first_smoothie", R.string.ach_first_smoothie_title, R.string.ach_first_smoothie_desc, AchievementCondition.STAT_AT_LEAST, Stat.SMOOTHIES_MADE, 1, 30, 20, "mango"),
        AchievementDef("smoothie_25", R.string.ach_smoothie_25_title, R.string.ach_smoothie_25_desc, AchievementCondition.STAT_AT_LEAST, Stat.SMOOTHIES_MADE, 25, 150, 100, "peach"),
        AchievementDef("recipes_10", R.string.ach_recipes_10_title, R.string.ach_recipes_10_desc, AchievementCondition.RECIPES_DISCOVERED, null, 10, 150, 100, "grapes"),
        AchievementDef("recipes_all", R.string.ach_recipes_all_title, R.string.ach_recipes_all_desc, AchievementCondition.RECIPES_DISCOVERED, null, 52, 800, 500, "passionfruit"),
        AchievementDef("first_harvest", R.string.ach_first_harvest_title, R.string.ach_first_harvest_desc, AchievementCondition.STAT_AT_LEAST, Stat.HARVESTS, 1, 30, 20, "pear"),
        AchievementDef("harvest_50", R.string.ach_harvest_50_title, R.string.ach_harvest_50_desc, AchievementCondition.STAT_AT_LEAST, Stat.HARVESTS, 50, 250, 150, "avocado"),
        AchievementDef("water_30", R.string.ach_water_30_title, R.string.ach_water_30_desc, AchievementCondition.STAT_AT_LEAST, Stat.WATERINGS, 30, 80, 50, "coconut"),
        AchievementDef("plots_6", R.string.ach_plots_6_title, R.string.ach_plots_6_desc, AchievementCondition.PLOTS_OWNED, null, 6, 150, 100, "papaya"),
        AchievementDef("decor_3", R.string.ach_decor_3_title, R.string.ach_decor_3_desc, AchievementCondition.DECORATIONS_OWNED, null, 3, 100, 60, "fig"),
        AchievementDef("fruits_10", R.string.ach_fruits_10_title, R.string.ach_fruits_10_desc, AchievementCondition.FRUITS_UNLOCKED, null, 10, 100, 60, "guava"),
        AchievementDef("fruits_all", R.string.ach_fruits_all_title, R.string.ach_fruits_all_desc, AchievementCondition.FRUITS_UNLOCKED, null, 30, 600, 400, "lychee"),
        AchievementDef("level_5", R.string.ach_level_5_title, R.string.ach_level_5_desc, AchievementCondition.LEVEL_AT_LEAST, null, 5, 100, 0, "apricot"),
        AchievementDef("level_10", R.string.ach_level_10_title, R.string.ach_level_10_desc, AchievementCondition.LEVEL_AT_LEAST, null, 10, 250, 0, "raspberry"),
        AchievementDef("quiz_50", R.string.ach_quiz_50_title, R.string.ach_quiz_50_desc, AchievementCondition.STAT_AT_LEAST, Stat.QUIZ_CORRECT, 50, 150, 100, "blackberry"),
        AchievementDef("learning_7", R.string.ach_learning_7_title, R.string.ach_learning_7_desc, AchievementCondition.STAT_AT_LEAST, Stat.LEARNING_GAMES_TRIED, 7, 120, 80, "grapefruit"),
        AchievementDef("memory_perfect", R.string.ach_memory_perfect_title, R.string.ach_memory_perfect_desc, AchievementCondition.STAT_AT_LEAST, Stat.MEMORY_PERFECT, 1, 80, 50, "cherry"),
        AchievementDef("two_player_5", R.string.ach_two_player_5_title, R.string.ach_two_player_5_desc, AchievementCondition.STAT_AT_LEAST, Stat.TWO_PLAYER_GAMES, 5, 100, 60, "orange"),
        AchievementDef("missions_10", R.string.ach_missions_10_title, R.string.ach_missions_10_desc, AchievementCondition.STAT_AT_LEAST, Stat.MISSIONS_CLAIMED, 10, 150, 100, "strawberry"),
        AchievementDef("coins_5000", R.string.ach_coins_5000_title, R.string.ach_coins_5000_desc, AchievementCondition.STAT_AT_LEAST, Stat.COINS_EARNED, 5000, 0, 200, "starfruit"),
        AchievementDef("encyclopedia_30", R.string.ach_encyclopedia_30_title, R.string.ach_encyclopedia_30_desc, AchievementCondition.STAT_AT_LEAST, Stat.ENCYCLOPEDIA_VIEWED, 30, 150, 100, "kiwi"),
        AchievementDef("music_50", R.string.ach_music_50_title, R.string.ach_music_50_desc, AchievementCondition.STAT_AT_LEAST, Stat.MUSIC_NOTES, 50, 60, 40, "watermelon"),
    )

    private val byId = all.associateBy { it.id }
    fun byId(id: String): AchievementDef? = byId[id]
}
