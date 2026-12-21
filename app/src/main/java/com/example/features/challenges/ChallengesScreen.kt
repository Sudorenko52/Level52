package com.example.features.challenges

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppLanguage
import com.example.localization.ChallengeStrings
import com.example.localization.LanguageManager
import com.example.models.*
import com.example.ui.components.getTopSafePadding
import com.example.utils.rememberCurrentLocalDateIso
import com.example.viewmodels.ChallengeUiState
import com.example.viewmodels.ChallengesMainTab
import com.example.viewmodels.MyChallengesFilter

@Composable
fun ChallengesScreen(
    uiState: ChallengeUiState,
    onBack: () -> Unit,
    onSelectTab: (ChallengesMainTab) -> Unit,
    onSelectCategory: (ChallengeCategory) -> Unit,
    onSelectMyFilter: (MyChallengesFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenChallenge: (String) -> Unit,
    onCreateChallenge: (
        title: String,
        description: String,
        icon: String,
        category: ChallengeCategory,
        difficulty: ChallengeDifficulty,
        startDateIso: String,
        endDateIso: String,
        objectives: List<ChallengeObjective>,
        rewards: List<ChallengeReward>,
        notificationsEnabled: Boolean
    ) -> Unit,
    onRefreshProgress: () -> Unit
) {
    val lang by LanguageManager.currentLanguage.collectAsState()
    val todayIso = rememberCurrentLocalDateIso()
    var searchExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(todayIso) {
        onRefreshProgress()
    }

    val topSafe = getTopSafePadding(8.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090A0F))
            .padding(top = topSafe)
            .testTag("challenges_screen")
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = Color(0xFF141626),
                    border = BorderStroke(1.dp, Color(0xFF23263E)),
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("challenges_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ChallengeStrings.screenTitle(lang),
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.3.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = ChallengeStrings.screenSubtitle(lang),
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = {
                        searchExpanded = !searchExpanded
                        if (!searchExpanded && uiState.searchQuery.isNotEmpty()) {
                            onSearchQueryChange("")
                        }
                    },
                    shape = CircleShape,
                    color = if (searchExpanded) Color(0xFF8D6EFD).copy(alpha = 0.22f) else Color(0xFF141626),
                    border = BorderStroke(
                        1.dp,
                        if (searchExpanded) Color(0xFF8D6EFD) else Color(0xFF23263E)
                    ),
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("challenges_search_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (searchExpanded) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = "Search Challenges",
                            tint = if (searchExpanded) Color(0xFFA78BFA) else Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Surface(
                    onClick = { onSelectTab(ChallengesMainTab.CREATE) },
                    shape = CircleShape,
                    color = Color(0xFF8D6EFD).copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, Color(0xFF8D6EFD).copy(alpha = 0.6f)),
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("challenges_create_shortcut")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Create Challenge",
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Expandable Search Bar
        AnimatedVisibility(visible = searchExpanded) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = ChallengeStrings.searchPlaceholder(lang),
                        color = Color(0xFF64748B),
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(18.dp))
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF00E5FF),
                    unfocusedBorderColor = Color(0xFF242740),
                    focusedContainerColor = Color(0xFF121423),
                    unfocusedContainerColor = Color(0xFF121423),
                    cursorColor = Color(0xFF00E5FF)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("challenges_search_input")
            )
        }

        // Top Navigation Tabs: DISCOVER | MY CHALLENGES | CREATE
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .background(Color(0xFF111322), RoundedCornerShape(14.dp))
                .border(1.dp, Color(0xFF20233A), RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ChallengesMainTab.entries.forEach { tab ->
                val selected = uiState.activeTab == tab
                val tag = when (tab) {
                    ChallengesMainTab.DISCOVER -> "challenges_tab_discover"
                    ChallengesMainTab.MY_CHALLENGES -> "challenges_tab_my"
                    ChallengesMainTab.CREATE -> "challenges_tab_create"
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            if (selected) {
                                Brush.horizontalGradient(listOf(Color(0xFF8D6EFD), Color(0xFF00D2FF)))
                            } else {
                                Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        )
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 10.dp, horizontal = 6.dp)
                        .testTag(tag),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ChallengeStrings.tabLabel(tab, lang),
                        color = if (selected) Color.White else Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Tab Body
        when (uiState.activeTab) {
            ChallengesMainTab.DISCOVER -> DiscoverTabContent(
                uiState = uiState,
                todayIso = todayIso,
                lang = lang,
                onSelectCategory = onSelectCategory,
                onOpenChallenge = onOpenChallenge
            )

            ChallengesMainTab.MY_CHALLENGES -> MyChallengesTabContent(
                uiState = uiState,
                todayIso = todayIso,
                lang = lang,
                onSelectFilter = onSelectMyFilter,
                onOpenChallenge = onOpenChallenge,
                onExploreChallenges = { onSelectTab(ChallengesMainTab.DISCOVER) }
            )

            ChallengesMainTab.CREATE -> CreateChallengeTabContent(
                todayIso = todayIso,
                onCreateChallenge = onCreateChallenge
            )
        }
    }
}

