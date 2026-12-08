package com.aibuddy.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aibuddy.app.data.curriculum.CurriculumRepository
import com.aibuddy.app.data.local.AiBuddyDatabase
import com.aibuddy.app.data.local.LessonProgressEntity
import com.aibuddy.app.data.local.UserPreferencesRepository
import com.aibuddy.app.data.model.AchievementBadge
import com.aibuddy.app.data.model.AiLabMessage
import com.aibuddy.app.data.model.DailyDurationOption
import com.aibuddy.app.data.model.DailyMission
import com.aibuddy.app.data.model.KnowledgeLevel
import com.aibuddy.app.data.model.LeagueCompetitor
import com.aibuddy.app.data.model.LearningGoal
import com.aibuddy.app.data.model.Lesson
import com.aibuddy.app.data.model.UserProfile
import com.aibuddy.app.data.repository.AiLabMode
import com.aibuddy.app.data.repository.AiLabRepository
import com.aibuddy.app.data.repository.GamificationRepository
import com.aibuddy.app.data.repository.LessonCompletionSummary
import com.aibuddy.app.notifications.NotificationScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class AppUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile = UserProfile(),
    val progressMap: Map<String, LessonProgressEntity> = emptyMap(),
    val completedLessonIds: Set<String> = emptySet(),
    val dailyMissions: List<DailyMission> = emptyList(),
    val achievements: List<AchievementBadge> = emptyList(),
    val leagueLeaderboard: List<LeagueCompetitor> = emptyList(),
    val selectedWorldId: Int = 1,
    val nextRecommendedLesson: Lesson = CurriculumRepository.authoredLessons.first(),
    val aiLabMessages: List<AiLabMessage> = listOf(
        AiLabMessage(
            id = "welcome_lab",
            isFromUser = false,
            textFa = "سلام! من بادی هستم 🤖✨ اینجا آزمایشگاه هوشمند ماست. می‌توانی پرامپت‌هایت را بهینه‌سازی کنی، درباره مفاهیم هوش مصنوعی سوال بپرسی یا سناریوهای واقعی را با من تمرین کنی.",
            modeTagFa = "خوش‌آمدگویی"
        )
    ),
    val aiLabMode: AiLabMode = AiLabMode.IMPROVE_PROMPT,
    val isAiLabThinking: Boolean = false,
    val aiLabBannerNotice: String? = null,
    val snackbarMessage: String? = null
)

