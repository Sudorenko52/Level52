package com.example.features.profile.skills

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.models.AttributeType
import com.example.models.Skill
import com.example.models.SkillCategory

@Composable
fun SkillsListScreen(
    skills: List<Skill>,
    currentLang: AppLanguage,
    onBack: () -> Unit,
    onSelectSkill: (Skill) -> Unit,
    onAddSkill: (
        nameEn: String,
        nameUk: String,
        category: SkillCategory,
        linkedAttribute: AttributeType,
        iconEmoji: String,
        descEn: String,
        descUk: String,
        colorHex: Long,
        categories: List<String>
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val isUk = currentLang == AppLanguage.UK
    val topSafePadding = com.example.ui.components.getTopSafePadding(14.dp)
    var searchQuery by remember { mutableStateOf("") }
    var isSearchExpanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(SkillCategory.ALL) }
    var showAddSkillDialog by remember { mutableStateOf(false) }

    BackHandler { onBack() }

    val categories = listOf(
        SkillCategory.ALL,
        SkillCategory.LIFE,
        SkillCategory.SPORT,
        SkillCategory.MIND,
        SkillCategory.KNOWLEDGE
    )

    val filteredSkills = remember(skills, searchQuery, selectedCategory, isUk) {
        skills.filter { skill ->
            val matchesCategory = (selectedCategory == SkillCategory.ALL) || (skill.category == selectedCategory)
            val name = skill.localizedName(isUk)
            val desc = skill.localizedDescription(isUk)
            val matchesQuery = searchQuery.isBlank() ||
                    name.contains(searchQuery, ignoreCase = true) ||
                    desc.contains(searchQuery, ignoreCase = true) ||
                    skill.tags.any { it.contains(searchQuery, ignoreCase = true) }
            matchesCategory && matchesQuery
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topSafePadding)
        ) {
            // Top Bar: Back Button, "Skills", Search Icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("skills_list_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Text(
                        text = if (isUk) "Навички" else "Skills",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { isSearchExpanded = !isSearchExpanded },
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("toggle_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    IconButton(
                        onClick = { showAddSkillDialog = true },
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("add_custom_skill_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Skill",
                            tint = Color(0xFFA855F7),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Expandable Search Field
            if (isSearchExpanded) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isUk) "Пошук навичок..." else "Search skills...",
                            color = Color(0xFF6B7280),
                            fontSize = 13.sp
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = Color(0xFF9CA3AF),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 13.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF8D6EFD),
                        unfocusedBorderColor = Color(0xFF262944),
                        focusedContainerColor = Color(0xFF141628),
                        unfocusedContainerColor = Color(0xFF141628)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Category Filter Pills: All, Life, Sport, Mind, Knowledge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    val isSelected = selectedCategory == category
                    Surface(
                        onClick = { selectedCategory = category },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) Color(0xFF7C3AED) else Color(0xFF10111F),
                        border = if (isSelected) null else BorderStroke(1.dp, Color(0xFF1E2138)),
                        modifier = Modifier.testTag("category_pill_${category.id}")
                    ) {
                        Text(
                            text = if (isUk) category.titleUk else category.titleEn,
                            color = if (isSelected) Color.White else Color(0xFF9CA3AF),
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Skills List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(filteredSkills, key = { it.id }) { skill ->
                    SkillListCard(
                        skill = skill,
                        isUk = isUk,
                        onClick = { onSelectSkill(skill) }
                    )
                }

                if (filteredSkills.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isUk) "Навичок не знайдено" else "No skills found",
                                color = Color(0xFF6B7280),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddSkillDialog) {
        AddSkillDialog(
            currentLang = currentLang,
            onDismiss = { showAddSkillDialog = false },
            onConfirm = { nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, categories ->
                onAddSkill(nEn, nUk, cat, attr, emoji, dEn, dUk, colorHex, categories)
            }
        )
    }
}

@Composable
fun SkillListCard(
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
            .testTag("skill_list_card_${skill.id}"),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0F101E),
        border = BorderStroke(1.dp, Color(0xFF1E2138))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Square rounded icon with colored container
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = skill.iconEmoji,
                    fontSize = 24.sp
                )
            }

            // Info column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = name,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lv. ${skill.level}",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${skill.currentXp} / ${skill.maxXp} XP",
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp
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
                            .fillMaxWidth(skill.progressFraction.coerceIn(0.05f, 1f))
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF7C3AED), Color(0xFFA855F7))
                                )
                            )
                    )
                }

                // Category Tag Pills below progress bar
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    val displayTags = if (skill.tags.isNotEmpty()) skill.tags else listOf(skill.category.titleEn)
                    displayTags.take(2).forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF1B1D30)
                        ) {
                            Text(
                                text = tag,
                                color = Color(0xFF9CA3AF),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Details",
                tint = Color(0xFF6B7280),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
