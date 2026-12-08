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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aibuddy.app.data.model.AiLabMessage
import com.aibuddy.app.data.model.BuddyPose
import com.aibuddy.app.data.repository.AiLabMode
import com.aibuddy.app.ui.AppUiState
import com.aibuddy.app.ui.components.BuddyMascotAvatar
import com.aibuddy.app.ui.theme.BuddyPurple
import com.aibuddy.app.ui.theme.BuddyPurpleSoft
import com.aibuddy.app.ui.theme.CardBorder
import com.aibuddy.app.ui.theme.DeepForestGreen
import com.aibuddy.app.ui.theme.LightGreenSoft
import com.aibuddy.app.ui.theme.PrimaryGreen
import com.aibuddy.app.ui.theme.PureWhite
import com.aibuddy.app.ui.theme.RewardGold
import com.aibuddy.app.ui.theme.RewardGoldSoft
import com.aibuddy.app.ui.theme.TextPrimary
import com.aibuddy.app.ui.theme.TextSecondary
import com.aibuddy.app.ui.theme.WarmCream

@Composable
fun AiLabScreen(
    state: AppUiState,
    onSelectMode: (AiLabMode) -> Unit,
    onSendPrompt: (String) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    val quickPrompts = listOf(
        "یک ایمیل محترمانه برای پیگیری پروژه بنویس",
        "مفهوم RAG را به زبان خیلی ساده توضیح بده",
        "پرامپت «عکس یک کافه بکش» را حرفه‌ای کن",
        "چطور برای امتحان ریاضی برنامه ۵ روزه بریزم؟"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        // Header with Buddy Lab Pose
        Surface(
            color = PureWhite,
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BuddyMascotAvatar(pose = BuddyPose.LAB, size = 58.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "آزمایشگاه هوشمند بادی",
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "پرامپت بنویس، ارتقا بده و تمرین عملی کن",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Surface(color = BuddyPurpleSoft, shape = RoundedCornerShape(12.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BuddyPurple, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("AI Lab", style = MaterialTheme.typography.labelSmall, color = BuddyPurple, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AiLabMode.entries, key = { it.id }) { mode ->
                        val selected = state.aiLabMode == mode
                        Surface(
                            modifier = Modifier.clickable { onSelectMode(mode) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) BuddyPurple else WarmCream,
                            border = BorderStroke(1.dp, if (selected) BuddyPurple else CardBorder)
                        ) {
                            Text(
                                text = mode.titleFa,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) PureWhite else DeepForestGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Offline / Error Banner if applicable
        if (state.aiLabBannerNotice != null) {
            Surface(
                color = RewardGoldSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = DeepForestGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = state.aiLabBannerNotice,
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepForestGreen
                    )
                }
            }
        }

        // Messages List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(state.aiLabMessages, key = { it.id }) { message ->
                LabMessageBubble(
                    message = message,
                    onCopy = { clipboard.setText(AnnotatedString(message.textFa)) }
                )
            }

            if (state.isAiLabThinking) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = BuddyPurple,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "بادی در حال تحلیل و نوشتن پاسخ...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Quick Starter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { sample ->
                Surface(
                    modifier = Modifier.clickable { inputText = sample },
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text(
                        text = sample,
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepForestGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Input Composer
        Surface(
            color = PureWhite,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text(state.aiLabMode.hintFa, maxLines = 1) },
                    maxLines = 4,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = WarmCream,
                        unfocusedContainerColor = WarmCream,
                        focusedBorderColor = BuddyPurple,
                        unfocusedBorderColor = CardBorder
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(if (inputText.isNotBlank() && !state.isAiLabThinking) PrimaryGreen else CardBorder)
                        .clickable(enabled = inputText.isNotBlank() && !state.isAiLabThinking) {
                            onSendPrompt(inputText)
                            inputText = ""
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "ارسال",
                        tint = PureWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun LabMessageBubble(
    message: AiLabMessage,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(0.88f),
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (message.isFromUser) 20.dp else 6.dp,
                bottomEnd = if (message.isFromUser) 6.dp else 20.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (message.isFromUser) LightGreenSoft else PureWhite
            ),
            border = BorderStroke(
                1.dp,
                if (message.isFromUser) PrimaryGreen.copy(alpha = 0.4f) else CardBorder
            )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (message.isOfflineFallback) RewardGoldSoft else if (message.isFromUser) PureWhite else BuddyPurpleSoft,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = message.modeTagFa.ifBlank { if (message.isFromUser) "شما" else "بادی" },
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (!message.isFromUser) {
                        IconButton(
                            onClick = onCopy,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "کپی پاسخ",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = message.textFa,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
            }
        }
    }
}
