package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BanglaIdRepository
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.BanglaIdUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun relationLabel(relation: FamilyRelation): BilingualText = when (relation) {
    FamilyRelation.MOTHER -> BilingualText("মা", "Mother")
    FamilyRelation.FATHER -> BilingualText("বাবা", "Father")
    FamilyRelation.SPOUSE -> BilingualText("স্বামী/স্ত্রী", "Spouse")
    FamilyRelation.SON -> BilingualText("ছেলে", "Son")
    FamilyRelation.DAUGHTER -> BilingualText("মেয়ে", "Daughter")
    FamilyRelation.BROTHER -> BilingualText("ভাই", "Brother")
    FamilyRelation.SISTER -> BilingualText("বোন", "Sister")
    FamilyRelation.OTHER -> BilingualText("অন্যান্য", "Other")
}

fun permissionLabel(permission: SharePermission): BilingualText = when (permission) {
    SharePermission.VERIFY_ONLY -> BilingualText("শুধু যাচাই", "Verify only")
    SharePermission.VIEW_ONLY -> BilingualText("শুধু দেখা", "View only")
    SharePermission.FULL_DETAILS -> BilingualText("পূর্ণ বিবরণ", "Full details")
}

private fun permissionDescription(permission: SharePermission): BilingualText = when (permission) {
    SharePermission.VERIFY_ONLY -> BilingualText(
        "গ্রহীতা শুধু কার্ডটি আসল কিনা যাচাই করতে পারবেন",
        "Recipient can only check the card is genuine"
    )
    SharePermission.VIEW_ONLY -> BilingualText(
        "গ্রহীতা কার্ডের মূল তথ্য দেখতে পারবেন",
        "Recipient can view the card's basic information"
    )
    SharePermission.FULL_DETAILS -> BilingualText(
        "গ্রহীতা কার্ডের সব বিবরণ দেখতে পারবেন",
        "Recipient can view all card details"
    )
}

