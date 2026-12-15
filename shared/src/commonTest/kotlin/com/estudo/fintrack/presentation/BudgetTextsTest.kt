package com.estudo.fintrack.presentation

import kotlin.test.Test
import kotlin.test.assertEquals

class BudgetTextsTest {

    // Límite de 100,00 € = 10000 céntimos en todos los tests

    @Test
    fun status_is_bien_below_80_percent() {
        assertEquals("Bien", budgetStatusLabel(7999, 10000))
    }

    @Test
    fun status_is_cerca_from_80_percent() {
        assertEquals("Cerca", budgetStatusLabel(8000, 10000))
        assertEquals("Cerca", budgetStatusLabel(9999, 10000))
    }

    @Test
    fun status_is_agotado_at_exactly_the_limit() {
        assertEquals("Agotado", budgetStatusLabel(10000, 10000))
    }

    @Test
    fun status_is_superado_above_the_limit() {
        assertEquals("Superado", budgetStatusLabel(10001, 10000))
    }

    @Test
    fun remaining_says_how_much_is_left() {
        assertEquals("Quedan 50,00 €", budgetRemainingText(5000, 10000))
    }

    @Test
    fun remaining_is_zero_when_the_budget_is_used_up() {
        assertEquals("Quedan 0,00 €", budgetRemainingText(10000, 10000))
    }

    @Test
    fun remaining_says_how_much_you_went_over() {
        assertEquals("Te has pasado 20,00 €", budgetRemainingText(10000, 8000))
    }

    @Test
    fun detail_shows_spent_and_limit_in_a_sentence() {
        assertEquals("50,00 € gastados de 100,00 €", budgetDetailText(5000, 10000))
    }

    @Test
    fun bar_is_empty_when_nothing_is_spent() {
        assertEquals(0f, budgetBarFraction(0, 10000))
    }

    @Test
    fun bar_reaches_the_limit_mark_at_80_percent_of_its_width() {
        assertEquals(BUDGET_LIMIT_MARK, budgetBarFraction(10000, 10000))
    }

    @Test
    fun bar_never_goes_beyond_its_full_width() {
        assertEquals(1f, budgetBarFraction(50000, 10000))
    }
}
