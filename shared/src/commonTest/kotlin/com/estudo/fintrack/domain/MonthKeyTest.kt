package com.estudo.fintrack.domain

import com.estudo.fintrack.domain.model.MonthKey
import com.estudo.fintrack.domain.model.MovementType
import com.estudo.fintrack.domain.model.Transaction
import com.estudo.fintrack.domain.model.isIn
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MonthKeyTest {

    private fun transactionOn(date: LocalDate) =
        Transaction(1, 1000, MovementType.EXPENSE, 1, date)

    @Test
    fun next_of_november_is_december_of_the_same_year() {
        val result = MonthKey(2026, 11).next()

        assertEquals(MonthKey(2026, 12), result)
    }

    @Test
    fun next_of_december_is_january_of_next_year() {
        val result = MonthKey(2026, 12).next()

        assertEquals(MonthKey(2027, 1), result)
    }

    @Test
    fun previous_of_november_is_october_of_the_same_year() {
        val result = MonthKey(2026, 11).previous()

        assertEquals(MonthKey(2026, 10), result)
    }

    @Test
    fun previous_of_january_is_december_of_previous_year() {
        val result = MonthKey(2026, 1).previous()

        assertEquals(MonthKey(2025, 12), result)
    }

    @Test
    fun transaction_of_the_same_month_is_in() {
        val transaction = transactionOn(LocalDate(2026, 11, 15))

        assertTrue(transaction.isIn(MonthKey(2026, 11)) )
    }

    @Test
    fun transaction_of_another_month_is_not_in() {
        val transaction = transactionOn(LocalDate(2026, 10, 15))

        assertFalse(transaction.isIn(MonthKey(2026, 11)) )
    }

    @Test
    fun transaction_of_the_same_month_but_another_year_is_not_in() {
        val transaction = transactionOn(LocalDate(2025, 11, 15))

        assertFalse(transaction.isIn(MonthKey(2026, 11)) )
    }
}