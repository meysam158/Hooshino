package com.aibuddy.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aibuddy.app.R
import com.aibuddy.app.data.model.BuddyPose
import com.aibuddy.app.data.model.UserProfile
import com.aibuddy.app.ui.theme.CardBorder
import com.aibuddy.app.ui.theme.DeepForestGreen
import com.aibuddy.app.ui.theme.HeartRed
import com.aibuddy.app.ui.theme.HeartRedSoft
import com.aibuddy.app.ui.theme.LightGreen
import com.aibuddy.app.ui.theme.PrimaryGreen
import com.aibuddy.app.ui.theme.PrimaryGreenDark
import com.aibuddy.app.ui.theme.PureWhite
import com.aibuddy.app.ui.theme.RewardGold
import com.aibuddy.app.ui.theme.RewardGoldSoft
import com.aibuddy.app.ui.theme.StreakOrange
import com.aibuddy.app.ui.theme.TextSecondary
import com.aibuddy.app.ui.theme.WarmCream
import com.aibuddy.app.util.PersianUtils

@Composable
fun BuddyMascotAvatar(
    pose: BuddyPose,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    animateFloat: Boolean = true
) {
    val drawableRes = when (pose) {
        BuddyPose.WAVE -> R.drawable.buddy_wave
        BuddyPose.CELEBRATE -> R.drawable.buddy_celebrate
        BuddyPose.THINK -> R.drawable.buddy_think
        BuddyPose.ENCOURAGE -> R.drawable.buddy_encourage
        BuddyPose.SAD -> R.drawable.buddy_sad
        BuddyPose.LAB -> R.drawable.buddy_lab
    }

    val infiniteTransition = rememberInfiniteTransition(label = "buddy_bob")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (animateFloat) -6f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "buddy_y"
    )

    Surface(
        modifier = modifier
            .size(size)
            .graphicsLayer { translationY = offsetY }
            .shadow(8.dp, CircleShape),
        shape = CircleShape,
        color = WarmCream,
        border = BorderStroke(2.5.dp, PrimaryGreen.copy(alpha = 0.45f))
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = "شخصیت بادی",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun TopStatsBar(
    profile: UserProfile,
    onHeartsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = PureWhite,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, CardBorder),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatBadge(
                icon = Icons.Rounded.LocalFireDepartment,
                tint = StreakOrange,
                bgColor = Color(0xFFFFEDE0),
                valueText = "${PersianUtils.toPersianDigits(profile.currentStreak)} روز",
                label = "زنجیره"
            )
            StatBadge(
                icon = Icons.Rounded.Bolt,
                tint = PrimaryGreen,
                bgColor = LightGreen.copy(alpha = 0.55f),
                valueText = PersianUtils.formatNumber(profile.totalXp),
                label = "XP"
            )
            StatBadge(
                icon = Icons.Rounded.MonetizationOn,
                tint = RewardGold,
                bgColor = RewardGoldSoft,
                valueText = PersianUtils.formatNumber(profile.coins),
                label = "سکه"
            )
            StatBadge(
                icon = Icons.Rounded.Favorite,
                tint = HeartRed,
                bgColor = HeartRedSoft,
                valueText = "${PersianUtils.toPersianDigits(profile.hearts)}/${PersianUtils.toPersianDigits(profile.maxHearts)}",
                label = "جان",
                onClick = onHeartsClick
            )
        }
    }
}

@Composable
private fun StatBadge(
    icon: ImageVector,
    tint: Color,
    bgColor: Color,
    valueText: String,
    label: String,
    onClick: (() -> Unit)? = null
) {
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Row(
        modifier = clickMod
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = valueText,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = DeepForestGreen,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GamifiedPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = PrimaryGreen,
    shadowColor: Color = PrimaryGreenDark
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (enabled) shadowColor else Color(0xFFB8C2BA))
            .padding(bottom = 4.dp)
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = PureWhite,
                disabledContainerColor = Color(0xFFD2DBD4),
                disabledContentColor = TextSecondary
            ),
            contentPadding = PaddingValues(horizontal = 20.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun BuddySpeechCard(
    pose: BuddyPose,
    title: String,
    message: String,
    accentColor: Color = PrimaryGreen,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BuddyMascotAvatar(pose = pose, size = 72.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
    }
}
