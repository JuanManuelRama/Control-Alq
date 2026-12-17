package ar.controlalq.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth
import java.time.temporal.ChronoUnit

data class Contract(
    val property: Property,
    val tenant: Tenant,
    val rent: BigDecimal,
    val startingMonth: YearMonth,
    val finishingMonth: YearMonth,
    val adjustments: List<Adjustment>,
    val services: List<Service>,
    val id: Long = 0L
) {
    val valueMonths: List<BigDecimal> by lazy {
        val totalMonths = ChronoUnit.MONTHS.between(startingMonth, finishingMonth).toInt() + 1
        var currentMonth = startingMonth
        var currentRent = rent
        List(totalMonths) { _ ->
            adjustments.find { it.time == currentMonth }?.amount?.let {
                currentRent = roundToHundred(currentRent.add(currentRent.multiply(it)))
            }
            currentMonth = currentMonth.plusMonths(1.toLong())
            currentRent
        }
    }

    fun createBills(updatedAt: Long = System.currentTimeMillis()): List<Bill> =
        generateSequence(startingMonth) { it.plusMonths(1) }
            .takeWhile { it <= finishingMonth }
            .mapIndexed { i, month ->
                Bill(
                    id = 0,
                    contract = this,
                    month = month,
                    rent = valueAtIndex(i),
                    items = services.map { BillItem(it.name, null) },
                    updatedAt = updatedAt
                )
            }.toList()

    fun currentValue(): BigDecimal = valueAtMonth(YearMonth.now().coerceIn(startingMonth, finishingMonth))

    fun valueAtMonth(month: YearMonth): BigDecimal =
        valueMonths[ChronoUnit.MONTHS.between(startingMonth, month).toInt()]

    fun valueAtIndex(index: Int): BigDecimal = valueMonths[index]


    companion object {
        private val HUNDRED = BigDecimal(100)

        fun roundToHundred(value: BigDecimal): BigDecimal =
            value.movePointLeft(2).setScale(0, RoundingMode.HALF_UP).multiply(HUNDRED)

        fun generateAdjustments(
            startingMonth: YearMonth,
            finishingMonth: YearMonth,
            adjustmentTime: Long? = null
        ): List<Adjustment> =
            if (adjustmentTime == null) emptyList()
            else generateSequence(startingMonth.plusMonths(adjustmentTime))
            { it.plusMonths(adjustmentTime) }
                .takeWhile { it.isBefore(finishingMonth) }
                .map { Adjustment(time = it) }
                .toList()
    }
}
