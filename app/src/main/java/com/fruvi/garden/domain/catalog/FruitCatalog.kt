package com.fruvi.garden.domain.catalog

import com.fruvi.garden.R
import com.fruvi.garden.domain.model.ColorFamily
import com.fruvi.garden.domain.model.FruitDef
import com.fruvi.garden.domain.model.FruitPattern
import com.fruvi.garden.domain.model.FruitShape
import com.fruvi.garden.domain.model.FruitVisual
import com.fruvi.garden.domain.model.Rarity

/**
 * Data-driven definitions of every fruit in Fruvi Garden.
 * Visuals are procedural (see FruitArt) so every illustration is original vector art.
 */
object FruitCatalog {

    private fun fruit(
        id: String, name: Int, desc: Int, fact: Int, pron: String, rarity: Rarity, level: Int, score: Int,
        juice: Long, family: ColorFamily, visual: FruitVisual,
    ) = FruitDef(id, name, desc, fact, pron, rarity, level, score, juice, family, visual)

    val all: List<FruitDef> = listOf(
        fruit("apple", R.string.fruit_apple_name, R.string.fruit_apple_desc, R.string.fruit_apple_fact, "AP-uhl",
            Rarity.COMMON, 1, 10, 0xFFF2E6A8, ColorFamily.RED,
            FruitVisual(FruitShape.ROUND, 0xFFE8403A, 0xFFB52A2A, 0xFFF7EFC4, 0xFF5A3418)),
        fruit("banana", R.string.fruit_banana_name, R.string.fruit_banana_desc, R.string.fruit_banana_fact, "buh-NAN-uh",
            Rarity.COMMON, 1, 10, 0xFFFFF3B0, ColorFamily.YELLOW,
            FruitVisual(FruitShape.BANANA, 0xFFFFD93B, 0xFFE0A800, 0xFFFFF6D5, 0xFF6B5320, leaf = false, sizeScale = 1.1f)),
        fruit("orange", R.string.fruit_orange_name, R.string.fruit_orange_desc, R.string.fruit_orange_fact, "OR-inj",
            Rarity.COMMON, 1, 10, 0xFFFFA726, ColorFamily.ORANGE,
            FruitVisual(FruitShape.ROUND, 0xFFFF9A1F, 0xFFE07000, 0xFFFFC266, 0xFFFFF1D0, FruitPattern.DOTS, 0x22FFFFFF)),
        fruit("strawberry", R.string.fruit_strawberry_name, R.string.fruit_strawberry_desc, R.string.fruit_strawberry_fact, "STRAW-bair-ee",
            Rarity.COMMON, 1, 12, 0xFFFF3D5A, ColorFamily.RED,
            FruitVisual(FruitShape.STRAWBERRY, 0xFFFF3B55, 0xFFC8203A, 0xFFFF8FA0, 0xFFFFE37A, FruitPattern.DOTS, 0xFFFFE37A, sizeScale = 0.85f)),
        fruit("watermelon", R.string.fruit_watermelon_name, R.string.fruit_watermelon_desc, R.string.fruit_watermelon_fact, "WAW-ter-mel-uhn",
            Rarity.COMMON, 1, 15, 0xFFFF4F6D, ColorFamily.GREEN,
            FruitVisual(FruitShape.WATERMELON, 0xFF3FA34D, 0xFF246B30, 0xFFFF5470, 0xFF2B1A12, FruitPattern.STRIPES, 0xFF1F5A28, leaf = false, sizeScale = 1.35f)),
        fruit("lemon", R.string.fruit_lemon_name, R.string.fruit_lemon_desc, R.string.fruit_lemon_fact, "LEM-uhn",
            Rarity.COMMON, 1, 10, 0xFFFFF176, ColorFamily.YELLOW,
            FruitVisual(FruitShape.OVAL, 0xFFFFE14D, 0xFFE3B800, 0xFFFFF59D, 0xFFFFFDE7, FruitPattern.DOTS, 0x22FFFFFF, sizeScale = 0.9f)),
        fruit("grapes", R.string.fruit_grapes_name, R.string.fruit_grapes_desc, R.string.fruit_grapes_fact, "GRAYPS",
            Rarity.COMMON, 2, 12, 0xFF9C4DCC, ColorFamily.PURPLE,
            FruitVisual(FruitShape.GRAPES, 0xFF8E44AD, 0xFF5E2B7A, 0xFFD7B4F0, 0xFF6A4B2A)),
        fruit("peach", R.string.fruit_peach_name, R.string.fruit_peach_desc, R.string.fruit_peach_fact, "PEECH",
            Rarity.COMMON, 2, 12, 0xFFFFB38A, ColorFamily.ORANGE,
            FruitVisual(FruitShape.ROUND, 0xFFFFAA80, 0xFFF0706A, 0xFFFFD27A, 0xFF8B3A1E, FruitPattern.FUZZ, 0x22FFFFFF)),
        fruit("pear", R.string.fruit_pear_name, R.string.fruit_pear_desc, R.string.fruit_pear_fact, "PAIR",
            Rarity.COMMON, 3, 10, 0xFFE6F2A2, ColorFamily.GREEN,
            FruitVisual(FruitShape.PEAR, 0xFFB5D94A, 0xFF7FA526, 0xFFF5F7D0, 0xFF5A3418, FruitPattern.SPECKLES, 0x335A3418)),
        fruit("cherry", R.string.fruit_cherry_name, R.string.fruit_cherry_desc, R.string.fruit_cherry_fact, "CHAIR-ee",
            Rarity.COMMON, 3, 14, 0xFFD3204A, ColorFamily.RED,
            FruitVisual(FruitShape.CHERRY, 0xFFD81B3C, 0xFF8E0E26, 0xFFFF6F8A, 0xFFF2D8B0, sizeScale = 0.85f)),
        fruit("kiwi", R.string.fruit_kiwi_name, R.string.fruit_kiwi_desc, R.string.fruit_kiwi_fact, "KEE-wee",
            Rarity.UNCOMMON, 4, 15, 0xFF9CCC3C, ColorFamily.BROWN,
            FruitVisual(FruitShape.KIWI, 0xFF9C7448, 0xFF6E4E2C, 0xFF8BC34A, 0xFF1B1B1B, FruitPattern.FUZZ, 0x33FFFFFF, leaf = false, sizeScale = 0.9f)),
        fruit("pineapple", R.string.fruit_pineapple_name, R.string.fruit_pineapple_desc, R.string.fruit_pineapple_fact, "PINE-ap-uhl",
            Rarity.UNCOMMON, 4, 18, 0xFFFFE066, ColorFamily.YELLOW,
            FruitVisual(FruitShape.PINEAPPLE, 0xFFF7B72D, 0xFFC27C12, 0xFFFFEB7A, 0xFFC27C12, FruitPattern.SCALES, 0x55A0560A, sizeScale = 1.2f)),
        fruit("mango", R.string.fruit_mango_name, R.string.fruit_mango_desc, R.string.fruit_mango_fact, "MANG-goh",
            Rarity.UNCOMMON, 5, 16, 0xFFFFB300, ColorFamily.ORANGE,
            FruitVisual(FruitShape.MANGO, 0xFFFFB627, 0xFFE8553A, 0xFFFFC94A, 0xFFF6E7B0, sizeScale = 1.05f)),
        fruit("blueberry", R.string.fruit_blueberry_name, R.string.fruit_blueberry_desc, R.string.fruit_blueberry_fact, "BLOO-bair-ee",
            Rarity.UNCOMMON, 5, 14, 0xFF5C6BC0, ColorFamily.BLUE,
            FruitVisual(FruitShape.SMALL_BERRY, 0xFF4A64C8, 0xFF2C3E8C, 0xFFB9C3F0, 0xFF6C7FD8, leaf = false, sizeScale = 0.7f)),
        fruit("plum", R.string.fruit_plum_name, R.string.fruit_plum_desc, R.string.fruit_plum_fact, "PLUHM",
            Rarity.UNCOMMON, 6, 14, 0xFFB0306A, ColorFamily.PURPLE,
            FruitVisual(FruitShape.ROUND, 0xFF7B2F7A, 0xFF4E1A50, 0xFFFFCF5C, 0xFF8A4A1E)),
        fruit("coconut", R.string.fruit_coconut_name, R.string.fruit_coconut_desc, R.string.fruit_coconut_fact, "KOH-kuh-nuht",
            Rarity.UNCOMMON, 6, 20, 0xFFF5F5F0, ColorFamily.BROWN,
            FruitVisual(FruitShape.COCONUT, 0xFF8A5A33, 0xFF5C3A1E, 0xFFFFFFFF, 0xFF5C3A1E, FruitPattern.FUZZ, 0x44D9B48A, leaf = false, sizeScale = 1.1f)),
        fruit("melon", R.string.fruit_melon_name, R.string.fruit_melon_desc, R.string.fruit_melon_fact, "MEL-uhn",
            Rarity.UNCOMMON, 7, 16, 0xFFFFB06B, ColorFamily.GREEN,
            FruitVisual(FruitShape.ROUND, 0xFFC5D88A, 0xFF8FA552, 0xFFFFA65C, 0xFFF4E2B5, FruitPattern.NET, 0x88F4F2DA, leaf = false, sizeScale = 1.2f)),
        fruit("apricot", R.string.fruit_apricot_name, R.string.fruit_apricot_desc, R.string.fruit_apricot_fact, "AY-pri-kot",
            Rarity.UNCOMMON, 7, 14, 0xFFFFB74D, ColorFamily.ORANGE,
            FruitVisual(FruitShape.ROUND, 0xFFFFB54A, 0xFFF0843A, 0xFFFFCC66, 0xFF8B4A1E, FruitPattern.FUZZ, 0x22FFFFFF, sizeScale = 0.85f)),
        fruit("avocado", R.string.fruit_avocado_name, R.string.fruit_avocado_desc, R.string.fruit_avocado_fact, "av-uh-KAH-doh",
            Rarity.RARE, 8, 18, 0xFFC5E1A5, ColorFamily.GREEN,
            FruitVisual(FruitShape.AVOCADO, 0xFF3E6B2A, 0xFF24421A, 0xFFDDE8A0, 0xFF8B5A2B, FruitPattern.SPECKLES, 0x33000000, leaf = false)),
        fruit("grapefruit", R.string.fruit_grapefruit_name, R.string.fruit_grapefruit_desc, R.string.fruit_grapefruit_fact, "GRAYP-froot",
            Rarity.RARE, 8, 16, 0xFFFF8A80, ColorFamily.PINK,
            FruitVisual(FruitShape.ROUND, 0xFFFFB86B, 0xFFF0785A, 0xFFFF7F7F, 0xFFFFF1E0, FruitPattern.DOTS, 0x22FFFFFF, leaf = false, sizeScale = 1.15f)),
        fruit("papaya", R.string.fruit_papaya_name, R.string.fruit_papaya_desc, R.string.fruit_papaya_fact, "puh-PIE-uh",
            Rarity.RARE, 9, 18, 0xFFFF8F3F, ColorFamily.ORANGE,
            FruitVisual(FruitShape.PAPAYA, 0xFF9ACD4A, 0xFFF5A623, 0xFFFF8A3D, 0xFF1B1B1B, leaf = false, sizeScale = 1.15f)),
        fruit("raspberry", R.string.fruit_raspberry_name, R.string.fruit_raspberry_desc, R.string.fruit_raspberry_fact, "RAZ-bair-ee",
            Rarity.RARE, 9, 16, 0xFFE91E63, ColorFamily.PINK,
            FruitVisual(FruitShape.DRUPE, 0xFFEC3A6E, 0xFFB0124A, 0xFFFF8FB0, 0xFFFFC1D6, FruitPattern.BUMPS, sizeScale = 0.8f)),
        fruit("blackberry", R.string.fruit_blackberry_name, R.string.fruit_blackberry_desc, R.string.fruit_blackberry_fact, "BLAK-bair-ee",
            Rarity.RARE, 10, 16, 0xFF5E2B7A, ColorFamily.PURPLE,
            FruitVisual(FruitShape.DRUPE, 0xFF3B1F4F, 0xFF1E0F2A, 0xFF8E5AA8, 0xFF9C6FB8, FruitPattern.BUMPS, sizeScale = 0.8f)),
        fruit("pomegranate", R.string.fruit_pomegranate_name, R.string.fruit_pomegranate_desc, R.string.fruit_pomegranate_fact, "POM-uh-gran-it",
            Rarity.RARE, 10, 20, 0xFFC2185B, ColorFamily.RED,
            FruitVisual(FruitShape.POMEGRANATE, 0xFFC62845, 0xFF8A1428, 0xFFFFE6C8, 0xFFE0234A, leaf = false, sizeScale = 1.05f)),
        fruit("guava", R.string.fruit_guava_name, R.string.fruit_guava_desc, R.string.fruit_guava_fact, "GWAH-vuh",
            Rarity.EPIC, 11, 20, 0xFFFF9EAE, ColorFamily.GREEN,
            FruitVisual(FruitShape.ROUND, 0xFF8BC34A, 0xFF5D8C2A, 0xFFFF9EAE, 0xFFF6E3B8, FruitPattern.SPECKLES, 0x335D8C2A)),
        fruit("lychee", R.string.fruit_lychee_name, R.string.fruit_lychee_desc, R.string.fruit_lychee_fact, "LEE-chee",
            Rarity.EPIC, 12, 20, 0xFFFFF0F0, ColorFamily.RED,
            FruitVisual(FruitShape.LYCHEE, 0xFFE0475A, 0xFFA82A3A, 0xFFFFFAF0, 0xFF5A2E1A, FruitPattern.BUMPS, sizeScale = 0.8f)),
        fruit("fig", R.string.fruit_fig_name, R.string.fruit_fig_desc, R.string.fruit_fig_fact, "FIG",
            Rarity.EPIC, 12, 20, 0xFFD15A8A, ColorFamily.PURPLE,
            FruitVisual(FruitShape.TEARDROP, 0xFF7A3A6E, 0xFF4E1F48, 0xFFFF7A8C, 0xFFF6E0A0, leaf = false, sizeScale = 0.9f)),
        fruit("passionfruit", R.string.fruit_passionfruit_name, R.string.fruit_passionfruit_desc, R.string.fruit_passionfruit_fact, "PASH-uhn froot",
            Rarity.EPIC, 13, 22, 0xFFFFC93C, ColorFamily.PURPLE,
            FruitVisual(FruitShape.ROUND, 0xFF5E2A6E, 0xFF3A164A, 0xFFFFD54F, 0xFF2B1A12, FruitPattern.SPECKLES, 0x44FFFFFF, sizeScale = 0.9f)),
        fruit("starfruit", R.string.fruit_starfruit_name, R.string.fruit_starfruit_desc, R.string.fruit_starfruit_fact, "STAR froot",
            Rarity.LEGENDARY, 14, 25, 0xFFFFF59D, ColorFamily.YELLOW,
            FruitVisual(FruitShape.STAR, 0xFFFFE04A, 0xFFC9B02A, 0xFFFFF7B0, 0xFF8B6A1E, leaf = false)),
        fruit("dragonfruit", R.string.fruit_dragonfruit_name, R.string.fruit_dragonfruit_desc, R.string.fruit_dragonfruit_fact, "DRAG-uhn froot",
            Rarity.LEGENDARY, 15, 30, 0xFFFF4FA3, ColorFamily.PINK,
            FruitVisual(FruitShape.DRAGON, 0xFFFF3D8B, 0xFFC2185B, 0xFFFFFFFF, 0xFF1B1B1B, FruitPattern.SCALES, 0xFF7CB342, leaf = false, sizeScale = 1.1f)),
    )

    private val byId: Map<String, FruitDef> = all.associateBy { it.id }
    val indexOf: Map<String, Int> = all.withIndex().associate { it.value.id to it.index }

    fun byId(id: String): FruitDef? = byId[id]
    fun require(id: String): FruitDef = byId[id] ?: all.first()

    /** Fruits unlocked for a brand new player. */
    val starterIds: Set<String> = all.filter { it.unlockLevel <= 1 }.map { it.id }.toSet()
}
