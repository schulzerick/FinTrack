package com.estudo.fintrack.domain

import com.estudo.fintrack.domain.model.MonthKey
import com.estudo.fintrack.domain.model.MovementType
import com.estudo.fintrack.domain.model.Transaction
import com.estudo.fintrack.domain.usecase.CalculateMonthlySummaryUseCase
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals


class CalculateMonthlySummaryUseCaseTest {

    @Test
    fun calculates_income_expense_and_balance() {
        // Arrange: preparar los datos
        val transactions = listOf(
            Transaction(1, 21500, MovementType.INCOME, 1, LocalDate(2026, 9, 24)),
            Transaction(2, 4830, MovementType.EXPENSE, 2, LocalDate(2026, 9, 24)),
            Transaction(3, 6200, MovementType.EXPENSE, 3, LocalDate(2026, 9, 24)),
        )

        val useCase = CalculateMonthlySummaryUseCase()
        val summary = useCase(transactions, MonthKey(2026, 9))

        assertEquals(21500 ,summary.totalIncomeCents)
        assertEquals(11030,summary.totalExpenseCents)
        assertEquals(10470, summary.balance)
    }

    @Test
    fun ignores_transactions_of_other_months() {
        val transactions = listOf(
            Transaction(1, 10000, MovementType.INCOME, 1, LocalDate(2026, 9, 10)),
            Transaction(2, 2500, MovementType.EXPENSE, 1, LocalDate(2026, 10, 5)),
        )

        val summary = CalculateMonthlySummaryUseCase()(transactions, MonthKey(2026, 9))

        // El gasto de octubre NO cuenta para septiembre
        assertEquals(10000, summary.totalIncomeCents)
        assertEquals(0, summary.totalExpenseCents)
        assertEquals(10000, summary.balance)
    }

    @Test
    fun ignores_transactions_of_the_same_month_in_another_year() {
        val transactions = listOf(
            Transaction(1, 2000, MovementType.EXPENSE, 1, LocalDate(2025, 9, 10)),
            Transaction(2, 1000, MovementType.EXPENSE, 1, LocalDate(2026, 9, 10)),
        )

        val summary = CalculateMonthlySummaryUseCase()(transactions, MonthKey(2026, 9))

        assertEquals(0, summary.totalIncomeCents)
        assertEquals(1000, summary.totalExpenseCents)
        assertEquals(-1000, summary.balance)
    }

    @Test
    fun month_without_transactions_gives_zeros() {
        val transactions = listOf(
            Transaction(1, 1000, MovementType.INCOME, 1, LocalDate(2026, 9, 10)),
        )
        
        val summary = CalculateMonthlySummaryUseCase()(transactions, MonthKey(2026, 10))

        assertEquals(0, summary.totalIncomeCents)
        assertEquals(0, summary.totalExpenseCents)
        assertEquals(0, summary.balance)
    }






}