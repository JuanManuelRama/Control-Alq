package ar.controlalq.ui.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.util.Locale

class DateFormattersTest {
    @Test
    fun formatsEveryDateTypeInTheRequestedLanguage() {
        val month = YearMonth.of(2026, 1)
        val date = LocalDate.of(2026, 1, 15)

        val original = Locale.getDefault()
        val originalDisplay = Locale.getDefault(Locale.Category.DISPLAY)
        val originalFormat = Locale.getDefault(Locale.Category.FORMAT)
        try {
            Locale.setDefault(Locale.US)
            assertEquals("January 2026", DateFormatter.month(month))
            assertEquals("Jan 2026", DateFormatter.shortMonth(month))
            assertEquals("Jan", DateFormatter.monthName(Month.JANUARY))
            val usDate = DateFormatter.date(date)
            val usShortDate = DateFormatter.shortDate(date)

            Locale.setDefault(Locale.forLanguageTag("es-ES"))
            assertEquals("enero 2026", DateFormatter.month(month))
            assertEquals("ene 2026", DateFormatter.shortMonth(month))
            assertEquals("ene", DateFormatter.monthName(Month.JANUARY))
            assertNotEquals(usDate, DateFormatter.date(date))
            assertNotEquals(usShortDate, DateFormatter.shortDate(date))
        } finally {
            Locale.setDefault(original)
            Locale.setDefault(Locale.Category.DISPLAY, originalDisplay)
            Locale.setDefault(Locale.Category.FORMAT, originalFormat)
        }
    }

    @Test
    fun dateOrderFollowsTheLocaleRegion() {
        val date = LocalDate.of(2026, 1, 15)
        val original = Locale.getDefault()
        val originalDisplay = Locale.getDefault(Locale.Category.DISPLAY)
        val originalFormat = Locale.getDefault(Locale.Category.FORMAT)
        try {
            Locale.setDefault(Locale.US)
            assertEquals("1/15/26", DateFormatter.shortDate(date))

            Locale.setDefault(Locale.UK)
            assertEquals("15/01/2026", DateFormatter.shortDate(date))
        } finally {
            Locale.setDefault(original)
            Locale.setDefault(Locale.Category.DISPLAY, originalDisplay)
            Locale.setDefault(Locale.Category.FORMAT, originalFormat)
        }
    }
}
