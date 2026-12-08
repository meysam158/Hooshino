package com.aibuddy.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aibuddy.app.data.model.BuddyPose
import com.aibuddy.app.data.model.DailyDurationOption
import com.aibuddy.app.data.model.KnowledgeLevel
import com.aibuddy.app.data.model.LearningGoal
import com.aibuddy.app.ui.components.BuddyMascotAvatar
import com.aibuddy.app.ui.components.GamifiedPrimaryButton
import com.aibuddy.app.ui.theme.CardBorder
import com.aibuddy.app.ui.theme.DeepForestGreen
import com.aibuddy.app.ui.theme.LightGreen
import com.aibuddy.app.ui.theme.LightGreenSoft
import com.aibuddy.app.ui.theme.PrimaryGreen
import com.aibuddy.app.ui.theme.PureWhite
import com.aibuddy.app.ui.theme.TextPrimary
import com.aibuddy.app.ui.theme.TextSecondary
import com.aibuddy.app.ui.theme.WarmCream
import com.aibuddy.app.util.PersianUtils

@Composable
fun OnboardingScreen(
    onFinish: (String, KnowledgeLevel, LearningGoal, DailyDurationOption) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var selectedKnowledge by remember { mutableStateOf(KnowledgeLevel.BEGINNER) }
    var selectedGoal by remember { mutableStateOf(LearningGoal.PRODUCTIVITY) }
    var selectedDuration by remember { mutableStateOf(DailyDurationOption.REGULAR) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .safeDrawingPadding()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "گام ${PersianUtils.toPersianDigits(step + 1)} از ۴",
                style = MaterialTheme.typography.labelLarge,
                color = DeepForestGreen
            )
            if (step > 0) {
                TextButton(onClick = { step-- }) {
                    Text("بازگشت", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                }
            }
        }

        LinearProgressIndicator(
            progress = { (step + 1) / 4f },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = PrimaryGreen,
            trackColor = LightGreen
        )

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                when (currentStep) {
                    0 -> Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BuddyMascotAvatar(pose = BuddyPose.WAVE, size = 148.dp)
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "سلام! من بادی هستم 🤖✨",
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepForestGreen,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "با دوست هوشمندت، هوش مصنوعی رو یاد بگیر!",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryGreen,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "در ای‌آی بادی از صفر تا سطح تخصصی با تمرین‌های بازی‌وار، چالش‌های روزانه و آزمایشگاه واقعی همراه هم پیش می‌ریم.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("دوست داری چطور صدات بزنم؟") },
                            placeholder = { Text("مثلاً: سارا، امیر...") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = PureWhite,
                                unfocusedContainerColor = PureWhite,
                                focusedBorderColor = PrimaryGreen,
                                unfocusedBorderColor = CardBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    1 -> Column(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BuddyMascotAvatar(pose = BuddyPose.THINK, size = 68.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "الان چقدر با هوش مصنوعی آشنایی داری؟",
                                style = MaterialTheme.typography.headlineSmall,
                                color = DeepForestGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        KnowledgeLevel.entries.forEach { level ->
                            SelectionOptionCard(
                                title = level.titleFa,
                                subtitle = level.subtitleFa,
                                selected = selectedKnowledge == level,
                                onClick = { selectedKnowledge = level }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }

                    2 -> Column(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BuddyMascotAvatar(pose = BuddyPose.LAB, size = 68.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "بزرگ‌ترین هدف تو از یادگیری چیه؟",
                                style = MaterialTheme.typography.headlineSmall,
                                color = DeepForestGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        LearningGoal.entries.forEach { goal ->
                            val subtitle = when (goal) {
                                LearningGoal.CAREER -> "ارتقای رزومه، بازاریابی و تصمیم‌گیری هوشمند"
                                LearningGoal.PRODUCTIVITY -> "انجام سریع‌تر ایمیل، اکسل، مطالعه و پژوهش"
                                LearningGoal.CREATIVITY -> "ساخت تصاویر، ویدئوها و محتوای خلاقانه"
                                LearningGoal.CODING -> "ساخت اپلیکیشن، اتوماسیون و ایجنت‌های هوشمند"
                            }
                            SelectionOptionCard(
                                title = goal.titleFa,
                                subtitle = subtitle,
                                selected = selectedGoal == goal,
                                onClick = { selectedGoal = goal }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }

                    else -> Column(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BuddyMascotAvatar(pose = BuddyPose.CELEBRATE, size = 68.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "روزی چند دقیقه وقت می‌گذاری؟",
                                style = MaterialTheme.typography.headlineSmall,
                                color = DeepForestGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "مسیر شروع و هدف امتیاز روزانه‌ات را بر اساس انتخاب تو تنظیم می‌کنم.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        DailyDurationOption.entries.forEach { option ->
                            SelectionOptionCard(
                                title = option.titleFa,
                                subtitle = "هدف روزانه: ${PersianUtils.toPersianDigits(option.xpGoal)} امتیاز XP",
                                selected = selectedDuration == option,
                                onClick = { selectedDuration = option }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        GamifiedPrimaryButton(
            text = if (step < 3) "ادامه" else "شروع سفر هوش مصنوعی! 🚀",
            onClick = {
                if (step < 3) {
                    step++
                } else {
                    onFinish(name, selectedKnowledge, selectedGoal, selectedDuration)
                }
            }
        )
    }
}

@Composable
private fun SelectionOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) LightGreenSoft else PureWhite
        ),
        border = BorderStroke(
            width = if (selected) 2.5.dp else 1.dp,
            color = if (selected) PrimaryGreen else CardBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 4.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) DeepForestGreen else TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}
