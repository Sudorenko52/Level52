package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlin.math.abs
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
class MainQuestScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun main_quest_completed_and_active_screenshot() {
        val activeQuest = MainQuest(
            id = "mq_active",
            title = "Work 12h",
            description = "Deep work sprint",
            progress = 0.55f,
            isAnimShown = false,
            status = QuestStatus.ACTIVE
        )
        val completedQuest = MainQuest(
            id = "mq_done",
            title = "Work 12h",
            description = "Deep work sprint",
            progress = 1f,
            isAnimShown = true,
            status = QuestStatus.COMPLETED
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF05070D))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Row matching HomeScreen layout: TodayProgressCard + Active MainQuestCard
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TodayProgressCard(
                            percent = 45,
                            completed = 3,
                            total = 6,
                            previousPercent = 45,
                            previousCompleted = 3,
                            modifier = Modifier.weight(1f),
                            onClick = {}
                        )
                        MainQuestCard(
                            quest = activeQuest,
                            onClaimQuest = {},
                            onEditClick = {},
                            modifier = Modifier.weight(1.3f)
                        )
                    }

                    // Row matching HomeScreen layout: TodayProgressCard + Completed MainQuestCard
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TodayProgressCard(
                            percent = 0,
                            completed = 0,
                            total = 4,
                            previousPercent = 0,
                            previousCompleted = 0,
                            modifier = Modifier.weight(1f),
                            onClick = {}
                        )
                        Box(modifier = Modifier.weight(1.3f)) {
                            MainQuestCard(
                                quest = completedQuest,
                                onClaimQuest = {},
                                onEditClick = {},
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/main_quest_states.png")
        val cardBounds = composeTestRule.onNodeWithTag("main_quest_completed_checkmark", useUnmergedTree = true)
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        val ringBounds = composeTestRule.onNodeWithTag("main_quest_completed_ring", useUnmergedTree = true)
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()

        val cardCenterX = (cardBounds.left.value + cardBounds.right.value) / 2f
        val cardCenterY = (cardBounds.top.value + cardBounds.bottom.value) / 2f
        val ringCenterX = (ringBounds.left.value + ringBounds.right.value) / 2f
        val ringCenterY = (ringBounds.top.value + ringBounds.bottom.value) / 2f

        assertTrue(
            "Expected horizontal center match: card=$cardCenterX, ring=$ringCenterX",
            abs(cardCenterX - ringCenterX) <= 1f
        )
        assertTrue(
            "Expected vertical center match: card=$cardCenterY, ring=$ringCenterY",
            abs(cardCenterY - ringCenterY) <= 1f
        )

        composeTestRule.onNodeWithText("Completed Today").assertDoesNotExist()
        composeTestRule.onNodeWithText("100%").assertDoesNotExist()
    }
}
