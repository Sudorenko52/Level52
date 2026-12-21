package com.example.shared.components.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.Quest
import com.example.QuestStatus

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf

@Composable
fun QuestCard(
    quest: Quest,
    onClick: () -> Unit,
    isNew: Boolean = false
) {
    val progressPercent = (quest.currentValue / quest.targetValue.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val isCompleted = quest.status == QuestStatus.COMPLETED
    val isReady = quest.isReadyToComplete

    val entranceScale = remember { Animatable(if (isNew) 0.85f else 1f) }
    val entranceAlpha = remember { Animatable(if (isNew) 0f else 1f) }
    val entranceOffsetY = remember { Animatable(if (isNew) 15f else 0f) }
    val glowAlpha = remember { Animatable(if (isNew) 0.8f else 0f) }

    LaunchedEffect(isNew) {
        if (isNew) {
            launch {
                entranceScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium))
            }
            launch {
                entranceAlpha.animateTo(1f, tween(250))
            }
            launch {
                entranceOffsetY.animateTo(0f, tween(300))
            }
            delay(900)
            glowAlpha.animateTo(0f, tween(300))
        }
    }

    val cardBorderColor = when {
        isCompleted -> Color(0xFF10B981).copy(alpha = 0.3f)
        isReady -> Color(0xFF00F0FF).copy(alpha = 0.6f)
        else -> Color(0xFF334155).copy(alpha = 0.3f)
    }

    val cardContainerColor = when {
        isCompleted -> Color(0xFF10B981).copy(alpha = 0.05f)
        isReady -> Color(0xFF00F0FF).copy(alpha = 0.08f)
        else -> Color(0xFF1E293B).copy(alpha = 0.4f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = entranceScale.value
                scaleY = entranceScale.value
                alpha = entranceAlpha.value
                translationY = entranceOffsetY.value.dp.toPx()
            }
            .border(
                width = if (glowAlpha.value > 0f) (1.5 * glowAlpha.value).dp else if (isReady) 1.2.dp else 0.dp,
                brush = Brush.horizontalGradient(
                    if (isReady) listOf(Color(0xFF00F0FF), Color(0xFF8D6EFD))
                    else listOf(Color(0xFF8D6EFD).copy(alpha = glowAlpha.value), Color(0xFF00F0FF).copy(alpha = glowAlpha.value))
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = cardContainerColor
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = 1.dp,
            color = cardBorderColor
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    val progressTypeEnum = quest.progressTypeEnum
                    val icon = when (progressTypeEnum) {
                        com.example.QuestProgressType.TASKS -> Icons.Default.Assignment
                        com.example.QuestProgressType.HABITS -> Icons.Default.LocalFireDepartment
                        com.example.QuestProgressType.QUESTS -> Icons.Default.Shield
                        com.example.QuestProgressType.DAYS -> Icons.Default.CalendarToday
                        com.example.QuestProgressType.STREAK -> Icons.Default.Whatshot
                        com.example.QuestProgressType.FOCUS_TIME -> Icons.Default.Timer
                        com.example.QuestProgressType.QUANTITY -> Icons.Default.Numbers
                        com.example.QuestProgressType.MANUAL -> Icons.Default.TouchApp
                    }
                    val iconColor = when (progressTypeEnum) {
                        com.example.QuestProgressType.TASKS -> Color(0xFF38BDF8)
                        com.example.QuestProgressType.HABITS -> Color(0xFFF97316)
                        com.example.QuestProgressType.QUESTS -> Color(0xFFA78BFA)
                        com.example.QuestProgressType.DAYS -> Color(0xFF34D399)
                        com.example.QuestProgressType.STREAK -> Color(0xFFEF4444)
                        com.example.QuestProgressType.FOCUS_TIME -> Color(0xFFFBBF24)
                        com.example.QuestProgressType.QUANTITY -> Color(0xFF60A5FA)
                        com.example.QuestProgressType.MANUAL -> Color(0xFF94A3B8)
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(iconColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = progressTypeEnum.title,
                            tint = iconColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = quest.title,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (quest.description.isNotEmpty()) {
                            Text(
                                text = quest.description,
                                color = Color(0xFF9CA3AF),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        val characteristicAttr = quest.characteristic?.let { str ->
                            com.example.models.AttributeType.values().find {
                                it.id.equals(str, ignoreCase = true) ||
                                it.displayName.equals(str, ignoreCase = true) ||
                                it.name.equals(str, ignoreCase = true)
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (characteristicAttr != null) {
                                Row(
                                    modifier = Modifier
                                        .background(characteristicAttr.color.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                        .border(0.5.dp, characteristicAttr.color.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = characteristicAttr.emoji, fontSize = 10.sp)
                                    Text(
                                        text = "${characteristicAttr.displayName.uppercase()}",
                                        color = characteristicAttr.color,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (isReady) {
                                Row(
                                    modifier = Modifier
                                        .background(Color(0xFF00F0FF).copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                        .border(0.5.dp, Color(0xFF00F0FF).copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(text = "✨", fontSize = 10.sp)
                                    Text(
                                        text = "READY",
                                        color = Color(0xFF00F0FF),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "+${quest.xpReward} XP",
                        color = Color(0xFF8D6EFD),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        com.example.ui.components.MonarchCoin(
                            size = 13.dp,
                            glow = true
                        )
                        Text(
                            text = "+${quest.coinReward}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .background(Color(0xFF0F172A), CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressPercent)
                            .fillMaxHeight()
                            .background(
                                when {
                                    isCompleted -> Color(0xFF10B981)
                                    isReady -> Color(0xFF00F0FF)
                                    else -> Color(0xFF8D6EFD)
                                },
                                CircleShape
                            )
                    )
                }

                val unitSuffix = if (quest.displayUnit.isNotBlank()) " ${quest.displayUnit}" else ""
                Text(
                    text = when {
                        isCompleted -> "Completed"
                        isReady -> "Ready to Claim (${quest.currentValue.toInt()} / ${quest.targetValue.toInt()}$unitSuffix)"
                        else -> "${quest.currentValue.toInt()} / ${quest.targetValue.toInt()}$unitSuffix"
                    },
                    color = when {
                        isCompleted -> Color(0xFF10B981)
                        isReady -> Color(0xFF00F0FF)
                        else -> Color(0xFF9CA3AF)
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
