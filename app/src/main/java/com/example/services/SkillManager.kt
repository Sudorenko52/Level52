package com.example.services

import android.content.Context
import android.content.SharedPreferences
import com.example.models.AttributeType
import com.example.models.Skill
import com.example.models.SkillCategory
import com.example.models.SkillTrainingRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

data class SkillTrainResult(
    val updatedSkill: Skill,
    val leveledUp: Boolean,
    val newLevel: Int,
    val xpEarned: Int,
    val attributeXpEarned: Int
)

class SkillManager private constructor(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("skills_system_prefs", Context.MODE_PRIVATE)

    private val _skills = MutableStateFlow<List<Skill>>(loadSkills())
    val skills: StateFlow<List<Skill>> = _skills.asStateFlow()

    private val _trainingHistory = MutableStateFlow<Map<String, List<SkillTrainingRecord>>>(loadTrainingHistory())
    val trainingHistory: StateFlow<Map<String, List<SkillTrainingRecord>>> = _trainingHistory.asStateFlow()

    private val _skillCoreIcon = MutableStateFlow(loadSkillCoreIcon())
    val skillCoreIcon: StateFlow<String> = _skillCoreIcon.asStateFlow()

    private fun loadSkillCoreIcon(): String = prefs.getString("skill_core_icon_v1", "") ?: ""

    fun setSkillCoreIcon(icon: String) {
        val cleaned = icon.trim()
        _skillCoreIcon.value = cleaned
        prefs.edit().putString("skill_core_icon_v1", cleaned).apply()
    }

    private fun defaultColorForId(id: String, category: SkillCategory): Long {
        return when (id) {
            "workouts", "running" -> 0xFF8B3DFFL
            "cooking" -> 0xFFF59E0BL
            "programming", "coding" -> 0xFF38BDF8L
            "czech_language" -> 0xFFEC4899L
            "english_language" -> 0xFF6366F1L
            "reading" -> 0xFFA855F7L
            "boxing" -> 0xFFEF4444L
            "finance" -> 0xFF10B981L
            "design" -> 0xFFEC4899L
            "car_maintenance" -> 0xFFF97316L
            else -> category.colorHex
        }
    }

    private fun getDefaultSkills(): List<Skill> {
        val now = System.currentTimeMillis()
        return listOf(
            Skill(
                id = "workouts",
                nameEn = "Workouts",
                nameUk = "Тренування",
                category = SkillCategory.SPORT,
                linkedAttribute = AttributeType.STRENGTH,
                iconEmoji = "💪",
                level = 8,
                currentXp = 240,
                maxXp = 500,
                totalXp = 2240,
                practiceSessionsCount = 18,
                totalPracticeMinutes = 720,
                lastPracticedTimestamp = now - 7200000L,
                descriptionEn = "Improve your physical fitness, strength and endurance through regular training.",
                descriptionUk = "Покращуйте фізичну форму, силу та витривалість завдяки регулярним тренуванням.",
                tags = listOf("Sport", "Health"),
                weeklyXp = 240,
                colorHex = 0xFF8B3DFFL,
                createdAt = now - 30L * 86400000L,
                updatedAt = now - 7200000L,
                currentStreak = 4,
                bestStreak = 9
            ),
            Skill(
                id = "cooking",
                nameEn = "Cooking",
                nameUk = "Кулінарія",
                category = SkillCategory.LIFE,
                linkedAttribute = AttributeType.VITALITY,
                iconEmoji = "👨‍🍳",
                level = 6,
                currentXp = 320,
                maxXp = 400,
                totalXp = 1520,
                practiceSessionsCount = 14,
                totalPracticeMinutes = 480,
                lastPracticedTimestamp = now - 86400000L,
                descriptionEn = "",
                descriptionUk = "",
                tags = listOf("Life", "Health"),
                weeklyXp = 80,
                colorHex = 0xFFF59E0BL,
                createdAt = now - 28L * 86400000L,
                updatedAt = now - 86400000L,
                currentStreak = 2,
                bestStreak = 6
            ),
            Skill(
                id = "programming",
                nameEn = "Programming",
                nameUk = "Програмування",
                category = SkillCategory.CAREER,
                linkedAttribute = AttributeType.INTELLIGENCE,
                iconEmoji = "💻",
                level = 5,
                currentXp = 300,
                maxXp = 500,
                totalXp = 1300,
                practiceSessionsCount = 12,
                totalPracticeMinutes = 600,
                lastPracticedTimestamp = now - 3600000L,
                descriptionEn = "",
                descriptionUk = "",
                tags = listOf("Knowledge", "Career"),
                weeklyXp = 95,
                colorHex = 0xFF38BDF8L,
                createdAt = now - 25L * 86400000L,
                updatedAt = now - 3600000L,
                currentStreak = 3,
                bestStreak = 7
            ),
            Skill(
                id = "czech_language",
                nameEn = "Czech Language",
                nameUk = "Чеська мова",
                category = SkillCategory.KNOWLEDGE,
                linkedAttribute = AttributeType.INTELLIGENCE,
                iconEmoji = "🇨🇿",
                level = 4,
                currentXp = 180,
                maxXp = 300,
                totalXp = 980,
                practiceSessionsCount = 9,
                totalPracticeMinutes = 270,
                lastPracticedTimestamp = now - 43200000L,
                descriptionEn = "",
                descriptionUk = "",
                tags = listOf("Knowledge", "Life"),
                weeklyXp = 120,
                colorHex = 0xFFEC4899L,
                createdAt = now - 20L * 86400000L,
                updatedAt = now - 43200000L,
                currentStreak = 2,
                bestStreak = 5
            ),
            Skill(
                id = "english_language",
                nameEn = "English Language",
                nameUk = "Англійська мова",
                category = SkillCategory.KNOWLEDGE,
                linkedAttribute = AttributeType.CHARISMA,
                iconEmoji = "🇬🇧",
                level = 3,
                currentXp = 120,
                maxXp = 250,
                totalXp = 620,
                practiceSessionsCount = 7,
                totalPracticeMinutes = 210,
                lastPracticedTimestamp = now - 7200000L,
                descriptionEn = "",
                descriptionUk = "",
                tags = listOf("Knowledge", "Career"),
                weeklyXp = 60,
                colorHex = 0xFF6366F1L,
                createdAt = now - 18L * 86400000L,
                updatedAt = now - 7200000L,
                currentStreak = 1,
                bestStreak = 4
            ),
            Skill(
                id = "reading",
                nameEn = "Reading",
                nameUk = "Читання",
                category = SkillCategory.MIND,
                linkedAttribute = AttributeType.INTELLIGENCE,
                iconEmoji = "📖",
                level = 6,
                currentXp = 350,
                maxXp = 400,
                totalXp = 1550,
                practiceSessionsCount = 15,
                totalPracticeMinutes = 520,
                lastPracticedTimestamp = now - 28800000L,
                descriptionEn = "",
                descriptionUk = "",
                tags = listOf("Mind", "Knowledge"),
                weeklyXp = 180,
                colorHex = 0xFFA855F7L,
                createdAt = now - 22L * 86400000L,
                updatedAt = now - 28800000L,
                currentStreak = 5,
                bestStreak = 8
            ),
            Skill(
                id = "boxing",
                nameEn = "Boxing",
                nameUk = "Бокс",
                category = SkillCategory.SPORT,
                linkedAttribute = AttributeType.STRENGTH,
                iconEmoji = "🥊",
                level = 4,
                currentXp = 220,
                maxXp = 300,
                totalXp = 920,
                practiceSessionsCount = 8,
                totalPracticeMinutes = 320,
                lastPracticedTimestamp = now - 172800000L,
                descriptionEn = "",
                descriptionUk = "",
                tags = listOf("Sport", "Discipline"),
                weeklyXp = 75,
                colorHex = 0xFFEF4444L,
                createdAt = now - 16L * 86400000L,
                updatedAt = now - 172800000L,
                currentStreak = 0,
                bestStreak = 4,
                parentSkillId = "workouts"
            ),
            Skill(
                id = "finance",
                nameEn = "Finance",
                nameUk = "Фінансова грамотність",
                category = SkillCategory.CAREER,
                linkedAttribute = AttributeType.WEALTH,
                iconEmoji = "📈",
                level = 3,
                currentXp = 140,
                maxXp = 300,
                totalXp = 640,
                practiceSessionsCount = 6,
                totalPracticeMinutes = 180,
                lastPracticedTimestamp = now - 86400000L,
                descriptionEn = "",
                descriptionUk = "",
                tags = listOf("Life", "Career"),
                weeklyXp = 50,
                colorHex = 0xFF10B981L,
                createdAt = now - 14L * 86400000L,
                updatedAt = now - 86400000L,
                currentStreak = 1,
                bestStreak = 3
            ),
            Skill(
                id = "design",
                nameEn = "Design",
                nameUk = "Дизайн",
                category = SkillCategory.CAREER,
                linkedAttribute = AttributeType.CHARISMA,
                iconEmoji = "🎨",
                level = 3,
                currentXp = 110,
                maxXp = 250,
                totalXp = 510,
                practiceSessionsCount = 5,
                totalPracticeMinutes = 160,
                lastPracticedTimestamp = now - 120000000L,
                descriptionEn = "",
                descriptionUk = "",
                tags = listOf("Career", "Mind"),
                weeklyXp = 40,
                colorHex = 0xFFEC4899L,
                createdAt = now - 12L * 86400000L,
                updatedAt = now - 120000000L,
                currentStreak = 0,
                bestStreak = 3,
                parentSkillId = "programming"
            ),
            Skill(
                id = "car_maintenance",
                nameEn = "Car Maintenance",
                nameUk = "Обслуговування авто",
                category = SkillCategory.LIFE,
                linkedAttribute = AttributeType.DISCIPLINE,
                iconEmoji = "🔧",
                level = 2,
                currentXp = 80,
                maxXp = 200,
                totalXp = 280,
                practiceSessionsCount = 3,
                totalPracticeMinutes = 90,
                lastPracticedTimestamp = now - 259200000L,
                descriptionEn = "",
                descriptionUk = "",
                tags = listOf("Life", "Discipline"),
                weeklyXp = 30,
                colorHex = 0xFFF97316L,
                createdAt = now - 10L * 86400000L,
                updatedAt = now - 259200000L,
                currentStreak = 0,
                bestStreak = 2
            )
        )
    }

    private fun loadSkills(): List<Skill> {
        val initialized = prefs.getBoolean("skills_initialized_v3", false)
        val json = prefs.getString("skills_json_v3", null)
        if (!initialized && json.isNullOrBlank()) {
            val defaults = getDefaultSkills()
            prefs.edit().putBoolean("skills_initialized_v3", true).apply()
            saveSkills(defaults)
            return defaults
        }
        if (json.isNullOrBlank()) {
            return if (initialized) emptyList() else getDefaultSkills()
        }

        return try {
            val array = JSONArray(json)
            val list = mutableListOf<Skill>()
            val now = System.currentTimeMillis()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val catStr = obj.optString("category", "LIFE")
                val category = try {
                    SkillCategory.valueOf(catStr)
                } catch (e: Exception) {
                    SkillCategory.LIFE
                }

                val attrStr = obj.optString("linkedAttribute", "INTELLIGENCE")
                val attribute = try {
                    AttributeType.valueOf(attrStr)
                } catch (e: Exception) {
                    AttributeType.INTELLIGENCE
                }

                val tagsJson = obj.optJSONArray("tags")
                val tagsList = mutableListOf<String>()
                if (tagsJson != null) {
                    for (t in 0 until tagsJson.length()) {
                        tagsList.add(tagsJson.getString(t))
                    }
                }

                val id = obj.getString("id")
                val colorHex = if (obj.has("colorHex")) obj.optLong("colorHex", 0xFF8B3DFFL) else defaultColorForId(id, category)

                list.add(
                    Skill(
                        id = id,
                        nameEn = obj.optString("nameEn", "Skill"),
                        nameUk = obj.optString("nameUk", "Навичка"),
                        category = category,
                        linkedAttribute = attribute,
                        iconEmoji = obj.optString("iconEmoji", "⚡"),
                        level = obj.optInt("level", 1),
                        currentXp = obj.optInt("currentXp", 0),
                        maxXp = obj.optInt("maxXp", 100),
                        totalXp = obj.optInt("totalXp", 0),
                        practiceSessionsCount = obj.optInt("practiceSessionsCount", 0),
                        totalPracticeMinutes = obj.optInt("totalPracticeMinutes", 0),
                        lastPracticedTimestamp = obj.optLong("lastPracticedTimestamp", 0L),
                        isCustom = obj.optBoolean("isCustom", false),
                        descriptionEn = obj.optString("descriptionEn", ""),
                        descriptionUk = obj.optString("descriptionUk", ""),
                        tags = if (tagsList.isNotEmpty()) tagsList else listOf(category.titleEn),
                        weeklyXp = obj.optInt("weeklyXp", 0),
                        colorHex = colorHex,
                        createdAt = obj.optLong("createdAt", now),
                        updatedAt = obj.optLong("updatedAt", now),
                        currentStreak = obj.optInt("currentStreak", 0),
                        bestStreak = obj.optInt("bestStreak", 0),
                        parentSkillId = obj.optString("parentSkillId", "").ifBlank { null }
                    )
                )
            }
            prefs.edit().putBoolean("skills_initialized_v3", true).apply()
            list
        } catch (e: Exception) {
            val defaults = getDefaultSkills()
            saveSkills(defaults)
            defaults
        }
    }

    private fun saveSkills(list: List<Skill>) {
        try {
            val array = JSONArray()
            for (skill in list) {
                val obj = JSONObject()
                obj.put("id", skill.id)
                obj.put("nameEn", skill.nameEn)
                obj.put("nameUk", skill.nameUk)
                obj.put("category", skill.category.name)
                obj.put("linkedAttribute", skill.linkedAttribute.name)
                obj.put("iconEmoji", skill.iconEmoji)
                obj.put("level", skill.level)
                obj.put("currentXp", skill.currentXp)
                obj.put("maxXp", skill.maxXp)
                obj.put("totalXp", skill.totalXp)
                obj.put("practiceSessionsCount", skill.practiceSessionsCount)
                obj.put("totalPracticeMinutes", skill.totalPracticeMinutes)
                obj.put("lastPracticedTimestamp", skill.lastPracticedTimestamp)
                obj.put("isCustom", skill.isCustom)
                obj.put("descriptionEn", skill.descriptionEn)
                obj.put("descriptionUk", skill.descriptionUk)
                val tagsArr = JSONArray()
                skill.tags.forEach { tagsArr.put(it) }
                obj.put("tags", tagsArr)
                obj.put("weeklyXp", skill.weeklyXp)
                obj.put("colorHex", skill.colorHex)
                obj.put("createdAt", skill.createdAt)
                obj.put("updatedAt", skill.updatedAt)
                obj.put("currentStreak", skill.currentStreak)
                obj.put("bestStreak", skill.bestStreak)
                obj.put("parentSkillId", skill.parentSkillId ?: "")
                array.put(obj)
            }
            prefs.edit()
                .putBoolean("skills_initialized_v3", true)
                .putString("skills_json_v3", array.toString())
                .apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadTrainingHistory(): Map<String, List<SkillTrainingRecord>> {
        val initialized = prefs.getBoolean("skill_history_initialized_v1", false)
        val json = prefs.getString("skill_training_history_v1", null)
        if (!initialized && json.isNullOrBlank()) {
            val seeded = getDefaultTrainingHistory()
            prefs.edit().putBoolean("skill_history_initialized_v1", true).apply()
            saveTrainingHistory(seeded)
            return seeded
        }
        if (json.isNullOrBlank()) return emptyMap()
        return try {
            val root = JSONObject(json)
            val map = mutableMapOf<String, List<SkillTrainingRecord>>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val skillId = keys.next()
                val arr = root.optJSONArray(skillId) ?: continue
                val records = mutableListOf<SkillTrainingRecord>()
                for (i in 0 until arr.length()) {
                    val item = arr.getJSONObject(i)
                    records.add(
                        SkillTrainingRecord(
                            id = item.optString("id", UUID.randomUUID().toString()),
                            skillId = skillId,
                            xpGained = item.optInt("xpGained", 0),
                            minutes = item.optInt("minutes", 0),
                            timestamp = item.optLong("timestamp", 0L),
                            activityName = item.optString("activityName", "")
                        )
                    )
                }
                map[skillId] = records.sortedByDescending { it.timestamp }
            }
            prefs.edit().putBoolean("skill_history_initialized_v1", true).apply()
            map
        } catch (e: Exception) {
            emptyMap()
        }
    }

    private fun getDefaultTrainingHistory(): Map<String, List<SkillTrainingRecord>> {
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        return mapOf(
            "workouts" to listOf(
                SkillTrainingRecord("seed_w1", "workouts", xpGained = 30, minutes = 45, timestamp = now - 60_000L, activityName = "Workout"),
                SkillTrainingRecord("seed_w2", "workouts", xpGained = 25, minutes = 30, timestamp = now - day, activityName = "Workout"),
                SkillTrainingRecord("seed_w3", "workouts", xpGained = 40, minutes = 60, timestamp = now - 3 * day, activityName = "Boxing")
            ),
            "cooking" to listOf(
                SkillTrainingRecord("seed_c1", "cooking", xpGained = 50, minutes = 30, timestamp = now - day, activityName = "Meal Prep"),
                SkillTrainingRecord("seed_c2", "cooking", xpGained = 40, minutes = 25, timestamp = now - 3 * day, activityName = "Healthy Dinner")
            ),
            "programming" to listOf(
                SkillTrainingRecord("seed_p1", "programming", xpGained = 100, minutes = 60, timestamp = now - 3_600_000L, activityName = "Kotlin Practice"),
                SkillTrainingRecord("seed_p2", "programming", xpGained = 50, minutes = 30, timestamp = now - 2 * day, activityName = "Algorithms")
            ),
            "czech_language" to listOf(
                SkillTrainingRecord("seed_cz1", "czech_language", xpGained = 50, minutes = 30, timestamp = now - 43_200_000L, activityName = "Vocabulary"),
                SkillTrainingRecord("seed_cz2", "czech_language", xpGained = 25, minutes = 15, timestamp = now - 2 * day, activityName = "Speaking")
            ),
            "english_language" to listOf(
                SkillTrainingRecord("seed_en1", "english_language", xpGained = 50, minutes = 30, timestamp = now - 7_200_000L, activityName = "Conversation"),
                SkillTrainingRecord("seed_en2", "english_language", xpGained = 25, minutes = 15, timestamp = now - 3 * day, activityName = "Listening")
            ),
            "reading" to listOf(
                SkillTrainingRecord("seed_r1", "reading", xpGained = 50, minutes = 30, timestamp = now - 28_800_000L, activityName = "Deep Reading"),
                SkillTrainingRecord("seed_r2", "reading", xpGained = 40, minutes = 25, timestamp = now - 2 * day, activityName = "Book Notes")
            ),
            "boxing" to listOf(
                SkillTrainingRecord("seed_b1", "boxing", xpGained = 75, minutes = 45, timestamp = now - 2 * day, activityName = "Bag Work")
            ),
            "finance" to listOf(
                SkillTrainingRecord("seed_f1", "finance", xpGained = 50, minutes = 30, timestamp = now - day, activityName = "Budget Review")
            ),
            "design" to listOf(
                SkillTrainingRecord("seed_d1", "design", xpGained = 50, minutes = 30, timestamp = now - 2 * day, activityName = "UI Study")
            ),
            "car_maintenance" to listOf(
                SkillTrainingRecord("seed_cm1", "car_maintenance", xpGained = 50, minutes = 30, timestamp = now - 3 * day, activityName = "Inspection")
            )
        )
    }

    private fun saveTrainingHistory(history: Map<String, List<SkillTrainingRecord>>) {
        try {
            val root = JSONObject()
            history.forEach { (skillId, records) ->
                val arr = JSONArray()
                records.forEach { rec ->
                    val obj = JSONObject()
                    obj.put("id", rec.id)
                    obj.put("skillId", rec.skillId)
                    obj.put("xpGained", rec.xpGained)
                    obj.put("minutes", rec.minutes)
                    obj.put("timestamp", rec.timestamp)
                    obj.put("activityName", rec.activityName)
                    arr.put(obj)
                }
                root.put(skillId, arr)
            }
            prefs.edit()
                .putBoolean("skill_history_initialized_v1", true)
                .putString("skill_training_history_v1", root.toString())
                .apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun computeDayIndex(timestampMs: Long): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = timestampMs }
        val year = cal.get(Calendar.YEAR)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        return year * 366L + dayOfYear
    }

    fun trainSkill(
        skillId: String,
        minutes: Int,
        xpEarned: Int,
        notes: String = "",
        recordId: String? = null
    ): SkillTrainResult? {
        if (!recordId.isNullOrBlank()) {
            val alreadyExists = _trainingHistory.value[skillId]?.any { it.id == recordId } == true
            if (alreadyExists) return null
        }

        var result: SkillTrainResult? = null
        val now = System.currentTimeMillis()

        _skills.update { currentList ->
            val index = currentList.indexOfFirst { it.id == skillId }
            if (index == -1) return@update currentList

            val skill = currentList[index]
            var newXp = skill.currentXp + xpEarned
            var newLevel = skill.level
            var newMaxXp = skill.maxXp
            var leveledUp = false

            while (newXp >= newMaxXp) {
                newXp -= newMaxXp
                newLevel += 1
                newMaxXp = (newMaxXp * 1.25).toInt().coerceAtLeast(newMaxXp + 25)
                leveledUp = true
            }

            // Compute streak update
            val todayIdx = computeDayIndex(now)
            val prevIdx = if (skill.lastPracticedTimestamp > 0L) computeDayIndex(skill.lastPracticedTimestamp) else -1L
            val newStreak = when {
                prevIdx == todayIdx -> skill.currentStreak.coerceAtLeast(1)
                prevIdx == todayIdx - 1L -> skill.currentStreak + 1
                else -> 1
            }
            val newBestStreak = maxOf(skill.bestStreak, newStreak)

            val updatedSkill = skill.copy(
                level = newLevel,
                currentXp = newXp,
                maxXp = newMaxXp,
                totalXp = skill.totalXp + xpEarned,
                practiceSessionsCount = skill.practiceSessionsCount + 1,
                totalPracticeMinutes = skill.totalPracticeMinutes + minutes,
                lastPracticedTimestamp = now,
                updatedAt = now,
                currentStreak = newStreak,
                bestStreak = newBestStreak
            )

            // Feed XP into linked Character Attribute & Discipline in CharacterManager
            val attributeXp = (xpEarned * 0.5f).toInt().coerceAtLeast(3)
            try {
                CharacterManager.getInstance(context).addXpToAttribute(skill.linkedAttribute, attributeXp)
                CharacterManager.getInstance(context).addXpToAttribute(AttributeType.DISCIPLINE, 2)
            } catch (e: Exception) {
                // Safeguard
            }

            result = SkillTrainResult(
                updatedSkill = updatedSkill,
                leveledUp = leveledUp,
                newLevel = newLevel,
                xpEarned = xpEarned,
                attributeXpEarned = attributeXp
            )

            val newList = currentList.toMutableList()
            newList[index] = updatedSkill
            saveSkills(newList)
            newList
        }

        if (result != null) {
            val res = result!!
            com.example.services.challenges.ChallengeEventBus.emitSkillXpGained(
                skillId = skillId,
                skillName = res.updatedSkill.nameEn,
                xpGained = xpEarned,
                leveledUp = res.leveledUp
            )
            _trainingHistory.update { currentMap ->
                val existing = currentMap[skillId].orEmpty()
                val newRecord = SkillTrainingRecord(
                    id = recordId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString(),
                    skillId = skillId,
                    xpGained = xpEarned,
                    minutes = minutes,
                    timestamp = now,
                    activityName = notes.trim()
                )
                val updatedMap = currentMap.toMutableMap()
                updatedMap[skillId] = listOf(newRecord) + existing
                saveTrainingHistory(updatedMap)
                updatedMap
            }
        }

        return result
    }

    fun addCustomSkill(
        nameEn: String,
        nameUk: String,
        category: SkillCategory,
        linkedAttribute: AttributeType,
        iconEmoji: String,
        descriptionEn: String = "",
        descriptionUk: String = "",
        colorHex: Long = 0xFF8B3DFFL,
        categories: List<String> = emptyList(),
        parentSkillId: String? = null
    ): Skill {
        val now = System.currentTimeMillis()
        val resolvedTags = if (categories.isNotEmpty()) categories else listOf(category.titleEn)
        val newSkill = Skill(
            id = "custom_" + UUID.randomUUID().toString().take(8),
            nameEn = nameEn.ifBlank { "New Skill" },
            nameUk = nameUk.ifBlank { nameEn.ifBlank { "Нова навичка" } },
            category = category,
            linkedAttribute = linkedAttribute,
            iconEmoji = iconEmoji.ifBlank { "⚡" },
            level = 1,
            currentXp = 0,
            maxXp = 100,
            totalXp = 0,
            practiceSessionsCount = 0,
            totalPracticeMinutes = 0,
            lastPracticedTimestamp = 0L,
            isCustom = true,
            descriptionEn = descriptionEn,
            descriptionUk = descriptionUk.ifBlank { descriptionEn },
            tags = resolvedTags,
            weeklyXp = 0,
            colorHex = colorHex,
            createdAt = now,
            updatedAt = now,
            currentStreak = 0,
            bestStreak = 0,
            parentSkillId = parentSkillId?.takeIf { it.isNotBlank() }
        )

        _skills.update { list ->
            val newList = list.toMutableList()
            newList.add(newSkill)
            saveSkills(newList)
            newList
        }

        return newSkill
    }

    fun updateSkill(
        skillId: String,
        name: String,
        description: String,
        iconEmoji: String,
        colorHex: Long,
        categories: List<String>
    ) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        val now = System.currentTimeMillis()
        _skills.update { list ->
            val newList = list.map { skill ->
                if (skill.id == skillId) {
                    val primaryCategory = categories.firstNotNullOfOrNull { catLabel ->
                        SkillCategory.values().find {
                            it != SkillCategory.ALL && it.titleEn.equals(catLabel, ignoreCase = true)
                        }
                    } ?: skill.category
                    skill.copy(
                        nameEn = cleanName,
                        nameUk = cleanName,
                        descriptionEn = description.trim(),
                        descriptionUk = description.trim(),
                        iconEmoji = iconEmoji.ifBlank { skill.iconEmoji },
                        colorHex = colorHex,
                        category = primaryCategory,
                        tags = if (categories.isNotEmpty()) categories else skill.tags,
                        updatedAt = now
                    )
                } else {
                    skill
                }
            }
            saveSkills(newList)
            newList
        }
    }

    fun deleteSkill(skillId: String) {
        _skills.update { list ->
            val deleted = list.find { it.id == skillId }
            val fallbackParent = deleted?.parentSkillId
            val newList = list
                .filterNot { it.id == skillId }
                .map { child ->
                    if (child.parentSkillId == skillId) child.copy(parentSkillId = fallbackParent) else child
                }
            saveSkills(newList)
            newList
        }
        _trainingHistory.update { history ->
            if (!history.containsKey(skillId)) return@update history
            val updated = history.toMutableMap()
            updated.remove(skillId)
            saveTrainingHistory(updated)
            updated
        }
    }

    fun resetAll() {
        prefs.edit().clear().apply()
        val defaults = getDefaultSkills()
        saveSkills(defaults)
        _skills.value = defaults
        _trainingHistory.value = emptyMap()
        _skillCoreIcon.value = ""
    }

    companion object {
        @Volatile
        private var INSTANCE: SkillManager? = null

        fun getInstance(context: Context): SkillManager {
            return INSTANCE ?: synchronized(this) {
                val instance = SkillManager(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
