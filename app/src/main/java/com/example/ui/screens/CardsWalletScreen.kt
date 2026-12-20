package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.BanglaIdUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardsWalletScreen(
    state: BanglaIdUiState,
    onOpenPayments: () -> Unit,
    onShareCard: (String) -> Unit,
    onOpenExpiry: () -> Unit = {},
    onOpenPendingWork: () -> Unit = {}
) {
    val lang = state.language
    var selectedCard by remember { mutableStateOf<WalletCard?>(null) }
    var filterExpiringOnly by remember { mutableStateOf(false) }

    val displayedCards = remember(state.walletCards, filterExpiringOnly) {
        if (filterExpiringOnly) {
            state.walletCards.filter { it.status == CardStatus.EXPIRING_SOON }
        } else {
            state.walletCards
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            // Header
            Surface(
                color = BottleGreenDeep,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (lang == AppLanguage.BENGALI) "ডিজিটাল কার্ড ওয়ালেট" else "National Cards Wallet",
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (lang == AppLanguage.BENGALI) {
                                    "৮টি সরকারি স্মার্ট কার্ড সুরক্ষিত ও যাচাইকৃত"
                                } else {
                                    "8 Official Citizen Smart Cards Verified"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFA7F3D0)
                            )
                        }
                        Surface(
                            onClick = onOpenPayments,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = SovereignGoldLight, modifier = Modifier.size(16.dp))
                                Text(
                                    text = formatBdt(state.allowanceBalanceBdt, lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Filter Chips
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !filterExpiringOnly,
                            onClick = { filterExpiringOnly = false },
                            label = {
                                Text(
                                    if (lang == AppLanguage.BENGALI) "সকল কার্ড (৮)" else "All Cards (8)",
                                    color = if (!filterExpiringOnly) BottleGreenDeep else PureWhite
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PureWhite,
                                containerColor = Color.White.copy(alpha = 0.14f)
                            ),
                            border = null
                        )
                        FilterChip(
                            selected = filterExpiringOnly,
                            onClick = { filterExpiringOnly = true },
                            label = {
                                Text(
                                    if (lang == AppLanguage.BENGALI) "মেয়াদ আসন্ন (২)" else "Expiring Soon (2)",
                                    color = if (filterExpiringOnly) PureWhite else Color(0xFFFFD6DC)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BangladeshCrimson,
                                containerColor = BangladeshCrimson.copy(alpha = 0.28f)
                            ),
                            border = null
                        )
                    }
                }
            }
        }

        // v1.4 entry points: expiry overview + pending work
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenExpiry,
                    colors = ButtonDefaults.buttonColors(containerColor = BangladeshGreen),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).height(52.dp).testTag("cards_open_expiry")
                ) {
                    Icon(Icons.Default.EventBusy, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (lang == AppLanguage.BENGALI) "সব কার্ডের মেয়াদ" else "All Expiry Dates",
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = onOpenPendingWork,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).height(52.dp).testTag("cards_open_pending")
                ) {
                    Icon(Icons.Default.PendingActions, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (lang == AppLanguage.BENGALI) "পেন্ডিং কাজ" else "Pending Work",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        items(displayedCards, key = { it.id }) { card ->
            SmartWalletCardItem(
                card = card,
                language = lang,
                onClick = { selectedCard = card },
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }
    }

    selectedCard?.let { card ->
        ModalBottomSheet(
            onDismissRequest = { selectedCard = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            WalletCardDetailSheetContent(
                card = card,
                language = lang,
                onShare = {
                    selectedCard = null
                    onShareCard(card.id)
                },
                onClose = { selectedCard = null }
            )
        }
    }
}

@Composable
private fun SmartWalletCardItem(
    card: WalletCard,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("wallet_card_${card.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(card.gradientStart, card.gradientEnd))
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = card.accentColor.copy(alpha = 0.14f),
                    radius = 84.dp.toPx(),
                    center = Offset(size.width * 0.92f, size.height * 0.18f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = 120.dp.toPx(),
                    center = Offset(size.width * 0.92f, size.height * 0.18f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = cardCategoryIcon(card.category),
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                        Column {
                            Text(
                                text = card.title.primary(language),
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = card.issuer.primary(language),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val (pillBg, pillFg) = when (card.status) {
                        CardStatus.EXPIRING_SOON -> BangladeshCrimson to PureWhite
                        CardStatus.VERIFIED -> Color.White.copy(alpha = 0.2f) to Color(0xFFA7F3D0)
                        CardStatus.ACTIVE -> Color.White.copy(alpha = 0.18f) to PureWhite
                    }
                    StatusPill(
                        label = card.statusLabel.primary(language),
                        containerColor = pillBg,
                        contentColor = pillFg
                    )
                }

                // Card Number & Gold Chip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = card.cardNumber,
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = SovereignGoldLight,
                        letterSpacing = 1.sp
                    )
                    Icon(
                        imageVector = Icons.Default.Nfc,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.65f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Bottom Glass Strip: Balance / Highlight + Expiry
                GlassSurfaceBox(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 14.dp,
                    fillAlpha = 0.13f
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = card.balanceOrHighlightLabel.primary(language),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                            Text(
                                text = card.balanceOrHighlightValue.primary(language),
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (language == AppLanguage.BENGALI) "মেয়াদ" else "Valid Thru",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                            Text(
                                text = card.expiryDate.primary(language),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (card.status == CardStatus.EXPIRING_SOON) Color(0xFFFDE68A) else PureWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WalletCardDetailSheetContent(
    card: WalletCard,
    language: AppLanguage,
    onShare: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = card.title.primary(language),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${card.title.secondary(language)} • ${card.cardNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = JetBrainsMonoFontFamily
                )
            }
            VectorQrCode(
                seed = card.cardNumber,
                modifier = Modifier
                    .size(64.dp)
                    .border(1.dp, SoftBorder, RoundedCornerShape(12.dp)),
                accentCenter = false
            )
        }

        // Card Metadata Table
        SovereignCard(shape = RoundedCornerShape(18.dp)) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                card.details.forEachIndexed { idx, (label, value) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label.primary(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = value.primary(language),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (idx < card.details.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }

        // Transactions / Activity History
        Text(
            text = if (language == AppLanguage.BENGALI) "সাম্প্রতিক লেনদেন ও রেকর্ড" else "Recent Transactions & Records",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            card.transactions.forEach { tx ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tx.title.primary(language),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${tx.subtitle.primary(language)} • ${tx.date.primary(language)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = tx.amount,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (tx.isCredit) BangladeshGreen else CrimsonDeep
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onShare,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("card_detail_share_button")
        ) {
            Icon(Icons.Default.Share, contentDescription = null, tint = BangladeshGreen, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (language == AppLanguage.BENGALI) "অনুমতি দিয়ে শেয়ার করুন" else "Share with Permission",
                color = BangladeshGreen,
                fontWeight = FontWeight.Bold
            )
        }
        Button(
            onClick = onClose,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BangladeshGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(if (language == AppLanguage.BENGALI) "সম্পন্ন" else "Done", fontWeight = FontWeight.Bold)
        }
    }
}

private fun cardCategoryIcon(category: CardCategory): ImageVector = when (category) {
    CardCategory.FAMILY -> Icons.Default.FamilyRestroom
    CardCategory.KRISHOK -> Icons.Default.Agriculture
    CardCategory.HEALTH -> Icons.Default.MedicalServices
    CardCategory.STUDENT -> Icons.Default.School
    CardCategory.DRIVING_LICENSE -> Icons.Default.DirectionsCar
    CardCategory.EPASSPORT -> Icons.Default.FlightTakeoff
    CardCategory.BIRTH_CERTIFICATE -> Icons.Default.Verified
    CardCategory.TRADE_LICENSE -> Icons.Default.Storefront
}
