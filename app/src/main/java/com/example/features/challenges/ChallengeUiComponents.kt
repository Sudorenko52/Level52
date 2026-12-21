package com.example.features.challenges

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.ChallengeStrings
import com.example.localization.LanguageManager
import com.example.models.*
import com.example.services.challenges.ChallengeEngine
import com.example.ui.components.MonarchCoin
import com.example.utils.PlannerDateHelper
import java.text.SimpleDateFormat
import java.util.Locale

fun challengeIconVector(iconKey: String): ImageVector {
    return when (iconKey.lowercase(Locale.US)) {
        "snowflake", "seasonal" -> Icons.Default.AcUnit
        "fitness", "sport", "workout" -> Icons.Default.FitnessCenter
        "shield", "discipline" -> Icons.Default.Shield
        "check", "tasks", "productivity" -> Icons.Default.TaskAlt
        "book", "reading", "learning" -> Icons.Default.MenuBook
        "wallet", "finance", "wealth" -> Icons.Default.AccountBalanceWallet
        "timer", "focus" -> Icons.Default.Timer
        "flame", "streak" -> Icons.Default.LocalFireDepartment
        "heart", "health", "nutrition" -> Icons.Default.Favorite
        "water" -> Icons.Default.WaterDrop
        "spark", "skills" -> Icons.Default.AutoAwesome
        "sun", "lifestyle" -> Icons.Default.WbSunny
        "star", "custom" -> Icons.Default.Star
        "trophy" -> Icons.Default.EmojiEvents
        "sleep" -> Icons.Default.Bedtime
        "language" -> Icons.Default.Translate
        "phone" -> Icons.Default.PhoneAndroid
        "habits" -> Icons.Default.Checklist
        "review" -> Icons.Default.RateReview
        "no_sugar" -> Icons.Default.NoFood
        "no_fast_food" -> Icons.Default.Fastfood
        "lock" -> Icons.Default.Lock
        else -> Icons.Default.EmojiEvents
    }
}

fun formatChallengeDateRange(
    startIso: String,
    endIso: String,
    lang: AppLanguage = LanguageManager.currentLanguage.value
): String {
    val locale = if (lang == AppLanguage.UK) Locale("uk", "UA") else Locale.ENGLISH
    val fmt = SimpleDateFormat("MMM d", locale)
    val startCal = PlannerDateHelper.parseIsoToCalendar(startIso)
    val endCal = PlannerDateHelper.parseIsoToCalendar(endIso)
    if (startCal == null || endCal == null) return "$startIso — $endIso"
    return "${fmt.format(startCal.time)} — ${fmt.format(endCal.time)}"
}

fun statusBadgeColor(status: ChallengeStatus): Color {
    return when (status) {
        ChallengeStatus.NOT_STARTED -> Color(0xFF8D6EFD)
        ChallengeStatus.ACTIVE -> Color(0xFF00E5FF)
        ChallengeStatus.COMPLETED -> Color(0xFF10B981)
        ChallengeStatus.FAILED -> Color(0xFFEF4444)
        ChallengeStatus.UPCOMING -> Color(0xFFF59E0B)
        ChallengeStatus.CANCELLED -> Color(0xFF64748B)
    }
}

