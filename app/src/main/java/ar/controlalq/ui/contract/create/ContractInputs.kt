package ar.controlalq.ui.contract.create

import ar.controlalq.model.Contract
import ar.controlalq.model.Property
import ar.controlalq.model.Service
import ar.controlalq.model.YearMonthSerializer
import ar.controlalq.ui.components.picker.PickerInputs
import ar.controlalq.ui.property.PropertyInputs
import ar.controlalq.ui.service.ServiceInputs
import kotlinx.serialization.Serializable
import java.time.YearMonth
import java.time.temporal.ChronoUnit

@Serializable
data class ContractInputs(
    val tenantName: String = "",
    val tenantPhone: String = "",
    val selectedProperty: Property? = null,
    val rent: String = "",
    val selectedServices: List<Service> = emptyList(),
    @Serializable(with = YearMonthSerializer::class)
    val startMonth: YearMonth? = null,
    @Serializable(with = YearMonthSerializer::class)
    val endMonth: YearMonth? = null,
    val adjustmentTime: String = "",
    val propertyPicker: PickerInputs = PickerInputs(),
    val propertyDraft: PropertyInputs = PropertyInputs(),
    val servicePicker: PickerInputs = PickerInputs(),
    val serviceDraft: ServiceInputs = ServiceInputs(),
)

fun Contract.renewalInputs(): ContractInputs {
    val start = finishingMonth.plusMonths(1)
    val duration = ChronoUnit.MONTHS.between(startingMonth, finishingMonth)
    val months = adjustments.map { it.time }.sorted()
    val intervals = (listOf(startingMonth) + months).zipWithNext { from, to ->
        ChronoUnit.MONTHS.between(from, to)
    }
    val interval = intervals.distinct().singleOrNull()?.takeIf { it > 0 }
    return ContractInputs(
        tenantName = tenant.name,
        tenantPhone = tenant.phone,
        selectedProperty = property,
        selectedServices = services,
        rent = Contract.roundToHundred(valueAtMonth(finishingMonth)).toPlainString(),
        startMonth = start,
        endMonth = start.plusMonths(duration),
        adjustmentTime = interval?.toString().orEmpty(),
    )
}
