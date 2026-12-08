package com.aibuddy.app.data.model

import androidx.compose.ui.graphics.Color
import com.aibuddy.app.ui.theme.BuddyPurple
import com.aibuddy.app.ui.theme.DiamondCyan
import com.aibuddy.app.ui.theme.EmeraldTeal
import com.aibuddy.app.ui.theme.PrimaryGreen
import com.aibuddy.app.ui.theme.RewardGold
import com.aibuddy.app.ui.theme.RubyRed
import com.aibuddy.app.ui.theme.SapphireBlue
import com.aibuddy.app.ui.theme.StreakOrange
import kotlinx.serialization.Serializable

enum class KnowledgeLevel(val id: String, val titleFa: String, val subtitleFa: String, val startWorldId: Int) {
    BEGINNER("beginner", "تازه‌کار مطلق", "هیچ تجربه‌ای ندارم و می‌خواهم از صفر شروع کنم", 1),
    EXPLORER("explorer", "آشنا با ابزارها", "گاهی با چت‌جی‌پی‌تی کار کرده‌ام ولی اصولی یاد نگرفته‌ام", 2),
    PRACTITIONER("practitioner", "کاربر حرفه‌ای", "پرامپت می‌نویسم و به دنبال اتوماسیون و پروژه هستم", 6)
}

enum class LearningGoal(val id: String, val titleFa: String, val iconName: String) {
    CAREER("career", "پیشرفت شغلی و درآمد", "work"),
    PRODUCTIVITY("productivity", "افزایش سرعت و بهره‌وری", "bolt"),
    CREATIVITY("creativity", "تولید تصویر، ویدئو و محتوا", "palette"),
    CODING("coding", "برنامه‌نویسی و ساخت محصول", "code")
}

enum class DailyDurationOption(val minutes: Int, val xpGoal: Int, val titleFa: String) {
    CASUAL(5, 30, "۵ دقیقه در روز (آرام)"),
    REGULAR(10, 50, "۱۰ دقیقه در روز (استاندارد)"),
    SERIOUS(15, 80, "۱۵ دقیقه در روز (جدی)"),
    INTENSE(25, 120, "۲۵ دقیقه در روز (قهرمان)")
}

enum class LeagueTier(
    val id: String,
    val titleFa: String,
    val accentColor: Color,
    val minWeeklyXp: Int,
    val rewardCoins: Int
) {
    BRONZE("bronze", "لیگ برنزی", Color(0xFFCD7F32), 0, 50),
    SILVER("silver", "لیگ نقره‌ای", Color(0xFF90A4AE), 120, 90),
    GOLD("gold", "لیگ طلایی", RewardGold, 250, 150),
    SAPPHIRE("sapphire", "لیگ یاقوت کبود", SapphireBlue, 420, 220),
    RUBY("ruby", "لیگ یاقوت سرخ", RubyRed, 650, 300),
    EMERALD("emerald", "لیگ زمرد", EmeraldTeal, 900, 420),
    DIAMOND("diamond", "لیگ الماس", DiamondCyan, 1250, 600)
}

enum class AvatarOption(val id: String, val labelFa: String, val bgColor: Color, val emoji: String) {
    BUDDY_GREEN("buddy_green", "بادی سبز", PrimaryGreen, "🤖"),
    GOLD_BOT("gold_bot", "بادی طلایی", RewardGold, "⚡"),
    PURPLE_MIND("purple_mind", "مغز بنفش", BuddyPurple, "🧠"),
    ROCKET_DEV("rocket_dev", "توسعه‌دهنده موشکی", SapphireBlue, "🚀"),
    ARTIST_AI("artist_ai", "هنرمند خلاق", RubyRed, "🎨"),
    FLAME_MASTER("flame_master", "قهرمان زنجیره", StreakOrange, "🔥")
}

@Serializable
data class UserProfile(
    val uid: String = "local-learner",
    val displayName: String = "دوست هوشمند",
    val email: String = "",
    val avatarId: String = "buddy_green",
    val onboardingCompleted: Boolean = false,
    val knowledgeLevelId: String = "beginner",
    val learningGoalId: String = "productivity",
    val dailyMinutesGoal: Int = 10,
    val dailyXpGoal: Int = 50,
    val weeklyXpGoal: Int = 350,
    val totalXp: Int = 0,
    val weeklyXp: Int = 0,
    val dailyXpEarned: Int = 0,
    val coins: Int = 120,
    val hearts: Int = 5,
    val maxHearts: Int = 5,
    val lastHeartRefillMs: Long = 0L,
    val currentStreak: Int = 1,
    val longestStreak: Int = 1,
    val lastActiveDayKey: String = "",
    val streakHistoryDays: List<String> = emptyList(),
    val leagueTierId: String = "bronze",
    val unlockedWorldIds: List<Int> = listOf(1),
    val claimedChestIds: List<String> = emptyList(),
    val unlockedAchievementIds: List<String> = emptyList(),
    val dailyReminderEnabled: Boolean = true,
    val streakWarningEnabled: Boolean = true,
    val missionReminderEnabled: Boolean = true,
    val leagueResultsEnabled: Boolean = true,
    val reminderHour: Int = 20
) {
    val level: Int get() = (totalXp / 150) + 1
    val xpIntoCurrentLevel: Int get() = totalXp % 150
    val xpForNextLevel: Int get() = 150
}

data class DailyMission(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val targetCount: Int,
    val currentCount: Int,
    val rewardCoins: Int,
    val rewardXp: Int,
    val isClaimed: Boolean
) {
    val isCompleted: Boolean get() = currentCount >= targetCount
    val progressFraction: Float get() = (currentCount.toFloat() / targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
}

data class AchievementBadge(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val iconEmoji: String,
    val requiredXp: Int = 0,
    val requiredLessons: Int = 0,
    val requiredStreak: Int = 0,
    val isUnlocked: Boolean = false
)

data class LeagueCompetitor(
    val rank: Int,
    val nameFa: String,
    val avatarEmoji: String,
    val weeklyXp: Int,
    val isCurrentUser: Boolean,
    val isDemoData: Boolean = true
)

data class AiLabMessage(
    val id: String,
    val isFromUser: Boolean,
    val textFa: String,
    val modeTagFa: String = "",
    val isOfflineFallback: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)
