package com.estudo.fintrack.domain.usecase

import com.estudo.fintrack.domain.model.MonthKey
import com.estudo.fintrack.domain.model.MonthlySummary
import com.estudo.fintrack.domain.model.MovementType
import com.estudo.fintrack.domain.model.Transaction
import com.estudo.fintrack.domain.model.isIn

class CalculateMonthlySummaryUseCase {

    operator fun invoke(transactions: List<Transaction>, month: MonthKey): MonthlySummary {

        val inMonth = transactions.filter { it.isIn(month) }

        val totalIncome = inMonth.filter {it.type == MovementType.INCOME}.sumOf {it.amountCents}
        val totalExpense = inMonth.filter {it.type == MovementType.EXPENSE}.sumOf {it.amountCents}

        return MonthlySummary(totalIncome, totalExpense)
    }

}