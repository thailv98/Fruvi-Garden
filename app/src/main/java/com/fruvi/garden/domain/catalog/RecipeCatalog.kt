package com.fruvi.garden.domain.catalog

import com.fruvi.garden.R
import com.fruvi.garden.domain.model.RecipeDef

/** All smoothie recipes. A recipe matches when the blender holds exactly its ingredient set. */
object RecipeCatalog {
    val all: List<RecipeDef> = listOf(
        RecipeDef("sunrise_splash", R.string.recipe_sunrise_splash, setOf("orange", "mango")),
        RecipeDef("berry_breeze", R.string.recipe_berry_breeze, setOf("strawberry", "blueberry")),
        RecipeDef("tropical_tide", R.string.recipe_tropical_tide, setOf("pineapple", "coconut")),
        RecipeDef("green_giggle", R.string.recipe_green_giggle, setOf("kiwi", "pear")),
        RecipeDef("pink_cloud", R.string.recipe_pink_cloud, setOf("strawberry", "banana")),
        RecipeDef("lemon_fizz", R.string.recipe_lemon_fizz, setOf("lemon", "apple")),
        RecipeDef("grape_galaxy", R.string.recipe_grape_galaxy, setOf("grapes", "blueberry")),
        RecipeDef("peachy_keen", R.string.recipe_peachy_keen, setOf("peach", "apricot")),
        RecipeDef("cherry_bounce", R.string.recipe_cherry_bounce, setOf("cherry", "apple")),
        RecipeDef("mango_moon", R.string.recipe_mango_moon, setOf("mango", "banana")),
        RecipeDef("citrus_sparkle", R.string.recipe_citrus_sparkle, setOf("orange", "lemon", "grapefruit")),
        RecipeDef("jungle_jam", R.string.recipe_jungle_jam, setOf("banana", "pineapple", "mango")),
        RecipeDef("purple_parade", R.string.recipe_purple_parade, setOf("plum", "grapes", "blackberry")),
        RecipeDef("ruby_rush", R.string.recipe_ruby_rush, setOf("pomegranate", "cherry", "raspberry")),
        RecipeDef("garden_glow", R.string.recipe_garden_glow, setOf("apple", "pear", "kiwi")),
        RecipeDef("island_hug", R.string.recipe_island_hug, setOf("coconut", "mango", "papaya")),
        RecipeDef("morning_meadow", R.string.recipe_morning_meadow, setOf("melon", "kiwi")),
        RecipeDef("velvet_night", R.string.recipe_velvet_night, setOf("blackberry", "blueberry", "fig")),
        RecipeDef("avocado_dream", R.string.recipe_avocado_dream, setOf("avocado", "banana")),
        RecipeDef("golden_hour", R.string.recipe_golden_hour, setOf("apricot", "peach", "mango")),
        RecipeDef("dragon_dance", R.string.recipe_dragon_dance, setOf("dragonfruit", "lychee")),
        RecipeDef("starlight_sip", R.string.recipe_starlight_sip, setOf("starfruit", "pineapple")),
        RecipeDef("lychee_lullaby", R.string.recipe_lychee_lullaby, setOf("lychee", "raspberry")),
        RecipeDef("passion_punch", R.string.recipe_passion_punch, setOf("passionfruit", "orange")),
        RecipeDef("guava_glide", R.string.recipe_guava_glide, setOf("guava", "strawberry")),
        RecipeDef("fig_swirl", R.string.recipe_fig_swirl, setOf("fig", "melon")),
        RecipeDef("rainbow_ribbon", R.string.recipe_rainbow_ribbon, setOf("strawberry", "orange", "banana", "kiwi", "blueberry")),
        RecipeDef("sunny_orchard", R.string.recipe_sunny_orchard, setOf("apple", "peach", "pear", "cherry")),
        RecipeDef("coconut_cloud", R.string.recipe_coconut_cloud, setOf("coconut", "banana")),
        RecipeDef("tangy_tango", R.string.recipe_tangy_tango, setOf("grapefruit", "pineapple")),
        RecipeDef("plum_shake", R.string.recipe_plum_shake, setOf("plum", "banana")),
        RecipeDef("raspberry_ripple", R.string.recipe_raspberry_ripple, setOf("raspberry", "banana")),
        RecipeDef("blue_lagoon", R.string.recipe_blue_lagoon, setOf("blueberry", "coconut")),
        RecipeDef("tropical_fireworks", R.string.recipe_tropical_fireworks, setOf("dragonfruit", "mango", "pineapple", "passionfruit")),
        RecipeDef("melon_medley", R.string.recipe_melon_medley, setOf("melon", "watermelon")),
        RecipeDef("cherry_blossom", R.string.recipe_cherry_blossom, setOf("cherry", "lychee")),
        RecipeDef("papaya_paradise", R.string.recipe_papaya_paradise, setOf("papaya", "orange")),
        RecipeDef("green_machine", R.string.recipe_green_machine, setOf("avocado", "kiwi", "apple")),
        RecipeDef("berry_bonanza", R.string.recipe_berry_bonanza, setOf("strawberry", "raspberry", "blueberry", "blackberry")),
        RecipeDef("lemon_drop", R.string.recipe_lemon_drop, setOf("lemon", "peach")),
        RecipeDef("pomegranate_glow", R.string.recipe_pomegranate_glow, setOf("pomegranate", "orange")),
        RecipeDef("guava_groove", R.string.recipe_guava_groove, setOf("guava", "mango")),
        RecipeDef("star_sparkler", R.string.recipe_star_sparkler, setOf("starfruit", "lemon", "kiwi")),
        RecipeDef("fig_fiesta", R.string.recipe_fig_fiesta, setOf("fig", "grapes")),
        RecipeDef("apricot_sunset", R.string.recipe_apricot_sunset, setOf("apricot", "papaya")),
        RecipeDef("garden_royale", R.string.recipe_garden_royale, setOf("dragonfruit", "starfruit", "passionfruit", "lychee", "guava")),
        RecipeDef("watermelon_wave", R.string.recipe_watermelon_wave, setOf("watermelon", "lemon")),
        RecipeDef("mellow_yellow", R.string.recipe_mellow_yellow, setOf("banana", "pineapple", "lemon")),
        RecipeDef("cozy_autumn", R.string.recipe_cozy_autumn, setOf("pear", "fig", "apple")),
        RecipeDef("purple_rain", R.string.recipe_purple_rain, setOf("grapes", "plum")),
        RecipeDef("cherry_pop", R.string.recipe_cherry_pop, setOf("cherry", "watermelon")),
        RecipeDef("watermelon_kiss", R.string.recipe_watermelon_kiss, setOf("watermelon", "strawberry")),
    )

    private val byId = all.associateBy { it.id }
    private val bySet = all.associateBy { it.ingredients }

    fun byId(id: String): RecipeDef? = byId[id]

    /** Returns the recipe whose ingredient set exactly equals [ingredients], or null. */
    fun match(ingredients: Collection<String>): RecipeDef? = bySet[ingredients.toSet()]
}
