package ar.controlalq.ui.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.util.Locale

class NumberFormattersTest {

    @Test
    fun currencySymbolUsesProvidedLocale() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("es-AR"))
            assertEquals("$", getCurrencySymbol(Locale.US))
            // Should follow the provided locale, not the default locale.
            assertEquals(java.util.Currency.getInstance(Locale.UK).getSymbol(Locale.UK), getCurrencySymbol(Locale.UK))
        } finally {
            Locale.setDefault(original)
        }
    }

    @Test
    fun toMoneyFormatsWithTwoDecimalsAndLocaleGrouping() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.US)
            assertEquals("1,234.5", BigDecimal("1234.5").toMoney())

            Locale.setDefault(Locale.forLanguageTag("es-AR"))
            assertEquals("1.234,5", BigDecimal("1234.5").toMoney())
        } finally {
            Locale.setDefault(original)
        }
    }

    @Test
    fun toMoneyTruncatesWithoutRoundingUp() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.US)
            assertEquals("1,234.56", BigDecimal("1234.5679").toMoney())

            Locale.setDefault(Locale.forLanguageTag("es-AR"))
            assertEquals("1.234,56", BigDecimal("1234.5679").toMoney())
        } finally {
            Locale.setDefault(original)
        }
    }

    @Test
    fun toPercentageTruncatesToMaxFourDecimalsAndStripsTrailingZeroes() {
        val val1 = BigDecimal("12.5000")
        val val2 = BigDecimal("12.0000")
        val val3 = BigDecimal("12.345679")

        assertEquals("12.5", val1.toPercentage(Locale.US))
        assertEquals("12", val2.toPercentage(Locale.US))
        assertEquals("12.3456", val3.toPercentage(Locale.US))

        assertEquals("12,5", val1.toPercentage(Locale.forLanguageTag("es")))
        assertEquals("12,3456", val3.toPercentage(Locale.forLanguageTag("es")))
    }

    @Test
    fun numberOutputTransformationFormatsCleanNumbersAndPreservesInvalidTextUnchanged() {
        assertEquals("1,234,567.89", formatNumberInput("1234567.89", Locale.US))

        // Invalid numbers with letters or multiple decimals are rendered as-is so nothing is hidden
        assertEquals("123a456", formatNumberInput("123a456", Locale.US))
        assertEquals("1.2.3", formatNumberInput("1.2.3", Locale.US))
    }
}
