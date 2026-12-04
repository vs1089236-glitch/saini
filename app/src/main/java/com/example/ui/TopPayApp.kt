package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.FirestoreSyncRepository
import com.example.data.SessionPreferences
import com.example.data.TopPayConstants
import com.example.data.TopPayDatabase
import com.example.data.TopPayRepository
import com.example.ui.components.LuxuryCard
import com.example.ui.components.TelegramBuyAgentSheet
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BankAccountsScreen
import com.example.ui.screens.GoogleConnectScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.WithdrawScreen
import com.example.ui.screens.attemptAutoGoogleSignIn
import com.example.ui.screens.signOutGoogle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RubyAlert
import com.example.ui.theme.RubyContainer
import com.example.ui.theme.SilverSlate
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object TopPayRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_WITHDRAW = "withdraw"
    const val ROUTE_SUPPORT = "support"
    const val ROUTE_ACCOUNT = "account"
    const val ROUTE_BANK_ACCOUNTS = "bank_accounts"
}

private data class TopPayNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topNavItems = listOf(
    TopPayNavItem(
        route = TopPayRoutes.ROUTE_HOME,
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    TopPayNavItem(
        route = TopPayRoutes.ROUTE_WITHDRAW,
        label = "Withdraw",
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet
    ),
    TopPayNavItem(
        route = TopPayRoutes.ROUTE_SUPPORT,
        label = "Support",
        selectedIcon = Icons.Filled.SupportAgent,
        unselectedIcon = Icons.Outlined.SupportAgent
    ),
    TopPayNavItem(
        route = TopPayRoutes.ROUTE_ACCOUNT,
        label = "Account",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )
)

@Composable
fun TopPayApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var firebaseUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var silentCheckComplete by remember { mutableStateOf(firebaseUser != null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            firebaseUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (firebaseUser == null) {
            attemptAutoGoogleSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    firebaseUser = Firebase.auth.currentUser
                    silentCheckComplete = true
                },
                onUnauthenticated = {
                    silentCheckComplete = true
                },
                scope = scope
            )
        } else {
            silentCheckComplete = true
        }
    }

    if (!silentCheckComplete) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = ChampagneGold)
        }
        return
    }

    val currentUser = firebaseUser
    if (currentUser == null) {
        GoogleConnectScreen(
            onAuthSuccess = {
                firebaseUser = Firebase.auth.currentUser
            }
        )
        return
    }

    val uid = currentUser.uid
    val email = currentUser.email.orEmpty()

    key(uid) {
        val viewModel: TopPayViewModel = viewModel(
            key = uid,
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY]) {
                        "APPLICATION_KEY missing from CreationExtras"
                    }
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val firestore = FirebaseFirestore.getInstance(databaseId)
                    val roomDb = TopPayDatabase.getInstance(app)
                    val sessionPrefs = SessionPreferences(app)
                    val firestoreSync = FirestoreSyncRepository(firestore)
                    val repository = TopPayRepository(roomDb, sessionPrefs, firestoreSync)
                    TopPayViewModel(
                        repository = repository,
                        currentUserId = uid,
                        googleEmail = email
                    )
                }
            }
        )

        TopPayAuthenticatedContent(
            viewModel = viewModel,
            onSwitchGoogleAccount = {
                viewModel.logout()
                signOutGoogle(credentialManager, scope) {
                    firebaseUser = null
                }
            }
        )
    }
}

