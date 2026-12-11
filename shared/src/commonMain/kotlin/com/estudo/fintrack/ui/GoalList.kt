package com.estudo.fintrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.estudo.fintrack.presentation.GoalItemUi

@Composable

fun GoalList (items: List<GoalItemUi>, onContribute: (Long) -> Unit, onDelete: (Long) -> Unit ,modifier: Modifier){
    LazyColumn(modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items, key = {it.id}) {
                item -> GoalRow(item,
            onContribute = { onContribute(item.id) },
            onDelete =  { onDelete(item.id)})

        }
    }
}