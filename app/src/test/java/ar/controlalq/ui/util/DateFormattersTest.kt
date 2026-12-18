package ar.controlalq.ui.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

class DateFormattersTest {
    private val locale = Locale.getDefault()

    @Test
    fun formatsEveryDateTypeUsingTheDeviceLocale() {
        val month = YearMonth.of(2026, 1)
        val date = LocalDate.of(2026, 1, 15)

        assertEquals(
            "${Month.JANUARY.getDisplayName(TextStyle.FULL, locale)} 2026",
            DateFormatter.month(month)
        )
        assertEquals(
            "${Month.JANUARY.getDisplayName(TextStyle.SHORT, locale)} 2026",
            DateFormatter.shortMonth(month)
        )
        assertEquals(
            Month.JANUARY.getDisplayName(TextStyle.SHORT, locale),
            DateFormatter.monthName(Month.JANUARY)
        )

        val mediumDate = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale).format(date)
        val shortDate = DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).withLocale(locale).format(date)
        assertEquals(mediumDate, DateFormatter.date(date))
        assertEquals(shortDate, DateFormatter.shortDate(date))
        assertNotEquals(mediumDate, shortDate)
    }
}
