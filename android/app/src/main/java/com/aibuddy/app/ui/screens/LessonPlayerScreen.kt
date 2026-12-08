package com.aibuddy.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aibuddy.app.data.model.BuddyPose
import com.aibuddy.app.data.model.ConceptCard
import com.aibuddy.app.data.model.Exercise
import com.aibuddy.app.data.model.Lesson
import com.aibuddy.app.data.repository.LessonCompletionSummary
import com.aibuddy.app.ui.components.BuddyMascotAvatar
import com.aibuddy.app.ui.components.BuddySpeechCard
import com.aibuddy.app.ui.components.GamifiedPrimaryButton
import com.aibuddy.app.ui.theme.BuddyPurple
import com.aibuddy.app.ui.theme.BuddyPurpleSoft
import com.aibuddy.app.ui.theme.CardBorder
import com.aibuddy.app.ui.theme.DeepForestGreen
import com.aibuddy.app.ui.theme.HeartRed
import com.aibuddy.app.ui.theme.HeartRedSoft
import com.aibuddy.app.ui.theme.LightGreen
import com.aibuddy.app.ui.theme.LightGreenSoft
import com.aibuddy.app.ui.theme.PrimaryGreen
import com.aibuddy.app.ui.theme.PrimaryGreenDark
import com.aibuddy.app.ui.theme.PureWhite
import com.aibuddy.app.ui.theme.RewardGold
import com.aibuddy.app.ui.theme.RewardGoldSoft
import com.aibuddy.app.ui.theme.TextPrimary
import com.aibuddy.app.ui.theme.TextSecondary
import com.aibuddy.app.ui.theme.WarmCream
import com.aibuddy.app.util.PersianUtils
import kotlinx.coroutines.launch

