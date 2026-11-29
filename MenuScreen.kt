package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Announcement
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppConfig
import com.example.data.UserProfile
import com.example.ui.components.Base64OrDrawableImage
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.GoldBanner
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.IceCanvas
import com.example.ui.theme.LightBorder
import com.example.ui.theme.NavyCardBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyIconBlue
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextDarkMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class MenuDestination(val title: String) {
    TOP_PLAYERS("Top Players"),
    HISTORY("History"),
    PLAYERS("Players"),
    PENDING_RESULTS("Pending Results"),
    TOURNAMENT_LINK("Tournament Link"),
    MY_PROFILE("My Profile"),
    MY_WALLET("My Wallet"),
    MY_STATISTICS("My Statistics"),
    MY_MATCHES("My Matches"),
    NOTIFICATIONS("Notifications"),
    MEMBERS_SMS("Members SMS"),
    CONTACT_US("Contact Us"),
    TOURNAMENT_RULES("Tournament Rules"),
    IMPORTANT_NOTICE("Importance Notice"),
    FAQ("FAQ"),
    ABOUT_US("About Us"),
    PRIVACY_POLICY("Privacy Policy"),
    TERMS("Terms"),
    // Admin only
    QR_SETUP("QR Set-up"),
    NAME_SETUP("Name Set-up"),
    ALL_JOINED_MEMBERS("All joined members"),
    CREATE_NEW_ACCOUNT("Create New Account"),
    PAYMENT_SETTINGS_UPI("Payment Settings UPI ID")
}

