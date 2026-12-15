package com.estudo.fintrack.presentation

/** La barra mide hasta el 125 % del límite; la marca del límite queda al 80 % del ancho. */
const val BUDGET_LIMIT_MARK = 0.8f

fun budgetStatusLabel(spentCents: Long, limitCents: Long): String =
    when {
        spentCents > limitCents -> "Superado"
        spentCents == limitCents -> "Agotado"
        spentCents * 100 >= limitCents * 80 -> "Cerca"
        else -> "Bien"
    }

fun budgetRemainingText(spentCents: Long, limitCents: Long): String =
    if (spentCents <= limitCents) {
        "Quedan ${formatCents(limitCents - spentCents)}"
    } else {
        "Te has pasado ${formatCents(spentCents - limitCents)}"
    }

fun budgetDetailText(spentCents: Long, limitCents: Long): String =
    "${formatCents(spentCents)} gastados de ${formatCents(limitCents)}"

/** Parte de la barra que se rellena: 0 a 1, donde 1 equivale al 125 % del límite. */
fun budgetBarFraction(spentCents: Long, limitCents: Long): Float {
    if (limitCents <= 0) return 1f
    return (spentCents.toFloat() / (limitCents * 1.25f)).coerceIn(0f, 1f)
}
