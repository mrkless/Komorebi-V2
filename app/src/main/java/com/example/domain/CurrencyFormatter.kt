package com.example.domain

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object CurrencyFormatter {
  private val phLocale = Locale("en", "PH")

  fun formatPeso(centavos: Long, includeSign: Boolean = false): String {
    val absValue = abs(centavos) / 100.0
    val formatter =
      NumberFormat.getNumberInstance(phLocale).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
      }
    val formatted = "₱${formatter.format(absValue)}"
    return when {
      centavos < 0 -> "-$formatted"
      includeSign && centavos > 0 -> "+$formatted"
      else -> formatted
    }
  }

  fun formatPesoCompact(centavos: Long): String {
    val pesos = abs(centavos) / 100.0
    val prefix = if (centavos < 0) "-₱" else "₱"
    return when {
      pesos >= 1_000_000 -> String.format(phLocale, "%s%.1fM", prefix, pesos / 1_000_000.0)
      pesos >= 1_000 -> String.format(phLocale, "%s%.1fk", prefix, pesos / 1_000.0)
      else -> String.format(phLocale, "%s%.0f", prefix, pesos)
    }
  }

  fun parsePesoToCentavos(raw: String): Long? {
    val cleaned = raw.replace("₱", "").replace(",", "").trim()
    if (cleaned.isEmpty()) return null
    val value = cleaned.toDoubleOrNull() ?: return null
    if (value < 0) return null
    return (value * 100.0).roundToLong()
  }

  fun formatCentavosToInput(centavos: Long): String {
    val pesos = centavos / 100.0
    return if (centavos % 100L == 0L) {
      (centavos / 100L).toString()
    } else {
      String.format(Locale.US, "%.2f", pesos)
    }
  }
}
