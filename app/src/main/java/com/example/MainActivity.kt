package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AppConfig
import com.example.data.TournamentMapType
import com.example.data.TournamentRepository
import com.example.data.UiState
import com.example.data.attemptAutoSignIn
import com.example.data.signOut
import com.example.ui.components.BadalOwnerHeaderBar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ContestsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MenuDestination
import com.example.ui.screens.MenuDetailScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.PlayersScreen
import com.example.ui.screens.ProfileRegistrationScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.BadalTournamentTheme
import com.example.ui.theme.MoltenOrange
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextDarkMuted
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.TournamentViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_HOME = "home"
const val ROUTE_WALLET = "wallet"
const val ROUTE_PLAYERS = "players"
const val ROUTE_MENU = "menu"
const val ROUTE_CONTESTS = "contests/{mapId}?tab={tab}"
const val ROUTE_MENU_DETAIL = "menu_detail/{dest}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BadalTournamentTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var checkingAutoSignIn by remember { mutableStateOf(Firebase.auth.currentUser == null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    checkingAutoSignIn = false
                },
                onUnauthenticated = {
                    checkingAutoSignIn = false
                },
                scope = scope
            )
        } else {
            checkingAutoSignIn = false
        }
    }

    when {
        checkingAutoSignIn -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBg),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MoltenOrange)
            }
        }
        currentUser == null -> {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
        else -> {
            val user = currentUser!!
            key(user.uid) {
                AuthenticatedTournamentApp(
                    currentUserId = user.uid,
                    currentUserEmail = user.email,
                    currentUserDisplayName = user.displayName ?: "",
                    onLogout = {
                        signOut(credentialManager, scope) {
                            currentUser = null
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedTournamentApp(
    currentUserId: String,
    currentUserEmail: String?,
    currentUserDisplayName: String,
    onLogout: () -> Unit
) {
    val viewModel: TournamentViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                TournamentViewModel(
                    repository = TournamentRepository(db),
                    currentUserId = currentUserId,
                    currentUserEmail = currentUserEmail
                )
            }
        }
    )

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val appConfigState by viewModel.appConfigState.collectAsStateWithLifecycle()
    val mapConfigsState by viewModel.mapConfigsState.collectAsStateWithLifecycle()
    val matchesState by viewModel.matchesState.collectAsStateWithLifecycle()
    val userJoinsState by viewModel.userJoinsState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val userPaymentsState by viewModel.userPaymentsState.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    when (val pState = profileState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBg),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MoltenOrange)
            }
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBg)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pState.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        is UiState.Success -> {
            val profile = pState.data
            if (profile == null && isAdmin) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBg),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MoltenOrange)
                }
            } else if (profile == null) {
                ProfileRegistrationScreen(
                    defaultEmail = currentUserEmail ?: "",
                    defaultName = currentUserDisplayName,
                    isBusy = isBusy,
                    onConfirm = { fullName, mobile, email, country, ffName, ffUid, passcode ->
                        viewModel.registerOrUpdateProfile(
                            fullName = fullName,
                            mobileNumber = mobile,
                            email = email,
                            country = country,
                            ffName = ffName,
                            ffUid = ffUid,
                            passcode = passcode
                        )
                    },
                    onSignOut = onLogout
                )
            } else {
                val appConfig = (appConfigState as? UiState.Success)?.data ?: AppConfig()
                val mapConfigs = (mapConfigsState as? UiState.Success)?.data.orEmpty()
                val matches = (matchesState as? UiState.Success)?.data.orEmpty()
                val userJoins = (userJoinsState as? UiState.Success)?.data.orEmpty()
                val leaderboard = (leaderboardState as? UiState.Success)?.data.orEmpty()
                val userPayments = (userPaymentsState as? UiState.Success)?.data.orEmpty()
                val announcements = (announcementsState as? UiState.Success)?.data.orEmpty()

                val allUsers = if (isAdmin) {
                    (viewModel.allUsersState.collectAsStateWithLifecycle().value as? UiState.Success)?.data.orEmpty()
                } else emptyList()
                val allJoins = if (isAdmin) {
                    (viewModel.allJoinsState.collectAsStateWithLifecycle().value as? UiState.Success)?.data.orEmpty()
                } else emptyList()
                val allPayments = if (isAdmin) {
                    (viewModel.allPaymentsState.collectAsStateWithLifecycle().value as? UiState.Success)?.data.orEmpty()
                } else emptyList()

                val effectiveWalletBalance = if (isAdmin) appConfig.adminWalletBalance else profile.walletBalance
                val effectivePayments = if (isAdmin && allPayments.isNotEmpty()) allPayments else userPayments

                var walletAutoOpenQr by remember { mutableStateOf(false) }
                var walletReturnMapId by remember { mutableStateOf<String?>(null) }

                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME
                val showMainChrome = currentRoute in setOf(ROUTE_HOME, ROUTE_WALLET, ROUTE_PLAYERS, ROUTE_MENU)

                val openWalletWithQr: (String?, String) -> Unit = { mapId, message ->
                    walletReturnMapId = mapId
                    walletAutoOpenQr = true
                    viewModel.showMessage(message)
                    navController.navigate(ROUTE_WALLET) {
                        popUpTo(ROUTE_HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = ObsidianBg,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        if (showMainChrome) {
                            Box(
                                modifier = Modifier
                                    .background(NavyDeep)
                                    .windowInsetsPadding(WindowInsets.statusBars)
                            ) {
                                val activeMatchesCount = matches.count { it.status == "UPCOMING" || it.status == "ONGOING" }
                                BadalOwnerHeaderBar(
                                    appConfig = appConfig,
                                    walletBalance = effectiveWalletBalance,
                                    isAdmin = isAdmin,
                                    hasUnreadNotices = activeMatchesCount > 0 || announcements.isNotEmpty() || appConfig.importantNotice.isNotBlank(),
                                    notificationCount = activeMatchesCount + announcements.size,
                                    onWalletClick = {
                                        navController.navigate(ROUTE_WALLET) {
                                            popUpTo(ROUTE_HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onNotificationClick = {
                                        navController.navigate("menu_detail/${MenuDestination.NOTIFICATIONS.name}")
                                    }
                                )
                            }
                        }
                    },
                    bottomBar = {
                        if (showMainChrome) {
                            NavigationBar(
                                containerColor = PureWhite,
                                tonalElevation = 8.dp
                            ) {
                                val navItems = listOf(
                                    Triple(ROUTE_HOME, "Home", Icons.Filled.Home to Icons.Outlined.Home),
                                    Triple(ROUTE_WALLET, "Wallet", Icons.Filled.AccountBalanceWallet to Icons.Outlined.AccountBalanceWallet),
                                    Triple(ROUTE_PLAYERS, "Players", Icons.Filled.Group to Icons.Outlined.Group),
                                    Triple(ROUTE_MENU, "Menu", Icons.Filled.Menu to Icons.Outlined.Menu)
                                )
                                navItems.forEach { (route, label, icons) ->
                                    val selected = currentRoute == route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(route) {
                                                popUpTo(ROUTE_HOME) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        modifier = Modifier.testTag("nav_${label.lowercase()}"),
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) icons.first else icons.second,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = AzureBlue,
                                            selectedTextColor = NavyDeep,
                                            indicatorColor = AzureBlue.copy(alpha = 0.14f),
                                            unselectedIconColor = TextDarkMuted,
                                            unselectedTextColor = TextDarkMuted
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable(ROUTE_HOME) {
                                HomeScreen(
                                    mapConfigs = mapConfigs,
                                    matches = matches,
                                    isAdmin = isAdmin,
                                    onMapClick = { mapType ->
                                        navController.navigate("contests/${mapType.id}?tab=1")
                                    },
                                    onOpenStatusTab = { tabIndex ->
                                        navController.navigate("contests/all?tab=$tabIndex")
                                    },
                                    onSaveMapConfig = { mapType, title, sub, fee, prize, kill, time, thumb ->
                                        viewModel.updateMapConfig(mapType, title, sub, fee, prize, kill, time, thumb)
                                    }
                                )
                            }

                            composable(ROUTE_WALLET) {
                                WalletScreen(
                                    walletBalance = effectiveWalletBalance,
                                    isAdmin = isAdmin,
                                    appConfig = appConfig,
                                    payments = effectivePayments,
                                    allUsers = allUsers,
                                    isBusy = isBusy,
                                    autoOpenQr = walletAutoOpenQr,
                                    returnMapId = walletReturnMapId,
                                    onConsumeAutoOpenQr = { walletAutoOpenQr = false },
                                    onProceedToJoinMap = { mapId ->
                                        walletReturnMapId = null
                                        if (!mapId.isNullOrBlank()) {
                                            navController.navigate("contests/$mapId?tab=1")
                                        } else {
                                            navController.navigate(ROUTE_HOME) {
                                                popUpTo(ROUTE_HOME) { inclusive = false }
                                                launchSingleTop = true
                                            }
                                        }
                                    },
                                    onAddMoney = { amount, ref, onSuccess ->
                                        viewModel.addMoney(amount, ref, onSuccess)
                                    },
                                    onWithdraw = { amount, method, details -> viewModel.withdrawMoney(amount, method, details) },
                                    onPayToAdmin = { amount, note -> viewModel.payToAdmin(amount, note) },
                                    onSendToPlayerGmail = { email, amount, note, onSuccess ->
                                        viewModel.sendMoneyToPlayerByGmail(email, amount, note, onSuccess)
                                    },
                                    onNotify = { viewModel.showMessage(it) }
                                )
                            }

                            composable(ROUTE_PLAYERS) {
                                PlayersScreen(leaderboard = leaderboard)
                            }

                            composable(ROUTE_MENU) {
                                MenuScreen(
                                    isAdmin = isAdmin,
                                    isBusy = isBusy,
                                    userProfile = profile,
                                    appConfig = appConfig,
                                    onSelectDestination = { dest ->
                                        when (dest) {
                                            MenuDestination.TOP_PLAYERS, MenuDestination.PLAYERS -> {
                                                navController.navigate(ROUTE_PLAYERS) {
                                                    popUpTo(ROUTE_HOME) { saveState = true }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                            MenuDestination.HISTORY, MenuDestination.MY_WALLET -> {
                                                navController.navigate(ROUTE_WALLET) {
                                                    popUpTo(ROUTE_HOME) { saveState = true }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                            else -> navController.navigate("menu_detail/${dest.name}")
                                        }
                                    },
                                    onQuickSavePaymentSettings = { newAdminGmail, newUpi ->
                                        viewModel.updateAppConfig(
                                            ownerName = appConfig.ownerName,
                                            ownerTitle = appConfig.ownerTitle,
                                            ownerDpBase64 = appConfig.ownerDpBase64,
                                            upiId = newUpi,
                                            qrBase64 = appConfig.qrBase64,
                                            qrCaption = appConfig.qrCaption,
                                            importantNotice = appConfig.importantNotice,
                                            adminWalletEmail = newAdminGmail,
                                            tournamentRules = appConfig.tournamentRules
                                        )
                                    },
                                    onLogout = onLogout
                                )
                            }

                            composable(
                                route = ROUTE_CONTESTS,
                                arguments = listOf(
                                    navArgument("mapId") { type = NavType.StringType },
                                    navArgument("tab") { type = NavType.IntType; defaultValue = 1 }
                                )
                            ) { entry ->
                                val mapId = entry.arguments?.getString("mapId") ?: "all"
                                val initialTab = entry.arguments?.getInt("tab") ?: 1
                                val mapType = if (mapId == "all") null else TournamentMapType.fromMapType(mapId)
                                ContestsScreen(
                                    selectedMapType = mapType,
                                    matches = matches,
                                    userJoins = userJoins,
                                    allJoins = allJoins,
                                    userProfile = profile,
                                    adminWalletBalance = appConfig.adminWalletBalance,
                                    isAdmin = isAdmin,
                                    isBusy = isBusy,
                                    initialTab = initialTab,
                                    onBack = { navController.popBackStack() },
                                    onFetchRoomSecret = { mId, cb -> viewModel.fetchRoomSecret(mId, cb) },
                                    onObserveRoomSecret = { mId -> viewModel.observeRoomSecret(mId) },
                                    onCreateOrUpdateMatch = { existing, mType, title, mName, priceList, fee, pool, winner, runner, perKill, rankPrizes, time, date, startMillis, mode, maxP, rId, rPass, thumb, statusOverride ->
                                        viewModel.createOrUpdateMatch(
                                            existing, mType, title, mName, priceList, fee, pool,
                                            winner, runner, perKill, rankPrizes, time, date, startMillis, mode, maxP,
                                            rId, rPass, thumb, statusOverride
                                        )
                                    },
                                    onMarkMatchCompleted = { matchId -> viewModel.markMatchCompleted(matchId) },
                                    onJoinMatch = { match, ffN, ffU -> viewModel.joinMatch(match, ffN, ffU) },
                                    onReleaseRoomId = { mId, rId, rPass -> viewModel.releaseRoomIdOneClick(mId, rId, rPass) },
                                    onPayAllPlayers = { match, payouts -> viewModel.payAllPlayersOneClick(match, payouts) },
                                    onRequireAddMoney = { targetMapId ->
                                        openWalletWithQr(
                                            targetMapId,
                                            "Wallet me QR se paise add karein, fir FF ID daal kar Room join karein!"
                                        )
                                    },
                                    tournamentRules = appConfig.tournamentRules,
                                    onSaveTournamentRules = { newRules ->
                                        viewModel.updateAppConfig(
                                            ownerName = appConfig.ownerName,
                                            ownerTitle = appConfig.ownerTitle,
                                            ownerDpBase64 = appConfig.ownerDpBase64,
                                            upiId = appConfig.upiId,
                                            qrBase64 = appConfig.qrBase64,
                                            qrCaption = appConfig.qrCaption,
                                            importantNotice = appConfig.importantNotice,
                                            adminWalletEmail = appConfig.adminWalletEmail,
                                            tournamentRules = newRules
                                        )
                                    },
                                    onNotify = { viewModel.showMessage(it) }
                                )
                            }

                            composable(
                                route = ROUTE_MENU_DETAIL,
                                arguments = listOf(navArgument("dest") { type = NavType.StringType })
                            ) { entry ->
                                val destName = entry.arguments?.getString("dest") ?: MenuDestination.ABOUT_US.name
                                val dest = MenuDestination.entries.firstOrNull { it.name == destName }
                                    ?: MenuDestination.ABOUT_US
                                MenuDetailScreen(
                                    destination = dest,
                                    isAdmin = isAdmin,
                                    isBusy = isBusy,
                                    userProfile = profile,
                                    appConfig = appConfig,
                                    matches = matches,
                                    userJoins = userJoins,
                                    allJoins = allJoins,
                                    allUsers = allUsers,
                                    announcements = announcements,
                                    onBack = { navController.popBackStack() },
                                    onReleaseRoomId = { mId, rId, rPass -> viewModel.releaseRoomIdOneClick(mId, rId, rPass) },
                                    onObserveRoomSecret = { mId -> viewModel.observeRoomSecret(mId) },
                                    onPayAllPlayers = { match, payouts -> viewModel.payAllPlayersOneClick(match, payouts) },
                                    onUpdateProfile = { fn, mob, em, ctry, ffN, ffU, pass ->
                                        viewModel.registerOrUpdateProfile(fn, mob, em, ctry, ffN, ffU, pass)
                                    },
                                    onUpdateAppConfig = { oName, oTitle, oDp, upi, qr, qrCap, notice, adminEmail, rules ->
                                        viewModel.updateAppConfig(oName, oTitle, oDp, upi, qr, qrCap, notice, adminEmail, rules)
                                    },
                                    onCreateAdminInvite = { email, name -> viewModel.createAdminInvite(email, name) },
                                    onSendMembersSms = { title, msg, count -> viewModel.sendMembersSms(title, msg, count) },
                                    onSendToPlayerGmail = { email, amt, note ->
                                        viewModel.sendMoneyToPlayerByGmail(email, amt, note)
                                    },
                                    onOpenMatch = { mapId, tabIdx ->
                                        navController.navigate("contests/$mapId?tab=$tabIdx")
                                    },
                                    onNotify = { viewModel.showMessage(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
