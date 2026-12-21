package com.example

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.features.profile.ProfileScreenContent
import com.example.features.profile.ProfileSectionTab
import com.example.features.profile.skills.SKILL_MAP_DEFAULT_ZOOM
import com.example.features.profile.skills.SKILL_MAP_MAX_ZOOM
import com.example.features.profile.skills.SKILL_MAP_MIN_ZOOM
import com.example.features.profile.skills.SKILL_MAP_NODE_HEIGHT_DP
import com.example.features.profile.skills.SKILL_MAP_NODE_WIDTH_DP
import com.example.features.profile.skills.SkillDetailScreen
import com.example.features.profile.skills.SkillMapNodePlacement
import com.example.features.profile.skills.clampSkillMapPan
import com.example.features.profile.skills.computeSkillMapGraph
import com.example.localization.AppLanguage
import com.example.models.AttributeType
import com.example.models.CharacterAttributeState
import com.example.models.Skill
import com.example.models.SkillCategory
import com.example.models.SkillTrainingRecord
import com.example.navigation.Routes
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class ProfileScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleUserStats = UserStats(
        name = "Hunter",
        level = 32,
        xp = 1240,
        maxXp = 2500,
        totalXp = 48500,
        coins = 650,
        streak = 12,
        avatarId = 0,
        selectedTitle = "「Hunter」",
        unlockedTitles = listOf("「Awakened」", "「Hunter」"),
        unlockedBadges = listOf("first_step", "7_day_warrior")
    )

    private val sampleAttributes = mapOf(
        AttributeType.STRENGTH to CharacterAttributeState(AttributeType.STRENGTH, 8, 420, 1000),
        AttributeType.INTELLIGENCE to CharacterAttributeState(AttributeType.INTELLIGENCE, 9, 680, 1000),
        AttributeType.DISCIPLINE to CharacterAttributeState(AttributeType.DISCIPLINE, 7, 350, 1000),
        AttributeType.VITALITY to CharacterAttributeState(AttributeType.VITALITY, 8, 520, 1000),
        AttributeType.WEALTH to CharacterAttributeState(AttributeType.WEALTH, 6, 240, 1000),
        AttributeType.CHARISMA to CharacterAttributeState(AttributeType.CHARISMA, 7, 410, 1000)
    )

    private val sampleSkills = listOf(
        Skill(
            id = "workouts",
            nameEn = "Workouts",
            nameUk = "Тренування",
            level = 8,
            currentXp = 420,
            maxXp = 1000,
            category = SkillCategory.SPORT,
            linkedAttribute = AttributeType.STRENGTH,
            iconEmoji = "💪",
            tags = listOf("Sport", "Health"),
            colorHex = 0xFF8B3DFFL
        ),
        Skill(
            id = "cooking",
            nameEn = "Cooking",
            nameUk = "Кулінарія",
            level = 6,
            currentXp = 320,
            maxXp = 400,
            totalXp = 1520,
            practiceSessionsCount = 14,
            currentStreak = 3,
            bestStreak = 7,
            descriptionEn = "Daily meal prep, healthy recipes & knife control",
            category = SkillCategory.LIFE,
            linkedAttribute = AttributeType.VITALITY,
            iconEmoji = "👨‍🍳",
            tags = listOf("Life", "Health"),
            colorHex = 0xFFF59E0BL
        ),
        Skill(
            id = "programming",
            nameEn = "Programming",
            nameUk = "Програмування",
            level = 10,
            currentXp = 820,
            maxXp = 1500,
            category = SkillCategory.CAREER,
            linkedAttribute = AttributeType.INTELLIGENCE,
            iconEmoji = "💻",
            tags = listOf("Career", "Knowledge"),
            colorHex = 0xFF38BDF8L
        ),
        Skill(
            id = "czech_language",
            nameEn = "Czech Language",
            nameUk = "Чеська мова",
            level = 5,
            currentXp = 180,
            maxXp = 500,
            category = SkillCategory.KNOWLEDGE,
            linkedAttribute = AttributeType.INTELLIGENCE,
            iconEmoji = "🇨🇿",
            tags = listOf("Knowledge", "Language"),
            colorHex = 0xFFEC4899L
        ),
        Skill(
            id = "english_language",
            nameEn = "English Language",
            nameUk = "Англійська мова",
            level = 6,
            currentXp = 260,
            maxXp = 1000,
            category = SkillCategory.KNOWLEDGE,
            linkedAttribute = AttributeType.CHARISMA,
            iconEmoji = "🇬🇧",
            tags = listOf("Knowledge", "Language"),
            colorHex = 0xFF6366F1L
        ),
        Skill(
            id = "reading",
            nameEn = "Reading",
            nameUk = "Читання",
            level = 7,
            currentXp = 340,
            maxXp = 1000,
            category = SkillCategory.MIND,
            linkedAttribute = AttributeType.INTELLIGENCE,
            iconEmoji = "📖",
            tags = listOf("Mind", "Knowledge"),
            colorHex = 0xFFA855F7L
        )
    )

    @Composable
    private fun ProfileFullScreenPreview(
        tab: ProfileSectionTab,
        skillsOverride: List<Skill> = sampleSkills,
        coreIconOverride: String? = null
    ) {
        MyApplicationTheme {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFF05070D))) {
                ProfileScreenContent(
                    userStats = sampleUserStats,
                    attributes = sampleAttributes,
                    overallPower = 4860,
                    skills = skillsOverride,
                    completedTasksCount = 37,
                    hasCompletedMainQuest = true,
                    onBack = {},
                    initialTab = tab,
                    skillCoreIconOverride = coreIconOverride
                )
            }
        }
    }

    @Test
    fun profile_tab_stats_screenshot() {
        composeTestRule.setContent { ProfileFullScreenPreview(ProfileSectionTab.STATS) }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/profile_stats.png")
    }

    @Test
    fun profile_tab_skills_screenshot() {
        composeTestRule.setContent { ProfileFullScreenPreview(ProfileSectionTab.SKILLS) }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/profile_skills.png")
    }

    @Test
    fun profile_tab_skills_diamond_screenshot() {
        val fourSkills = listOf(
            sampleSkills[0].copy(currentXp = 240, maxXp = 500, level = 8),
            sampleSkills[2].copy(currentXp = 300, maxXp = 500, level = 5),
            sampleSkills[1].copy(currentXp = 320, maxXp = 400, level = 6),
            sampleSkills[3].copy(currentXp = 180, maxXp = 400, level = 4, colorHex = 0xFFEC4899L)
        )
        composeTestRule.setContent {
            ProfileFullScreenPreview(
                tab = ProfileSectionTab.SKILLS,
                skillsOverride = fourSkills
            )
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/profile_skills_diamond.png")
    }

    @Test
    fun profile_tab_skills_core_icon_and_many_screenshot() {
        val eightSkills = sampleSkills + listOf(
            Skill(
                id = "boxing",
                nameEn = "Boxing",
                nameUk = "Бокс",
                level = 4,
                currentXp = 220,
                maxXp = 300,
                category = SkillCategory.SPORT,
                linkedAttribute = AttributeType.STRENGTH,
                iconEmoji = "🥊",
                colorHex = 0xFFEF4444L,
                parentSkillId = "workouts"
            ),
            Skill(
                id = "finance",
                nameEn = "Finance",
                nameUk = "Фінанси",
                level = 3,
                currentXp = 140,
                maxXp = 300,
                category = SkillCategory.CAREER,
                linkedAttribute = AttributeType.WEALTH,
                iconEmoji = "📈",
                colorHex = 0xFF10B981L,
                parentSkillId = "programming"
            )
        )
        composeTestRule.setContent {
            ProfileFullScreenPreview(
                tab = ProfileSectionTab.SKILLS,
                skillsOverride = eightSkills,
                coreIconOverride = "⚔️"
            )
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/profile_skills_8_core.png")
    }

    @Test
    fun profile_tab_titles_screenshot() {
        composeTestRule.setContent { ProfileFullScreenPreview(ProfileSectionTab.TITLES) }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/profile_titles.png")
    }

    @Test
    fun profile_tab_badges_screenshot() {
        composeTestRule.setContent { ProfileFullScreenPreview(ProfileSectionTab.BADGES) }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/profile_badges.png")
    }

    @Test
    fun skill_detail_screenshot() {
        val now = System.currentTimeMillis()
        val workoutsSkill = sampleSkills[0].copy(
            level = 8,
            currentXp = 240,
            maxXp = 500,
            totalXp = 2240,
            practiceSessionsCount = 18,
            currentStreak = 4,
            bestStreak = 9,
            descriptionEn = "Improve your physical fitness, strength and endurance through regular training.",
            tags = listOf("Sport", "Health"),
            createdAt = now - 30L * 86400000L
        )
        val history = listOf(
            SkillTrainingRecord("r1", "workouts", 30, 45, now - 10_000L, "Workout"),
            SkillTrainingRecord("r2", "workouts", 25, 30, now - 86400000L, "Workout"),
            SkillTrainingRecord("r3", "workouts", 40, 60, now - 27 * 86400000L, "Boxing")
        )
        composeTestRule.setContent {
            MyApplicationTheme {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFF05070D))) {
                    SkillDetailScreen(
                        skill = workoutsSkill,
                        trainingHistory = history,
                        currentLang = AppLanguage.EN,
                        onBack = {},
                        onTrainSkill = { _, _, _ -> }
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/skill_detail.png")
    }

    @Test
    fun skill_detail_empty_history_screenshot() {
        val programmingSkill = sampleSkills[2].copy(
            descriptionEn = "",
            descriptionUk = "",
            practiceSessionsCount = 0,
            totalXp = 0,
            currentXp = 0,
            maxXp = 100,
            level = 1,
            currentStreak = 0,
            bestStreak = 0
        )
        composeTestRule.setContent {
            MyApplicationTheme {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFF05070D))) {
                    SkillDetailScreen(
                        skill = programmingSkill,
                        trainingHistory = emptyList(),
                        currentLang = AppLanguage.EN,
                        onBack = {},
                        onTrainSkill = { _, _, _ -> }
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/skill_detail_empty.png")
    }

    @Test
    fun global_bottom_bar_hides_on_profile_and_restores_on_home() {
        assertFalse(shouldShowGlobalBottomBar(showBottomBar = true, currentRoute = Routes.PROFILE, currentSubScreen = null))
        assertFalse(shouldShowGlobalBottomBar(showBottomBar = true, currentRoute = Routes.HOME, currentSubScreen = "profile"))
        assertFalse(shouldShowGlobalBottomBar(showBottomBar = true, currentRoute = Routes.HOME, currentSubScreen = "character"))
        assertTrue(shouldShowGlobalBottomBar(showBottomBar = true, currentRoute = Routes.HOME, currentSubScreen = null))
        assertTrue(shouldShowGlobalBottomBar(showBottomBar = true, currentRoute = Routes.TASKS, currentSubScreen = null))
    }

    @Test
    fun profile_tab_indicator_slides_without_changing_bar_dimensions() {
        composeTestRule.setContent { ProfileFullScreenPreview(ProfileSectionTab.STATS) }

        val barBefore = composeTestRule.onNodeWithTag("profile_section_tab_bar").getUnclippedBoundsInRoot()
        val indicatorAtStats = composeTestRule.onNodeWithTag("profile_tab_active_indicator").getUnclippedBoundsInRoot()
        val statsBounds = composeTestRule.onNodeWithTag("profile_tab_stats").getUnclippedBoundsInRoot()
        assertEquals(statsBounds.left.value, indicatorAtStats.left.value, 1f)

        composeTestRule.onNodeWithTag("profile_tab_skills").performClick()
        composeTestRule.waitForIdle()

        val barAfter = composeTestRule.onNodeWithTag("profile_section_tab_bar").getUnclippedBoundsInRoot()
        val indicatorAtSkills = composeTestRule.onNodeWithTag("profile_tab_active_indicator").getUnclippedBoundsInRoot()
        val skillsBounds = composeTestRule.onNodeWithTag("profile_tab_skills").getUnclippedBoundsInRoot()
        assertEquals(skillsBounds.left.value, indicatorAtSkills.left.value, 1f)
        val barHeightBefore = barBefore.bottom.value - barBefore.top.value
        val barWidthBefore = barBefore.right.value - barBefore.left.value
        val barHeightAfter = barAfter.bottom.value - barAfter.top.value
        val barWidthAfter = barAfter.right.value - barAfter.left.value
        assertEquals(barHeightBefore, barHeightAfter, 0.5f)
        assertEquals(barWidthBefore, barWidthAfter, 0.5f)
        composeTestRule.onNodeWithText("SKILLS", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("skill_core_node").assertIsDisplayed()
        composeTestRule.onNodeWithTag("skill_card_workouts").assertIsDisplayed()
    }

    private fun hexVertices(p: SkillMapNodePlacement): List<Pair<Float, Float>> {
        val left = p.centerX - p.width / 2f
        val right = p.centerX + p.width / 2f
        val top = p.centerY - p.height / 2f
        val bot = p.centerY + p.height / 2f
        return listOf(
            p.centerX to top,
            right to (top + p.height * 0.23f),
            right to (top + p.height * 0.77f),
            p.centerX to bot,
            left to (top + p.height * 0.77f),
            left to (top + p.height * 0.23f)
        )
    }

    private fun polygonsOverlap(a: List<Pair<Float, Float>>, b: List<Pair<Float, Float>>): Boolean {
        fun project(poly: List<Pair<Float, Float>>, ax: Float, ay: Float): Pair<Float, Float> {
            var min = Float.POSITIVE_INFINITY
            var max = Float.NEGATIVE_INFINITY
            for ((x, y) in poly) {
                val proj = x * ax + y * ay
                if (proj < min) min = proj
                if (proj > max) max = proj
            }
            return min to max
        }
        for (poly in listOf(a, b)) {
            for (i in poly.indices) {
                val (x1, y1) = poly[i]
                val (x2, y2) = poly[(i + 1) % poly.size]
                val nx = -(y2 - y1)
                val ny = x2 - x1
                val (minA, maxA) = project(a, nx, ny)
                val (minB, maxB) = project(b, nx, ny)
                if (maxA <= minB + 0.5f || maxB <= minA + 0.5f) return false
            }
        }
        return true
    }

    private fun buildBranchedSkills(count: Int): List<Skill> {
        return (0 until count).map { i ->
            val parentId = when {
                i < 4 -> null
                i < 12 -> "skill_${i % 4}"
                else -> "skill_${4 + (i % 8)}"
            }
            Skill(
                id = "skill_$i",
                nameEn = "Skill $i",
                nameUk = "Навичка $i",
                level = (i % 8) + 1,
                currentXp = 100 + i * 10,
                maxXp = 500,
                category = SkillCategory.SPORT,
                linkedAttribute = AttributeType.STRENGTH,
                iconEmoji = "⚔️",
                colorHex = 0xFF8B3DFFL,
                parentSkillId = parentId
            )
        }
    }

    @Test
    fun skill_map_graph_never_overlaps_never_shrinks_and_expands_infinitely() {
        val counts = listOf(0, 1, 4, 5, 10, 20, 32)
        for (count in counts) {
            val flatSkills = buildBranchedSkills(count).map { it.copy(parentSkillId = null) }
            val branchedSkills = buildBranchedSkills(count)

            for (dataset in listOf(flatSkills, branchedSkills)) {
                val graph = computeSkillMapGraph(dataset)
                assertEquals(count, graph.nodes.size)
                assertEquals(count, graph.edges.size)

                for (i in graph.nodes.indices) {
                    val n = graph.nodes[i]
                    assertEquals(SKILL_MAP_NODE_WIDTH_DP, n.width, 0.01f)
                    assertEquals(SKILL_MAP_NODE_HEIGHT_DP, n.height, 0.01f)

                    val overlapsCore = !(n.right <= -graph.coreRadius ||
                        n.left >= graph.coreRadius ||
                        n.bottom <= -graph.coreRadius ||
                        n.boundingTop >= graph.coreRadius)
                    assertFalse("Node $i overlaps Core ($count)", overlapsCore)

                    for (j in i + 1 until graph.nodes.size) {
                        val m = graph.nodes[j]
                        assertFalse(
                            "Hex $i overlaps Hex $j ($count)",
                            polygonsOverlap(hexVertices(n), hexVertices(m))
                        )
                    }
                }
            }
        }

        // Verify adding new skills (both roots and branched children) preserves ALL existing coordinates
        val fourRoots = buildBranchedSkills(4)
        val fourGraph = computeSkillMapGraph(fourRoots)
        val expandedGraph = computeSkillMapGraph(buildBranchedSkills(20))
        for (i in 0 until 4) {
            assertEquals(fourGraph.nodes[i].centerX, expandedGraph.nodes[i].centerX, 0.01f)
            assertEquals(fourGraph.nodes[i].centerY, expandedGraph.nodes[i].centerY, 0.01f)
        }
        val tenGraph = computeSkillMapGraph(buildBranchedSkills(10))
        for (i in 0 until 10) {
            assertEquals(tenGraph.nodes[i].centerX, expandedGraph.nodes[i].centerX, 0.01f)
            assertEquals(tenGraph.nodes[i].centerY, expandedGraph.nodes[i].centerY, 0.01f)
        }

        // Verify organic asymmetric layout (neither equal-radius circle nor equal angular spacing)
        val rootDistances = fourGraph.nodes.map { kotlin.math.hypot(it.centerX, it.centerY) }
        val minRootDist = rootDistances.minOrNull()!!
        val maxRootDist = rootDistances.maxOrNull()!!
        assertTrue(
            "Expected varied asymmetric distances from Core, got $rootDistances",
            maxRootDist - minRootDist > 18f
        )
        val sortedAnglesDeg = fourGraph.nodes
            .map { Math.toDegrees(kotlin.math.atan2(it.centerY.toDouble(), it.centerX.toDouble())) }
            .sorted()
        val angularGaps = sortedAnglesDeg.indices.map { idx ->
            val curr = sortedAnglesDeg[idx]
            val next = if (idx == sortedAnglesDeg.lastIndex) sortedAnglesDeg[0] + 360.0 else sortedAnglesDeg[idx + 1]
            next - curr
        }
        val minGap = angularGaps.minOrNull()!!
        val maxGap = angularGaps.maxOrNull()!!
        assertTrue(
            "Expected non-uniform angular spacing (not equal circle), got $angularGaps",
            maxGap - minGap > 20.0
        )

        // Verify infinite map exceeds typical mobile viewport and allows panning to outer nodes
        assertTrue(expandedGraph.maxX - expandedGraph.minX > 600f)
        assertTrue(expandedGraph.maxY - expandedGraph.minY > 600f)
        val outerNode = expandedGraph.nodes.maxByOrNull { kotlin.math.hypot(it.centerX, it.centerY) }!!
        val densityPx = 3f
        val desiredPanX = -outerNode.centerX * densityPx * SKILL_MAP_DEFAULT_ZOOM
        val desiredPanY = -outerNode.centerY * densityPx * SKILL_MAP_DEFAULT_ZOOM
        val clamped = clampSkillMapPan(desiredPanX, desiredPanY, SKILL_MAP_DEFAULT_ZOOM, expandedGraph, densityPx)
        assertEquals(desiredPanX, clamped.x, 1f)
        assertEquals(desiredPanY, clamped.y, 1f)
    }

    @Test
    fun skills_map_initial_zoom_pinch_pan_and_extended_background_work() {
        composeTestRule.setContent { ProfileFullScreenPreview(ProfileSectionTab.SKILLS) }
        composeTestRule.waitForIdle()

        // Default zoom is in 110%..120% range and Map mode is active
        assertTrue(SKILL_MAP_DEFAULT_ZOOM in 1.10f..1.20f)
        assertTrue(SKILL_MAP_MIN_ZOOM <= 0.60f && SKILL_MAP_MAX_ZOOM >= 1.50f)
        composeTestRule.onNodeWithTag("skill_network_container").assertIsDisplayed()
        composeTestRule.onNodeWithTag("skill_map_extended_background").assertIsDisplayed()

        // Map claims full remaining height down to root bottom without card/margin gaps
        val rootBounds = composeTestRule.onRoot().getUnclippedBoundsInRoot()
        val containerBounds = composeTestRule.onNodeWithTag("skill_network_container").getUnclippedBoundsInRoot()
        assertEquals(rootBounds.left.value, containerBounds.left.value, 2f)
        assertEquals(rootBounds.right.value, containerBounds.right.value, 2f)
        assertEquals(rootBounds.bottom.value, containerBounds.bottom.value, 4f)
        assertTrue(
            "Expected Skills Map to occupy >50% of screen height",
            (containerBounds.bottom.value - containerBounds.top.value) >
                (rootBounds.bottom.value - rootBounds.top.value) * 0.55f
        )

        // Bottom zoom control bar and buttons must NOT exist
        composeTestRule.onNodeWithTag("skills_map_zoom_bar").assertDoesNotExist()
        composeTestRule.onNodeWithTag("skills_map_zoom_slider").assertDoesNotExist()
        composeTestRule.onNodeWithTag("skills_map_zoom_in_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("skills_map_zoom_out_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("skills_map_zoom_percent_pill").assertDoesNotExist()
        composeTestRule.onNodeWithTag("skills_map_recenter_button").assertDoesNotExist()

        // Extended world background must be much larger than viewport on all 4 sides
        val worldBoundsInitial = composeTestRule.onNodeWithTag("skill_map_world_layer").getUnclippedBoundsInRoot()
        assertTrue(worldBoundsInitial.left.value < containerBounds.left.value - 300f)
        assertTrue(worldBoundsInitial.right.value > containerBounds.right.value + 300f)
        assertTrue(worldBoundsInitial.top.value < containerBounds.top.value - 300f)
        assertTrue(worldBoundsInitial.bottom.value > containerBounds.bottom.value + 300f)

        // Core starts centered in viewport (allow small Compose graphicsLayer bounds rounding)
        val coreInitial = composeTestRule.onNodeWithTag("skill_core_node").getUnclippedBoundsInRoot()
        val coreCenterInitialX = (coreInitial.left.value + coreInitial.right.value) / 2f
        val containerCenterX = (containerBounds.left.value + containerBounds.right.value) / 2f
        assertEquals(containerCenterX, coreCenterInitialX, 8f)

        fun distBetween(tagA: String, tagB: String): Float {
            val a = composeTestRule.onNodeWithTag(tagA).getUnclippedBoundsInRoot()
            val b = composeTestRule.onNodeWithTag(tagB).getUnclippedBoundsInRoot()
            val ax = (a.left.value + a.right.value) / 2f
            val ay = (a.top.value + a.bottom.value) / 2f
            val bx = (b.left.value + b.right.value) / 2f
            val by = (b.top.value + b.bottom.value) / 2f
            return kotlin.math.hypot(bx - ax, by - ay)
        }

        val initialNodeDist = distBetween("skill_card_workouts", "skill_card_cooking")

        // 1-finger pan shifts Core and extended background still covers entire viewport
        composeTestRule.onNodeWithTag("skill_network_container").performTouchInput {
            swipeLeft(startX = centerX + 90f, endX = centerX - 110f)
        }
        composeTestRule.waitForIdle()

        val coreAfterPan = composeTestRule.onNodeWithTag("skill_core_node").getUnclippedBoundsInRoot()
        val coreCenterAfterPanX = (coreAfterPan.left.value + coreAfterPan.right.value) / 2f
        assertTrue("Expected pan to shift core left", coreCenterAfterPanX < coreCenterInitialX - 20f)

        val worldBoundsAfterPan = composeTestRule.onNodeWithTag("skill_map_world_layer").getUnclippedBoundsInRoot()
        assertTrue(worldBoundsAfterPan.left.value <= containerBounds.left.value)
        assertTrue(worldBoundsAfterPan.right.value >= containerBounds.right.value)
        assertTrue(worldBoundsAfterPan.top.value <= containerBounds.top.value)
        assertTrue(worldBoundsAfterPan.bottom.value >= containerBounds.bottom.value)

        // 2-finger pinch (fingers closer) zooms out and background still covers entire viewport
        composeTestRule.onNodeWithTag("skill_network_container").performTouchInput {
            pinch(
                start0 = center + androidx.compose.ui.geometry.Offset(-140f, 0f),
                end0 = center + androidx.compose.ui.geometry.Offset(-45f, 0f),
                start1 = center + androidx.compose.ui.geometry.Offset(140f, 0f),
                end1 = center + androidx.compose.ui.geometry.Offset(45f, 0f)
            )
        }
        composeTestRule.waitForIdle()

        val zoomedOutNodeDist = distBetween("skill_card_workouts", "skill_card_cooking")
        assertTrue(
            "Expected pinch to zoom out map (before=$initialNodeDist, after=$zoomedOutNodeDist)",
            zoomedOutNodeDist < initialNodeDist - 20f
        )

        val worldBoundsZoomedOut = composeTestRule.onNodeWithTag("skill_map_world_layer").getUnclippedBoundsInRoot()
        assertTrue(worldBoundsZoomedOut.left.value <= containerBounds.left.value)
        assertTrue(worldBoundsZoomedOut.right.value >= containerBounds.right.value)
        assertTrue(worldBoundsZoomedOut.top.value <= containerBounds.top.value)
        assertTrue(worldBoundsZoomedOut.bottom.value >= containerBounds.bottom.value)

        // 2-finger pinch (fingers apart) zooms back in
        composeTestRule.onNodeWithTag("skill_network_container").performTouchInput {
            pinch(
                start0 = center + androidx.compose.ui.geometry.Offset(-40f, 0f),
                end0 = center + androidx.compose.ui.geometry.Offset(-150f, 0f),
                start1 = center + androidx.compose.ui.geometry.Offset(40f, 0f),
                end1 = center + androidx.compose.ui.geometry.Offset(150f, 0f)
            )
        }
        composeTestRule.waitForIdle()

        val zoomedInNodeDist = distBetween("skill_card_workouts", "skill_card_cooking")
        assertTrue(
            "Expected spread pinch to zoom in map (out=$zoomedOutNodeDist, in=$zoomedInNodeDist)",
            zoomedInNodeDist > zoomedOutNodeDist + 20f
        )

        // Toggle Map <-> List
        composeTestRule.onNodeWithTag("skills_view_mode_list").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("skills_list_mode_column").assertIsDisplayed()

        composeTestRule.onNodeWithTag("skills_view_mode_map").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("skill_network_container").assertIsDisplayed()
    }
}
