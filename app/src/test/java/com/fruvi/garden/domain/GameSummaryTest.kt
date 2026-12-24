package com.fruvi.garden.domain

import com.fruvi.garden.domain.model.GameMode
import com.fruvi.garden.feature.gameplay.GameSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GameSummaryTest {
    @Test fun `round trips through route encoding`() {
        val s = GameSummary(
            GameMode.CHALLENGE, 1234, 50, 7, 6, 44, 90, 120, true, 3, 4, 12, true, true,
            listOf("kiwi", "mango"), listOf("apple" to 10, "dragonfruit" to 2),
        )
        assertEquals(s, GameSummary.decode(s.encode()))
    }

    @Test fun `malformed input decodes to null`() {
        assertNull(GameSummary.decode(null))
        assertNull(GameSummary.decode("garbage"))
        assertNull(GameSummary.decode("m=NOT_A_MODE"))
    }
}
