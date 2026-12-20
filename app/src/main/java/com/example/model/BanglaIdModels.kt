package com.example.model

import androidx.compose.ui.graphics.Color

enum class AppLanguage {
    BENGALI,
    ENGLISH
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class BilingualText(
    val bn: String,
    val en: String
) {
    fun primary(lang: AppLanguage): String = if (lang == AppLanguage.BENGALI) bn else en
    fun secondary(lang: AppLanguage): String = if (lang == AppLanguage.BENGALI) en else bn
}

data class CitizenProfile(
    val nameBn: String,
    val nameEn: String,
    val fatherNameBn: String,
    val fatherNameEn: String,
    val motherNameBn: String,
    val motherNameEn: String,
    val nidNumber: String,
    val smartIdNumber: String,
    val dobBn: String,
    val dobEn: String,
    val bloodGroup: String,
    val addressBn: String,
    val addressEn: String,
    val voterAreaBn: String,
    val voterAreaEn: String,
    val issueDateEn: String,
    val expiryDateBn: String,
    val expiryDateEn: String,
    val daysToExpiry: Int,
    val mobileNumber: String,
    val verificationHash: String
)

enum class CardCategory {
    FAMILY,
    KRISHOK,
    HEALTH,
    STUDENT,
    DRIVING_LICENSE,
    EPASSPORT,
    BIRTH_CERTIFICATE,
    TRADE_LICENSE
}

enum class CardStatus {
    ACTIVE,
    VERIFIED,
    EXPIRING_SOON
}

data class CardTransaction(
    val id: String,
    val title: BilingualText,
    val subtitle: BilingualText,
    val date: BilingualText,
    val amount: String,
    val isCredit: Boolean
)

data class WalletCard(
    val id: String,
    val category: CardCategory,
    val title: BilingualText,
    val issuer: BilingualText,
    val cardNumber: String,
    val status: CardStatus,
    val statusLabel: BilingualText,
    val balanceOrHighlightLabel: BilingualText,
    val balanceOrHighlightValue: BilingualText,
    val expiryDate: BilingualText,
    val gradientStart: Color,
    val gradientEnd: Color,
    val accentColor: Color,
    val details: List<Pair<BilingualText, BilingualText>>,
    val transactions: List<CardTransaction>
)

enum class MinistryId {
    ALL,
    HEALTH,
    AGRICULTURE,
    EDUCATION,
    HOME_AFFAIRS,
    FINANCE,
    ICT,
    LAND,
    TRANSPORT
}

data class MinistryInfo(
    val id: MinistryId,
    val name: BilingualText,
    val shortName: BilingualText,
    val accentColor: Color
)

data class GovService(
    val id: String,
    val ministryId: MinistryId,
    val title: BilingualText,
    val description: BilingualText,
    val fee: BilingualText,
    val processingTime: BilingualText,
    val isInstant: Boolean = false
)

enum class ApplicationStage {
    SUBMITTED,
    UNDER_REVIEW,
    APPROVED,
    READY_FOR_DOWNLOAD
}

data class ServiceApplication(
    val id: String,
    val trackingNumber: String,
    val serviceTitle: BilingualText,
    val ministryName: BilingualText,
    val submittedDate: BilingualText,
    val stage: ApplicationStage,
    val stageLabel: BilingualText,
    val progress: Float
)

data class SharedDataField(
    val label: BilingualText,
    val previewValue: String,
    val isSensitive: Boolean = false
)

enum class ApprovalStatus {
    PENDING,
    APPROVED,
    DENIED
}

data class ApprovalRequest(
    val id: String,
    val organizationBn: String,
    val organizationEn: String,
    val categoryTag: BilingualText,
    val purpose: BilingualText,
    val requestedAt: BilingualText,
    val expiresIn: BilingualText,
    val verifiedEntityCode: String,
    val accentColor: Color,
    val fields: List<SharedDataField>,
    val status: ApprovalStatus = ApprovalStatus.PENDING
)

data class AuditLogEntry(
    val id: String,
    val referenceId: String,
    val organizationBn: String,
    val organizationEn: String,
    val purpose: BilingualText,
    val actionStatus: ApprovalStatus,
    val timestamp: BilingualText,
    val sharedFieldsSummary: BilingualText
)

enum class NotificationType {
    EXPIRY_ALERT,
    ALLOWANCE_CREDITED,
    APPROVAL_SECURITY,
    SERVICE_UPDATE
}

data class AppNotification(
    val id: String,
    val type: NotificationType,
    val title: BilingualText,
    val body: BilingualText,
    val timeAgo: BilingualText,
    val isRead: Boolean = false,
    val badgeText: BilingualText? = null
)

enum class PaymentCategory {
    GOVT_FEE,
    UTILITY_BILL,
    ALLOWANCE
}

data class PendingBill(
    val id: String,
    val category: PaymentCategory,
    val title: BilingualText,
    val provider: BilingualText,
    val referenceNo: String,
    val amountBdt: Int,
    val dueDate: BilingualText,
    val isPaid: Boolean = false
)

data class PaymentTransaction(
    val id: String,
    val category: PaymentCategory,
    val title: BilingualText,
    val subtitle: BilingualText,
    val date: BilingualText,
    val amountBdt: Int,
    val isCredit: Boolean,
    val receiptNo: String
)

data class ConnectedDevice(
    val id: String,
    val name: String,
    val location: BilingualText,
    val lastActive: BilingualText,
    val isCurrentDevice: Boolean
)

// ---- v1.2: Family, Card Share, QR Verify (demo data only) ----

enum class FamilyRelation {
    MOTHER, FATHER, SPOUSE, SON, DAUGHTER, BROTHER, SISTER, OTHER
}

data class FamilyMember(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val relation: FamilyRelation,
    val idNumber: String,
    val dobEn: String,
    val bloodGroup: String,
    val isVerified: Boolean = true
)

enum class SharePermission {
    VERIFY_ONLY, VIEW_ONLY, FULL_DETAILS
}

data class CardShare(
    val id: String,
    val cardId: String,
    val cardTitleBn: String,
    val cardTitleEn: String,
    val recipientName: String,
    val permission: SharePermission,
    val shareCode: String,
    val validityDays: Int,
    val createdAtMillis: Long,
    val isRevoked: Boolean = false
)

data class VerifiedPerson(
    val nameBn: String,
    val nameEn: String,
    val nidMasked: String,
    val dobEn: String,
    val bloodGroup: String,
    val addressBn: String,
    val addressEn: String,
    val verificationCode: String,
    val sourceLabel: BilingualText
)

data class VerificationRecord(
    val id: String,
    val code: String,
    val personNameBn: String,
    val personNameEn: String,
    val success: Boolean,
    val timeLabel: BilingualText
)

// ---- v1.4: card expiry, pending work across offices, in-app renew (demo) ----

enum class PendingWorkStatus {
    IN_PROGRESS, WAITING, PRINTING, READY, COMPLETED
}

data class PendingWorkUpdate(
    val id: String,
    val title: BilingualText,
    val body: BilingualText,
    val timeLabel: BilingualText
)

data class PendingWorkItem(
    val id: String,
    val office: BilingualText,
    val title: BilingualText,
    val trackingNumber: String,
    val relatedCardId: String? = null,
    val status: PendingWorkStatus,
    val statusLabel: BilingualText,
    val progress: Float,
    val submittedLabel: BilingualText,
    val lastUpdateLabel: BilingualText,
    val nextStep: BilingualText,
    val updates: List<PendingWorkUpdate> = emptyList()
)

data class RenewalOption(
    val cardId: String,
    val feeBdt: Int,
    val validityYears: Int,
    val office: BilingualText
)
