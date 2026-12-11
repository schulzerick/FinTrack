package com.estudo.fintrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.estudo.fintrack.presentation.ExpenseBarUi
import com.estudo.fintrack.ui.theme.categoryColor

@Composable
fun ExpenseBars(items: List<ExpenseBarUi>, modifier: Modifier){
    if(items.isEmpty()){
        Text("Sin gastos este mes")
    }else{
        LazyColumn(modifier = modifier){
            items(items){item ->
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ){
                        Text(item.categoryName)
                        Text(item.amount)
                    }

                    ProgressBar(
                        progress = item.fraction,
                        modifier = Modifier.fillMaxWidth()
                            .padding(top = 4.dp),
                        color = categoryColor(item.categoryName)
                    )

                }

            }
        }
    }
}