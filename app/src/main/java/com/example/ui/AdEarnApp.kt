package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

enum class AdEarnTab(val title: String, val activeIcon: androidx.compose.ui.graphics.vector.ImageVector, val inactiveIcon: androidx.compose.ui.graphics.vector.ImageVector) {
    EARN("Earn Station", Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle),
    WALLET("Wallet & Plans", Icons.Filled.Wallet, Icons.Outlined.Wallet),
    ADMIN("Admin Console", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdEarnAppLayout(
    viewModel: AdEarnViewModel,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var currentTab by remember { mutableStateOf(AdEarnTab.EARN) }

    // Observers
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val activeAds by viewModel.activeAds.collectAsStateWithLifecycle()
    val allAds by viewModel.allAds.collectAsStateWithLifecycle()
    val subscriptionPlans by viewModel.subscriptionPlans.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()

    val watchingAd by viewModel.watchingAd.collectAsStateWithLifecycle()
    val watchProgress by viewModel.watchProgress.collectAsStateWithLifecycle()
    val watchSecondsLeft by viewModel.watchSecondsLeft.collectAsStateWithLifecycle()
    val earnedMessage by viewModel.earnedMessage.collectAsStateWithLifecycle()
    val interactiveOptionSelected by viewModel.interactiveOptionSelected.collectAsStateWithLifecycle()
    val uiNotice by viewModel.uiNotice.collectAsStateWithLifecycle()

    // Dialog state for Deposit and Withdraw
    var showDepositDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }

    // Alert snackbar or custom dialogs
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiNotice) {
        uiNotice?.let {
            snackbarHostState.showSnackbar(it, actionLabel = "Dismiss")
            viewModel.clearUiNotice()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(DarkSurface, DarkBackground)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(AccentGold)
                                .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CurrencyExchange,
                                contentDescription = "Logo",
                                tint = DarkBackground,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "AdEarn Wallet",
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = userProfile?.activeSubscriptionName ?: "Loading Account...",
                                color = AccentGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Display overall balance in header for immediate awareness
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .border(1.dp, DarkBorder, RoundedCornerShape(20.dp))
                            .clickable { showDepositDialog = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = "Balance Icon",
                                tint = AccentGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = String.format("$%,.2f", userProfile?.balance ?: 0.0),
                                color = AccentGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Consistent M3 style bottom navigation bar with safe-area support
            NavigationBar(
                containerColor = DarkSurface,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars,
                modifier = Modifier
                    .border(width = 1.dp, color = DarkBorder, shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                AdEarnTab.values().forEach { tab ->
                    val isSelected = currentTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentTab = tab },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                                contentDescription = tab.title,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DarkBackground,
                            selectedTextColor = AccentGold,
                            indicatorColor = AccentGold,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Current selected tab contents
            when (currentTab) {
                AdEarnTab.EARN -> EarnTabScreen(
                    activeAds = activeAds,
                    userProfile = userProfile,
                    viewModel = viewModel
                )
                AdEarnTab.WALLET -> WalletTabScreen(
                    userProfile = userProfile,
                    plans = subscriptionPlans,
                    transactions = transactions,
                    onDepositClick = { showDepositDialog = true },
                    onWithdrawClick = { showWithdrawDialog = true },
                    onBuyPlan = { plan -> viewModel.purchaseSubscription(plan) }
                )
                AdEarnTab.ADMIN -> AdminTabScreen(
                    allAds = allAds,
                    transactions = transactions,
                    viewModel = viewModel,
                    activeAdsCount = activeAds.size
                )
            }

            // Earned message prompt dialog
            earnedMessage?.let { msg ->
                AlertDialog(
                    onDismissRequest = { viewModel.clearEarnedMessage() },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            tint = AccentGreen,
                            contentDescription = "Success",
                            modifier = Modifier.size(48.dp)
                        )
                    },
                    title = {
                        Text(
                            text = "Reward Disbursed!",
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    text = {
                        Text(
                            text = msg,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = { viewModel.clearEarnedMessage() },
                            modifier = Modifier.testTag("dismiss_earned_btn")
                        ) {
                            Text("Collect & Continue", color = AccentGold, fontWeight = FontWeight.Bold)
                        }
                    },
                    containerColor = DarkSurface,
                    shape = RoundedCornerShape(16.dp)
                )
            }

            // Watching Ad overlay
            watchingAd?.let { ad ->
                AdWatchHUDOverlay(
                    ad = ad,
                    progress = watchProgress,
                    secondsLeft = watchSecondsLeft,
                    interactiveOptionSelected = interactiveOptionSelected,
                    onCancel = { viewModel.cancelWatching() },
                    onInteractiveOption = { option -> viewModel.selectInteractiveOption(ad, option) }
                )
            }

            // Deposit Form Dialog
            if (showDepositDialog) {
                DepositMockDialog(
                    onDismiss = { showDepositDialog = false },
                    onSubmit = { amount ->
                        viewModel.depositFunds(amount)
                        showDepositDialog = false
                    }
                )
            }

            // Withdraw Form Dialog
            if (showWithdrawDialog) {
                WithdrawMockDialog(
                    userBalance = userProfile?.balance ?: 0.0,
                    onDismiss = { showWithdrawDialog = false },
                    onSubmit = { amount, details ->
                        viewModel.requestWithdrawal(amount, details)
                        showWithdrawDialog = false
                    }
                )
            }
        }
    }
}

// ==================== TAB 1: EARN DISPLAY ====================
@Composable
fun EarnTabScreen(
    activeAds: List<AdConfig>,
    userProfile: UserProfile?,
    viewModel: AdEarnViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Multiplier Notice Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = AccentGold.copy(alpha = 0.08f)),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, AccentGold.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(AccentGold.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = "Trending Up",
                        tint = AccentGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Current Multiplier: ${userProfile?.multiplier ?: 1.0}x",
                        color = AccentGold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Your income rate is boosted by active subscription packages. Earn up to 5x!",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Available Ad Campaigns",
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        if (activeAds.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "No campaigns",
                        tint = TextMuted,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "No Active Campaigns Available",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Administrators have paused all displays. Check back shortly or deploy campaigns in the Admin Panel!",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(activeAds) { ad ->
                    AdCampaignCard(
                        ad = ad,
                        multiplier = userProfile?.multiplier ?: 1.0,
                        onWatchClick = { viewModel.startWatchingAd(ad) }
                    )
                }
            }
        }
    }
}

