package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import android.app.Activity
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.security.BiometricAuth
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.PrefsStore
import kotlinx.coroutines.delay
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.model.AppLanguage
import com.example.model.BilingualText
import com.example.model.ThemeMode
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.BanglaIdViewModel

const val ROUTE_HOME = "home"
const val ROUTE_CARDS = "cards"
const val ROUTE_SERVICES = "services"
const val ROUTE_APPROVALS = "approvals"
const val ROUTE_PROFILE = "profile"
const val ROUTE_PAYMENTS = "payments"
const val ROUTE_NOTIFICATIONS = "notifications"
const val ROUTE_QR_VERIFY = "qr_verify"
const val ROUTE_FAMILY = "family"
const val ROUTE_CARD_SHARE = "card_share"
const val ROUTE_EXPIRY = "card_expiry"
const val ROUTE_PENDING_WORK = "pending_work"
const val ROUTE_RENEW = "renew_card"

private data class BottomNavTab(
    val route: String,
    val label: BilingualText,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val PrimaryTabs = listOf(
    BottomNavTab(ROUTE_HOME, BilingualText("হোম", "Home"), Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab(ROUTE_CARDS, BilingualText("কার্ডস", "Cards"), Icons.Filled.CreditCard, Icons.Outlined.CreditCard),
    BottomNavTab(ROUTE_SERVICES, BilingualText("সেবা", "Services"), Icons.Filled.AccountBalance, Icons.Outlined.AccountBalance),
    BottomNavTab(ROUTE_APPROVALS, BilingualText("অনুমোদন", "Approvals"), Icons.Filled.VerifiedUser, Icons.Outlined.VerifiedUser),
    BottomNavTab(ROUTE_PROFILE, BilingualText("প্রোফাইল", "Profile"), Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun BanglaIdApp() {
    val context = LocalContext.current
    val viewModel: BanglaIdViewModel = viewModel(
        factory = remember {
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    BanglaIdViewModel(PrefsStore(context.applicationContext)) as T
            }
        }
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val darkTheme = when (state.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1300)
        showSplash = false
    }

    // ---- v1.3 biometric app lock ----
    // Locked on cold start only if the user turned it on (opt-in) and finished
    // onboarding. Plain remember (not saveable) so process death re-locks.
    var isLocked by remember {
        mutableStateOf(state.biometricEnabled && state.isOnboarded)
    }
    var authInProgress by remember { mutableStateOf(false) }
    var backgroundedAtMillis by remember { mutableLongStateOf(0L) }

    // Block screenshots / recent-apps preview while locked.
    LaunchedEffect(isLocked) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        if (isLocked) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    // Auto-lock after the chosen time in background (0 = immediately).
    // Skipped while a system auth prompt / share sheet flow is running.
    val lockEnabledNow by rememberUpdatedState(state.biometricEnabled)
    val onboardedNow by rememberUpdatedState(state.isOnboarded)
    val autoLockSecondsNow by rememberUpdatedState(state.autoLockSeconds)
    val isLockedNow by rememberUpdatedState(isLocked)
    val authInProgressNow by rememberUpdatedState(authInProgress)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    if (lockEnabledNow && onboardedNow && !isLockedNow && !authInProgressNow) {
                        if (autoLockSecondsNow <= 0) {
                            isLocked = true
                        } else {
                            backgroundedAtMillis = System.currentTimeMillis()
                        }
                    }
                }
                Lifecycle.Event.ON_START -> {
                    if (lockEnabledNow && onboardedNow && !isLockedNow &&
                        backgroundedAtMillis > 0L &&
                        System.currentTimeMillis() - backgroundedAtMillis >=
                        autoLockSecondsNow * 1000L
                    ) {
                        isLocked = true
                    }
                    backgroundedAtMillis = 0L
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Approving an identity share needs fingerprint/PIN when the lock is on
    // (the Kuwait Mobile ID model). Denying never needs auth.
    fun approveWithAuth(requestId: String) {
        if (!state.biometricEnabled) {
            viewModel.approveRequest(requestId)
            return
        }
        val activity = context as? Activity
        if (activity == null) {
            viewModel.approveRequest(requestId)
            return
        }
        authInProgress = true
        BiometricAuth.authenticate(
            activity = activity,
            language = state.language,
            title = BilingualText("অনুমোদন নিশ্চিত করুন", "Confirm approval"),
            subtitle = BilingualText(
                "পরিচয় শেয়ারের আগে ফিঙ্গারপ্রিন্ট/PIN দিন",
                "Fingerprint/PIN before sharing your identity"
            ),
            onSuccess = {
                authInProgress = false
                viewModel.recordUnlock()
                viewModel.approveRequest(requestId)
            },
            onError = { message, isCancellation ->
                authInProgress = false
                if (!isCancellation) {
                    Toast.makeText(
                        context,
                        message.primary(state.language),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }

    BanglaIdTheme(darkTheme = darkTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
        if (!showSplash) {
        if (isLocked && state.isOnboarded) {
            LockScreen(
                language = state.language,
                citizenNameBn = state.profile.nameBn,
                citizenNameEn = state.profile.nameEn,
                onUnlocked = {
                    viewModel.recordUnlock()
                    isLocked = false
                },
                onAuthInProgressChange = { authInProgress = it }
            )
        } else if (!state.isOnboarded) {
            OnboardingScreen(
                language = state.language,
                onToggleLanguage = viewModel::toggleLanguage,
                onComplete = viewModel::completeOnboarding
            )
        } else {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME
            val showPrimaryNav = PrimaryTabs.any { it.route == currentRoute }

            fun navigateToTab(route: String) {
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 680.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail && showPrimaryNav) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.statusBarsPadding()
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            PrimaryTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        TabIconWithOptionalBadge(
                                            tab = tab,
                                            selected = selected,
                                            pendingApprovals = state.pendingApprovalCount
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label.primary(state.language),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = BangladeshGreen,
                                        selectedTextColor = BangladeshGreen,
                                        indicatorColor = EmeraldSoftContainer
                                    ),
                                    modifier = Modifier.testTag("nav_rail_${tab.route}")
                                )
                            }
                        }
                    }

                    Scaffold(
                        modifier = Modifier.weight(1f),
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        bottomBar = {
                            if (!useNavRail && showPrimaryNav) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 4.dp,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    PrimaryTabs.forEach { tab ->
                                        val selected = currentRoute == tab.route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateToTab(tab.route) },
                                            icon = {
                                                TabIconWithOptionalBadge(
                                                    tab = tab,
                                                    selected = selected,
                                                    pendingApprovals = state.pendingApprovalCount
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = tab.label.primary(state.language),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = BottleGreenDeep,
                                                selectedTextColor = BangladeshGreen,
                                                indicatorColor = EmeraldSoftContainer,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            ),
                                            modifier = Modifier.testTag("nav_tab_${tab.route}")
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            composable(ROUTE_HOME) {
                                HomeScreen(
                                    state = state,
                                    onOpenNotifications = { navController.navigate(ROUTE_NOTIFICATIONS) },
                                    onOpenPayments = { navController.navigate(ROUTE_PAYMENTS) },
                                    onNavigateToApprovals = { navigateToTab(ROUTE_APPROVALS) },
                                    onNavigateToServices = { navigateToTab(ROUTE_SERVICES) },
                                    onNavigateToCards = { navigateToTab(ROUTE_CARDS) },
                                    onOpenQrVerify = { navController.navigate(ROUTE_QR_VERIFY) },
                                    onOpenFamily = { navController.navigate(ROUTE_FAMILY) },
                                    onOpenCardShare = { navController.navigate(ROUTE_CARD_SHARE) },
                                    onOpenExpiry = { navController.navigate(ROUTE_EXPIRY) },
                                    onOpenPendingWork = { navController.navigate(ROUTE_PENDING_WORK) },
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onTogglePrivacyMask = viewModel::togglePrivacyMask
                                )
                            }

                            composable(ROUTE_CARDS) {
                                CardsWalletScreen(
                                    state = state,
                                    onOpenPayments = { navController.navigate(ROUTE_PAYMENTS) },
                                    onOpenExpiry = { navController.navigate(ROUTE_EXPIRY) },
                                    onOpenPendingWork = { navController.navigate(ROUTE_PENDING_WORK) },
                                    onShareCard = { cardId ->
                                        navController.navigate("$ROUTE_CARD_SHARE?cardId=$cardId")
                                    }
                                )
                            }

                            composable(ROUTE_SERVICES) {
                                ServicesHubScreen(
                                    state = state,
                                    onSubmitApplication = viewModel::submitServiceApplication,
                                    onToggleFavourite = viewModel::toggleFavouriteService,
                                    onRecordRecent = viewModel::recordRecentService,
                                    onOpenPayments = { navController.navigate(ROUTE_PAYMENTS) }
                                )
                            }

                            composable(ROUTE_APPROVALS) {
                                ApprovalsScreen(
                                    state = state,
                                    onApprove = ::approveWithAuth,
                                    onDeny = viewModel::denyRequest,
                                    onDismissBanner = viewModel::dismissApprovalBanner,
                                    onSimulateRequest = viewModel::simulateIncomingApprovalRequest
                                )
                            }

                            composable(ROUTE_PROFILE) {
                                ProfileSecurityScreen(
                                    state = state,
                                    onSetLanguage = viewModel::setLanguage,
                                    onSetThemeMode = viewModel::setThemeMode,
                                    onSetBiometricEnabled = viewModel::setBiometricEnabled,
                                    onSetAutoLockSeconds = viewModel::setAutoLockSeconds,
                                    onLockNow = { isLocked = true },
                                    onAuthInProgressChange = { authInProgress = it },
                                    onToggleNfc = viewModel::toggleNfcSharing,
                                    onTogglePrivacyMask = viewModel::togglePrivacyMask,
                                    onToggleLoginAlerts = viewModel::toggleLoginAlerts,
                                    onRevokeDevice = viewModel::revokeDevice,
                                    onReplayOnboarding = viewModel::replayOnboarding
                                )
                            }

                            composable(ROUTE_QR_VERIFY) {
                                QrVerifyScreen(
                                    state = state,
                                    onVerify = viewModel::verifyCode,
                                    onClearResult = viewModel::clearVerificationResult,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(ROUTE_FAMILY) {
                                FamilyScreen(
                                    state = state,
                                    onAddMember = viewModel::addFamilyMember,
                                    onRemoveMember = viewModel::removeFamilyMember,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = "$ROUTE_CARD_SHARE?cardId={cardId}",
                                arguments = listOf(
                                    navArgument("cardId") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    }
                                )
                            ) { entry ->
                                CardShareScreen(
                                    state = state,
                                    initialCardId = entry.arguments?.getString("cardId"),
                                    onCreateShare = viewModel::createCardShare,
                                    onRevokeShare = viewModel::revokeCardShare,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(ROUTE_EXPIRY) {
                                ExpiryOverviewScreen(
                                    state = state,
                                    onRenewCard = { cardId ->
                                        navController.navigate("$ROUTE_RENEW/$cardId")
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(ROUTE_PENDING_WORK) {
                                PendingWorkScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = "$ROUTE_RENEW/{cardId}",
                                arguments = listOf(
                                    navArgument("cardId") { type = NavType.StringType }
                                )
                            ) { entry ->
                                RenewCardScreen(
                                    state = state,
                                    cardId = entry.arguments?.getString("cardId") ?: "card_driving",
                                    onRenew = viewModel::renewCard,
                                    onAuthInProgressChange = { authInProgress = it },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(ROUTE_PAYMENTS) {
                                PaymentsScreen(
                                    state = state,
                                    onPayBill = viewModel::payBill,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(ROUTE_NOTIFICATIONS) {
                                NotificationsScreen(
                                    state = state,
                                    onMarkRead = viewModel::markNotificationRead,
                                    onMarkAllRead = viewModel::markAllNotificationsRead,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
        AnimatedVisibility(visible = showSplash, exit = fadeOut()) {
            SplashScreen()
        }
        }
    }
    }
}

@Composable
private fun SplashScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BottleGreenDeep),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.img_banglaid_icon_1797193508703),
            contentDescription = "BanglaID",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(104.dp)
                .clip(RoundedCornerShape(28.dp))
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "BanglaID",
            style = MaterialTheme.typography.headlineLarge,
            color = PureWhite,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "জাতীয় ডিজিটাল পরিচয় ও নাগরিক সেবা",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFA7F3D0)
        )
        Spacer(modifier = Modifier.height(22.dp))
        CircularProgressIndicator(color = EmeraldMint, modifier = Modifier.size(26.dp))
    }
}

@Composable
private fun TabIconWithOptionalBadge(
    tab: BottomNavTab,
    selected: Boolean,
    pendingApprovals: Int
) {
    val iconVector = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (tab.route == ROUTE_APPROVALS && pendingApprovals > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = BangladeshCrimson,
                    contentColor = PureWhite
                ) {
                    Text(pendingApprovals.toString())
                }
            }
        ) {
            Icon(imageVector = iconVector, contentDescription = tab.label.en)
        }
    } else {
        Icon(imageVector = iconVector, contentDescription = tab.label.en)
    }
}