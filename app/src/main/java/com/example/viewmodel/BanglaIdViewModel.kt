package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.BanglaIdRepository
import com.example.data.PrefsStore
import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ApprovalBannerState(
    val message: BilingualText,
    val referenceId: String,
    val isApproved: Boolean
)

data class BanglaIdUiState(
    val isOnboarded: Boolean = false,
    val language: AppLanguage = AppLanguage.BENGALI,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val favouriteServiceIds: Set<String> = emptySet(),
    val recentServiceIds: List<String> = emptyList(),
    val profile: CitizenProfile = BanglaIdRepository.citizenProfile,
    val walletCards: List<WalletCard> = BanglaIdRepository.walletCards,
    val ministries: List<MinistryInfo> = BanglaIdRepository.ministries,
    val services: List<GovService> = BanglaIdRepository.govServices,
    val applications: List<ServiceApplication> = BanglaIdRepository.initialApplications,
    val approvalRequests: List<ApprovalRequest> = BanglaIdRepository.initialApprovalRequests,
    val auditLogs: List<AuditLogEntry> = BanglaIdRepository.initialAuditLogs,
    val notifications: List<AppNotification> = BanglaIdRepository.initialNotifications,
    val allowanceBalanceBdt: Int = 24850,
    val pendingBills: List<PendingBill> = BanglaIdRepository.initialPendingBills,
    val paymentTransactions: List<PaymentTransaction> = BanglaIdRepository.initialPaymentTransactions,
    val connectedDevices: List<ConnectedDevice> = BanglaIdRepository.initialDevices,
    // v1.3 real biometric lock: OFF until the user turns it on in Profile
    // and passes a fingerprint/PIN test.
    val biometricEnabled: Boolean = false,
    val autoLockSeconds: Int = 60,
    val lastUnlockAtMillis: Long = 0L,
    val nfcSharingEnabled: Boolean = true,
    val privacyMaskNid: Boolean = false,
    val loginAlertsEnabled: Boolean = true,
    val latestApprovalBanner: ApprovalBannerState? = null,
    val simulatedExtraIndex: Int = 0,
    val familyMembers: List<FamilyMember> = BanglaIdRepository.defaultFamilyMembers,
    val cardShares: List<CardShare> = emptyList(),
    val verificationHistory: List<VerificationRecord> = emptyList(),
    val lastVerifiedPerson: VerifiedPerson? = null,
    val lastVerificationFailedCode: String? = null,
    // v1.4: card expiry (epoch millis per card), pending work, renew
    val cardExpiryMillis: Map<String, Long> = emptyMap(),
    val pendingWork: List<PendingWorkItem> = BanglaIdRepository.defaultPendingWork
) {
    fun expiryMillisFor(cardId: String): Long? = cardExpiryMillis[cardId]

    fun daysToCardExpiry(cardId: String): Int? =
        cardExpiryMillis[cardId]?.let { daysBetweenNowAnd(it) }

    val pendingWorkActiveCount: Int
        get() = pendingWork.count { it.status != PendingWorkStatus.COMPLETED }

    val pendingApprovalCount: Int
        get() = approvalRequests.count { it.status == ApprovalStatus.PENDING }

    val unreadNotificationCount: Int
        get() = notifications.count { !it.isRead }
}


private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

fun daysBetweenNowAnd(targetMillis: Long): Int {
    val startOfToday = java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
    }.timeInMillis
    val startOfTarget = java.util.Calendar.getInstance().apply {
        timeInMillis = targetMillis
        set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
    }.timeInMillis
    return ((startOfTarget - startOfToday) / DAY_MILLIS).toInt()
}

fun formatExpiryDate(millis: Long): BilingualText {
    val en = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH)
        .format(java.util.Date(millis))
    val bnMonths = listOf("জানুয়ারি","ফেব্রুয়ারি","মার্চ","এপ্রিল","মে","জুন","জুলাই","আগস্ট","সেপ্টেম্বর","অক্টোবর","নভেম্বর","ডিসেম্বর")
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = millis }
    val bnDigits = charArrayOf('০','১','২','৩','৪','৫','৬','৭','৮','৯')
    fun bnNum(n: Int) = n.toString().map { c -> if (c.isDigit()) bnDigits[c - '0'] else c }.joinToString("")
    val bn = "${bnNum(cal.get(java.util.Calendar.DAY_OF_MONTH))} ${bnMonths[cal.get(java.util.Calendar.MONTH)]} ${bnNum(cal.get(java.util.Calendar.YEAR))}"
    return BilingualText(bn, en)
}

