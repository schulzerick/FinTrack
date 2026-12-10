package com.estudo.fintrack.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estudo.fintrack.domain.repository.CategoryRepository
import com.estudo.fintrack.domain.repository.TransactionRepository
import com.estudo.fintrack.domain.usecase.CalculateExpensesByCategoryUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ExpensesChartViewModel(
    transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    monthSelection: MonthSelection,
) : ViewModel() {

    private val calculateExpenses = CalculateExpensesByCategoryUseCase()

    val uiState: StateFlow<ExpensesChartUiState> = combine(
        transactionRepository.observeAll(),
        categoryRepository.observeAll(),
        monthSelection.month,
    ) { transactions, categories, month ->

        val expenses = calculateExpenses(transactions, month)

        // La lista viene ordenada de mayor a menor: la primera es la más grande
        val biggest = expenses.firstOrNull()?.totalCents ?: 0

        val bars = expenses.map { expense ->
            ExpenseBarUi(
                categoryName = categories.find { it.id == expense.categoryId }?.name ?: "Sin categoría",
                amount = formatCents(expense.totalCents),
                fraction = expense.totalCents.toFloat() / biggest,
            )
        }

        ExpensesChartUiState(bars)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExpensesChartUiState(emptyList()),
    )
}
