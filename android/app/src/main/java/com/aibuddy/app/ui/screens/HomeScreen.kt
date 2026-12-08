package com.aibuddy.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aibuddy.app.data.curriculum.CurriculumRepository
import com.aibuddy.app.data.model.BuddyPose
import com.aibuddy.app.data.model.DailyMission
import com.aibuddy.app.data.model.Lesson
import com.aibuddy.app.ui.AppUiState
import com.aibuddy.app.ui.components.BuddyMascotAvatar
import com.aibuddy.app.ui.components.GamifiedPrimaryButton
import com.aibuddy.app.ui.components.TopStatsBar
import com.aibuddy.app.ui.theme.BuddyPurple
import com.aibuddy.app.ui.theme.BuddyPurpleSoft
import com.aibuddy.app.ui.theme.CardBorder
import com.aibuddy.app.ui.theme.DeepForestGreen
import com.aibuddy.app.ui.theme.LightGreen
import com.aibuddy.app.ui.theme.LightGreenSoft
import com.aibuddy.app.ui.theme.LockedGray
import com.aibuddy.app.ui.theme.LockedSurface
import com.aibuddy.app.ui.theme.PrimaryGreen
import com.aibuddy.app.ui.theme.PureWhite
import com.aibuddy.app.ui.theme.RewardGold
import com.aibuddy.app.ui.theme.RewardGoldSoft
import com.aibuddy.app.ui.theme.TextPrimary
import com.aibuddy.app.ui.theme.TextSecondary
import com.aibuddy.app.ui.theme.WarmCream
import com.aibuddy.app.util.PersianUtils

