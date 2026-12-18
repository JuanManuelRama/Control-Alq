package ar.controlalq.message

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import ar.controlalq.R
import ar.controlalq.model.Address
import ar.controlalq.model.Bill
import ar.controlalq.model.BillItem
import ar.controlalq.model.Contract
import ar.controlalq.model.Owner
import ar.controlalq.model.Property
import ar.controlalq.model.Tenant
import ar.controlalq.ui.util.DateFormatter
import ar.controlalq.ui.util.toMoneyWithCurrency
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

class BillMessageFormatterTest {
    private val context: Context =
        InstrumentationRegistry.getInstrumentation().targetContext

    private val month = YearMonth.of(2026, 9)
    private val contract = Contract(
        Property(Address("Street", "12", "A"), Owner("Owner", 1), 1),
        Tenant("Ada", "6502530000"), BigDecimal("1000"), month, month,
        emptyList(), emptyList(), 1
    )
    private val bill = Bill(1, contract, month, BigDecimal("1000"), listOf(
        BillItem("Water", BigDecimal("25.50")),
        BillItem("Refund", BigDecimal("-10.25"), true)
    ), 0)

    @Test fun includesTenantMonthItemsAndExactTotal() {
        val expected = buildString {
            appendLine(context.getString(R.string.msg_hello_tenant, "Ada"))
            appendLine()
            appendLine(context.getString(R.string.msg_bill_for_month, DateFormatter.monthName(month.month)))
            appendLine()
            appendLine("- " + context.getString(R.string.msg_rent_item) + BigDecimal("1000").toMoneyWithCurrency())
            bill.items.forEach {
                appendLine("- ${it.description}: ${it.amount!!.toMoneyWithCurrency()}")
            }
            appendLine(context.getString(R.string.msg_total_item, bill.total.toMoneyWithCurrency()))
            appendLine()
            appendLine(context.getString(R.string.msg_goodby_tenant, LocalDate.now().dayOfWeek))
        }
        assertEquals(expected, BillMessageFormatter.format(context, bill))
    }

    @Test fun paidBillUsesTheSameBillSummary() {
        assertEquals(
            BillMessageFormatter.format(context, bill),
            BillMessageFormatter.format(context, bill.copy(paidAt = LocalDate.of(2026, 9, 10)))
        )
    }

    @Test(expected = NullPointerException::class)
    fun incompleteBillCannotBeFormattedAsComplete() {
        BillMessageFormatter.format(context, bill.copy(items = listOf(BillItem("Water", null))))
    }
}
