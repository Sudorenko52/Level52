package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.models.AttributeType
import com.example.models.SkillCategory
import com.example.services.SkillManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SkillManagerRobolectricTest {

    private lateinit var context: Context
    private lateinit var manager: SkillManager

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("skills_system_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        manager = SkillManager.getInstance(context)
        manager.resetAll()
    }

    @Test
    fun `new skill starts at level 1 with zero xp and custom metadata`() {
        val created = manager.addCustomSkill(
            nameEn = "Guitar",
            nameUk = "Гітара",
            category = SkillCategory.MIND,
            linkedAttribute = AttributeType.CHARISMA,
            iconEmoji = "🎸",
            descriptionEn = "Fingerstyle & chords",
            descriptionUk = "Фінгерстайл та акорди",
            colorHex = 0xFF38BDF8L,
            categories = listOf("Mind", "Social")
        )

        assertEquals(1, created.level)
        assertEquals(0, created.currentXp)
        assertEquals(100, created.maxXp)
        assertEquals(0, created.totalXp)
        assertEquals(0xFF38BDF8L, created.colorHex)
        assertEquals(listOf("Mind", "Social"), created.displayCategories)
        assertTrue(manager.skills.value.any { it.id == created.id })
    }

    @Test
    fun `updateSkill modifies visual metadata without changing xp or level`() {
        val cookingBefore = manager.skills.value.first { it.id == "cooking" }

        manager.updateSkill(
            skillId = "cooking",
            name = "Culinary Arts",
            description = "Daily meal prep & knife skills",
            iconEmoji = "🔥",
            colorHex = 0xFF10B981L,
            categories = listOf("Life", "Health", "Career")
        )

        val cookingAfter = manager.skills.value.first { it.id == "cooking" }
        assertEquals("Culinary Arts", cookingAfter.nameEn)
        assertEquals("Daily meal prep & knife skills", cookingAfter.descriptionEn)
        assertEquals("🔥", cookingAfter.iconEmoji)
        assertEquals(0xFF10B981L, cookingAfter.colorHex)
        assertEquals(listOf("Life", "Health", "Career"), cookingAfter.displayCategories)
        assertEquals(cookingBefore.level, cookingAfter.level)
        assertEquals(cookingBefore.currentXp, cookingAfter.currentXp)
        assertEquals(cookingBefore.maxXp, cookingAfter.maxXp)
        assertEquals(cookingBefore.totalXp, cookingAfter.totalXp)
        assertEquals(cookingBefore.practiceSessionsCount, cookingAfter.practiceSessionsCount)
    }

    @Test
    fun `trainSkill records history, updates xp, levels up cleanly, and updates streak`() {
        val created = manager.addCustomSkill(
            nameEn = "Chess",
            nameUk = "Шахи",
            category = SkillCategory.MIND,
            linkedAttribute = AttributeType.INTELLIGENCE,
            iconEmoji = "♟️"
        )

        val res = manager.trainSkill(created.id, minutes = 60, xpEarned = 120)
        assertNotNull(res)
        assertTrue(res!!.leveledUp)
        assertEquals(2, res.newLevel)
        assertEquals(20, res.updatedSkill.currentXp)
        assertEquals(120, res.updatedSkill.totalXp)
        assertEquals(1, res.updatedSkill.practiceSessionsCount)
        assertEquals(1, res.updatedSkill.currentStreak)
        assertEquals(1, res.updatedSkill.bestStreak)

        val history = manager.trainingHistory.value[created.id].orEmpty()
        assertEquals(1, history.size)
        assertEquals(120, history.first().xpGained)
        assertEquals(60, history.first().minutes)
    }

    @Test
    fun `deleteSkill works on default skill and purges its history without affecting others`() {
        manager.trainSkill("cooking", minutes = 30, xpEarned = 50)
        val programmingBefore = manager.skills.value.first { it.id == "programming" }
        assertFalse(manager.trainingHistory.value["cooking"].isNullOrEmpty())

        manager.deleteSkill("cooking")

        assertFalse(manager.skills.value.any { it.id == "cooking" })
        assertTrue(manager.trainingHistory.value["cooking"].isNullOrEmpty())
        val programmingAfter = manager.skills.value.first { it.id == "programming" }
        assertEquals(programmingBefore.totalXp, programmingAfter.totalXp)
        assertEquals(programmingBefore.level, programmingAfter.level)
    }

    @Test
    fun `setSkillCoreIcon persists icon without affecting skills or xp`() {
        val skillsBefore = manager.skills.value
        assertEquals("", manager.skillCoreIcon.value)

        manager.setSkillCoreIcon("⚔️")
        assertEquals("⚔️", manager.skillCoreIcon.value)
        assertEquals(skillsBefore, manager.skills.value)

        manager.setSkillCoreIcon("")
        assertEquals("", manager.skillCoreIcon.value)
    }

    @Test
    fun `addCustomSkill persists parentSkillId and keeps parent intact`() {
        val child = manager.addCustomSkill(
            nameEn = "Kotlin",
            nameUk = "Kotlin",
            category = SkillCategory.CAREER,
            linkedAttribute = AttributeType.INTELLIGENCE,
            iconEmoji = "🟣",
            descriptionEn = "Android & coroutines",
            descriptionUk = "Android та корутини",
            colorHex = 0xFFA855F7L,
            categories = listOf("Career", "Knowledge"),
            parentSkillId = "programming"
        )

        assertEquals("programming", child.parentSkillId)
        val reloaded = manager.skills.value.first { it.id == child.id }
        assertEquals("programming", reloaded.parentSkillId)
        assertTrue(manager.skills.value.any { it.id == "programming" })
    }

    @Test
    fun `deleteSkill promotes orphaned children to deleted parent's parentSkillId`() {
        val parent = manager.addCustomSkill(
            nameEn = "Backend",
            nameUk = "Бекенд",
            category = SkillCategory.CAREER,
            linkedAttribute = AttributeType.INTELLIGENCE,
            iconEmoji = "🖥️",
            parentSkillId = "programming"
        )
        val grandChild = manager.addCustomSkill(
            nameEn = "Ktor",
            nameUk = "Ktor",
            category = SkillCategory.CAREER,
            linkedAttribute = AttributeType.INTELLIGENCE,
            iconEmoji = "⚡",
            parentSkillId = parent.id
        )

        manager.deleteSkill(parent.id)

        assertFalse(manager.skills.value.any { it.id == parent.id })
        val promoted = manager.skills.value.first { it.id == grandChild.id }
        assertEquals("programming", promoted.parentSkillId)
    }
}