@Composable
private fun DiscoverTabContent(
    uiState: ChallengeUiState,
    todayIso: String,
    lang: AppLanguage,
    onSelectCategory: (ChallengeCategory) -> Unit,
    onOpenChallenge: (String) -> Unit
) {
    val query = uiState.searchQuery.trim()
    val matchesQuery: (Challenge) -> Boolean = { ch ->
        if (query.isBlank()) true
        else ch.title.contains(query, ignoreCase = true) ||
            ch.description.contains(query, ignoreCase = true) ||
            ch.category.displayName.contains(query, ignoreCase = true) ||
            ChallengeStrings.categoryLabel(ch.category, lang).contains(query, ignoreCase = true) ||
            ch.tags.any { it.contains(query, ignoreCase = true) }
    }

    val filteredFeatured = uiState.featuredChallenge?.takeIf { feat ->
        matchesQuery(feat) && (
            uiState.selectedCategory == ChallengeCategory.ALL ||
                feat.category == uiState.selectedCategory ||
                feat.tags.any { it.equals(uiState.selectedCategory.displayName, ignoreCase = true) }
            )
    }

    val filteredRecommended = remember(uiState.discoverChallenges, uiState.selectedCategory, query, lang) {
        uiState.discoverChallenges.filter { ch ->
            matchesQuery(ch) && (
                uiState.selectedCategory == ChallengeCategory.ALL ||
                    ch.category == uiState.selectedCategory ||
                    ch.tags.any { it.equals(uiState.selectedCategory.displayName, ignoreCase = true) }
                )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("challenges_discover_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Featured Winter Arc Hero Banner
        if (filteredFeatured != null) {
            item(key = "featured_hero") {
                FeaturedChallengeHeroCard(
                    challenge = filteredFeatured,
                    todayIso = todayIso,
                    onViewChallenge = { onOpenChallenge(filteredFeatured.id) }
                )
            }
        }

        // Categories Horizontal Filter Chips (clean scroll, no clipped chip text)
        item(key = "categories_row") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = ChallengeStrings.categoriesHeader(lang),
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("challenges_categories_row")
                ) {
                    items(ChallengeCategory.discoverFilterCategories) { cat ->
                        val selected = uiState.selectedCategory == cat
                        val accent = Color(cat.accentHex)
                        Box(
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) accent.copy(alpha = 0.22f) else Color(0xFF121423)
                                )
                                .border(
                                    1.dp,
                                    if (selected) accent else Color(0xFF22253C),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectCategory(cat) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("category_chip_${cat.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ChallengeStrings.categoryLabel(cat, lang),
                                color = if (selected) accent else Color(0xFFCBD5E1),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // Recommended Section Header (clean, no decorative trailing text)
        item(key = "recommended_header") {
            Text(
                text = ChallengeStrings.recommendedHeader(lang),
                color = Color(0xFF94A3B8),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (filteredRecommended.isEmpty() && filteredFeatured == null) {
            item(key = "empty_search") {
                ChallengeEmptyStateBox(
                    icon = Icons.Default.SearchOff,
                    title = ChallengeStrings.noChallengesFound(lang),
                    subtitle = ChallengeStrings.tryAnotherFilter(lang),
                    ctaLabel = ChallengeStrings.resetFilters(lang),
                    onCtaClick = { onSelectCategory(ChallengeCategory.ALL) }
                )
            }
        } else {
            items(filteredRecommended, key = { it.id }) { challenge ->
                StandardChallengeCard(
                    challenge = challenge,
                    todayIso = todayIso,
                    onClick = { onOpenChallenge(challenge.id) }
                )
            }
        }
    }
}

@Composable
private fun MyChallengesTabContent(
    uiState: ChallengeUiState,
    todayIso: String,
    lang: AppLanguage,
    onSelectFilter: (MyChallengesFilter) -> Unit,
    onOpenChallenge: (String) -> Unit,
    onExploreChallenges: () -> Unit
) {
    val query = uiState.searchQuery.trim()
    val filteredList = remember(uiState.userChallenges, uiState.myChallengesFilter, query) {
        uiState.userChallenges
            .filter { ch ->
                when (uiState.myChallengesFilter) {
                    MyChallengesFilter.ACTIVE -> ch.status == ChallengeStatus.ACTIVE
                    MyChallengesFilter.UPCOMING -> ch.status == ChallengeStatus.UPCOMING
                    MyChallengesFilter.COMPLETED -> ch.status == ChallengeStatus.COMPLETED
                    MyChallengesFilter.FAILED -> ch.status == ChallengeStatus.FAILED
                    MyChallengesFilter.HISTORY -> ch.status == ChallengeStatus.COMPLETED ||
                        ch.status == ChallengeStatus.FAILED ||
                        ch.status == ChallengeStatus.CANCELLED
                }
            }
            .filter { ch ->
                if (query.isBlank()) true
                else ch.title.contains(query, ignoreCase = true) ||
                    ch.description.contains(query, ignoreCase = true)
            }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("my_challenges_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 3-Column Dashboard Stats
        item(key = "dashboard_stats") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("challenges_dashboard_stats"),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashboardStatCard(
                    label = ChallengeStrings.activeStatLabel(lang),
                    value = uiState.dashboardStats.activeCount.toString(),
                    accent = Color(0xFF00E5FF),
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    label = ChallengeStrings.completedStatLabel(lang),
                    value = uiState.dashboardStats.totalCompletedCount.toString(),
                    accent = Color(0xFF10B981),
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    label = ChallengeStrings.streakStatLabel(lang),
                    value = "${uiState.dashboardStats.currentChallengeStreakDays}${if (lang == AppLanguage.UK) "д" else "d"}",
                    accent = Color(0xFFF97316),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Status Filter Row
        item(key = "my_filter_row") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(MyChallengesFilter.entries) { filter ->
                    val selected = uiState.myChallengesFilter == filter
                    Box(
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) Color(0xFF8D6EFD).copy(alpha = 0.22f) else Color(0xFF121423))
                            .border(1.dp, if (selected) Color(0xFF8D6EFD) else Color(0xFF22253C), RoundedCornerShape(12.dp))
                            .clickable { onSelectFilter(filter) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("my_filter_${filter.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ChallengeStrings.myFilterLabel(filter, lang),
                            color = if (selected) Color(0xFFC4B5FD) else Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        if (filteredList.isEmpty()) {
            item(key = "empty_my") {
                when {
                    uiState.userChallenges.isEmpty() -> ChallengeEmptyStateBox(
                        icon = Icons.Default.EmojiEvents,
                        title = ChallengeStrings.emptyMyChallengesTitle(lang),
                        subtitle = ChallengeStrings.emptyMyChallengesSubtitle(lang),
                        ctaLabel = ChallengeStrings.exploreChallenges(lang),
                        onCtaClick = onExploreChallenges
                    )
                    uiState.myChallengesFilter == MyChallengesFilter.COMPLETED -> ChallengeEmptyStateBox(
                        icon = Icons.Default.WorkspacePremium,
                        title = ChallengeStrings.emptyCompletedTitle(lang),
                        subtitle = ChallengeStrings.emptyCompletedSubtitle(lang),
                        ctaLabel = ChallengeStrings.exploreChallenges(lang),
                        onCtaClick = onExploreChallenges
                    )
                    else -> ChallengeEmptyStateBox(
                        icon = Icons.Default.FilterListOff,
                        title = ChallengeStrings.noChallengesFound(lang),
                        subtitle = ChallengeStrings.tryAnotherFilter(lang),
                        ctaLabel = ChallengeStrings.exploreChallenges(lang),
                        onCtaClick = onExploreChallenges
                    )
                }
            }
        } else {
            items(filteredList, key = { it.id }) { challenge ->
                StandardChallengeCard(
                    challenge = challenge,
                    todayIso = todayIso,
                    onClick = { onOpenChallenge(challenge.id) }
                )
            }
        }
    }
}

@Composable
private fun DashboardStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111322)),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.1f), Color.Transparent)))
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = value,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = label,
                color = accent,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ChallengeEmptyStateBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    ctaLabel: String,
    onCtaClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101220)),
        border = BorderStroke(1.dp, Color(0xFF202338)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(Color(0xFF8D6EFD).copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color(0xFFA78BFA), modifier = Modifier.size(28.dp))
            }
            Text(
                text = title,
                color = Color.White,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                color = Color(0xFF94A3B8),
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onCtaClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("empty_state_explore_button")
            ) {
                Text(ctaLabel, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    }
}