@Composable
fun AdCampaignCard(
    ad: AdConfig,
    multiplier: Double,
    onWatchClick: () -> Unit
) {
    // Elegant Campaign Card
    val finalReward = ad.rewardAmount * multiplier
    val cardColor = remember(ad.bannerColorHex) {
        try {
            Color(android.graphics.Color.parseColor(ad.bannerColorHex))
        } catch (_: Exception) {
            DarkSurface
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DarkBorder, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column {
            // Visual Banner top segment representing stylized ad header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(cardColor, cardColor.copy(alpha = 0.4f))
                        )
                    )
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = ad.type,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (ad.durationSeconds > 0) "${ad.durationSeconds}s Counter" else "Instant Banner",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(AccentGreen.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            .border(1.dp, AccentGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = String.format("$%,.2f Base", ad.rewardAmount),
                            color = AccentGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = ad.title,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = ad.description,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Estimated Earnings:",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                        Text(
                            text = String.format("$%,.2f", finalReward),
                            color = AccentGold,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Button(
                        onClick = onWatchClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentGold,
                            contentColor = DarkBackground
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                        modifier = Modifier
                            .testTag("watch_btn_${ad.id}")
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Watch",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (ad.type == "INTERACTIVE") "Interact" else "View Ad",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

// ==================== TAB 2: WALLET SCREEN ====================
@Composable
fun WalletTabScreen(
    userProfile: UserProfile?,
    plans: List<SubscriptionPlan>,
    transactions: List<WalletTransaction>,
    onDepositClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onBuyPlan: (SubscriptionPlan) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Wallet Dashboard Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AccentGold.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Total Account Wallet",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = String.format("$%,.2f", userProfile?.balance ?: 0.0),
                        color = AccentGold,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Lifetime Income",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                            Text(
                                text = String.format("$%,.2f", userProfile?.totalEarned ?: 0.0),
                                color = AccentGreen,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Total Withdrawn",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                            Text(
                                text = String.format("$%,.2f", userProfile?.totalWithdrawn ?: 0.0),
                                color = AccentBlue,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Buttons of Deposit or Withdraw
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onDepositClick,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wallet_deposit_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.AddCard, contentDescription = "Deposit", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Top Up", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Button(
                            onClick = onWithdrawClick,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wallet_withdraw_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.AccountBalance, contentDescription = "Withdraw", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Withdraw", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Subscriptions Segment
        item {
            Column {
                Text(
                    text = "Multiplier Booster Subscriptions",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Acquire premium boosters using your wallet balance. Only one is active at a time.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                plans.forEach { plan ->
                    SubscriptionPlanRow(
                        plan = plan,
                        currentMultiplier = userProfile?.multiplier ?: 1.0,
                        onPurchase = { onBuyPlan(plan) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        // Transactions segment
        item {
            Text(
                text = "Recent Transactions Ledger",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }

        if (transactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No recorded logs in ledger",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(transactions) { trans ->
                TransactionRow(trans = trans)
            }
        }
    }
}

@Composable
fun SubscriptionPlanRow(
    plan: SubscriptionPlan,
    currentMultiplier: Double,
    onPurchase: () -> Unit
) {
    val isActive = currentMultiplier == plan.multiplier && plan.isPurchased

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isActive) AccentGold else DarkBorder,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                color = if (isActive) AccentGold.copy(alpha = 0.15f) else TextSecondary.copy(alpha = 0.1f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Bolt",
                            tint = if (isActive) AccentGold else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = plan.name,
                            color = if (isActive) AccentGold else TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .background(AccentGold.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${plan.multiplier}x Income",
                                color = AccentGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text(
                    text = String.format("$%,.2f", plan.cost),
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = plan.description,
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (isActive) {
                Button(
                    onClick = { },
                    enabled = false,
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = AccentGold.copy(alpha = 0.15f),
                        disabledContentColor = AccentGold
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Verified, contentDescription = "Active", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Currently Activated Booster", fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedButton(
                    onClick = onPurchase,
                    border = BorderStroke(1.dp, AccentGold),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentGold),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("buy_plan_${plan.id}")
                ) {
                    Text("Purchase & Activate Plan", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TransactionRow(trans: WalletTransaction) {
    val isEarning = trans.type == "AD_EARNING" || trans.type == "DEPOSIT"
    val isPending = trans.status == "PENDING"
    val isRejected = trans.status == "REJECTED"

    val statusColor = when (trans.status) {
        "PENDING" -> AccentGold
        "APPROVED", "COMPLETED" -> AccentGreen
        "REJECTED" -> Color.Red
        else -> TextSecondary
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.8f)),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DarkBorder, RoundedCornerShape(10.dp)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            color = when (trans.type) {
                                "AD_EARNING" -> AccentGold.copy(alpha = 0.1f)
                                "DEPOSIT" -> AccentGreen.copy(alpha = 0.1f)
                                "SUBSCRIPTION_PURCHASE" -> Color.Red.copy(alpha = 0.1f)
                                else -> AccentBlue.copy(alpha = 0.1f)
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val iconVector = when (trans.type) {
                        "AD_EARNING" -> Icons.Default.PersonalVideo
                        "DEPOSIT" -> Icons.Default.ArrowDownward
                        "SUBSCRIPTION_PURCHASE" -> Icons.Default.Bolt
                        else -> Icons.Default.ArrowUpward
                    }
                    val iconTint = when (trans.type) {
                        "AD_EARNING" -> AccentGold
                        "DEPOSIT" -> AccentGreen
                        "SUBSCRIPTION_PURCHASE" -> AccentGold
                        else -> AccentBlue
                    }
                    Icon(
                        imageVector = iconVector,
                        contentDescription = trans.type,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = trans.description,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = when (trans.type) {
                                "AD_EARNING" -> "Ad Watching Reward"
                                "DEPOSIT" -> "Wallet Credit Load"
                                "SUBSCRIPTION_PURCHASE" -> "Booster Cost"
                                else -> "Withdrawal Transfer"
                            },
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .background(TextMuted, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = trans.status,
                            color = statusColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = String.format("%s$%,.2f", if (isEarning) "+" else "", trans.amount),
                color = if (isEarning) AccentGreen else if (isPending) AccentGold else if (isRejected) TextMuted else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

// ==================== TAB 3: ADMIN CONSOLE ====================
@Composable
fun AdminTabScreen(
    allAds: List<AdConfig>,
    transactions: List<WalletTransaction>,
    viewModel: AdEarnViewModel,
    activeAdsCount: Int
) {
    val coroutineScope = rememberCoroutineScope()
    var isDeployingAd by remember { mutableStateOf(false) }

    // Custom Formulary Input State
    var adTitle by remember { mutableStateOf("") }
    var adDesc by remember { mutableStateOf("") }
    var adType by remember { mutableStateOf("VIDEO") } // VIDEO, BANNER, INTERACTIVE
    var adDuration by remember { mutableStateOf("5") }
    var adPayAmount by remember { mutableStateOf("0.50") }
    var adColorHex by remember { mutableStateOf("#3F51B5") }

    val pendingWithdrawals = remember(transactions) {
        transactions.filter { it.type == "WITHDRAWAL" && it.status == "PENDING" }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Platform Telemetry Widget
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AccentGold.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Platform Telemetry",
                        color = AccentGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TelemetryMetric(title = "Running Campaigns", valStr = "${allAds.size} ($activeAdsCount Active)")
                        TelemetryMetric(title = "Withdrawal Requests", valStr = "${pendingWithdrawals.size} Pending")
                    }
                }
            }
        }

        // Section: CREATE CAMPAIGN
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DarkBorder, RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AddBox, contentDescription = "Add Campaign", tint = AccentGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Create Ad Campaign",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        IconButton(onClick = { isDeployingAd = !isDeployingAd }) {
                            Icon(
                                imageVector = if (isDeployingAd) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle Section",
                                tint = TextSecondary
                            )
                        }
                    }

                    if (isDeployingAd) {
                        Spacer(modifier = Modifier.height(12.dp))

                        // Camp title
                        OutlinedTextField(
                            value = adTitle,
                            onValueChange = { adTitle = it },
                            label = { Text("Campaign Name", color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = AccentGold,
                                unfocusedBorderColor = DarkBorder
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_ad_title_input")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Description
                        OutlinedTextField(
                            value = adDesc,
                            onValueChange = { adDesc = it },
                            label = { Text("Campaign Short Description", color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = AccentGold,
                                unfocusedBorderColor = DarkBorder
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Type radio-like selection buttons
                        Text("Ad View Format", color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("VIDEO", "BANNER", "INTERACTIVE").forEach { t ->
                                val active = adType == t
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) AccentGold else DarkSurfaceHover)
                                        .border(1.dp, if (active) AccentGold else DarkBorder, RoundedCornerShape(8.dp))
                                        .clickable {
                                            adType = t
                                            // auto-fill duration recommendations
                                            adDuration = when (t) {
                                                "BANNER" -> "0"
                                                "VIDEO" -> "5"
                                                else -> "8"
                                            }
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = t,
                                        color = if (active) DarkBackground else TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Duration
                            OutlinedTextField(
                                value = adDuration,
                                onValueChange = { adDuration = it.filter { c -> c.isDigit() } },
                                label = { Text("Duration (Sec)", color = TextSecondary) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    focusedBorderColor = AccentGold,
                                    unfocusedBorderColor = DarkBorder
                                ),
                                shape = RoundedCornerShape(10.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )

                            // payout amount
                            OutlinedTextField(
                                value = adPayAmount,
                                onValueChange = { adPayAmount = it },
                                label = { Text("Base Payout ($)", color = TextSecondary) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    focusedBorderColor = AccentGold,
                                    unfocusedBorderColor = DarkBorder
                                ),
                                shape = RoundedCornerShape(10.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Custom Hex Color block selector
                        Text("Style Palette Color (Hex)", color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf("#4F46E5", "#0891B2", "#DC2626", "#059669", "#D97706").forEach { hex ->
                                val selectHex = adColorHex == hex
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(hex)))
                                        .border(
                                            width = if (selectHex) 3.dp else 0.dp,
                                            color = Color.White,
                                            shape = CircleShape
                                        )
                                        .clickable { adColorHex = hex }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = {
                                if (adTitle.isBlank() || adDesc.isBlank()) return@Button
                                val seconds = adDuration.toIntOrNull() ?: 5
                                val pay = adPayAmount.toDoubleOrNull() ?: 1.0
                                viewModel.addNewAd(adTitle, adDesc, adType, seconds, pay, adColorHex)

                                // Reset form inputs
                                adTitle = ""
                                adDesc = ""
                                isDeployingAd = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentGold, contentColor = DarkBackground),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("deploy_ad_submit")
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = "Deploy", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Deploy Live Campaign", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Section: PENDING MODERATIONS WITHDRAWALS
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Pending, contentDescription = "Moderations", tint = AccentGold)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        "Moderate Withdrawal Requests",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        "Approve or deny simulated financial ledger transfers below.",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        if (pendingWithdrawals.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No pending withdrawal approvals queued", color = TextMuted, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(pendingWithdrawals) { trans ->
                AdminWithdrawalModeratorRow(
                    trans = trans,
                    onApprove = { viewModel.approveTransaction(trans) }
                )
            }
        }

        // Section: EXISTING LIVE CAMPAIGNS (Editable / Delete option)
        item {
            Text(
                "Running Campaigns Board",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        if (allAds.isEmpty()) {
            item {
                Text("No campaigns deployed currently.", color = TextSecondary, fontSize = 13.sp)
            }
        } else {
            items(allAds) { ad ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.9f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DarkBorder, RoundedCornerShape(10.dp)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ad.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Format: ${ad.type} (${ad.durationSeconds}s)  • Rewards: $${ad.rewardAmount}", color = TextSecondary, fontSize = 12.sp)
                        }

                        IconButton(
                            onClick = { viewModel.deleteAd(ad) },
                            modifier = Modifier.testTag("admin_delete_ad_btn_${ad.id}")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Archive", tint = Color.Red.copy(alpha = 0.8f))
                        }
                    }
                }
            }
        }

        // Section: HARD PLATFORM RESET
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { viewModel.resetWholeSystem() },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.15f), contentColor = Color.Red),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_hard_reset_btn"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color.Red)
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "Purge", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Factory Purge Account Database", fontWeight = FontWeight.Black, fontSize = 13.sp)
            }
        }
    }
}



@Composable
fun TelemetryMetric(title: String, valStr: String) {
    Box(
        modifier = Modifier
            .background(DarkBackground, RoundedCornerShape(8.dp))
            .border(1.dp, DarkBorder, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(title, color = TextMuted, fontSize = 11.sp)
            Text(valStr, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AdminWithdrawalModeratorRow(
    trans: WalletTransaction,
    onApprove: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AccentGold.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Withdrawal Request Queue", color = AccentGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(trans.description, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                Text(
                    text = String.format("$%,.2f", -trans.amount),
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onApprove,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGreen, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_approve_withdraw_${trans.id}")
                        .height(38.dp),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Filled.Check, contentDescription = "Approve", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Approve Payout", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==================== SUB COMPONENT: AD WATCH OVERLAY (M3 TIMER HUD) ====================
@Composable
fun AdWatchHUDOverlay(
    ad: AdConfig,
    progress: Float,
    secondsLeft: Int,
    interactiveOptionSelected: String?,
    onCancel: () -> Unit,
    onInteractiveOption: (String) -> Unit
) {
    Dialog(
        onDismissRequest = {}, // Force standard counter block completion
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false // Stretch to modern viewport
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE0050811)) // Immersive atmospheric dark backdrop
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(DarkSurface)
                    .border(1.dp, AccentGold.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .background(AccentGold.copy(alpha = 0.15f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = ad.type,
                            color = AccentGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = onCancel,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close Indicator", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Atmospheric Simulated TV / Interactive Visual Screen Frame
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = when (ad.type) {
                                "VIDEO" -> Icons.Default.OndemandVideo
                                "BANNER" -> Icons.Default.BackupTable
                                else -> Icons.Default.SportsEsports
                            },
                            contentDescription = "Playing Player",
                            tint = AccentGold.copy(alpha = 0.35f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = ad.title,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Simulating Secured Media Stream...",
                            color = TextMuted,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Timer Digital Ticker text
                if (secondsLeft > 0) {
                    Text(
                        text = "0:${String.format("%02d", secondsLeft)}",
                        color = AccentGold,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Viewing is mandatory to secure balance payout.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                } else if (ad.type == "INTERACTIVE") {
                    // Quiz/Interactions
                    Text(
                        text = "Interactive Check: Help Us Improve!",
                        color = AccentGold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Select a core topic feature of the campaign to authorize your reward payout:",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    val options = listOf("Highly Affordable", "Beautiful Dynamic UI", "Secure & Trustworthy")
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        options.forEach { opt ->
                            val selected = interactiveOptionSelected == opt
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) AccentGold else DarkSurfaceHover)
                                    .border(
                                        1.dp,
                                        if (selected) AccentGold else DarkBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onInteractiveOption(opt) }
                                    .padding(vertical = 10.dp, horizontal = 16.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = opt,
                                        color = if (selected) DarkBackground else TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    if (selected) {
                                        Icon(
                                            Icons.Filled.CheckCircle,
                                            contentDescription = "Selected Check",
                                            tint = DarkBackground,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Transferring Payout Credits...",
                        color = AccentGreen,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Linear beautiful gauge progress bar
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = AccentGold,
                    trackColor = DarkBorder
                )
            }
        }
    }
}

// ==================== SUB COMPONENT: DEPOSIT MOCK DIALOG ====================
@Composable
fun DepositMockDialog(
    onDismiss: () -> Unit,
    onSubmit: (Double) -> Unit
) {
    var depositAmount by remember { mutableStateOf("25.00") }
    val focusManager = LocalFocusManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Simulate Deposit Payment", fontWeight = FontWeight.Bold, color = TextPrimary) },
        text = {
            Column {
                Text(
                    "Simulate load funds into your standard wallet ledger account. No real credit cards or transfers required on this local build.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = depositAmount,
                    onValueChange = { depositAmount = it },
                    label = { Text("Funds to Add ($)", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = AccentGold,
                        unfocusedBorderColor = DarkBorder
                    ),
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deposit_amount_field")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Shortcuts for faster loading
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("15.00", "50.00", "100.00").forEach { item ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(DarkSurfaceHover)
                                .border(1.dp, DarkBorder, RoundedCornerShape(6.dp))
                                .clickable { depositAmount = item }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+$item", color = AccentGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = depositAmount.toDoubleOrNull() ?: 0.0
                    if (amt > 0) onSubmit(amt)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentGreen, contentColor = Color.White),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("deposit_confirm_btn")
            ) {
                Text("Approve Simulation", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
        containerColor = DarkSurface,
        shape = RoundedCornerShape(16.dp)
    )
}

// ==================== SUB COMPONENT: WITHDRAW MOCK DIALOG ====================
@Composable
fun WithdrawMockDialog(
    userBalance: Double,
    onDismiss: () -> Unit,
    onSubmit: (Double, String) -> Unit
) {
    var withdrawAmount by remember { mutableStateOf("10.00") }
    var withdrawDetails by remember { mutableStateOf("selim69se@gmail.com") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Request Ledger Withdrawal", fontWeight = FontWeight.Bold, color = TextPrimary) },
        text = {
            Column {
                Text(
                    "Submit withdrawal of earnings to external payment credentials. The transaction will queue in Admin Console moderation for platform approval.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = withdrawAmount,
                    onValueChange = { withdrawAmount = it },
                    label = { Text("Transfer Value ($)", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = AccentGold,
                        unfocusedBorderColor = DarkBorder
                    ),
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("withdraw_amount_field")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = withdrawDetails,
                    onValueChange = { withdrawDetails = it },
                    label = { Text("Paypal Email / Bank Details", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = AccentGold,
                        unfocusedBorderColor = DarkBorder
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("withdraw_details_field")
                )
                
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        text = String.format("Spendable Balance: $%,.2f", userBalance),
                        color = AccentGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = withdrawAmount.toDoubleOrNull() ?: 0.0
                    if (amt > 0 && amt <= userBalance && withdrawDetails.isNotBlank()) {
                        onSubmit(amt, withdrawDetails)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = Color.White),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("withdraw_confirm_btn")
            ) {
                Text("Submit Request", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
        containerColor = DarkSurface,
        shape = RoundedCornerShape(16.dp)
    )
}
