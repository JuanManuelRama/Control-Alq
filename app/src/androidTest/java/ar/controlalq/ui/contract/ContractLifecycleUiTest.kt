package ar.controlalq.ui.contract

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import ar.controlalq.R
import ar.controlalq.model.Address
import ar.controlalq.model.Bill
import ar.controlalq.model.BillItem
import ar.controlalq.model.Contract
import ar.controlalq.model.Owner
import ar.controlalq.model.Property
import ar.controlalq.model.Tenant
import ar.controlalq.ui.contract.bill.BillCompletionForm
import ar.controlalq.ui.contract.list.ContractListItem
import ar.controlalq.ui.contract.list.ContractListScreen
import ar.controlalq.ui.contract.list.ContractListUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.YearMonth

class ContractLifecycleUiTest {
    @get:Rule val composeRule = createComposeRule()
    private fun text(id: Int, vararg args: Any) =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)
    private fun contract(id: Long) = Contract(
        property = Property(Address("Street $id", "1", null), Owner("Owner", 1), id),
        tenant = Tenant("Tenant $id", "123"), rent = BigDecimal("1000"),
        startingMonth = YearMonth.of(2026, 1), finishingMonth = YearMonth.of(2026, 2),
        adjustments = emptyList(), services = emptyList(), id = id
    )

    @Test fun bottomTabsSeparateActiveAndInactiveContracts() {
        val active = contract(1)
        val inactive = contract(2)
        composeRule.setContent {
            MaterialTheme {
                var isInactive by remember { mutableStateOf(false) }
                val state = if (isInactive) ContractListUiState.Inactive(listOf(inactive))
                    else ContractListUiState.Active(listOf(ContractListItem(
                    contract = active,
                    paymentDue = false,
                    expiresSoon = false,
                    hikeThisMonth = false
                )))
                ContractListScreen(
                    state = state,
                    onContractClick = {},
                    addContractClick =  {},
                    onTabSelected = { isInactive = it },
                )
            }
        }
        composeRule.onNodeWithText(text(R.string.tenant_name_format, "Tenant 1")).assertExists()
        composeRule.onNodeWithText(text(R.string.tenant_name_format, "Tenant 2")).assertDoesNotExist()
        composeRule.onNodeWithText(text(R.string.tab_inactive), useUnmergedTree = false).performClick()
        composeRule.onNodeWithText(text(R.string.tenant_name_format, "Tenant 2")).assertExists()
        composeRule.onNodeWithText(text(R.string.tenant_name_format, "Tenant 1")).assertDoesNotExist()
        composeRule.onNodeWithText(text(R.string.tab_active), useUnmergedTree = false).performClick()
        composeRule.onNodeWithText(text(R.string.tenant_name_format, "Tenant 1")).assertExists()
    }

    @Test fun inactiveUnpaidBillsHaveNoEditingOrPaymentActions() {
        val bill = Bill(1, contract(1), YearMonth.of(2026, 1), BigDecimal("1000"),
            listOf(BillItem("Water", null), BillItem("Refund", BigDecimal("-10"), true)), 0)
        var writes = 0
        composeRule.setContent {
            MaterialTheme {
                BillCompletionForm(
                    bill = bill,
                    isSaving = false,
                    onSubmit = { writes++ },
                    onMarkPaid = { _, _ -> writes++ },
                    isInactive = true,
                    onChangesChanged = {},
                    paymentFailed = false,
                    isPaying = false
                )
            }
        }
        composeRule.onNodeWithText(text(R.string.bill_status_unpaid)).assertExists()
        composeRule.onNodeWithText(text(R.string.action_save_bill)).assertDoesNotExist()
        composeRule.onNodeWithText(text(R.string.action_mark_as_paid)).assertDoesNotExist()
        composeRule.onNodeWithContentDescription(text(R.string.cd_add_bill_item)).assertDoesNotExist()
        composeRule.onNodeWithContentDescription(text(R.string.cd_remove_extra_item)).assertDoesNotExist()
        composeRule.onNodeWithText("Refund").assertExists()
        composeRule.runOnIdle { assertEquals(0, writes) }
    }
}

