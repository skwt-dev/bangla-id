package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.BanglaIdUiState

@Composable
fun PaymentsScreen(
    state: BanglaIdUiState,
    onPayBill: (String) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.language
    var billToPay by remember { mutableStateOf<PendingBill?>(null) }
    var paidToastMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = BilingualText("সরকারি পেমেন্ট ও ভাতা", "Govt. Payments & Allowances"),
                language = lang,
                onBack = onBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Allowance Balance Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(listOf(BottleGreenDeep, BangladeshGreen))
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (lang == AppLanguage.BENGALI) "মোট ভাতা ও ই-ওয়ালেট স্থিতি" else "Total Allowance & EkPay Balance",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFA7F3D0)
                                    )
                                    Text(
                                        text = formatBdt(state.allowanceBalanceBdt, lang),
                                        style = MaterialTheme.typography.displaySmall,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = SovereignGoldLight, modifier = Modifier.size(26.dp))
                                }
                            }

                            GlassSurfaceBox(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 14.dp,
                                fillAlpha = 0.13f
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = if (lang == AppLanguage.BENGALI) "কৃষি ভর্তুকি" else "Krishok Subsidy",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.72f)
                                        )
                                        Text(
                                            text = if (lang == AppLanguage.BENGALI) "৳ ৮,৫০০" else "৳ 8,500",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = if (lang == AppLanguage.BENGALI) "ফ্যামিলি কোটা" else "Family Allowance",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.72f)
                                        )
                                        Text(
                                            text = if (lang == AppLanguage.BENGALI) "৳ ২,৪০০" else "৳ 2,400",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = if (lang == AppLanguage.BENGALI) "উপবৃত্তি" else "Stipend",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.72f)
                                        )
                                        Text(
                                            text = if (lang == AppLanguage.BENGALI) "৳ ৪,২০০" else "৳ 4,200",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            paidToastMsg?.let { msg ->
                item {
                    VerifiedActionBanner(
                        message = msg,
                        subtext = if (lang == AppLanguage.BENGALI) "ই-চালান রসিদ লেনদেন ইতিহাসে যুক্ত হয়েছে" else "Digital e-Challan receipt saved to history",
                        isSuccess = true,
                        onDismiss = { paidToastMsg = null }
                    )
                }
            }

            // Pending Govt Fees & Utility Bills
            item {
                SectionHeaderRow(
                    title = BilingualText("বকেয়া সরকারি ফি ও ইউটিলিটি বিল", "Due Govt. Fees & Utility Bills"),
                    language = lang
                )
            }

            items(state.pendingBills, key = { it.id }) { bill ->
                val isGovt = bill.category == PaymentCategory.GOVT_FEE
                SovereignCard(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(if (isGovt) EmeraldSoftContainer else AmberSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isGovt) Icons.Default.AccountBalance else Icons.Default.Bolt,
                                contentDescription = null,
                                tint = if (isGovt) BangladeshGreen else AmberWarning
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bill.title.primary(lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${bill.provider.primary(lang)} • ${bill.dueDate.primary(lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatBdt(bill.amountBdt, lang),
                                style = MaterialTheme.typography.titleSmall,
                                color = BottleGreenDeep,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (bill.isPaid) {
                            StatusPill(
                                label = if (lang == AppLanguage.BENGALI) "পরিশোধিত" else "Paid",
                                containerColor = EmeraldSoftContainer,
                                contentColor = BangladeshGreen
                            )
                        } else {
                            Button(
                                onClick = { billToPay = bill },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BangladeshGreen),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 44.dp)
                                    .testTag("pay_bill_${bill.id}")
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.BENGALI) "পরিশোধ" else "Pay Now",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Transaction History
            item {
                Spacer(modifier = Modifier.height(4.dp))
                SectionHeaderRow(
                    title = BilingualText("লেনদেন ও রসিদ ইতিহাস", "Transaction & Receipt History"),
                    language = lang
                )
            }

            items(state.paymentTransactions, key = { it.id }) { tx ->
                SovereignCard(shape = RoundedCornerShape(18.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (tx.isCredit) EmeraldSoftContainer else CrimsonSoftContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (tx.isCredit) Icons.Default.SouthWest else Icons.Default.NorthEast,
                                contentDescription = null,
                                tint = if (tx.isCredit) BangladeshGreen else CrimsonDeep,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tx.title.primary(lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${tx.subtitle.primary(lang)} • ${tx.date.primary(lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = tx.receiptNo,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = BangladeshGreen
                            )
                        }
                        Text(
                            text = "${if (tx.isCredit) "+" else "-"}${formatBdt(tx.amountBdt, lang)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (tx.isCredit) BangladeshGreen else CrimsonDeep
                        )
                    }
                }
            }
        }
    }

    billToPay?.let { bill ->
        AlertDialog(
            onDismissRequest = { billToPay = null },
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = if (lang == AppLanguage.BENGALI) "ই-পেমেন্ট নিশ্চিত করুন" else "Confirm Sovereign Payment",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bill.title.primary(lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("${bill.provider.primary(lang)} • Ref: ${bill.referenceNo}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Surface(color = EmeraldTintSurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(if (lang == AppLanguage.BENGALI) "মোট পরিমাণ" else "Amount", style = MaterialTheme.typography.labelMedium)
                            Text(formatBdt(bill.amountBdt, lang), style = MaterialTheme.typography.titleMedium, color = BangladeshGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPayBill(bill.id)
                        paidToastMsg = if (lang == AppLanguage.BENGALI) {
                            "${bill.title.bn} (${formatBdt(bill.amountBdt, lang)}) পরিশোধ সম্পন্ন!"
                        } else {
                            "${bill.title.en} (${formatBdt(bill.amountBdt, lang)}) paid!"
                        }
                        billToPay = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BangladeshGreen)
                ) {
                    Text(if (lang == AppLanguage.BENGALI) "নিশ্চিত করুন" else "Confirm & Pay")
                }
            },
            dismissButton = {
                TextButton(onClick = { billToPay = null }) {
                    Text(if (lang == AppLanguage.BENGALI) "বাতিল" else "Cancel")
                }
            }
        )
    }
}
