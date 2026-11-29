package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppConfig
import com.example.ui.theme.AmberFlame
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.GoldBanner
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LightBorder
import com.example.ui.theme.MoltenOrange
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextDarkMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.Timestamp
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun decodeBase64ToImageBitmap(base64: String): ImageBitmap? {
    if (base64.isBlank()) return null
    return try {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

fun encodeUriToBase64(context: Context, uri: Uri, maxDim: Int = 480): String {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return ""
        val original = BitmapFactory.decodeStream(inputStream)
        inputStream.close()
        if (original == null) return ""

        val ratio = minOf(
            maxDim.toFloat() / original.width.coerceAtLeast(1),
            maxDim.toFloat() / original.height.coerceAtLeast(1),
            1f
        )
        val targetW = (original.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (original.height * ratio).toInt().coerceAtLeast(1)
        val scaled = if (ratio < 1f) {
            Bitmap.createScaledBitmap(original, targetW, targetH, true)
        } else {
            original
        }
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 72, baos)
        val bytes = baos.toByteArray()
        if (bytes.size > 260_000) {
            baos.reset()
            scaled.compress(Bitmap.CompressFormat.JPEG, 50, baos)
        }
        Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    } catch (_: Exception) {
        ""
    }
}

@Composable
fun rememberPhotoPickerBase64(onPicked: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val encoded = encodeUriToBase64(context, uri)
            if (encoded.isNotBlank()) onPicked(encoded)
        }
    }
    return {
        launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
}

