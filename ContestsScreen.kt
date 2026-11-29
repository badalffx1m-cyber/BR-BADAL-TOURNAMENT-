package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MatchJoin
import com.example.data.PlayerPayoutInput
import com.example.data.RoomSecret
import com.example.data.TournamentMapType
import com.example.data.TournamentMatch
import com.example.data.UserProfile
import com.example.ui.components.Base64OrDrawableImage
import com.example.ui.components.EmptyArenaCard
import com.example.ui.components.rememberPhotoPickerBase64
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.CarbonCardBorder
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GoldBanner
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.IceCanvas
import com.example.ui.theme.LightBorder
import com.example.ui.theme.MoltenOrange
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TealArena
import com.example.ui.theme.TealArenaDark
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextDarkMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TileSoftGray
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContestsScreen(
    selectedMapType: TournamentMapType?,
    matches: List<TournamentMatch>,
    userJoins: List<MatchJoin>,
    allJoins: List<MatchJoin>,
    userProfile: UserProfile?,
    adminWalletBalance: Long,
    isAdmin: Boolean,
    isBusy: Boolean,
    onBack: () -> Unit,
    onFetchRoomSecret: (String, (RoomSecret?) -> Unit) -> Unit,
    onObserveRoomSecret: (String) -> Flow<RoomSecret?> = { flowOf(null) },
    onCreateOrUpdateMatch: (
        existingMatch: TournamentMatch?,
        mapType: String,
        title: String,
        mapName: String,
        priceList: String,
        entryFee: Long,
        prizePool: Long,
        winnerPrize: Long,
        runnerUpPrize: Long,
        perKill: Long,
        rankPrizes: List<Long>,
        matchTime: String,
        matchDate: String,
        startAtMillis: Long,
        mode: String,
        maxPlayers: Long,
        roomId: String,
        roomPassword: String,
        thumbnailBase64: String,
        statusOverride: String?
    ) -> Unit,
    onMarkMatchCompleted: (String) -> Unit,
    onJoinMatch: (TournamentMatch, String, String) -> Unit,
    onReleaseRoomId: (String, String, String) -> Unit,
    onPayAllPlayers: (TournamentMatch, List<PlayerPayoutInput>) -> Unit,
    onRequireAddMoney: (String?) -> Unit = {},
    tournamentRules: String = com.example.data.DEFAULT_TOURNAMENT_RULES,
    onSaveTournamentRules: (String) -> Unit = {},
    onNotify: (String) -> Unit,
    isOfflineMode: Boolean = false,
    isSignedIn: Boolean = false,
    hasProfile: Boolean = false,
    onRequireSignIn: () -> Unit = {},
    onRequireProfileSetup: () -> Unit = {},
    initialTab: Int = 1,
    modifier: Modifier = Modifier
) {
    val activeMap = selectedMapType ?: TournamentMapType.BR_SURVIVAL
    // Tabs above Create Room: Ongoing (0), Upcoming (1), Completed (2)
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    val tabTitles = listOf("Ongoing", "Upcoming", "Completed")

    var showCreateOrEditDialog by remember { mutableStateOf<Pair<Boolean, TournamentMatch?>?>(null) }
    var joiningMatch by remember { mutableStateOf<TournamentMatch?>(null) }
    var releasingRoomMatch by remember { mutableStateOf<TournamentMatch?>(null) }
    var payoutMatch by remember { mutableStateOf<TournamentMatch?>(null) }
    var prizeListMatch by remember { mutableStateOf<TournamentMatch?>(null) }
    var roomDetailsMatch by remember { mutableStateOf<TournamentMatch?>(null) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var activeRoomSecrets by remember { mutableStateOf<Map<String, RoomSecret>>(emptyMap()) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val userJoinsByMatchId = remember(userJoins) { userJoins.associateBy { it.matchId } }
    val allJoinsByMatchId = remember(allJoins) { allJoins.groupBy { it.matchId } }

    // Upcoming: ONLY clicked Map contests (or all upcoming if opened from Home pill), sorted earliest start first
    val upcomingMatches = remember(matches, selectedMapType) {
        matches.filter {
            (selectedMapType == null || it.mapType.equals(selectedMapType.displayTitle, ignoreCase = true)) &&
                it.status == "UPCOMING"
        }.sortedBy { it.startAtMillis }
    }

    // Ongoing: ONLY joined contests for players (or all active/ongoing rooms for Admin)
    val ongoingMatches = remember(matches, userJoinsByMatchId, selectedMapType, isAdmin) {
        if (isAdmin) {
            matches.filter {
                (selectedMapType == null || it.mapType.equals(selectedMapType.displayTitle, ignoreCase = true)) &&
                    (it.status == "ONGOING" || (it.status == "UPCOMING" && it.joinedCount > 0))
            }.sortedBy { it.startAtMillis }
        } else {
            matches.filter {
                userJoinsByMatchId.containsKey(it.id) &&
                    it.status != "COMPLETED" &&
                    (selectedMapType == null || it.mapType.equals(selectedMapType.displayTitle, ignoreCase = true))
            }.sortedBy { it.startAtMillis }
        }
    }

    // Completed: completed contests
    val completedMatches = remember(matches, userJoinsByMatchId, selectedMapType, isAdmin) {
        matches.filter {
            it.status == "COMPLETED" &&
                (selectedMapType == null || isAdmin || it.mapType.equals(selectedMapType.displayTitle, ignoreCase = true) || userJoinsByMatchId.containsKey(it.id))
        }.sortedByDescending { it.startAtMillis }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(IceCanvas)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = if (selectedMapType != null) "${selectedMapType.displayTitle} Contests" else "BADAL TOURNAMENT Contests",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("contests_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
            },
            actions = {
                Surface(
                    onClick = { showRulesDialog = true },
                    color = GoldBanner,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .testTag("contests_rules_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Gavel,
                            contentDescription = "Tournament Rules",
                            tint = TextDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Rules",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyDeep)
        )

        // Tabs ABOVE Create Room (matches Screenshots 2 & 5)
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = NavyDeep,
            contentColor = PureWhite,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    height = 3.dp,
                    color = PureWhite
                )
            }
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier.testTag("contest_tab_${title.lowercase()}"),
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selectedTab == index) PureWhite else TextSecondary,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        // Create Room button (Admin only) BELOW tabs — bright Gold button matching Screenshot 2
        if (isAdmin) {
            Surface(
                color = IceCanvas,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { showCreateOrEditDialog = true to null },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .height(48.dp)
                        .testTag("create_room_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldBanner,
                        contentColor = TextDark
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (selectedMapType != null) "CREATE ROOM (${selectedMapType.displayTitle})" else "CREATE ROOM",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        val displayedList = when (selectedTab) {
            0 -> ongoingMatches
            1 -> upcomingMatches
            else -> completedMatches
        }

        if (!isAdmin && (userProfile?.walletBalance ?: 0L) <= 0L && displayedList.isNotEmpty()) {
            Surface(
                color = GoldBanner,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onRequireAddMoney(selectedMapType?.id) }
                    .testTag("contests_zero_balance_banner")
            ) {
                Text(
                    text = "Wallet ₹0 hai — Kisi bhi room par click karein aur QR se paise add karke Join karein →",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }

        if (displayedList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                EmptyArenaCard(
                    title = when (selectedTab) {
                        0 -> "No Ongoing Contests"
                        1 -> if (isOfflineMode) "Offline Mode • No Matches Loaded" else "Abhi koi bhi map ya custom nahi hai"
                        else -> "No Completed Matches"
                    },
                    subtitle = when (selectedTab) {
                        0 -> if (isOfflineMode) "Jab Firebase judega to Real Ongoing matches aur Room ID yahan live dikhenge."
                        else "Join an Upcoming match to see it here. Room ID & Password appear 5 minutes before start."
                        1 -> when {
                            isOfflineMode -> "Fake match nahi dikhaya ja raha hai. Jab Firebase & Internet judega to Real Matches yahan aayenge."
                            isAdmin -> "${selectedMapType?.displayTitle ?: "Is map"} me abhi koi bhi custom room nahi hai. CREATE ROOM dabakar banayein."
                            else -> "${selectedMapType?.displayTitle ?: "Is map"} me abhi koi bhi map ya custom nahi hai. Admin ke room banate hi yahan dikhega."
                        }
                        else -> "Completed matches with Kills, Position, and Prize Results will appear here."
                    },
                    icon = Icons.Filled.SportsEsports,
                    lightMode = true
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(displayedList, key = { it.id }) { match ->
                    val myJoin = userJoinsByMatchId[match.id]
                    val matchJoinsList = allJoinsByMatchId[match.id].orEmpty()
                    val fiveMinBefore = match.startAtMillis - 5 * 60 * 1000L
                    val canReadSecretNow = (myJoin != null || isAdmin) &&
                        match.roomReleased &&
                        (isAdmin || match.startAtMillis == 0L || nowMillis >= fiveMinBefore)

                    val liveSecret by remember(match.id, canReadSecretNow) {
                        if (canReadSecretNow) onObserveRoomSecret(match.id) else flowOf(null)
                    }.collectAsStateWithLifecycle(initialValue = activeRoomSecrets[match.id])

                    val playerBalance = userProfile?.walletBalance ?: 0L
                    val handleJoinOrWallet: () -> Unit = {
                        when {
                            isOfflineMode -> onNotify("Offline Mode: Firebase connected nahi hai.")
                            !isSignedIn -> onRequireSignIn()
                            !hasProfile && !isAdmin -> onRequireProfileSetup()
                            !isAdmin && (playerBalance <= 0L || playerBalance < match.entryFee) -> {
                                onRequireAddMoney(selectedMapType?.id ?: TournamentMapType.fromMapType(match.mapType).id)
                            }
                            else -> joiningMatch = match
                        }
                    }

                    ContestMatchCard(
                        match = match,
                        tabIndex = selectedTab,
                        myJoin = myJoin,
                        matchJoins = matchJoinsList,
                        roomSecret = liveSecret ?: activeRoomSecrets[match.id],
                        nowMillis = nowMillis,
                        isAdmin = isAdmin,
                        onCardTap = {
                            if (selectedTab == 0 && (myJoin != null || isAdmin)) {
                                roomDetailsMatch = match
                            } else if (selectedTab == 1 && !isAdmin && myJoin == null && match.joinedCount < match.maxPlayers) {
                                handleJoinOrWallet()
                            }
                        },
                        onJoinClick = handleJoinOrWallet,
                        onPrizeListClick = { prizeListMatch = match },
                        onEditClick = { showCreateOrEditDialog = false to match },
                        onReleaseRoomClick = { releasingRoomMatch = match },
                        onMarkCompletedClick = {
                            onMarkMatchCompleted(match.id)
                            selectedTab = 2
                        },
                        onFetchRoomSecret = {
                            onFetchRoomSecret(match.id) { secret ->
                                if (secret != null) {
                                    activeRoomSecrets = activeRoomSecrets + (match.id to secret)
                                }
                            }
                        },
                        onPlayerPaymentClick = { payoutMatch = match },
                        onNotify = onNotify
                    )
                }
            }
        }
    }

    showCreateOrEditDialog?.let { (_, existing) ->
        CreateOrEditRoomDialog(
            defaultMapType = activeMap,
            existingMatch = existing,
            isBusy = isBusy,
            onDismiss = { showCreateOrEditDialog = null },
            onConfirm = { mapType, title, mapName, priceList, entryFee, prizePool, winner, runnerUp, perKill, rankPrizes, time, date, startMillis, mode, maxPlayers, roomId, roomPass, thumb, statusOverride ->
                onCreateOrUpdateMatch(
                    existing, mapType, title, mapName, priceList, entryFee, prizePool,
                    winner, runnerUp, perKill, rankPrizes, time, date, startMillis, mode, maxPlayers,
                    roomId, roomPass, thumb, statusOverride
                )
                showCreateOrEditDialog = null
            }
        )
    }

    joiningMatch?.let { match ->
        JoinMatchDialog(
            match = match,
            defaultFfName = userProfile?.ffName ?: "",
            defaultFfUid = userProfile?.ffUid ?: "",
            walletBalance = userProfile?.walletBalance ?: 0L,
            isBusy = isBusy,
            onDismiss = { joiningMatch = null },
            onConfirm = { ffName, ffUid ->
                onJoinMatch(match, ffName, ffUid)
                joiningMatch = null
            }
        )
    }

    releasingRoomMatch?.let { match ->
        ReleaseRoomIdDialog(
            match = match,
            joinedPlayers = allJoinsByMatchId[match.id].orEmpty(),
            isBusy = isBusy,
            onDismiss = { releasingRoomMatch = null },
            onConfirm = { rId, rPass ->
                onReleaseRoomId(match.id, rId, rPass)
                releasingRoomMatch = null
            }
        )
    }

    roomDetailsMatch?.let { match ->
        val myJoin = userJoinsByMatchId[match.id]
        val fiveMinBefore = match.startAtMillis - 5 * 60 * 1000L
        val canReadSecretNow = (myJoin != null || isAdmin) &&
            match.roomReleased &&
            (isAdmin || match.startAtMillis == 0L || nowMillis >= fiveMinBefore)
        val liveSecret by remember(match.id, canReadSecretNow) {
            if (canReadSecretNow) onObserveRoomSecret(match.id) else flowOf(null)
        }.collectAsStateWithLifecycle(initialValue = activeRoomSecrets[match.id])

        JoinedMatchRoomDialog(
            match = match,
            myJoin = myJoin,
            roomSecret = liveSecret ?: activeRoomSecrets[match.id],
            nowMillis = nowMillis,
            isAdmin = isAdmin,
            onDismiss = { roomDetailsMatch = null },
            onNotify = onNotify
        )
    }

    payoutMatch?.let { match ->
        PlayerPaymentDialog(
            match = match,
            joins = allJoinsByMatchId[match.id].orEmpty(),
            adminWalletBalance = adminWalletBalance,
            isBusy = isBusy,
            onDismiss = { payoutMatch = null },
            onPayAllOneClick = { payouts ->
                onPayAllPlayers(match, payouts)
                payoutMatch = null
            }
        )
    }

    prizeListMatch?.let { match ->
        val effectiveRanks = remember(match) { buildEffectiveTop10Ranks(match) }
        AlertDialog(
            onDismissRequest = { prizeListMatch = null },
            title = { Text("Prize List (Top 10 → 1) — ${match.title}") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Total Prize Pool: ₹${match.prizePool}", style = MaterialTheme.typography.titleMedium, color = CyberGold, fontWeight = FontWeight.Bold)
                    Text("Entry Fee: ₹${match.entryFee} • Per Kill: ₹${match.perKill}", style = MaterialTheme.typography.bodyMedium)
                    effectiveRanks.forEach { (rank, amount) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (rank == 1) "Rank #1 (Winner) 🏆" else "Rank #$rank",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (rank <= 3) FontWeight.Bold else FontWeight.Normal,
                                color = if (rank == 1) CyberGold else TextPrimary
                            )
                            Text(
                                text = "₹$amount",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldWin
                            )
                        }
                    }
                    if (match.priceList.isNotBlank()) {
                        Text(match.priceList, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { prizeListMatch = null }) {
                    Text("Close")
                }
            }
        )
    }

    if (showRulesDialog) {
        var rulesDraft by remember(tournamentRules) {
            mutableStateOf(tournamentRules.ifBlank { com.example.data.DEFAULT_TOURNAMENT_RULES })
        }
        var editingRules by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            title = { Text("Badal Tournament Rules") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isAdmin && editingRules) {
                        OutlinedTextField(
                            value = rulesDraft,
                            onValueChange = { if (it.length <= 4000) rulesDraft = it },
                            label = { Text("Apne Tournament Rules Likhein") },
                            minLines = 6,
                            maxLines = 14,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(
                            text = tournamentRules.ifBlank { com.example.data.DEFAULT_TOURNAMENT_RULES },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                if (isAdmin && editingRules) {
                    Button(
                        onClick = {
                            onSaveTournamentRules(rulesDraft)
                            editingRules = false
                            showRulesDialog = false
                        },
                        enabled = !isBusy && rulesDraft.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldBanner, contentColor = TextDark)
                    ) {
                        Text("Save Rules", fontWeight = FontWeight.Bold)
                    }
                } else if (isAdmin) {
                    Button(
                        onClick = { editingRules = true },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldBanner, contentColor = TextDark)
                    ) {
                        Text("Edit Rules", fontWeight = FontWeight.Bold)
                    }
                } else {
                    TextButton(onClick = { showRulesDialog = false }) {
                        Text("Samajh Gaya")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showRulesDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun ContestMatchCard(
    match: TournamentMatch,
    tabIndex: Int,
    myJoin: MatchJoin?,
    matchJoins: List<MatchJoin>,
    roomSecret: RoomSecret?,
    nowMillis: Long,
    isAdmin: Boolean,
    onCardTap: () -> Unit,
    onJoinClick: () -> Unit,
    onPrizeListClick: () -> Unit,
    onEditClick: () -> Unit,
    onReleaseRoomClick: () -> Unit,
    onMarkCompletedClick: () -> Unit,
    onFetchRoomSecret: () -> Unit,
    onPlayerPaymentClick: () -> Unit,
    onNotify: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val fiveMinutesBefore = match.startAtMillis - 5 * 60 * 1000L
    val withinFiveMinWindow = match.startAtMillis == 0L || nowMillis >= fiveMinutesBefore
    val secsRemaining = ((fiveMinutesBefore - nowMillis) / 1_000L).coerceAtLeast(1L)
    val minsRemaining = (secsRemaining / 60L)
    val remSecs = secsRemaining % 60L
    val spotsLeft = (match.maxPlayers - match.joinedCount).coerceAtLeast(0L)
    val isFull = spotsLeft == 0L

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if ((tabIndex == 0 && (myJoin != null || isAdmin)) ||
                    (tabIndex == 1 && !isAdmin && myJoin == null && !isFull)
                ) {
                    Modifier.clickable(onClick = onCardTap)
                } else Modifier
            ),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, LightBorder),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Clean full-width top banner matching Screenshots (no text badges blocking thumbnail artwork)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
            ) {
                Base64OrDrawableImage(
                    base64 = match.thumbnailBase64,
                    fallbackDrawable = R.drawable.img_map_badal_arena,
                    contentDescription = match.title,
                    modifier = Modifier.fillMaxSize()
                )

                if (isAdmin) {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(NavyDeep.copy(alpha = 0.82f))
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit Room", tint = GoldBanner, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Crisp White Card Body
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = match.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDark,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = TextDarkMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${match.matchDate} at ${match.matchTime}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextDarkMuted
                    )
                }

                // 2x3 Soft Grey Stat Tiles (matches Screenshots 2 & 5)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LightStatTile("PRIZE POOL", "₹${match.prizePool}", showCoin = true, modifier = Modifier.weight(1f))
                    LightStatTile("PER KILL", "₹${match.perKill}", showCoin = true, modifier = Modifier.weight(1f))
                    LightStatTile("ENTRY FEE", if (match.entryFee == 0L) "FREE" else "₹${match.entryFee}", showCoin = match.entryFee > 0L, modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LightStatTile("TYPE", match.mode.lowercase().replaceFirstChar { it.uppercase() }, showCoin = false, modifier = Modifier.weight(1f))
                    LightStatTile("ENTRY PER PLAYER", if (match.entryFee == 0L) "FREE" else "₹${match.entryFee}", showCoin = false, modifier = Modifier.weight(1f))
                    LightStatTile("MAP", match.mapName.uppercase(), showCoin = false, modifier = Modifier.weight(1f))
                }

                if (tabIndex == 2) {
                    // Result prizes shown in Completed
                    Surface(
                        color = TileSoftGray,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, LightBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Winner: ₹${match.winnerPrize} • Runner-up: ₹${match.runnerUpPrize}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextDark,
                                fontWeight = FontWeight.Bold
                            )
                            if (myJoin != null) {
                                Text(
                                    text = "Your Result — Position: #${myJoin.position} • Kills: ${myJoin.kills} • Prize: ₹${myJoin.prizeAmount}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EmeraldWin,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Spot progress bar matching Screenshots 2 & 5
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isFull) "Only 0 Spot Left" else "Only $spotsLeft Spot Left",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isFull) CrimsonAlert else TextDark,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${match.joinedCount}/${match.maxPlayers}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (match.joinedCount.toFloat() / match.maxPlayers.coerceAtLeast(1L)).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (isFull) CrimsonAlert else AzureBlue,
                        trackColor = TileSoftGray
                    )
                }

                // Ongoing Room ID Section (Visible ONLY 5 min before start to joined players)
                if (tabIndex == 0 && (myJoin != null || isAdmin)) {
                    Surface(
                        color = NavySurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (match.roomReleased && (withinFiveMinWindow || isAdmin)) EmeraldWin else NavyDeep)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            when {
                                !match.roomReleased -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.LockClock, contentDescription = null, tint = GoldBanner, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (!isAdmin && !withinFiveMinWindow) {
                                                "Room ID 5 min pehle milega (${minsRemaining}m ${remSecs}s baaki)"
                                            } else {
                                                "Room ID & Password release hone ka wait hai."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary
                                        )
                                    }
                                }
                                !isAdmin && !withinFiveMinWindow -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.LockClock, contentDescription = null, tint = GoldBanner, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Room ID 5 min pehle milega (${minsRemaining}m ${remSecs}s baaki)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = GoldBanner,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                roomSecret != null -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("ROOM ID: ${roomSecret.roomId}", style = MaterialTheme.typography.titleMedium, color = EmeraldWin, fontWeight = FontWeight.Bold)
                                                Text("PASSWORD: ${roomSecret.roomPassword}", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                            }
                                            IconButton(onClick = {
                                                clipboard.setText(AnnotatedString(roomSecret.roomId))
                                                onNotify("Room ID copied! Game me paste karke join karein.")
                                            }) {
                                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Room ID", tint = GoldBanner)
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = {
                                                    clipboard.setText(AnnotatedString(roomSecret.roomId))
                                                    onNotify("Room ID copied!")
                                                },
                                                modifier = Modifier.weight(1f).height(40.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = GoldBanner, contentColor = TextDark),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Copy Room ID", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    clipboard.setText(AnnotatedString(roomSecret.roomPassword))
                                                    onNotify("Password copied!")
                                                },
                                                modifier = Modifier.weight(1f).height(40.dp),
                                                border = BorderStroke(1.dp, EmeraldWin),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Copy Pass", style = MaterialTheme.typography.labelMedium, color = EmeraldWin, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                else -> {
                                    Button(
                                        onClick = onFetchRoomSecret,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldWin, contentColor = PureWhite)
                                    ) {
                                        Icon(Icons.Filled.Key, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("TAP TO SHOW ROOM ID & PASSWORD", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Player Action Row (JOIN / Joining Full + Prize List button) matching Screenshot 2
                if (tabIndex == 1 && !isAdmin) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onJoinClick,
                            enabled = myJoin == null && !isFull,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("join_match_${match.id}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    myJoin != null -> EmeraldWin
                                    isFull -> CrimsonAlert
                                    else -> AzureBlue
                                },
                                disabledContainerColor = if (myJoin != null) EmeraldWin else CrimsonAlert,
                                contentColor = PureWhite,
                                disabledContentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = when {
                                    myJoin != null -> "JOINED"
                                    isFull -> "Joining Full"
                                    match.entryFee == 0L -> "JOIN FREE"
                                    else -> "JOIN • ₹${match.entryFee}"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            color = TileSoftGray,
                            border = BorderStroke(1.dp, LightBorder),
                            onClick = onPrizeListClick
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = "Prize List",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextDark,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    Text(
                        text = "Join ke baad ye contest Ongoing me dikhega. Room ID / Password sirf Release ke baad, game start se 5 min pehle, sirf joined players ko dikhega.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextDarkMuted
                    )
                }

                // Inline Top 10 -> 1 Winning Prize Breakdown + Joined Players List right under every match card
                val effectiveRanks = remember(match) { buildEffectiveTop10Ranks(match) }
                Surface(
                    color = TileSoftGray,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LightBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Top 10 → 1 Winning Prize (Pool ₹${match.prizePool})",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val descendingRanks = effectiveRanks.sortedByDescending { it.first }
                        descendingRanks.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                pair.forEach { (rank, prize) ->
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        color = if (rank == 1) GoldBanner.copy(alpha = 0.25f) else PureWhite,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (rank == 1) GoldCoin else LightBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (rank == 1) "#1 🏆" else "#$rank",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextDark,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "₹$prize",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldWin,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                val joinedDisplayList = remember(matchJoins, match.joinedPlayerNames) {
                    if (matchJoins.isNotEmpty()) {
                        matchJoins.map { "${it.ffName} (ID: ${it.ffUid})" }
                    } else {
                        match.joinedPlayerNames
                    }
                }
                Surface(
                    color = TileSoftGray,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LightBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Groups, contentDescription = null, tint = AzureBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Joined Players (${joinedDisplayList.size}/${match.maxPlayers})",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (joinedDisplayList.isEmpty()) {
                            Text(
                                text = if (match.joinedCount > 0L) "${match.joinedCount} player(s) joined"
                                else "Abhi koi banda join nahi hai — pehle join karein!",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextDarkMuted
                            )
                        } else {
                            joinedDisplayList.forEachIndexed { idx, playerLabel ->
                                Text(
                                    text = "${idx + 1}. $playerLabel",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextDark,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // Admin Action Buttons
                if (isAdmin && tabIndex != 2) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onReleaseRoomClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldWin, contentColor = PureWhite),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Release Room ID", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = onPlayerPaymentClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldBanner, contentColor = TextDark),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Results / Pay", fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedButton(
                            onClick = onMarkCompletedClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("mark_completed_${match.id}"),
                            border = BorderStroke(1.dp, AzureBlue),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = AzureBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Finish Match → Move to Completed", color = AzureBlue, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (isAdmin && tabIndex == 2) {
                    Button(
                        onClick = onPlayerPaymentClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("player_payment_${match.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldWin, contentColor = PureWhite),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.Payments, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("PLAYER PAYMENT (${matchJoins.size})", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun LightStatTile(
    label: String,
    value: String,
    showCoin: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = TileSoftGray,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextDarkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showCoin) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(GoldCoin),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CurrencyRupee,
                            contentDescription = null,
                            tint = TextDark,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(3.dp))
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextDark,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun JoinMatchDialog(
    match: TournamentMatch,
    defaultFfName: String,
    defaultFfUid: String,
    walletBalance: Long,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var ffName by remember { mutableStateOf(defaultFfName) }
    var ffUid by remember { mutableStateOf(defaultFfUid) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Join ${match.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Entry Fee: ₹${match.entryFee} • Your Wallet: ₹$walletBalance\nEntry fee transfers directly from Player Wallet to Admin Wallet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberGold
                )
                OutlinedTextField(
                    value = ffName,
                    onValueChange = { ffName = it },
                    label = { Text("FF Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ffUid,
                    onValueChange = { ffUid = it },
                    label = { Text("FF UID") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (ffName.isBlank() || ffUid.trim().length < 4) {
                        error = "Enter valid FF Name and FF UID."
                    } else if (walletBalance < match.entryFee) {
                        error = "Insufficient balance (₹$walletBalance). Add money in Wallet first."
                    } else {
                        onConfirm(ffName, ffUid)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = MoltenOrange)
            ) {
                Text("Confirm Join")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun CreateOrEditRoomDialog(
    defaultMapType: TournamentMapType,
    existingMatch: TournamentMatch?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (
        mapType: String,
        title: String,
        mapName: String,
        priceList: String,
        entryFee: Long,
        prizePool: Long,
        winnerPrize: Long,
        runnerUpPrize: Long,
        perKill: Long,
        rankPrizes: List<Long>,
        matchTime: String,
        matchDate: String,
        startAtMillis: Long,
        mode: String,
        maxPlayers: Long,
        roomId: String,
        roomPassword: String,
        thumbnailBase64: String,
        statusOverride: String?
    ) -> Unit
) {
    var title by remember { mutableStateOf(existingMatch?.title ?: "${defaultMapType.displayTitle} Match") }
    var mapName by remember { mutableStateOf(existingMatch?.mapName ?: "Bermuda") }
    var priceList by remember { mutableStateOf(existingMatch?.priceList ?: "Top 10 Winning Prizes + Per Kill") }
    var entryFeeStr by remember { mutableStateOf((existingMatch?.entryFee ?: 20L).toString()) }
    var prizePoolStr by remember { mutableStateOf((existingMatch?.prizePool ?: 500L).toString()) }
    var winnerStr by remember { mutableStateOf((existingMatch?.winnerPrize ?: 200L).toString()) }
    var runnerUpStr by remember { mutableStateOf((existingMatch?.runnerUpPrize ?: 100L).toString()) }
    var perKillStr by remember { mutableStateOf((existingMatch?.perKill ?: 10L).toString()) }
    val initialRanks = remember(existingMatch) {
        val existing = existingMatch?.rankPrizes.orEmpty()
        List(10) { idx ->
            when {
                idx < existing.size -> existing[idx].toString()
                idx == 0 -> (existingMatch?.winnerPrize ?: 200L).toString()
                idx == 1 -> (existingMatch?.runnerUpPrize ?: 100L).toString()
                else -> "25"
            }
        }
    }
    val rankPrizeInputs = remember {
        mutableStateMapOf<Int, String>().apply {
            initialRanks.forEachIndexed { idx, v -> put(idx, v) }
        }
    }
    var mode by remember { mutableStateOf(existingMatch?.mode ?: defaultMapType.defaultMode) }
    var matchStatus by remember { mutableStateOf(existingMatch?.status ?: "UPCOMING") }
    var maxPlayersStr by remember { mutableStateOf((existingMatch?.maxPlayers ?: 48L).toString()) }
    var roomId by remember { mutableStateOf("") }
    var roomPassword by remember { mutableStateOf("") }
    var thumbnailBase64 by remember { mutableStateOf(existingMatch?.thumbnailBase64 ?: "") }

    var startOffsetMinutes by remember { mutableLongStateOf(30L) }
    val computedMillis = remember(startOffsetMinutes, existingMatch) {
        if (existingMatch != null && startOffsetMinutes == 30L) existingMatch.startAtMillis
        else System.currentTimeMillis() + startOffsetMinutes * 60_000L
    }
    var matchDate by remember {
        mutableStateOf(
            existingMatch?.matchDate ?: SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(computedMillis))
        )
    }
    var matchTime by remember {
        mutableStateOf(
            existingMatch?.matchTime ?: SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(computedMillis))
        )
    }

    val pickPhoto = rememberPhotoPickerBase64 { thumbnailBase64 = it }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existingMatch == null) "Create Room" else "Edit Room") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = pickPhoto, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (thumbnailBase64.isBlank()) "Pick Thumbnail from Gallery" else "Change Thumbnail")
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Text / Match Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = mapName, onValueChange = { mapName = it }, label = { Text("Map Name (Bermuda, Purgatory, etc.)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = priceList, onValueChange = { priceList = it }, label = { Text("Price List") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = entryFeeStr, onValueChange = { entryFeeStr = it.filter(Char::isDigit) }, label = { Text("Entry Fee") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = prizePoolStr, onValueChange = { prizePoolStr = it.filter(Char::isDigit) }, label = { Text("Prize Pool") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = winnerStr,
                        onValueChange = {
                            val clean = it.filter(Char::isDigit)
                            winnerStr = clean
                            rankPrizeInputs[0] = clean
                        },
                        label = { Text("Winner (#1)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = runnerUpStr,
                        onValueChange = {
                            val clean = it.filter(Char::isDigit)
                            runnerUpStr = clean
                            rankPrizeInputs[1] = clean
                        },
                        label = { Text("Runner-up (#2)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = perKillStr, onValueChange = { perKillStr = it.filter(Char::isDigit) }, label = { Text("Per Kill") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = maxPlayersStr, onValueChange = { maxPlayersStr = it.filter(Char::isDigit) }, label = { Text("Max Players") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Text("Top 10 → 1 Winning Rank Prizes (₹)", style = MaterialTheme.typography.labelMedium, color = CyberGold, fontWeight = FontWeight.Bold)
                (9 downTo 0).toList().chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { idx ->
                            OutlinedTextField(
                                value = rankPrizeInputs[idx] ?: "0",
                                onValueChange = {
                                    val clean = it.filter(Char::isDigit)
                                    rankPrizeInputs[idx] = clean
                                    if (idx == 0) winnerStr = clean
                                    if (idx == 1) runnerUpStr = clean
                                },
                                label = { Text("Rank #${idx + 1} ₹") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                Text("Mode", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("SOLO", "DUO", "SQUAD").forEach { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = { mode = m },
                            label = { Text(m) }
                        )
                    }
                }
                Text("Start Time Schedule", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(4L to "4m", 15L to "15m", 30L to "30m", 60L to "1h").forEach { (mins, lbl) ->
                        FilterChip(
                            selected = startOffsetMinutes == mins,
                            onClick = {
                                startOffsetMinutes = mins
                                val t = System.currentTimeMillis() + mins * 60_000L
                                matchTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(t))
                                matchDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(t))
                            },
                            label = { Text(lbl) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = matchDate, onValueChange = { matchDate = it }, label = { Text("Date") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = matchTime, onValueChange = { matchTime = it }, label = { Text("Time") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = roomId, onValueChange = { roomId = it }, label = { Text("Room ID (Optional now)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = roomPassword, onValueChange = { roomPassword = it }, label = { Text("Password (Optional now)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (existingMatch != null) {
                    Text("Match Status", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("UPCOMING", "ONGOING", "COMPLETED").forEach { st ->
                            FilterChip(
                                selected = matchStatus == st,
                                onClick = { matchStatus = st },
                                label = { Text(st) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rankList = (0 until 10).map { idx -> rankPrizeInputs[idx]?.toLongOrNull() ?: 0L }
                    onConfirm(
                        existingMatch?.mapType ?: defaultMapType.displayTitle,
                        title.ifBlank { defaultMapType.displayTitle },
                        mapName.ifBlank { "Bermuda" },
                        priceList,
                        entryFeeStr.toLongOrNull() ?: 0L,
                        prizePoolStr.toLongOrNull() ?: 0L,
                        winnerStr.toLongOrNull() ?: rankList.firstOrNull() ?: 0L,
                        runnerUpStr.toLongOrNull() ?: rankList.getOrNull(1) ?: 0L,
                        perKillStr.toLongOrNull() ?: 0L,
                        rankList,
                        matchTime.ifBlank { "08:00 PM" },
                        matchDate.ifBlank { "Today" },
                        computedMillis,
                        mode,
                        (maxPlayersStr.toLongOrNull() ?: 48L).coerceIn(2L, 100L),
                        roomId,
                        roomPassword,
                        thumbnailBase64,
                        if (existingMatch != null) matchStatus else null
                    )
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = GoldBanner, contentColor = TextDark)
            ) {
                Text(if (existingMatch == null) "Create Room" else "Update Room", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun buildEffectiveTop10Ranks(match: TournamentMatch): List<Pair<Int, Long>> {
    return (1..10).map { rank ->
        val amt = when {
            rank - 1 < match.rankPrizes.size -> match.rankPrizes[rank - 1]
            rank == 1 -> match.winnerPrize
            rank == 2 -> match.runnerUpPrize
            else -> 0L
        }
        rank to amt
    }
}

@Composable
fun ReleaseRoomIdDialog(
    match: TournamentMatch,
    joinedPlayers: List<MatchJoin> = emptyList(),
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var roomId by remember { mutableStateOf("") }
    var roomPassword by remember { mutableStateOf("") }
    var confirmed by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Release Room ID (${match.title})") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Room ID + Password ONLY Joined Players (${joinedPlayers.size}) ko milega — 5 min pehle match start hone se.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberGold
                )

                if (joinedPlayers.isNotEmpty()) {
                    Surface(
                        color = CarbonElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CarbonCardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "Joined Players (${joinedPlayers.size}):",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldWin,
                                fontWeight = FontWeight.Bold
                            )
                            joinedPlayers.forEachIndexed { idx, join ->
                                Text(
                                    "${idx + 1}. ${join.ffName} (ID: ${join.ffUid})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        "Abhi 0 players ne join kiya hai. Join karne wale players ko hi ye Room ID dikhega.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                OutlinedTextField(
                    value = roomId,
                    onValueChange = { roomId = it; error = null },
                    label = { Text("Room ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("release_room_id_input")
                )
                OutlinedTextField(
                    value = roomPassword,
                    onValueChange = { roomPassword = it; error = null },
                    label = { Text("Password") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("release_room_password_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { confirmed = !confirmed; error = null }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = confirmed,
                        onCheckedChange = { confirmed = it; error = null }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Confirm: Send Room ID & Password ONLY to Joined Players",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }

                if (error != null) {
                    Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        roomId.isBlank() || roomPassword.isBlank() ->
                            error = "Room ID aur Password dono enter karein."
                        !confirmed ->
                            error = "Pehle Confirm checkbox tick karein."
                        else -> onConfirm(roomId, roomPassword)
                    }
                },
                enabled = !isBusy,
                modifier = Modifier.testTag("release_room_one_click_button"),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldWin, contentColor = PureWhite)
            ) {
                Text("Release Room ID ONE CLICK", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun JoinedMatchRoomDialog(
    match: TournamentMatch,
    myJoin: MatchJoin?,
    roomSecret: RoomSecret?,
    nowMillis: Long,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val fiveMinutesBefore = match.startAtMillis - 5 * 60 * 1000L
    val withinFiveMinWindow = match.startAtMillis == 0L || nowMillis >= fiveMinutesBefore
    val secsRemaining = ((fiveMinutesBefore - nowMillis) / 1_000L).coerceAtLeast(1L)
    val minsRemaining = secsRemaining / 60L
    val remSecs = secsRemaining % 60L

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(match.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${match.mapType} • ${match.mapName} • ${match.matchDate} at ${match.matchTime}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberGold
                )
                if (myJoin != null) {
                    Text(
                        text = "Joined as: ${myJoin.ffName} (ID: ${myJoin.ffUid})",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                when {
                    !match.roomReleased -> {
                        Text(
                            text = if (!isAdmin && !withinFiveMinWindow) {
                                "Room ID 5 min pehle milega (${minsRemaining}m ${remSecs}s baaki hain)."
                            } else {
                                "Admin ne Room ID abhi release nahi kiya hai. Release hote hi turant dikhega."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                    !isAdmin && !withinFiveMinWindow -> {
                        Text(
                            text = "Room ID 5 min pehle milega (${minsRemaining}m ${remSecs}s baaki hain).",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldBanner,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    roomSecret != null -> {
                        Surface(
                            color = CarbonElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldWin)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("ROOM ID: ${roomSecret.roomId}", style = MaterialTheme.typography.titleLarge, color = EmeraldWin, fontWeight = FontWeight.Bold)
                                Text("PASSWORD: ${roomSecret.roomPassword}", style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    clipboard.setText(AnnotatedString(roomSecret.roomId))
                                    onNotify("Room ID copied!")
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldBanner, contentColor = TextDark)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy Room ID", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(roomSecret.roomPassword))
                                    onNotify("Password copied!")
                                },
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, EmeraldWin)
                            ) {
                                Text("Copy Pass", color = EmeraldWin, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    else -> {
                        Text("Loading Room ID & Password...", style = MaterialTheme.typography.bodyMedium, color = CyberGold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun PlayerPaymentDialog(
    match: TournamentMatch,
    joins: List<MatchJoin>,
    adminWalletBalance: Long,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onPayAllOneClick: (List<PlayerPayoutInput>) -> Unit
) {
    val posMap = remember { mutableStateMapOf<String, String>() }
    val killsMap = remember { mutableStateMapOf<String, String>() }
    val amountMap = remember { mutableStateMapOf<String, String>() }

    joins.forEach { join ->
        posMap.putIfAbsent(join.id, join.position.toString())
        killsMap.putIfAbsent(join.id, join.kills.toString())
        amountMap.putIfAbsent(join.id, join.prizeAmount.toString())
    }

    val pendingTotal = joins.sumOf { join ->
        val entered = amountMap[join.id]?.toLongOrNull() ?: 0L
        if (!join.payoutPaid) entered else (entered - join.prizeAmount).coerceAtLeast(0L)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Player Payment — ${match.title}") },
        text = {
            if (joins.isEmpty()) {
                Text("No players joined this match yet.")
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = CarbonElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (pendingTotal > adminWalletBalance) MaterialTheme.colorScheme.error else EmeraldWin.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Admin Wallet: ₹$adminWalletBalance", style = MaterialTheme.typography.titleSmall, color = EmeraldWin, fontWeight = FontWeight.Bold)
                                Text("To Pay: ₹$pendingTotal", style = MaterialTheme.typography.titleSmall, color = CyberGold, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                "Winner: ₹${match.winnerPrize} • Runner-up: ₹${match.runnerUpPrize} • Per Kill: ₹${match.perKill}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            if (pendingTotal > adminWalletBalance) {
                                Text(
                                    "Insufficient Admin Wallet balance. Add ₹${pendingTotal - adminWalletBalance} in Wallet first.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    joins.forEach { join ->
                        val killsCount = killsMap[join.id]?.toLongOrNull() ?: 0L
                        val killReward = killsCount * match.perKill
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CarbonElevated),
                            border = BorderStroke(1.dp, CarbonCardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${join.ffName} (ID: ${join.ffUid})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    if (join.payoutPaid) {
                                        Text("PAID ₹${join.prizeAmount}", style = MaterialTheme.typography.labelSmall, color = EmeraldWin, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(
                                        value = posMap[join.id] ?: "0",
                                        onValueChange = { posMap[join.id] = it.filter(Char::isDigit) },
                                        label = { Text("Pos") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = killsMap[join.id] ?: "0",
                                        onValueChange = { killsMap[join.id] = it.filter(Char::isDigit) },
                                        label = { Text("Kills") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = amountMap[join.id] ?: "0",
                                        onValueChange = { amountMap[join.id] = it.filter(Char::isDigit) },
                                        label = { Text("Amount ₹") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1.3f)
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val currentAmt = amountMap[join.id]?.toLongOrNull() ?: 0L
                                    if (match.winnerPrize > 0L) {
                                        FilterChip(
                                            selected = currentAmt == match.winnerPrize + killReward,
                                            onClick = {
                                                posMap[join.id] = "1"
                                                amountMap[join.id] = (match.winnerPrize + killReward).toString()
                                            },
                                            label = { Text("Win ₹${match.winnerPrize + killReward}") }
                                        )
                                    }
                                    if (match.runnerUpPrize > 0L) {
                                        FilterChip(
                                            selected = currentAmt == match.runnerUpPrize + killReward,
                                            onClick = {
                                                posMap[join.id] = "2"
                                                amountMap[join.id] = (match.runnerUpPrize + killReward).toString()
                                            },
                                            label = { Text("2nd ₹${match.runnerUpPrize + killReward}") }
                                        )
                                    }
                                    if (match.perKill > 0L) {
                                        FilterChip(
                                            selected = killReward > 0L && currentAmt == killReward,
                                            onClick = { amountMap[join.id] = killReward.toString() },
                                            label = { Text("Kills ₹$killReward") }
                                        )
                                    }
                                    FilterChip(
                                        selected = currentAmt == 0L,
                                        onClick = { amountMap[join.id] = "0" },
                                        label = { Text("₹0") }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (joins.isNotEmpty()) {
                Button(
                    onClick = {
                        val inputs = joins.map { join ->
                            PlayerPayoutInput(
                                joinId = join.id,
                                userId = join.userId,
                                ffName = join.ffName,
                                kills = killsMap[join.id]?.toLongOrNull() ?: 0L,
                                position = posMap[join.id]?.toLongOrNull() ?: 0L,
                                prizeAmount = amountMap[join.id]?.toLongOrNull() ?: 0L
                            )
                        }
                        onPayAllOneClick(inputs)
                    },
                    enabled = !isBusy && pendingTotal <= adminWalletBalance,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldWin, contentColor = ObsidianBg)
                ) {
                    Text("Pay All in One Click", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