// ---------------------------------------------------------------- QR Verify

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrVerifyScreen(
    state: BanglaIdUiState,
    onVerify: (String) -> Boolean,
    onClearResult: () -> Unit,
    onBack: () -> Unit
) {
    val lang = state.language
    var codeInput by remember { mutableStateOf("") }
    var scanning by remember { mutableStateOf(false) }
    var demoIndex by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = BilingualText("QR যাচাই", "QR Verify"),
            language = lang,
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = if (lang == AppLanguage.BENGALI)
                        "অন্যের BanglaID QR স্ক্যান করে পরিচয় যাচাই করুন"
                    else "Scan another person's BanglaID QR to verify their identity",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Scanner frame (demo scan — camera scanning comes in a later update)
            item {
                SovereignCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(210.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(BottleGreenDeep)
                                .border(2.dp, EmeraldMint, RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (scanning) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = EmeraldMint)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = if (lang == AppLanguage.BENGALI) "স্ক্যান হচ্ছে…" else "Scanning…",
                                        color = PureWhite,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = null,
                                    tint = Color(0xFFA7F3D0),
                                    modifier = Modifier.size(84.dp)
                                )
                            }
                        }
                        Button(
                            onClick = {
                                if (!scanning) {
                                    scanning = true
                                    onClearResult()
                                    scope.launch {
                                        delay(1400)
                                        val demo = BanglaIdRepository.demoVerifyDirectory
                                        val person = demo[demoIndex % demo.size]
                                        demoIndex += 1
                                        codeInput = person.verificationCode
                                        onVerify(person.verificationCode)
                                        scanning = false
                                    }
                                }
                            },
                            enabled = !scanning,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BangladeshGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("qr_demo_scan_button")
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (lang == AppLanguage.BENGALI) "ডেমো স্ক্যান করুন" else "Demo Scan",
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (lang == AppLanguage.BENGALI)
                                "ডেমো সংস্করণ: ক্যামেরা স্ক্যান পরের আপডেটে আসবে। এখন ডেমো স্ক্যান বা কোড লিখে যাচাই করুন।"
                            else "Demo version: camera scanning comes in a later update. Use demo scan or enter a code.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Manual code entry
            item {
                SovereignCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (lang == AppLanguage.BENGALI) "অথবা যাচাই কোড লিখুন" else "Or enter a verification code",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = { codeInput = it },
                            singleLine = true,
                            placeholder = { Text("BID-DEMO-…") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("qr_code_input")
                        )
                        Button(
                            onClick = { onVerify(codeInput) },
                            enabled = codeInput.isNotBlank(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BangladeshGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("qr_verify_button")
                        ) {
                            Text(
                                text = if (lang == AppLanguage.BENGALI) "যাচাই করুন" else "Verify",
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (lang == AppLanguage.BENGALI) "চেষ্টা করে দেখুন (ডেমো কোড):" else "Try a demo code:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        BanglaIdRepository.demoVerifyDirectory.forEach { person ->
                            AssistChip(
                                onClick = { codeInput = person.verificationCode },
                                label = {
                                    Text(
                                        "${person.nameEn} • ${person.verificationCode}",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                        }
                    }
                }
            }

            // Result
            state.lastVerifiedPerson?.let { person ->
                item {
                    SovereignCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("qr_verify_success"),
                        containerColor = EmeraldTintSurface
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = BangladeshGreen,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (lang == AppLanguage.BENGALI) "পরিচয় যাচাইকৃত ✓" else "Identity Verified ✓",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = BottleGreenDeep
                                    )
                                    Text(
                                        text = person.sourceLabel.primary(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMutedGreen
                                    )
                                }
                            }
                            HorizontalDivider(color = SoftBorder)
                            VerifyDetailRow(BilingualText("নাম", "Name"), "${person.nameBn} / ${person.nameEn}", lang)
                            VerifyDetailRow(BilingualText("জাতীয় পরিচয় নং", "NID"), person.nidMasked, lang)
                            if (person.dobEn.isNotBlank()) {
                                VerifyDetailRow(BilingualText("জন্ম তারিখ", "Date of Birth"), person.dobEn, lang)
                            }
                            if (person.bloodGroup.isNotBlank()) {
                                VerifyDetailRow(BilingualText("রক্তের গ্রুপ", "Blood Group"), person.bloodGroup, lang)
                            }
                            VerifyDetailRow(
                                BilingualText("ঠিকানা", "Address"),
                                if (lang == AppLanguage.BENGALI) person.addressBn else person.addressEn,
                                lang
                            )
                        }
                    }
                }
            }
            state.lastVerificationFailedCode?.let { failed ->
                item {
                    SovereignCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("qr_verify_failed"),
                        containerColor = CrimsonSoftContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Error, contentDescription = null, tint = CrimsonDeep, modifier = Modifier.size(26.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (lang == AppLanguage.BENGALI) "যাচাই ব্যর্থ" else "Verification Failed",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CrimsonDeep
                                )
                                Text(
                                    text = if (lang == AppLanguage.BENGALI)
                                        "\"$failed\" কোডের কোনো রেকর্ড পাওয়া যায়নি। কোডটি আবার পরীক্ষা করুন।"
                                    else "No record found for \"$failed\". Please check the code again.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrimsonDeep
                                )
                            }
                        }
                    }
                }
            }

            // History
            if (state.verificationHistory.isNotEmpty()) {
                item {
                    Text(
                        text = if (lang == AppLanguage.BENGALI) "সাম্প্রতিক যাচাই" else "Recent Verifications",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(state.verificationHistory, key = { it.id }) { record ->
                    SovereignCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (record.success) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = null,
                                tint = if (record.success) BangladeshGreen else CrimsonDeep,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (record.success) {
                                        if (lang == AppLanguage.BENGALI) record.personNameBn else record.personNameEn
                                    } else {
                                        if (lang == AppLanguage.BENGALI) "অজানা কোড" else "Unknown code"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = record.code,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = record.timeLabel.primary(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerifyDetailRow(label: BilingualText, value: String, lang: AppLanguage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label.primary(lang),
            style = MaterialTheme.typography.bodySmall,
            color = InkMutedGreen
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = InkDeepGreen,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

// ------------------------------------------------------------------- Family

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FamilyScreen(
    state: BanglaIdUiState,
    onAddMember: (String, FamilyRelation, String, String, String) -> Unit,
    onRemoveMember: (String) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.language
    var showAddForm by remember { mutableStateOf(false) }
    var selectedMember by remember { mutableStateOf<FamilyMember?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = BilingualText("আমার পরিবার", "My Family"),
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
                        "পরিবারের সদস্যদের কার্ড একই অ্যাপে রাখুন — ফ্যামিলি কার্ড, স্বাস্থ্য কার্ড ও পরিচয় এক জায়গায়।"
                    else "Keep your family members' cards in the same app — family, health and ID in one place.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                Button(
                    onClick = { showAddForm = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BangladeshGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("family_add_button")
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (lang == AppLanguage.BENGALI) "সদস্য যোগ করুন" else "Add Family Member",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (state.familyMembers.isEmpty()) {
                item {
                    SovereignCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.Groups,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = if (lang == AppLanguage.BENGALI)
                                    "এখনো কোনো সদস্য যোগ করা হয়নি"
                                else "No family members added yet",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            items(state.familyMembers, key = { it.id }) { member ->
                SovereignCard(
                    onClick = { selectedMember = member },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("family_member_${member.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(EmeraldSoftContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = member.nameEn.take(1).uppercase(),
                                style = MaterialTheme.typography.titleLarge,
                                color = BangladeshGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (lang == AppLanguage.BENGALI) member.nameBn else member.nameEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${relationLabel(member.relation).primary(lang)} • " +
                                    (if (member.bloodGroup.isNotBlank()) "${member.bloodGroup} • " else "") +
                                    "•••• ${member.idNumber.filter { it.isDigit() }.takeLast(4)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (member.isVerified) {
                            StatusPill(
                                label = if (lang == AppLanguage.BENGALI) "যাচাইকৃত" else "Verified",
                                containerColor = EmeraldSoftContainer,
                                contentColor = BangladeshGreen
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddForm) {
        AddFamilyMemberSheet(
            lang = lang,
            onDismiss = { showAddForm = false },
            onSave = { name, relation, idNumber, dob, blood ->
                onAddMember(name, relation, idNumber, dob, blood)
                showAddForm = false
            }
        )
    }

    selectedMember?.let { member ->
        ModalBottomSheet(
            onDismissRequest = { selectedMember = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            FamilyMemberDetail(
                member = member,
                lang = lang,
                onRemove = {
                    onRemoveMember(member.id)
                    selectedMember = null
                },
                onClose = { selectedMember = null }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddFamilyMemberSheet(
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (String, FamilyRelation, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf(FamilyRelation.MOTHER) }
    var idNumber by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var blood by remember { mutableStateOf("") }
    val bloodGroups = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.BENGALI) "পরিবারের সদস্য যোগ করুন" else "Add Family Member",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                label = { Text(if (lang == AppLanguage.BENGALI) "পূর্ণ নাম" else "Full name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("family_name_input")
            )
            Text(
                text = if (lang == AppLanguage.BENGALI) "সম্পর্ক" else "Relation",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FamilyRelation.entries.forEach { rel ->
                    FilterChip(
                        selected = relation == rel,
                        onClick = { relation = rel },
                        label = { Text(relationLabel(rel).primary(lang)) }
                    )
                }
            }
            OutlinedTextField(
                value = idNumber,
                onValueChange = { idNumber = it },
                singleLine = true,
                label = {
                    Text(
                        if (lang == AppLanguage.BENGALI)
                            "জাতীয় পরিচয় / জন্ম নিবন্ধন নম্বর"
                        else "NID / Birth Registration Number"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("family_id_input")
            )
            OutlinedTextField(
                value = dob,
                onValueChange = { dob = it },
                singleLine = true,
                label = { Text(if (lang == AppLanguage.BENGALI) "জন্ম তারিখ (যেমন 02 Jan 1965)" else "Date of Birth (e.g. 02 Jan 1965)") },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = if (lang == AppLanguage.BENGALI) "রক্তের গ্রুপ" else "Blood Group",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                bloodGroups.forEach { group ->
                    FilterChip(
                        selected = blood == group,
                        onClick = { blood = if (blood == group) "" else group },
                        label = { Text(group) }
                    )
                }
            }
            Button(
                onClick = { onSave(name, relation, idNumber, dob, blood) },
                enabled = name.isNotBlank() && idNumber.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BangladeshGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("family_save_button")
            ) {
                Text(
                    text = if (lang == AppLanguage.BENGALI) "যোগ করুন" else "Add Member",
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = if (lang == AppLanguage.BENGALI)
                    "ডেমো: তথ্য শুধু এই ফোনেই সংরক্ষিত হয়, কোনো সরকারি সার্ভারে যায় না।"
                else "Demo: information is stored only on this phone, never sent to a government server.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FamilyMemberDetail(
    member: FamilyMember,
    lang: AppLanguage,
    onRemove: () -> Unit,
    onClose: () -> Unit
) {
    var confirmRemove by remember { mutableStateOf(false) }
    val memberCards = listOf(
        Triple(
            BilingualText("ফ্যামিলি কার্ড", "Family Card"),
            BilingualText("টিসিবি • পরিবারের সদস্য", "TCB • Family member"),
            Icons.Default.FamilyRestroom
        ),
        Triple(
            BilingualText("জাতীয় স্বাস্থ্য কার্ড", "National Health Card"),
            BilingualText("DGHS • ${member.bloodGroup}", "DGHS • ${member.bloodGroup}"),
            Icons.Default.MedicalServices
        ),
        Triple(
            BilingualText("জাতীয় পরিচয় / জন্ম নিবন্ধন", "National ID / Birth Registration"),
            BilingualText("•••• ${member.idNumber.filter { it.isDigit() }.takeLast(4)}", "•••• ${member.idNumber.filter { it.isDigit() }.takeLast(4)}"),
            Icons.Default.Badge
        )
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(EmeraldSoftContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = member.nameEn.take(1).uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = BangladeshGreen,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (lang == AppLanguage.BENGALI) member.nameBn else member.nameEn,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = relationLabel(member.relation).primary(lang) +
                        (if (member.dobEn.isNotBlank()) " • ${member.dobEn}" else "") +
                        (if (member.bloodGroup.isNotBlank()) " • ${member.bloodGroup}" else ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            VectorQrCode(
                seed = member.idNumber,
                modifier = Modifier
                    .size(60.dp)
                    .border(1.dp, SoftBorder, RoundedCornerShape(12.dp)),
                accentCenter = false
            )
        }
        Text(
            text = if (lang == AppLanguage.BENGALI) "সদস্যের কার্ডসমূহ" else "Member's Cards",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        memberCards.forEach { (title, subtitle, icon) ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = null, tint = BangladeshGreen, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title.primary(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = subtitle.primary(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusPill(
                        label = if (lang == AppLanguage.BENGALI) "সক্রিয়" else "Active",
                        containerColor = EmeraldSoftContainer,
                        contentColor = BangladeshGreen
                    )
                }
            }
        }
        if (confirmRemove) {
            Text(
                text = if (lang == AppLanguage.BENGALI)
                    "নিশ্চিত? এই সদস্যকে পরিবার থেকে সরিয়ে দেওয়া হবে।"
                else "Are you sure? This member will be removed from your family.",
                style = MaterialTheme.typography.bodyMedium,
                color = CrimsonDeep
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { confirmRemove = false },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(if (lang == AppLanguage.BENGALI) "বাতিল" else "Cancel")
                }
                Button(
                    onClick = onRemove,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonDeep),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(if (lang == AppLanguage.BENGALI) "সরিয়ে দিন" else "Remove", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { confirmRemove = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = CrimsonDeep, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.BENGALI) "সরান" else "Remove",
                        color = CrimsonDeep
                    )
                }
                Button(
                    onClick = onClose,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BangladeshGreen),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(if (lang == AppLanguage.BENGALI) "সম্পন্ন" else "Done", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --------------------------------------------------------------- Card Share

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardShareScreen(
    state: BanglaIdUiState,
    initialCardId: String?,
    onCreateShare: (WalletCard, String, SharePermission, Int) -> CardShare,
    onRevokeShare: (String) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.language
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var selectedCardId by remember(initialCardId) {
        mutableStateOf(initialCardId ?: state.walletCards.firstOrNull()?.id)
    }
    var recipient by remember { mutableStateOf("") }
    var permission by remember { mutableStateOf(SharePermission.VIEW_ONLY) }
    var validityDays by remember { mutableIntStateOf(7) }
    var latestShare by remember { mutableStateOf<CardShare?>(null) }
    var copiedCode by remember { mutableStateOf<String?>(null) }

    val selectedCard = state.walletCards.firstOrNull { it.id == selectedCardId }
        ?: state.walletCards.firstOrNull()

    fun shareViaIntent(share: CardShare) {
        val text = buildString {
            append("BanglaID — ")
            append(if (lang == AppLanguage.BENGALI) share.cardTitleBn else share.cardTitleEn)
            append("\n")
            append(if (lang == AppLanguage.BENGALI) "শেয়ার কোড: " else "Share code: ")
            append(share.shareCode)
            append("\n")
            append(if (lang == AppLanguage.BENGALI) "অনুমতি: " else "Permission: ")
            append(permissionLabel(share.permission).primary(lang))
            append("\n")
            append(
                if (lang == AppLanguage.BENGALI)
                    "মেয়াদ: ${share.validityDays} দিন (ডেমো)"
                else "Valid for ${share.validityDays} days (demo)"
            )
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "BanglaID"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = BilingualText("কার্ড শেয়ার", "Card Share"),
            language = lang,
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = if (lang == AppLanguage.BENGALI)
                        "অনুমতি দিয়ে কার্ড শেয়ার করুন — কে কী দেখতে পারবে আর কতদিন, তা আপনিই ঠিক করুন। যেকোনো সময় বাতিল করা যায়।"
                    else "Share a card with permission — you choose who sees what, and for how long. Revoke anytime.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                SovereignCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (lang == AppLanguage.BENGALI) "কোন কার্ড শেয়ার করবেন?" else "Which card to share?",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.walletCards, key = { it.id }) { card ->
                                FilterChip(
                                    selected = selectedCard?.id == card.id,
                                    onClick = { selectedCardId = card.id },
                                    label = { Text(card.title.primary(lang)) },
                                    modifier = Modifier.testTag("share_card_chip_${card.id}")
                                )
                            }
                        }
                        OutlinedTextField(
                            value = recipient,
                            onValueChange = { recipient = it },
                            singleLine = true,
                            label = {
                                Text(
                                    if (lang == AppLanguage.BENGALI)
                                        "কার কাছে শেয়ার করবেন? (নাম, ঐচ্ছিক)"
                                    else "Share with whom? (name, optional)"
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = if (lang == AppLanguage.BENGALI) "অনুমতির ধরন" else "Permission level",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        SharePermission.entries.forEach { perm ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { permission = perm }
                                    .background(
                                        if (permission == perm) EmeraldTintSurface
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = permission == perm,
                                    onClick = { permission = perm }
                                )
                                Column {
                                    Text(
                                        text = permissionLabel(perm).primary(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = permissionDescription(perm).primary(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (lang == AppLanguage.BENGALI) "মেয়াদ" else "Validity",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 7, 30).forEach { days ->
                                FilterChip(
                                    selected = validityDays == days,
                                    onClick = { validityDays = days },
                                    label = {
                                        Text(
                                            if (lang == AppLanguage.BENGALI)
                                                "${toBanglaDigits(days.toString())} দিন"
                                            else "$days day${if (days > 1) "s" else ""}"
                                        )
                                    }
                                )
                            }
                        }
                        Button(
                            onClick = {
                                selectedCard?.let { card ->
                                    latestShare = onCreateShare(card, recipient, permission, validityDays)
                                    copiedCode = null
                                }
                            },
                            enabled = selectedCard != null,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BangladeshGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("share_create_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (lang == AppLanguage.BENGALI) "শেয়ার কোড তৈরি করুন" else "Create Share Code",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            latestShare?.let { share ->
                item {
                    SovereignCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("share_latest"),
                        containerColor = EmeraldTintSurface
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (lang == AppLanguage.BENGALI) "শেয়ার তৈরি হয়েছে ✓" else "Share created ✓",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BottleGreenDeep
                            )
                            VectorQrCode(
                                seed = share.shareCode,
                                modifier = Modifier
                                    .size(170.dp)
                                    .border(1.dp, SoftBorder, RoundedCornerShape(16.dp)),
                                accentCenter = false
                            )
                            Text(
                                text = share.shareCode,
                                style = MaterialTheme.typography.titleLarge,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = BottleGreenDeep
                            )
                            Text(
                                text = (if (lang == AppLanguage.BENGALI) share.cardTitleBn else share.cardTitleEn) +
                                    " • " + permissionLabel(share.permission).primary(lang) +
                                    " • " + (if (lang == AppLanguage.BENGALI) "${toBanglaDigits(share.validityDays.toString())} দিন" else "${share.validityDays} days") +
                                    (if (share.recipientName.isNotBlank()) " • ${share.recipientName}" else ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMutedGreen
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(share.shareCode))
                                        copiedCode = share.shareCode
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (copiedCode == share.shareCode) {
                                            if (lang == AppLanguage.BENGALI) "কপি হয়েছে" else "Copied"
                                        } else {
                                            if (lang == AppLanguage.BENGALI) "কোড কপি" else "Copy Code"
                                        }
                                    )
                                }
                                Button(
                                    onClick = { shareViaIntent(share) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BangladeshGreen),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (lang == AppLanguage.BENGALI) "পাঠান" else "Send",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = if (lang == AppLanguage.BENGALI)
                                    "গ্রহীতা QR Verify-এ এই কোড দিলেই কার্ড যাচাই হবে (ডেমো)।"
                                else "The recipient can enter this code in QR Verify to check the card (demo).",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMutedGreen
                            )
                        }
                    }
                }
            }

            if (state.cardShares.isNotEmpty()) {
                item {
                    Text(
                        text = if (lang == AppLanguage.BENGALI) "আমার শেয়ারসমূহ" else "My Shares",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(state.cardShares, key = { it.id }) { share ->
                    SovereignCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (lang == AppLanguage.BENGALI) share.cardTitleBn else share.cardTitleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (share.isRevoked) MaterialTheme.colorScheme.onSurfaceVariant
                                    else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = share.shareCode + " • " + permissionLabel(share.permission).primary(lang) +
                                        (if (share.recipientName.isNotBlank()) " • ${share.recipientName}" else ""),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (share.isRevoked) {
                                StatusPill(
                                    label = if (lang == AppLanguage.BENGALI) "বাতিল" else "Revoked",
                                    containerColor = CrimsonSoftContainer,
                                    contentColor = CrimsonDeep
                                )
                            } else {
                                TextButton(onClick = { onRevokeShare(share.id) }) {
                                    Text(
                                        text = if (lang == AppLanguage.BENGALI) "বাতিল করুন" else "Revoke",
                                        color = CrimsonDeep,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
