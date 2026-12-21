package com.example.features.profile.skills

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppLanguage
import com.example.models.Skill

@Composable
fun SkillsOverviewSection(
    skills: List<Skill>,
    currentLang: AppLanguage,
    onViewAll: () -> Unit,
    onSelectSkill: (Skill) -> Unit,
    modifier: Modifier = Modifier
) {
    val isUk = currentLang == AppLanguage.UK

    // Take top 6 skills for the 2x3 overview grid
    val gridSkills = skills.take(6)

    // Sort skills by weekly progress or total XP for "Most Progress This Week"
    val topProgressSkills = skills.sortedByDescending { it.weeklyXp.takeIf { xp -> xp > 0 } ?: it.totalXp }.take(3)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Header: Skills Overview + View All >
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isUk) "Огляд навичок" else "Skills Overview",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .clickable { onViewAll() }
                    .padding(vertical = 4.dp, horizontal = 2.dp)
                    .testTag("view_all_skills_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isUk) "Всі навички ›" else "View All ›",
                    color = Color(0xFFA855F7),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // 2-Column by 3-Row Grid of Compact Skill Cards
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            gridSkills.chunked(2).forEach { rowPair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowPair.forEach { skill ->
                        Box(modifier = Modifier.weight(1f)) {
                            SkillOverviewCompactCard(
                                skill = skill,
                                isUk = isUk,
                                onClick = { onSelectSkill(skill) }
                            )
                        }
                    }
                    if (rowPair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Section: Most Progress This Week
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isUk) "Найбільший прогрес цього тижня" else "Most Progress This Week",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            topProgressSkills.forEachIndexed { index, skill ->
                WeeklyProgressRankCard(
                    rank = index + 1,
                    skill = skill,
                    isUk = isUk,
                    onClick = { onSelectSkill(skill) }
                )
            }
        }
    }
}

@Composable
fun SkillOverviewCompactCard(
    skill: Skill,
    isUk: Boolean,
    onClick: () -> Unit
) {
    val name = skill.localizedName(isUk)
    val color = skill.linkedAttribute.color

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("skill_overview_${skill.id}"),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF0F101E),
        border = BorderStroke(1.dp, Color(0xFF1E2138))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Square rounded icon with colored container
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(color.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = skill.iconEmoji,
                    fontSize = 20.sp
                )
            }

            // Info column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = name,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Lv. ${skill.level}",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )

                // Mini Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF1E2034))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(skill.progressFraction.coerceIn(0.05f, 1f))
                            .fillMaxHeight()
                            .background(color)
                    )
                }
            }
        }
    }
}

@Composable
fun WeeklyProgressRankCard(
    rank: Int,
    skill: Skill,
    isUk: Boolean,
    onClick: () -> Unit
) {
    val name = skill.localizedName(isUk)
    val badgeEmoji = when (rank) {
        1 -> "🥇"
        2 -> "🥈"
        3 -> "🥉"
        else -> "$rank"
    }

    val xpText = if (skill.weeklyXp > 0) "+${skill.weeklyXp} XP" else "+${skill.currentXp} XP"

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_progress_rank_$rank"),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF0F101E),
        border = BorderStroke(1.dp, Color(0xFF1E2138))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rank medal
            Text(
                text = badgeEmoji,
                fontSize = 22.sp
            )

            // Skill square icon
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(skill.linkedAttribute.color.copy(alpha = 0.2f), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = skill.iconEmoji, fontSize = 18.sp)
            }

            // Name and progress bar
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = name,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = xpText,
                        color = Color(0xFFA855F7),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF1E2034))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(skill.progressFraction.coerceIn(0.1f, 1f))
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF7C3AED), Color(0xFFA855F7))
                                )
                            )
                    )
                }
            }
        }
    }
}
