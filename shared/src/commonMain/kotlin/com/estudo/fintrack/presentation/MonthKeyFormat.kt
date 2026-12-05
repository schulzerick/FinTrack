package com.estudo.fintrack.presentation

import com.estudo.fintrack.domain.model.MonthKey


private val monthName = listOf(
    "enero", "febrero", "marzo", "abril", "mayo", "junio",
    "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre",
    )

fun MonthKey.toLabel(): String{
    return "${monthName[month - 1]} $year"
}