package com.example.features.profile

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.AboutSubDialog
import com.example.CustomAvatar
import com.example.UserStats
import com.example.database.SettingsEntity
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalStrings
import com.example.shared.components.bottomsheet.BadgesDialog
import com.example.shared.components.bottomsheet.ChangeAvatarDialog
import com.example.shared.components.bottomsheet.SettingsSubDialog
import com.example.shared.components.bottomsheet.StartOverFullscreenDialog
import com.example.shared.components.bottomsheet.TitlesDialog

import com.example.models.AttributeType
import com.example.models.CharacterAttributeState
import com.example.models.Skill
import com.example.models.SkillCategory
import com.example.models.SkillTrainingRecord
import com.example.services.SkillManager
import com.example.features.profile.skills.SkillsSection
import com.example.features.profile.titles.TitlesSection
import com.example.features.profile.badges.BadgesSection

enum class ProfileSectionTab {
    STATS, SKILLS, TITLES, BADGES
}

@Composable
fun ProfileScreenContent(
    userStats: UserStats,
    settings: SettingsEntity? = null,
    attributes: Map<AttributeType, CharacterAttributeState> = emptyMap(),
    overallPower: Int = 0,
    skills: List<Skill> = emptyList(),
    skillTrainingHistory: Map<String, List<SkillTrainingRecord>> = emptyMap(),
    onUpdateSettings: (SettingsEntity) -> Unit = {},
    onUpdateAvatar: (Int) -> Unit = {},
    onUpdateCustomAvatar: (String) -> Unit = {},
    onUpdateTitle: (String) -> Unit = {},
    onUpdateName: (String) -> Unit = {},
    onTrainSkill: ((skillId: String, minutes: Int, xpEarned: Int, notes: String) -> Unit)? = null,
    onAddSkill: ((nameEn: String, nameUk: String, category: SkillCategory, linkedAttribute: AttributeType, iconEmoji: String, descEn: String, descUk: String, colorHex: Long, categories: List<String>) -> Unit)? = null,
    onAddSkillWithParent: ((nameEn: String, nameUk: String, category: SkillCategory, linkedAttribute: AttributeType, iconEmoji: String, descEn: String, descUk: String, colorHex: Long, categories: List<String>, parentSkillId: String?) -> Unit)? = null,
    onUpdateSkill: ((skillId: String, name: String, description: String, iconEmoji: String, colorHex: Long, categories: List<String>) -> Unit)? = null,
    onDeleteSkill: ((skillId: String) -> Unit)? = null,
    onClaimBadge: ((String) -> Unit)? = null,
    completedTasksCount: Int = 0,
    hasCompletedMainQuest: Boolean = false,
    onCharacterClick: () -> Unit = {},
    onAttributeClick: (AttributeType) -> Unit = {},
    onWealthClick: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    onResetAll: () -> Unit = {},
    initialTab: ProfileSectionTab = ProfileSectionTab.STATS,
    skillCoreIconOverride: String? = null
) {
    val topSafePadding = com.example.ui.components.getTopSafePadding(4.dp)
    val s = LocalStrings.current
    val currentLang = LocalAppLanguage.current
    val context = LocalContext.current

    var showEditNameDialog by remember { mutableStateOf(false) }
    var showSettingsMenu by remember { mutableStateOf(false) }
    var showChangeAvatarDialog by remember { mutableStateOf(false) }
    var showSkillCoreIconDialog by remember { mutableStateOf(false) }
    var showTitlesDialog by remember { mutableStateOf(false) }
    var showBadgesDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showStartOverConfirm by remember { mutableStateOf(false) }

    val skillManager = remember { SkillManager.getInstance(context) }
    val managerSkills by skillManager.skills.collectAsState()
    val effectiveSkills = if (skills.isNotEmpty()) skills else managerSkills
    val managerSkillCoreIcon by skillManager.skillCoreIcon.collectAsState()
    val effectiveSkillCoreIcon = skillCoreIconOverride ?: managerSkillCoreIcon

    var selectedSectionTab by remember { mutableStateOf(initialTab) }
    var showStatsInfoDialog by remember { mutableStateOf(false) }
    var viewingSkillDetail by remember { mutableStateOf<Skill?>(null) }
    var viewingAllSkillsList by remember { mutableStateOf(false) }

    val handleTrainSkill: (String, Int, Int, String) -> Unit = { id, mins, xp, notes ->
        if (onTrainSkill != null) {
            onTrainSkill(id, mins, xp, notes)
        } else {
            skillManager.trainSkill(id, mins, xp, notes)
        }
        // Update viewingSkillDetail if active
        viewingSkillDetail?.let { current ->
            if (current.id == id) {
                viewingSkillDetail = effectiveSkills.find { it.id == id } ?: current
            }
        }
    }
    val handleAddSkill: (String, String, SkillCategory, AttributeType, String, String, String, Long, List<String>) -> Unit = { nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, categories ->
        if (onAddSkill != null) {
            onAddSkill(nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, categories)
        } else {
            skillManager.addCustomSkill(nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, categories)
        }
    }
    val handleAddSkillWithParent: (String, String, SkillCategory, AttributeType, String, String, String, Long, List<String>, String?) -> Unit = { nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, categories, parentSkillId ->
        if (onAddSkillWithParent != null) {
            onAddSkillWithParent(nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, categories, parentSkillId)
        } else if (onAddSkill != null && parentSkillId == null) {
            onAddSkill(nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, categories)
        } else {
            skillManager.addCustomSkill(nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, categories, parentSkillId)
        }
    }
    val handleUpdateSkill: (String, String, String, String, Long, List<String>) -> Unit = { id, name, desc, emoji, colorHex, categories ->
        if (onUpdateSkill != null) {
            onUpdateSkill(id, name, desc, emoji, colorHex, categories)
        } else {
            skillManager.updateSkill(id, name, desc, emoji, colorHex, categories)
        }
    }
    val handleDeleteSkill: (String) -> Unit = { id ->
        if (onDeleteSkill != null) {
            onDeleteSkill(id)
        } else {
            skillManager.deleteSkill(id)
        }
        if (viewingSkillDetail?.id == id) {
            viewingSkillDetail = null
        }
    }

    if (viewingSkillDetail != null) {
        BackHandler { viewingSkillDetail = null }
    } else if (viewingAllSkillsList) {
        BackHandler { viewingAllSkillsList = false }
    } else if (showSettingsMenu) {
        BackHandler { showSettingsMenu = false }
    } else if (onBack != null) {
        BackHandler { onBack() }
    }

    // If viewing skill detail screen or all skills list screen, display dedicated screen overlays
    if (viewingSkillDetail != null) {
        val currentSkill = effectiveSkills.find { it.id == viewingSkillDetail?.id } ?: viewingSkillDetail!!
        val skillHistory = skillTrainingHistory[currentSkill.id].orEmpty()
        com.example.features.profile.skills.SkillDetailScreen(
            skill = currentSkill,
            trainingHistory = skillHistory,
            currentLang = currentLang,
            onBack = { viewingSkillDetail = null },
            onTrainSkill = { mins, xp, notes ->
                handleTrainSkill(currentSkill.id, mins, xp, notes)
            },
            onUpdateSkill = { name, desc, emoji, colorHex, categories ->
                handleUpdateSkill(currentSkill.id, name, desc, emoji, colorHex, categories)
            },
            onDeleteSkill = { handleDeleteSkill(currentSkill.id) }
        )
        return
    }

    if (viewingAllSkillsList) {
        com.example.features.profile.skills.SkillsListScreen(
            skills = effectiveSkills,
            currentLang = currentLang,
            onBack = { viewingAllSkillsList = false },
            onSelectSkill = { skill -> viewingSkillDetail = skill },
            onAddSkill = handleAddSkill
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF05070D))
    ) {
        val isSkillsTab = selectedSectionTab == ProfileSectionTab.SKILLS
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isSkillsTab) Modifier else Modifier.verticalScroll(rememberScrollState()))
                .padding(top = topSafePadding)
                .then(if (isSkillsTab) Modifier else Modifier.navigationBarsPadding().padding(bottom = 20.dp)),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: Back Button, Title, and Settings Icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(34.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("profile_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = if (currentLang == AppLanguage.UK) "Профіль" else "Profile",
                        color = Color(0xFFF8FAFC),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Settings Menu Button
                IconButton(
                    onClick = { showSettingsMenu = true },
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("profile_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = s.settings,
                        tint = Color(0xFFE2E8F0),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Unified Compact User Card (Avatar left; Nickname, Title, Lv+XP, Progress Bar right)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("profile_user_card"),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0B1220),
                border = BorderStroke(1.dp, Color(0xFF1F2B44))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar with subtle purple halo
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF8B3DFF).copy(alpha = 0.28f),
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            )
                            .clickable { showChangeAvatarDialog = true }
                            .testTag("profile_avatar_box"),
                        contentAlignment = Alignment.Center
                    ) {
                        AvatarView(
                            avatarId = userStats.avatarId,
                            size = 54.dp,
                            borderColor = Color(0xFFA855F7),
                            borderWidth = 2.dp,
                            customAvatarUri = userStats.customAvatarUri
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        // Nickname + purple edit pencil
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { showEditNameDialog = true }
                                .testTag("profile_edit_name_button")
                        ) {
                            Text(
                                text = userStats.name.ifEmpty { "Hunter" },
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit Nickname",
                                tint = Color(0xFFA855F7),
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        // Active Title synced with Titles tab: [ Hunter ]
                        val titleDisplay = if (userStats.selectedTitle.isNotEmpty()) {
                            userStats.selectedTitle.replace("「", "").replace("」", "").trim()
                        } else {
                            "Awakened"
                        }
                        Text(
                            text = "[ $titleDisplay ]",
                            color = Color(0xFFC4B5FD),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable {
                                selectedSectionTab = ProfileSectionTab.TITLES
                            }
                        )

                        Spacer(modifier = Modifier.height(1.dp))

                        // Level pill on left + XP text on right
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF7C3AED),
                                border = BorderStroke(1.dp, Color(0xFFA855F7))
                            ) {
                                Text(
                                    text = "Lv. ${userStats.level}",
                                    color = Color.White,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.5.dp)
                                )
                            }

                            val formattedXp = String.format("%,d", userStats.xp)
                            val formattedMaxXp = String.format("%,d", userStats.maxXp)
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                        append(formattedXp)
                                    }
                                    withStyle(SpanStyle(color = Color(0xFF94A3B8), fontWeight = FontWeight.Medium)) {
                                        append(" / $formattedMaxXp XP")
                                    }
                                },
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(1.dp))

                        // Horizontal XP Progress Bar inside User Card right column
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(2.5.dp))
                                .background(Color(0xFF131C31))
                        ) {
                            val xpProgress = if (userStats.maxXp > 0)
                                (userStats.xp.toFloat() / userStats.maxXp.toFloat()).coerceIn(0f, 1f)
                            else 0f

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(xpProgress.coerceAtLeast(0.03f))
                                    .fillMaxHeight()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(Color(0xFF8B3DFF), Color(0xFF38BDF8))
                                        )
                                    )
                            )
                        }
                    }
                }
            }

            // Section Switcher Tabs: Stats, Skills, Titles, Badges
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                ProfileSectionTabBar(
                    selectedTab = selectedSectionTab,
                    onTabSelected = { selectedSectionTab = it },
                    currentLang = currentLang
                )
            }

            // Tab Content with smooth fade + subtle directional slide
            AnimatedContent(
                targetState = selectedSectionTab,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    val slideShift: (Int) -> Int = { fullWidth -> (fullWidth * 0.05f).toInt() }
                    (fadeIn(
                        animationSpec = tween(
                            durationMillis = 220,
                            delayMillis = 30,
                            easing = FastOutSlowInEasing
                        )
                    ) + slideInHorizontally(
                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                        initialOffsetX = { if (forward) slideShift(it) else -slideShift(it) }
                    )).togetherWith(
                        fadeOut(
                            animationSpec = tween(durationMillis = 160, easing = FastOutLinearInEasing)
                        ) + slideOutHorizontally(
                            animationSpec = tween(durationMillis = 170, easing = FastOutLinearInEasing),
                            targetOffsetX = { if (forward) -slideShift(it) else slideShift(it) }
                        )
                    ).using(SizeTransform(clip = false))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isSkillsTab) Modifier.weight(1f, fill = true) else Modifier),
                label = "profile_tab_content_transition"
            ) { tab ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (tab == ProfileSectionTab.SKILLS) {
                                Modifier.fillMaxSize()
                            } else {
                                Modifier.padding(horizontal = 16.dp)
                            }
                        ),
                    verticalArrangement = if (tab == ProfileSectionTab.SKILLS) Arrangement.Top else Arrangement.spacedBy(12.dp)
                ) {
                    when (tab) {
                        ProfileSectionTab.STATS -> {
                            // Section Header: CHARACTER STATS ⓘ
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showStatsInfoDialog = true }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (currentLang == AppLanguage.UK) "ХАРАКТЕРИСТИКИ ПЕРСОНАЖА" else "CHARACTER STATS",
                                    color = Color(0xFFA855F7),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = "Character Stats info",
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(15.dp)
                                )
                            }

                            // 6 Attributes in a 2-column by 3-row compact grid
                            val orderedTypes = listOf(
                                AttributeType.STRENGTH,
                                AttributeType.INTELLIGENCE,
                                AttributeType.DISCIPLINE,
                                AttributeType.VITALITY,
                                AttributeType.WEALTH,
                                AttributeType.CHARISMA
                            )

                            orderedTypes.chunked(2).forEach { rowAttributes ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowAttributes.forEach { type ->
                                        val state = attributes[type] ?: CharacterAttributeState(type)
                                        Box(modifier = Modifier.weight(1f)) {
                                            ProfileAttributeCompactCard(
                                                state = state,
                                                currentLang = currentLang,
                                                onClick = { onAttributeClick(type) }
                                            )
                                        }
                                    }
                                    if (rowAttributes.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }

                            // Overall Power Card
                            ProfileOverallPowerCard(
                                power = overallPower,
                                currentLang = currentLang
                            )
                        }

                        ProfileSectionTab.SKILLS -> {
                            SkillsSection(
                                skills = effectiveSkills,
                                currentLang = currentLang,
                                onOpenSkillDetail = { skill -> viewingSkillDetail = skill },
                                onTrainSkill = handleTrainSkill,
                                onAddSkill = handleAddSkill,
                                onDeleteSkill = handleDeleteSkill,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = true),
                                userAvatarId = userStats.avatarId,
                                customAvatarUri = userStats.customAvatarUri,
                                skillCoreIcon = effectiveSkillCoreIcon,
                                onAddSkillWithParent = handleAddSkillWithParent
                            )
                        }

                        ProfileSectionTab.TITLES -> {
                            TitlesSection(
                                selectedTitle = userStats.selectedTitle,
                                unlockedTitles = userStats.unlockedTitles,
                                userLevel = userStats.level,
                                currentLang = currentLang,
                                onEquipTitle = onUpdateTitle
                            )
                        }

                        ProfileSectionTab.BADGES -> {
                            BadgesSection(
                                unlockedBadges = userStats.unlockedBadges,
                                streak = userStats.streak,
                                coins = userStats.coins,
                                completedTasks = completedTasksCount,
                                hasCompletedMainQuest = hasCompletedMainQuest,
                                currentLang = currentLang,
                                onClaimBadge = { badgeId -> onClaimBadge?.invoke(badgeId) }
                            )
                        }
                    }
                }
            }
            if (!isSkillsTab) {
                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        // Settings Menu Overlay (opened via ⚙️ icon in top-right of Profile)
        AnimatedVisibility(
            visible = showSettingsMenu,
            enter = fadeIn(tween(180)) + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut(tween(150)) + slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { showSettingsMenu = false }
                    ),
                contentAlignment = Alignment.BottomCenter
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { /* Consume clicks */ }
                        ),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F101C)),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    border = BorderStroke(1.dp, Color(0xFF262940))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        // Drag Indicator
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .size(40.dp, 4.dp)
                                .background(Color(0xFF383B56), CircleShape)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Header: Settings title and Close X button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    tint = Color(0xFFA78BFA),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = s.settings,
                                    color = Color.White,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Surface(
                                onClick = { showSettingsMenu = false },
                                shape = CircleShape,
                                color = Color(0xFF1E2034),
                                border = BorderStroke(1.dp, Color(0xFF2C2F4D)),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close",
                                        tint = Color(0xFFB4B9C8),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Settings Items list: Change Avatar, Titles, Badges, Settings, About, Start Over
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (currentLang == AppLanguage.UK) "Профіль / Зовнішній вигляд" else "Profile / Appearance",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.6.sp,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                            ProfileOptionItem(
                                icon = Icons.Default.Edit,
                                label = if (currentLang == AppLanguage.UK) "Змінити нікнейм" else "Edit Nickname",
                                onClick = {
                                    showSettingsMenu = false
                                    showEditNameDialog = true
                                }
                            )
                            ProfileOptionItem(
                                icon = Icons.Default.Photo,
                                label = if (currentLang == AppLanguage.UK) "Змінити аватар" else "Change Avatar",
                                onClick = {
                                    showSettingsMenu = false
                                    showChangeAvatarDialog = true
                                }
                            )
                            ProfileOptionItem(
                                icon = Icons.Default.AutoAwesome,
                                label = if (currentLang == AppLanguage.UK) "Іконка ядра навичок" else "Skill Core Icon",
                                trailingBadge = if (effectiveSkillCoreIcon.isNotBlank()) effectiveSkillCoreIcon else if (currentLang == AppLanguage.UK) "Аватар" else "Avatar",
                                modifier = Modifier.testTag("settings_skill_core_icon_button"),
                                onClick = {
                                    showSettingsMenu = false
                                    showSkillCoreIconDialog = true
                                }
                            )
                            ProfileOptionItem(
                                icon = Icons.Default.EmojiEvents,
                                label = if (currentLang == AppLanguage.UK) "Титули" else "Titles",
                                onClick = {
                                    showSettingsMenu = false
                                    selectedSectionTab = ProfileSectionTab.TITLES
                                }
                            )
                            ProfileOptionItem(
                                icon = Icons.Default.MilitaryTech,
                                label = if (currentLang == AppLanguage.UK) "Значки" else "Badges",
                                onClick = {
                                    showSettingsMenu = false
                                    selectedSectionTab = ProfileSectionTab.BADGES
                                }
                            )
                            ProfileOptionItem(
                                icon = Icons.Default.Tune,
                                label = if (currentLang == AppLanguage.UK) "Налаштування" else "Settings",
                                onClick = {
                                    showSettingsMenu = false
                                    showSettingsDialog = true
                                }
                            )
                            ProfileOptionItem(
                                icon = Icons.Default.Info,
                                label = if (currentLang == AppLanguage.UK) "Про додаток" else "About",
                                onClick = {
                                    showSettingsMenu = false
                                    showAboutDialog = true
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = Color(0xFF1E2038)
                            )
                            ProfileOptionItem(
                                icon = Icons.Default.Refresh,
                                label = if (currentLang == AppLanguage.UK) "Почати спочатку" else "Start Over",
                                textColor = Color(0xFFEF4444),
                                onClick = {
                                    showSettingsMenu = false
                                    showStartOverConfirm = true
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    // Dialogs for Settings items
    if (showChangeAvatarDialog) {
        ChangeAvatarDialog(
            selectedAvatarId = userStats.avatarId,
            customAvatarUri = userStats.customAvatarUri,
            onDismiss = { showChangeAvatarDialog = false },
            onSelect = {
                onUpdateAvatar(it)
                showChangeAvatarDialog = false
            },
            onSelectCustom = {
                onUpdateCustomAvatar(it)
                showChangeAvatarDialog = false
            }
        )
    }

    if (showSkillCoreIconDialog) {
        SkillCoreIconDialog(
            selectedIcon = effectiveSkillCoreIcon,
            userAvatarId = userStats.avatarId,
            customAvatarUri = userStats.customAvatarUri,
            currentLang = currentLang,
            onDismiss = { showSkillCoreIconDialog = false },
            onSelectIcon = { icon ->
                skillManager.setSkillCoreIcon(icon)
                showSkillCoreIconDialog = false
            }
        )
    }

    if (showTitlesDialog) {
        TitlesDialog(
            selectedTitle = userStats.selectedTitle,
            unlockedTitles = userStats.unlockedTitles,
            onDismiss = { showTitlesDialog = false },
            onEquip = {
                onUpdateTitle(it)
                showTitlesDialog = false
            }
        )
    }

    if (showBadgesDialog) {
        BadgesDialog(
            unlockedBadges = userStats.unlockedBadges,
            onDismiss = { showBadgesDialog = false }
        )
    }

    if (showSettingsDialog && settings != null) {
        SettingsSubDialog(
            settings = settings,
            onUpdateSettings = onUpdateSettings,
            onDismiss = { showSettingsDialog = false },
            skillCoreIcon = effectiveSkillCoreIcon,
            onOpenSkillCoreIconPicker = {
                showSettingsDialog = false
                showSkillCoreIconDialog = true
            }
        )
    }

    if (showAboutDialog) {
        AboutSubDialog(onDismiss = { showAboutDialog = false })
    }

    if (showStartOverConfirm) {
        StartOverFullscreenDialog(
            onDismiss = { showStartOverConfirm = false },
            onConfirm = {
                onResetAll()
                showStartOverConfirm = false
                Toast.makeText(
                    context,
                    if (currentLang == AppLanguage.UK) "Ваш прогрес успішно скинуто!" else "Your progress has been successfully reset. Welcome back!",
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }

    if (showStatsInfoDialog) {
        AlertDialog(
            onDismissRequest = { showStatsInfoDialog = false },
            title = {
                Text(
                    text = if (currentLang == AppLanguage.UK) "Характеристики персонажа" else "Character Stats",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (currentLang == AppLanguage.UK) {
                        "Кожна з 6 характеристик (Сила, Інтелект, Дисципліна, Життєва сила, Багатство, Харизма) зростає при виконанні відповідних завдань, звичок, квестів і тренувань навичок."
                    } else {
                        "Each of your 6 core attributes (Strength, Intelligence, Discipline, Vitality, Wealth, Charisma) levels up as you complete linked tasks, habits, quests, and skill sessions."
                    },
                    color = Color(0xFFCBD5E1),
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showStatsInfoDialog = false }) {
                    Text(
                        text = if (currentLang == AppLanguage.UK) "Зрозуміло" else "Got it",
                        color = Color(0xFFA855F7),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            containerColor = Color(0xFF0C1220)
        )
    }

    if (showEditNameDialog) {
        com.example.EditProfileNameDialog(
            currentName = userStats.name,
            onDismiss = { showEditNameDialog = false },
            onConfirm = { newName ->
                val trimmed = newName.trim()
                if (trimmed.isNotBlank()) {
                    onUpdateName(trimmed)
                    showEditNameDialog = false
                    Toast.makeText(
                        context,
                        if (currentLang == AppLanguage.UK) "Нікнейм успішно змінено!" else "Nickname updated successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        context,
                        if (currentLang == AppLanguage.UK) "Нікнейм не може бути порожнім" else "Nickname cannot be empty",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }
}

@Composable
fun AvatarView(
    avatarId: Int,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 60.dp,
    borderWidth: androidx.compose.ui.unit.Dp = 2.dp,
    borderColor: Color = Color(0xFF8D6EFD),
    customAvatarUri: String? = null
) {
    if (customAvatarUri != null && customAvatarUri.isNotEmpty()) {
        Box(
            modifier = modifier
                .size(size)
                .border(borderWidth, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = Color.DarkGray,
                modifier = Modifier.fillMaxSize()
            ) {
                coil.compose.AsyncImage(
                    model = customAvatarUri,
                    contentDescription = "User Photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            }
        }
    } else {
        val avatars = listOf(
            CustomAvatar(0, Icons.Default.Person, "Gamer", Color(0xFF6366F1), Color(0xFF3B82F6)),
            CustomAvatar(1, Icons.Default.Code, "Coder", Color(0xFF06B6D4), Color(0xFF0891B2)),
            CustomAvatar(2, Icons.Default.Whatshot, "Warrior", Color(0xFFF97316), Color(0xFFEA580C)),
            CustomAvatar(3, Icons.Default.FitnessCenter, "Athlete", Color(0xFF10B981), Color(0xFF059669)),
            CustomAvatar(4, Icons.Default.School, "Scholar", Color(0xFFEC4899), Color(0xFFD946EF)),
            CustomAvatar(5, Icons.Default.Star, "Champion", Color(0xFFF59E0B), Color(0xFFD97706)),
            CustomAvatar(6, Icons.Default.Favorite, "Guardian", Color(0xFFEF4444), Color(0xFFDC2626)),
            CustomAvatar(7, Icons.Default.Lightbulb, "Inventor", Color(0xFF14B8A6), Color(0xFF0D9488))
        )
        val avatar = avatars.getOrElse(avatarId) { avatars[0] }

        Box(
            modifier = modifier
                .size(size)
                .background(
                    brush = Brush.linearGradient(colors = listOf(avatar.startColor, avatar.endColor)),
                    shape = CircleShape
                )
                .border(borderWidth, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = avatar.icon,
                contentDescription = avatar.name,
                tint = Color.White,
                modifier = Modifier.size(size * 0.55f)
            )
        }
    }
}

@Composable
fun ProfileOptionItem(
    icon: ImageVector,
    label: String,
    textColor: Color = Color.White,
    trailingBadge: String? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (textColor == Color.White) Color(0xFF8D6EFD) else textColor,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = label,
                color = textColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )

            if (!trailingBadge.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1A1D33),
                    border = BorderStroke(1.dp, Color(0xFF33395C)),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = trailingBadge,
                        color = Color(0xFFE2E8F0),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF4B5563),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

private val SKILL_CORE_ICON_PRESETS = listOf(
    "⚔️", "🧠", "🔥", "⚡",
    "👑", "🛡️", "💎", "🐉",
    "🎯", "🌟", "🐺", "🧘"
)

@Composable
fun SkillCoreIconDialog(
    selectedIcon: String,
    userAvatarId: Int,
    customAvatarUri: String?,
    currentLang: AppLanguage,
    onDismiss: () -> Unit,
    onSelectIcon: (String) -> Unit
) {
    val isUk = currentLang == AppLanguage.UK
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F111E)),
            border = BorderStroke(1.dp, Color(0xFF282D49)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("skill_core_icon_dialog")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isUk) "Іконка ядра навичок" else "Skill Core Icon",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isUk) {
                                "Оберіть символ у центрі мережі навичок"
                            } else {
                                "Choose the center emblem shown inside Skill Network"
                            },
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF94A3B8)
                        )
                    }
                }

                // Option 1: Profile Avatar (mirrors current avatar)
                val isAvatarSelected = selectedIcon.isBlank()
                Surface(
                    onClick = { onSelectIcon("") },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isAvatarSelected) Color(0xFF1F163D) else Color(0xFF131728),
                    border = BorderStroke(
                        width = if (isAvatarSelected) 1.5.dp else 1.dp,
                        color = if (isAvatarSelected) Color(0xFFA855F7) else Color(0xFF262C46)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("skill_core_option_avatar")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AvatarView(
                            avatarId = userAvatarId,
                            customAvatarUri = customAvatarUri,
                            size = 38.dp,
                            borderWidth = 1.5.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isUk) "Аватар профілю" else "Profile Avatar",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isUk) "Використовувати поточний аватар" else "Use your active profile avatar",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                        if (isAvatarSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFFA855F7),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Option Grid: RPG Symbols
                SKILL_CORE_ICON_PRESETS.chunked(4).forEach { rowIcons ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowIcons.forEach { emoji ->
                            val isSelected = selectedIcon == emoji
                            Surface(
                                onClick = { onSelectIcon(emoji) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) Color(0xFF231747) else Color(0xFF131728),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) Color(0xFFA855F7) else Color(0xFF262C46)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("skill_core_option_$emoji")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = emoji, fontSize = 24.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileAttributeCompactCard(
    state: CharacterAttributeState,
    currentLang: AppLanguage,
    onClick: () -> Unit
) {
    val localizedName = when (state.type) {
        AttributeType.STRENGTH -> if (currentLang == AppLanguage.UK) "Сила" else "Strength"
        AttributeType.INTELLIGENCE -> if (currentLang == AppLanguage.UK) "Інтелект" else "Intelligence"
        AttributeType.DISCIPLINE -> if (currentLang == AppLanguage.UK) "Дисципліна" else "Discipline"
        AttributeType.VITALITY -> if (currentLang == AppLanguage.UK) "Життєва сила" else "Vitality"
        AttributeType.WEALTH -> if (currentLang == AppLanguage.UK) "Багатство" else "Wealth"
        AttributeType.CHARISMA -> if (currentLang == AppLanguage.UK) "Харизма" else "Charisma"
    }

    val (attrIcon, attrColor) = when (state.type) {
        AttributeType.STRENGTH -> Pair(Icons.Default.FitnessCenter, Color(0xFFEF4444))
        AttributeType.INTELLIGENCE -> Pair(Icons.Default.Psychology, Color(0xFF38BDF8))
        AttributeType.DISCIPLINE -> Pair(Icons.Default.Adjust, Color(0xFFF59E0B))
        AttributeType.VITALITY -> Pair(Icons.Default.Favorite, Color(0xFF10B981))
        AttributeType.WEALTH -> Pair(Icons.Default.MonetizationOn, Color(0xFFF97316))
        AttributeType.CHARISMA -> Pair(Icons.Default.AutoAwesome, Color(0xFFA855F7))
    }

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_attribute_${state.type.id}"),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF0B1220),
        border = BorderStroke(1.dp, Color(0xFF1B263B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Header: Soft glowing icon (no boxy outline) & dark Lv. pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(attrColor.copy(alpha = 0.28f), Color.Transparent)
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = attrIcon,
                        contentDescription = localizedName,
                        tint = attrColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF131B2E),
                    border = BorderStroke(1.dp, Color(0xFF28354F))
                ) {
                    Text(
                        text = "Lv. ${state.level}",
                        color = Color(0xFFF1F5F9),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            // Name with right chevron
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = localizedName,
                    color = Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Details",
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(16.dp)
                )
            }

            // Single-line XP text: "420 / 1,000 XP"
            val curXp = String.format("%,d", state.currentXp)
            val maxXp = String.format("%,d", state.maxXp)
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color(0xFFE2E8F0), fontWeight = FontWeight.SemiBold)) {
                        append(curXp)
                    }
                    withStyle(SpanStyle(color = Color(0xFF64748B), fontWeight = FontWeight.Medium)) {
                        append(" / $maxXp XP")
                    }
                },
                fontSize = 11.sp
            )

            // Thin colored progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF131C31))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(state.progressFraction.coerceIn(0.03f, 1f))
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    attrColor.copy(alpha = 0.7f),
                                    attrColor
                                )
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun ProfileOverallPowerCard(
    power: Int,
    currentLang: AppLanguage
) {
    val isUk = currentLang == AppLanguage.UK
    var showInfoDialog by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_overall_power_card"),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0B1020),
        border = BorderStroke(1.dp, Color(0xFF5B35B5))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 104.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF14112B),
                            Color(0xFF0B1020),
                            Color(0xFF181134)
                        )
                    )
                )
        ) {
            // Subtle dark decorative hunter silhouette on the right side
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(120.dp)
                    .height(104.dp)
            ) {
                val w = size.width
                val h = size.height

                // Faint dark purple aura behind silhouette
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF8B3DFF).copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.62f, h * 0.55f),
                        radius = h * 0.65f
                    ),
                    center = Offset(w * 0.62f, h * 0.55f),
                    radius = h * 0.65f
                )

                // Dark understated hunter shoulders & collar silhouette
                val body = Path().apply {
                    moveTo(w * 0.24f, h)
                    lineTo(w * 0.34f, h * 0.64f)
                    lineTo(w * 0.48f, h * 0.54f)
                    lineTo(w * 0.72f, h * 0.54f)
                    lineTo(w * 0.88f, h * 0.66f)
                    lineTo(w * 0.96f, h)
                    close()
                }
                drawPath(body, color = Color(0xFF080A16).copy(alpha = 0.92f))
                drawPath(
                    body,
                    color = Color(0xFF7C3AED).copy(alpha = 0.28f),
                    style = Stroke(width = 1.5f)
                )

                // Hunter head silhouette
                drawCircle(
                    color = Color(0xFF080A16).copy(alpha = 0.95f),
                    radius = h * 0.165f,
                    center = Offset(w * 0.60f, h * 0.36f)
                )
                drawCircle(
                    color = Color(0xFF7C3AED).copy(alpha = 0.28f),
                    radius = h * 0.165f,
                    center = Offset(w * 0.60f, h * 0.36f),
                    style = Stroke(width = 1.2f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Glowing crossed swords emblem
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF8B3DFF).copy(alpha = 0.32f),
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(34.dp)) {
                            val s = size.width
                            // Blade 1 (bottom-left to top-right)
                            drawLine(
                                color = Color(0xFFC084FC),
                                start = Offset(s * 0.18f, s * 0.82f),
                                end = Offset(s * 0.84f, s * 0.16f),
                                strokeWidth = 5f,
                                cap = StrokeCap.Round
                            )
                            // Guard 1
                            drawLine(
                                color = Color(0xFF8B3DFF),
                                start = Offset(s * 0.22f, s * 0.62f),
                                end = Offset(s * 0.38f, s * 0.78f),
                                strokeWidth = 4.5f,
                                cap = StrokeCap.Round
                            )
                            // Blade 2 (bottom-right to top-left)
                            drawLine(
                                color = Color(0xFFE9D5FF),
                                start = Offset(s * 0.82f, s * 0.82f),
                                end = Offset(s * 0.16f, s * 0.16f),
                                strokeWidth = 5f,
                                cap = StrokeCap.Round
                            )
                            // Guard 2
                            drawLine(
                                color = Color(0xFF8B3DFF),
                                start = Offset(s * 0.78f, s * 0.62f),
                                end = Offset(s * 0.62f, s * 0.78f),
                                strokeWidth = 4.5f,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Center: Overall Power label + big number
                    Column(
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.clickable { showInfoDialog = true }
                        ) {
                            Text(
                                text = if (isUk) "Загальна Сила" else "Overall Power",
                                color = Color(0xFFCBD5E1),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "Power Info",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        val formattedPower = String.format("%,d", power)
                        Text(
                            text = formattedPower,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                // Bottom progress bar spanning left 74% before the silhouette
                val powerFraction = (power.toFloat() / 6000f).coerceIn(0.15f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF131C31))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(powerFraction)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF8B3DFF),
                                        Color(0xFF38BDF8)
                                    )
                                )
                            )
                    )
                }
            }
        }
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = {
                Text(
                    text = if (isUk) "Загальна Сила" else "Overall Power",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isUk) {
                        "Загальна сила розраховується як синтез усіх 6 характеристик (Сила, Інтелект, Дисципліна, Життєва сила, Багатство, Харизма) та поточного рівня вашого персонажа."
                    } else {
                        "Overall Power is calculated dynamically from all 6 character attributes (Strength, Intelligence, Discipline, Vitality, Wealth, Charisma) and their accumulated XP."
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

@Composable
fun ProfileSectionTabBar(
    selectedTab: ProfileSectionTab,
    onTabSelected: (ProfileSectionTab) -> Unit,
    currentLang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val isUk = currentLang == AppLanguage.UK
    val tabs = ProfileSectionTab.values()
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
    val tabSpacing = 8.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .testTag("profile_section_tab_bar")
    ) {
        val tabWidth = ((maxWidth - tabSpacing * (tabs.size - 1)) / tabs.size).coerceAtLeast(0.dp)
        val indicatorOffsetX by animateDpAsState(
            targetValue = (tabWidth + tabSpacing) * selectedIndex,
            animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
            label = "profile_tab_indicator_offset"
        )

        // 1. Static dark tab slots (keeps bar geometry fixed without flicker)
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(tabSpacing)
        ) {
            tabs.forEach { _ ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0B1220))
                        .border(1.dp, Color(0xFF1B263B), RoundedCornerShape(10.dp))
                )
            }
        }

        // 2. Single physical purple active indicator gliding smoothly between tabs
        Box(
            modifier = Modifier
                .offset(x = indicatorOffsetX)
                .width(tabWidth)
                .fillMaxHeight()
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(10.dp),
                    spotColor = Color(0xFF8B3DFF),
                    ambientColor = Color(0xFF8B3DFF)
                )
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF8B3DFF))
                .border(1.dp, Color(0xFFC084FC), RoundedCornerShape(10.dp))
                .testTag("profile_tab_active_indicator")
        )

        // 3. Interactive tab icons & labels above the sliding pill
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(tabSpacing)
        ) {
            tabs.forEach { tab ->
                val isSelected = selectedTab == tab
                val title = when (tab) {
                    ProfileSectionTab.STATS -> if (isUk) "Стати" else "Stats"
                    ProfileSectionTab.SKILLS -> if (isUk) "Навички" else "Skills"
                    ProfileSectionTab.TITLES -> if (isUk) "Титули" else "Titles"
                    ProfileSectionTab.BADGES -> if (isUk) "Значки" else "Badges"
                }
                val icon = when (tab) {
                    ProfileSectionTab.STATS -> Icons.Default.BarChart
                    ProfileSectionTab.SKILLS -> Icons.Default.Bolt
                    ProfileSectionTab.TITLES -> Icons.Default.EmojiEvents
                    ProfileSectionTab.BADGES -> Icons.Default.Shield
                }
                val testTag = when (tab) {
                    ProfileSectionTab.STATS -> "profile_tab_stats"
                    ProfileSectionTab.SKILLS -> "profile_tab_skills"
                    ProfileSectionTab.TITLES -> "profile_tab_titles"
                    ProfileSectionTab.BADGES -> "profile_tab_badges"
                }
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White else Color(0xFFCBD5E1),
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                    label = "profile_tab_color_$testTag"
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 4.dp)
                        .testTag(testTag),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = contentColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = title,
                        color = contentColor,
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}


