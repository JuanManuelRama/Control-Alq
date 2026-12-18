package ar.controlalq.ui.util

import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.insert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/**
 * Returns the currency symbol for the user's device region/country (e.g. "$", "?", "?").
 */
fun getCurrencySymbol(locale: Locale = Locale.getDefault()): String =
    try {
        Currency.getInstance(locale).getSymbol(locale)
    } catch (_: Exception) {
        "$"
    }

/**
 * Formats a [BigDecimal] as money with 2 decimal places, locale-aware separators, and currency symbol
 * (e.g. "$1,234.50" / "$1.234,50" / "?1.234,50").
 * Truncates extra decimals beyond 2 places without rounding up.
 */
fun BigDecimal.toMoney(): String {
    val truncated = setScale(2, RoundingMode.DOWN).stripTrailingZeros()
    val formatter = NumberFormat.getNumberInstance().apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
        isGroupingUsed = true
    }
    return formatter.format(truncated)
}

fun BigDecimal.toMoneyWithCurrency(): String =
    "$" + toMoney()

/**
 * Formats a [BigDecimal] as a percentage value, truncating to max 4 decimal places (without rounding up),
 * stripping trailing zeroes, and using locale-aware separators (e.g. "12.5" / "12,5").
 */
fun BigDecimal.toPercentage(locale: Locale = Locale.getDefault()): String {
    val truncated = setScale(4, RoundingMode.DOWN).stripTrailingZeros()
    val formatter = NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 4
        isGroupingUsed = true
    }
    return formatter.format(truncated)
}

/**
 * Formats raw numeric input (e.g. "1234.56" / "1234,56") with locale grouping separators.
 * Invalid input is returned unchanged so nothing is hidden from the user.
 */
internal fun formatNumberInput(raw: String, locale: Locale = Locale.getDefault()): String {
    if (raw.isEmpty()) return raw

    val symbols = DecimalFormatSymbols.getInstance(locale)
    val groupingSep = symbols.groupingSeparator
    val decimalSep = symbols.decimalSeparator

    val decimalCount = raw.count { it == '.' || it == ',' }
    val hasInvalidChars = raw.any { !it.isDigit() && it != '.' && it != ',' && it != '-' }
    val invalidMinus = raw.count { it == '-' } > 1 || raw.indexOf('-') > 0
    if (hasInvalidChars || decimalCount > 1 || invalidMinus) return raw

    val isNegative = raw.startsWith("-")
    val cleanRaw = if (isNegative) raw.substring(1) else raw
    val decimalIndex = cleanRaw.indexOfFirst { it == '.' || it == ',' }
    val intPart = if (decimalIndex == -1) cleanRaw else cleanRaw.substring(0, decimalIndex)
    val fracPart = if (decimalIndex == -1) null else cleanRaw.substring(decimalIndex + 1)

    val formattedInt = buildString {
        intPart.forEachIndexed { index, digit ->
            val remainder = intPart.length - index
            if (index > 0 && remainder % 3 == 0) append(groupingSep)
            append(digit)
        }
    }
    return buildString {
        if (isNegative) append('-')
        append(formattedInt)
        if (decimalIndex != -1) {
            append(decimalSep)
            fracPart?.let { append(it) }
        }
    }
}

/** Formats numeric input for display while leaving the underlying text value raw. */
class NumberOutputTransformation(
    private val locale: Locale = Locale.getDefault()
) : OutputTransformation {

    override fun TextFieldBuffer.transformOutput() {
        val raw = asCharSequence().toString()
        if (raw.isEmpty()) return

        val symbols = DecimalFormatSymbols.getInstance(locale)
        val groupingSep = symbols.groupingSeparator
        val decimalSep = symbols.decimalSeparator

        // Preserve invalid input as-is
        val decimalCount = raw.count { it == '.' || it == ',' }
        val hasInvalidChars = raw.any { !it.isDigit() && it != '.' && it != ',' && it != '-' }
        val invalidMinus = raw.count { it == '-' } > 1 || raw.indexOf('-') > 0
        if (hasInvalidChars || decimalCount > 1 || invalidMinus) return

        val isNegative = raw.startsWith("-")
        val intStart = if (isNegative) 1 else 0

        val decimalIndex = raw.indexOfFirst { it == '.' || it == ',' }
        val intEnd = if (decimalIndex == -1) raw.length else decimalIndex

        // Normalize the decimal separator (edit in place to preserve cursor mapping).
        if (decimalIndex != -1 && raw[decimalIndex] != decimalSep) {
            replace(decimalIndex, decimalIndex + 1, decimalSep.toString())
        }

        // Insert grouping separators from right to left.
        for (index in intEnd - 3 downTo intStart + 1 step 3) {
            insert(index, groupingSep.toString())
        }
    }
}

@Composable
fun rememberNumberOutputTransformation(
    locale: Locale = Locale.getDefault()
): OutputTransformation {
    return remember(locale) {
        NumberOutputTransformation(locale)
    }
}
