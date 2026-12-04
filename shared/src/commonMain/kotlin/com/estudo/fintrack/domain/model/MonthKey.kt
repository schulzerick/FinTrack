package com.estudo.fintrack.domain.model

data class MonthKey(val year: Int, val month: Int) {

    fun next(): MonthKey {
        return if (month == 12) MonthKey(year + 1, 1)
        else MonthKey(year, month + 1)
    }

    fun previous(): MonthKey {
        return if (month == 1) MonthKey(year - 1, 12)
        else MonthKey(year, month - 1)
    }
}

fun Transaction.isIn(month: MonthKey): Boolean {
    return date.year == month.year && date.monthNumber == month.month
}