package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.ApprovalStatus
import com.example.viewmodel.BanglaIdViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("BanglaID", appName)
    }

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
}
