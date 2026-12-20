package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.vector.ImageVector
import android.app.Activity
import android.content.Intent
import android.provider.Settings
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.security.BiometricAuth
import com.example.security.BiometricCapability
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.BanglaIdUiState

@Composable
fun ProfileSecurityScreen(
    state: BanglaIdUiState,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetBiometricEnabled: (Boolean) -> Unit,
    onSetAutoLockSeconds: (Int) -> Unit,
    onLockNow: () -> Unit,
    onAuthInProgressChange: (Boolean) -> Unit = {},
    onToggleNfc: () -> Unit,
    onTogglePrivacyMask: () -> Unit,
    onToggleLoginAlerts: () -> Unit,
    onRevokeDevice: (String) -> Unit,
    onReplayOnboarding: () -> Unit
) {
    val lang = state.language
    val context = LocalContext.current

    // ---- v1.3 real biometric lock ----
    var capability by remember { mutableStateOf(BiometricAuth.capability(context)) }
    var biometricError by remember { mutableStateOf<BilingualText?>(null) }
    var biometricBusy by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // Refresh after returning from phone Settings.
                capability = BiometricAuth.capability(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun requestBiometricToggle(enable: Boolean) {
        val activity = context as? Activity ?: return
        if (biometricBusy) return
        if (enable && !BiometricAuth.canUseLock(capability)) {
            biometricError = BiometricAuth.capabilityLabel(capability)
            return
        }
        biometricBusy = true
        onAuthInProgressChange(true)
        biometricError = null
        BiometricAuth.authenticate(
            activity = activity,
            language = lang,
            title = if (enable) {
                BilingualText("বায়োমেট্রিক লক চালু করুন", "Turn on biometric lock")
            } else {
                BilingualText("বায়োমেট্রিক লক বন্ধ করুন", "Turn off biometric lock")
            },
            subtitle = if (enable) {
                BilingualText(
                    "চালু করার আগে একবার ফিঙ্গারপ্রিন্ট/PIN দিয়ে প্রমাণ করুন",
                    "Prove it works once with fingerprint/PIN before turning on"
                )
            } else {
                BilingualText(
                    "বন্ধ করতে ফিঙ্গারপ্রিন্ট/PIN দিন",
                    "Fingerprint/PIN required to turn it off"
                )
            },
            onSuccess = {
                biometricBusy = false
                onAuthInProgressChange(false)
                onSetBiometricEnabled(enable)
            },
            onError = { message, isCancellation ->
                biometricBusy = false
                onAuthInProgressChange(false)
                if (!isCancellation) biometricError = message
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Citizen Profile Header
        item {
            Surface(
                color = BottleGreenDeep,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_citizen_photo_1797193529011),
                            contentDescription = stringResource(R.string.cd_citizen_portrait),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, SovereignGold, CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (lang == AppLanguage.BENGALI) state.profile.nameBn else state.profile.nameEn,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "NID: ${state.profile.nidNumber}",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = SovereignGoldLight
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            VerifiedGovPill(language = lang, darkSurface = true)
                        }
                    }

                    // Bilingual Language Switcher (Bangla Primary / English)
                    GlassSurfaceBox(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        fillAlpha = 0.13f
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.Translate, contentDescription = null, tint = Color(0xFF6EE7B7))
                                Column {
                                    Text(
                                        text = if (lang == AppLanguage.BENGALI) "অ্যাপের ভাষা" else "App Language",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (lang == AppLanguage.BENGALI) "বাংলা (প্রাথমিক) / English" else "English / বাংলা",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA7F3D0)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                LanguageTogglePill(
                                    text = "বাংলা",
                                    selected = lang == AppLanguage.BENGALI,
                                    onClick = { onSetLanguage(AppLanguage.BENGALI) },
                                    testTag = "profile_lang_bn"
                                )
                                LanguageTogglePill(
                                    text = "EN",
                                    selected = lang == AppLanguage.ENGLISH,
                                    onClick = { onSetLanguage(AppLanguage.ENGLISH) },
                                    testTag = "profile_lang_en"
                                )
                            }
                        }
                    }
                }
            }
        }

        // Security & Biometric Controls
        item {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeaderRow(
                    title = BilingualText("নিরাপত্তা ও বায়োমেট্রিক সেটিংস", "Security & Biometric Settings"),
                    language = lang
                )
                SovereignCard(shape = RoundedCornerShape(22.dp)) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        SecurityToggleRow(
                            icon = Icons.Default.Fingerprint,
                            title = BilingualText("বায়োমেট্রিক লক", "Biometric Lock"),
                            subtitle = BilingualText(
                                "অ্যাপ খুলতে ও পরিচয় শেয়ার অনুমোদনের আগে ফিঙ্গারপ্রিন্ট/PIN",
                                "Fingerprint/PIN to open the app and approve identity sharing"
                            ),
                            checked = state.biometricEnabled,
                            onCheckedChange = { enable -> requestBiometricToggle(enable) },
                            language = lang,
                            testTag = "switch_biometric"
                        )
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = BiometricAuth.capabilityLabel(capability).primary(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (BiometricAuth.canUseLock(capability)) {
                                    BangladeshGreen
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            biometricError?.let { error ->
                                Text(
                                    text = error.primary(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrimsonDeep
                                )
                            }
                            if (!BiometricAuth.canUseLock(capability)) {
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Settings.ACTION_SECURITY_SETTINGS)
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("biometric_open_settings")
                                ) {
                                    Icon(
                                        Icons.Default.Settings,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(7.dp))
                                    Text(
                                        BilingualText(
                                            "ফোনের Settings খুলুন",
                                            "Open phone Settings"
                                        ).primary(lang)
                                    )
                                }
                            }
                            if (state.biometricEnabled) {
                                Text(
                                    text = BilingualText(
                                        "অটো-লক: অ্যাপ ব্যাকগ্রাউন্ডে গেলে কখন আবার লক হবে",
                                        "Auto-lock: when to lock again after leaving the app"
                                    ).primary(lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        0 to BilingualText("সাথে সাথে", "Immediately"),
                                        60 to BilingualText("১ মিনিট", "1 minute"),
                                        300 to BilingualText("৫ মিনিট", "5 minutes")
                                    ).forEach { (seconds, label) ->
                                        val selected = state.autoLockSeconds == seconds
                                        Surface(
                                            onClick = { onSetAutoLockSeconds(seconds) },
                                            shape = RoundedCornerShape(50),
                                            color = if (selected) BangladeshGreen
                                                else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("auto_lock_$seconds")
                                        ) {
                                            Text(
                                                text = label.primary(lang),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) PureWhite
                                                    else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.SemiBold,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 9.dp)
                                            )
                                        }
                                    }
                                }
                                if (state.lastUnlockAtMillis > 0L) {
                                    val formatted = remember(state.lastUnlockAtMillis) {
                                        SimpleDateFormat(
                                            "dd MMM yyyy, hh:mm a",
                                            Locale.ENGLISH
                                        ).format(Date(state.lastUnlockAtMillis))
                                    }
                                    Text(
                                        text = BilingualText(
                                            "শেষ আনলক: $formatted",
                                            "Last unlocked: $formatted"
                                        ).primary(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(
                                    onClick = onLockNow,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        BangladeshGreen.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                        .testTag("lock_now_button")
                                ) {
                                    Icon(
                                        Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = BangladeshGreen,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(7.dp))
                                    Text(
                                        text = BilingualText(
                                            "এখনই লক করুন (টেস্ট)",
                                            "Lock now (test it)"
                                        ).primary(lang),
                                        color = BangladeshGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                        SecurityToggleRow(
                            icon = Icons.Default.Nfc,
                            title = BilingualText("এনএফসি ট্যাপ-টু-ভেরিফাই", "NFC Tap-to-Verify"),
                            subtitle = BilingualText("ই-গেট ও ব্যাংক কিয়স্কে স্পর্শহীন যাচাই", "Contactless identity presentation at kiosks"),
                            checked = state.nfcSharingEnabled,
                            onCheckedChange = { onToggleNfc() },
                            language = lang,
                            testTag = "switch_nfc"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                        SecurityToggleRow(
                            icon = Icons.Default.VisibilityOff,
                            title = BilingualText("হোম স্ক্রিনে এনআইডি মাস্ক", "Mask NID on Home Screen"),
                            subtitle = BilingualText("মাঝের সংখ্যাগুলো গোপন রাখুন", "Hide middle digits of NID in public"),
                            checked = state.privacyMaskNid,
                            onCheckedChange = { onTogglePrivacyMask() },
                            language = lang,
                            testTag = "switch_privacy_mask"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                        SecurityToggleRow(
                            icon = Icons.Default.NotificationsActive,
                            title = BilingualText("তাৎক্ষণিক লগইন সতর্কতা", "Instant Login Alerts"),
                            subtitle = BilingualText("নতুন ডিভাইস বা পোর্টালে লগইন করলে অ্যালার্ট", "Alert on every new portal or bank login"),
                            checked = state.loginAlertsEnabled,
                            onCheckedChange = { onToggleLoginAlerts() },
                            language = lang,
                            testTag = "switch_login_alerts"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DarkMode,
                                    contentDescription = null,
                                    tint = BangladeshGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column {
                                    Text(
                                        text = BilingualText("থিম মোড", "Theme Mode").primary(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = BilingualText(
                                            "সিস্টেম, লাইট বা ডার্ক — পছন্দ সংরক্ষিত থাকবে",
                                            "System, light or dark — your choice is saved"
                                        ).primary(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    ThemeMode.SYSTEM to BilingualText("সিস্টেম", "System"),
                                    ThemeMode.LIGHT to BilingualText("লাইট", "Light"),
                                    ThemeMode.DARK to BilingualText("ডার্ক", "Dark")
                                ).forEach { (mode, label) ->
                                    val selected = state.themeMode == mode
                                    Surface(
                                        onClick = { onSetThemeMode(mode) },
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) BangladeshGreen
                                            else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("theme_mode_${mode.name.lowercase()}")
                                    ) {
                                        Text(
                                            text = label.primary(lang),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) PureWhite
                                                else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 9.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Connected Devices
        item {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeaderRow(
                    title = BilingualText("সংযুক্ত ডিভাইসসমূহ", "Connected Devices"),
                    language = lang
                )
                SovereignCard(shape = RoundedCornerShape(22.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        state.connectedDevices.forEachIndexed { idx, device ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (device.isCurrentDevice) EmeraldSoftContainer else MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (device.name.contains("Portal")) Icons.Default.Language else Icons.Default.Smartphone,
                                        contentDescription = null,
                                        tint = if (device.isCurrentDevice) BangladeshGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = device.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${device.location.primary(lang)} • ${device.lastActive.primary(lang)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (device.isCurrentDevice) {
                                    StatusPill(
                                        label = if (lang == AppLanguage.BENGALI) "সক্রিয়" else "Active",
                                        containerColor = EmeraldSoftContainer,
                                        contentColor = BangladeshGreen
                                    )
                                } else {
                                    TextButton(
                                        onClick = { onRevokeDevice(device.id) },
                                        modifier = Modifier.testTag("revoke_device_${device.id}")
                                    ) {
                                        Text(
                                            text = if (lang == AppLanguage.BENGALI) "বিচ্ছিন্ন" else "Revoke",
                                            color = CrimsonDeep,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            if (idx < state.connectedDevices.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }
        }

        // Data-Sharing Audit Log Preview
        item {
            SectionHeaderRow(
                title = BilingualText("তথ্য-শেয়ার অডিট লগ", "Data-Sharing Audit Log"),
                language = lang,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        items(state.auditLogs.take(5), key = { it.id }) { entry ->
            AuditLogItemCard(
                entry = entry,
                language = lang,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        // Replay Onboarding KYC Demo Button
        item {
            OutlinedButton(
                onClick = onReplayOnboarding,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BangladeshGreen.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .height(50.dp)
                    .testTag("replay_onboarding_button")
            ) {
                Icon(Icons.Default.Replay, contentDescription = null, tint = BangladeshGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (lang == AppLanguage.BENGALI) "কেওয়াইসি অনবোর্ডিং পুনরায় দেখুন" else "Replay e-KYC Onboarding Demo",
                    color = BangladeshGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun LanguageTogglePill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) PureWhite else Color.Transparent,
        border = if (selected) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
        modifier = Modifier
            .defaultMinSize(minHeight = 36.dp)
            .testTag(testTag)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) BottleGreenDeep else PureWhite,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun SecurityToggleRow(
    icon: ImageVector,
    title: BilingualText,
    subtitle: BilingualText,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    language: AppLanguage,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(EmeraldTintSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = BangladeshGreen, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title.primary(language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle.primary(language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
