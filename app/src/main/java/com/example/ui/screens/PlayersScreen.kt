package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LeaderboardEntry
import com.example.ui.components.EmptyArenaCard
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.IceCanvas
import com.example.ui.theme.LightBorder
import com.example.ui.theme.MoltenOrange
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextDarkMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TileSoftGray

@Composable
fun PlayersScreen(
    leaderboard: List<LeaderboardEntry>,
    modifier: Modifier = Modifier
) {
    val ranked = remember(leaderboard) {
        leaderboard.sortedWith(
            compareByDescending<LeaderboardEntry> { it.totalWon }
                .thenByDescending { it.totalKills }
                .thenByDescending { it.matchesPlayed }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(IceCanvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                color = NavyDeep,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TOURNAMENT PLAYERS",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${ranked.size} Registered Fighters",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldCoin
                        )
                    }
                }
            }
        }

        if (ranked.isEmpty()) {
            item {
                EmptyArenaCard(
                    title = "No Registered Players Yet",
                    subtitle = "Players who register and join Badal Tournament appear on the live leaderboard here.",
                    icon = Icons.Filled.Group,
                    lightMode = true
                )
            }
        } else {
            itemsIndexed(ranked, key = { _, item -> item.userId }) { index, player ->
                val rankColor = when (index) {
                    0 -> GoldCoin
                    1 -> MoltenOrange
                    2 -> EmeraldWin
                    else -> AzureBlue
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, if (index < 3) rankColor.copy(alpha = 0.65f) else LightBorder),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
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
                                    .background(if (index < 3) rankColor.copy(alpha = 0.16f) else TileSoftGray),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${index + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = rankColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = player.ffName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextDark,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "UID: ${player.ffUid} • ${player.country}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextDarkMuted
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "₹${player.totalWon} Won",
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldWin,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${player.totalKills} Kills • ${player.matchesPlayed} Matches",
                                style = MaterialTheme.typography.labelSmall,
                                color = AzureBlue,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
