package com.estudo.fintrack.presentation

fun goalDetailText(savedCents: Long, targetCents: Long): String =
    "Llevas ${formatCents(savedCents)} de ${formatCents(targetCents)}"

fun goalRemainingText(savedCents: Long, targetCents: Long): String =
    when {
        savedCents > targetCents -> "Superada en ${formatCents(savedCents - targetCents)}"
        savedCents == targetCents -> "¡Conseguida!"
        else -> "Faltan ${formatCents(targetCents - savedCents)}"
    }
