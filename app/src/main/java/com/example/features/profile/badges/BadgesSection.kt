package com.example.features.profile.badges

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppLanguage
import com.example.ui.components.MonarchCoin

data class BadgeItem(
    val id: String,
    val titleEn: String,
    val titleUk: String,
    val descEn: String,
    val descUk: String,
    val iconEmoji: String = "",
    val iconVector: ImageVector? = null,
    val accentColor: Color = Color(0xFFA855F7),
    val isCoinBadge: Boolean = false,
    val target: Int,
    val current: Int
)

@Composable
fun BadgesSection(
    unlockedBadges: List<String>,
    streak: Int = 1,
    coins: Int = 0,
    completedTasks: Int = 0,
    hasCompletedMainQuest: Boolean = false,
    currentLang: AppLanguage,
    onClaimBadge: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isUk = currentLang == AppLanguage.UK
    var showInfoDialog by remember { mutableStateOf(false) }

    val allBadges = listOf(
        BadgeItem(
            id = "first_step",
            titleEn = "First Step",
            titleUk = "Перший Крок",
            descEn = "Complete your first task",
            descUk = "Виконайте перше завдання",
            iconVector = Icons.Default.DirectionsRun,
            accentColor = Color(0xFFF59E0B),
            target = 1,
            current = if (completedTasks >= 1 || unlockedBadges.contains("first_step")) 1 else 0
        ),
        BadgeItem(
            id = "7_day_warrior",
            titleEn = "7-Day Warrior",
            titleUk = "Воїн 7 Днів",
            descEn = "Maintain a 7-day streak",
            descUk = "Утримайте серію з 7 днів",
            iconVector = Icons.Default.EventAvailable,
            accentColor = Color(0xFF38BDF8),
            target = 7,
            current = streak.coerceAtMost(7)
        ),
        BadgeItem(
            id = "coin_collector",
            titleEn = "Coin Collector",
            titleUk = "Збирач Монет",
            descEn = "Accumulate 100+ coins",
            descUk = "Накопичіть 100+ монет",
            accentColor = Color(0xFFF59E0B),
            isCoinBadge = true,
            target = 100,
            current = coins.coerceAtMost(100)
        ),
        BadgeItem(
            id = "main_quest_hero",
            titleEn = "Main Quest Hero",
            titleUk = "Герой Головного Квесту",
            descEn = "Complete a major quest",
            descUk = "Завершіть головний квест",
            iconVector = Icons.Default.WorkspacePremium,
            accentColor = Color(0xFFA855F7),
            target = 1,
            current = if (hasCompletedMainQuest || unlockedBadges.contains("main_quest_hero")) 1 else 0
        ),
        BadgeItem(
            id = "task_slayer",
            titleEn = "Task Slayer",
            titleUk = "Знищувач Завдань",
            descEn = "Complete 10 priority tasks",
            descUk = "Виконайте 10 завдань",
            iconVector = Icons.Default.Gavel,
            accentColor = Color(0xFFA855F7),
            target = 10,
            current = completedTasks.coerceAtMost(10)
        ),
        BadgeItem(
            id = "consistent",
            titleEn = "Consistent",
            titleUk = "Постійність",
            descEn = "Maintain a 30-day streak",
            descUk = "Утримайте серію з 30 днів",
            iconVector = Icons.Default.AllInclusive,
            accentColor = Color(0xFF38BDF8),
            target = 30,
            current = streak.coerceAtMost(30)
        )
    )

    fun isClaimed(id: String): Boolean = unlockedBadges.contains(id)
    val claimedCount = allBadges.count { isClaimed(it.id) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Section Header: ACHIEVEMENT BADGES ⓘ   X / 6 Unlocked
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.clickable { showInfoDialog = true }
            ) {
                Text(
                    text = if (isUk) "ЗНАЧКИ ДОСЯГНЕНЬ" else "ACHIEVEMENT BADGES",
                    color = Color(0xFFA855F7),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Badges info",
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(15.dp)
                )
            }

            Text(
                text = if (isUk) "$claimedCount / ${allBadges.size} Відкрито" else "$claimedCount / ${allBadges.size} Unlocked",
                color = Color(0xFFCBD5E1),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // 2-Column Grid of 6 Badges
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            allBadges.chunked(2).forEach { rowBadges ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowBadges.forEach { badge ->
                        val claimed = isClaimed(badge.id)
                        val isComplete = badge.current >= badge.target
                        val canClaim = isComplete && !claimed

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("badge_item_${badge.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF0B1220),
                            border = BorderStroke(
                                1.dp,
                                when {
                                    canClaim -> Color(0xFF8B3DFF)
                                    claimed -> Color(0xFF1A3A3A)
                                    else -> Color(0xFF1B263B)
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                // Circular Badge Icon
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    badge.accentColor.copy(alpha = if (claimed || canClaim) 0.28f else 0.14f),
                                                    Color(0xFF0E1526)
                                                )
                                            ),
                                            shape = CircleShape
                                        )
                                        .border(
                                            1.2.dp,
                                            when {
                                                canClaim -> Color(0xFFA855F7)
                                                claimed -> badge.accentColor.copy(alpha = 0.7f)
                                                else -> badge.accentColor.copy(alpha = 0.35f)
                                            },
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (badge.isCoinBadge) {
                                        MonarchCoin(size = 20.dp, glow = canClaim || claimed)
                                    } else if (badge.iconVector != null) {
                                        Icon(
                                            imageVector = badge.iconVector,
                                            contentDescription = null,
                                            tint = if (claimed || canClaim) badge.accentColor else badge.accentColor.copy(alpha = 0.75f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Text(
                                            text = badge.iconEmoji,
                                            fontSize = 15.sp
                                        )
                                    }
                                }

                                // Title
                                Text(
                                    text = if (isUk) badge.titleUk else badge.titleEn,
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                // Description
                                Text(
                                    text = if (isUk) badge.descUk else badge.descEn,
                                    color = Color(0xFF94A3B8),
                                    fontSize = 9.5.sp,
                                    textAlign = TextAlign.Center,
                                    minLines = 2,
                                    maxLines = 2,
                                    lineHeight = 11.5.sp
                                )

                                // Progress Text
                                Text(
                                    text = "${badge.current} / ${badge.target}",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                // Progress Bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(Color(0xFF131C31))
                                ) {
                                    val progressFraction = (badge.current.toFloat() / badge.target.toFloat()).coerceIn(0f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(if (claimed) 1f else progressFraction.coerceAtLeast(0.03f))
                                            .fillMaxHeight()
                                            .background(
                                                if (claimed) {
                                                    Brush.horizontalGradient(
                                                        listOf(Color(0xFF10B981), Color(0xFF34D399))
                                                    )
                                                } else {
                                                    Brush.horizontalGradient(
                                                        listOf(Color(0xFF8B3DFF), Color(0xFFA855F7))
                                                    )
                                                }
                                            )
                                    )
                                }

                                Spacer(modifier = Modifier.height(1.dp))

                                // Action / Status
                                if (claimed) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(26.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color(0xFF34D399),
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isUk) "Отримано" else "Claimed",
                                                color = Color(0xFF34D399),
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                } else if (canClaim) {
                                    Button(
                                        onClick = { onClaimBadge(badge.id) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF8B3DFF)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(26.dp)
                                            .testTag("claim_badge_${badge.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Bolt,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = if (isUk) "Забрати" else "Claim",
                                            color = Color.White,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(26.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "Locked",
                                            tint = Color(0xFF64748B),
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (rowBadges.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = {
                Text(
                    text = if (isUk) "Значки досягнень" else "Achievement Badges",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isUk) {
                        "Виконуйте завдання, підтримуйте щоденні серії та завершуйте квести, щоб розблокувати значки та отримати бонусні XP і монети."
                    } else {
                        "Complete tasks, keep up streaks, and finish major quests to unlock badges and claim bonus XP & coins."
                    },
                    color = Color(0xFFCBD5E1),
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text(
                        text = if (isUk) "Зрозуміло" else "Got it",
                        color = Color(0xFFA855F7),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            containerColor = Color(0xFF0C1220)
        )
    }
}
