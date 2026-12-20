package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.BanglaIdUiState

@Composable
fun ServicesHubScreen(
    state: BanglaIdUiState,
    onSubmitApplication: (GovService) -> Unit,
    onToggleFavourite: (String) -> Unit,
    onRecordRecent: (String) -> Unit,
    onOpenPayments: () -> Unit
) {
    val lang = state.language
    var searchQuery by remember { mutableStateOf("") }
    var selectedMinistry by remember { mutableStateOf(MinistryId.ALL) }
    var serviceToApply by remember { mutableStateOf<GovService?>(null) }
    var submittedSuccessMsg by remember { mutableStateOf<String?>(null) }

    val filteredServices = remember(state.services, selectedMinistry, searchQuery) {
        state.services.filter { service ->
            val matchesMinistry = selectedMinistry == MinistryId.ALL || service.ministryId == selectedMinistry
            val q = searchQuery.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                service.title.bn.lowercase().contains(q) ||
                service.title.en.lowercase().contains(q) ||
                service.description.bn.lowercase().contains(q) ||
                service.description.en.lowercase().contains(q)
            matchesMinistry && matchesSearch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Search Bar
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
                        Column {
                            Text(
                                text = if (lang == AppLanguage.BENGALI) "মন্ত্রণালয় ও নাগরিক সেবা" else "Ministries & Services Hub",
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (lang == AppLanguage.BENGALI) "৮টি মন্ত্রণালয়ের সমন্বিত ই-সেবা পোর্টাল" else "Unified e-Services across 8 Ministries",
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
                                Icon(Icons.Default.Payments, contentDescription = null, tint = SovereignGoldLight, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (lang == AppLanguage.BENGALI) "ই-চালান" else "e-Challan",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = if (lang == AppLanguage.BENGALI) "সেবা খুঁজুন (খতিয়ান, ট্যাক্স, পাসপোর্ট, টিকা...)" else "Search services (Khatian, Tax, Passport, Vaccine...)",
                                color = Color.White.copy(alpha = 0.65f),
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFFA7F3D0)) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = PureWhite)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedContainerColor = Color.White.copy(alpha = 0.14f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.1f),
                            focusedBorderColor = EmeraldMint,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("services_search_input")
                    )
                }
            }
        }

        // Feedback Banner if user just submitted a service
        submittedSuccessMsg?.let { msg ->
            item {
                VerifiedActionBanner(
                    message = msg,
                    subtext = if (lang == AppLanguage.BENGALI) "আবেদনের অবস্থা নিচে ট্র্যাক করুন" else "Track live status below under My Applications",
                    isSuccess = true,
                    onDismiss = { submittedSuccessMsg = null },
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }
        }

        // Ministries Horizontal Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (lang == AppLanguage.BENGALI) "মন্ত্রণালয় নির্বাচন করুন" else "Browse by Ministry",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.ministries, key = { it.id.name }) { ministry ->
                        val isSelected = selectedMinistry == ministry.id
                        Surface(
                            onClick = { selectedMinistry = ministry.id },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) BangladeshGreen else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) BangladeshGreen else LocalBanglaIdColors.current.cardBorder
                            ),
                            shadowElevation = if (isSelected) 4.dp else 1.dp,
                            modifier = Modifier.testTag("ministry_chip_${ministry.id.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = ministryIcon(ministry.id),
                                    contentDescription = null,
                                    tint = if (isSelected) PureWhite else ministry.accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = ministry.shortName.primary(lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) PureWhite else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Favourite & Recent Services
        if (searchQuery.isBlank() && selectedMinistry == MinistryId.ALL &&
            (state.favouriteServiceIds.isNotEmpty() || state.recentServiceIds.isNotEmpty())
        ) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val favouriteServices = state.services.filter { it.id in state.favouriteServiceIds }
                    val recentServices = state.recentServiceIds
                        .mapNotNull { id -> state.services.find { it.id == id } }
                        .filterNot { it.id in state.favouriteServiceIds }
                    if (favouriteServices.isNotEmpty()) {
                        SectionHeaderRow(
                            title = BilingualText("প্রিয় সেবা", "Favourite Services"),
                            language = lang
                        )
                        favouriteServices.forEach { service ->
                            GovServiceCard(
                                service = service,
                                ministry = state.ministries.find { it.id == service.ministryId },
                                language = lang,
                                isFavourite = true,
                                onToggleFavourite = { onToggleFavourite(service.id) },
                                onClick = {
                                    onRecordRecent(service.id)
                                    serviceToApply = service
                                }
                            )
                        }
                    }
                    if (recentServices.isNotEmpty()) {
                        SectionHeaderRow(
                            title = BilingualText("সাম্প্রতিক সেবা", "Recent Services"),
                            language = lang
                        )
                        recentServices.take(3).forEach { service ->
                            GovServiceCard(
                                service = service,
                                ministry = state.ministries.find { it.id == service.ministryId },
                                language = lang,
                                isFavourite = service.id in state.favouriteServiceIds,
                                onToggleFavourite = { onToggleFavourite(service.id) },
                                onClick = {
                                    onRecordRecent(service.id)
                                    serviceToApply = service
                                }
                            )
                        }
                    }
                }
            }
        }

        // Active Application Status Tracking Section
        if (searchQuery.isBlank() && selectedMinistry == MinistryId.ALL) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeaderRow(
                        title = BilingualText("আবেদনের অবস্থা ট্র্যাকিং", "Application Status Tracking"),
                        language = lang
                    )
                    state.applications.take(3).forEach { app ->
                        ApplicationStatusCard(app = app, language = lang)
                    }
                }
            }
        }

        // Services Catalog Heading
        item {
            SectionHeaderRow(
                title = BilingualText("উপলব্ধ সরকারি ই-সেবা", "Available Government e-Services"),
                language = lang,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        if (filteredServices.isEmpty()) {
            item {
                SovereignCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.SearchOff, contentDescription = null, tint = InkMutedGreen, modifier = Modifier.size(36.dp))
                        Text(
                            text = if (lang == AppLanguage.BENGALI) "কোনো সেবা খুঁজে পাওয়া যায়নি" else "No matching services found",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        } else {
            items(filteredServices, key = { it.id }) { service ->
                val ministry = state.ministries.find { it.id == service.ministryId }
                GovServiceCard(
                    service = service,
                    ministry = ministry,
                    language = lang,
                    isFavourite = service.id in state.favouriteServiceIds,
                    onToggleFavourite = { onToggleFavourite(service.id) },
                    onClick = {
                        onRecordRecent(service.id)
                        serviceToApply = service
                    },
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }
        }
    }

    // Apply / Instant Verify Confirmation Dialog
    serviceToApply?.let { srv ->
        AlertDialog(
            onDismissRequest = { serviceToApply = null },
            shape = RoundedCornerShape(24.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(EmeraldSoftContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(ministryIcon(srv.ministryId), contentDescription = null, tint = BangladeshGreen)
                }
            },
            title = {
                Text(
                    text = srv.title.primary(lang),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = srv.description.primary(lang),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Surface(
                        color = EmeraldTintSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (lang == AppLanguage.BENGALI) "সরকারি ফি" else "Govt. Fee", style = MaterialTheme.typography.labelSmall, color = InkMutedGreen)
                                Text(srv.fee.primary(lang), style = MaterialTheme.typography.labelLarge, color = BottleGreenDeep, fontWeight = FontWeight.Bold)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (lang == AppLanguage.BENGALI) "প্রক্রিয়াকরণ সময়" else "Turnaround", style = MaterialTheme.typography.labelSmall, color = InkMutedGreen)
                                Text(srv.processingTime.primary(lang), style = MaterialTheme.typography.labelLarge, color = BottleGreenDeep, fontWeight = FontWeight.SemiBold)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (lang == AppLanguage.BENGALI) "আবেদনকারী" else "Auto-Filled NID", style = MaterialTheme.typography.labelSmall, color = InkMutedGreen)
                                Text(state.profile.smartIdNumber, style = MaterialTheme.typography.labelMedium, fontFamily = JetBrainsMonoFontFamily, color = BangladeshGreen)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitApplication(srv)
                        submittedSuccessMsg = if (lang == AppLanguage.BENGALI) {
                            "${srv.title.bn} সফলভাবে দাখিল হয়েছে"
                        } else {
                            "${srv.title.en} submitted successfully"
                        }
                        serviceToApply = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BangladeshGreen),
                    modifier = Modifier.testTag("confirm_service_apply_button")
                ) {
                    Text(if (lang == AppLanguage.BENGALI) "আবেদন নিশ্চিত করুন" else "Submit with BanglaID")
                }
            },
            dismissButton = {
                TextButton(onClick = { serviceToApply = null }) {
                    Text(if (lang == AppLanguage.BENGALI) "বাতিল" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun ApplicationStatusCard(
    app: ServiceApplication,
    language: AppLanguage
) {
    val isDone = app.stage == ApplicationStage.READY_FOR_DOWNLOAD || app.stage == ApplicationStage.APPROVED
    SovereignCard(shape = RoundedCornerShape(18.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.serviceTitle.primary(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${app.ministryName.primary(language)} • ${app.trackingNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = JetBrainsMonoFontFamily
                    )
                }
                StatusPill(
                    label = app.stageLabel.primary(language),
                    containerColor = if (isDone) EmeraldSoftContainer else AmberSoft,
                    contentColor = if (isDone) BangladeshGreen else AmberWarning
                )
            }

            LinearProgressIndicator(
                progress = { app.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (isDone) BangladeshGreen else AmberWarning,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

@Composable
private fun GovServiceCard(
    service: GovService,
    ministry: MinistryInfo?,
    language: AppLanguage,
    isFavourite: Boolean,
    onToggleFavourite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = ministry?.accentColor ?: BangladeshGreen
    SovereignCard(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("service_item_${service.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ministryIcon(service.ministryId),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = service.title.primary(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (service.isInstant) {
                        Surface(
                            color = EmeraldSoftContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (language == AppLanguage.BENGALI) "তাৎক্ষণিক" else "Instant",
                                style = MaterialTheme.typography.labelSmall,
                                color = BangladeshGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = service.description.primary(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${if (language == AppLanguage.BENGALI) "ফি:" else "Fee:"} ${service.fee.primary(language)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BangladeshGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "• ${service.processingTime.primary(language)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onToggleFavourite,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("fav_service_${service.id}")
            ) {
                Icon(
                    imageVector = if (isFavourite) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = if (isFavourite) "Remove favourite" else "Add favourite",
                    tint = if (isFavourite) SovereignGoldDark
                        else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun ministryIcon(id: MinistryId): ImageVector = when (id) {
    MinistryId.ALL -> Icons.Default.Apps
    MinistryId.HEALTH -> Icons.Default.LocalHospital
    MinistryId.AGRICULTURE -> Icons.Default.Agriculture
    MinistryId.EDUCATION -> Icons.Default.School
    MinistryId.HOME_AFFAIRS -> Icons.Default.Shield
    MinistryId.FINANCE -> Icons.Default.AccountBalance
    MinistryId.ICT -> Icons.Default.Memory
    MinistryId.LAND -> Icons.Default.Landscape
    MinistryId.TRANSPORT -> Icons.Default.DirectionsCar
}