@Composable
fun ChallengeStatusPill(
    status: ChallengeStatus,
    modifier: Modifier = Modifier
) {
    val lang by LanguageManager.currentLanguage.collectAsState()
    val color = statusBadgeColor(status)
    val label = ChallengeStrings.statusBadgeLabel(status, lang)
    Box(
        modifier = modifier
            .wrapContentWidth(unbounded = false)
            .background(color.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeaturedChallengeHeroCard(
    challenge: Challenge,
    todayIso: String,
    onViewChallenge: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang by LanguageManager.currentLanguage.collectAsState()
    val accent = Color(challenge.accentColorHex)
    val dateRange = remember(challenge.startDate, challenge.endDate, lang) {
        formatChallengeDateRange(challenge.startDate, challenge.endDate, lang)
    }
    val totalDays = remember(challenge.startDate, challenge.endDate) {
        ChallengeEngine.daysBetweenInclusive(challenge.startDate, challenge.endDate)
    }
    val dayNum = remember(challenge.startDate, challenge.endDate, todayIso) {
        ChallengeEngine.currentDayNumber(challenge.startDate, challenge.endDate, todayIso)
    }
    val calendarRatio = remember(challenge.startDate, challenge.endDate, todayIso, challenge.status) {
        if (challenge.status == ChallengeStatus.COMPLETED) 1f
        else ChallengeEngine.calendarProgress(challenge.startDate, challenge.endDate, todayIso)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(22.dp), spotColor = accent.copy(alpha = 0.25f))
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onViewChallenge)
            .testTag("featured_challenge_hero_card"),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(accent.copy(alpha = 0.65f), Color(0xFF8D6EFD).copy(alpha = 0.35f)))
        ),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0E1A))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 216.dp)
        ) {
            if (challenge.coverImage == "img_winter_arc_banner") {
                Image(
                    painter = painterResource(id = R.drawable.img_winter_arc_banner),
                    contentDescription = challenge.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }

            // Atmospheric dark vignette for sharp typography readability
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xEE080A14),
                                Color(0xC80B0E1D),
                                Color(0x55080A14)
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x33000000),
                                Color(0xD9090B15)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(accent.copy(alpha = 0.22f), RoundedCornerShape(8.dp))
                                .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = ChallengeStrings.formatDaysUpper(challenge.durationDays, lang),
                                color = accent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF1A1D33).copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = dateRange,
                                color = Color(0xFFE2E8F0),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    if (challenge.status != ChallengeStatus.NOT_STARTED) {
                        ChallengeStatusPill(status = challenge.status)
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = challenge.title,
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = challenge.description,
                    color = Color(0xFFCBD5E1),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (challenge.status == ChallengeStatus.ACTIVE || challenge.status == ChallengeStatus.COMPLETED) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = ChallengeStrings.formatDaysProgressHeader(dayNum, totalDays, lang),
                                color = accent,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = ChallengeStrings.formatPercent1Decimal(calendarRatio),
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.testTag("featured_calendar_percent")
                            )
                        }
                        LinearProgressIndicator(
                            progress = { calendarRatio.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = accent,
                            trackColor = Color(0xFF1F233A)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (challenge.xpRewardTotal > 0) {
                            Text(
                                text = "+${challenge.xpRewardTotal} XP",
                                color = Color(0xFFA78BFA),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        if (challenge.coinRewardTotal > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                MonarchCoin(size = 13.dp, glow = true)
                                Text(
                                    text = "+${challenge.coinRewardTotal}",
                                    color = Color(0xFFFBBF24),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = onViewChallenge,
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .testTag("featured_view_challenge_button")
                    ) {
                        Text(
                            text = ChallengeStrings.viewChallenge(lang),
                            color = Color(0xFF060913),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFF060913),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Adaptive, vertical-text-proof Challenge Card for Discover & My Challenges.
 * Structure:
 *   Top Row: [Icon] [Title (weight 1f, maxLines 2, Ellipsis)] [Status / Join Pill (wrapContent, single-line)]
 *   Meta Row (full-width FlowRow): 30 DAYS • Category • Difficulty (never squeezed vertically!)
 *   Description (full-width, maxLines 2-3, Ellipsis)
 *   Optional live progress bar (for joined challenges)
 *   Rewards & linked modules footer (responsive FlowRow)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StandardChallengeCard(
    challenge: Challenge,
    todayIso: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang by LanguageManager.currentLanguage.collectAsState()
    val accent = Color(challenge.accentColorHex)
    val diffColor = Color(challenge.difficulty.colorHex)
    val remainingDays = remember(todayIso, challenge.endDate) {
        ChallengeEngine.remainingDaysInclusive(todayIso, challenge.endDate)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("challenge_card_${challenge.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
        border = BorderStroke(
            1.dp,
            if (challenge.status == ChallengeStatus.ACTIVE) accent.copy(alpha = 0.45f)
            else Color(0xFF202338)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(accent.copy(alpha = 0.08f), Color.Transparent)
                    )
                )
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Header Row: [Icon] [Title (weight 1f)] [Join / Status Pill (stable wrapContent)]
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(accent.copy(alpha = 0.16f), RoundedCornerShape(13.dp))
                        .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = challengeIconVector(challenge.icon),
                        contentDescription = challenge.title,
                        tint = accent,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = challenge.title,
                    color = Color.White,
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("challenge_card_title_${challenge.id}")
                )

                Spacer(modifier = Modifier.width(8.dp))

                ChallengeStatusPill(
                    status = challenge.status,
                    modifier = Modifier.testTag("challenge_card_status_${challenge.id}")
                )
            }

            // 2. Full-width horizontal Meta Row (Duration • Category • Difficulty) — NEVER squeezed vertically!
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("challenge_card_meta_${challenge.id}"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = ChallengeStrings.formatDaysUpper(challenge.durationDays, lang),
                    color = accent,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
                Text("•", color = Color(0xFF475569), fontSize = 11.5.sp, maxLines = 1, softWrap = false)
                Text(
                    text = ChallengeStrings.categoryLabel(challenge.category, lang),
                    color = Color(0xFF94A3B8),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false
                )
                Text("•", color = Color(0xFF475569), fontSize = 11.5.sp, maxLines = 1, softWrap = false)
                Text(
                    text = ChallengeStrings.difficultyLabel(challenge.difficulty, lang),
                    color = diffColor,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false
                )
            }

            // 3. Full-width Description (2-3 lines max, Ellipsis)
            Text(
                text = challenge.description,
                color = Color(0xFF9CA3AF),
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            // 4. Live Objective Progress Bar (for joined challenges)
            if (challenge.status == ChallengeStatus.ACTIVE ||
                challenge.status == ChallengeStatus.COMPLETED ||
                challenge.status == ChallengeStatus.FAILED
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val completedObj = challenge.objectives.count { it.completed }
                        val totalObj = challenge.objectives.size
                        val pctText = ChallengeStrings.formatPercent1Decimal(challenge.progress)
                        Text(
                            text = "${ChallengeStrings.progressLabel(lang)}: $pctText ($completedObj/$totalObj)",
                            color = Color(0xFFE2E8F0),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (challenge.status) {
                                ChallengeStatus.COMPLETED -> if (challenge.rewardClaimed) ChallengeStrings.rewardsClaimed(lang) else ChallengeStrings.claimRewards(lang)
                                ChallengeStatus.FAILED -> challenge.endDate
                                else -> ChallengeStrings.formatRemainingDays(remainingDays, lang)
                            },
                            color = when (challenge.status) {
                                ChallengeStatus.COMPLETED -> Color(0xFF34D399)
                                ChallengeStatus.FAILED -> Color(0xFFEF4444)
                                else -> Color(0xFF94A3B8)
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    LinearProgressIndicator(
                        progress = { challenge.progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (challenge.status == ChallengeStatus.FAILED) Color(0xFFEF4444) else accent,
                        trackColor = Color(0xFF1A1D30)
                    )
                }
            }

            // 5. Rewards & Source Modules Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (challenge.xpRewardTotal > 0) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF8D6EFD).copy(alpha = 0.14f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "+${challenge.xpRewardTotal} XP",
                                color = Color(0xFFA78BFA),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    if (challenge.coinRewardTotal > 0) {
                        Row(
                            modifier = Modifier
                                .background(Color(0xFFFBBF24).copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            MonarchCoin(size = 12.dp, glow = true)
                            Text(
                                text = "+${challenge.coinRewardTotal} ${ChallengeStrings.coinsWord(lang)}",
                                color = Color(0xFFFBBF24),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                val modulesText = challenge.objectives
                    .map { ChallengeStrings.sourceModuleLabel(it.sourceModule, lang) }
                    .distinct()
                    .take(2)
                    .joinToString(" • ")
                if (modulesText.isNotBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = modulesText,
                        color = Color(0xFF64748B),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Compact Home Screen Widget for the primary Active Challenge.
 */
@Composable
fun ActiveChallengeHomeCard(
    activeChallenge: Challenge?,
    todayIso: String,
    onOpenChallenge: (String) -> Unit,
    onExploreChallenges: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang by LanguageManager.currentLanguage.collectAsState()

    if (activeChallenge != null) {
        val accent = Color(activeChallenge.accentColorHex)
        val totalDays = remember(activeChallenge.startDate, activeChallenge.endDate) {
            ChallengeEngine.daysBetweenInclusive(activeChallenge.startDate, activeChallenge.endDate)
        }
        val dayNum = remember(activeChallenge.startDate, activeChallenge.endDate, todayIso) {
            ChallengeEngine.currentDayNumber(activeChallenge.startDate, activeChallenge.endDate, todayIso)
        }
        val remaining = remember(todayIso, activeChallenge.endDate) {
            ChallengeEngine.remainingDaysInclusive(todayIso, activeChallenge.endDate)
        }
        val calendarRatio = remember(activeChallenge.startDate, activeChallenge.endDate, todayIso) {
            ChallengeEngine.calendarProgress(activeChallenge.startDate, activeChallenge.endDate, todayIso)
        }

        Card(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onOpenChallenge(activeChallenge.id) }
                .testTag("home_active_challenge_card"),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.09f), Color.Transparent)))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(accent.copy(alpha = 0.16f), RoundedCornerShape(9.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = challengeIconVector(activeChallenge.icon),
                                contentDescription = activeChallenge.title,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ChallengeStrings.activeChallengeHomeLabel(lang),
                                color = accent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.7.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = activeChallenge.title,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "$dayNum / ${ChallengeStrings.formatDays(totalDays, lang)}",
                        color = Color(0xFFE2E8F0),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                LinearProgressIndicator(
                    progress = { calendarRatio.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = accent,
                    trackColor = Color(0xFF1D2034)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ChallengeStrings.formatRemainingDays(remaining, lang),
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${ChallengeStrings.formatPercent1Decimal(calendarRatio)} • ${ChallengeStrings.viewArrow(lang)}",
                        color = accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    } else {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onExploreChallenges)
                .testTag("home_explore_challenges_card"),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF23263E)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(Color(0xFF8D6EFD).copy(alpha = 0.16f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = ChallengeStrings.screenTitle(lang),
                            tint = Color(0xFF8D6EFD),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ChallengeStrings.noActiveChallengesHome(lang),
                            color = Color.White,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = ChallengeStrings.exploreChallenges(lang),
                            color = Color(0xFF00E5FF),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = ChallengeStrings.exploreChallenges(lang),
                    tint = Color(0xFF8D6EFD),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ChallengeCompletedDialog(
    challenge: Challenge,
    onClaimRewards: () -> Unit,
    onDismiss: () -> Unit
) {
    val lang by LanguageManager.currentLanguage.collectAsState()
    val accent = Color(challenge.accentColorHex)
    val scale = remember { Animatable(0.84f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .testTag("challenge_completed_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1120)),
            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(accent.copy(alpha = 0.18f), Color.Transparent)
                        )
                    )
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .background(accent.copy(alpha = 0.2f), CircleShape)
                        .border(2.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = ChallengeStrings.challengeCompletedTitle(lang),
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(36.dp)
                    )
                }

                Text(
                    text = ChallengeStrings.challengeCompletedTitle(lang),
                    color = accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.4.sp,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = challenge.title,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = ChallengeStrings.formatDaysProgressHeader(challenge.durationDays, challenge.durationDays, lang),
                    color = Color(0xFFCBD5E1),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF16192C), RoundedCornerShape(14.dp))
                        .border(1.dp, Color(0xFF252945), RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    challenge.rewards.forEach { reward ->
                        Text(
                            text = reward.displayBadgeText(),
                            color = when (reward.type) {
                                ChallengeRewardType.XP -> Color(0xFFA78BFA)
                                ChallengeRewardType.COINS -> Color(0xFFFBBF24)
                                ChallengeRewardType.TITLE -> Color(0xFF00E5FF)
                                ChallengeRewardType.BADGE -> Color(0xFF34D399)
                                ChallengeRewardType.SKILL_XP -> Color(0xFFF472B6)
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    onClick = onClaimRewards,
                    enabled = !challenge.rewardClaimed,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("claim_challenge_rewards_button")
                ) {
                    Text(
                        text = if (challenge.rewardClaimed) ChallengeStrings.rewardsClaimed(lang) else ChallengeStrings.claimRewards(lang),
                        color = Color(0xFF060913),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
