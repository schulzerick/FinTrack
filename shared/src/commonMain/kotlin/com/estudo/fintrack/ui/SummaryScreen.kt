package com.estudo.fintrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.estudo.fintrack.presentation.ExpenseBarUi
import com.estudo.fintrack.presentation.SummaryUiState
import com.estudo.fintrack.ui.theme.expenseColor

@Composable
fun SummaryScreen(
    monthLabel: String,
    summary: SummaryUiState,
    categoryBars: List<ExpenseBarUi>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {

        MonthSelector(monthLabel, onPreviousMonth, onNextMonth)


        Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Balance del mes")
                Text(
                    text = summary.balance,
                    style = MaterialTheme.typography.displaySmall,
                    color = if (summary.balanceIsNegative) expenseColor()
                    else MaterialTheme.colorScheme.onSurface ,
                )
            }
        }


        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ingresos")
                    Text(summary.income , style = MaterialTheme.typography.titleLarge)
                }
            }
            Card(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Gastos")
                    Text(summary.expense, style = MaterialTheme.typography.titleLarge)
                }

            }
        }

        Text(
            "Gasto por categoría",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 20.dp, bottom = 4.dp),
        )

        ExpenseBars(categoryBars, modifier = Modifier.weight(1f))
    }
}