class MainViewModel(
    private val appContext: Context,
    private val database: AiBuddyDatabase,
    private val prefsRepo: UserPreferencesRepository,
    private val gamificationRepo: GamificationRepository,
    private val aiLabRepo: AiLabRepository
) : ViewModel() {

    private val selectedWorldId = MutableStateFlow(1)
    private val aiLabState = MutableStateFlow(AiLabUiTemp())
    private val snackbarFlow = MutableStateFlow<String?>(null)

    private data class AiLabUiTemp(
        val messages: List<AiLabMessage> = listOf(
            AiLabMessage(
                id = "welcome_lab",
                isFromUser = false,
                textFa = "سلام! من بادی هستم 🤖✨ اینجا آزمایشگاه هوشمند ماست. پرامپتت را بنویس یا یک حالت تمرینی انتخاب کن تا کمکت کنم.",
                modeTagFa = "آزمایشگاه"
            )
        ),
        val mode: AiLabMode = AiLabMode.IMPROVE_PROMPT,
        val isThinking: Boolean = false,
        val notice: String? = null
    )

    val uiState: StateFlow<AppUiState> = combine(
        prefsRepo.userProfileFlow,
        prefsRepo.dailyCountersFlow,
        database.lessonProgressDao().observeAllProgress(),
        selectedWorldId,
        aiLabState,
        snackbarFlow
    ) { values ->
        val profile = values[0] as UserProfile
        val counters = values[1] as com.aibuddy.app.data.local.DailyCounters
        @Suppress("UNCHECKED_CAST")
        val progressList = values[2] as List<LessonProgressEntity>
        val worldId = values[3] as Int
        val lab = values[4] as AiLabUiTemp
        val snackbar = values[5] as String?

        val progressMap = progressList.associateBy { it.lessonId }
        val completedIds = progressList.filter { it.completed }.map { it.lessonId }.toSet()
        val unlockedSet = profile.unlockedWorldIds.toSet()
        val preferredWorld = KnowledgeLevel.entries
            .firstOrNull { it.id == profile.knowledgeLevelId }?.startWorldId ?: 1

        AppUiState(
            isLoading = false,
            profile = profile,
            progressMap = progressMap,
            completedLessonIds = completedIds,
            dailyMissions = gamificationRepo.buildDailyMissions(profile, counters),
            achievements = gamificationRepo.buildAchievements(profile, completedIds.size),
            leagueLeaderboard = gamificationRepo.buildLeagueLeaderboard(profile),
            selectedWorldId = worldId,
            nextRecommendedLesson = CurriculumRepository.getNextPlayableLesson(
                completedIds = completedIds,
                unlockedWorldIds = unlockedSet,
                preferredStartWorld = preferredWorld
            ),
            aiLabMessages = lab.messages,
            aiLabMode = lab.mode,
            isAiLabThinking = lab.isThinking,
            aiLabBannerNotice = lab.notice,
            snackbarMessage = snackbar
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppUiState(isLoading = true)
    )

    fun completeOnboarding(
        displayName: String,
        knowledge: KnowledgeLevel,
        goal: LearningGoal,
        duration: DailyDurationOption
    ) {
        viewModelScope.launch {
            val unlocked = (1..knowledge.startWorldId).toList()
            prefsRepo.updateProfile { current ->
                current.copy(
                    displayName = displayName.trim().ifBlank { "دوست هوشمند" },
                    onboardingCompleted = true,
                    knowledgeLevelId = knowledge.id,
                    learningGoalId = goal.id,
                    dailyMinutesGoal = duration.minutes,
                    dailyXpGoal = duration.xpGoal,
                    weeklyXpGoal = duration.xpGoal * 7,
                    unlockedWorldIds = (current.unlockedWorldIds + unlocked).distinct().sorted(),
                    lastActiveDayKey = UserPreferencesRepository.todayKey(),
                    streakHistoryDays = listOf(UserPreferencesRepository.todayKey())
                )
            }
            selectedWorldId.value = knowledge.startWorldId
            NotificationScheduler.syncReminders(appContext, enabled = true)
        }
    }

    fun selectWorld(worldId: Int) {
        selectedWorldId.value = worldId
    }

    fun unlockWorldWithCoins(worldId: Int, cost: Int = 80) {
        viewModelScope.launch {
            var unlocked = false
            prefsRepo.updateProfile { current ->
                if (worldId in current.unlockedWorldIds) {
                    current
                } else if (current.coins >= cost) {
                    unlocked = true
                    current.copy(
                        coins = current.coins - cost,
                        unlockedWorldIds = (current.unlockedWorldIds + worldId).distinct().sorted()
                    )
                } else {
                    current
                }
            }
            if (unlocked) {
                selectedWorldId.value = worldId
                showMessage("جهان آموزشی جدید با موفقیت باز شد!")
            } else {
                showMessage("سکه کافی نیست! با تکمیل درس‌ها و مأموریت‌ها سکه جمع کن.")
            }
        }
    }

    suspend fun finishLesson(
        lesson: Lesson,
        scorePercent: Int,
        remainingHearts: Int
    ): LessonCompletionSummary {
        return gamificationRepo.recordLessonCompletion(lesson, scorePercent, remainingHearts)
    }

    fun loseHeartInLesson() {
        viewModelScope.launch {
            prefsRepo.updateProfile { current ->
                current.copy(hearts = (current.hearts - 1).coerceAtLeast(0))
            }
        }
    }

    fun refillHeartsWithCoins() {
        viewModelScope.launch {
            val ok = gamificationRepo.refillHeartsWithCoins(50)
            showMessage(
                if (ok) "جان‌های شما با ۵۰ سکه کامل شد! ❤️"
                else "سکه کافی نیست یا جان‌هایتان پر است."
            )
        }
    }

    fun claimMission(mission: DailyMission) {
        viewModelScope.launch {
            gamificationRepo.claimMission(mission)
            showMessage("پاداش مأموریت (+${mission.rewardCoins} سکه و +${mission.rewardXp} XP) دریافت شد!")
        }
    }

    fun claimChest(chestId: String, coins: Int = 35, xp: Int = 25) {
        viewModelScope.launch {
            val ok = gamificationRepo.claimRewardChest(chestId, coins, xp)
            if (ok) {
                showMessage("صندوق گنج باز شد! +$coins سکه و +$xp XP 🎉")
            }
        }
    }

    fun setAiLabMode(mode: AiLabMode) {
        aiLabState.update { it.copy(mode = mode) }
    }

    fun sendAiLabPrompt(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || aiLabState.value.isThinking) return

        val mode = aiLabState.value.mode
        val userMsg = AiLabMessage(
            id = UUID.randomUUID().toString(),
            isFromUser = true,
            textFa = clean,
            modeTagFa = mode.titleFa
        )
        aiLabState.update {
            it.copy(
                messages = it.messages + userMsg,
                isThinking = true,
                notice = null
            )
        }

        viewModelScope.launch {
            prefsRepo.incrementAiLabUsage()
            val result = aiLabRepo.sendPrompt(clean, mode)
            val botMsg = AiLabMessage(
                id = UUID.randomUUID().toString(),
                isFromUser = false,
                textFa = result.replyTextFa,
                modeTagFa = if (result.isOfflineFallback) "مربی آفلاین" else "Gemini آنلاین",
                isOfflineFallback = result.isOfflineFallback
            )
            aiLabState.update {
                it.copy(
                    messages = it.messages + botMsg,
                    isThinking = false,
                    notice = result.errorNoticeFa
                )
            }
        }
    }

    fun updateProfileIdentity(displayName: String, avatarId: String) {
        viewModelScope.launch {
            prefsRepo.updateProfile {
                it.copy(
                    displayName = displayName.trim().ifBlank { it.displayName },
                    avatarId = avatarId
                )
            }
            showMessage("پروفایل به‌روزرسانی شد")
        }
    }

    fun updateNotificationPrefs(
        dailyReminder: Boolean,
        streakWarning: Boolean,
        missionReminder: Boolean,
        leagueResults: Boolean
    ) {
        viewModelScope.launch {
            prefsRepo.updateProfile {
                it.copy(
                    dailyReminderEnabled = dailyReminder,
                    streakWarningEnabled = streakWarning,
                    missionReminderEnabled = missionReminder,
                    leagueResultsEnabled = leagueResults
                )
            }
            NotificationScheduler.syncReminders(appContext, dailyReminder || streakWarning)
            showMessage("تنظیمات اعلان‌ها ذخیره شد")
        }
    }

    fun updateDailyXpGoal(xpGoal: Int, minutesGoal: Int) {
        viewModelScope.launch {
            prefsRepo.updateProfile {
                it.copy(
                    dailyXpGoal = xpGoal,
                    dailyMinutesGoal = minutesGoal,
                    weeklyXpGoal = xpGoal * 7
                )
            }
            showMessage("هدف روزانه به‌روزرسانی شد")
        }
    }

    fun resetProgressForFreshStart() {
        viewModelScope.launch {
            database.lessonProgressDao().clearAll()
            prefsRepo.resetAll()
            showMessage("پیشرفت بازنشانی شد")
        }
    }

    fun clearSnackbar() {
        snackbarFlow.value = null
    }

    private fun showMessage(msg: String) {
        snackbarFlow.value = msg
    }
}

class MainViewModelFactory(
    private val context: Context,
    private val database: AiBuddyDatabase,
    private val prefsRepository: UserPreferencesRepository,
    private val gamificationRepository: GamificationRepository,
    private val aiLabRepository: AiLabRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(
            appContext = context,
            database = database,
            prefsRepo = prefsRepository,
            gamificationRepo = gamificationRepository,
            aiLabRepo = aiLabRepository
        ) as T
    }
}
