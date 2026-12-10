package com.estudo.fintrack.domain

import com.estudo.fintrack.domain.model.CategoryExpense
import com.estudo.fintrack.domain.model.MonthKey
import com.estudo.fintrack.domain.model.MovementType
import com.estudo.fintrack.domain.model.Transaction
import com.estudo.fintrack.domain.usecase.CalculateExpensesByCategoryUseCase
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class CalculateExpensesByCategoryUseCaseTest {

    private val useCase = CalculateExpensesByCategoryUseCase()
    private val december = MonthKey(2026, 12)

    private fun expense(id: Long, cents: Long, categoryId: Long, date: LocalDate) =
        Transaction(id, cents, MovementType.EXPENSE, categoryId, date)

    @Test
    fun no_transactions_gives_an_empty_list() {
        val result = useCase(emptyList(), december)

        assertEquals(emptyList(), result)
    }

    @Test
    fun adds_up_the_expenses_of_the_same_category() {
        val transactions = listOf(
            expense(1, 3000, 1, LocalDate(2026, 12, 2)),
            expense(2, 2000, 1, LocalDate(2026, 12, 9)),
        )

        val result = useCase(transactions, december)

        assertEquals(listOf(CategoryExpense(1, 5000)), result)
    }

    @Test
    fun keeps_each_category_separate() {
        val transactions = listOf(
            expense(1, 3000, 1, LocalDate(2026, 12, 2)),
            expense(2, 1000, 2, LocalDate(2026, 12, 3)),
        )

        val result = useCase(transactions, december)

        assertEquals(2, result.size)
    }

    @Test
    fun sorts_from_the_biggest_to_the_smallest_expense() {
        val transactions = listOf(
            expense(1, 1000, 1, LocalDate(2026, 12, 2)),
            expense(2, 9000, 2, LocalDate(2026, 12, 3)),
            expense(3, 4000, 3, LocalDate(2026, 12, 4)),
        )

        val result = useCase(transactions, december)

        assertEquals(listOf(2L, 3L, 1L), result.map { it.categoryId })
    }

    @Test
    fun ignores_income() {
        val transactions = listOf(
            Transaction(1, 50000, MovementType.INCOME, 1, LocalDate(2026, 12, 1)),
            expense(2, 2000, 1, LocalDate(2026, 12, 2)),
        )

        val result = useCase(transactions, december)

        assertEquals(listOf(CategoryExpense(1, 2000)), result)
    }

    @Test
    fun ignores_expenses_of_other_months_and_years() {
        val transactions = listOf(
            expense(1, 1000, 1, LocalDate(2026, 11, 30)),
            expense(2, 1000, 1, LocalDate(2025, 12, 15)),
            expense(3, 700, 1, LocalDate(2026, 12, 15)),
        )

        val result = useCase(transactions, december)

        assertEquals(listOf(CategoryExpense(1, 700)), result)
    }
}
