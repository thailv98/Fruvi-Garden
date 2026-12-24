package com.fruvi.garden.domain.catalog

import com.fruvi.garden.domain.model.MissionDef
import com.fruvi.garden.domain.model.MissionType
import kotlin.random.Random

object MissionCatalog {
    const val MISSIONS_PER_DAY = 3

    val pool: List<MissionDef> = listOf(
        MissionDef("slice_40", MissionType.SLICE_FRUITS, 40, 40, 25),
        MissionDef("slice_120", MissionType.SLICE_FRUITS, 120, 80, 50),
        MissionDef("play_3", MissionType.PLAY_GAMES, 3, 40, 25),
        MissionDef("play_6", MissionType.PLAY_GAMES, 6, 70, 45),
        MissionDef("perfect_5", MissionType.PERFECT_SLICES, 5, 50, 30),
        MissionDef("perfect_15", MissionType.PERFECT_SLICES, 15, 90, 55),
        MissionDef("smoothie_2", MissionType.MAKE_SMOOTHIES, 2, 50, 30),
        MissionDef("smoothie_4", MissionType.MAKE_SMOOTHIES, 4, 80, 50),
        MissionDef("harvest_2", MissionType.HARVEST, 2, 50, 30),
        MissionDef("harvest_5", MissionType.HARVEST, 5, 90, 55),
        MissionDef("water_3", MissionType.WATER_PLANTS, 3, 30, 20),
        MissionDef("quiz_8", MissionType.QUIZ_CORRECT, 8, 50, 30),
        MissionDef("quiz_20", MissionType.QUIZ_CORRECT, 20, 90, 55),
        MissionDef("learn_2", MissionType.LEARNING_SESSIONS, 2, 40, 25),
        MissionDef("tap_30", MissionType.TAP_POPS, 30, 40, 25),
    )

    private val byId = pool.associateBy { it.id }
    fun byId(id: String): MissionDef? = byId[id]

    /**
     * Deterministically picks the missions for a local calendar day. The same [dateKey]
     * always yields the same missions, so time-zone changes or restarts never re-roll a day.
     * No two missions of the same type are picked on one day.
     */
    fun missionsFor(dateKey: String): List<MissionDef> {
        val random = Random(dateKey.hashCode())
        val picked = mutableListOf<MissionDef>()
        val shuffled = pool.shuffled(random)
        for (m in shuffled) {
            if (picked.none { it.type == m.type }) picked += m
            if (picked.size == MISSIONS_PER_DAY) break
        }
        return picked
    }
}
