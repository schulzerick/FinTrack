package com.estudo.fintrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.estudo.fintrack.presentation.TransactionItemUi



@Composable

fun TransactionList (items: List<TransactionItemUi>, modifier: Modifier,
                     onDelete: (Long) -> Unit){
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 80.dp)) {
        items(items, key = {it.id}) {
            item -> TransactionRow(item, onDelete = {onDelete(item.id)})

        }
    }
}