package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.BanglaIdUiState

@Composable
fun HomeScreen(
    state: BanglaIdUiState,
    onOpenNotifications: () -> Unit,
    onOpenPayments: () -> Unit,
    onNavigateToApprovals: () -> Unit,
    onNavigateToServices: () -> Unit,
    onNavigateToCards: () -> Unit,
    onOpenQrVerify: () -> Unit,
    onOpenFamily: () -> Unit,
    onOpenCardShare: () -> Unit,
    onOpenExpiry: () -> Unit = {},
    onOpenPendingWork: () -> Unit = {},
    onToggleLanguage: () -> Unit,
    onTogglePrivacyMask: () -> Unit
) {
    val lang = state.language
    var showQrModal by remember { mutableStateOf(false) }
    var showNfcModal by remember { mutableStateOf(false) }
    var showBackOfCard by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Sovereign Emerald Curved Header + Smart National ID Card
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Deep Emerald Top Backdrop
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(BottleGreenDeep, BottleGreen, BangladeshGreen)
                            )
                        )
                ) {
                    // Subtle guilloche arcs in header background
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        for (i in 1..4) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.045f),
                                radius = size.width * (0.28f + i * 0.14f),
                                center = Offset(size.width * 0.92f, size.height * 0.15f),
                                style = Stroke(width = 1.2.dp.toPx())
                            )
                        }
                        // Subtle Crimson Sun glow accent
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(BangladeshCrimson.copy(alpha = 0.22f), Color.Transparent),
                                center = Offset(size.width * 0.14f, size.height * 0.22f),
                                radius = 120.dp.toPx()
                            ),
                            radius = 120.dp.toPx(),
                            center = Offset(size.width * 0.14f, size.height * 0.22f)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Top Greeting & Action Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BangladeshFlagBadge()
                            Column {
                                Text(
                                    text = if (lang == AppLanguage.BENGALI) "আসসালামু আলাইকুম," else "Welcome back,",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFA7F3D0)
                                )
                                Text(
                                    text = if (lang == AppLanguage.BENGALI) state.profile.nameBn else state.profile.nameEn,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onToggleLanguage,
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .testTag("home_lang_toggle")
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.BENGALI) "EN" else "বাং",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }

                            BadgedBox(
                                badge = {
                                    if (state.unreadNotificationCount > 0) {
                                        Badge(
                                            containerColor = BangladeshCrimson,
                                            contentColor = PureWhite
                                        ) {
                                            Text(state.unreadNotificationCount.toString())
                                        }
                                    }
                                }
                            ) {
                                IconButton(
                                    onClick = onOpenNotifications,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .testTag("home_notifications_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = stringResource(R.string.cd_notifications),
                                        tint = PureWhite
                                    )
                                }
                            }
                        }
                    }

                    // SMART NATIONAL DIGITAL ID CARD (Kuwait Mobile ID Inspired)
                    SmartDigitalIdCard(
                        profile = state.profile,
                        language = lang,
                        maskNid = state.privacyMaskNid,
                        showBack = showBackOfCard,
                        onToggleBack = { showBackOfCard = !showBackOfCard },
                        onToggleMask = onTogglePrivacyMask,
                        onOpenQr = { showQrModal = true },
                        onOpenNfc = { showNfcModal = true }
                    )
                }
            }
        }

        // Pending Approval Alert Banner (if any pending)
        if (state.pendingApprovalCount > 0) {
            item {
                Spacer(modifier = Modifier.height(14.dp))
                PendingApprovalHighlightBanner(
                    count = state.pendingApprovalCount,
                    language = lang,
                    onClick = onNavigateToApprovals,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }
        }

        // Quick Actions Row (Scan QR / My Cards / Pay Bill / Approvals)
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionButton(
                    title = BilingualText("QR স্ক্যান", "Scan QR"),
                    icon = Icons.Default.QrCodeScanner,
                    badgeCount = 0,
                    language = lang,
                    onClick = onOpenQrVerify,
                    modifier = Modifier.weight(1f).testTag("qa_scan_qr")
                )
                QuickActionButton(
                    title = BilingualText("আমার কার্ড", "My Cards"),
                    icon = Icons.Default.CreditCard,
                    badgeCount = 0,
                    language = lang,
                    onClick = onNavigateToCards,
                    modifier = Modifier.weight(1f).testTag("qa_my_cards")
                )
                QuickActionButton(
                    title = BilingualText("বিল দিন", "Pay Bill"),
                    icon = Icons.Default.Payments,
                    badgeCount = state.pendingBills.count { !it.isPaid },
                    language = lang,
                    onClick = onOpenPayments,
                    modifier = Modifier.weight(1f).testTag("qa_pay_bill")
                )
                QuickActionButton(
                    title = BilingualText("অনুমোদন", "Approvals"),
                    icon = Icons.Default.VerifiedUser,
                    badgeCount = state.pendingApprovalCount,
                    language = lang,
                    onClick = onNavigateToApprovals,
                    modifier = Modifier.weight(1f).testTag("qa_approvals")
                )
            }
        }

        // v1.2 Quick Actions Row (Family / Card Share / My QR)
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionButton(
                    title = BilingualText("পরিবার", "Family"),
                    icon = Icons.Default.Groups,
                    badgeCount = state.familyMembers.size,
                    language = lang,
                    onClick = onOpenFamily,
                    modifier = Modifier.weight(1f).testTag("qa_family")
                )
                QuickActionButton(
                    title = BilingualText("কার্ড শেয়ার", "Share Card"),
                    icon = Icons.Default.Share,
                    badgeCount = state.cardShares.count { !it.isRevoked },
                    language = lang,
                    onClick = onOpenCardShare,
                    modifier = Modifier.weight(1f).testTag("qa_card_share")
                )
                QuickActionButton(
                    title = BilingualText("আমার QR", "My QR"),
                    icon = Icons.Default.QrCode2,
                    badgeCount = 0,
                    language = lang,
                    onClick = { showQrModal = true },
                    modifier = Modifier.weight(1f).testTag("qa_my_qr")
                )
            }
        }

        // v1.4 Quick Actions Row (Card Expiry / Pending Work)
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionButton(
                    title = BilingualText("কার্ডের মেয়াদ", "Card Expiry"),
                    icon = Icons.Default.EventBusy,
                    badgeCount = state.walletCards.count { card ->
                        val d = state.daysToCardExpiry(card.id)
                        d != null && d <= 60
                    },
                    language = lang,
                    onClick = onOpenExpiry,
                    modifier = Modifier.weight(1f).testTag("qa_card_expiry")
                )
                QuickActionButton(
                    title = BilingualText("পেন্ডিং কাজ", "Pending Work"),
                    icon = Icons.Default.PendingActions,
                    badgeCount = state.pendingWorkActiveCount,
                    language = lang,
                    onClick = onOpenPendingWork,
                    modifier = Modifier.weight(1f).testTag("qa_pending_work")
                )
                QuickActionButton(
                    title = BilingualText("রিনিউ", "Renew"),
                    icon = Icons.Default.Autorenew,
                    badgeCount = 0,
                    language = lang,
                    onClick = onOpenExpiry,
                    modifier = Modifier.weight(1f).testTag("qa_renew")
                )
            }
        }

        // Digital ID Expiry Countdown Card
        item {
            Spacer(modifier = Modifier.height(14.dp))
            SovereignCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .testTag("home_expiry_countdown")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EventAvailable,
                                contentDescription = null,
                                tint = BangladeshGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (lang == AppLanguage.BENGALI)
                                    "ডিজিটাল আইডির মেয়াদ" else "Digital ID Validity",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (lang == AppLanguage.BENGALI)
                                "আর ${toBanglaDigits(state.profile.daysToExpiry.toString())} দিন"
                            else "${state.profile.daysToExpiry} days left",
                            style = MaterialTheme.typography.labelLarge,
                            color = BangladeshGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = {
                            (state.profile.daysToExpiry / 3650f).coerceIn(0f, 1f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = BangladeshGreen,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        text = if (lang == AppLanguage.BENGALI)
                            "মেয়াদ শেষ: ${state.profile.expiryDateBn} • নবায়নের আগে স্মরণ করিয়ে দেওয়া হবে"
                        else "Expires ${state.profile.expiryDateEn} • We will remind you before renewal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Allowance & Payments Summary Strip
        item {
            Spacer(modifier = Modifier.height(14.dp))
            SovereignCard(
                onClick = onOpenPayments,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .testTag("home_payments_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(EmeraldSoftContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = BangladeshGreen,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (lang == AppLanguage.BENGALI) "সরকারি ভাতা ও পেমেন্ট ব্যালেন্স" else "Govt. Allowance & Wallet Balance",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatBdt(state.allowanceBalanceBdt, lang),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Surface(
                        color = BangladeshGreen,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (lang == AppLanguage.BENGALI) "বিল পরিশোধ" else "Pay Bills",
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Quick Services Grid (2 rows x 3 cols)
        item {
            Spacer(modifier = Modifier.height(20.dp))
            SectionHeaderRow(
                title = BilingualText("দ্রুত নাগরিক সেবা", "Quick Citizen Services"),
                language = lang,
                actionLabel = BilingualText("সব দেখুন", "See All"),
                onAction = onNavigateToServices,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            val quickItems = listOf(
                QuickActionItem(
                    id = "qa_pay",
                    title = BilingualText("পেমেন্ট ও ভাতা", "Payments"),
                    icon = Icons.Default.Payments,
                    tint = BangladeshGreen,
                    bg = EmeraldSoftContainer,
                    onClick = onOpenPayments
                ),
                QuickActionItem(
                    id = "qa_approve",
                    title = BilingualText("অনুমোদন", "Approvals"),
                    icon = Icons.Default.VerifiedUser,
                    tint = BangladeshCrimson,
                    bg = CrimsonSoftContainer,
                    onClick = onNavigateToApprovals
                ),
                QuickActionItem(
                    id = "qa_wallet",
                    title = BilingualText("ডিজিটাল কার্ডস", "Smart Cards"),
                    icon = Icons.Default.CreditCard,
                    tint = Color(0xFF1D4ED8),
                    bg = Color(0xFFDBEAFE),
                    onClick = onNavigateToCards
                ),
                QuickActionItem(
                    id = "qa_land",
                    title = BilingualText("জমির খতিয়ান", "Land Khatian"),
                    icon = Icons.Default.Landscape,
                    tint = Color(0xFF047857),
                    bg = Color(0xFFD1FAE5),
                    onClick = onNavigateToServices
                ),
                QuickActionItem(
                    id = "qa_tax",
                    title = BilingualText("আয়কর রিটার্ন", "Tax e-Return"),
                    icon = Icons.Default.ReceiptLong,
                    tint = Color(0xFFB45309),
                    bg = Color(0xFFFEF3C7),
                    onClick = onNavigateToServices
                ),
                QuickActionItem(
                    id = "qa_alerts",
                    title = BilingualText("মেয়াদ ও অ্যালার্ট", "Expiry Alerts"),
                    icon = Icons.Default.NotificationsActive,
                    tint = Color(0xFF6D28D9),
                    bg = Color(0xFFEDE9FE),
                    onClick = onOpenNotifications
                )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                quickItems.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { item ->
                            SovereignCard(
                                onClick = item.onClick,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag(item.id)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(item.bg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = null,
                                            tint = item.tint,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Text(
                                        text = item.title.primary(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Alerts & Expiry Preview
        item {
            Spacer(modifier = Modifier.height(22.dp))
            SectionHeaderRow(
                title = BilingualText("সাম্প্রতিক বিজ্ঞপ্তি ও মেয়াদ", "Recent Alerts & Expiry"),
                language = lang,
                actionLabel = BilingualText("সব দেখুন", "View All"),
                onAction = onOpenNotifications,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.notifications.take(3).forEach { notif ->
                    HomeNotificationPreviewCard(
                        notif = notif,
                        language = lang,
                        onClick = onOpenNotifications
                    )
                }
            }
        }
    }

    if (showQrModal) {
        DigitalIdQrDialog(
            profile = state.profile,
            language = lang,
            onDismiss = { showQrModal = false }
        )
    }

    if (showNfcModal) {
        NfcTapShareDialog(
            profile = state.profile,
            language = lang,
            onDismiss = { showNfcModal = false }
        )
    }
}


@Composable
private fun QuickActionButton(
    title: BilingualText,
    icon: ImageVector,
    badgeCount: Int,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SovereignCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            BadgedBox(
                badge = {
                    if (badgeCount > 0) {
                        Badge(containerColor = BangladeshCrimson, contentColor = PureWhite) {
                            Text(badgeCount.toString())
                        }
                    }
                }
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(EmeraldSoftContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title.en,
                        tint = BangladeshGreen,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Text(
                text = title.primary(language),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class QuickActionItem(
    val id: String,
    val title: BilingualText,
    val icon: ImageVector,
    val tint: Color,
    val bg: Color,
    val onClick: () -> Unit
)

@Composable
private fun SmartDigitalIdCard(
    profile: CitizenProfile,
    language: AppLanguage,
    maskNid: Boolean,
    showBack: Boolean,
    onToggleBack: () -> Unit,
    onToggleMask: () -> Unit,
    onOpenQr: () -> Unit,
    onOpenNfc: () -> Unit
) {
    val displayedNid = if (maskNid) "1992 •••• •••• 34721" else profile.nidNumber

    Surface(
        shape = RoundedCornerShape(26.dp),
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("smart_digital_id_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF00573F),
                            BottleGreenDeep,
                            Color(0xFF022A1E)
                        )
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            SovereignGold.copy(alpha = 0.65f),
                            Color.White.copy(alpha = 0.25f),
                            EmeraldMint.copy(alpha = 0.4f)
                        )
                    ),
                    shape = RoundedCornerShape(26.dp)
                )
        ) {
            // Subtle holographic security lines & Shapla emblem geometry
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                for (i in 0..5) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.04f),
                        radius = 48.dp.toPx() + i * 24.dp.toPx(),
                        center = Offset(w * 0.85f, h * 0.35f),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                // Subtle red sun emblem in corner watermark
                drawCircle(
                    color = BangladeshCrimson.copy(alpha = 0.14f),
                    radius = 38.dp.toPx(),
                    center = Offset(w * 0.88f, h * 0.18f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header strip: Govt title + Verified Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (language == AppLanguage.BENGALI) "গণপ্রজাতন্ত্রী বাংলাদেশ সরকার" else "GOVERNMENT OF BANGLADESH",
                            style = MaterialTheme.typography.labelSmall,
                            color = SovereignGoldLight,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = if (language == AppLanguage.BENGALI) "জাতীয় ডিজিটাল পরিচয়পত্র" else "National Smart Digital ID",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    VerifiedGovPill(language = language, darkSurface = true)
                }

                if (!showBack) {
                    // Front Identity Row: Portrait + Name + Smart Chip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .border(2.dp, SovereignGold.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_citizen_photo_1797193529011),
                                contentDescription = stringResource(R.string.cd_citizen_portrait),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = profile.nameBn,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = profile.nameEn.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD1FAE5),
                                letterSpacing = 0.6.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = displayedNid,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = SovereignGoldLight,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.5.sp
                                )
                                Icon(
                                    imageVector = if (maskNid) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle NID Mask",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { onToggleMask() }
                                )
                            }
                        }
                    }

                    // Metadata Glass Strip (DOB, Blood Group, Expiry Countdown)
                    GlassSurfaceBox(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        fillAlpha = 0.12f
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IdMetaColumn(
                                label = if (language == AppLanguage.BENGALI) "জন্ম তারিখ" else "DOB",
                                value = if (language == AppLanguage.BENGALI) profile.dobBn else profile.dobEn
                            )
                            IdMetaColumn(
                                label = if (language == AppLanguage.BENGALI) "রক্ত" else "Blood",
                                value = profile.bloodGroup,
                                valueColor = Color(0xFFFFB4BE)
                            )
                            IdMetaColumn(
                                label = if (language == AppLanguage.BENGALI) "মেয়াদ বাকি" else "Expires In",
                                value = if (language == AppLanguage.BENGALI) {
                                    "${toBanglaDigits(profile.daysToExpiry.toString())} দিন"
                                } else {
                                    "${profile.daysToExpiry} Days"
                                },
                                valueColor = Color(0xFF6EE7B7)
                            )
                        }
                    }
                } else {
                    // Back of Smart ID Card (Parents, Address, Voter Area, Hash)
                    GlassSurfaceBox(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        fillAlpha = 0.13f
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IdDetailRow(
                                label = if (language == AppLanguage.BENGALI) "পিতা" else "Father",
                                value = if (language == AppLanguage.BENGALI) profile.fatherNameBn else profile.fatherNameEn
                            )
                            IdDetailRow(
                                label = if (language == AppLanguage.BENGALI) "মাতা" else "Mother",
                                value = if (language == AppLanguage.BENGALI) profile.motherNameBn else profile.motherNameEn
                            )
                            IdDetailRow(
                                label = if (language == AppLanguage.BENGALI) "ঠিকানা" else "Address",
                                value = if (language == AppLanguage.BENGALI) profile.addressBn else profile.addressEn
                            )
                            IdDetailRow(
                                label = if (language == AppLanguage.BENGALI) "ভোটার এলাকা" else "Voter Area",
                                value = if (language == AppLanguage.BENGALI) profile.voterAreaBn else profile.voterAreaEn
                            )
                            IdDetailRow(
                                label = if (language == AppLanguage.BENGALI) "মেয়াদ উত্তীর্ণ" else "Valid Until",
                                value = if (language == AppLanguage.BENGALI) profile.expiryDateBn else profile.expiryDateEn
                            )
                        }
                    }
                }

                // Bottom Action Row: QR Code + NFC Tap + Flip Details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onOpenQr,
                        shape = RoundedCornerShape(14.dp),
                        color = PureWhite,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("id_card_qr_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, tint = BottleGreenDeep, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.BENGALI) "কিউআর কোড" else "QR Code",
                                style = MaterialTheme.typography.labelMedium,
                                color = BottleGreenDeep,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenNfc,
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("id_card_nfc_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(Icons.Default.Nfc, contentDescription = null, tint = Color(0xFF6EE7B7), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.BENGALI) "এনএফসি ট্যাপ" else "NFC Tap",
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        onClick = onToggleBack,
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("id_card_flip_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (showBack) Icons.Default.Badge else Icons.Default.Info,
                                contentDescription = "Flip Smart ID",
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IdMetaColumn(
    label: String,
    value: String,
    valueColor: Color = PureWhite
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.68f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = valueColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun IdDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFA7F3D0)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = PureWhite,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PendingApprovalHighlightBanner(
    count: Int,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = CrimsonSoftContainer,
        border = BorderStroke(1.dp, BangladeshCrimson.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_pending_approval_banner")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(BangladeshCrimson),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Security, contentDescription = null, tint = PureWhite, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (language == AppLanguage.BENGALI) {
                        "${toBanglaDigits(count.toString())}টি পরিচয় অনুমোদনের অনুরোধ অপেক্ষমাণ"
                    } else {
                        "$count Identity Approval Requests Pending"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = CrimsonDeep,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (language == AppLanguage.BENGALI) {
                        "ব্র্যাক ব্যাংক, গ্রামীণফোন এবং অন্যান্য প্রতিষ্ঠান যাচাই চায়"
                    } else {
                        "BRAC Bank, Grameenphone & others awaiting consent"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF7F1D1D)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = CrimsonDeep
            )
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: BilingualText,
    language: AppLanguage,
    actionLabel: BilingualText? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title.primary(language),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title.secondary(language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel.primary(language),
                    style = MaterialTheme.typography.labelLarge,
                    color = BangladeshGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun HomeNotificationPreviewCard(
    notif: AppNotification,
    language: AppLanguage,
    onClick: () -> Unit
) {
    val (icon, iconBg, iconTint) = when (notif.type) {
        NotificationType.ALLOWANCE_CREDITED -> Triple(Icons.Default.Savings, EmeraldSoftContainer, BangladeshGreen)
        NotificationType.EXPIRY_ALERT -> Triple(Icons.Default.WarningAmber, CrimsonSoftContainer, CrimsonDeep)
        NotificationType.APPROVAL_SECURITY -> Triple(Icons.Default.Shield, Color(0xFFDBEAFE), Color(0xFF1D4ED8))
        NotificationType.SERVICE_UPDATE -> Triple(Icons.Default.TaskAlt, EmeraldTintSurface, TealDeep)
    }

    SovereignCard(onClick = onClick, shape = RoundedCornerShape(18.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(21.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notif.title.primary(language),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = notif.timeAgo.primary(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = notif.body.primary(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun DigitalIdQrDialog(
    profile: CitizenProfile,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                VerifiedGovPill(language = language, darkSurface = false)
                Text(
                    text = if (language == AppLanguage.BENGALI) profile.nameBn else profile.nameEn,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                VectorQrCode(
                    seed = "${profile.nidNumber}-${profile.verificationHash}",
                    modifier = Modifier
                        .size(210.dp)
                        .border(1.5.dp, SoftBorder, RoundedCornerShape(16.dp))
                )
                Text(
                    text = "NID: ${profile.nidNumber}",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = BangladeshGreen
                )
                Text(
                    text = if (language == AppLanguage.BENGALI) {
                        "এই ডাইনামিক কিউআর কোডটি ৩ মিনিটের জন্য বৈধ এবং ইমিগ্রেশন, ব্যাংক ও সরকারি কেন্দ্রে গ্রহণযোগ্য।"
                    } else {
                        "Dynamic cryptographic QR valid for 3 minutes across banks, hospitals, and e-Gates."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BangladeshGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(if (language == AppLanguage.BENGALI) "বন্ধ করুন" else "Close")
                }
            }
        }
    }
}

@Composable
fun NfcTapShareDialog(
    profile: CitizenProfile,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = BottleGreenDeep,
            border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.45f)),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                VerifiedGovPill(language = language, darkSurface = true)
                AnimatedNfcPulse(
                    modifier = Modifier.size(164.dp),
                    ringColor = EmeraldMint
                )
                Text(
                    text = if (language == AppLanguage.BENGALI) "এনএফসি রিডারের কাছে ফোন ধরুন" else "Hold Phone Near NFC Reader",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (language == AppLanguage.BENGALI) {
                        "ই-গেট, ব্যাংক কিয়স্ক বা হাসপাতাল টার্মিনালে স্পর্শহীন ডিজিটাল পরিচয় শেয়ার করতে প্রস্তুত (${profile.smartIdNumber})।"
                    } else {
                        "Ready for contactless sovereign identity tap at e-Gates, bank kiosks & hospital terminals (${profile.smartIdNumber})."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD1FAE5)
                )
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureWhite,
                        contentColor = BottleGreenDeep
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.BENGALI) "সম্পন্ন" else "Done",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
