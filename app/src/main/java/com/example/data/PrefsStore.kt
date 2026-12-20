package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AppLanguage
import com.example.model.ApprovalStatus
import com.example.model.AuditLogEntry
import com.example.model.BilingualText
import com.example.model.CardShare
import com.example.model.FamilyMember
import com.example.model.FamilyRelation
import com.example.model.PendingWorkItem
import com.example.model.PendingWorkStatus
import com.example.model.PendingWorkUpdate
import com.example.model.SharePermission
import com.example.model.ThemeMode
import com.example.model.VerificationRecord
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local persistence for user choices so they survive app restart.
 * Demo data only — stored in private SharedPreferences.
 */
class PrefsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("banglaid_prefs", Context.MODE_PRIVATE)

    fun loadLanguage(): AppLanguage =
        runCatching { AppLanguage.valueOf(prefs.getString(KEY_LANGUAGE, AppLanguage.BENGALI.name)!!) }
            .getOrDefault(AppLanguage.BENGALI)

    fun saveLanguage(language: AppLanguage) =
        prefs.edit().putString(KEY_LANGUAGE, language.name).apply()

    fun loadThemeMode(): ThemeMode =
        runCatching { ThemeMode.valueOf(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)!!) }
            .getOrDefault(ThemeMode.SYSTEM)

    fun saveThemeMode(mode: ThemeMode) =
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()

    fun loadOnboarded(): Boolean = prefs.getBoolean(KEY_ONBOARDED, false)

    fun saveOnboarded(value: Boolean) = prefs.edit().putBoolean(KEY_ONBOARDED, value).apply()

    fun loadBoolean(key: String, default: Boolean): Boolean = prefs.getBoolean(key, default)

    fun saveBoolean(key: String, value: Boolean) = prefs.edit().putBoolean(key, value).apply()

    fun loadInt(key: String, default: Int): Int = prefs.getInt(key, default)

    fun saveInt(key: String, value: Int) = prefs.edit().putInt(key, value).apply()

    fun loadLong(key: String, default: Long): Long = prefs.getLong(key, default)

    fun saveLong(key: String, value: Long) = prefs.edit().putLong(key, value).apply()

    /** approval request id -> decided status name */
    fun loadApprovalStatuses(): Map<String, ApprovalStatus> {
        val raw = prefs.getString(KEY_APPROVAL_STATUSES, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { id ->
                    runCatching { ApprovalStatus.valueOf(obj.getString(id)) }
                        .getOrNull()?.let { put(id, it) }
                }
            }
        }.getOrDefault(emptyMap())
    }

    fun saveApprovalStatuses(statuses: Map<String, ApprovalStatus>) {
        val obj = JSONObject()
        statuses.forEach { (id, status) -> obj.put(id, status.name) }
        prefs.edit().putString(KEY_APPROVAL_STATUSES, obj.toString()).apply()
    }

    fun loadAuditLogs(): List<AuditLogEntry>? {
        val raw = prefs.getString(KEY_AUDIT_LOGS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                AuditLogEntry(
                    id = o.getString("id"),
                    referenceId = o.getString("ref"),
                    organizationBn = o.getString("orgBn"),
                    organizationEn = o.getString("orgEn"),
                    purpose = BilingualText(o.getString("purposeBn"), o.getString("purposeEn")),
                    actionStatus = runCatching { ApprovalStatus.valueOf(o.getString("status")) }
                        .getOrDefault(ApprovalStatus.PENDING),
                    timestamp = BilingualText(o.getString("timeBn"), o.getString("timeEn")),
                    sharedFieldsSummary = BilingualText(o.getString("fieldsBn"), o.getString("fieldsEn"))
                )
            }
        }.getOrNull()
    }

    fun saveAuditLogs(logs: List<AuditLogEntry>) {
        val arr = JSONArray()
        logs.forEach { log ->
            arr.put(
                JSONObject()
                    .put("id", log.id)
                    .put("ref", log.referenceId)
                    .put("orgBn", log.organizationBn)
                    .put("orgEn", log.organizationEn)
                    .put("purposeBn", log.purpose.bn)
                    .put("purposeEn", log.purpose.en)
                    .put("status", log.actionStatus.name)
                    .put("timeBn", log.timestamp.bn)
                    .put("timeEn", log.timestamp.en)
                    .put("fieldsBn", log.sharedFieldsSummary.bn)
                    .put("fieldsEn", log.sharedFieldsSummary.en)
            )
        }
        prefs.edit().putString(KEY_AUDIT_LOGS, arr.toString()).apply()
    }

    fun loadStringList(key: String): List<String> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { arr.getString(it) }
        }.getOrDefault(emptyList())
    }

    fun saveStringList(key: String, values: List<String>) {
        val arr = JSONArray()
        values.forEach { arr.put(it) }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    // ---- v1.2: family members, card shares, verification history ----

    fun loadFamilyMembers(): List<FamilyMember>? {
        val raw = prefs.getString(KEY_FAMILY_MEMBERS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                FamilyMember(
                    id = o.getString("id"),
                    nameBn = o.getString("nameBn"),
                    nameEn = o.getString("nameEn"),
                    relation = runCatching { FamilyRelation.valueOf(o.getString("relation")) }
                        .getOrDefault(FamilyRelation.OTHER),
                    idNumber = o.getString("idNumber"),
                    dobEn = o.optString("dobEn", ""),
                    bloodGroup = o.optString("bloodGroup", ""),
                    isVerified = o.optBoolean("isVerified", true)
                )
            }
        }.getOrNull()
    }

    fun saveFamilyMembers(members: List<FamilyMember>) {
        val arr = JSONArray()
        members.forEach { m ->
            arr.put(
                JSONObject()
                    .put("id", m.id).put("nameBn", m.nameBn).put("nameEn", m.nameEn)
                    .put("relation", m.relation.name).put("idNumber", m.idNumber)
                    .put("dobEn", m.dobEn).put("bloodGroup", m.bloodGroup)
                    .put("isVerified", m.isVerified)
            )
        }
        prefs.edit().putString(KEY_FAMILY_MEMBERS, arr.toString()).apply()
    }

    fun loadCardShares(): List<CardShare> {
        val raw = prefs.getString(KEY_CARD_SHARES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                CardShare(
                    id = o.getString("id"),
                    cardId = o.getString("cardId"),
                    cardTitleBn = o.getString("cardTitleBn"),
                    cardTitleEn = o.getString("cardTitleEn"),
                    recipientName = o.optString("recipientName", ""),
                    permission = runCatching { SharePermission.valueOf(o.getString("permission")) }
                        .getOrDefault(SharePermission.VIEW_ONLY),
                    shareCode = o.getString("shareCode"),
                    validityDays = o.optInt("validityDays", 7),
                    createdAtMillis = o.optLong("createdAtMillis", 0L),
                    isRevoked = o.optBoolean("isRevoked", false)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveCardShares(shares: List<CardShare>) {
        val arr = JSONArray()
        shares.forEach { sh ->
            arr.put(
                JSONObject()
                    .put("id", sh.id).put("cardId", sh.cardId)
                    .put("cardTitleBn", sh.cardTitleBn).put("cardTitleEn", sh.cardTitleEn)
                    .put("recipientName", sh.recipientName)
                    .put("permission", sh.permission.name).put("shareCode", sh.shareCode)
                    .put("validityDays", sh.validityDays)
                    .put("createdAtMillis", sh.createdAtMillis)
                    .put("isRevoked", sh.isRevoked)
            )
        }
        prefs.edit().putString(KEY_CARD_SHARES, arr.toString()).apply()
    }

    fun loadVerifications(): List<VerificationRecord> {
        val raw = prefs.getString(KEY_VERIFICATIONS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                VerificationRecord(
                    id = o.getString("id"),
                    code = o.getString("code"),
                    personNameBn = o.optString("nameBn", ""),
                    personNameEn = o.optString("nameEn", ""),
                    success = o.optBoolean("success", false),
                    timeLabel = BilingualText(o.optString("timeBn", ""), o.optString("timeEn", ""))
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveVerifications(records: List<VerificationRecord>) {
        val arr = JSONArray()
        records.take(20).forEach { r ->
            arr.put(
                JSONObject()
                    .put("id", r.id).put("code", r.code)
                    .put("nameBn", r.personNameBn).put("nameEn", r.personNameEn)
                    .put("success", r.success)
                    .put("timeBn", r.timeLabel.bn).put("timeEn", r.timeLabel.en)
            )
        }
        prefs.edit().putString(KEY_VERIFICATIONS, arr.toString()).apply()
    }


    // ---- v1.4: card expiry dates + pending work (demo, local only) ----

    /** cardId -> expiry epoch millis; absent = lifetime/permanent or not seeded yet. */
    fun loadCardExpiryMillis(): Map<String, Long>? {
        val raw = prefs.getString(KEY_CARD_EXPIRY, null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            buildMap { obj.keys().forEach { put(it, obj.getLong(it)) } }
        }.getOrNull()
    }

    fun saveCardExpiryMillis(expiries: Map<String, Long>) {
        val obj = JSONObject()
        expiries.forEach { (id, millis) -> obj.put(id, millis) }
        prefs.edit().putString(KEY_CARD_EXPIRY, obj.toString()).apply()
    }

    fun loadPendingWork(): List<PendingWorkItem>? {
        val raw = prefs.getString(KEY_PENDING_WORK, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val updArr = o.optJSONArray("updates") ?: JSONArray()
                PendingWorkItem(
                    id = o.getString("id"),
                    office = BilingualText(o.getString("officeBn"), o.getString("officeEn")),
                    title = BilingualText(o.getString("titleBn"), o.getString("titleEn")),
                    trackingNumber = o.optString("tracking", ""),
                    relatedCardId = o.optString("cardId", "").ifEmpty { null },
                    status = runCatching { PendingWorkStatus.valueOf(o.getString("status")) }
                        .getOrDefault(PendingWorkStatus.IN_PROGRESS),
                    statusLabel = BilingualText(o.getString("statusBn"), o.getString("statusEn")),
                    progress = o.optDouble("progress", 0.0).toFloat(),
                    submittedLabel = BilingualText(o.optString("subBn"), o.optString("subEn")),
                    lastUpdateLabel = BilingualText(o.optString("lastBn"), o.optString("lastEn")),
                    nextStep = BilingualText(o.optString("nextBn"), o.optString("nextEn")),
                    updates = List(updArr.length()) { j ->
                        val u = updArr.getJSONObject(j)
                        PendingWorkUpdate(
                            id = u.getString("id"),
                            title = BilingualText(u.getString("titleBn"), u.getString("titleEn")),
                            body = BilingualText(u.optString("bodyBn"), u.optString("bodyEn")),
                            timeLabel = BilingualText(u.optString("timeBn"), u.optString("timeEn"))
                        )
                    }
                )
            }
        }.getOrNull()
    }

    fun savePendingWork(items: List<PendingWorkItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            val updArr = JSONArray()
            item.updates.forEach { u ->
                updArr.put(JSONObject()
                    .put("id", u.id)
                    .put("titleBn", u.title.bn).put("titleEn", u.title.en)
                    .put("bodyBn", u.body.bn).put("bodyEn", u.body.en)
                    .put("timeBn", u.timeLabel.bn).put("timeEn", u.timeLabel.en))
            }
            arr.put(JSONObject()
                .put("id", item.id)
                .put("officeBn", item.office.bn).put("officeEn", item.office.en)
                .put("titleBn", item.title.bn).put("titleEn", item.title.en)
                .put("tracking", item.trackingNumber)
                .put("cardId", item.relatedCardId ?: "")
                .put("status", item.status.name)
                .put("statusBn", item.statusLabel.bn).put("statusEn", item.statusLabel.en)
                .put("progress", item.progress.toDouble())
                .put("subBn", item.submittedLabel.bn).put("subEn", item.submittedLabel.en)
                .put("lastBn", item.lastUpdateLabel.bn).put("lastEn", item.lastUpdateLabel.en)
                .put("nextBn", item.nextStep.bn).put("nextEn", item.nextStep.en)
                .put("updates", updArr))
        }
        prefs.edit().putString(KEY_PENDING_WORK, arr.toString()).apply()
    }

    companion object {
        const val KEY_LANGUAGE = "language"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_ONBOARDED = "onboarded"
        const val KEY_APPROVAL_STATUSES = "approval_statuses"
        const val KEY_AUDIT_LOGS = "audit_logs"
        const val KEY_FAVOURITE_SERVICES = "favourite_services"
        const val KEY_RECENT_SERVICES = "recent_services"
        const val KEY_BIOMETRIC = "biometric"
        // v1.3: real biometric lock is opt-in under a new key, so the old
        // display-only toggle (which defaulted to ON) never locks anyone out
        // on upgrade. It only turns on after a successful fingerprint/PIN test.
        const val KEY_BIOMETRIC_LOCK_V13 = "biometric_lock_v13"
        const val KEY_AUTO_LOCK_SECONDS = "auto_lock_seconds_v13"
        const val KEY_LAST_UNLOCK_AT = "last_unlock_at_v13"
        const val KEY_NFC = "nfc_sharing"
        const val KEY_PRIVACY_MASK = "privacy_mask"
        const val KEY_LOGIN_ALERTS = "login_alerts"
        const val KEY_BALANCE = "allowance_balance"
        const val KEY_PAID_BILLS = "paid_bills"
        const val KEY_FAMILY_MEMBERS = "family_members_v12"
        const val KEY_CARD_SHARES = "card_shares_v12"
        const val KEY_VERIFICATIONS = "verifications_v12"
        const val KEY_CARD_EXPIRY = "card_expiry_v14"
        const val KEY_PENDING_WORK = "pending_work_v14"
    }
}
