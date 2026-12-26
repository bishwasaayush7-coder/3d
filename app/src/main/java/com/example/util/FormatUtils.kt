package com.example.util

import java.text.NumberFormat
import java.util.Locale

fun formatNpr(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    return "रू ${formatter.format(amount)}"
}

fun sanitizeTableNumber(raw: String): String {
    val trimmed = raw.trim().uppercase(Locale.US)
    if (trimmed.isEmpty()) return "01"
    return if (trimmed.length == 1 && trimmed[0].isDigit()) "0$trimmed" else trimmed
}

fun buildTableMenuUrl(baseUrl: String, tableNumber: String): String {
    val cleanBase = baseUrl.trim().trimEnd('/').ifEmpty { "hamrocafe://menu" }
    val table = sanitizeTableNumber(tableNumber)
    return if (cleanBase.contains("?")) {
        "$cleanBase&table=$table"
    } else {
        "$cleanBase?table=$table"
    }
}
