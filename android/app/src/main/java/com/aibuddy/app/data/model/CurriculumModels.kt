package com.aibuddy.app.data.model

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

enum class DifficultyLevel(val persianLabel: String) {
    BEGINNER("مبتدی"),
    ELEMENTARY("پایه"),
    INTERMEDIATE("متوسط"),
    ADVANCED("پیشرفته"),
    EXPERT("تخصصی")
}

enum class BuddyPose {
    WAVE,
    CELEBRATE,
    THINK,
    ENCOURAGE,
    SAD,
    LAB
}

data class WorldInfo(
    val id: Int,
    val titleFa: String,
    val subtitleFa: String,
    val descriptionFa: String,
    val accentColor: Color,
    val badgeEmoji: String,
    val requiredXpToUnlock: Int = 0
)

data class StageInfo(
    val id: String,
    val worldId: Int,
    val stageNumber: Int,
    val titleFa: String,
    val descriptionFa: String,
    val lessons: List<Lesson>
)

data class Lesson(
    val id: String,
    val worldId: Int,
    val stageNumber: Int,
    val lessonNumber: Int,
    val titleFa: String,
    val summaryFa: String,
    val difficulty: DifficultyLevel,
    val estimatedMinutes: Int,
    val xpReward: Int,
    val coinReward: Int,
    val isStageExam: Boolean = false,
    val isAuthored: Boolean = true,
    val conceptCards: List<ConceptCard> = emptyList(),
    val exercises: List<Exercise> = emptyList()
)

data class ConceptCard(
    val titleFa: String,
    val bodyFa: String,
    val exampleFa: String,
    val buddyTipFa: String
)

sealed class Exercise {
    abstract val id: String
    abstract val promptFa: String
    abstract val explanationFa: String

    data class MultipleChoice(
        override val id: String,
        override val promptFa: String,
        val optionsFa: List<String>,
        val correctIndex: Int,
        override val explanationFa: String
    ) : Exercise()

    data class TrueFalse(
        override val id: String,
        override val promptFa: String,
        val statementFa: String,
        val isTrue: Boolean,
        override val explanationFa: String
    ) : Exercise()

    data class FillInBlank(
        override val id: String,
        override val promptFa: String,
        val sentenceBeforeBlankFa: String,
        val sentenceAfterBlankFa: String,
        val wordBankFa: List<String>,
        val correctWordFa: String,
        override val explanationFa: String
    ) : Exercise()

    data class OrderSteps(
        override val id: String,
        override val promptFa: String,
        val shuffledStepsFa: List<String>,
        val correctOrderFa: List<String>,
        override val explanationFa: String
    ) : Exercise()

    data class MatchPairs(
        override val id: String,
        override val promptFa: String,
        val pairs: List<Pair<String, String>>,
        override val explanationFa: String
    ) : Exercise()

    data class ImageConcept(
        override val id: String,
        override val promptFa: String,
        val visualDiagramTitleFa: String,
        val visualNodesFa: List<String>,
        val optionsFa: List<String>,
        val correctIndex: Int,
        override val explanationFa: String
    ) : Exercise()

    data class PromptBuilder(
        override val id: String,
        override val promptFa: String,
        val scenarioFa: String,
        val requiredKeywordsFa: List<String>,
        val starterChipsFa: List<String>,
        val sampleStrongPromptFa: String,
        override val explanationFa: String
    ) : Exercise()

    data class RealWorldScenario(
        override val id: String,
        override val promptFa: String,
        val caseStudyFa: String,
        val optionsFa: List<String>,
        val bestOptionIndex: Int,
        override val explanationFa: String
    ) : Exercise()

    data class InteractiveChatSim(
        override val id: String,
        override val promptFa: String,
        val aiOpeningMessageFa: String,
        val userReplyOptionsFa: List<String>,
        val bestReplyIndex: Int,
        val aiFollowUpSuccessFa: String,
        override val explanationFa: String
    ) : Exercise()

    data class StageExamQuestion(
        override val id: String,
        override val promptFa: String,
        val optionsFa: List<String>,
        val correctIndex: Int,
        override val explanationFa: String
    ) : Exercise()
}

@Serializable
data class LessonProgressRecord(
    val lessonId: String,
    val completed: Boolean,
    val bestScorePercent: Int,
    val attempts: Int,
    val lastCompletedEpochMs: Long
)
