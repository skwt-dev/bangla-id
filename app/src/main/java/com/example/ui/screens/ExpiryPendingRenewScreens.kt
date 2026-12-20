package com.example.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BanglaIdRepository
import com.example.model.*
import com.example.security.BiometricAuth
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.BanglaIdUiState
import com.example.viewmodel.formatExpiryDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun bnNum(n: Int): String = toBanglaDigits(n.toString())

private fun daysLabel(days: Int?, lang: AppLanguage): String = when {
    days == null -> if (lang == AppLanguage.BENGALI) "আজীবন / স্থায়ী" else "Lifetime / Permanent"
    days < 0 -> if (lang == AppLanguage.BENGALI) "মেয়াদ শেষ হয়ে গেছে" else "Already expired"
    days == 0 -> if (lang == AppLanguage.BENGALI) "আজই মেয়াদ শেষ" else "Expires today"
    lang == AppLanguage.BENGALI -> "আর ${bnNum(days)} দিন বাকি"
    else -> "$days days remaining"
}

@Composable
private fun DemoNote(lang: AppLanguage) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AmberSoft,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(18.dp))
            Text(
                text = if (lang == AppLanguage.BENGALI)
                    "ডেমো ডেটা — এখনো কোনো সরকারি দপ্তরের সাথে যুক্ত নয়"
                else "Demo data — not yet connected to any government office",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF92400E),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// ---------------------------------------------------------------- Expiry overview

