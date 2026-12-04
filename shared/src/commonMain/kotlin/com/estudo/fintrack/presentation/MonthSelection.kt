package com.estudo.fintrack.presentation

import com.estudo.fintrack.domain.model.MonthKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class MonthSelection {

    private val _month = MutableStateFlow(currentMonth())
    val month: StateFlow<MonthKey> = _month.asStateFlow()

    fun next() {
        _month.update { it.next() }
    }

    fun previous() {
        _month.update { it.previous() }
    }

    private fun currentMonth(): MonthKey {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        return MonthKey(today.year, today.monthNumber)
    }
}