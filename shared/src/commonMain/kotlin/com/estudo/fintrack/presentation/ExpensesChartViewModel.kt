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

        // La barra mide el peso de cada categoría sobre el gasto total del mes
        val total = expenses.sumOf { it.totalCents }

        val bars = expenses.map { expense ->
            val share = expense.totalCents.toFloat() / total
            ExpenseBarUi(
                categoryName = categories.find { it.id == expense.categoryId }?.name ?: "Sin categoría",
                amount = formatCents(expense.totalCents),
                fraction = share,
                percent = "${(share * 100).toInt()} %",
            )
        }

        ExpensesChartUiState(bars)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExpensesChartUiState(emptyList()),
    )
}