fun applyExpiryToCard(card: WalletCard, expiryMillis: Long?): WalletCard {
    if (expiryMillis == null) return card
    val days = daysBetweenNowAnd(expiryMillis)
    val bnDigits = charArrayOf('০','১','২','৩','৪','৫','৬','৭','৮','৯')
    fun bnNum(n: Int) = n.toString().map { c -> if (c.isDigit()) bnDigits[c - '0'] else c }.joinToString("")
    val (status, label) = when {
        days < 0 -> CardStatus.EXPIRING_SOON to BilingualText("মেয়াদ শেষ", "Expired")
        days <= 60 -> CardStatus.EXPIRING_SOON to BilingualText("${bnNum(days)} দিনে মেয়াদ শেষ", "Expires in $days Days")
        else -> CardStatus.ACTIVE to BilingualText("সক্রিয়", "Active")
    }
    return card.copy(status = status, statusLabel = label, expiryDate = formatExpiryDate(expiryMillis))
}

class BanglaIdViewModel(
    private val prefs: PrefsStore? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(loadInitialState())

    private fun loadInitialState(): BanglaIdUiState {
        val base = BanglaIdUiState()
        val store = prefs ?: return base
        val statuses = store.loadApprovalStatuses()
        val seededExpiries = store.loadCardExpiryMillis() ?: run {
            val now = System.currentTimeMillis()
            val seeded = BanglaIdRepository.cardExpirySeedDays.entries
                .mapNotNull { (id, days) -> days?.let { id to (now + it * DAY_MILLIS) } }
                .toMap()
            store.saveCardExpiryMillis(seeded)
            seeded
        }
        val loadedPendingWork = store.loadPendingWork()
            ?: BanglaIdRepository.defaultPendingWork.also { store.savePendingWork(it) }
        val paidBillIds = store.loadStringList(PrefsStore.KEY_PAID_BILLS).toSet()
        return base.copy(
            isOnboarded = store.loadOnboarded(),
            language = store.loadLanguage(),
            themeMode = store.loadThemeMode(),
            approvalRequests = base.approvalRequests.map { req ->
                statuses[req.id]?.let { req.copy(status = it) } ?: req
            },
            auditLogs = store.loadAuditLogs() ?: base.auditLogs,
            favouriteServiceIds = store.loadStringList(PrefsStore.KEY_FAVOURITE_SERVICES).toSet(),
            recentServiceIds = store.loadStringList(PrefsStore.KEY_RECENT_SERVICES),
            biometricEnabled = store.loadBoolean(PrefsStore.KEY_BIOMETRIC_LOCK_V13, false),
            autoLockSeconds = store.loadInt(PrefsStore.KEY_AUTO_LOCK_SECONDS, base.autoLockSeconds),
            lastUnlockAtMillis = store.loadLong(PrefsStore.KEY_LAST_UNLOCK_AT, 0L),
            nfcSharingEnabled = store.loadBoolean(PrefsStore.KEY_NFC, base.nfcSharingEnabled),
            privacyMaskNid = store.loadBoolean(PrefsStore.KEY_PRIVACY_MASK, base.privacyMaskNid),
            loginAlertsEnabled = store.loadBoolean(PrefsStore.KEY_LOGIN_ALERTS, base.loginAlertsEnabled),
            allowanceBalanceBdt = store.loadInt(PrefsStore.KEY_BALANCE, base.allowanceBalanceBdt),
            pendingBills = base.pendingBills.map { bill ->
                if (bill.id in paidBillIds) bill.copy(isPaid = true) else bill
            },
            walletCards = base.walletCards.map { applyExpiryToCard(it, seededExpiries[it.id]) },
            cardExpiryMillis = seededExpiries,
            pendingWork = loadedPendingWork,
            familyMembers = store.loadFamilyMembers() ?: base.familyMembers,
            cardShares = store.loadCardShares(),
            verificationHistory = store.loadVerifications()
        )
    }

    private fun persistApprovals(state: BanglaIdUiState) {
        prefs?.saveApprovalStatuses(
            state.approvalRequests
                .filter { it.status != ApprovalStatus.PENDING }
                .associate { it.id to it.status }
        )
        prefs?.saveAuditLogs(state.auditLogs)
    }
    val uiState: StateFlow<BanglaIdUiState> = _uiState.asStateFlow()

    fun completeOnboarding() {
        prefs?.saveOnboarded(true)
        _uiState.update { it.copy(isOnboarded = true) }
    }

    fun replayOnboarding() {
        _uiState.update { it.copy(isOnboarded = false) }
    }

    fun toggleLanguage() {
        setLanguage(
            if (_uiState.value.language == AppLanguage.BENGALI) AppLanguage.ENGLISH
            else AppLanguage.BENGALI
        )
    }

    fun setLanguage(lang: AppLanguage) {
        prefs?.saveLanguage(lang)
        _uiState.update { it.copy(language = lang) }
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs?.saveThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun toggleFavouriteService(serviceId: String) {
        _uiState.update { state ->
            val updated = if (serviceId in state.favouriteServiceIds) {
                state.favouriteServiceIds - serviceId
            } else {
                state.favouriteServiceIds + serviceId
            }
            prefs?.saveStringList(PrefsStore.KEY_FAVOURITE_SERVICES, updated.toList())
            state.copy(favouriteServiceIds = updated)
        }
    }

    fun recordRecentService(serviceId: String) {
        _uiState.update { state ->
            val updated = (listOf(serviceId) + state.recentServiceIds.filterNot { it == serviceId })
                .take(6)
            prefs?.saveStringList(PrefsStore.KEY_RECENT_SERVICES, updated)
            state.copy(recentServiceIds = updated)
        }
    }

    /** Called only after a successful fingerprint/PIN test in Profile. */
    fun setBiometricEnabled(enabled: Boolean) {
        prefs?.saveBoolean(PrefsStore.KEY_BIOMETRIC_LOCK_V13, enabled)
        _uiState.update { it.copy(biometricEnabled = enabled) }
    }

    fun setAutoLockSeconds(seconds: Int) {
        prefs?.saveInt(PrefsStore.KEY_AUTO_LOCK_SECONDS, seconds)
        _uiState.update { it.copy(autoLockSeconds = seconds) }
    }

    fun recordUnlock() {
        val now = System.currentTimeMillis()
        prefs?.saveLong(PrefsStore.KEY_LAST_UNLOCK_AT, now)
        _uiState.update { it.copy(lastUnlockAtMillis = now) }
    }

    fun toggleNfcSharing() {
        val updated = !_uiState.value.nfcSharingEnabled
        prefs?.saveBoolean(PrefsStore.KEY_NFC, updated)
        _uiState.update { it.copy(nfcSharingEnabled = updated) }
    }

    fun togglePrivacyMask() {
        val updated = !_uiState.value.privacyMaskNid
        prefs?.saveBoolean(PrefsStore.KEY_PRIVACY_MASK, updated)
        _uiState.update { it.copy(privacyMaskNid = updated) }
    }

    fun toggleLoginAlerts() {
        val updated = !_uiState.value.loginAlertsEnabled
        prefs?.saveBoolean(PrefsStore.KEY_LOGIN_ALERTS, updated)
        _uiState.update { it.copy(loginAlertsEnabled = updated) }
    }

    fun approveRequest(requestId: String) {
        _uiState.update { state ->
            val target = state.approvalRequests.find { it.id == requestId } ?: return@update state
            val refId = "BID-LOG-${(91000..99999).random()}"
            val updatedRequests = state.approvalRequests.map {
                if (it.id == requestId) it.copy(status = ApprovalStatus.APPROVED) else it
            }
            val newAudit = AuditLogEntry(
                id = "aud_${System.currentTimeMillis()}",
                referenceId = refId,
                organizationBn = target.organizationBn,
                organizationEn = target.organizationEn,
                purpose = target.purpose,
                actionStatus = ApprovalStatus.APPROVED,
                timestamp = BilingualText("এইমাত্র • ডিজিটাল স্বাক্ষরিত", "Just now • Digitally Signed"),
                sharedFieldsSummary = BilingualText(
                    target.fields.joinToString(", ") { it.label.bn },
                    target.fields.joinToString(", ") { it.label.en }
                )
            )
            val newNotif = AppNotification(
                id = "not_${System.currentTimeMillis()}",
                type = NotificationType.APPROVAL_SECURITY,
                title = BilingualText(
                    "${target.organizationBn}-এ পরিচয় শেয়ার সম্পন্ন",
                    "Identity shared with ${target.organizationEn}"
                ),
                body = BilingualText(
                    "যাচাইকৃত তথ্য নিরাপদে শেয়ার করা হয়েছে। রেফারেন্স: $refId",
                    "Verified information shared securely. Ref: $refId"
                ),
                timeAgo = BilingualText("এইমাত্র", "Just now"),
                isRead = false,
                badgeText = BilingualText("যাচাইকৃত শেয়ার", "Verified Share")
            )
            state.copy(
                approvalRequests = updatedRequests,
                auditLogs = listOf(newAudit) + state.auditLogs,
                notifications = listOf(newNotif) + state.notifications,
                latestApprovalBanner = ApprovalBannerState(
                    message = BilingualText(
                        "যাচাইকৃত তথ্য নিরাপদে শেয়ার করা হয়েছে",
                        "Verified information shared securely"
                    ),
                    referenceId = refId,
                    isApproved = true
                )
            )
        }
        persistApprovals(_uiState.value)
    }

    fun denyRequest(requestId: String) {
        _uiState.update { state ->
            val target = state.approvalRequests.find { it.id == requestId } ?: return@update state
            val refId = "BID-BLK-${(11000..99999).random()}"
            val updatedRequests = state.approvalRequests.map {
                if (it.id == requestId) it.copy(status = ApprovalStatus.DENIED) else it
            }
            val newAudit = AuditLogEntry(
                id = "aud_${System.currentTimeMillis()}",
                referenceId = refId,
                organizationBn = target.organizationBn,
                organizationEn = target.organizationEn,
                purpose = target.purpose,
                actionStatus = ApprovalStatus.DENIED,
                timestamp = BilingualText("এইমাত্র • প্রত্যাখ্যাত", "Just now • Denied"),
                sharedFieldsSummary = BilingualText("কোনো তথ্য শেয়ার করা হয়নি", "No data shared")
            )
            state.copy(
                approvalRequests = updatedRequests,
                auditLogs = listOf(newAudit) + state.auditLogs,
                latestApprovalBanner = ApprovalBannerState(
                    message = BilingualText(
                        "অনুরোধটি নিরাপদে বাতিল করা হয়েছে",
                        "Request denied — no personal data was shared"
                    ),
                    referenceId = refId,
                    isApproved = false
                )
            )
        }
        persistApprovals(_uiState.value)
    }

    fun dismissApprovalBanner() {
        _uiState.update { it.copy(latestApprovalBanner = null) }
    }

    fun simulateIncomingApprovalRequest() {
        _uiState.update { state ->
            val extras = BanglaIdRepository.extraDemoRequests
            val template = extras[state.simulatedExtraIndex % extras.size]
            val newId = "${template.id}_${System.currentTimeMillis()}"
            val newReq = template.copy(id = newId, status = ApprovalStatus.PENDING)
            state.copy(
                approvalRequests = listOf(newReq) + state.approvalRequests,
                simulatedExtraIndex = state.simulatedExtraIndex + 1
            )
        }
    }

    fun submitServiceApplication(service: GovService) {
        recordRecentService(service.id)
        _uiState.update { state ->
            val ministry = state.ministries.find { it.id == service.ministryId }
            val tracking = "BD-${(100000..999999).random()}"
            val newApp = ServiceApplication(
                id = "app_${System.currentTimeMillis()}",
                trackingNumber = tracking,
                serviceTitle = service.title,
                ministryName = ministry?.name ?: BilingualText("বাংলাদেশ সরকার", "Govt. of Bangladesh"),
                submittedDate = BilingualText("আজ • ১৩ ডিসে ২০২৬", "Today • 13 Dec 2026"),
                stage = if (service.isInstant) ApplicationStage.READY_FOR_DOWNLOAD else ApplicationStage.SUBMITTED,
                stageLabel = if (service.isInstant) {
                    BilingualText("তাৎক্ষণিক প্রস্তুত", "Ready Instantly")
                } else {
                    BilingualText("আবেদন গৃহীত হয়েছে", "Application Submitted")
                },
                progress = if (service.isInstant) 1.0f else 0.3f
            )
            val notif = AppNotification(
                id = "not_srv_${System.currentTimeMillis()}",
                type = NotificationType.SERVICE_UPDATE,
                title = BilingualText("${service.title.bn} আবেদন সফল", "${service.title.en} Submitted"),
                body = BilingualText(
                    "ট্র্যাকিং নম্বর: $tracking। বাংলাআইডি দ্বারা স্বয়ংক্রিয়ভাবে যাচাইকৃত।",
                    "Tracking ID: $tracking. Auto-verified via BanglaID."
                ),
                timeAgo = BilingualText("এইমাত্র", "Just now"),
                isRead = false
            )
            state.copy(
                applications = listOf(newApp) + state.applications,
                notifications = listOf(notif) + state.notifications
            )
        }
    }

    fun payBill(billId: String) {
        _uiState.update { state ->
            val bill = state.pendingBills.find { it.id == billId && !it.isPaid } ?: return@update state
            val updatedBills = state.pendingBills.map {
                if (it.id == billId) it.copy(isPaid = true) else it
            }
            val receipt = "EKPAY-${(810000..999999).random()}"
            val newTx = PaymentTransaction(
                id = "pay_${System.currentTimeMillis()}",
                category = bill.category,
                title = bill.title,
                subtitle = BilingualText("ই-চালান পরিশোধিত • ${bill.provider.bn}", "Paid via EkPay • ${bill.provider.en}"),
                date = BilingualText("এইমাত্র", "Just now"),
                amountBdt = bill.amountBdt,
                isCredit = false,
                receiptNo = receipt
            )
            val newNotif = AppNotification(
                id = "not_pay_${System.currentTimeMillis()}",
                type = NotificationType.SERVICE_UPDATE,
                title = BilingualText("পেমেন্ট সফল: ৳ ${bill.amountBdt}", "Payment Successful: ৳ ${bill.amountBdt}"),
                body = BilingualText(
                    "${bill.title.bn} পরিশোধ সম্পন্ন। রসিদ নং: $receipt",
                    "${bill.title.en} paid successfully. Receipt: $receipt"
                ),
                timeAgo = BilingualText("এইমাত্র", "Just now"),
                isRead = false
            )
            state.copy(
                allowanceBalanceBdt = (state.allowanceBalanceBdt - bill.amountBdt).coerceAtLeast(0),
                pendingBills = updatedBills,
                paymentTransactions = listOf(newTx) + state.paymentTransactions,
                notifications = listOf(newNotif) + state.notifications
            )
        }
        prefs?.saveInt(PrefsStore.KEY_BALANCE, _uiState.value.allowanceBalanceBdt)
        prefs?.saveStringList(
            PrefsStore.KEY_PAID_BILLS,
            _uiState.value.pendingBills.filter { it.isPaid }.map { it.id }
        )
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isRead = true) })
        }
    }

    fun markNotificationRead(id: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map {
                    if (it.id == id) it.copy(isRead = true) else it
                }
            )
        }
    }

    fun revokeDevice(deviceId: String) {
        _uiState.update { state ->
            state.copy(
                connectedDevices = state.connectedDevices.filterNot { it.id == deviceId && !it.isCurrentDevice }
            )
        }
    }

    // ---- v1.2: Family ----

    fun addFamilyMember(
        name: String,
        relation: FamilyRelation,
        idNumber: String,
        dobEn: String,
        bloodGroup: String
    ) {
        val trimmedName = name.trim()
        val trimmedId = idNumber.trim()
        if (trimmedName.isEmpty() || trimmedId.isEmpty()) return
        val member = FamilyMember(
            id = "fam_${System.currentTimeMillis()}",
            nameBn = trimmedName,
            nameEn = trimmedName,
            relation = relation,
            idNumber = trimmedId,
            dobEn = dobEn.trim(),
            bloodGroup = bloodGroup.trim().uppercase(),
            isVerified = true
        )
        _uiState.update { it.copy(familyMembers = it.familyMembers + member) }
        prefs?.saveFamilyMembers(_uiState.value.familyMembers)
    }

    fun removeFamilyMember(memberId: String) {
        _uiState.update { state ->
            state.copy(familyMembers = state.familyMembers.filterNot { it.id == memberId })
        }
        prefs?.saveFamilyMembers(_uiState.value.familyMembers)
    }

    // ---- v1.2: Card share ----

    fun createCardShare(
        card: WalletCard,
        recipientName: String,
        permission: SharePermission,
        validityDays: Int
    ): CardShare {
        val code = "BID-SHARE-" + (100000..999999).random().toString()
        val share = CardShare(
            id = "share_${System.currentTimeMillis()}",
            cardId = card.id,
            cardTitleBn = card.title.bn,
            cardTitleEn = card.title.en,
            recipientName = recipientName.trim(),
            permission = permission,
            shareCode = code,
            validityDays = validityDays,
            createdAtMillis = System.currentTimeMillis()
        )
        _uiState.update { it.copy(cardShares = listOf(share) + it.cardShares) }
        prefs?.saveCardShares(_uiState.value.cardShares)
        return share
    }

    fun revokeCardShare(shareId: String) {
        _uiState.update { state ->
            state.copy(
                cardShares = state.cardShares.map {
                    if (it.id == shareId) it.copy(isRevoked = true) else it
                }
            )
        }
        prefs?.saveCardShares(_uiState.value.cardShares)
    }

    // ---- v1.2: QR verify (demo directory + family + own card shares) ----

    fun verifyCode(rawCode: String): Boolean {
        val code = rawCode.trim().uppercase().replace(" ", "")
        if (code.isEmpty()) return false
        val state = _uiState.value

        val fromDirectory = BanglaIdRepository.demoVerifyDirectory.firstOrNull {
            it.verificationCode.uppercase().replace(" ", "") == code
        }
        val fromFamily = state.familyMembers.firstOrNull { member ->
            val digits = member.idNumber.filter { it.isDigit() }
            code == digits || (code.length >= 5 && digits.endsWith(code))
        }?.let { member ->
            VerifiedPerson(
                nameBn = member.nameBn,
                nameEn = member.nameEn,
                nidMasked = "•••• •••• •••• " + member.idNumber.filter { it.isDigit() }.takeLast(5),
                dobEn = member.dobEn,
                bloodGroup = member.bloodGroup,
                addressBn = state.profile.addressBn,
                addressEn = state.profile.addressEn,
                verificationCode = code,
                sourceLabel = BilingualText("আপনার পরিবারের সদস্য", "Your family member")
            )
        }
        val fromShare = state.cardShares.firstOrNull {
            !it.isRevoked && it.shareCode.uppercase().replace(" ", "") == code
        }?.let { share ->
            VerifiedPerson(
                nameBn = state.profile.nameBn,
                nameEn = state.profile.nameEn,
                nidMasked = "1992 •••• •••• 34721",
                dobEn = state.profile.dobEn,
                bloodGroup = state.profile.bloodGroup,
                addressBn = share.cardTitleBn + " — শেয়ার কোড যাচাইকৃত",
                addressEn = share.cardTitleEn + " — share code verified",
                verificationCode = share.shareCode,
                sourceLabel = BilingualText("শেয়ার করা কার্ড", "Shared card")
            )
        }

        val person = fromDirectory ?: fromFamily ?: fromShare
        val record = VerificationRecord(
            id = "ver_${System.currentTimeMillis()}",
            code = rawCode.trim().uppercase(),
            personNameBn = person?.nameBn ?: "",
            personNameEn = person?.nameEn ?: "",
            success = person != null,
            timeLabel = BilingualText("এইমাত্র", "Just now")
        )
        _uiState.update {
            it.copy(
                lastVerifiedPerson = person,
                lastVerificationFailedCode = if (person == null) rawCode.trim().uppercase() else null,
                verificationHistory = (listOf(record) + it.verificationHistory).take(20)
            )
        }
        prefs?.saveVerifications(_uiState.value.verificationHistory)
        return person != null
    }

    fun clearVerificationResult() {
        _uiState.update { it.copy(lastVerifiedPerson = null, lastVerificationFailedCode = null) }
    }

    // ---- v1.4: renew a card from the app (demo) ----

    /** Extends the card expiry, updates pending work + notification. Returns new expiry millis or null. */
    fun renewCard(cardId: String): Long? {
        val option = BanglaIdRepository.renewalOptions[cardId] ?: return null
        val state = _uiState.value
        val card = state.walletCards.find { it.id == cardId } ?: return null
        if (option.feeBdt > state.allowanceBalanceBdt) return null
        val now = System.currentTimeMillis()
        val base = maxOf(state.cardExpiryMillis[cardId] ?: now, now)
        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = base
            add(java.util.Calendar.YEAR, option.validityYears)
        }
        val newExpiry = cal.timeInMillis
        val newExpiries = state.cardExpiryMillis + (cardId to newExpiry)
        val expiryText = formatExpiryDate(newExpiry)
        val update = PendingWorkUpdate(
            id = "wu_renew_${System.currentTimeMillis()}",
            title = BilingualText("রিনিউ সফল ✓", "Renewal successful ✓"),
            body = BilingualText(
                "${card.title.bn} নতুন মেয়াদ ${expiryText.bn} পর্যন্ত",
                "${card.title.en} now valid until ${expiryText.en}"
            ),
            timeLabel = BilingualText("এইমাত্র", "Just now")
        )
        val updatedPending = state.pendingWork.map { item ->
            if (item.relatedCardId == cardId && item.status != PendingWorkStatus.COMPLETED) {
                item.copy(
                    status = PendingWorkStatus.COMPLETED,
                    statusLabel = BilingualText("রিনিউ সম্পন্ন", "Renewal completed"),
                    progress = 1.0f,
                    lastUpdateLabel = BilingualText("শেষ আপডেট: এইমাত্র", "Last update: just now"),
                    nextStep = BilingualText("নতুন মেয়াদ কার্ডে আপডেট হয়েছে", "New validity updated on your card"),
                    updates = listOf(update) + item.updates
                )
            } else item
        }
        val notif = AppNotification(
            id = "not_renew_${System.currentTimeMillis()}",
            type = NotificationType.SERVICE_UPDATE,
            title = BilingualText("${card.title.bn} রিনিউ সফল", "${card.title.en} renewed"),
            body = BilingualText(
                "নতুন মেয়াদ ${expiryText.bn} পর্যন্ত। ফি ৳ ${option.feeBdt} (ডেমো)।",
                "Valid until ${expiryText.en}. Fee ৳ ${option.feeBdt} (demo)."
            ),
            timeAgo = BilingualText("এইমাত্র", "Just now"),
            isRead = false
        )
        _uiState.update {
            it.copy(
                walletCards = it.walletCards.map { c ->
                    if (c.id == cardId) applyExpiryToCard(c, newExpiry) else c
                },
                cardExpiryMillis = newExpiries,
                pendingWork = updatedPending,
                allowanceBalanceBdt = (it.allowanceBalanceBdt - option.feeBdt).coerceAtLeast(0),
                notifications = listOf(notif) + it.notifications
            )
        }
        prefs?.saveCardExpiryMillis(newExpiries)
        prefs?.savePendingWork(updatedPending)
        prefs?.saveInt(PrefsStore.KEY_BALANCE, _uiState.value.allowanceBalanceBdt)
        return newExpiry
    }
}