private data class MenuItemUi(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color = SkyIconBlue,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
fun MenuScreen(
    isAdmin: Boolean,
    isBusy: Boolean,
    isSignedIn: Boolean,
    isFirebaseAvailable: Boolean,
    userProfile: UserProfile?,
    appConfig: AppConfig,
    onSelectDestination: (MenuDestination) -> Unit,
    onQuickSavePaymentSettings: (String, String) -> Unit,
    onSignInClick: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var adminEmailDraft by remember(appConfig.adminWalletEmail) {
        mutableStateOf(appConfig.adminWalletEmail.ifBlank { "badalffx1m@gmail.com" })
    }
    var upiDraft by remember(appConfig.upiId) { mutableStateOf(appConfig.upiId) }

    val adminItems = if (isAdmin) {
        listOf(
            MenuItemUi("QR Set-up", "Upload or update payment QR", Icons.Filled.QrCode2, SkyIconBlue, "menu_qr_setup") {
                onSelectDestination(MenuDestination.QR_SETUP)
            },
            MenuItemUi("Name Set-up", "Edit Owner DP & BR BADAL 1M", Icons.Filled.Badge, SkyIconBlue, "menu_name_setup") {
                onSelectDestination(MenuDestination.NAME_SETUP)
            },
            MenuItemUi("All joined members", "Name, Number, Gmail, Country, FF Name, Time", Icons.Filled.Groups, SkyIconBlue, "menu_all_members") {
                onSelectDestination(MenuDestination.ALL_JOINED_MEMBERS)
            },
            MenuItemUi("Create New Account", "Invite new Admin Gmail account", Icons.Filled.PersonAdd, SkyIconBlue, "menu_create_account") {
                onSelectDestination(MenuDestination.CREATE_NEW_ACCOUNT)
            },
            MenuItemUi("Payment Settings UPI ID", "Configure official UPI ID & notice", Icons.Filled.Settings, SkyIconBlue, "menu_upi_settings") {
                onSelectDestination(MenuDestination.PAYMENT_SETTINGS_UPI)
            }
        )
    } else emptyList()

    val coreItems = listOf(
        MenuItemUi("My Profile", "Edit Mobile, Country, FF Name & UID", Icons.Filled.Person, SkyIconBlue, "menu_my_profile") {
            onSelectDestination(MenuDestination.MY_PROFILE)
        },
        MenuItemUi("My Wallet", "Balance, Add Money & Withdraw", Icons.Filled.AccountBalanceWallet, SkyIconBlue, "menu_my_wallet") {
            onSelectDestination(MenuDestination.MY_WALLET)
        },
        MenuItemUi("My Statistics", "Kills, Matches & Total Won", Icons.Filled.Analytics, SkyIconBlue, "menu_my_stats") {
            onSelectDestination(MenuDestination.MY_STATISTICS)
        },
        MenuItemUi("Top Players", "Highest winners & kill leaders", Icons.Filled.EmojiEvents, SkyIconBlue, "menu_top_players") {
            onSelectDestination(MenuDestination.TOP_PLAYERS)
        },
        MenuItemUi("Notifications", "All match alerts & broadcasts", Icons.Filled.Notifications, SkyIconBlue, "menu_notifications") {
            onSelectDestination(MenuDestination.NOTIFICATIONS)
        },
        MenuItemUi(
            title = "Tournament Rules",
            subtitle = if (isAdmin) "Apne Tournament Rules likhein & save karein" else "Official Badal Tournament rules padhein",
            icon = Icons.Filled.Gavel,
            tint = SkyIconBlue,
            tag = "menu_tournament_rules"
        ) {
            onSelectDestination(MenuDestination.TOURNAMENT_RULES)
        },
        MenuItemUi("Contact Us", "Support: ${appConfig.contactNumber.ifBlank { "8208713691" }}", Icons.Filled.Call, SkyIconBlue, "menu_contact_us") {
            onSelectDestination(MenuDestination.CONTACT_US)
        },
        MenuItemUi("Importance Notice", "Top yellow ticker banner notice", Icons.AutoMirrored.Filled.Announcement, SkyIconBlue, "menu_important_notice") {
            onSelectDestination(MenuDestination.IMPORTANT_NOTICE)
        },
        MenuItemUi("FAQ", "Frequently asked questions", Icons.AutoMirrored.Filled.Help, SkyIconBlue, "menu_faq") {
            onSelectDestination(MenuDestination.FAQ)
        },
        MenuItemUi("History", "Wallet & transaction history", Icons.Filled.History, SkyIconBlue, "menu_history") {
            onSelectDestination(MenuDestination.HISTORY)
        },
        MenuItemUi("Players", "All registered players", Icons.Filled.Group, SkyIconBlue, "menu_players") {
            onSelectDestination(MenuDestination.PLAYERS)
        },
        MenuItemUi("Pending Results", if (isAdmin) "Release Room ID & settle results" else "Upcoming & awaiting results", Icons.Filled.PendingActions, SkyIconBlue, "menu_pending_results") {
            onSelectDestination(MenuDestination.PENDING_RESULTS)
        },
        MenuItemUi("Tournament Link", "Copy official Badal Tournament link", Icons.Filled.Link, SkyIconBlue, "menu_tournament_link") {
            onSelectDestination(MenuDestination.TOURNAMENT_LINK)
        },
        MenuItemUi("My Matches", "Your joined rooms & results", Icons.Filled.SportsEsports, SkyIconBlue, "menu_my_matches") {
            onSelectDestination(MenuDestination.MY_MATCHES)
        },
        MenuItemUi("Members SMS", if (isAdmin) "Send SMS / broadcast to all members" else "Official member broadcasts", Icons.Filled.Sms, SkyIconBlue, "menu_members_sms") {
            onSelectDestination(MenuDestination.MEMBERS_SMS)
        },
        MenuItemUi("About Us", "About Badal Tournament & BR BADAL 1M", Icons.Filled.Info, SkyIconBlue, "menu_about_us") {
            onSelectDestination(MenuDestination.ABOUT_US)
        },
        MenuItemUi("Privacy Policy", "How your tournament data is protected", Icons.Filled.PrivacyTip, SkyIconBlue, "menu_privacy") {
            onSelectDestination(MenuDestination.PRIVACY_POLICY)
        },
        MenuItemUi("Terms", "Fair play & tournament terms", Icons.Filled.Description, SkyIconBlue, "menu_terms") {
            onSelectDestination(MenuDestination.TERMS)
        }
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(IceCanvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Centered Profile Header + 3-Column White Stats Card (matches Screenshot 1)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .border(3.dp, NavyDeep, CircleShape)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(AzureBlue),
                    contentAlignment = Alignment.Center
                ) {
                    if (isAdmin) {
                        Base64OrDrawableImage(
                            base64 = appConfig.ownerDpBase64,
                            fallbackDrawable = R.drawable.img_owner_badal,
                            contentDescription = "Admin Profile Photo",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Player Avatar",
                            tint = PureWhite,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = when {
                        isAdmin -> appConfig.ownerName.ifBlank { "BR BADAL 1M" }
                        userProfile != null -> userProfile.ffName.ifBlank { userProfile.fullName }
                        !isFirebaseAvailable -> "Offline Mode"
                        isSignedIn -> "Registered Player"
                        else -> "Guest Player"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = AzureBlue,
                    fontWeight = FontWeight.Bold
                )
                if (!userProfile?.ffUid.isNullOrBlank()) {
                    Text(
                        text = if (isAdmin) "Tournament Owner (Admin)" else "FF UID: ${userProfile?.ffUid}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextDarkMuted
                    )
                } else if (!isSignedIn) {
                    Text(
                        text = if (isFirebaseAvailable) "Sign in with Gmail for Real Matches & Wallet" else "Firebase connected hone par Real Matches aayenge",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextDarkMuted
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, LightBorder),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MenuStatColumn(
                            value = "${userProfile?.matchesPlayed ?: 0L}",
                            label = "Matches Played",
                            modifier = Modifier.weight(1f)
                        )
                        VerticalStatDivider()
                        MenuStatColumn(
                            value = "${userProfile?.totalKills ?: 0L}",
                            label = "Total Kills",
                            modifier = Modifier.weight(1f)
                        )
                        VerticalStatDivider()
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(GoldCoin),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CurrencyRupee,
                                        contentDescription = null,
                                        tint = TextDark,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "${if (isAdmin) appConfig.adminWalletBalance else (userProfile?.totalWon ?: 0L)}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = AzureBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isAdmin) "Admin Wallet" else "Total Earning",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextDarkMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        items(coreItems, key = { it.tag }) { item ->
            MenuRowCard(item)
        }

        if (adminItems.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = NavyDeep)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ADMIN CONTROLS",
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyDeep,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            items(adminItems, key = { it.tag }) { item ->
                MenuRowCard(item)
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            if (isSignedIn) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onLogout)
                        .testTag("menu_logout"),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonAlert)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Logout",
                                style = MaterialTheme.typography.titleMedium,
                                color = CrimsonAlert,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CrimsonAlert)
                    }
                }
            } else if (isFirebaseAvailable) {
                Button(
                    onClick = onSignInClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("menu_sign_in"),
                    colors = ButtonDefaults.buttonColors(containerColor = AzureBlue, contentColor = PureWhite),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Sign In with Gmail", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Inline Dark Navy Admin Quick Cards (matches Screenshot 4)
        if (isAdmin) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    border = BorderStroke(1.dp, NavyCardBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Admin — Payment Settings",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Admin Wallet Gmail (Paise Receive Gmail) *",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldBanner
                        )
                        OutlinedTextField(
                            value = adminEmailDraft,
                            onValueChange = { adminEmailDraft = it },
                            placeholder = { Text("badalffx1m@gmail.com") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = NavyElevated,
                                unfocusedContainerColor = NavyElevated,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("quick_admin_gmail_input")
                        )
                        Text(
                            text = "Admin PhonePe UPI ID (Optional — Baad me link karein)",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        OutlinedTextField(
                            value = upiDraft,
                            onValueChange = { upiDraft = it },
                            placeholder = { Text("jaise: badal@okhdfcbank") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = NavyElevated,
                                unfocusedContainerColor = NavyElevated,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Koi bhi player join karega to paise is Gmail ke Admin Wallet me aayenge. Mobile/UPI link hone ke baad kabhi bhi withdraw kar sakte ho.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Button(
                            onClick = { onQuickSavePaymentSettings(adminEmailDraft, upiDraft) },
                            enabled = !isBusy && adminEmailDraft.contains("@"),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("quick_save_upi_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldBanner,
                                contentColor = TextDark
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Gmail & Payment Settings Save Karo", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    border = BorderStroke(1.dp, NavyCardBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Sms, contentDescription = null, tint = GoldBanner)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Members SMS",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Upar \"Members SMS\" dabao — saare members ko broadcast aur SMS message yahi se bhej sakte hain.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Button(
                            onClick = { onSelectDestination(MenuDestination.MEMBERS_SMS) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("quick_open_members_sms"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldBanner,
                                contentColor = TextDark
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Members SMS Kholo →", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun MenuStatColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = AzureBlue,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextDarkMuted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun VerticalStatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(34.dp)
            .background(LightBorder)
    )
}

@Composable
private fun MenuRowCard(item: MenuItemUi) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = item.onClick)
            .testTag(item.tag),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, LightBorder),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.tint,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextDark,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextDarkMuted
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextDarkMuted
            )
        }
    }
}
