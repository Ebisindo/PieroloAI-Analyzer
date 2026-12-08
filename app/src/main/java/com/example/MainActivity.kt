package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.remote.SaaSRepository
import com.example.data.remote.TradingEcosystemRepository
import com.example.data.remote.authStateFlow
import com.example.data.remote.signOutFromGoogle
import com.example.domain.PartnerLifecycleState
import com.example.domain.PaymentOrderDoc
import com.example.domain.SaaSPlanCode
import com.example.ui.AnalyzerViewModel
import com.example.ui.SaaSProfileUiState
import com.example.ui.SaaSViewModel
import com.example.ui.TradingEcosystemViewModel
import com.example.ui.components.FloatingBrokerPartnerWidget
import com.example.ui.components.PieroloDrawerContent
import com.example.ui.components.PieroloRoute
import com.example.ui.components.PieroloTopHeader
import com.example.ui.components.SaaSPaymentCheckoutDialog
import com.example.ui.components.SaaSSubscriptionCard
import com.example.ui.screens.ArchiveScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DeskScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IntelligenceModuleTab
import com.example.ui.screens.MarketIntelligenceScreen
import com.example.ui.screens.MetaTraderConnectScreen
import com.example.ui.screens.MethodologyScreen
import com.example.ui.screens.PlatformOverviewScreen
import com.example.ui.screens.PricingScreen
import com.example.ui.screens.RangeLabScreen
import com.example.ui.screens.ResourcesScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.theme.EmeraldBull
import com.example.ui.theme.EmeraldBullDim
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PieroloTheme
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PieroloTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { /* authStateFlow automatically advances */ })
    } else {
        key(user.uid) {
            PieroloAuthenticatedApp(currentUserId = user.uid)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PieroloAuthenticatedApp(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val analyzerViewModel: AnalyzerViewModel = viewModel(key = currentUserId)
    val saasViewModel: SaaSViewModel = viewModel(
        key = "saas_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                SaaSViewModel(SaaSRepository(db), currentUserId)
            }
        }
    )

    val tradingEcoViewModel: TradingEcosystemViewModel = viewModel(
        key = "eco_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                TradingEcosystemViewModel(TradingEcosystemRepository(db), currentUserId)
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: PieroloRoute.HOME.route

    val formState by analyzerViewModel.formState.collectAsStateWithLifecycle()
    val analysisState by analyzerViewModel.analysisState.collectAsStateWithLifecycle()
    val history by analyzerViewModel.savedHistory.collectAsStateWithLifecycle()
    val brokerState by analyzerViewModel.brokerState.collectAsStateWithLifecycle()
    val saasProfileState by saasViewModel.profileState.collectAsStateWithLifecycle()
    val saasFeedback by saasViewModel.actionFeedback.collectAsStateWithLifecycle()
    val gatewayConfig by saasViewModel.gatewayConfig.collectAsStateWithLifecycle()
    val userOrders by saasViewModel.userOrders.collectAsStateWithLifecycle()
    val adminPaymentQueue by saasViewModel.adminPaymentQueue.collectAsStateWithLifecycle()
    val subscriptionEvents by saasViewModel.subscriptionEvents.collectAsStateWithLifecycle()

    val cloudBrokers by tradingEcoViewModel.cloudBrokers.collectAsStateWithLifecycle()
    val mtConnections by tradingEcoViewModel.mtConnections.collectAsStateWithLifecycle()
    val activeMtConnection by tradingEcoViewModel.activeMtConnection.collectAsStateWithLifecycle()
    val journalEntries by tradingEcoViewModel.journalEntries.collectAsStateWithLifecycle()
    val scoreboard by tradingEcoViewModel.scoreboard.collectAsStateWithLifecycle()
    val calendarSummaryByDate by tradingEcoViewModel.calendarSummaryByDate.collectAsStateWithLifecycle()
    val ecoFeedback by tradingEcoViewModel.feedback.collectAsStateWithLifecycle()

    val mergedBrokers = remember(brokerState.brokers, cloudBrokers) {
        tradingEcoViewModel.mergeCatalogBrokers(brokerState.brokers, cloudBrokers)
    }
    val directoryBrokers = remember(mergedBrokers) {
        mergedBrokers.filter {
            it.isPublishedInDirectory &&
                it.lifecycleState != PartnerLifecycleState.SUSPENDED &&
                it.lifecycleState != PartnerLifecycleState.ARCHIVED
        }
    }
    val configuredAdBrokers = remember(mergedBrokers) {
        tradingEcoViewModel.filterConfiguredAdvertisingBrokers(mergedBrokers)
    }
    val metaTraderBrokers = remember(mergedBrokers) {
        tradingEcoViewModel.filterMetaTraderOnboardingBrokers(mergedBrokers)
    }

    var selectedIntelligenceTab by rememberSaveable { mutableStateOf(IntelligenceModuleTab.MARKET_BIAS) }
    var preselectedMtBrokerId by rememberSaveable { mutableStateOf<String?>(null) }
    var showSaaSSheet by rememberSaveable { mutableStateOf(false) }
    var sheetCheckoutPlanCode by rememberSaveable { mutableStateOf<String?>(null) }
    var sheetResumeOrder by remember { mutableStateOf<PaymentOrderDoc?>(null) }

    val readySaas = saasProfileState as? SaaSProfileUiState.Ready
    val isSuperAdmin = readySaas?.let { it.verifiedSuperAdmin || it.profile.isSuperAdmin } == true
    val tierBadgeLabel = readySaas?.profile?.resolvedPlan?.code ?: "FREE"
    val userEmail = readySaas?.profile?.email.orEmpty()

    LaunchedEffect(saasProfileState) {
        if (readySaas != null) {
            analyzerViewModel.syncVerifiedSuperAdminStatus(
                isSuperAdmin = readySaas.verifiedSuperAdmin || readySaas.profile.isSuperAdmin,
                email = readySaas.profile.email
            )
        }
    }

    val navigateTo: (PieroloRoute) -> Unit = { target ->
        navController.navigate(target.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openIntelligenceModule: (IntelligenceModuleTab) -> Unit = { tab ->
        selectedIntelligenceTab = tab
        navigateTo(PieroloRoute.MARKET_ANALYSIS)
    }

    val handleSignOut: () -> Unit = {
        showSaaSSheet = false
        scope.launch { drawerState.close() }
        signOutFromGoogle(
            credentialManager = credentialManager,
            scope = scope
        )
    }

    if (currentRoute != PieroloRoute.HOME.route) {
        BackHandler {
            navigateTo(PieroloRoute.HOME)
        }
    }

    val compactBottomDestinations = remember {
        listOf(
            PieroloRoute.HOME,
            PieroloRoute.DESK,
            PieroloRoute.METATRADER,
            PieroloRoute.ARCHIVE,
            PieroloRoute.PRICING
        )
    }

    val railDestinations = remember(isSuperAdmin) {
        buildList {
            add(PieroloRoute.HOME)
            add(PieroloRoute.DESK)
            add(PieroloRoute.MARKET_ANALYSIS)
            add(PieroloRoute.RANGE_LAB)
            add(PieroloRoute.METATRADER)
            add(PieroloRoute.ARCHIVE)
            add(PieroloRoute.PRICING)
            if (isSuperAdmin) {
                add(PieroloRoute.RULES)
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            PieroloDrawerContent(
                currentRoute = currentRoute,
                userEmail = userEmail,
                tierBadgeLabel = tierBadgeLabel,
                isSuperAdmin = isSuperAdmin,
                onNavigate = { target ->
                    scope.launch { drawerState.close() }
                    navigateTo(target)
                },
                onSignOut = handleSignOut
            )
        }
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
        ) {
            val useNavigationRail = maxWidth >= 600.dp
            val useWideHeaderLinks = maxWidth >= 880.dp

            Image(
                painter = painterResource(id = R.drawable.img_platform_logo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alpha = 0.06f,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .align(Alignment.Center)
            )

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    PieroloTopHeader(
                        currentRoute = currentRoute,
                        isWideScreen = useWideHeaderLinks,
                        isSuperAdmin = isSuperAdmin,
                        tierBadgeLabel = tierBadgeLabel,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onNavigate = navigateTo,
                        onOpenSaaSSheet = { showSaaSSheet = true }
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(containerColor = SlateSurface) {
                            compactBottomDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                val shortLabel = when (dest) {
                                    PieroloRoute.DESK -> "Analyzer"
                                    PieroloRoute.MARKET_ANALYSIS -> "Intel"
                                    PieroloRoute.METATRADER -> "MT4/5"
                                    PieroloRoute.ARCHIVE -> "Journal"
                                    else -> dest.title
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.title
                                        )
                                    },
                                    label = { Text(shortLabel) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = EmeraldBull,
                                        selectedTextColor = EmeraldBull,
                                        indicatorColor = EmeraldBullDim,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = SlateSurface,
                            header = {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_pierolo_foreground),
                                    contentDescription = stringResource(R.string.app_name),
                                    modifier = Modifier
                                        .padding(vertical = 8.dp)
                                        .size(36.dp)
                                )
                            },
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            railDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.title
                                        )
                                    },
                                    label = { Text(dest.title) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = EmeraldBull,
                                        selectedTextColor = TextPrimary,
                                        indicatorColor = EmeraldBullDim,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag("rail_${dest.route}")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = PieroloRoute.HOME.route,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 980.dp)
                        ) {
                            composable(PieroloRoute.HOME.route) {
                                HomeScreen(
                                    formState = formState,
                                    saasProfileState = saasProfileState,
                                    activeMtConnection = activeMtConnection,
                                    scoreboard = scoreboard,
                                    calendarSummaryByDate = calendarSummaryByDate,
                                    onAnalyzeChart = { navigateTo(PieroloRoute.DESK) },
                                    onExplorePlatform = { navigateTo(PieroloRoute.PLATFORM) },
                                    onOpenIntelligenceModule = openIntelligenceModule,
                                    onOpenRiskManagement = { navigateTo(PieroloRoute.RANGE_LAB) },
                                    onOpenMethodology = { navigateTo(PieroloRoute.METHODOLOGY) },
                                    onOpenPricing = { navigateTo(PieroloRoute.PRICING) },
                                    onOpenResources = { navigateTo(PieroloRoute.RESOURCES) },
                                    onOpenMetaTrader = { navigateTo(PieroloRoute.METATRADER) },
                                    onOpenJournalCalendar = { navigateTo(PieroloRoute.ARCHIVE) }
                                )
                            }

                            composable(PieroloRoute.PLATFORM.route) {
                                PlatformOverviewScreen(
                                    brokerState = brokerState,
                                    directoryBrokers = directoryBrokers,
                                    isSuperAdmin = isSuperAdmin,
                                    onOpenAnalyzer = { navigateTo(PieroloRoute.DESK) },
                                    onOpenMethodology = { navigateTo(PieroloRoute.METHODOLOGY) },
                                    onOpenMetaTrader = { brokerId ->
                                        preselectedMtBrokerId = brokerId
                                        navigateTo(PieroloRoute.METATRADER)
                                    },
                                    onOpenSuperAdminConsole = { navigateTo(PieroloRoute.RULES) }
                                )
                            }

                            composable(PieroloRoute.MARKET_ANALYSIS.route) {
                                MarketIntelligenceScreen(
                                    selectedTab = selectedIntelligenceTab,
                                    formState = formState,
                                    onSelectTab = { selectedIntelligenceTab = it },
                                    onLaunchChartAnalyzer = { navigateTo(PieroloRoute.DESK) },
                                    onOpenRiskManagement = { navigateTo(PieroloRoute.RANGE_LAB) }
                                )
                            }

                            composable(PieroloRoute.DESK.route) {
                                DeskScreen(
                                    formState = formState,
                                    analysisState = analysisState,
                                    isSampleAiMode = analyzerViewModel.isSampleAiMode,
                                    saasProfileState = saasProfileState,
                                    saasQuotaBlockedMessage = saasFeedback.quotaBlockedMessage,
                                    onOpenSaaSPlans = { showSaaSSheet = true },
                                    onInstrumentFilterChange = analyzerViewModel::updateInstrumentFilter,
                                    onPairChange = analyzerViewModel::updatePair,
                                    onToggleM5Refinement = analyzerViewModel::toggleM5Refinement,
                                    onChartSelected = analyzerViewModel::onChartSelected,
                                    onRemoveChart = analyzerViewModel::removeChart,
                                    onRangeHighChange = analyzerViewModel::updateRangeHigh,
                                    onRangeLowChange = analyzerViewModel::updateRangeLow,
                                    onCurrentPriceChange = analyzerViewModel::updateCurrentPrice,
                                    onStopLossChange = analyzerViewModel::updateStopLoss,
                                    onTakeProfitChange = analyzerViewModel::updateTakeProfit,
                                    onAccountBalanceChange = analyzerViewModel::updateAccountBalance,
                                    onRiskPercentChange = analyzerViewModel::updateRiskPercent,
                                    onLoadSampleLevels = analyzerViewModel::loadEducationalExampleLevels,
                                    onRunAnalysis = {
                                        analyzerViewModel.runAnalysis(
                                            consumeSaaSCredit = {
                                                saasViewModel.consumeCreditForAnalysis().map { Unit }
                                            },
                                            onReportCompleted = { report, equityUsd ->
                                                saasViewModel.syncCloudAnalysis(report, equityUsd)
                                            }
                                        )
                                    },
                                    onResetDesk = analyzerViewModel::resetDesk
                                )
                            }

                            composable(PieroloRoute.RANGE_LAB.route) {
                                RangeLabScreen(
                                    formState = formState,
                                    onInstrumentFilterChange = analyzerViewModel::updateInstrumentFilter,
                                    onPairChange = analyzerViewModel::updatePair,
                                    onRangeHighChange = analyzerViewModel::updateRangeHigh,
                                    onRangeLowChange = analyzerViewModel::updateRangeLow,
                                    onCurrentPriceChange = analyzerViewModel::updateCurrentPrice,
                                    onStopLossChange = analyzerViewModel::updateStopLoss,
                                    onTakeProfitChange = analyzerViewModel::updateTakeProfit,
                                    onAccountBalanceChange = analyzerViewModel::updateAccountBalance,
                                    onRiskPercentChange = analyzerViewModel::updateRiskPercent,
                                    onMaxRiskLimitChange = analyzerViewModel::updateMaxRiskLimit,
                                    onMaxDailyLossChange = analyzerViewModel::updateMaxDailyLoss,
                                    onEquilibriumToleranceChange = analyzerViewModel::updateEquilibriumTolerance,
                                    onLoadSampleLevels = analyzerViewModel::loadEducationalExampleLevels
                                )
                            }

                            composable(PieroloRoute.METHODOLOGY.route) {
                                MethodologyScreen(
                                    isSampleAiMode = analyzerViewModel.isSampleAiMode,
                                    livePositionPercent = formState.liveDealingRange?.positionPercent,
                                    onOpenAnalyzer = { navigateTo(PieroloRoute.DESK) },
                                    onOpenMarketIntelligence = openIntelligenceModule
                                )
                            }

                            composable(PieroloRoute.PRICING.route) {
                                PricingScreen(
                                    saasProfileState = saasProfileState,
                                    saasFeedback = saasFeedback,
                                    gatewayConfig = gatewayConfig,
                                    userOrders = userOrders,
                                    subscriptionEvents = subscriptionEvents,
                                    onDowngradeToFree = saasViewModel::downgradeToFree,
                                    onStartGatewayCheckout = saasViewModel::startGatewayCheckout,
                                    onSubmitGatewayReference = saasViewModel::submitGatewayReference,
                                    onSubmitCryptoRemittance = saasViewModel::submitCryptoRemittance,
                                    onClearCheckoutSession = saasViewModel::clearCheckoutSession,
                                    onSeedAdminPlans = saasViewModel::seedCatalogAsAdmin,
                                    onSignOut = handleSignOut
                                )
                            }

                            composable(PieroloRoute.METATRADER.route) {
                                MetaTraderConnectScreen(
                                    brokers = metaTraderBrokers,
                                    mtConnections = mtConnections,
                                    formState = formState,
                                    feedback = ecoFeedback,
                                    preselectedBrokerId = preselectedMtBrokerId,
                                    onSaveConnection = { platform, brokerId, brokerName, serverName, accountLogin, accountMode, equityUsd ->
                                        tradingEcoViewModel.saveMtConnection(
                                            platform = platform,
                                            brokerId = brokerId,
                                            brokerName = brokerName,
                                            serverName = serverName,
                                            accountLogin = accountLogin,
                                            accountMode = accountMode,
                                            equityUsd = equityUsd
                                        )
                                    },
                                    onSetActiveConnection = tradingEcoViewModel::setActiveMtConnection,
                                    onDeleteConnection = tradingEcoViewModel::deleteMtConnection,
                                    onOpenBrokerReferral = { broker ->
                                        if (broker.referralUrl.startsWith("https://")) {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(broker.referralUrl)))
                                            }
                                        }
                                    }
                                )
                            }

                            composable(PieroloRoute.ARCHIVE.route) {
                                ArchiveScreen(
                                    history = history,
                                    journalEntries = journalEntries,
                                    scoreboard = scoreboard,
                                    calendarSummaryByDate = calendarSummaryByDate,
                                    activeMtConnection = activeMtConnection,
                                    formState = formState,
                                    defaultUtcDate = tradingEcoViewModel.currentUtcDate(),
                                    ecosystemFeedback = ecoFeedback,
                                    onLogTradeEntry = { pair, dir, plat, bId, out, entry, sl, tp, lot, pnl, r, dateUtc, notes ->
                                        tradingEcoViewModel.logTradeJournalEntry(
                                            pair = pair,
                                            direction = dir,
                                            platformType = plat,
                                            brokerId = bId,
                                            outcome = out,
                                            entryPrice = entry,
                                            stopLoss = sl,
                                            takeProfit = tp,
                                            lotSize = lot,
                                            pnlUsd = pnl,
                                            realizedR = r,
                                            tradeDateUtc = dateUtc,
                                            notes = notes
                                        )
                                    },
                                    onUpdateTradeOutcome = { id, out, pnl, r ->
                                        tradingEcoViewModel.updateTradeOutcome(id, out, pnl, r)
                                    },
                                    onDeleteTradeEntry = tradingEcoViewModel::deleteTradeJournalEntry,
                                    onDeleteItem = analyzerViewModel::deleteHistoryItem,
                                    onClearAll = analyzerViewModel::clearHistory
                                )
                            }

                            composable(PieroloRoute.RESOURCES.route) {
                                ResourcesScreen(
                                    onOpenAnalyzer = { navigateTo(PieroloRoute.DESK) },
                                    onOpenRiskLab = { navigateTo(PieroloRoute.RANGE_LAB) },
                                    onOpenPricing = { navigateTo(PieroloRoute.PRICING) }
                                )
                            }

                            composable(PieroloRoute.RULES.route) {
                                RulesScreen(
                                    isSampleAiMode = analyzerViewModel.isSampleAiMode,
                                    brokerState = brokerState,
                                    directoryBrokers = directoryBrokers,
                                    saasProfileState = saasProfileState,
                                    saasFeedback = saasFeedback,
                                    gatewayConfig = gatewayConfig,
                                    userOrders = userOrders,
                                    adminOrders = adminPaymentQueue,
                                    subscriptionEvents = subscriptionEvents,
                                    onDowngradeToFree = saasViewModel::downgradeToFree,
                                    onStartGatewayCheckout = saasViewModel::startGatewayCheckout,
                                    onSubmitGatewayReference = saasViewModel::submitGatewayReference,
                                    onSubmitCryptoRemittance = saasViewModel::submitCryptoRemittance,
                                    onSaveGatewayConfig = saasViewModel::saveGatewayConfigAsAdmin,
                                    onApproveOrder = saasViewModel::approvePaymentOrderAsAdmin,
                                    onRejectOrder = saasViewModel::rejectPaymentOrderAsAdmin,
                                    onClearCheckoutSession = saasViewModel::clearCheckoutSession,
                                    onSeedAdminPlans = saasViewModel::seedCatalogAsAdmin,
                                    onSignOut = handleSignOut,
                                    onSandboxConfirmationChange = analyzerViewModel::setSandboxConfirmationChecked,
                                    onUnlockSandbox = analyzerViewModel::unlockLocalSuperAdminSandbox,
                                    onLockSession = analyzerViewModel::lockSuperAdminSession,
                                    onAttemptSelfPromotion = analyzerViewModel::attemptTenantSelfPromotion,
                                    onSelectBroker = analyzerViewModel::selectBroker,
                                    onUpdateEditor = analyzerViewModel::updateBrokerEditor,
                                    onSaveBrokerConfig = {
                                        analyzerViewModel.saveSelectedBrokerIbConfig { updated ->
                                            if (isSuperAdmin) {
                                                tradingEcoViewModel.publishBrokerConfigAsAdmin(updated)
                                            }
                                        }
                                    },
                                    onTransitionLifecycle = { targetState ->
                                        analyzerViewModel.transitionSelectedBrokerLifecycle(targetState) { updated ->
                                            if (isSuperAdmin) {
                                                tradingEcoViewModel.publishBrokerConfigAsAdmin(updated)
                                            }
                                        }
                                    },
                                    onToggleAddBrokerForm = analyzerViewModel::toggleAddBrokerForm,
                                    onUpdateAddBrokerDraft = analyzerViewModel::updateAddBrokerDraft,
                                    onRegisterSpecialBroker = {
                                        analyzerViewModel.registerNewSpecialBroker { created ->
                                            if (isSuperAdmin) {
                                                tradingEcoViewModel.publishBrokerConfigAsAdmin(created)
                                            }
                                        }
                                    },
                                    onRemoveCustomBroker = analyzerViewModel::removeSelectedCustomBroker
                                )
                            }
                        }

                        FloatingBrokerPartnerWidget(
                            configuredBrokers = configuredAdBrokers,
                            isSuperAdmin = isSuperAdmin,
                            onOpenBrokerReferral = { broker ->
                                if (broker.referralUrl.startsWith("https://")) {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(broker.referralUrl)))
                                    }
                                }
                            },
                            onConnectMetaTrader = { broker ->
                                preselectedMtBrokerId = broker.brokerId
                                navigateTo(PieroloRoute.METATRADER)
                            },
                            onOpenAdminBrokerConfig = {
                                if (isSuperAdmin) navigateTo(PieroloRoute.RULES)
                            },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 12.dp, bottom = 12.dp)
                        )
                    }
                }
            }

            if (showSaaSSheet) {
                ModalBottomSheet(
                    onDismissRequest = {
                        saasViewModel.clearFeedback()
                        showSaaSSheet = false
                    },
                    containerColor = SlateCard
                ) {
                    SaaSSubscriptionCard(
                        profileState = saasProfileState,
                        actionFeedback = saasFeedback,
                        subscriptionEvents = subscriptionEvents,
                        userOrders = userOrders,
                        onUpgradePlanClicked = { plan ->
                            sheetResumeOrder = null
                            sheetCheckoutPlanCode = plan.code
                        },
                        onDowngradeToFree = saasViewModel::downgradeToFree,
                        onResumeCheckoutOrder = { order ->
                            sheetResumeOrder = order
                            sheetCheckoutPlanCode = order.resolvedPlan.code
                        },
                        onSeedAdminPlans = saasViewModel::seedCatalogAsAdmin,
                        onSignOut = handleSignOut,
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }

            val modalPlan = sheetCheckoutPlanCode?.let { SaaSPlanCode.fromCode(it) }
            if (modalPlan != null && modalPlan != SaaSPlanCode.FREE) {
                SaaSPaymentCheckoutDialog(
                    targetPlan = modalPlan,
                    gatewayConfig = gatewayConfig,
                    actionFeedback = saasFeedback,
                    initialOrderId = sheetResumeOrder?.id,
                    initialMethod = sheetResumeOrder?.resolvedMethod,
                    onStartGatewayCheckout = { plan, method ->
                        saasViewModel.startGatewayCheckout(plan, method) { _, url ->
                            if (url.isNotBlank()) {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }
                            }
                        }
                    },
                    onSubmitGatewayReference = { orderId, plan, method, ref ->
                        saasViewModel.submitGatewayReference(orderId, plan, method, ref) {
                            sheetResumeOrder = null
                            sheetCheckoutPlanCode = null
                        }
                    },
                    onSubmitCryptoRemittance = { plan, wallet, txHash ->
                        saasViewModel.submitCryptoRemittance(plan, wallet, txHash) {
                            sheetResumeOrder = null
                            sheetCheckoutPlanCode = null
                        }
                    },
                    onDismiss = {
                        saasViewModel.clearCheckoutSession()
                        sheetResumeOrder = null
                        sheetCheckoutPlanCode = null
                    }
                )
            }
        }
    }
}
