package com.estudo.fintrack.ui.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.estudo.fintrack.presentation.BUDGET_LIMIT_MARK
import com.estudo.fintrack.ui.ProgressBar


@Composable
fun BudgetBar(
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth().height(16.dp)) {

        ProgressBar(
            progress =  fraction ,
            color = color ,
            modifier = Modifier.align(Alignment.Center),
        )

        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(BUDGET_LIMIT_MARK)
                .wrapContentWidth(Alignment.End)
                .width(2.dp)
                .height(16.dp)
                .background(MaterialTheme.colorScheme.secondary),
        )
    }
}