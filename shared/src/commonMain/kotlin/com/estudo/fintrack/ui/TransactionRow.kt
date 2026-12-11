package com.estudo.fintrack.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.estudo.fintrack.presentation.TransactionItemUi
import com.estudo.fintrack.ui.theme.categoryColor
import com.estudo.fintrack.ui.theme.incomeColor


@Composable
fun TransactionRow(item: TransactionItemUi, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Círculo con la inicial
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(categoryColor(item.title).copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Text( item.title.take(1), color = categoryColor(item.title))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = if(item.note.isBlank()) item.date
                    else "${item.date} · ${item.note}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = item.amount,
                style = MaterialTheme.typography.titleMedium,
                color = if(item.isExpense) MaterialTheme.colorScheme.onSurface
                else incomeColor(),
            )

            DeleteButton(onClick = onDelete)
        }
    }
}