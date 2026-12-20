package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
fun ApprovalsScreen(
    state: BanglaIdUiState,
    onApprove: (String) -> Unit,
    onDeny: (String) -> Unit,
    onDismissBanner: () -> Unit,
    onSimulateRequest: () -> Unit
) {
    val lang = state.language
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Pending Requests, 1: Audit History

    val pendingRequests = remember(state.approvalRequests) {
        state.approvalRequests.filter { it.status == ApprovalStatus.PENDING }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Sovereign Security Header
        item {
            Surface(
                color = BottleGreenDeep,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (lang == AppLanguage.BENGALI) "অনুমতি ও অনুমোদন কেন্দ্র" else "Permission & Approval Center",
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (lang == AppLanguage.BENGALI) {
                                    "আপনার সম্মতি ছাড়া কোনো তথ্য শেয়ার করা হয় না"
                                } else {
                                    "Zero-trust citizen consent • You control every field shared"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFA7F3D0)
                            )
                        }
                        Surface(
                            onClick = onSimulateRequest,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.55f)),
                            modifier = Modifier.testTag("simulate_approval_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Default.AddAlert, contentDescription = null, tint = Color(0xFF6EE7B7), modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (lang == AppLanguage.BENGALI) "+ ডেমো" else "+ Demo",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Segmented Tabs: Pending vs Audit History
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val tabs = listOf(
                            if (lang == AppLanguage.BENGALI) "অপেক্ষমাণ (${toBanglaDigits(pendingRequests.size.toString())})" else "Pending (${pendingRequests.size})",
                            if (lang == AppLanguage.BENGALI) "অডিট ইতিহাস (${toBanglaDigits(state.auditLogs.size.toString())})" else "Audit History (${state.auditLogs.size})"
                        )
                        tabs.forEachIndexed { idx, label ->
                            val selected = selectedTab == idx
                            Surface(
                                onClick = { selectedTab = idx },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) PureWhite else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("approvals_tab_$idx")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) BottleGreenDeep else PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Approval / Denial Success Banner ("যাচাইকৃত তথ্য নিরাপদে শেয়ার করা হয়েছে")
        item {
            AnimatedVisibility(
                visible = state.latestApprovalBanner != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                state.latestApprovalBanner?.let { banner ->
                    VerifiedActionBanner(
                        message = banner.message.primary(lang),
                        subtext = "${banner.message.secondary(lang)} • REF: ${banner.referenceId}",
                        isSuccess = banner.isApproved,
                        onDismiss = onDismissBanner,
                        modifier = Modifier
                            .padding(horizontal = 18.dp)
                            .testTag("approval_success_banner")
                    )
                }
            }
        }

        if (selectedTab == 0) {
            if (pendingRequests.isEmpty()) {
                item {
                    SovereignCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldSoftContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = BangladeshGreen, modifier = Modifier.size(34.dp))
                            }
                            Text(
                                text = if (lang == AppLanguage.BENGALI) "কোনো অপেক্ষমাণ অনুরোধ নেই" else "All Caught Up — Zero Pending Requests",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (lang == AppLanguage.BENGALI) {
                                    "সকল পূর্ববর্তী অনুমোদন অডিট ইতিহাসে সংরক্ষিত আছে। নতুন অনুরোধ পরীক্ষা করতে নিচের বাটনে ট্যাপ করুন।"
                                } else {
                                    "All previous decisions are immutably logged in Audit History. Tap below to simulate a new institution request."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = onSimulateRequest,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.AddAlert, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (lang == AppLanguage.BENGALI) "নতুন ডেমো অনুরোধ আনুন" else "Simulate New Request")
                            }
                        }
                    }
                }
            } else {
                items(pendingRequests, key = { it.id }) { request ->
                    ApprovalConsentCard(
                        request = request,
                        language = lang,
                        onApprove = { onApprove(request.id) },
                        onDeny = { onDeny(request.id) },
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                }
            }
        } else {
            items(state.auditLogs, key = { it.id }) { entry ->
                AuditLogItemCard(
                    entry = entry,
                    language = lang,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }
        }
    }
}

@Composable
private fun ApprovalConsentCard(
    request: ApprovalRequest,
    language: AppLanguage,
    onApprove: () -> Unit,
    onDeny: () -> Unit,
    modifier: Modifier = Modifier
) {
    SovereignCard(
        shape = RoundedCornerShape(24.dp),
        borderColor = request.accentColor.copy(alpha = 0.35f),
        modifier = modifier
            .fillMaxWidth()
            .testTag("approval_card_${request.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Institution Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(request.accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AssuredWorkload,
                            contentDescription = null,
                            tint = request.accentColor,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = if (language == AppLanguage.BENGALI) request.organizationBn else request.organizationEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = BangladeshGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "${request.categoryTag.primary(language)} • ${request.verifiedEntityCode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                StatusPill(
                    label = request.expiresIn.primary(language),
                    containerColor = AmberSoft,
                    contentColor = AmberWarning
                )
            }

            // Purpose Callout
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = request.purpose.primary(language),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = request.purpose.secondary(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Exact Data Fields to Be Shared
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (language == AppLanguage.BENGALI) {
                        "যে তথ্যগুলো শেয়ার করা হবে (সর্বনিম্ন প্রয়োজনীয় তথ্য):"
                    } else {
                        "Exact verified data fields to be shared:"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                request.fields.forEach { field ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (field.isSensitive) Icons.Default.Key else Icons.Default.CheckCircleOutline,
                            contentDescription = null,
                            tint = if (field.isSensitive) SovereignGoldDark else BangladeshGreen,
                            modifier = Modifier.size(17.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = field.label.primary(language),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = field.previewValue,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }
                    }
                }
            }

            // Allow & Deny Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDeny,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, CrimsonDeep.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonDeep),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("deny_button_${request.id}")
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.BENGALI) "বাতিল করুন" else "Deny",
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onApprove,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BangladeshGreen,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier
                        .weight(1.35f)
                        .height(50.dp)
                        .testTag("allow_button_${request.id}")
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.BENGALI) "অনুমতি দিন" else "Allow & Share",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AuditLogItemCard(
    entry: AuditLogEntry,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val approved = entry.actionStatus == ApprovalStatus.APPROVED
    SovereignCard(
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (language == AppLanguage.BENGALI) entry.organizationBn else entry.organizationEn,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                StatusPill(
                    label = if (approved) {
                        if (language == AppLanguage.BENGALI) "অনুমোদিত" else "Approved"
                    } else {
                        if (language == AppLanguage.BENGALI) "বাতিলকৃত" else "Denied"
                    },
                    containerColor = if (approved) EmeraldSoftContainer else CrimsonSoftContainer,
                    contentColor = if (approved) BangladeshGreen else CrimsonDeep
                )
            }
            Text(
                text = entry.purpose.primary(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${if (language == AppLanguage.BENGALI) "তথ্য:" else "Shared:"} ${entry.sharedFieldsSummary.primary(language)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = entry.timestamp.primary(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = entry.referenceId,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = BangladeshGreen
                )
            }
        }
    }
}
