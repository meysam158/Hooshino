package com.aibuddy.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aibuddy.app.data.model.LeagueCompetitor
import com.aibuddy.app.data.model.LeagueTier
import com.aibuddy.app.ui.AppUiState
import com.aibuddy.app.ui.theme.CardBorder
import com.aibuddy.app.ui.theme.DeepForestGreen
import com.aibuddy.app.ui.theme.HeartRed
import com.aibuddy.app.ui.theme.HeartRedSoft
import com.aibuddy.app.ui.theme.LightGreenSoft
import com.aibuddy.app.ui.theme.PrimaryGreen
import com.aibuddy.app.ui.theme.PureWhite
import com.aibuddy.app.ui.theme.RewardGold
import com.aibuddy.app.ui.theme.RewardGoldSoft
import com.aibuddy.app.ui.theme.TextPrimary
import com.aibuddy.app.ui.theme.TextSecondary
import com.aibuddy.app.ui.theme.WarmCream
import com.aibuddy.app.util.PersianUtils

@Composable
fun LeagueScreen(state: AppUiState) {
    val currentTier = LeagueTier.entries.firstOrNull { it.id == state.profile.leagueTierId } ?: LeagueTier.BRONZE
    val leaderboard = state.leagueLeaderboard
    val totalCount = leaderboard.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "لیگ‌های رقابتی هفتگی",
                style = MaterialTheme.typography.headlineSmall,
                color = DeepForestGreen
            )
            Text(
                text = "با تکمیل درس‌ها امتیاز هفتگی بگیر و به لیگ الماس صعود کن!",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        // 7 League Tiers Strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LeagueTier.entries, key = { it.id }) { tier ->
                    val isCurrent = tier == currentTier
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isCurrent) tier.accentColor else PureWhite,
                        border = BorderStroke(1.dp, if (isCurrent) tier.accentColor else CardBorder),
                        shadowElevation = if (isCurrent) 4.dp else 1.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = tier.titleFa,
                                tint = if (isCurrent) PureWhite else tier.accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tier.titleFa,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isCurrent) PureWhite else TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Current League Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = currentTier.accentColor)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = currentTier.titleFa,
                                style = MaterialTheme.typography.headlineSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "امتیاز هفتگی شما: ${PersianUtils.formatNumber(state.profile.weeklyXp)} XP",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite.copy(alpha = 0.95f)
                            )
                        }
                        Surface(
                            color = PureWhite.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "جایزه صعود: ${PersianUtils.toPersianDigits(currentTier.rewardCoins)} سکه",
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "بازنشانی هفتگی: پایان هر هفته (جمعه شب) • ۳ نفر برتر صعود می‌کنند و ۲ نفر آخر سقوط می‌کنند.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Transparent Demo Data Notice (Honesty rule: never pretend local demo peers are live competitors)
        item {
            Surface(
                color = RewardGoldSoft,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, RewardGold)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = DeepForestGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "حالت آفلاین: رقبای زیر داده‌های تمرینی آزمایشی هستند تا بدون نیاز به سرور ابری هم رقابت هفتگی را تجربه کنی.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepForestGreen
                    )
                }
            }
        }

        // Leaderboard Rows with Promotion & Demotion Zones
        items(leaderboard, key = { "${it.rank}_${it.nameFa}" }) { peer ->
            if (peer.rank == 1) {
                ZoneHeader("منطقه صعود به لیگ بالاتر ▲", PrimaryGreen)
            } else if (peer.rank == 4) {
                ZoneHeader("منطقه امن", TextSecondary)
            } else if (peer.rank == totalCount - 1) {
                ZoneHeader("منطقه خطر سقوط ▼", HeartRed)
            }

            CompetitorRow(
                competitor = peer,
                inPromotionZone = peer.rank <= 3,
                inDemotionZone = peer.rank >= totalCount - 1
            )
        }
    }
}

@Composable
private fun ZoneHeader(title: String, color: androidx.compose.ui.graphics.Color) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = color,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp, start = 4.dp)
    )
}

@Composable
private fun CompetitorRow(
    competitor: LeagueCompetitor,
    inPromotionZone: Boolean,
    inDemotionZone: Boolean
) {
    val bgColor = when {
        competitor.isCurrentUser -> LightGreenSoft
        inPromotionZone -> PureWhite
        inDemotionZone -> HeartRedSoft.copy(alpha = 0.45f)
        else -> PureWhite
    }
    val borderColor = when {
        competitor.isCurrentUser -> PrimaryGreen
        inPromotionZone -> PrimaryGreen.copy(alpha = 0.4f)
        inDemotionZone -> HeartRed.copy(alpha = 0.4f)
        else -> CardBorder
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(if (competitor.isCurrentUser) 2.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        when (competitor.rank) {
                            1 -> RewardGold
                            2 -> androidx.compose.ui.graphics.Color(0xFFB0BEC5)
                            3 -> androidx.compose.ui.graphics.Color(0xFFCD7F32)
                            else -> WarmCream
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = PersianUtils.toPersianDigits(competitor.rank),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (competitor.rank <= 3) PureWhite else DeepForestGreen,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(competitor.avatarEmoji, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = competitor.nameFa,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                    if (competitor.isCurrentUser) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(color = PrimaryGreen, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "شما",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else if (competitor.isDemoData) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(آزمایشی)",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (inPromotionZone) {
                    Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                } else if (inDemotionZone) {
                    Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = HeartRed, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${PersianUtils.formatNumber(competitor.weeklyXp)} XP",
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