@Composable
fun LessonPlayerScreen(
    lesson: Lesson,
    initialHearts: Int,
    onLoseHeart: () -> Unit,
    onFinishLesson: suspend (scorePercent: Int, remainingHearts: Int) -> LessonCompletionSummary,
    onClose: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val conceptCount = lesson.conceptCards.size
    val exerciseCount = lesson.exercises.size
    val totalSteps = (conceptCount + exerciseCount).coerceAtLeast(1)

    var stepIndex by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(initialHearts.coerceAtLeast(1)) }
    var correctAnswers by remember { mutableIntStateOf(0) }
    var completionSummary by remember { mutableStateOf<LessonCompletionSummary?>(null) }

    // Per-exercise transient state reset when stepIndex changes
    var selectedSingleIndex by remember(stepIndex) { mutableStateOf<Int?>(null) }
    var selectedBoolean by remember(stepIndex) { mutableStateOf<Boolean?>(null) }
    var selectedBlankWord by remember(stepIndex) { mutableStateOf<String?>(null) }
    var promptText by remember(stepIndex) { mutableStateOf("") }
    var orderItems by remember(stepIndex) {
        val current = lesson.exercises.getOrNull(stepIndex - conceptCount)
        mutableStateOf((current as? Exercise.OrderSteps)?.shuffledStepsFa.orEmpty())
    }
    var selectedLeftPair by remember(stepIndex) { mutableStateOf<String?>(null) }
    val matchedPairs = remember(stepIndex) { mutableStateMapOf<String, String>() }
    val shuffledRights = remember(stepIndex) {
        val ex = lesson.exercises.getOrNull(stepIndex - conceptCount) as? Exercise.MatchPairs
        ex?.pairs?.map { it.second }?.shuffled().orEmpty()
    }

    var isChecked by remember(stepIndex) { mutableStateOf(false) }
    var lastAnswerCorrect by remember(stepIndex) { mutableStateOf(false) }
    var chatFollowUpText by remember(stepIndex) { mutableStateOf<String?>(null) }

    if (completionSummary != null) {
        LessonCelebrationScreen(
            lesson = lesson,
            summary = completionSummary!!,
            onContinue = onClose
        )
        return
    }

    val isConceptPhase = stepIndex < conceptCount
    val progress = ((stepIndex + 1).toFloat() / totalSteps).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        // Top Header: Close + Progress + Hearts
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "بستن درس", tint = DeepForestGreen)
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .weight(1f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = PrimaryGreen,
                trackColor = LightGreen
            )
            Spacer(modifier = Modifier.width(10.dp))
            Surface(color = HeartRedSoft, shape = RoundedCornerShape(14.dp)) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = HeartRed, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = PersianUtils.toPersianDigits(hearts),
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = lesson.titleFa,
            style = MaterialTheme.typography.labelLarge,
            color = PrimaryGreen,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            if (isConceptPhase) {
                ConceptSlideView(card = lesson.conceptCards[stepIndex])
            } else {
                val exercise = lesson.exercises[stepIndex - conceptCount]
                ExerciseView(
                    exercise = exercise,
                    isChecked = isChecked,
                    selectedSingleIndex = selectedSingleIndex,
                    onSelectSingleIndex = { if (!isChecked) selectedSingleIndex = it },
                    selectedBoolean = selectedBoolean,
                    onSelectBoolean = { if (!isChecked) selectedBoolean = it },
                    selectedBlankWord = selectedBlankWord,
                    onSelectBlankWord = { if (!isChecked) selectedBlankWord = it },
                    orderItems = orderItems,
                    onSwapOrder = { i, j ->
                        if (!isChecked && i in orderItems.indices && j in orderItems.indices) {
                            val mutable = orderItems.toMutableList()
                            val temp = mutable[i]
                            mutable[i] = mutable[j]
                            mutable[j] = temp
                            orderItems = mutable
                        }
                    },
                    selectedLeftPair = selectedLeftPair,
                    onSelectLeftPair = { if (!isChecked) selectedLeftPair = it },
                    shuffledRights = shuffledRights,
                    matchedPairs = matchedPairs,
                    onSelectRightPair = { right ->
                        if (!isChecked && selectedLeftPair != null) {
                            matchedPairs[selectedLeftPair!!] = right
                            selectedLeftPair = null
                        }
                    },
                    promptText = promptText,
                    onPromptChange = { if (!isChecked) promptText = it },
                    chatFollowUpText = chatFollowUpText
                )
            }
        }

        // Feedback Banner
        if (!isConceptPhase && isChecked) {
            val exercise = lesson.exercises[stepIndex - conceptCount]
            AnimatedVisibility(
                visible = true,
                enter = slideInVertically { it / 2 } + fadeIn()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = if (lastAnswerCorrect) LightGreenSoft else HeartRedSoft,
                    border = BorderStroke(
                        1.5.dp,
                        if (lastAnswerCorrect) PrimaryGreen else HeartRed
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BuddyMascotAvatar(
                            pose = if (lastAnswerCorrect) BuddyPose.CELEBRATE else BuddyPose.SAD,
                            size = 56.dp,
                            animateFloat = false
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (lastAnswerCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (lastAnswerCorrect) PrimaryGreen else HeartRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (lastAnswerCorrect) "آفرین! کاملاً درسته!" else "نزدیک بود! توضیح بادی:",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = exercise.explanationFa,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Action Button
        val canSubmit = if (isConceptPhase) {
            true
        } else if (isChecked) {
            true
        } else {
            when (val ex = lesson.exercises[stepIndex - conceptCount]) {
                is Exercise.MultipleChoice -> selectedSingleIndex != null
                is Exercise.TrueFalse -> selectedBoolean != null
                is Exercise.FillInBlank -> selectedBlankWord != null
                is Exercise.OrderSteps -> orderItems.isNotEmpty()
                is Exercise.MatchPairs -> matchedPairs.size == ex.pairs.size
                is Exercise.ImageConcept -> selectedSingleIndex != null
                is Exercise.PromptBuilder -> promptText.trim().length >= 8
                is Exercise.RealWorldScenario -> selectedSingleIndex != null
                is Exercise.InteractiveChatSim -> selectedSingleIndex != null
                is Exercise.StageExamQuestion -> selectedSingleIndex != null
            }
        }

        GamifiedPrimaryButton(
            text = when {
                isConceptPhase -> "متوجه شدم، بریم جلو"
                !isChecked -> "بررسی پاسخ"
                stepIndex < totalSteps - 1 -> "ادامه"
                else -> "تکمیل درس و دریافت پاداش 🎉"
            },
            enabled = canSubmit,
            containerColor = if (isChecked && !lastAnswerCorrect) HeartRed else PrimaryGreen,
            shadowColor = if (isChecked && !lastAnswerCorrect) Color(0xFFB71C1C) else PrimaryGreenDark,
            onClick = {
                if (isConceptPhase) {
                    stepIndex++
                } else if (!isChecked) {
                    val ex = lesson.exercises[stepIndex - conceptCount]
                    val correct = evaluateExercise(
                        exercise = ex,
                        selectedSingleIndex = selectedSingleIndex,
                        selectedBoolean = selectedBoolean,
                        selectedBlankWord = selectedBlankWord,
                        orderItems = orderItems,
                        matchedPairs = matchedPairs,
                        promptText = promptText
                    )
                    isChecked = true
                    lastAnswerCorrect = correct
                    if (correct) {
                        correctAnswers++
                        if (ex is Exercise.InteractiveChatSim) {
                            chatFollowUpText = ex.aiFollowUpSuccessFa
                        }
                    } else {
                        hearts = (hearts - 1).coerceAtLeast(1)
                        onLoseHeart()
                    }
                } else {
                    if (stepIndex < totalSteps - 1) {
                        stepIndex++
                    } else {
                        val scorePercent = ((correctAnswers.toFloat() / exerciseCount.coerceAtLeast(1)) * 100).toInt()
                        scope.launch {
                            completionSummary = onFinishLesson(scorePercent, hearts)
                        }
                    }
                }
            }
        )
    }
}

private fun evaluateExercise(
    exercise: Exercise,
    selectedSingleIndex: Int?,
    selectedBoolean: Boolean?,
    selectedBlankWord: String?,
    orderItems: List<String>,
    matchedPairs: Map<String, String>,
    promptText: String
): Boolean = when (exercise) {
    is Exercise.MultipleChoice -> selectedSingleIndex == exercise.correctIndex
    is Exercise.TrueFalse -> selectedBoolean == exercise.isTrue
    is Exercise.FillInBlank -> selectedBlankWord == exercise.correctWordFa
    is Exercise.OrderSteps -> orderItems == exercise.correctOrderFa
    is Exercise.MatchPairs -> exercise.pairs.all { matchedPairs[it.first] == it.second }
    is Exercise.ImageConcept -> selectedSingleIndex == exercise.correctIndex
    is Exercise.PromptBuilder -> {
        val hits = exercise.requiredKeywordsFa.count { kw -> promptText.contains(kw) }
        hits >= 1 && promptText.trim().length >= 12
    }
    is Exercise.RealWorldScenario -> selectedSingleIndex == exercise.bestOptionIndex
    is Exercise.InteractiveChatSim -> selectedSingleIndex == exercise.bestReplyIndex
    is Exercise.StageExamQuestion -> selectedSingleIndex == exercise.correctIndex
}

@Composable
private fun ConceptSlideView(card: ConceptCard) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        BuddySpeechCard(
            pose = BuddyPose.THINK,
            title = card.titleFa,
            message = card.bodyFa
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "مثال کاربردی:",
                    style = MaterialTheme.typography.labelLarge,
                    color = BuddyPurple,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = card.exampleFa,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
            }
        }
        Surface(
            color = RewardGoldSoft,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, RewardGold)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = DeepForestGreen)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "نکته بادی: ${card.buddyTipFa}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseView(
    exercise: Exercise,
    isChecked: Boolean,
    selectedSingleIndex: Int?,
    onSelectSingleIndex: (Int) -> Unit,
    selectedBoolean: Boolean?,
    onSelectBoolean: (Boolean) -> Unit,
    selectedBlankWord: String?,
    onSelectBlankWord: (String) -> Unit,
    orderItems: List<String>,
    onSwapOrder: (Int, Int) -> Unit,
    selectedLeftPair: String?,
    onSelectLeftPair: (String) -> Unit,
    shuffledRights: List<String>,
    matchedPairs: Map<String, String>,
    onSelectRightPair: (String) -> Unit,
    promptText: String,
    onPromptChange: (String) -> Unit,
    chatFollowUpText: String?
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = exercise.promptFa,
            style = MaterialTheme.typography.headlineSmall,
            color = DeepForestGreen
        )

        when (exercise) {
            is Exercise.MultipleChoice -> {
                SingleChoiceList(
                    options = exercise.optionsFa,
                    selectedIndex = selectedSingleIndex,
                    correctIndex = if (isChecked) exercise.correctIndex else null,
                    onSelect = onSelectSingleIndex
                )
            }

            is Exercise.StageExamQuestion -> {
                Surface(color = RewardGoldSoft, shape = RoundedCornerShape(12.dp)) {
                    Text(
                        text = "سوال آزمون مرحله 🏆",
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                SingleChoiceList(
                    options = exercise.optionsFa,
                    selectedIndex = selectedSingleIndex,
                    correctIndex = if (isChecked) exercise.correctIndex else null,
                    onSelect = onSelectSingleIndex
                )
            }

            is Exercise.TrueFalse -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text(
                        text = exercise.statementFa,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf(true to "درست ✅", false to "نادرست ❌").forEach { (value, label) ->
                        val isSelected = selectedBoolean == value
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectBoolean(value) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) LightGreenSoft else PureWhite
                            ),
                            border = BorderStroke(
                                if (isSelected) 2.5.dp else 1.dp,
                                if (isSelected) PrimaryGreen else CardBorder
                            )
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp)
                            )
                        }
                    }
                }
            }

            is Exercise.FillInBlank -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${exercise.sentenceBeforeBlankFa}[ ${selectedBlankWord ?: "......"} ]${exercise.sentenceAfterBlankFa}",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    exercise.wordBankFa.forEach { word ->
                        val isSel = selectedBlankWord == word
                        AssistChip(
                            onClick = { onSelectBlankWord(word) },
                            label = { Text(word, fontWeight = FontWeight.Bold) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isSel) PrimaryGreen else PureWhite,
                                labelColor = if (isSel) PureWhite else DeepForestGreen
                            )
                        )
                    }
                }
            }

            is Exercise.OrderSteps -> {
                orderItems.forEachIndexed { idx, stepText ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = LightGreenSoft,
                                shape = CircleShape,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = PersianUtils.toPersianDigits(idx + 1),
                                        fontWeight = FontWeight.Bold,
                                        color = DeepForestGreen
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stepText,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onSwapOrder(idx, idx - 1) },
                                enabled = !isChecked && idx > 0
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = "بالا")
                            }
                            IconButton(
                                onClick = { onSwapOrder(idx, idx + 1) },
                                enabled = !isChecked && idx < orderItems.lastIndex
                            ) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = "پایین")
                            }
                        }
                    }
                }
            }

            is Exercise.MatchPairs -> {
                Text(
                    text = "ابتدا یک کارت از ستون اول را بزن و سپس جفت متناظرش را از ستون دوم انتخاب کن:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        exercise.pairs.forEach { (left, _) ->
                            val isSel = selectedLeftPair == left
                            val isMatched = left in matchedPairs
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectLeftPair(left) },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = when {
                                        isSel -> BuddyPurpleSoft
                                        isMatched -> LightGreenSoft
                                        else -> PureWhite
                                    }
                                ),
                                border = BorderStroke(
                                    1.5.dp,
                                    if (isSel) BuddyPurple else if (isMatched) PrimaryGreen else CardBorder
                                )
                            ) {
                                Text(
                                    text = left,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        shuffledRights.forEach { right ->
                            val matchedKey = matchedPairs.entries.firstOrNull { it.value == right }?.key
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectRightPair(right) },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (matchedKey != null) LightGreenSoft else PureWhite
                                ),
                                border = BorderStroke(
                                    1.5.dp,
                                    if (matchedKey != null) PrimaryGreen else CardBorder
                                )
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = right,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (matchedKey != null) {
                                        Text(
                                            text = "← $matchedKey",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PrimaryGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            is Exercise.ImageConcept -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepForestGreen)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = exercise.visualDiagramTitleFa,
                            style = MaterialTheme.typography.titleMedium,
                            color = RewardGold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        exercise.visualNodesFa.forEachIndexed { i, node ->
                            Surface(
                                color = PureWhite.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                            ) {
                                Text(
                                    text = "${PersianUtils.toPersianDigits(i + 1)}. $node",
                                    color = PureWhite,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
                SingleChoiceList(
                    options = exercise.optionsFa,
                    selectedIndex = selectedSingleIndex,
                    correctIndex = if (isChecked) exercise.correctIndex else null,
                    onSelect = onSelectSingleIndex
                )
            }

            is Exercise.PromptBuilder -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BuddyPurpleSoft)
                ) {
                    Text(
                        text = "سناریو: ${exercise.scenarioFa}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = DeepForestGreen,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                Text("تکه‌های آماده را بزن یا خودت بنویس:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    exercise.starterChipsFa.forEach { chip ->
                        AssistChip(
                            onClick = {
                                val separator = if (promptText.isBlank()) "" else " "
                                onPromptChange("$promptText$separator$chip")
                            },
                            label = { Text(chip) }
                        )
                    }
                }
                OutlinedTextField(
                    value = promptText,
                    onValueChange = onPromptChange,
                    minLines = 3,
                    label = { Text("پرامپت تو") },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite,
                        focusedBorderColor = PrimaryGreen
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (isChecked) {
                    Surface(color = LightGreenSoft, shape = RoundedCornerShape(14.dp)) {
                        Text(
                            text = "نمونه پرامپت استاندارد:\n${exercise.sampleStrongPromptFa}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DeepForestGreen,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            is Exercise.RealWorldScenario -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text(
                        text = exercise.caseStudyFa,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                SingleChoiceList(
                    options = exercise.optionsFa,
                    selectedIndex = selectedSingleIndex,
                    correctIndex = if (isChecked) exercise.bestOptionIndex else null,
                    onSelect = onSelectSingleIndex
                )
            }

            is Exercise.InteractiveChatSim -> {
                BuddySpeechCard(
                    pose = BuddyPose.LAB,
                    title = "پیام دستیار",
                    message = exercise.aiOpeningMessageFa,
                    accentColor = BuddyPurple
                )
                if (chatFollowUpText != null) {
                    BuddySpeechCard(
                        pose = BuddyPose.CELEBRATE,
                        title = "پاسخ بعدی دستیار",
                        message = chatFollowUpText,
                        accentColor = PrimaryGreen
                    )
                }
                SingleChoiceList(
                    options = exercise.userReplyOptionsFa,
                    selectedIndex = selectedSingleIndex,
                    correctIndex = if (isChecked) exercise.bestReplyIndex else null,
                    onSelect = onSelectSingleIndex
                )
            }
        }
    }
}

@Composable
private fun SingleChoiceList(
    options: List<String>,
    selectedIndex: Int?,
    correctIndex: Int?,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEachIndexed { idx, text ->
            val isSelected = selectedIndex == idx
            val borderColor = when {
                correctIndex != null && idx == correctIndex -> PrimaryGreen
                correctIndex != null && isSelected && idx != correctIndex -> HeartRed
                isSelected -> PrimaryGreen
                else -> CardBorder
            }
            val bgColor = when {
                correctIndex != null && idx == correctIndex -> LightGreenSoft
                correctIndex != null && isSelected && idx != correctIndex -> HeartRedSoft
                isSelected -> LightGreenSoft
                else -> PureWhite
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(idx) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = bgColor),
                border = BorderStroke(if (isSelected || correctIndex == idx) 2.dp else 1.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) PrimaryGreen else WarmCream,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = PersianUtils.toPersianDigits(idx + 1),
                                color = if (isSelected) PureWhite else DeepForestGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonCelebrationScreen(
    lesson: Lesson,
    summary: LessonCompletionSummary,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BuddyMascotAvatar(
            pose = if (summary.passed) BuddyPose.CELEBRATE else BuddyPose.ENCOURAGE,
            size = 160.dp
        )
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = if (summary.passed) "تبریک! درس با موفقیت تکمیل شد 🎉" else "تلاش خوبی بود! دوباره تمرین کن 💪",
            style = MaterialTheme.typography.headlineMedium,
            color = DeepForestGreen,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = lesson.titleFa,
            style = MaterialTheme.typography.titleMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RewardStatBox("دقت پاسخ", "${PersianUtils.toPersianDigits(summary.scorePercent)}٪", PrimaryGreen, Modifier.weight(1f))
            RewardStatBox("امتیاز کسب‌شده", "+${PersianUtils.toPersianDigits(summary.earnedXp)} XP", BuddyPurple, Modifier.weight(1f))
            RewardStatBox("سکه جایزه", "+${PersianUtils.toPersianDigits(summary.earnedCoins)}", RewardGold, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(32.dp))
        GamifiedPrimaryButton(
            text = "بازگشت به مسیر یادگیری",
            onClick = onContinue
        )
    }
}

@Composable
private fun RewardStatBox(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = accent, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary, textAlign = TextAlign.Center)
        }
    }
}
