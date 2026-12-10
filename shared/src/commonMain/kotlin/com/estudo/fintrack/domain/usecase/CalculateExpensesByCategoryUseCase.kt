package com.estudo.fintrack.domain.usecase

import com.estudo.fintrack.domain.model.CategoryExpense
import com.estudo.fintrack.domain.model.MonthKey
import com.estudo.fintrack.domain.model.MovementType
import com.estudo.fintrack.domain.model.Transaction
import com.estudo.fintrack.domain.model.isIn

class CalculateExpensesByCategoryUseCase {

    operator fun invoke(transactions: List<Transaction>, month: MonthKey): List<CategoryExpense> {
        return transactions
            .filter { it.type == MovementType.EXPENSE && it.isIn(month) }
            .groupBy { it.categoryId }
            .map { (categoryId, list) -> CategoryExpense(categoryId, list.sumOf { it.amountCents }) }
            .sortedByDescending { it.totalCents }
    }
}
