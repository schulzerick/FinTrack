package com.estudo.fintrack.presentation

import kotlin.test.Test
import kotlin.test.assertEquals

class GoalTextsTest {

    // Meta de 3000,00 € = 300000 céntimos

    @Test
    fun detail_shows_saved_and_target_in_a_sentence() {
        assertEquals("Llevas 1800,00 € de 3000,00 €", goalDetailText(180000, 300000))
    }

    @Test
    fun remaining_says_how_much_is_missing() {
        assertEquals("Faltan 1200,00 €", goalRemainingText(180000, 300000))
    }

    @Test
    fun remaining_is_the_whole_target_when_nothing_is_saved() {
        assertEquals("Faltan 3000,00 €", goalRemainingText(0, 300000))
    }

    @Test
    fun remaining_says_conseguida_when_the_target_is_reached() {
        assertEquals("¡Conseguida!", goalRemainingText(300000, 300000))
    }

    @Test
    fun remaining_says_how_much_the_goal_was_exceeded() {
        assertEquals("Superada en 360,00 €", goalRemainingText(336000, 300000))
    }
}
