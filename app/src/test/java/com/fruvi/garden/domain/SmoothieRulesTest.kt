package com.fruvi.garden.domain

import com.fruvi.garden.data.repository.BlendError
import com.fruvi.garden.data.repository.SmoothieRules
import com.fruvi.garden.domain.catalog.RecipeCatalog
import com.fruvi.garden.feature.smoothie.IngredientSelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmoothieRulesTest {
    private val all = com.fruvi.garden.domain.catalog.FruitCatalog.all.map { it.id }.toSet()

    @Test fun `validation enforces two to five unique unlocked fruits`() {
        assertEquals(BlendError.TOO_FEW, SmoothieRules.validate(listOf("apple"), all))
        assertEquals(BlendError.TOO_MANY, SmoothieRules.validate(all.take(6), all))
        assertEquals(BlendError.DUPLICATE, SmoothieRules.validate(listOf("apple", "apple"), all))
        assertEquals(BlendError.UNKNOWN_FRUIT, SmoothieRules.validate(listOf("apple", "unicorn"), all))
        assertEquals(BlendError.LOCKED_FRUIT, SmoothieRules.validate(listOf("apple", "mango"), setOf("apple")))
        assertNull(SmoothieRules.validate(listOf("apple", "banana"), all))
    }

    @Test fun `every recipe is valid and matches regardless of order`() {
        RecipeCatalog.all.forEach { r ->
            assertNull(r.id, SmoothieRules.validate(r.ingredients.toList(), all))
            assertEquals(r, RecipeCatalog.match(r.ingredients.toList().reversed()))
        }
    }

    @Test fun `selection toggles and respects limits`() {
        var sel = emptyList<String>()
        listOf("apple", "banana", "orange", "lemon", "strawberry").forEach {
            sel = (IngredientSelection.toggle(sel, it, all) as IngredientSelection.Change.Updated).selection
        }
        assertEquals(IngredientSelection.Change.Full, IngredientSelection.toggle(sel, "kiwi", all))
        val removed = IngredientSelection.toggle(sel, "apple", all) as IngredientSelection.Change.Updated
        assertEquals(4, removed.selection.size)
        assertEquals(IngredientSelection.Change.Locked, IngredientSelection.toggle(emptyList(), "mango", setOf("apple")))
    }

    @Test fun `preview finds a recipe only for valid sizes`() {
        val r = RecipeCatalog.all.first()
        assertNotNull(IngredientSelection.preview(r.ingredients.toList()))
        assertNull(IngredientSelection.preview(listOf(r.ingredients.first())))
    }

    @Test fun `route argument parsing drops unknown and duplicate ids`() {
        assertEquals(listOf("apple", "kiwi"), IngredientSelection.parse("apple,kiwi,apple,nope,"))
        assertTrue(IngredientSelection.parse(null).isEmpty())
    }
}
