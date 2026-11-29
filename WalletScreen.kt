package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppConfig
import com.example.data.PaymentRecord
import com.example.data.UserProfile
import com.example.ui.components.EmptyArenaCard
import com.example.ui.components.QrDisplayBox
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.CarbonCardBorder
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GoldBanner
import com.example.ui.theme.IceCanvas
import com.example.ui.theme.LightBorder
import com.example.ui.theme.MoltenOrange
import com.example.ui.theme.NavyCardBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextDarkMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun WalletScreen(
    walletBalance: Long,
    isAdmin: Boolean,
    appConfig: AppConfig,
    payments: List<PaymentRecord>,
    allUsers: List<UserProfile> = emptyList(),
    isBusy: Boolean,
    autoOpenQr: Boolean = false,
    returnMapId: String? = null,
    onConsumeAutoOpenQr: () -> Unit = {},
    onProceedToJoinMap: (String?) -> Unit = {},
    onAddMoney: (Long, String, () -> Unit) -> Unit,
    onWithdraw: (Long, String, String) -> Unit,
    onPayToAdmin: (Long, String) -> Unit,
    onSendToPlayerGmail: (String, Long, String, () -> Unit) -> Unit = { _, _, _, _ -> },
    onNotify: (String) -> Unit,
    isSignedIn: Boolean = false,
    isFirebaseAvailable: Boolean = false,
    onRequireSignIn: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showAddMoney by remember { mutableStateOf(false) }
    var showWithdraw by remember { mutableStateOf(false) }
    var showPayToAdmin by remember { mutableStateOf(false) }
    var showSendToPlayer by remember { mutableStateOf(false) }
    var lastAddedSuccessAmount by remember { mutableStateOf<Long?>(null) }
    var lastSentSuccessInfo by remember { mutableStateOf<Pair<Long, String>?>(null) }

    LaunchedEffect(autoOpenQr) {
        if (autoOpenQr) {
            showAddMoney = true
            onConsumeAutoOpenQr()
        }
    }

    val sortedPayments = remember(payments) {
        payments.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(IceCanvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, NavyCardBorder),
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(NavyDeep, NavySurface)
                            )
                        )
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val adminEmail = appConfig.adminWalletEmail.ifBlank { "badalffx1m@gmail.com" }
                            Text(
                                text = if (isAdmin) "ADMIN WALLET • $adminEmail" else "MY TOURNAMENT WALLET",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "₹$walletBalance",
                                style = MaterialTheme.typography.displaySmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (isAdmin) {
                                Text(
                                    text = "Saare join fees isi Gmail Wallet me save rahenge — baad me kabhi bhi withdraw karein.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Surface(
                            color = EmeraldWin.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, EmeraldWin)
                        ) {
                            Text(
                                text = "INSTANT PAYOUT",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldWin,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    val requireAuthOrRun: (() -> Unit) -> Unit = { action ->
                        when {
                            !isFirebaseAvailable -> onNotify("Offline Mode: Firebase connected nahi hai.")
                            !isSignedIn -> onRequireSignIn()
                            else -> action()
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { requireAuthOrRun { showAddMoney = true } },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wallet_add_money_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldWin, contentColor = PureWhite),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Money", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { requireAuthOrRun { showWithdraw = true } },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wallet_withdraw_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldBanner, contentColor = TextDark),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.AccountBalance, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Withdraw", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (isAdmin) {
                        OutlinedButton(
                            onClick = { requireAuthOrRun { showSendToPlayer = true } },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("wallet_send_player_gmail_button"),
                            border = BorderStroke(1.dp, GoldBanner),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = GoldBanner, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Send Money to Player (Gmail Wallet)", color = GoldBanner, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { requireAuthOrRun { showPayToAdmin = true } },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("wallet_pay_admin_button"),
                            border = BorderStroke(1.dp, GoldBanner),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = GoldBanner, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pay to Admin Wallet", color = GoldBanner, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "WALLET HISTORY",
                style = MaterialTheme.typography.titleMedium,
                color = NavyDeep,
                fontWeight = FontWeight.Bold
            )
        }

        if (sortedPayments.isEmpty()) {
            item {
                EmptyArenaCard(
                    title = "No Transactions Yet",
                    subtitle = "Add Money, Join Matches, or Withdraw anytime. All wallet transfers appear here.",
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    lightMode = true
                )
            }
        } else {
            items(sortedPayments, key = { it.id }) { payment ->
                PaymentHistoryRow(payment = payment, isAdmin = isAdmin)
            }
        }
    }

    if (showAddMoney) {
        AddMoneyQrDialog(
            appConfig = appConfig,
            isBusy = isBusy,
            onDismiss = { showAddMoney = false },
            onConfirmCredit = { amount, ref ->
                onAddMoney(amount, ref) {
                    showAddMoney = false
                    lastAddedSuccessAmount = amount
                }
            },
            onNotify = onNotify
        )
    }

    lastAddedSuccessAmount?.let { addedAmt ->
        AlertDialog(
            onDismissRequest = { lastAddedSuccessAmount = null },
            icon = {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Successfully",
                    tint = EmeraldWin,
                    modifier = Modifier.size(44.dp)
                )
            },
            title = {
                Text(
                    text = "Successfully!",
                    color = EmeraldWin,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "₹$addedAmt aapke Wallet me successfully add ho gaye!",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Ab aap koi bhi Map ya Room FF ID daal kar join kar sakte ho. Entry Fee seedha Admin Wallet me jayegi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        lastAddedSuccessAmount = null
                        onProceedToJoinMap(returnMapId)
                    },
                    modifier = Modifier.testTag("wallet_success_join_map_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldWin, contentColor = PureWhite)
                ) {
                    Text(if (returnMapId != null) "Join Map Now" else "Go to Maps", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { lastAddedSuccessAmount = null }) {
                    Text("OK")
                }
            }
        )
    }

    if (showWithdraw) {
        WithdrawDialog(
            walletBalance = walletBalance,
            isBusy = isBusy,
            onDismiss = { showWithdraw = false },
            onConfirmWithdraw = { amount, method, details ->
                onWithdraw(amount, method, details)
                showWithdraw = false
            }
        )
    }

    if (showPayToAdmin) {
        PayToAdminDialog(
            walletBalance = walletBalance,
            isBusy = isBusy,
            onDismiss = { showPayToAdmin = false },
            onConfirmPay = { amount, note ->
                onPayToAdmin(amount, note)
                showPayToAdmin = false
            }
        )
    }
    if (showSendToPlayer) {
        SendToPlayerGmailDialog(
            adminWalletBalance = walletBalance,
            allUsers = allUsers,
            isBusy = isBusy,
            onDismiss = { showSendToPlayer = false },
            onConfirmSend = { email, amt, note ->
                onSendToPlayerGmail(email, amt, note) {
                    showSendToPlayer = false
                    lastSentSuccessInfo = amt to email
                }
            }
        )
    }

    lastSentSuccessInfo?.let { (sentAmt, sentEmail) ->
        AlertDialog(
            onDismissRequest = { lastSentSuccessInfo = null },
            icon = {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Sent Successfully",
                    tint = EmeraldWin,
                    modifier = Modifier.size(44.dp)
                )
            },
            title = { Text("Successfully Sent!", color = EmeraldWin, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "₹$sentAmt successfully $sentEmail ke Gmail Wallet me bhej diye gaye! Player jab chahe withdraw kar sakta hai.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    onClick = { lastSentSuccessInfo = null },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldWin, contentColor = PureWhite)
                ) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun PaymentHistoryRow(payment: PaymentRecord, isAdmin: Boolean) {
    val isCredit = when (payment.type) {
        "ADD_MONEY" -> true
        "PLAYER_PRIZE" -> !isAdmin
        "JOIN_ENTRY", "PAY_TO_ADMIN" -> isAdmin
        else -> false
    }
    val amountColor = if (isCredit) EmeraldWin else CrimsonAlert
    val sign = if (isCredit) "+" else "-"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, LightBorder),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(amountColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isCredit) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                        contentDescription = null,
                        tint = amountColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = payment.note.ifBlank { payment.type.replace("_", " ") },
                        style = MaterialTheme.typography.titleSmall,
                        color = TextDark,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${payment.method} • ${formatTimestamp(payment.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextDarkMuted
                    )
                    if (payment.upiOrBankDetails.isNotBlank()) {
                        Text(
                            text = payment.upiOrBankDetails,
                            style = MaterialTheme.typography.labelSmall,
                            color = AzureBlue
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$sign₹${payment.amount}",
                    style = MaterialTheme.typography.titleMedium,
                    color = amountColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = payment.status,
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldWin,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AddMoneyQrDialog(
    appConfig: AppConfig,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirmCredit: (Long, String) -> Unit,
    onNotify: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var amountStr by remember { mutableStateOf("100") }
    var upiRef by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val securityNotice = stringResource(R.string.add_money_security_note)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.QrCode2, contentDescription = null, tint = CyberGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Money via QR")
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QrDisplayBox(
                    qrBase64 = appConfig.qrBase64,
                    upiPayload = "upi://pay?pa=${appConfig.upiId}&pn=${appConfig.ownerName}&am=$amountStr",
                    modifier = Modifier.size(180.dp)
                )

                Surface(
                    color = CarbonElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CarbonCardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("UPI ID", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(appConfig.upiId, style = MaterialTheme.typography.titleSmall, color = CyberGold)
                        }
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(appConfig.upiId))
                            onNotify("UPI ID copied!")
                        }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy UPI ID", tint = CyberGold)
                        }
                    }
                }

                Surface(
                    color = EmeraldWin.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldWin.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = securityNotice,
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldWin,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("50", "100", "200", "500").forEach { preset ->
                        FilterChip(
                            selected = amountStr == preset,
                            onClick = { amountStr = preset },
                            label = { Text("₹$preset") }
                        )
                    }
                }

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it.filter(Char::isDigit) },
                    label = { Text("Amount (₹) — Kitna bhi daalein") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("wallet_add_amount_input")
                )
                OutlinedTextField(
                    value = upiRef,
                    onValueChange = { upiRef = it },
                    label = { Text("UTR / UPI Ref No. (Optional)") },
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
                    val amt = amountStr.toLongOrNull() ?: 0L
                    if (amt < 1L || amt > 500000L) {
                        error = "Enter amount between ₹1 and ₹5,00,000."
                    } else {
                        onConfirmCredit(amt, upiRef.ifBlank { "UPI QR (${appConfig.upiId})" })
                    }
                },
                enabled = !isBusy,
                modifier = Modifier.testTag("wallet_confirm_add_money_button"),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldWin, contentColor = ObsidianBg)
            ) {
                Text("Pay & Instant Credit", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun WithdrawDialog(
    walletBalance: Long,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirmWithdraw: (Long, String, String) -> Unit
) {
    var method by remember { mutableStateOf("UPI") }
    var details by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Instant Withdraw") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Available Balance: ₹$walletBalance (Withdraw anytime to Bank / UPI)", style = MaterialTheme.typography.bodyMedium, color = CyberGold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("UPI", "BANK").forEach { m ->
                        FilterChip(
                            selected = method == m,
                            onClick = { method = m },
                            label = { Text(m) }
                        )
                    }
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text(if (method == "UPI") "Your UPI ID (e.g. name@upi)" else "Account Number & IFSC") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it.filter(Char::isDigit) },
                    label = { Text("Withdraw Amount (₹)") },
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
                    val amt = amountStr.toLongOrNull() ?: 0L
                    when {
                        details.isBlank() -> error = "Enter valid $method details."
                        amt < 1L -> error = "Enter valid amount."
                        amt > walletBalance -> error = "Insufficient balance (₹$walletBalance)."
                        else -> onConfirmWithdraw(amt, method, details)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = MoltenOrange)
            ) {
                Text("Withdraw Now")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun PayToAdminDialog(
    walletBalance: Long,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirmPay: (Long, String) -> Unit
) {
    var amountStr by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pay to Admin Wallet") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Wallet-to-Wallet Instant Transfer (Balance: ₹$walletBalance)", style = MaterialTheme.typography.bodyMedium, color = CyberGold)
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it.filter(Char::isDigit) },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Optional)") },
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
                    val amt = amountStr.toLongOrNull() ?: 0L
                    when {
                        amt < 1L -> error = "Enter valid amount."
                        amt > walletBalance -> error = "Insufficient balance (₹$walletBalance)."
                        else -> onConfirmPay(amt, note)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = MoltenOrange)
            ) {
                Text("Pay Admin")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun SendToPlayerGmailDialog(
    adminWalletBalance: Long,
    allUsers: List<UserProfile>,
    initialEmail: String = "",
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirmSend: (String, Long, String) -> Unit
) {
    var targetEmail by remember(initialEmail) { mutableStateOf(initialEmail) }
    var amountStr by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val players = remember(allUsers) {
        allUsers.filter { it.email.isNotBlank() && it.role != "admin" }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Send Money to Player (Gmail Wallet)") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Admin Wallet: ₹$adminWalletBalance • Player ke Gmail Wallet me turant paise jayenge aur wo kabhi bhi withdraw kar sakta hai.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberGold
                )

                if (players.isNotEmpty() && initialEmail.isBlank()) {
                    Text("Quick Select Registered Player:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        players.take(15).forEach { player ->
                            FilterChip(
                                selected = targetEmail.equals(player.email, ignoreCase = true),
                                onClick = {
                                    targetEmail = player.email
                                    error = null
                                },
                                label = { Text("${player.ffName.ifBlank { player.fullName }} (${player.email})") }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = targetEmail,
                    onValueChange = { targetEmail = it; error = null },
                    label = { Text("Player Gmail Address") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("send_player_gmail_input")
                )
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it.filter(Char::isDigit); error = null },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("send_player_amount_input")
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Optional)") },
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
                    val amt = amountStr.toLongOrNull() ?: 0L
                    when {
                        !targetEmail.contains("@") -> error = "Enter valid player Gmail address."
                        amt < 1L -> error = "Enter valid amount."
                        amt > adminWalletBalance -> error = "Insufficient Admin Wallet balance (₹$adminWalletBalance)."
                        else -> onConfirmSend(targetEmail.trim(), amt, note)
                    }
                },
                enabled = !isBusy,
                modifier = Modifier.testTag("confirm_send_player_gmail_button"),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldWin, contentColor = PureWhite)
            ) {
                Text("Send to Gmail Wallet", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