@Composable
fun ExpiryOverviewScreen(
    state: BanglaIdUiState,
    onRenewCard: (String) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.language
    val sorted = remember(state.walletCards, state.cardExpiryMillis) {
        state.walletCards.sortedWith(
            compareBy<WalletCard> { state.cardExpiryMillis[it.id] == null }
                .thenBy { state.cardExpiryMillis[it.id] ?: Long.MAX_VALUE }
        )
    }
    val warningCount = sorted.count { card ->
        val days = state.daysToCardExpiry(card.id)
        days != null && days <= 60
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = BilingualText("সব কার্ডের মেয়াদ", "All Card Expiry Dates"),
            language = lang,
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = if (lang == AppLanguage.BENGALI)
                        "ড্রাইভিং লাইসেন্সসহ সব কার্ডের মেয়াদ শেষের তারিখ এক জায়গায়"
                    else "Expiry dates of all cards, including your driving licence, in one place",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (warningCount > 0) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CrimsonSoftContainer,
                        modifier = Modifier.fillMaxWidth().testTag("expiry_warning_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = CrimsonDeep)
                            Text(
                                text = if (lang == AppLanguage.BENGALI)
                                    "${bnNum(warningCount)}টি কার্ডের মেয়াদ শেষ হতে চলেছে — সময়মতো রিনিউ করুন"
                                else "$warningCount card(s) expiring soon — renew in time",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CrimsonDeep,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            items(sorted, key = { it.id }) { card ->
                val expiryMillis = state.cardExpiryMillis[card.id]
                val days = state.daysToCardExpiry(card.id)
                val isWarning = days != null && days <= 60
                val canRenew = BanglaIdRepository.renewalOptions.containsKey(card.id)
                SovereignCard(modifier = Modifier.fillMaxWidth().testTag("expiry_card_${card.id}")) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(listOf(card.gradientStart, card.gradientEnd))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (card.category) {
                                        CardCategory.DRIVING_LICENSE -> Icons.Default.DirectionsCar
                                        CardCategory.EPASSPORT -> Icons.Default.Flight
                                        CardCategory.HEALTH -> Icons.Default.Favorite
                                        CardCategory.KRISHOK -> Icons.Default.Agriculture
                                        CardCategory.FAMILY -> Icons.Default.Groups
                                        CardCategory.STUDENT -> Icons.Default.School
                                        CardCategory.TRADE_LICENSE -> Icons.Default.Store
                                        CardCategory.BIRTH_CERTIFICATE -> Icons.Default.Description
                                    },
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = card.title.primary(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = card.issuer.primary(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusPill(
                                label = daysLabel(days, lang),
                                containerColor = when {
                                    days == null -> EmeraldSoftContainer
                                    isWarning -> CrimsonSoftContainer
                                    else -> EmeraldSoftContainer
                                },
                                contentColor = if (isWarning) CrimsonDeep else BangladeshGreen
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (lang == AppLanguage.BENGALI) "মেয়াদ শেষ" else "Expires",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = expiryMillis?.let { formatExpiryDate(it).primary(lang) }
                                        ?: card.expiryDate.primary(lang),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isWarning) CrimsonDeep else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (canRenew) {
                                Button(
                                    onClick = { onRenewCard(card.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isWarning) CrimsonDeep else BangladeshGreen
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("renew_btn_${card.id}")
                                ) {
                                    Icon(Icons.Default.Autorenew, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (lang == AppLanguage.BENGALI) "রিনিউ করুন" else "Renew")
                                }
                            }
                        }
                        if (days != null && days in 0..365) {
                            LinearProgressIndicator(
                                progress = { (days / 365f).coerceIn(0.02f, 1f) },
                                color = if (isWarning) CrimsonDeep else EmeraldMint,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }
            item { DemoNote(lang) }
        }
    }
}

// ---------------------------------------------------------------- Pending work

@Composable
fun PendingWorkScreen(
    state: BanglaIdUiState,
    onBack: () -> Unit
) {
    val lang = state.language
    var selected by remember { mutableStateOf<PendingWorkItem?>(null) }
    // keep detail in sync after renew etc.
    val selectedLive = selected?.let { sel -> state.pendingWork.find { it.id == sel.id } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = BilingualText("পেন্ডিং কাজের আপডেট", "Pending Work Updates"),
            language = lang,
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = BottleGreenDeep,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Link, contentDescription = null, tint = SovereignGoldLight)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (lang == AppLanguage.BENGALI) "NID যুক্ত" else "NID Connected",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (lang == AppLanguage.BENGALI)
                                    "সব দপ্তরে আপনার পেন্ডিং কাজ ও আপডেট এক জায়গায়"
                                else "Your pending work and updates from every office, in one place",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFA7F3D0)
                            )
                        }
                        StatusPill(
                            label = if (lang == AppLanguage.BENGALI)
                                "${bnNum(state.pendingWorkActiveCount)}টি চলমান"
                            else "${state.pendingWorkActiveCount} active",
                            containerColor = Color.White.copy(alpha = 0.18f),
                            contentColor = PureWhite
                        )
                    }
                }
            }

            items(state.pendingWork, key = { it.id }) { item ->
                SovereignCard(
                    modifier = Modifier.fillMaxWidth().testTag("pending_work_${item.id}"),
                    onClick = { selected = item }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.office.primary(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BangladeshGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.title.primary(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = item.trackingNumber,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusPill(
                                label = item.statusLabel.primary(lang),
                                containerColor = if (item.status == PendingWorkStatus.COMPLETED)
                                    EmeraldSoftContainer else AmberSoft,
                                contentColor = if (item.status == PendingWorkStatus.COMPLETED)
                                    BangladeshGreen else AmberWarning
                            )
                        }
                        LinearProgressIndicator(
                            progress = { item.progress.coerceIn(0f, 1f) },
                            color = if (item.status == PendingWorkStatus.COMPLETED) EmeraldMint else BangladeshGreen,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.lastUpdateLabel.primary(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (lang == AppLanguage.BENGALI) "বিস্তারিত" else "Details",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BangladeshGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = BangladeshGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Updates feed across all offices
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (lang == AppLanguage.BENGALI) "সর্বশেষ আপডেট" else "Latest Updates",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            val feed = state.pendingWork.flatMap { item ->
                item.updates.map { item to it }
            }
            items(feed, key = { it.second.id }) { (item, update) ->
                SovereignCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape)
                                .background(EmeraldSoftContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = BangladeshGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = update.title.primary(lang),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = update.body.primary(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${item.office.primary(lang)} • ${update.timeLabel.primary(lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BangladeshGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
            item { DemoNote(lang) }
        }
    }

    selectedLive?.let { item ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(item.title.primary(lang), fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${item.office.primary(lang)} • ${item.trackingNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(item.submittedLabel.primary(lang), style = MaterialTheme.typography.bodySmall)
                            Text(item.lastUpdateLabel.primary(lang), style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { item.progress.coerceIn(0f, 1f) },
                                color = BangladeshGreen,
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                            )
                            Text(
                                text = item.statusLabel.primary(lang),
                                style = MaterialTheme.typography.labelLarge,
                                color = BangladeshGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (lang == AppLanguage.BENGALI) "পরবর্তী ধাপ" else "Next step",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(item.nextStep.primary(lang), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    item {
                        Text(
                            text = if (lang == AppLanguage.BENGALI) "আপডেটের ইতিহাস" else "Update timeline",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(item.updates, key = { it.id }) { update ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier.padding(top = 5.dp).size(10.dp)
                                    .clip(CircleShape).background(EmeraldMint)
                            )
                            Column {
                                Text(update.title.primary(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold)
                                Text(update.body.primary(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(update.timeLabel.primary(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BangladeshGreen)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selected = null }) {
                    Text(if (lang == AppLanguage.BENGALI) "বন্ধ করুন" else "Close")
                }
            }
        )
    }
}

// ---------------------------------------------------------------- Renew

@Composable
fun RenewCardScreen(
    state: BanglaIdUiState,
    cardId: String,
    onRenew: (String) -> Long?,
    onAuthInProgressChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.language
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val card = state.walletCards.find { it.id == cardId }
    val option = BanglaIdRepository.renewalOptions[cardId]
    var processing by remember { mutableStateOf(false) }
    var renewedExpiry by remember { mutableStateOf<Long?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = BilingualText("অ্যাপ থেকেই রিনিউ", "Renew from the App"),
            language = lang,
            onBack = onBack
        )
        if (card == null || option == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (lang == AppLanguage.BENGALI)
                        "এই কার্ডটি রিনিউ করা যায় না" else "This card cannot be renewed",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            return@Column
        }

        val currentExpiry = state.cardExpiryMillis[cardId]
        val days = state.daysToCardExpiry(cardId)
        val newExpiryPreview = remember(currentExpiry) {
            val base = maxOf(currentExpiry ?: System.currentTimeMillis(), System.currentTimeMillis())
            java.util.Calendar.getInstance().apply {
                timeInMillis = base
                add(java.util.Calendar.YEAR, option.validityYears)
            }.timeInMillis
        }

        fun doRenew() {
            processing = true
            errorText = null
            scope.launch {
                delay(1600)
                val result = onRenew(cardId)
                processing = false
                if (result != null) {
                    renewedExpiry = result
                } else {
                    errorText = if (lang == AppLanguage.BENGALI)
                        "ব্যালেন্স যথেষ্ট নয় বা রিনিউ করা যায়নি"
                    else "Insufficient balance or renewal failed"
                }
            }
        }

        fun confirmAndRenew() {
            if (!state.biometricEnabled) {
                doRenew()
                return
            }
            val activity = context as? Activity
            if (activity == null) {
                doRenew()
                return
            }
            onAuthInProgressChange(true)
            BiometricAuth.authenticate(
                activity = activity,
                language = lang,
                title = BilingualText("রিনিউ নিশ্চিত করুন", "Confirm renewal"),
                subtitle = BilingualText(
                    "ফিঙ্গারপ্রিন্ট/PIN দিয়ে রিনিউ অনুমোদন করুন",
                    "Approve renewal with fingerprint/PIN"
                ),
                onSuccess = {
                    onAuthInProgressChange(false)
                    doRenew()
                },
                onError = { message, isCancellation ->
                    onAuthInProgressChange(false)
                    if (!isCancellation) {
                        Toast.makeText(context, message.primary(lang), Toast.LENGTH_LONG).show()
                    }
                }
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                // Card header in its own gradient
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(card.gradientStart, card.gradientEnd)))
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = card.title.primary(lang),
                                style = MaterialTheme.typography.headlineSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = card.cardNumber,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = card.issuer.primary(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }

            if (renewedExpiry != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmeraldSoftContainer,
                        modifier = Modifier.fillMaxWidth().testTag("renew_success")
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = BangladeshGreen,
                                modifier = Modifier.size(52.dp)
                            )
                            Text(
                                text = if (lang == AppLanguage.BENGALI) "রিনিউ সফল ✓" else "Renewal Successful ✓",
                                style = MaterialTheme.typography.titleLarge,
                                color = BangladeshGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (lang == AppLanguage.BENGALI)
                                    "নতুন মেয়াদ ${formatExpiryDate(renewedExpiry!!).bn} পর্যন্ত"
                                else "Now valid until ${formatExpiryDate(renewedExpiry!!).en}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = InkDeepGreen
                            )
                            Text(
                                text = if (lang == AppLanguage.BENGALI)
                                    "পেন্ডিং কাজের তালিকাতেও আপডেট হয়ে গেছে"
                                else "Pending-work list has been updated too",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMutedGreen
                            )
                            Button(
                                onClick = onBack,
                                colors = ButtonDefaults.buttonColors(containerColor = BangladeshGreen),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(if (lang == AppLanguage.BENGALI) "ঠিক আছে" else "Done")
                            }
                        }
                    }
                }
            } else {
                item {
                    SovereignCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RenewRow(
                                label = if (lang == AppLanguage.BENGALI) "বর্তমান মেয়াদ শেষ" else "Current expiry",
                                value = currentExpiry?.let { formatExpiryDate(it).primary(lang) }
                                    ?: card.expiryDate.primary(lang),
                                sub = daysLabel(days, lang),
                                valueColor = if (days != null && days <= 60) CrimsonDeep
                                    else MaterialTheme.colorScheme.onSurface
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            RenewRow(
                                label = if (lang == AppLanguage.BENGALI) "রিনিউ ফি" else "Renewal fee",
                                value = if (option.feeBdt == 0)
                                    (if (lang == AppLanguage.BENGALI) "বিনামূল্যে" else "Free")
                                else formatBdt(option.feeBdt, lang),
                                sub = if (lang == AppLanguage.BENGALI)
                                    "ব্যালেন্স: ${formatBdt(state.allowanceBalanceBdt, lang)}"
                                else "Balance: ${formatBdt(state.allowanceBalanceBdt, lang)}"
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            RenewRow(
                                label = if (lang == AppLanguage.BENGALI) "নতুন মেয়াদ" else "New validity",
                                value = formatExpiryDate(newExpiryPreview).primary(lang),
                                sub = if (lang == AppLanguage.BENGALI)
                                    "${bnNum(option.validityYears)} বছর • ${option.office.bn}"
                                else "${option.validityYears} year(s) • ${option.office.en}",
                                valueColor = BangladeshGreen
                            )
                        }
                    }
                }

                if (errorText != null) {
                    item {
                        Text(
                            text = errorText!!,
                            color = CrimsonDeep,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                item {
                    Button(
                        onClick = { confirmAndRenew() },
                        enabled = !processing,
                        colors = ButtonDefaults.buttonColors(containerColor = BangladeshGreen),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(56.dp).testTag("renew_confirm_btn")
                    ) {
                        if (processing) {
                            CircularProgressIndicator(
                                color = PureWhite,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                if (lang == AppLanguage.BENGALI) "রিনিউ হচ্ছে…" else "Renewing…",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(
                                if (state.biometricEnabled) Icons.Default.Fingerprint else Icons.Default.Autorenew,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    state.biometricEnabled && lang == AppLanguage.BENGALI ->
                                        "ফিঙ্গারপ্রিন্ট দিয়ে রিনিউ করুন"
                                    state.biometricEnabled -> "Renew with Fingerprint"
                                    lang == AppLanguage.BENGALI -> "রিনিউ নিশ্চিত করুন"
                                    else -> "Confirm Renewal"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            item { DemoNote(lang) }
        }
    }
}

@Composable
private fun RenewRow(
    label: String,
    value: String,
    sub: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(sub, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
