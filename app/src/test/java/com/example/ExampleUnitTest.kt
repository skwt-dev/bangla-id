package com.example

import com.example.model.AppLanguage
import com.example.model.ApprovalStatus
import com.example.viewmodel.BanglaIdViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `approving request updates state, banner, and audit log`() {
        val vm = BanglaIdViewModel()
        val initialAuditCount = vm.uiState.value.auditLogs.size
        val firstPending = vm.uiState.value.approvalRequests.first { it.status == ApprovalStatus.PENDING }

        vm.approveRequest(firstPending.id)

        val updated = vm.uiState.value
        assertEquals(initialAuditCount + 1, updated.auditLogs.size)
        assertEquals(ApprovalStatus.APPROVED, updated.auditLogs.first().actionStatus)
        assertEquals(
            "যাচাইকৃত তথ্য নিরাপদে শেয়ার করা হয়েছে",
            updated.latestApprovalBanner?.message?.bn
        )
        assertTrue(updated.approvalRequests.first { it.id == firstPending.id }.status == ApprovalStatus.APPROVED)
    }

    @Test
    fun `paying bill deducts allowance balance and logs receipt`() {
        val vm = BanglaIdViewModel()
        val initialBalance = vm.uiState.value.allowanceBalanceBdt
        val initialTxCount = vm.uiState.value.paymentTransactions.size
        val bill = vm.uiState.value.pendingBills.first()

        vm.payBill(bill.id)

        val updated = vm.uiState.value
        assertEquals(initialBalance - bill.amountBdt, updated.allowanceBalanceBdt)
        assertEquals(initialTxCount + 1, updated.paymentTransactions.size)
        assertTrue(updated.pendingBills.first { it.id == bill.id }.isPaid)
    }

    @Test
    fun `language toggle switches cleanly between Bengali and English`() {
        val vm = BanglaIdViewModel()
        assertEquals(AppLanguage.BENGALI, vm.uiState.value.language)
        vm.toggleLanguage()
        assertEquals(AppLanguage.ENGLISH, vm.uiState.value.language)
        vm.toggleLanguage()
        assertEquals(AppLanguage.BENGALI, vm.uiState.value.language)
    }
}
