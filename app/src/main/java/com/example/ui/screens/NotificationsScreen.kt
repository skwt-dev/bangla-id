package com.example.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.BanglaIdUiState

@Composable
fun NotificationsScreen(
    state: BanglaIdUiState,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onBack: () -> Unit
) {
    val lang = state.language
    var selectedFilter by remember { mutableStateOf<NotificationType?>(null) }

    val filtered = remember(state.notifications, selectedFilter) {
        if (selectedFilter == null) state.notifications
        else state.notifications.filter { it.type == selectedFilter }
    }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = BilingualText("বিজ্ঞপ্তি ও মেয়াদ অ্যালার্ট", "Alerts & Notifications"),
                language = lang,
                onBack = onBack,
                trailingAction = {
                    if (state.unreadNotificationCount > 0) {
                        TextButton(
                            onClick = onMarkAllRead,
                            modifier = Modifier.testTag("mark_all_read_button")
                        ) {
                            Text(
                                text = if (lang == AppLanguage.BENGALI) "সব পঠিত" else "Mark all read",
                                color = BangladeshGreen,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Filter Pills
            item {
                val filterOptions = listOf(
                    null to BilingualText("সব", "All"),
                    NotificationType.EXPIRY_ALERT to BilingualText("মেয়াদ সতর্কতা", "Expiry Alerts"),
                    NotificationType.ALLOWANCE_CREDITED to BilingualText("ভাতা জমা", "Allowances"),
                    NotificationType.APPROVAL_SECURITY to BilingualText("নিরাপত্তা", "Security")
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filterOptions) { (type, label) ->
                        val selected = selectedFilter == type
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = type },
                            label = { Text(label.primary(lang)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BangladeshGreen,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { notif ->
                NotificationDetailCard(
                    notif = notif,
                    language = lang,
                    onClick = { onMarkRead(notif.id) },
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }
        }
    }
}

@Composable
private fun NotificationDetailCard(
    notif: AppNotification,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon, bg, tint) = when (notif.type) {
        NotificationType.ALLOWANCE_CREDITED -> Triple(Icons.Default.Savings, EmeraldSoftContainer, BangladeshGreen)
        NotificationType.EXPIRY_ALERT -> Triple(Icons.Default.WarningAmber, CrimsonSoftContainer, CrimsonDeep)
        NotificationType.APPROVAL_SECURITY -> Triple(Icons.Default.VerifiedUser, Color(0xFFDBEAFE), Color(0xFF1D4ED8))
        NotificationType.SERVICE_UPDATE -> Triple(Icons.Default.TaskAlt, EmeraldTintSurface, TealDeep)
    }

    SovereignCard(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        borderColor = if (!notif.isRead) BangladeshGreen.copy(alpha = 0.45f) else LocalBanglaIdColors.current.cardBorder,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (!notif.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(BangladeshCrimson)
                            )
                        }
                        Text(
                            text = notif.title.primary(language),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = notif.timeAgo.primary(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = notif.body.primary(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                notif.badgeText?.let { badge ->
                    StatusPill(
                        label = badge.primary(language),
                        containerColor = bg,
                        contentColor = tint
                    )
                }
            }
        }
    }
}
