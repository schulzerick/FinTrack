package com.estudo.fintrack.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estudo.fintrack.domain.model.MonthKey
import com.estudo.fintrack.domain.model.Transaction
import com.estudo.fintrack.domain.repository.TransactionRepository
import com.estudo.fintrack.domain.usecase.CalculateMonthlySummaryUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class SummaryViewModel(
    private val repository: TransactionRepository,
    private val monthSelection: MonthSelection,
) : ViewModel() {

    val uiState: StateFlow<SummaryUiState> = combine(
        repository.observeAll(),
        monthSelection.month,
    ) { transactions, month -> buildState(transactions, month) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = buildState(emptyList(), monthSelection.month.value),
        )

    private fun buildState(transactions: List<Transaction>, month: MonthKey): SummaryUiState {

        val summary = CalculateMonthlySummaryUseCase()(transactions, month)

        return SummaryUiState(
            income = formatCents(summary.totalIncomeCents),
            expense = formatCents(summary.totalExpenseCents),
            balance = formatCents(summary.balance),
            balanceIsNegative = (summary.balance < 0)
        )
    }
}
