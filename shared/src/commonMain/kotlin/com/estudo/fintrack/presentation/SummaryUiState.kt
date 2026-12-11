package com.estudo.fintrack.presentation

data class SummaryUiState(
    val income:String,
    val expense: String,
    val balance: String,
    val balanceIsNegative: Boolean,)

