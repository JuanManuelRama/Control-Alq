package ar.controlalq.message

import android.content.Context
import ar.controlalq.R
import ar.controlalq.model.Bill
import ar.controlalq.ui.util.DateFormatter
import ar.controlalq.ui.util.toMoneyWithCurrency
import java.time.LocalDate

/** Plain text shared by any message sender; presentation changes belong here. */
object BillMessageFormatter {
    fun format(
        context: Context,
        bill: Bill,
    ): String = buildString {
        appendLine(context.getString(R.string.msg_hello_tenant, bill.contract.tenant.name))
        appendLine()
        appendLine(context.getString(R.string.msg_bill_for_month, DateFormatter.monthName(bill.month.month)))
        appendLine()
        appendLine("- "
                + context.getString(R.string.msg_rent_item)
                + ": "
                + bill.rent.toMoneyWithCurrency()
        )
        bill.items.forEach {
            appendLine("- ${it.description}: ${it.amount!!.toMoneyWithCurrency()}")
        }
        appendLine(context.getString(R.string.msg_total_item, bill.total.toMoneyWithCurrency()))
        appendLine()
        appendLine(context.getString(R.string.msg_goodby_tenant, DateFormatter.day(LocalDate.now())))

    }
}