@Composable
fun HomeScreen(
    state: AppUiState,
    onStartLesson: (Lesson) -> Unit,
    onOpenLearnTab: () -> Unit,
    onOpenAiLabTab: () -> Unit,
    onClaimMission: (DailyMission) -> Unit,
    onClaimChest: (String) -> Unit,
    onRefillHearts: () -> Unit
) {
    var showHeartsDialog by remember { mutableStateOf(false) }

    val profile = state.profile
    val dailyFraction = (profile.dailyXpEarned.toFloat() / profile.dailyXpGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val weeklyFraction = (profile.weeklyXp.toFloat() / profile.weeklyXpGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    val buddyPose = when {
        dailyFraction >= 1f -> BuddyPose.CELEBRATE
        profile.hearts <= 1 -> BuddyPose.ENCOURAGE
        else -> BuddyPose.WAVE
    }
    val buddyGreeting = when {
        dailyFraction >= 1f -> "آفرین ${profile.displayName}! هدف امروزت رو کامل کردی! 🎉"
        profile.hearts <= 1 -> "نگران نباش! یه تمرین کوتاه انجام بده یا جانت رو پر کن 💚"
        else -> "سلام ${profile.displayName}! آماده‌ای امروز یک مهارت تازه AI یاد بگیری؟"
    }

    val activeWorld = CurriculumRepository.getWorld(state.nextRecommendedLesson.worldId)
    val worldPreviewLessons = CurriculumRepository.getAuthoredLessonsForWorld(activeWorld.id).take(5)
    val homeChestId = "home_chest_w${activeWorld.id}"
    val homeChestClaimed = homeChestId in profile.claimedChestIds
    val completedInPreview = worldPreviewLessons.count { it.id in state.completedLessonIds }

    if (showHeartsDialog) {
        AlertDialog(
            onDismissRequest = { showHeartsDialog = false },
            title = { Text("مدیریت جان‌ها ❤️", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "الان ${PersianUtils.toPersianDigits(profile.hearts)} از ${PersianUtils.toPersianDigits(profile.maxHearts)} جان داری. " +
                        "می‌توانی با ۵۰ سکه جان‌هایت را کامل پر کنی."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRefillHearts()
                        showHeartsDialog = false
                    },
                    enabled = profile.coins >= 50 && profile.hearts < profile.maxHearts,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("پر کردن با ۵۰ سکه")
                }
            },
            dismissButton = {
                TextButton(onClick = { showHeartsDialog = false }) {
                    Text("بستن")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            TopStatsBar(
                profile = profile,
                onHeartsClick = { showHeartsDialog = true }
            )
        }

        // Personalized Welcome & Buddy Hero Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.5.dp, PrimaryGreen.copy(alpha = 0.25f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BuddyMascotAvatar(pose = buddyPose, size = 86.dp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = LightGreenSoft,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "سطح ${PersianUtils.toPersianDigits(profile.level)} • ${PersianUtils.levelTitle(profile.level)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepForestGreen,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = buddyGreeting,
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Next lesson preview + Continue CTA
                    Surface(
                        color = WarmCream,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = activeWorld.badgeEmoji, style = MaterialTheme.typography.headlineMedium)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${activeWorld.titleFa} • مرحله ${PersianUtils.toPersianDigits(state.nextRecommendedLesson.stageNumber)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PrimaryGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = state.nextRecommendedLesson.titleFa,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    GamifiedPrimaryButton(
                        text = "ادامه یادگیری (+${PersianUtils.toPersianDigits(state.nextRecommendedLesson.xpReward)} XP)",
                        onClick = { onStartLesson(state.nextRecommendedLesson) }
                    )
                }
            }
        }

        // Daily & Weekly Goals Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "هدف یادگیری امروز",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen
                        )
                        Text(
                            text = "${PersianUtils.toPersianDigits(profile.dailyXpEarned)} / ${PersianUtils.toPersianDigits(profile.dailyXpGoal)} XP",
                            style = MaterialTheme.typography.labelLarge,
                            color = PrimaryGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { dailyFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = PrimaryGreen,
                        trackColor = LightGreen
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "هدف هفتگی",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen
                        )
                        Text(
                            text = "${PersianUtils.toPersianDigits(profile.weeklyXp)} / ${PersianUtils.toPersianDigits(profile.weeklyXpGoal)} XP",
                            style = MaterialTheme.typography.labelLarge,
                            color = BuddyPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { weeklyFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = BuddyPurple,
                        trackColor = BuddyPurpleSoft
                    )
                }
            }
        }

        // Visual Learning Path Quick Map + Chest
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "مسیر فعلی: ${activeWorld.titleFa}",
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepForestGreen
                            )
                            Text(
                                text = "پیشرفت: ${PersianUtils.toPersianDigits(state.completedLessonIds.size)} از ${PersianUtils.toPersianDigits(CurriculumRepository.totalAuthoredCount)} درس آماده",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        TextButton(onClick = onOpenLearnTab) {
                            Text("نقشه کامل", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        worldPreviewLessons.forEachIndexed { index, lesson ->
                            val isDone = lesson.id in state.completedLessonIds
                            val isUnlocked = index == 0 ||
                                worldPreviewLessons.getOrNull(index - 1)?.id in state.completedLessonIds ||
                                lesson.id == state.nextRecommendedLesson.id
                            val bg = when {
                                isDone -> RewardGold
                                isUnlocked -> PrimaryGreen
                                else -> LockedSurface
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable(enabled = isUnlocked || isDone) {
                                    onStartLesson(lesson)
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(bg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when {
                                            isDone -> Icons.Rounded.Star
                                            isUnlocked -> Icons.Rounded.PlayArrow
                                            else -> Icons.Rounded.Lock
                                        },
                                        contentDescription = lesson.titleFa,
                                        tint = if (isDone || isUnlocked) PureWhite else LockedGray
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "درس ${PersianUtils.toPersianDigits(index + 1)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        // Chest reward node
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable(enabled = completedInPreview >= 3 && !homeChestClaimed) {
                                onClaimChest(homeChestId)
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (homeChestClaimed) LightGreen
                                        else if (completedInPreview >= 3) RewardGoldSoft
                                        else LockedSurface
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (homeChestClaimed) Icons.Rounded.CheckCircle else Icons.Rounded.CardGiftcard,
                                    contentDescription = "صندوق پاداش",
                                    tint = if (homeChestClaimed) PrimaryGreen else if (completedInPreview >= 3) RewardGold else LockedGray
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (homeChestClaimed) "باز شد" else "صندوق",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Daily Challenge Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(BuddyPurple, DeepForestGreen)
                        )
                    )
                    .clickable(onClick = onOpenAiLabTab)
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = PureWhite.copy(alpha = 0.18f),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = RewardGold,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "چالش روزانه آزمایشگاه AI",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "یک پرامپت برای برنامه‌ریزی هفته بساز و با بادی ارتقایش بده (+۲۰ سکه)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Daily Missions Section
        item {
            Text(
                text = "مأموریت‌های امروز",
                style = MaterialTheme.typography.titleLarge,
                color = DeepForestGreen
            )
        }

        items(state.dailyMissions.size) { index ->
            val mission = state.dailyMissions[index]
            MissionCard(mission = mission, onClaim = { onClaimMission(mission) })
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun MissionCard(
    mission: DailyMission,
    onClaim: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, if (mission.isCompleted && !mission.isClaimed) RewardGold else CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mission.titleFa,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepForestGreen
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = mission.descriptionFa,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { mission.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (mission.isCompleted) RewardGold else PrimaryGreen,
                    trackColor = LightGreen
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            if (mission.isClaimed) {
                Surface(color = LightGreenSoft, shape = RoundedCornerShape(12.dp)) {
                    Text(
                        text = "دریافت شد",
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            } else if (mission.isCompleted) {
                Button(
                    onClick = onClaim,
                    colors = ButtonDefaults.buttonColors(containerColor = RewardGold, contentColor = DeepForestGreen),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("جایزه +${PersianUtils.toPersianDigits(mission.rewardCoins)}", fontWeight = FontWeight.Bold)
                }
            } else {
                Text(
                    text = "${PersianUtils.toPersianDigits(mission.currentCount)}/${PersianUtils.toPersianDigits(mission.targetCount)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
