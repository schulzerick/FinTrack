package com.estudo.fintrack.presentation

import com.estudo.fintrack.domain.model.MonthKey
import kotlin.test.Test
import kotlin.test.assertEquals

class MonthKeyFormatTest {

    @Test
    fun january_is_the_first_name_of_the_list() {
        assertEquals("enero 2026", MonthKey(2026, 1).toLabel())
    }

    @Test
    fun november_uses_position_ten_of_the_list() {
        assertEquals("noviembre 2026", MonthKey(2026, 11).toLabel())
    }

    @Test
    fun december_is_the_last_name_of_the_list() {
        assertEquals("diciembre 2026", MonthKey(2026, 12).toLabel())
    }

    @Test
    fun label_uses_the_year_of_the_month_key() {
        assertEquals("marzo 2027", MonthKey(2027, 3).toLabel())
    }

    @Test
    fun label_follows_month_navigation_across_years() {
        assertEquals("enero 2027", MonthKey(2026, 12).next().toLabel())
    }
}
