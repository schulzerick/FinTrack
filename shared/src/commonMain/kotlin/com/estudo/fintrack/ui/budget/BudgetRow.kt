package com.estudo.fintrack.ui

import androidx.annotation.ArrayRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding

import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.estudo.fintrack.domain.model.BudgetLevel
import com.estudo.fintrack.presentation.BudgetItemUi
import com.estudo.fintrack.ui.theme.warningColor

@Composable
fun BudgetRow(item: BudgetItemUi, onDelete: () -> Unit) {

    val color = when(item.level){
        BudgetLevel.OK -> MaterialTheme.colorScheme.primary
        BudgetLevel.WARNING -> warningColor()
        BudgetLevel.EXCEEDED -> MaterialTheme.colorScheme.error
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(item.categoryName, style = MaterialTheme.typography.bodyLarge)
                Text("${item.spent} / ${item.limit}", color = color)
            }

            LinearProgressIndicator(
                progress = { item.progress },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                color = color,
            )

            Row(Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDelete) {
                    Text("Borrar")
                }

            }
        }
    }



}