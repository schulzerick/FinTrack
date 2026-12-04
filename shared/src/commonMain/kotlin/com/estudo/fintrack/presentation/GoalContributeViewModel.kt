package com.estudo.fintrack.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estudo.fintrack.domain.repository.SavingsGoalRepository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GoalContributeViewModel(
    private val repository: SavingsGoalRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ContributeState())
    val state = _state.asStateFlow()

    fun onAmountChange(text: String) {
        _state.update { it.copy(amountText = text, error = null )}
    }

    fun save(goalId: Long, onSuccess: () -> Unit) {

        val cents = parseCents(_state.value.amountText)
        if(cents == null){
             _state.update { it.copy(error = "Introduce un importe valido") }
            return
        }

        viewModelScope.launch {
            val goal = repository.observeAll().first().find { it.id == goalId } ?: return@launch
            repository.updateSaved(goalId, goal.savedCents + cents)
            _state.update { ContributeState() }
            onSuccess()
        }
    }
}