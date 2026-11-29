package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppConfig
import com.example.data.DEFAULT_TOURNAMENT_RULES
import com.example.data.MatchJoin
import com.example.data.PlayerPayoutInput
import com.example.data.RoomSecret
import com.example.data.SmsAnnouncement
import com.example.data.TournamentMapType
import com.example.data.TournamentMatch
import com.example.data.UserProfile
import com.example.ui.components.Base64OrDrawableImage
import com.example.ui.components.EmptyArenaCard
import com.example.ui.components.QrDisplayBox
import com.example.ui.components.formatTimestamp
import com.example.ui.components.rememberPhotoPickerBase64
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.CarbonCardBorder
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CyberGold
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GoldBanner
import com.example.ui.theme.IceCanvas
import com.example.ui.theme.LightBorder
import com.example.ui.theme.MoltenOrange
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextDarkMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TileSoftGray
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuDetailScreen(
    destination: MenuDestination,
    isAdmin: Boolean,
    isBusy: Boolean,
    userProfile: UserProfile?,
    appConfig: AppConfig,
    matches: List<TournamentMatch>,
    userJoins: List<MatchJoin>,
    allJoins: List<MatchJoin>,
    allUsers: List<UserProfile>,
    announcements: List<SmsAnnouncement>,
    onBack: () -> Unit,
    onReleaseRoomId: (String, String, String) -> Unit,
    onObserveRoomSecret: (String) -> Flow<RoomSecret?> = { flowOf(null) },
    onPayAllPlayers: (TournamentMatch, List<PlayerPayoutInput>) -> Unit,
    onUpdateProfile: (String, String, String, String, String, String, String) -> Unit,
    onUpdateAppConfig: (String, String, String, String, String, String, String, String, String) -> Unit,
    onCreateAdminInvite: (String, String) -> Unit,
    onSendMembersSms: (String, String, Int) -> Unit,
    onSendToPlayerGmail: (String, Long, String) -> Unit = { _, _, _ -> },
    onOpenMatch: (String, Int) -> Unit = { _, _ -> },
    onNotify: (String) -> Unit,
    isNotificationsAllowed: Boolean = true,
    onRequestNotifications: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(IceCanvas)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = destination.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("menu_detail_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianBg)
        )

        when (destination) {
            MenuDestination.PENDING_RESULTS -> PendingResultsContent(
                isAdmin = isAdmin,
                isBusy = isBusy,
                adminWalletBalance = appConfig.adminWalletBalance,
                matches = matches,
                userJoins = userJoins,
                allJoins = allJoins,
                onReleaseRoomId = onReleaseRoomId,
                onObserveRoomSecret = onObserveRoomSecret,
                onPayAllPlayers = onPayAllPlayers,
                onNotify = onNotify
            )
            MenuDestination.TOURNAMENT_LINK -> TournamentLinkContent(
                appConfig = appConfig,
                onNotify = onNotify
            )
            MenuDestination.MY_PROFILE -> MyProfileContent(
                userProfile = userProfile,
                isBusy = isBusy,
                onSave = onUpdateProfile
            )
            MenuDestination.MY_STATISTICS -> MyStatisticsContent(
                userProfile = userProfile,
                userJoins = userJoins
            )
            MenuDestination.MY_MATCHES -> MyMatchesContent(
                userJoins = userJoins
            )
            MenuDestination.NOTIFICATIONS, MenuDestination.MEMBERS_SMS -> NotificationsSmsContent(
                isAdmin = isAdmin,
                isBusy = isBusy,
                matches = matches,
                announcements = announcements,
                allUsers = allUsers,
                isNotificationsAllowed = isNotificationsAllowed,
                onRequestNotifications = onRequestNotifications,
                onSendMembersSms = onSendMembersSms,
                onOpenMatch = onOpenMatch
            )
            MenuDestination.ALL_JOINED_MEMBERS -> AllJoinedMembersContent(
                allUsers = allUsers,
                adminWalletBalance = appConfig.adminWalletBalance,
                isBusy = isBusy,
                onSendToPlayerGmail = onSendToPlayerGmail
            )
            MenuDestination.QR_SETUP,
            MenuDestination.NAME_SETUP,
            MenuDestination.PAYMENT_SETTINGS_UPI -> AdminAppConfigContent(
                destination = destination,
                appConfig = appConfig,
                isBusy = isBusy,
                onSave = onUpdateAppConfig
            )
            MenuDestination.CREATE_NEW_ACCOUNT -> CreateAdminAccountContent(
                isBusy = isBusy,
                onCreateAdminInvite = onCreateAdminInvite
            )
            MenuDestination.CONTACT_US -> ContactUsContent(
                contactNumber = appConfig.contactNumber.ifBlank { "8208713691" },
                onNotify = onNotify
            )
            MenuDestination.TOURNAMENT_RULES,
            MenuDestination.IMPORTANT_NOTICE,
            MenuDestination.FAQ,
            MenuDestination.ABOUT_US,
            MenuDestination.PRIVACY_POLICY,
            MenuDestination.TERMS -> InfoDocumentContent(
                destination = destination,
                appConfig = appConfig,
                isAdmin = isAdmin,
                isBusy = isBusy,
                onSaveNotice = { notice ->
                    onUpdateAppConfig(
                        appConfig.ownerName,
                        appConfig.ownerTitle,
                        appConfig.ownerDpBase64,
                        appConfig.upiId,
                        appConfig.qrBase64,
                        appConfig.qrCaption,
                        notice,
                        appConfig.adminWalletEmail,
                        appConfig.tournamentRules
                    )
                },
                onSaveRules = { newRules ->
                    onUpdateAppConfig(
                        appConfig.ownerName,
                        appConfig.ownerTitle,
                        appConfig.ownerDpBase64,
                        appConfig.upiId,
                        appConfig.qrBase64,
                        appConfig.qrCaption,
                        appConfig.importantNotice,
                        appConfig.adminWalletEmail,
                        newRules
                    )
                }
            )
            else -> Unit
        }
    }
}