@Composable
private fun TopPayAuthenticatedContent(
    viewModel: TopPayViewModel,
    onSwitchGoogleAccount: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.bannerMessage) {
        val message = uiState.bannerMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearBannerMessage()
        }
    }

    if (!uiState.isInitialized) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = ChampagneGold)
        }
        return
    }

    // Admin Panel View
    if (uiState.isAdminLoggedIn) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (uiState.isBannerError) RubyContainer else GoldContainer,
                        contentColor = if (uiState.isBannerError) RubyAlert else RadiantGold
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                    AdminPanelScreen(
                        adminEmail = viewModel.googleEmail,
                        onlineUsersState = uiState.onlineUsersState,
                        onCreditUser = viewModel::adminCreditUser,
                        onToggleBlockUser = viewModel::adminToggleBlockUser,
                        onExitAdmin = viewModel::logout
                    )
                }
            }
        }
        return
    }

    val activeUser = uiState.activeUser
    if (activeUser == null) {
        AuthScreen(
            googleEmail = viewModel.googleEmail,
            isLoading = uiState.authLoading,
            errorMessage = uiState.authError,
            onLogin = viewModel::login,
            onAdminDirectLogin = viewModel::loginAdminDirect,
            onRegister = viewModel::register,
            onClearError = viewModel::clearAuthError,
            onSwitchGoogleAccount = onSwitchGoogleAccount
        )
        return
    }

    // Live Block Enforcement Screen
    if (activeUser.blocked) {
        BlockedAccountScreen(
            mobileNumber = activeUser.mobileNumber,
            onLogout = viewModel::logout
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isSubRoute = currentDestination?.route == TopPayRoutes.ROUTE_BANK_ACCOUNTS

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (uiState.isBannerError) RubyContainer else GoldContainer,
                        contentColor = if (uiState.isBannerError) RubyAlert else RadiantGold
                    )
                }
            },
            bottomBar = {
                if (!useNavRail && !isSubRoute) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        tonalElevation = 0.dp
                    ) {
                        topNavItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = RadiantGold,
                                    indicatorColor = ChampagneGold,
                                    unselectedIconColor = SilverSlate,
                                    unselectedTextColor = SilverSlate
                                ),
                                modifier = Modifier.testTag("nav_${item.route}")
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
                if (useNavRail && !isSubRoute) {
                    NavigationRail(
                        containerColor = ObsidianSurface
                    ) {
                        topNavItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = RadiantGold,
                                    indicatorColor = ChampagneGold,
                                    unselectedIconColor = SilverSlate,
                                    unselectedTextColor = SilverSlate
                                )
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
                        startDestination = TopPayRoutes.ROUTE_HOME,
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxSize()
                    ) {
                        composable(TopPayRoutes.ROUTE_HOME) {
                            HomeScreen(
                                user = activeUser,
                                buyOrders = uiState.buyOrders,
                                sellOrders = uiState.sellOrders,
                                bankAccounts = uiState.bankAccounts,
                                selectedTierFilter = uiState.selectedTierFilter,
                                onSelectTierFilter = viewModel::selectTierFilter,
                                onBuyOrderClick = viewModel::openBuyOrderSheet,
                                onCreateCustomBuyOrder = viewModel::createAndOpenCustomBuyOrder,
                                onSubmitSellOrder = viewModel::submitSellOrder,
                                onNavigateToBankAccounts = {
                                    navController.navigate(TopPayRoutes.ROUTE_BANK_ACCOUNTS)
                                },
                                onNavigateToWithdraw = {
                                    navController.navigate(TopPayRoutes.ROUTE_WITHDRAW) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }

                        composable(TopPayRoutes.ROUTE_WITHDRAW) {
                            WithdrawScreen(
                                user = activeUser,
                                bankAccounts = uiState.bankAccounts,
                                transactions = uiState.transactions,
                                onSubmitWithdrawal = viewModel::submitWithdrawal,
                                onNavigateToBankAccounts = {
                                    navController.navigate(TopPayRoutes.ROUTE_BANK_ACCOUNTS)
                                }
                            )
                        }

                        composable(TopPayRoutes.ROUTE_SUPPORT) {
                            SupportScreen(
                                user = activeUser,
                                tickets = uiState.supportTickets,
                                onSubmitTicket = viewModel::submitSupportTicket,
                                onCopyMessage = { msg -> viewModel.showMessage(msg) }
                            )
                        }

                        composable(TopPayRoutes.ROUTE_ACCOUNT) {
                            AccountScreen(
                                user = activeUser,
                                bankAccounts = uiState.bankAccounts,
                                transactions = uiState.transactions,
                                onNavigateToBankAccounts = {
                                    navController.navigate(TopPayRoutes.ROUTE_BANK_ACCOUNTS)
                                },
                                onChangePassword = viewModel::updatePassword,
                                onLogout = viewModel::logout
                            )
                        }

                        composable(TopPayRoutes.ROUTE_BANK_ACCOUNTS) {
                            BankAccountsScreen(
                                bankAccounts = uiState.bankAccounts,
                                onAddBankAccount = viewModel::addBankAccount,
                                onSetPrimary = viewModel::setPrimaryBank,
                                onDeleteBank = viewModel::deleteBankAccount,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }

    val activeOrder = uiState.activeOrderForWhatsApp
    if (activeOrder != null) {
        TelegramBuyAgentSheet(
            order = activeOrder,
            userMobile = activeUser.mobileNumber,
            onDismiss = viewModel::dismissBuyOrderSheet,
            onAgentOpened = viewModel::onTelegramAgentLaunched,
            onConfirmDepositCredited = viewModel::confirmDepositCompleted,
            onCopyTelegramId = {
                viewModel.showMessage(
                    "Telegram ID @${TopPayConstants.SUPPORT_TELEGRAM_ID} & order details copied."
                )
            }
        )
    }
}

@Composable
private fun BlockedAccountScreen(
    mobileNumber: String,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LuxuryCard {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Block,
                        contentDescription = "Blocked",
                        tint = RubyAlert,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Account Blocked",
                        style = MaterialTheme.typography.headlineMedium,
                        color = RubyAlert
                    )
                    Text(
                        text = "Your TopPay account (+91 $mobileNumber) has been blocked by the Admin. Please contact Customer Support to review your account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverSlate,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = { WhatsAppHelper.openTelegramSupport(context) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack)
                    ) {
                        Text("Contact Telegram (@${TopPayConstants.SUPPORT_TELEGRAM_ID})")
                    }
                    OutlinedButton(
                        onClick = onLogout,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, RubyAlert.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RubyAlert)
                    ) {
                        Text("Sign Out", color = PearlWhite)
                    }
                }
            }
        }
    }
}
