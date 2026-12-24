package com.fruvi.garden.domain.catalog

import com.fruvi.garden.R
import com.fruvi.garden.domain.model.DecorationDef
import com.fruvi.garden.domain.model.DecorationKind

object DecorationCatalog {
    val all: List<DecorationDef> = listOf(
        DecorationDef("fence", R.string.decor_fence, 120, DecorationKind.FENCE),
        DecorationDef("flowers", R.string.decor_flowers, 90, DecorationKind.FLOWERS),
        DecorationDef("mushroom", R.string.decor_mushroom, 200, DecorationKind.MUSHROOM),
        DecorationDef("pond", R.string.decor_pond, 260, DecorationKind.POND),
        DecorationDef("scarecrow", R.string.decor_scarecrow, 180, DecorationKind.SCARECROW),
        DecorationDef("birdhouse", R.string.decor_birdhouse, 150, DecorationKind.BIRDHOUSE),
        DecorationDef("lantern", R.string.decor_lantern, 220, DecorationKind.LANTERN),
        DecorationDef("bench", R.string.decor_bench, 140, DecorationKind.BENCH),
        DecorationDef("rocks", R.string.decor_rocks, 100, DecorationKind.ROCKS),
        DecorationDef("windmill", R.string.decor_windmill, 320, DecorationKind.WINDMILL),
    )

    fun byId(id: String): DecorationDef? = all.firstOrNull { it.id == id }
}
