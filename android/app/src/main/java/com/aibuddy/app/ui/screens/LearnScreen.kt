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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aibuddy.app.data.curriculum.CurriculumRepository
import com.aibuddy.app.data.model.Lesson
import com.aibuddy.app.data.model.StageInfo
import com.aibuddy.app.data.model.WorldInfo
import com.aibuddy.app.ui.AppUiState
import com.aibuddy.app.ui.theme.CardBorder
import com.aibuddy.app.ui.theme.DeepForestGreen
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
fun LearnScreen(
    state: AppUiState,
    onSelectWorld: (Int) -> Unit,
    onUnlockWorldWithCoins: (Int) -> Unit,
    onStartLesson: (Lesson) -> Unit,
    onClaimChest: (String) -> Unit
) {
    val worlds = CurriculumRepository.worlds
    val selectedWorld = CurriculumRepository.getWorld(state.selectedWorldId)
    val stages = CurriculumRepository.getStagesForWorld(selectedWorld.id)
    val isWorldUnlocked = selectedWorld.id in state.profile.unlockedWorldIds
    val authoredInWorld = CurriculumRepository.getAuthoredLessonsForWorld(selectedWorld.id)
    val completedInWorld = authoredInWorld.count { it.id in state.completedLessonIds }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(top = 14.dp, start = 16.dp, end = 16.dp)) {
                Text(
                    text = "نقشه ۱۰ جهان هوش مصنوعی",
                    style = MaterialTheme.typography.headlineSmall,
                    color = DeepForestGreen
                )
                Text(
                    text = "${PersianUtils.toPersianDigits(CurriculumRepository.totalAuthoredCount)} درس فعال و آماده • نقشه کامل ${PersianUtils.toPersianDigits(CurriculumRepository.totalBlueprintCount)} درس",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // World Selector Strip
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(worlds, key = { it.id }) { world ->
                    val unlocked = world.id in state.profile.unlockedWorldIds
                    val selected = world.id == selectedWorld.id
                    WorldChip(
                        world = world,
                        isSelected = selected,
                        isUnlocked = unlocked,
                        onClick = { onSelectWorld(world.id) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Selected World Header Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = selectedWorld.accentColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(selectedWorld.badgeEmoji, style = MaterialTheme.typography.displaySmall)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "جهان ${PersianUtils.toPersianDigits(selectedWorld.id)}: ${selectedWorld.titleFa}",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = selectedWorld.subtitleFa,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite.copy(alpha = 0.9f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = selectedWorld.descriptionFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.95f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = PureWhite.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "پیشرفت: ${PersianUtils.toPersianDigits(completedInWorld)} از ${PersianUtils.toPersianDigits(authoredInWorld.size)} درس آماده",
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        if (!isWorldUnlocked) {
                            Button(
                                onClick = { onUnlockWorldWithCoins(selectedWorld.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RewardGold,
                                    contentColor = DeepForestGreen
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("باز کردن فوری (۸۰ سکه)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Stages & Serpentine Lesson Nodes
        items(stages, key = { it.id }) { stage ->
            StageSection(
                stage = stage,
                worldColor = selectedWorld.accentColor,
                isWorldUnlocked = isWorldUnlocked,
                completedIds = state.completedLessonIds,
                claimedChests = state.profile.claimedChestIds,
                nextRecommendedId = state.nextRecommendedLesson.id,
                onStartLesson = onStartLesson,
                onClaimChest = onClaimChest
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun WorldChip(
    world: WorldInfo,
    isSelected: Boolean,
    isUnlocked: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) world.accentColor else PureWhite,
        border = BorderStroke(
            width = if (isSelected) 0.dp else 1.dp,
            color = if (isSelected) Color.Transparent else CardBorder
        ),
        shadowElevation = if (isSelected) 4.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(world.badgeEmoji)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "جهان ${PersianUtils.toPersianDigits(world.id)}",
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) PureWhite else TextPrimary,
                fontWeight = FontWeight.Bold
            )
            if (!isUnlocked) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "قفل",
                    tint = if (isSelected) PureWhite else LockedGray,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun StageSection(
    stage: StageInfo,
    worldColor: Color,
    isWorldUnlocked: Boolean,
    completedIds: Set<String>,
    claimedChests: List<String>,
    nextRecommendedId: String,
    onStartLesson: (Lesson) -> Unit,
    onClaimChest: (String) -> Unit
) {
    val authoredInStage = stage.lessons.filter { it.isAuthored }
    val allAuthoredCompleted = authoredInStage.isNotEmpty() && authoredInStage.all { it.id in completedIds }
    val chestId = "chest_${stage.id}"
    val chestClaimed = chestId in claimedChests

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مرحله ${PersianUtils.toPersianDigits(stage.stageNumber)}: ${stage.titleFa}",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = stage.descriptionFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                if (authoredInStage.isEmpty()) {
                    Surface(color = LockedSurface, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = "به‌زودی",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Zig-zag winding path nodes
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                stage.lessons.forEachIndexed { idx, lesson ->
                    val offsetX = when (idx % 4) {
                        0 -> 0.dp
                        1 -> 44.dp
                        2 -> 0.dp
                        else -> (-44).dp
                    }
                    val isDone = lesson.id in completedIds
                    val prevLesson = stage.lessons.getOrNull(idx - 1)
                    val unlocked = isWorldUnlocked && lesson.isAuthored && (
                        stage.stageNumber == 1 && idx == 0 ||
                            isDone ||
                            lesson.id == nextRecommendedId ||
                            (prevLesson == null || prevLesson.id in completedIds) ||
                            idx == 0 // First lesson of unlocked stage stays accessible
                        )

                    val nodeBg = when {
                        !lesson.isAuthored -> LockedSurface
                        isDone -> RewardGold
                        unlocked -> worldColor
                        else -> LockedSurface
                    }

                    Row(
                        modifier = Modifier
                            .offset(x = offsetX)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(enabled = lesson.isAuthored && unlocked) {
                                onStartLesson(lesson)
                            }
                            .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .shadow(if (unlocked || isDone) 6.dp else 0.dp, CircleShape)
                                .clip(CircleShape)
                                .background(nodeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when {
                                    !lesson.isAuthored -> Icons.Rounded.Schedule
                                    isDone -> Icons.Rounded.Check
                                    lesson.isStageExam -> Icons.Rounded.EmojiEvents
                                    unlocked -> Icons.Rounded.PlayArrow
                                    else -> Icons.Rounded.Lock
                                },
                                contentDescription = lesson.titleFa,
                                tint = if (lesson.isAuthored && (unlocked || isDone)) PureWhite else LockedGray,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.width(175.dp)) {
                            Text(
                                text = lesson.titleFa,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (lesson.isAuthored) TextPrimary else TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (lesson.isAuthored) {
                                    "${lesson.difficulty.persianLabel} • +${PersianUtils.toPersianDigits(lesson.xpReward)} XP"
                                } else {
                                    "در بسته آموزشی بعدی"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                // Stage Reward Chest
                if (authoredInStage.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = allAuthoredCompleted && !chestClaimed) {
                                onClaimChest(chestId)
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            chestClaimed -> LightGreenSoft
                            allAuthoredCompleted -> RewardGoldSoft
                            else -> WarmCream
                        },
                        border = BorderStroke(
                            1.dp,
                            if (allAuthoredCompleted && !chestClaimed) RewardGold else CardBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (chestClaimed) Icons.Rounded.AutoAwesome else Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = if (chestClaimed) PrimaryGreen else RewardGold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    chestClaimed -> "صندوق پاداش مرحله باز شد!"
                                    allAuthoredCompleted -> "تبریک! بزن و صندوق گنج (+۳۵ سکه) را باز کن!"
                                    else -> "با تکمیل تمام دروس این مرحله صندوق گنج باز می‌شود"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = DeepForestGreen,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
