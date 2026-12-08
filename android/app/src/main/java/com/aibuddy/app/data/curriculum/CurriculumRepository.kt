package com.aibuddy.app.data.curriculum

import com.aibuddy.app.data.model.DifficultyLevel
import com.aibuddy.app.data.model.Lesson
import com.aibuddy.app.data.model.StageInfo
import com.aibuddy.app.data.model.WorldInfo

object CurriculumRepository {
    val worlds: List<WorldInfo> = WorldCatalog.worlds

    val authoredLessons: List<Lesson> by lazy {
        CurriculumWorld1.lessons +
            CurriculumWorld2And3.world2Lessons +
            CurriculumWorld2And3.world3Lessons +
            CurriculumWorld4To6.world4Lessons +
            CurriculumWorld4To6.world5Lessons +
            CurriculumWorld4To6.world6Lessons +
            CurriculumWorld7To10.world7Lessons +
            CurriculumWorld7To10.world8Lessons +
            CurriculumWorld7To10.world9Lessons +
            CurriculumWorld7To10.world10Lessons
    }

    private val authoredMap: Map<String, Lesson> by lazy {
        authoredLessons.associateBy { it.id }
    }

    val allStagesByWorld: Map<Int, List<StageInfo>> by lazy {
        worlds.associate { world ->
            val stageMeta = WorldCatalog.stageTitlesForWorld(world.id)
            val stages = (1..10).map { stageNum ->
                val (stageTitle, stageDesc) = stageMeta.getOrElse(stageNum - 1) {
                    "مرحله $stageNum" to "بسته آموزشی تکمیلی"
                }
                val stageLessons = (1..5).map { lessonNum ->
                    val id = "w${world.id}_s${stageNum}_l${lessonNum}"
                    authoredMap[id] ?: Lesson(
                        id = id,
                        worldId = world.id,
                        stageNumber = stageNum,
                        lessonNumber = lessonNum,
                        titleFa = if (lessonNum == 5) "آزمون پایان مرحله (به‌زودی)" else "درس تکمیلی $lessonNum (به‌زودی)",
                        summaryFa = "این درس در بسته آموزشی آینده به صورت کامل اضافه خواهد شد.",
                        difficulty = when {
                            world.id <= 2 -> DifficultyLevel.BEGINNER
                            world.id <= 5 -> DifficultyLevel.INTERMEDIATE
                            world.id <= 8 -> DifficultyLevel.ADVANCED
                            else -> DifficultyLevel.EXPERT
                        },
                        estimatedMinutes = 4,
                        xpReward = 0,
                        coinReward = 0,
                        isStageExam = (lessonNum == 5),
                        isAuthored = false
                    )
                }
                StageInfo(
                    id = "w${world.id}_s${stageNum}",
                    worldId = world.id,
                    stageNumber = stageNum,
                    titleFa = stageTitle,
                    descriptionFa = stageDesc,
                    lessons = stageLessons
                )
            }
            world.id to stages
        }
    }

    fun getWorld(worldId: Int): WorldInfo =
        worlds.firstOrNull { it.id == worldId } ?: worlds.first()

    fun getStagesForWorld(worldId: Int): List<StageInfo> =
        allStagesByWorld[worldId].orEmpty()

    fun getLessonById(lessonId: String): Lesson? =
        authoredMap[lessonId]

    fun getAuthoredLessonsForWorld(worldId: Int): List<Lesson> =
        authoredLessons.filter { it.worldId == worldId }

    fun getNextPlayableLesson(
        completedIds: Set<String>,
        unlockedWorldIds: Set<Int>,
        preferredStartWorld: Int = 1
    ): Lesson {
        val preferred = authoredLessons.firstOrNull {
            it.worldId >= preferredStartWorld &&
                it.worldId in unlockedWorldIds &&
                it.id !in completedIds
        }
        return preferred
            ?: authoredLessons.firstOrNull { it.worldId in unlockedWorldIds && it.id !in completedIds }
            ?: authoredLessons.firstOrNull { it.id !in completedIds }
            ?: authoredLessons.first()
    }

    val totalAuthoredCount: Int get() = authoredLessons.size
    val totalBlueprintCount: Int get() = 500
}
