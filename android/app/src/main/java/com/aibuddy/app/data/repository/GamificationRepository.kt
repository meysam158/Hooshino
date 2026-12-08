package com.aibuddy.app.data.repository

import com.aibuddy.app.data.curriculum.CurriculumRepository
import com.aibuddy.app.data.local.DailyCounters
import com.aibuddy.app.data.local.LessonProgressDao
import com.aibuddy.app.data.local.LessonProgressEntity
import com.aibuddy.app.data.local.UserPreferencesRepository
import com.aibuddy.app.data.model.AchievementBadge
import com.aibuddy.app.data.model.DailyMission
import com.aibuddy.app.data.model.LeagueCompetitor
import com.aibuddy.app.data.model.LeagueTier
import com.aibuddy.app.data.model.Lesson
import com.aibuddy.app.data.model.UserProfile
import java.time.LocalDate

class GamificationRepository(
    private val progressDao: LessonProgressDao,
    private val prefsRepo: UserPreferencesRepository
) {
    fun buildDailyMissions(profile: UserProfile, counters: DailyCounters): List<DailyMission> = listOf(
        DailyMission(
            id = "mission_xp_daily",
            titleFa = "کسب ${profile.dailyXpGoal} امتیاز روزانه",
            descriptionFa = "هدف یادگیری امروزت را تکمیل کن",
            targetCount = profile.dailyXpGoal,
            currentCount = profile.dailyXpEarned.coerceAtMost(profile.dailyXpGoal),
            rewardCoins = 25,
            rewardXp = 15,
            isClaimed = "mission_xp_daily" in counters.claimedMissionIds
        ),
        DailyMission(
            id = "mission_two_lessons",
            titleFa = "تکمیل ۲ درس امروز",
            descriptionFa = "دو درس از هر جهان آموزشی را با موفقیت تمام کن",
            targetCount = 2,
            currentCount = counters.lessonsCompletedToday.coerceAtMost(2),
            rewardCoins = 30,
            rewardXp = 20,
            isClaimed = "mission_two_lessons" in counters.claimedMissionIds
        ),
        DailyMission(
            id = "mission_ai_lab",
            titleFa = "تمرین در آزمایشگاه AI",
            descriptionFa = "یک پرامپت بنویس یا سوالی در آزمایشگاه بادی بپرس",
            targetCount = 1,
            currentCount = counters.aiLabPromptsToday.coerceAtMost(1),
            rewardCoins = 20,
            rewardXp = 15,
            isClaimed = "mission_ai_lab" in counters.claimedMissionIds
        )
    )

    fun buildAchievements(profile: UserProfile, completedCount: Int): List<AchievementBadge> {
        val defs = listOf(
            AchievementBadge("first_step", "اولین قدم هوشمند", "تکمیل اولین درس در ای‌آی بادی", "🌱", requiredLessons = 1),
            AchievementBadge("five_lessons", "کاوشگر کنجکاو", "تکمیل ۵ درس کامل آموزشی", "📘", requiredLessons = 5),
            AchievementBadge("twenty_lessons", "شاگرد ممتاز پرامپت", "تکمیل ۲۰ درس در جهان‌های مختلف", "🎓", requiredLessons = 20),
            AchievementBadge("streak_3", "شعله سه‌روزه", "حفظ زنجیره یادگیری برای ۳ روز پیاپی", "🔥", requiredStreak = 3),
            AchievementBadge("streak_7", "قهرمان هفتگی", "۷ روز یادگیری پیوسته بدون وقفه", "⚡", requiredStreak = 7),
            AchievementBadge("xp_500", "جمع‌آور امتیاز", "کسب ۵۰۰ امتیاز XP کل", "💎", requiredXp = 500),
            AchievementBadge("xp_1500", "معمار هوش مصنوعی", "رسیدن به ۱۵۰۰ امتیاز XP کل", "🏆", requiredXp = 1500)
        )
        return defs.map { badge ->
            val unlocked = (badge.id in profile.unlockedAchievementIds) ||
                (badge.requiredLessons > 0 && completedCount >= badge.requiredLessons) ||
                (badge.requiredStreak > 0 && profile.longestStreak >= badge.requiredStreak) ||
                (badge.requiredXp > 0 && profile.totalXp >= badge.requiredXp)
            badge.copy(isUnlocked = unlocked)
        }
    }

    fun buildLeagueLeaderboard(profile: UserProfile): List<LeagueCompetitor> {
        val tier = LeagueTier.entries.firstOrNull { it.id == profile.leagueTierId } ?: LeagueTier.BRONZE
        val baseOffset = tier.ordinal * 140
        val demoPeers = listOf(
            LeagueCompetitor(0, "آرمان رضایی", "🚀", baseOffset + 290, isCurrentUser = false, isDemoData = true),
            LeagueCompetitor(0, "مهسا کریمی", "🧠", baseOffset + 235, isCurrentUser = false, isDemoData = true),
            LeagueCompetitor(0, "کیانوش مرادی", "⚡", baseOffset + 185, isCurrentUser = false, isDemoData = true),
            LeagueCompetitor(0, "نگار تهرانی", "🎨", baseOffset + 145, isCurrentUser = false, isDemoData = true),
            LeagueCompetitor(0, "پارسا شریفی", "🤖", baseOffset + 95, isCurrentUser = false, isDemoData = true),
            LeagueCompetitor(0, "سارا نوری", "🔥", baseOffset + 55, isCurrentUser = false, isDemoData = true),
            LeagueCompetitor(0, "امیرحسین پناهی", "💎", baseOffset + 20, isCurrentUser = false, isDemoData = true),
            LeagueCompetitor(
                rank = 0,
                nameFa = profile.displayName.ifBlank { "شما" },
                avatarEmoji = "🌟",
                weeklyXp = profile.weeklyXp,
                isCurrentUser = true,
                isDemoData = false
            )
        )
        return demoPeers
            .sortedByDescending { it.weeklyXp }
            .mapIndexed { index, competitor -> competitor.copy(rank = index + 1) }
    }

    suspend fun recordLessonCompletion(
        lesson: Lesson,
        scorePercent: Int,
        remainingHearts: Int
    ): LessonCompletionSummary {
        val existing = progressDao.getByLessonId(lesson.id)
        val isFirstCompletion = existing?.completed != true
        val passed = scorePercent >= 60

        progressDao.upsert(
            LessonProgressEntity(
                lessonId = lesson.id,
                worldId = lesson.worldId,
                stageNumber = lesson.stageNumber,
                completed = passed || (existing?.completed == true),
                bestScorePercent = maxOf(existing?.bestScorePercent ?: 0, scorePercent),
                attempts = (existing?.attempts ?: 0) + 1,
                lastCompletedEpochMs = System.currentTimeMillis()
            )
        )

        val earnedXp = if (passed) {
            if (isFirstCompletion) lesson.xpReward else (lesson.xpReward / 2).coerceAtLeast(10)
        } else 5
        val earnedCoins = if (passed && isFirstCompletion) lesson.coinReward else if (passed) 5 else 0

        val today = LocalDate.now()
        val todayStr = today.toString()
        val yesterdayStr = today.minusDays(1).toString()

        prefsRepo.updateProfile { current ->
            val newTotalXp = current.totalXp + earnedXp
            val newWeeklyXp = current.weeklyXp + earnedXp
            val newDailyXp = if (current.lastActiveDayKey == todayStr) {
                current.dailyXpEarned + earnedXp
            } else {
                earnedXp
            }

            val newStreak = when (current.lastActiveDayKey) {
                todayStr -> current.currentStreak.coerceAtLeast(1)
                yesterdayStr -> current.currentStreak + 1
                else -> 1
            }
            val newLongestStreak = maxOf(current.longestStreak, newStreak)
            val updatedHistory = (current.streakHistoryDays + todayStr).distinct().takeLast(30)

            val newlyUnlockedWorlds = CurriculumRepository.worlds
                .filter { newTotalXp >= it.requiredXpToUnlock }
                .map { it.id }
            val mergedUnlocked = (current.unlockedWorldIds + newlyUnlockedWorlds + lesson.worldId).distinct().sorted()

            val updatedLeague = LeagueTier.entries
                .lastOrNull { newWeeklyXp >= it.minWeeklyXp }
                ?.id
                ?: current.leagueTierId

            current.copy(
                totalXp = newTotalXp,
                weeklyXp = newWeeklyXp,
                dailyXpEarned = newDailyXp,
                coins = current.coins + earnedCoins,
                hearts = remainingHearts.coerceIn(1, current.maxHearts),
                currentStreak = newStreak,
                longestStreak = newLongestStreak,
                lastActiveDayKey = todayStr,
                streakHistoryDays = updatedHistory,
                unlockedWorldIds = mergedUnlocked,
                leagueTierId = updatedLeague
            )
        }

        if (passed) {
            prefsRepo.incrementDailyLesson(hadPerfectScore = scorePercent == 100)
        }

        return LessonCompletionSummary(
            passed = passed,
            scorePercent = scorePercent,
            earnedXp = earnedXp,
            earnedCoins = earnedCoins,
            isFirstTime = isFirstCompletion
        )
    }

    suspend fun claimMission(mission: DailyMission) {
        if (!mission.isCompleted || mission.isClaimed) return
        prefsRepo.markMissionClaimed(mission.id)
        prefsRepo.updateProfile { current ->
            current.copy(
                coins = current.coins + mission.rewardCoins,
                totalXp = current.totalXp + mission.rewardXp,
                weeklyXp = current.weeklyXp + mission.rewardXp
            )
        }
    }

    suspend fun claimRewardChest(chestId: String, coinBonus: Int, xpBonus: Int): Boolean {
        var claimed = false
        prefsRepo.updateProfile { current ->
            if (chestId in current.claimedChestIds) {
                current
            } else {
                claimed = true
                current.copy(
                    coins = current.coins + coinBonus,
                    totalXp = current.totalXp + xpBonus,
                    weeklyXp = current.weeklyXp + xpBonus,
                    claimedChestIds = current.claimedChestIds + chestId
                )
            }
        }
        return claimed
    }

    suspend fun refillHeartsWithCoins(cost: Int = 50): Boolean {
        var success = false
        prefsRepo.updateProfile { current ->
            if (current.coins >= cost && current.hearts < current.maxHearts) {
                success = true
                current.copy(
                    coins = current.coins - cost,
                    hearts = current.maxHearts
                )
            } else {
                current
            }
        }
        return success
    }
}

data class LessonCompletionSummary(
    val passed: Boolean,
    val scorePercent: Int,
    val earnedXp: Int,
    val earnedCoins: Int,
    val isFirstTime: Boolean
)
