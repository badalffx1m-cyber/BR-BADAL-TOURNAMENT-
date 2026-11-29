package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MapConfig
import com.example.data.TournamentMapType
import com.example.data.TournamentMatch
import com.example.ui.components.Base64OrDrawableImage
import com.example.ui.components.rememberPhotoPickerBase64
import com.example.ui.theme.CyberGold
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.GoldBanner
import com.example.ui.theme.MoltenOrange
import com.example.ui.theme.NavyCardBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    mapConfigs: List<MapConfig>,
    matches: List<TournamentMatch>,
    isAdmin: Boolean,
    onMapClick: (TournamentMapType) -> Unit,
    onOpenStatusTab: (Int) -> Unit,
    onSaveMapConfig: (
        mapType: TournamentMapType,
        title: String,
        subtitleText: String,
        entryFee: Long,
        prizePool: Long,
        perKill: Long,
        matchTime: String,
        thumbnailBase64: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val configById = remember(mapConfigs) {
        mapConfigs.associateBy { it.id }
    }
    val activeCountByMap = remember(matches) {
        matches.filter { it.status != "COMPLETED" }
            .groupingBy { it.mapType.uppercase() }
            .eachCount()
    }
    var editingMap by remember { mutableStateOf<Pair<TournamentMapType, MapConfig?>?>(null) }

    // Home: 3 white status pills + 2x2 Map Grid (10 maps). No Winner Prize, Runner-up Prize, or Admin Profit shown here.
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier
            .fillMaxSize()
            .background(NavyDeep),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeStatusPill(
                    label = "Ongoing",
                    tag = "home_tab_ongoing",
                    onClick = { onOpenStatusTab(0) },
                    modifier = Modifier.weight(1f)
                )
                HomeStatusPill(
                    label = "Upcoming",
                    tag = "home_tab_upcoming",
                    onClick = { onOpenStatusTab(1) },
                    modifier = Modifier.weight(1f)
                )
                HomeStatusPill(
                    label = "Completed",
                    tag = "home_tab_completed",
                    onClick = { onOpenStatusTab(2) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item(span = { GridItemSpan(2) }) {
            Text(
                text = "Esports Games",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(TournamentMapType.entries, key = { it.id }) { mapType ->
            val cfg = configById[mapType.id]
            val liveCount = activeCountByMap[mapType.displayTitle.uppercase()] ?: 0
            MapGridCard(
                mapType = mapType,
                config = cfg,
                liveCount = liveCount,
                isAdmin = isAdmin,
                onClick = { onMapClick(mapType) },
                onEditClick = { editingMap = mapType to cfg }
            )
        }
    }

    editingMap?.let { (mapType, existingCfg) ->
        EditMapCardDialog(
            mapType = mapType,
            existingConfig = existingCfg,
            onDismiss = { editingMap = null },
            onSave = { title, subtitle, entryFee, prizePool, perKill, time, thumb ->
                onSaveMapConfig(mapType, title, subtitle, entryFee, prizePool, perKill, time, thumb)
                editingMap = null
            }
        )
    }
}

@Composable
private fun HomeStatusPill(
    label: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        color = PureWhite,
        shape = RoundedCornerShape(10.dp),
        shadowElevation = 2.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = TextDark,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MapGridCard(
    mapType: TournamentMapType,
    config: MapConfig?,
    liveCount: Int,
    isAdmin: Boolean,
    onClick: () -> Unit,
    onEditClick: () -> Unit
) {
    val title = config?.title?.takeIf { it.isNotBlank() } ?: mapType.displayTitle
    val subtitle = config?.subtitleText?.takeIf { it.isNotBlank() } ?: mapType.defaultSubtitle
    val entryFee = config?.entryFee ?: 0L
    val timeText = config?.matchTime?.takeIf { it.isNotBlank() } ?: ""
    val thumbBase64 = config?.thumbnailBase64 ?: ""

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("map_card_${mapType.id}"),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = BorderStroke(1.dp, NavyCardBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            ) {
                Base64OrDrawableImage(
                    base64 = thumbBase64,
                    fallbackDrawable = R.drawable.img_map_badal_arena,
                    contentDescription = "$title BR BADAL Thumbnail",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.12f),
                                    Color.Transparent,
                                    NavyDeep.copy(alpha = 0.88f)
                                )
                            )
                        )
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
                    color = NavyDeep.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(5.dp),
                    border = BorderStroke(0.5.dp, GoldBanner.copy(alpha = 0.8f))
                ) {
                    Text(
                        text = "BR BADAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBanner,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }

                if (isAdmin) {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(NavyDeep.copy(alpha = 0.85f))
                            .testTag("edit_map_${mapType.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit $title",
                            tint = CyberGold,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                // Stylized center-bottom map banner text overlay matching screenshot 3
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldBanner,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    if (entryFee > 0L || timeText.isNotBlank()) {
                        val meta = buildString {
                            if (entryFee > 0L) append("Entry ₹$entryFee")
                            if (entryFee > 0L && timeText.isNotBlank()) append(" • ")
                            if (timeText.isNotBlank()) append(timeText)
                        }
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Bottom dark footer strip: Map name on left + green live dot & count on right (matches screenshot 3)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyElevated)
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mapType.displayTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(EmeraldBright)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$liveCount",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun EditMapCardDialog(
    mapType: TournamentMapType,
    existingConfig: MapConfig?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        subtitleText: String,
        entryFee: Long,
        prizePool: Long,
        perKill: Long,
        matchTime: String,
        thumbnailBase64: String
    ) -> Unit
) {
    var title by remember { mutableStateOf(existingConfig?.title?.ifBlank { mapType.displayTitle } ?: mapType.displayTitle) }
    var subtitleText by remember { mutableStateOf(existingConfig?.subtitleText?.ifBlank { mapType.defaultSubtitle } ?: mapType.defaultSubtitle) }
    var entryFeeStr by remember { mutableStateOf((existingConfig?.entryFee ?: 0L).toString()) }
    var prizePoolStr by remember { mutableStateOf((existingConfig?.prizePool ?: 0L).toString()) }
    var perKillStr by remember { mutableStateOf((existingConfig?.perKill ?: 0L).toString()) }
    var matchTime by remember { mutableStateOf(existingConfig?.matchTime?.ifBlank { "08:00 PM" } ?: "08:00 PM") }
    var thumbnailBase64 by remember { mutableStateOf(existingConfig?.thumbnailBase64 ?: "") }

    val pickPhoto = rememberPhotoPickerBase64 { thumbnailBase64 = it }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit ${mapType.displayTitle}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    Base64OrDrawableImage(
                        base64 = thumbnailBase64,
                        fallbackDrawable = R.drawable.img_map_badal_arena,
                        contentDescription = "Map Thumbnail Preview",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                OutlinedButton(
                    onClick = pickPhoto,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pick Thumbnail from Gallery")
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Card Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitleText,
                    onValueChange = { subtitleText = it },
                    label = { Text("Stylish Text / Tagline") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = entryFeeStr,
                        onValueChange = { entryFeeStr = it.filter(Char::isDigit) },
                        label = { Text("Entry Fee (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = prizePoolStr,
                        onValueChange = { prizePoolStr = it.filter(Char::isDigit) },
                        label = { Text("Prize (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = perKillStr,
                        onValueChange = { perKillStr = it.filter(Char::isDigit) },
                        label = { Text("Per Kill (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = matchTime,
                        onValueChange = { matchTime = it },
                        label = { Text("Time") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title.ifBlank { mapType.displayTitle },
                        subtitleText.ifBlank { mapType.defaultSubtitle },
                        entryFeeStr.toLongOrNull() ?: 0L,
                        prizePoolStr.toLongOrNull() ?: 0L,
                        perKillStr.toLongOrNull() ?: 0L,
                        matchTime.ifBlank { "Check Contests" },
                        thumbnailBase64
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MoltenOrange)
            ) {
                Text("Save Card")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
