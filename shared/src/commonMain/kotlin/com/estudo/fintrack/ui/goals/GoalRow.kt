package com.estudo.fintrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.estudo.fintrack.presentation.GoalItemUi
import com.estudo.fintrack.ui.theme.incomeColor

@Composable
fun GoalRow(item: GoalItemUi, onContribute: () -> Unit, onDelete: () -> Unit) {

    val color = if(item.complete){
        incomeColor()
    }else{
        MaterialTheme.colorScheme.primary
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(item.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        item.detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text("${item.percent} %",
                    style = MaterialTheme.typography.headlineSmall,
                    color = color)
            }

            ProgressBar(
                progress = item.progress,
                modifier = Modifier.padding(top = 8.dp),
                color = color,
            )

            Text(
                text = item.remaining,
                style = MaterialTheme.typography.bodySmall,
                color = if (item.complete) color else
                    MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )

            Row (modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End){
                FilledTonalButton(onClick = onContribute) {
                    Text("Aportar")
                }
                DeleteButton (onDelete)
            }
        }
    }

}