@Composable
private fun PendingResultsContent(
    isAdmin: Boolean,
    isBusy: Boolean,
    adminWalletBalance: Long,
    matches: List<TournamentMatch>,
    userJoins: List<MatchJoin>,
    allJoins: List<MatchJoin>,
    onReleaseRoomId: (String, String, String) -> Unit,
    onObserveRoomSecret: (String) -> Flow<RoomSecret?>,
    onPayAllPlayers: (TournamentMatch, List<PlayerPayoutInput>) -> Unit,
    onNotify: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var releasingMatch by remember { mutableStateOf<TournamentMatch?>(null) }
    var payoutMatch by remember { mutableStateOf<TournamentMatch?>(null) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val pendingMatches = remember(matches, userJoins, isAdmin) {
        val joinedIds = userJoins.map { it.matchId }.toSet()
        matches.filter {
            it.status != "COMPLETED" && (isAdmin || joinedIds.contains(it.id))
        }.sortedBy { it.startAtMillis }
    }
    val joinsByMatch = remember(allJoins) { allJoins.groupBy { it.matchId } }
    val userJoinsByMatch = remember(userJoins) { userJoins.associateBy { it.matchId } }

    if (pendingMatches.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            EmptyArenaCard(
                title = "No Pending Results",
                subtitle = if (isAdmin) "Create a match room first. From here you can see Joined Players, Release Room ID in ONE CLICK, and settle payouts."
                else "Matches you join that are awaiting Room ID or final results appear here.",
                icon = Icons.Filled.PendingActions,
                lightMode = true
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(pendingMatches, key = { it.id }) { match ->
                val joinedList = joinsByMatch[match.id].orEmpty()
                val count = if (isAdmin) joinedList.size else match.joinedCount.toInt()
                val myJoin = userJoinsByMatch[match.id]
                val fiveMinBefore = match.startAtMillis - 5 * 60 * 1000L
                val withinFiveMin = match.startAtMillis == 0L || nowMillis >= fiveMinBefore
                val secsRem = ((fiveMinBefore - nowMillis) / 1_000L).coerceAtLeast(1L)
                val canObserveSecret = (isAdmin || myJoin != null) && match.roomReleased && (isAdmin || withinFiveMin)
                val liveSecret by remember(match.id, canObserveSecret) {
                    if (canObserveSecret) onObserveRoomSecret(match.id) else flowOf(null)
                }.collectAsStateWithLifecycle(initialValue = null)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, LightBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(match.title, style = MaterialTheme.typography.titleMedium, color = TextDark, fontWeight = FontWeight.Bold)
                        Text("${match.mapType} • ${match.matchDate} ${match.matchTime}", style = MaterialTheme.typography.labelMedium, color = TextDarkMuted)
                        Text(
                            text = if (match.roomReleased) "Room ID Released • $count Players Joined" else "Room ID Not Released • $count Players Joined",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (match.roomReleased) EmeraldWin else MoltenOrange,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (isAdmin) {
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
                                        text = "Joined Players List (${joinedList.size}):",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (joinedList.isEmpty()) {
                                        Text(
                                            text = "No players joined yet.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextDarkMuted
                                        )
                                    } else {
                                        joinedList.forEachIndexed { idx, j ->
                                            Text(
                                                text = "${idx + 1}. ${j.ffName} (FF ID: ${j.ffUid})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextDark
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (myJoin != null) {
                            Surface(
                                color = CarbonSurface,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    when {
                                        !withinFiveMin -> {
                                            Text(
                                                text = "Room ID 5 min pehle milega (${secsRem / 60}m ${secsRem % 60}s baaki)",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = GoldBanner,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        !match.roomReleased -> {
                                            Text(
                                                text = "Waiting for Admin to release Room ID...",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextPrimary
                                            )
                                        }
                                        liveSecret != null -> {
                                            Text("ROOM ID: ${liveSecret!!.roomId}", style = MaterialTheme.typography.titleSmall, color = EmeraldWin, fontWeight = FontWeight.Bold)
                                            Text("PASSWORD: ${liveSecret!!.roomPassword}", style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                                            Button(
                                                onClick = {
                                                    clipboard.setText(AnnotatedString(liveSecret!!.roomId))
                                                    onNotify("Room ID copied!")
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = GoldBanner, contentColor = TextDark)
                                            ) {
                                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Copy Room ID", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (isAdmin) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { releasingMatch = match },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldWin, contentColor = PureWhite)
                                ) {
                                    Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Release Room ID", fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { payoutMatch = match },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldBanner, contentColor = TextDark)
                                ) {
                                    Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pay Results", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    releasingMatch?.let { match ->
        ReleaseRoomIdDialog(
            match = match,
            joinedPlayers = joinsByMatch[match.id].orEmpty(),
            isBusy = isBusy,
            onDismiss = { releasingMatch = null },
            onConfirm = { rId, rPass ->
                onReleaseRoomId(match.id, rId, rPass)
                releasingMatch = null
            }
        )
    }

    payoutMatch?.let { match ->
        PlayerPaymentDialog(
            match = match,
            joins = joinsByMatch[match.id].orEmpty(),
            adminWalletBalance = adminWalletBalance,
            isBusy = isBusy,
            onDismiss = { payoutMatch = null },
            onPayAllOneClick = { payouts ->
                onPayAllPlayers(match, payouts)
                payoutMatch = null
            }
        )
    }
}

@Composable
private fun TournamentLinkContent(
    appConfig: AppConfig,
    onNotify: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val officialLink = appConfig.tournamentLink.ifBlank { "https://badaltournament.app/join" }

    // No Create Link, only ONE App Link "Badal Tournament" + COPY button (same in Admin and Player Menu)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CarbonSurface),
            border = BorderStroke(1.dp, MoltenOrange.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Link, contentDescription = null, tint = CyberGold)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Badal Tournament",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                }
                Surface(
                    color = CarbonElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CarbonCardBorder)
                ) {
                    Text(
                        text = officialLink,
                        style = MaterialTheme.typography.bodyLarge,
                        color = CyberGold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    )
                }
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(officialLink))
                        onNotify("Badal Tournament link copied!")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("copy_tournament_link_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MoltenOrange)
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("COPY", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MyProfileContent(
    userProfile: UserProfile?,
    isBusy: Boolean,
    onSave: (String, String, String, String, String, String, String) -> Unit
) {
    var fullName by remember(userProfile) { mutableStateOf(userProfile?.fullName ?: "") }
    var mobile by remember(userProfile) { mutableStateOf(userProfile?.mobileNumber ?: "") }
    var email by remember(userProfile) { mutableStateOf(userProfile?.email ?: "") }
    var country by remember(userProfile) { mutableStateOf(userProfile?.country ?: "India") }
    var ffName by remember(userProfile) { mutableStateOf(userProfile?.ffName ?: "") }
    var ffUid by remember(userProfile) { mutableStateOf(userProfile?.ffUid ?: "") }
    var passcode by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Gmail") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = ffName, onValueChange = { ffName = it }, label = { Text("FF Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = ffUid, onValueChange = { ffUid = it }, label = { Text("FF UID") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = passcode, onValueChange = { passcode = it }, label = { Text("New Password / PIN (Optional)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(6.dp))
        Button(
            onClick = { onSave(fullName, mobile, email, country, ffName, ffUid, passcode) },
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MoltenOrange)
        ) {
            Text("Save Profile", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MyStatisticsContent(
    userProfile: UserProfile?,
    userJoins: List<MatchJoin>
) {
    val kills = userProfile?.totalKills ?: userJoins.sumOf { it.kills }
    val matches = userProfile?.matchesPlayed ?: userJoins.size.toLong()
    val won = userProfile?.totalWon ?: userJoins.sumOf { it.prizeAmount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CarbonSurface),
            border = BorderStroke(1.dp, CarbonCardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatBox("MATCHES", "$matches", CyberGold)
                StatBox("KILLS", "$kills", MoltenOrange)
                StatBox("WON", "₹$won", EmeraldWin)
            }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun MyMatchesContent(userJoins: List<MatchJoin>) {
    val sorted = remember(userJoins) {
        userJoins.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
    }
    if (sorted.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            EmptyArenaCard(
                title = "No Joined Matches",
                subtitle = "Select any map on Home and join an upcoming match.",
                icon = Icons.Filled.SportsEsports
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(sorted, key = { it.id }) { join ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, CarbonCardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(join.matchTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text("${join.mapType} • FF: ${join.ffName} (${join.ffUid})", style = MaterialTheme.typography.labelMedium, color = CyberGold)
                        Text(
                            text = if (join.status == "COMPLETED") {
                                "Position: #${join.position} • Kills: ${join.kills} • Prize: ₹${join.prizeAmount}"
                            } else {
                                "Entry Paid: ₹${join.entryFee} • Status: ${join.status}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (join.status == "COMPLETED") EmeraldWin else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationsSmsContent(
    isAdmin: Boolean,
    isBusy: Boolean,
    matches: List<TournamentMatch>,
    announcements: List<SmsAnnouncement>,
    allUsers: List<UserProfile>,
    isNotificationsAllowed: Boolean,
    onRequestNotifications: () -> Unit,
    onSendMembersSms: (String, String, Int) -> Unit,
    onOpenMatch: (String, Int) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val activeMatches = remember(matches) {
        matches.filter { it.status == "UPCOMING" || it.status == "ONGOING" }
            .sortedBy { it.startAtMillis }
    }
    val sorted = remember(announcements) {
        announcements.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, if (isNotificationsAllowed) EmeraldWin.copy(alpha = 0.5f) else GoldBanner),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isNotificationsAllowed) "Match & Room ID Alerts Active" else "Match & Room ID Alerts Off",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextDark,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isNotificationsAllowed) "Naya Match aur Room ID release hote hi aapko turant notification milega."
                            else "Naye Match aur Room ID & Password ke turant alert ke liye Notification allow karein.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextDarkMuted
                        )
                    }
                    if (!isNotificationsAllowed) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onRequestNotifications,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldBanner, contentColor = TextDark)
                        ) {
                            Text("Allow", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        if (isAdmin) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, MoltenOrange.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Send Members SMS (${allUsers.size} Members)", style = MaterialTheme.typography.titleMedium, color = CyberGold)
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("SMS Message") }, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (title.isNotBlank() && message.isNotBlank()) {
                                        onSendMembersSms(title, message, allUsers.size)
                                        title = ""
                                        message = ""
                                    }
                                },
                                enabled = !isBusy && title.isNotBlank() && message.isNotBlank(),
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = MoltenOrange)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Broadcast All")
                            }
                            OutlinedButton(
                                onClick = {
                                    val numbers = allUsers.mapNotNull { it.mobileNumber.takeIf(String::isNotBlank) }.joinToString(";")
                                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$numbers")).apply {
                                        putExtra("sms_body", if (message.isNotBlank()) "$title: $message" else "Badal Tournament Update")
                                    }
                                    runCatching { context.startActivity(intent) }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Carrier SMS")
                            }
                        }
                    }
                }
            }
        }

        if (activeMatches.isNotEmpty()) {
            item {
                Text(
                    text = "Live & Upcoming Match Alerts (${activeMatches.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyDeep,
                    fontWeight = FontWeight.Bold
                )
            }
            items(activeMatches, key = { "match_notif_${it.id}" }) { match ->
                val isOngoing = match.status == "ONGOING"
                val feeLabel = if (match.entryFee <= 0L) "FREE" else "₹${match.entryFee}"
                val targetMapId = TournamentMapType.fromMapType(match.mapType).id
                val targetTab = if (isOngoing) 0 else 1
                Card(
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, if (isOngoing) EmeraldWin else AzureBlue.copy(alpha = 0.45f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (isOngoing) EmeraldWin.copy(alpha = 0.14f) else AzureBlue.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "${match.mapType} • ${if (isOngoing) "LIVE ONGOING" else "UPCOMING"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isOngoing) EmeraldWin else AzureBlue,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "${match.joinedCount}/${match.maxPlayers} Spots",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextDarkMuted,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = match.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextDark,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Schedule, contentDescription = null, tint = TextDarkMuted, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${match.matchDate} at ${match.matchTime} • Entry: $feeLabel • Prize: ₹${match.prizePool}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextDarkMuted
                            )
                        }
                        Button(
                            onClick = { onOpenMatch(targetMapId, targetTab) },
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isOngoing) EmeraldWin else AzureBlue,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (isOngoing) "Ongoing Match Kholo →" else "Match Dekhein / Join Karein →", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (sorted.isNotEmpty()) {
            item {
                Text(
                    text = "All Notifications & Announcements (${sorted.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyDeep,
                    fontWeight = FontWeight.Bold
                )
            }
            items(sorted, key = { it.id }) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, CarbonCardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall, color = CyberGold, fontWeight = FontWeight.Bold)
                        Text(item.message, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Text(formatTimestamp(item.createdAt), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
        }

        if (activeMatches.isEmpty() && sorted.isEmpty()) {
            item {
                EmptyArenaCard(
                    title = "No Notifications Yet",
                    subtitle = "Koi bhi naya match banega ya Room ID release hoga to turant yahan dikhega.",
                    icon = Icons.Filled.Notifications,
                    lightMode = true
                )
            }
        }
    }
}

@Composable
private fun AllJoinedMembersContent(
    allUsers: List<UserProfile>,
    adminWalletBalance: Long,
    isBusy: Boolean,
    onSendToPlayerGmail: (String, Long, String) -> Unit
) {
    var selectedPlayerEmail by remember { mutableStateOf<String?>(null) }
    val sorted = remember(allUsers) {
        allUsers.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
    }
    if (sorted.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            EmptyArenaCard(
                title = "No Registered Members Yet",
                subtitle = "Registered players' Name, Number, Gmail, Country, FF Name, and Time will appear here.",
                icon = Icons.Filled.Groups
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(sorted, key = { it.userId }) { u ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, CarbonCardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(u.fullName, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text("₹${u.walletBalance}", style = MaterialTheme.typography.titleSmall, color = EmeraldWin, fontWeight = FontWeight.Bold)
                        }
                        Text("FF Name: ${u.ffName} (UID: ${u.ffUid})", style = MaterialTheme.typography.bodyMedium, color = CyberGold)
                        Text("Mobile: ${u.mobileNumber} • Country: ${u.country}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("Gmail: ${u.email}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("Joined: ${formatTimestamp(u.createdAt)}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        if (u.email.contains("@")) {
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = { selectedPlayerEmail = u.email },
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, EmeraldWin)
                            ) {
                                Text("Send ₹ to Gmail Wallet", color = EmeraldWin, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    selectedPlayerEmail?.let { email ->
        SendToPlayerGmailDialog(
            adminWalletBalance = adminWalletBalance,
            allUsers = allUsers,
            initialEmail = email,
            isBusy = isBusy,
            onDismiss = { selectedPlayerEmail = null },
            onConfirmSend = { targetEmail, amt, note ->
                onSendToPlayerGmail(targetEmail, amt, note)
                selectedPlayerEmail = null
            }
        )
    }
}

@Composable
private fun AdminAppConfigContent(
    destination: MenuDestination,
    appConfig: AppConfig,
    isBusy: Boolean,
    onSave: (String, String, String, String, String, String, String, String, String) -> Unit
) {
    var ownerName by remember(appConfig) { mutableStateOf(appConfig.ownerName) }
    var ownerTitle by remember(appConfig) { mutableStateOf(appConfig.ownerTitle) }
    var ownerDpBase64 by remember(appConfig) { mutableStateOf(appConfig.ownerDpBase64) }
    var adminWalletEmail by remember(appConfig) {
        mutableStateOf(appConfig.adminWalletEmail.ifBlank { "badalffx1m@gmail.com" })
    }
    var upiId by remember(appConfig) { mutableStateOf(appConfig.upiId) }
    var qrBase64 by remember(appConfig) { mutableStateOf(appConfig.qrBase64) }
    var qrCaption by remember(appConfig) { mutableStateOf(appConfig.qrCaption) }
    var notice by remember(appConfig) { mutableStateOf(appConfig.importantNotice) }

    val pickDp = rememberPhotoPickerBase64 { ownerDpBase64 = it }
    val pickQr = rememberPhotoPickerBase64 { qrBase64 = it }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (destination == MenuDestination.NAME_SETUP) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .align(Alignment.CenterHorizontally)
            ) {
                Base64OrDrawableImage(
                    base64 = ownerDpBase64,
                    fallbackDrawable = R.drawable.img_owner_badal,
                    contentDescription = "Owner DP",
                    modifier = Modifier.fillMaxSize()
                )
            }
            OutlinedButton(onClick = pickDp, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Change Owner DP from Gallery")
            }
            OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text("Owner Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = ownerTitle, onValueChange = { ownerTitle = it }, label = { Text("Owner Role Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }

        if (destination == MenuDestination.QR_SETUP || destination == MenuDestination.PAYMENT_SETTINGS_UPI) {
            QrDisplayBox(
                qrBase64 = qrBase64,
                upiPayload = "upi://pay?pa=$upiId&pn=$ownerName",
                modifier = Modifier
                    .size(180.dp)
                    .align(Alignment.CenterHorizontally)
            )
            OutlinedButton(onClick = pickQr, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Upload Custom UPI QR from Gallery")
            }
            OutlinedTextField(
                value = adminWalletEmail,
                onValueChange = { adminWalletEmail = it },
                label = { Text("Admin Wallet Gmail (All Entry Fees Receive Here)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("settings_admin_gmail_input")
            )
            Text(
                text = "Mobile number / UPI baad me link kar sakte ho. Jab tak link nahi hai, saare players ke join paise isi Gmail ke Admin Wallet me jama honge — baad me kabhi bhi withdraw kar sakte ho.",
                style = MaterialTheme.typography.bodySmall,
                color = CyberGold
            )
            OutlinedTextField(value = upiId, onValueChange = { upiId = it }, label = { Text("Official UPI ID (Optional — Link Later)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = qrCaption, onValueChange = { qrCaption = it }, label = { Text("QR Payment Caption") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }

        Button(
            onClick = {
                onSave(ownerName, ownerTitle, ownerDpBase64, upiId, qrBase64, qrCaption, notice, adminWalletEmail, appConfig.tournamentRules)
            },
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MoltenOrange)
        ) {
            Text("Save Settings", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CreateAdminAccountContent(
    isBusy: Boolean,
    onCreateAdminInvite: (String, String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Add a new Admin Gmail account. When that Gmail signs in via Google, it automatically receives Admin access.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Admin Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Admin Gmail Address") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                if (email.contains("@") && fullName.isNotBlank()) {
                    onCreateAdminInvite(email, fullName)
                    email = ""
                    fullName = ""
                }
            },
            enabled = !isBusy && email.contains("@") && fullName.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MoltenOrange)
        ) {
            Text("Create New Admin Account", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ContactUsContent(contactNumber: String, onNotify: (String) -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CarbonSurface),
            border = BorderStroke(1.dp, EmeraldWin.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("OFFICIAL TOURNAMENT SUPPORT", style = MaterialTheme.typography.labelMedium, color = CyberGold)
                Text(contactNumber, style = MaterialTheme.typography.displaySmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$contactNumber"))
                            runCatching { context.startActivity(intent) }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldWin, contentColor = ObsidianBg)
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Call Now", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(contactNumber))
                            onNotify("Contact number copied!")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy")
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoDocumentContent(
    destination: MenuDestination,
    appConfig: AppConfig,
    isAdmin: Boolean,
    isBusy: Boolean,
    onSaveNotice: (String) -> Unit,
    onSaveRules: (String) -> Unit
) {
    var noticeDraft by remember(appConfig.importantNotice) { mutableStateOf(appConfig.importantNotice) }
    val currentRules = appConfig.tournamentRules.ifBlank { DEFAULT_TOURNAMENT_RULES }
    var rulesDraft by remember(appConfig.tournamentRules) { mutableStateOf(currentRules) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (destination) {
            MenuDestination.TOURNAMENT_RULES -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, GoldBanner),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Gavel, contentDescription = null, tint = AzureBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Official Badal Tournament Rules",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = currentRules,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextDark
                        )
                    }
                }
                if (isAdmin) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                        border = BorderStroke(1.dp, MoltenOrange.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Admin: Yahan Apne Tournament Rules Likhein",
                                style = MaterialTheme.typography.titleSmall,
                                color = CyberGold,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedTextField(
                                value = rulesDraft,
                                onValueChange = { if (it.length <= 4000) rulesDraft = it },
                                label = { Text("Tournament Rules (Hindi / Hinglish / English)") },
                                minLines = 6,
                                maxLines = 15,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tournament_rules_editor")
                            )
                            Text(
                                text = "${rulesDraft.length}/4000 characters",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Button(
                                onClick = { onSaveRules(rulesDraft) },
                                enabled = !isBusy && rulesDraft.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("save_tournament_rules_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldBanner, contentColor = TextDark)
                            ) {
                                Text("Tournament Rules Save Karo", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            MenuDestination.IMPORTANT_NOTICE -> {
                Card(colors = CardDefaults.cardColors(containerColor = CarbonSurface), border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.5f))) {
                    Text(
                        text = appConfig.importantNotice,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                if (isAdmin) {
                    OutlinedTextField(
                        value = noticeDraft,
                        onValueChange = { noticeDraft = it },
                        label = { Text("Update Importance Notice") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSaveNotice(noticeDraft) },
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MoltenOrange)
                    ) {
                        Text("Save Notice")
                    }
                }
            }
            MenuDestination.FAQ -> {
                FaqItem("When is Room ID & Password visible?", "Room ID & Password appear in the Ongoing tab ONLY 5 minutes before match start after Admin releases them.")
                FaqItem("How do I add money to Wallet?", "Open Wallet -> Add Money, scan the QR or copy UPI ID, pay, and confirm for instant wallet credit.")
                FaqItem("When can I withdraw?", "Both Players and Admin can withdraw anytime to UPI or Bank Account from the Wallet tab.")
            }
            MenuDestination.ABOUT_US -> {
                Card(colors = CardDefaults.cardColors(containerColor = CarbonSurface), border = BorderStroke(1.dp, CarbonCardBorder)) {
                    Text(
                        text = "BADAL TOURNAMENT is organized by ${appConfig.ownerName} (${appConfig.ownerTitle}). Compete across BR Survival, Per Kill Matches, Clash Squad, and Lone Wolf custom rooms with transparent results and instant wallet payouts.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            MenuDestination.PRIVACY_POLICY -> {
                Card(colors = CardDefaults.cardColors(containerColor = CarbonSurface), border = BorderStroke(1.dp, CarbonCardBorder)) {
                    Text(
                        text = "Your mobile number, Gmail, and payment details are encrypted in transit and stored securely in Firestore with strict owner-only and admin-only access rules. Other players only see your public Free Fire Name, UID, and tournament stats.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            MenuDestination.TERMS -> {
                Card(colors = CardDefaults.cardColors(containerColor = CarbonSurface), border = BorderStroke(1.dp, CarbonCardBorder)) {
                    Text(
                        text = "1. Zero tolerance for hacks, scripts, teaming, or emulator abuse.\n2. Enter accurate FF Name and FF UID before joining a room.\n3. Room ID & Password are for joined players only—sharing credentials leads to disqualification.\n4. Prize payouts are credited directly to your in-app wallet upon result confirmation.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            else -> Unit
        }
    }
}

@Composable
private fun FaqItem(q: String, a: String) {
    Card(colors = CardDefaults.cardColors(containerColor = CarbonSurface), border = BorderStroke(1.dp, CarbonCardBorder)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(q, style = MaterialTheme.typography.titleSmall, color = CyberGold, fontWeight = FontWeight.Bold)
            Text(a, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        }
    }
}
