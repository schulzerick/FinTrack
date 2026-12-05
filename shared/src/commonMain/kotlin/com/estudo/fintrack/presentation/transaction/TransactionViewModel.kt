package com.estudo.fintrack.presentation


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estudo.fintrack.domain.model.isIn
import com.estudo.fintrack.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TransactionViewModel(private val repository: TransactionRepository,
                           private val monthSelection: MonthSelection): ViewModel() {

    val uiState: StateFlow<TransactionUiState> = combine(
        repository.observeAll(),
        monthSelection.month
    )
    { transactions, month  -> TransactionUiState(transactions
        .filter { it.isIn(month) }
        .map { it.toItemUi() }) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TransactionUiState(emptyList()),
        )

    fun delete(id: Long){
        viewModelScope.launch { repository.delete(id)}
    }

}