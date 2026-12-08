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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aibuddy.app.data.curriculum.CurriculumRepository
import com.aibuddy.app.data.model.AvatarOption
import com.aibuddy.app.data.model.DailyDurationOption
import com.aibuddy.app.ui.AppUiState
import com.aibuddy.app.ui.theme.BuddyPurple
import com.aibuddy.app.ui.theme.CardBorder
import com.aibuddy.app.ui.theme.DeepForestGreen
import com.aibuddy.app.ui.theme.HeartRed
import com.aibuddy.app.ui.theme.LightGreen
import com.aibuddy.app.ui.theme.LightGreenSoft
import com.aibuddy.app.ui.theme.LockedSurface
import com.aibuddy.app.ui.theme.PrimaryGreen
import com.aibuddy.app.ui.theme.PureWhite
import com.aibuddy.app.ui.theme.RewardGold
import com.aibuddy.app.ui.theme.RewardGoldSoft
import com.aibuddy.app.ui.theme.StreakOrange
import com.aibuddy.app.ui.theme.TextPrimary
import com.aibuddy.app.ui.theme.TextSecondary
import com.aibuddy.app.ui.theme.WarmCream
import com.aibuddy.app.util.PersianUtils
import java.time.LocalDate

@Composable
fun ProfileScreen(
    state: AppUiState,
    onUpdateIdentity: (String, String) -> Unit,
    onUpdateGoal: (Int, Int) -> Unit,
    onUpdateNotifications: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onResetProgress: () -> Unit
) {
    val profile = state.profile
    var showEditDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var editName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var editAvatarId by remember(profile.avatarId) { mutableStateOf(profile.avatarId) }

    val currentAvatar = AvatarOption.entries.firstOrNull { it.id == profile.avatarId } ?: AvatarOption.BUDDY_GREEN
    val completedWorldsCount = CurriculumRepository.worlds.count { world ->
        val authored = CurriculumRepository.getAuthoredLessonsForWorld(world.id)
        authored.isNotEmpty() && authored.all { it.id in state.completedLessonIds }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("ویرایش پروفایل و آواتار", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("نام کاربری") },
                        singleLine = true
                    )
                    Text("انتخاب آواتار:", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AvatarOption.entries) { option ->
                            val selected = editAvatarId == option.id
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) option.bgColor else WarmCream)
                                    .clickable { editAvatarId = option.id },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(option.emoji, style = MaterialTheme.typography.headlineSmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateIdentity(editName, editAvatarId)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("ذخیره")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("انصراف") }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("بازنشانی پیشرفت", color = HeartRed, fontWeight = FontWeight.Bold) },
            text = { Text("آیا مطمئن هستید که می‌خواهید تمام دروس تکمیل‌شده و امتیازها را از ابتدا شروع کنید؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HeartRed)
                ) {
                    Text("بله، پاک شود")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("انصراف") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Identity Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(currentAvatar.bgColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(currentAvatar.emoji, style = MaterialTheme.typography.displaySmall)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "سطح ${PersianUtils.toPersianDigits(profile.level)} • ${PersianUtils.levelTitle(profile.level)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PrimaryGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { profile.xpIntoCurrentLevel.toFloat() / profile.xpForNextLevel },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = PrimaryGreen,
                        trackColor = LightGreen
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${PersianUtils.toPersianDigits(profile.xpIntoCurrentLevel)} / ${PersianUtils.toPersianDigits(profile.xpForNextLevel)} XP تا سطح بعدی",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(onClick = { showEditDialog = true }, shape = RoundedCornerShape(14.dp)) {
                        Text("ویرایش نام و آواتار")
                    }
                }
            }
        }

        // Personal Stats Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatCard("کل امتیاز XP", PersianUtils.formatNumber(profile.totalXp), PrimaryGreen, Modifier.weight(1f))
                ProfileStatCard("دروس تکمیل‌شده", PersianUtils.toPersianDigits(state.completedLessonIds.size), BuddyPurple, Modifier.weight(1f))
                ProfileStatCard("جهان کامل‌شده", PersianUtils.toPersianDigits(completedWorldsCount), RewardGold, Modifier.weight(1f))
            }
        }

        // 7-Day Streak Calendar
        item {
            val today = LocalDate.now()
            val last7Days = (6 downTo 0).map { today.minusDays(it.toLong()) }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("تقویم زنجیره ۷ روز اخیر", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen)
                        Text(
                            text = "رکورد: ${PersianUtils.toPersianDigits(profile.longestStreak)} روز 🔥",
                            style = MaterialTheme.typography.labelLarge,
                            color = StreakOrange,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        last7Days.forEachIndexed { idx, date ->
                            val active = date.toString() in profile.streakHistoryDays
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (active) StreakOrange else LockedSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (active) "🔥" else "•",
                                        color = if (active) PureWhite else TextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = PersianUtils.toPersianDigits(date.dayOfMonth),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Achievements Badges
        item {
            Text("نشان‌ها و دستاوردها", style = MaterialTheme.typography.titleLarge, color = DeepForestGreen)
        }

        items(state.achievements.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { badge ->
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (badge.isUnlocked) RewardGoldSoft else PureWhite
                        ),
                        border = BorderStroke(1.dp, if (badge.isUnlocked) RewardGold else CardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (badge.isUnlocked) badge.iconEmoji else "🔒",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = badge.titleFa,
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = badge.descriptionFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        // Daily Goal Settings
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("هدف روزانه یادگیری", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen)
                    DailyDurationOption.entries.forEach { option ->
                        val active = profile.dailyXpGoal == option.xpGoal
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdateGoal(option.xpGoal, option.minutes) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) LightGreenSoft else WarmCream,
                            border = BorderStroke(1.dp, if (active) PrimaryGreen else CardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(option.titleFa, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("${PersianUtils.toPersianDigits(option.xpGoal)} XP", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Notification Settings
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("تنظیمات یادآور و اعلان‌ها", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen)
                    Spacer(modifier = Modifier.height(8.dp))
                    NotificationToggleRow(
                        label = "یادآور روزانه یادگیری",
                        checked = profile.dailyReminderEnabled,
                        onCheckedChange = {
                            onUpdateNotifications(it, profile.streakWarningEnabled, profile.missionReminderEnabled, profile.leagueResultsEnabled)
                        }
                    )
                    NotificationToggleRow(
                        label = "هشدار حفظ زنجیره روزانه",
                        checked = profile.streakWarningEnabled,
                        onCheckedChange = {
                            onUpdateNotifications(profile.dailyReminderEnabled, it, profile.missionReminderEnabled, profile.leagueResultsEnabled)
                        }
                    )
                    NotificationToggleRow(
                        label = "یادآور مأموریت‌های روزانه",
                        checked = profile.missionReminderEnabled,
                        onCheckedChange = {
                            onUpdateNotifications(profile.dailyReminderEnabled, profile.streakWarningEnabled, it, profile.leagueResultsEnabled)
                        }
                    )
                    NotificationToggleRow(
                        label = "اعلان نتایج هفتگی لیگ",
                        checked = profile.leagueResultsEnabled,
                        onCheckedChange = {
                            onUpdateNotifications(profile.dailyReminderEnabled, profile.streakWarningEnabled, profile.missionReminderEnabled, it)
                        }
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HeartRed.copy(alpha = 0.5f))
            ) {
                Text("شروع مجدد و پاک کردن پیشرفت محلی", color = HeartRed, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProfileStatCard(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun NotificationToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = PrimaryGreen)
        )
    }
}
