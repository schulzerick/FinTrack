package com.estudo.fintrack.ui

import androidx.annotation.ArrayRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.estudo.fintrack.domain.model.BudgetLevel
import com.estudo.fintrack.presentation.BudgetItemUi
import com.estudo.fintrack.ui.budget.BudgetBar
import com.estudo.fintrack.ui.theme.warningColor
import javafx.scene.paint.Material

@Composable
fun BudgetRow(item: BudgetItemUi, onDelete: () -> Unit) {

    val color = when(item.level){
        BudgetLevel.OK -> MaterialTheme.colorScheme.primary
        BudgetLevel.WARNING -> warningColor()
        BudgetLevel.EXCEEDED -> MaterialTheme.colorScheme.error
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {

            // Línea 1: categoría a la izquierda, estado a la derecha
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(item.categoryName, style = MaterialTheme.typography.bodyLarge)
                Box(modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)){
                    Text(
                        text = item.statusLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = color
                    )
                }
            }


            Text(
                text = item.remaining ,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(top = 8.dp),
            )


            BudgetBar(
                fraction = item.barFraction ,
                color = color,
                modifier = Modifier.padding(vertical = 12.dp),
            )

            // Línea 4: el detalle a la izquierda, Borrar a la derecha
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                DeleteButton(onClick = onDelete)
            }
        }
    }


}