@Composable
fun Base64OrDrawableImage(
    base64: String,
    @DrawableRes fallbackDrawable: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val decoded = remember(base64) { decodeBase64ToImageBitmap(base64) }
    if (decoded != null) {
        Image(
            bitmap = decoded,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        Image(
            painter = painterResource(id = fallbackDrawable),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

@Composable
fun BadalOwnerHeaderBar(
    appConfig: AppConfig,
    walletBalance: Long,
    isAdmin: Boolean,
    hasUnreadNotices: Boolean,
    notificationCount: Int = 0,
    onWalletClick: () -> Unit,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NavyDeep
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(listOf(GoldCoin, MoltenOrange)),
                                shape = CircleShape
                            )
                    ) {
                        Base64OrDrawableImage(
                            base64 = appConfig.ownerDpBase64,
                            fallbackDrawable = R.drawable.img_owner_badal,
                            contentDescription = "Tournament Owner Avatar",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "BADAL TOURNAMENT",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isAdmin) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = GoldCoin.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "ADMIN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldCoin,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${appConfig.ownerName.ifBlank { "BR BADAL 1M" }} • ${appConfig.ownerTitle.ifBlank { "Tournament Owner" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Verified Owner",
                                tint = AmberFlame,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Gold Wallet Coin Pill (matches screenshot)
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onWalletClick)
                        .testTag("header_wallet_pill"),
                    color = Color(0xFF18385E),
                    border = BorderStroke(1.5.dp, GoldCoin),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(GoldCoin),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CurrencyRupee,
                                contentDescription = "Wallet Balance",
                                tint = TextDark,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$walletBalance",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // White circular Notification Bell (matches screenshot)
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(PureWhite)
                        .clickable(onClick = onNotificationClick)
                        .testTag("header_notification_bell"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = "Notifications",
                        tint = AzureBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    if (notificationCount > 0 || hasUnreadNotices) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(1.dp)
                                .size(if (notificationCount > 0) 18.dp else 8.dp)
                                .clip(CircleShape)
                                .background(CrimsonAlert),
                            contentAlignment = Alignment.Center
                        ) {
                            if (notificationCount > 0) {
                                Text(
                                    text = if (notificationCount > 9) "9+" else "$notificationCount",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = androidx.compose.ui.unit.TextUnit(9f, androidx.compose.ui.unit.TextUnitType.Sp),
                                        lineHeight = androidx.compose.ui.unit.TextUnit(10f, androidx.compose.ui.unit.TextUnitType.Sp)
                                    ),
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Yellow Notice Ticker Banner (matches screenshots 2 & 4)
        val tickerText = appConfig.importantNotice.ifBlank {
            "Welcome to BADAL TOURNAMENT • Pay Karo Fir Wallet Me Paisa Aayega 100% Safe and Secure"
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onNotificationClick),
            color = GoldBanner
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = MoltenOrange,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = tickerText,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextDark,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun QrDisplayBox(
    qrBase64: String,
    upiPayload: String,
    modifier: Modifier = Modifier
) {
    val decoded = remember(qrBase64) { decodeBase64ToImageBitmap(qrBase64) }
    Surface(
        modifier = modifier,
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, AzureBlue)
    ) {
        if (decoded != null) {
            Image(
                bitmap = decoded,
                contentDescription = "UPI Payment QR Code",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            val matrixSize = 21
            val seed = upiPayload.hashCode()
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                val cell = size.minDimension / matrixSize
                fun isFinder(r: Int, c: Int): Boolean {
                    val topLeft = r < 7 && c < 7
                    val topRight = r < 7 && c >= matrixSize - 7
                    val bottomLeft = r >= matrixSize - 7 && c < 7
                    return topLeft || topRight || bottomLeft
                }
                fun finderPixel(r: Int, c: Int): Boolean {
                    val lr = if (r >= matrixSize - 7) r - (matrixSize - 7) else r
                    val lc = if (c >= matrixSize - 7) c - (matrixSize - 7) else c
                    return lr == 0 || lr == 6 || lc == 0 || lc == 6 || (lr in 2..4 && lc in 2..4)
                }
                for (r in 0 until matrixSize) {
                    for (c in 0 until matrixSize) {
                        val filled = when {
                            isFinder(r, c) -> finderPixel(r, c)
                            r in 8..12 && c in 8..12 -> (r + c) % 2 == 0
                            else -> {
                                val v = (seed xor (r * 31 + c * 17) xor (r * c * 7))
                                (v and 1) == 0 || (r == 6 && c % 2 == 0) || (c == 6 && r % 2 == 0)
                            }
                        }
                        if (filled) {
                            drawRect(
                                color = NavyDeep,
                                topLeft = Offset(c * cell, r * cell),
                                size = Size(cell * 0.94f, cell * 0.94f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyArenaCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    lightMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = if (lightMode) PureWhite else NavySurface),
        border = BorderStroke(1.dp, if (lightMode) LightBorder else Color(0xFF234B7A)),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = if (lightMode) 2.dp else 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(AzureBlue.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AzureBlue,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = if (lightMode) TextDark else TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = if (lightMode) TextDarkMuted else TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

fun formatTimestamp(ts: Timestamp?): String {
    if (ts == null) return "Just now"
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return sdf.format(Date(ts.toDate().time))
}

@Composable
fun OfflineStatusBanner(
    isNetworkOnline: Boolean,
    isFirebaseAvailable: Boolean,
    isSignedIn: Boolean,
    isSyncError: Boolean,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showBanner = !isNetworkOnline || !isFirebaseAvailable || isSyncError || !isSignedIn
    if (!showBanner) return

    val isHardOffline = !isNetworkOnline || !isFirebaseAvailable || isSyncError
    val bgColor = if (isHardOffline) CrimsonAlert else AzureBlue
    val icon = if (!isNetworkOnline) Icons.Filled.WifiOff else Icons.Filled.CloudOff
    val message = when {
        !isNetworkOnline -> "Offline Mode • Internet band hai — Jab Firebase & network judega to Real Match aayega"
        !isFirebaseAvailable -> "Offline Mode • Firebase abhi connected nahi hai — Jab Firebase judega to Real Match aayega"
        isSyncError -> "Sync Offline • Server se connect ho raha hai — Real Matches jald aayenge"
        else -> "Firebase Connected • Real Matches & Room ID dekhne ke liye Sign In karein"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("offline_status_banner"),
        color = bgColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "Offline Status",
                    tint = PureWhite,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.labelMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (!isHardOffline && !isSignedIn) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onSignInClick,
                    color = GoldBanner,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("banner_sign_in_button")
                ) {
                    Text(
                        text = "Sign In",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextDark,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun NotificationPermissionBanner(
    onAllowClick: () -> Unit,
    onDismissClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("notification_permission_banner"),
        color = NavySurface,
        border = BorderStroke(1.dp, GoldBanner.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.NotificationsActive,
                    contentDescription = "Match and Room ID Notifications",
                    tint = GoldBanner,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Match aur Room ID & Password alerts ke liye Notification allow karein",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismissClick) {
                    Text("Later", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                }
                Surface(
                    onClick = onAllowClick,
                    color = GoldBanner,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("allow_notifications_button")
                ) {
                    Text(
                        text = "Allow",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextDark,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
