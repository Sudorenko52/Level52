package com.example.features.profile.skills

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.localization.AppLanguage
import com.example.models.AttributeType
import com.example.models.Skill
import com.example.models.SkillCategory

val SKILL_COLOR_PALETTE = listOf(
    0xFF8B3DFFL, // Purple
    0xFF38BDF8L, // Cyan / Blue
    0xFFF59E0BL, // Amber / Gold
    0xFF10B981L, // Emerald
    0xFF3B82F6L, // Royal Blue
    0xFFEF4444L, // Crimson
    0xFFEC4899L  // Pink
)

val SKILL_CATEGORY_TAGS = listOf(
    "Sport",
    "Health",
    "Knowledge",
    "Career",
    "Life",
    "Mind",
    "Social"
)

@Composable
fun AddSkillDialog(
    currentLang: AppLanguage,
    initialSkill: Skill? = null,
    onDismiss: () -> Unit,
    onConfirm: (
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
    availableParentSkills: List<Skill> = emptyList(),
    onConfirmWithParent: ((
        nameEn: String,
        nameUk: String,
        category: SkillCategory,
        linkedAttribute: AttributeType,
        iconEmoji: String,
        descEn: String,
        descUk: String,
        colorHex: Long,
        categories: List<String>,
        parentSkillId: String?
    ) -> Unit)? = null
) {
    val isUk = currentLang == AppLanguage.UK
    val isEditMode = initialSkill != null

    var skillName by remember {
        mutableStateOf(initialSkill?.localizedName(isUk) ?: "")
    }
    var description by remember {
        mutableStateOf(initialSkill?.localizedDescription(isUk) ?: "")
    }
    var selectedEmoji by remember {
        mutableStateOf(initialSkill?.iconEmoji ?: "⚡")
    }
    var selectedColorHex by remember {
        mutableStateOf(initialSkill?.colorHex ?: 0xFF8B3DFFL)
    }
    var selectedCategories by remember {
        mutableStateOf(
            if (initialSkill != null && initialSkill.displayCategories.isNotEmpty()) {
                initialSkill.displayCategories
            } else {
                listOf("Life")
            }
        )
    }
    var selectedAttribute by remember {
        mutableStateOf(initialSkill?.linkedAttribute ?: AttributeType.INTELLIGENCE)
    }
    var selectedParentSkillId by remember {
        mutableStateOf<String?>(initialSkill?.parentSkillId)
    }

    val suggestedEmojis = listOf("⚡", "🎯", "🎸", "🥋", "🧘", "👨‍🍳", "💻", "📖", "♟️", "🚴", "🛠️", "💡", "🎮", "🌱")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .testTag(if (isEditMode) "edit_skill_dialog" else "add_skill_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1220)),
            border = BorderStroke(1.dp, Color(0xFF202B43))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            isEditMode && isUk -> "Редагувати навичку"
                            isEditMode -> "Edit Skill"
                            isUk -> "Створити нову навичку"
                            else -> "Create New Skill"
                        },
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFF131C31), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Skill Name *
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isUk) "Назва навички *" else "Skill Name *",
                            color = Color(0xFFCBD5E1),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedTextField(
                            value = skillName,
                            onValueChange = { skillName = it },
                            placeholder = {
                                Text(
                                    text = if (isUk) "напр. Кулінарія, Програмування..." else "e.g. Cooking, Guitar, Chess...",
                                    color = Color(0xFF64748B),
                                    fontSize = 13.sp
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("skill_name_input"),
                            textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF8B3DFF),
                                unfocusedBorderColor = Color(0xFF202B43),
                                focusedContainerColor = Color(0xFF10182A),
                                unfocusedContainerColor = Color(0xFF10182A)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                    }

                    // Description (optional)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isUk) "Опис (необов'язково)" else "Description (optional)",
                            color = Color(0xFFCBD5E1),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            placeholder = {
                                Text(
                                    text = if (isUk) "Додайте короткий опис..." else "Add a description...",
                                    color = Color(0xFF64748B),
                                    fontSize = 12.5.sp
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("skill_description_input"),
                            textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 13.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF8B3DFF),
                                unfocusedBorderColor = Color(0xFF202B43),
                                focusedContainerColor = Color(0xFF10182A),
                                unfocusedContainerColor = Color(0xFF10182A)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            maxLines = 3
                        )
                    }

                    // Icon Selection
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isUk) "Іконка" else "Icon",
                                color = Color(0xFFCBD5E1),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(Color(selectedColorHex).copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .border(1.dp, Color(selectedColorHex), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = selectedEmoji, fontSize = 17.sp)
                            }
                        }

                        suggestedEmojis.chunked(7).forEach { rowEmojis ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowEmojis.forEach { emoji ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(36.dp)
                                            .background(
                                                if (selectedEmoji == emoji) Color(0xFF8B3DFF) else Color(0xFF10182A),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .border(
                                                1.dp,
                                                if (selectedEmoji == emoji) Color(0xFFC084FC) else Color(0xFF1B263B),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable { selectedEmoji = emoji },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = emoji, fontSize = 16.sp)
                                    }
                                }
                            }
                        }
                    }

                    // Color Selection
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isUk) "Акцентний колір" else "Color",
                            color = Color(0xFFCBD5E1),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SKILL_COLOR_PALETTE.forEach { hex ->
                                val isSelected = selectedColorHex == hex
                                val swatchColor = Color(hex)
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(
                                            width = if (isSelected) 2.5.dp else 1.dp,
                                            color = if (isSelected) Color.White else Color(0xFF28354F),
                                            shape = CircleShape
                                        )
                                        .clickable { selectedColorHex = hex },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Categories (multi-select tags)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isUk) "Категорії" else "Categories",
                            color = Color(0xFFCBD5E1),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        SKILL_CATEGORY_TAGS.chunked(4).forEach { rowTags ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowTags.forEach { tag ->
                                    val isSelected = selectedCategories.contains(tag)
                                    Surface(
                                        onClick = {
                                            selectedCategories = if (isSelected) {
                                                if (selectedCategories.size > 1) selectedCategories - tag else selectedCategories
                                            } else {
                                                (selectedCategories + tag).take(3)
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) Color(0xFF8B3DFF).copy(alpha = 0.25f) else Color(0xFF10182A),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) Color(0xFF8B3DFF) else Color(0xFF202B43)
                                        )
                                    ) {
                                        Text(
                                            text = tag,
                                            color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
                                            maxLines = 1,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                                repeat(4 - rowTags.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Linked Attribute & Parent Branch (creation mode)
                    if (!isEditMode) {
                        if (availableParentSkills.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (isUk) "Зв'язок на карті (батьківський вузол)" else "Connect To (Parent Node)",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val isCoreSelected = selectedParentSkillId == null
                                    Surface(
                                        onClick = { selectedParentSkillId = null },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isCoreSelected) Color(0xFF8B3DFF).copy(alpha = 0.25f) else Color(0xFF10182A),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isCoreSelected) Color(0xFFA855F7) else Color(0xFF202B43)
                                        ),
                                        modifier = Modifier.testTag("parent_node_core")
                                    ) {
                                        Text(
                                            text = if (isUk) "✦ Ядро профілю" else "✦ Profile Core",
                                            color = if (isCoreSelected) Color.White else Color(0xFF94A3B8),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                        )
                                    }

                                    availableParentSkills.forEach { parent ->
                                        val isSelected = selectedParentSkillId == parent.id
                                        Surface(
                                            onClick = { selectedParentSkillId = parent.id },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) parent.accentColor.copy(alpha = 0.25f) else Color(0xFF10182A),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSelected) parent.accentColor else Color(0xFF202B43)
                                            ),
                                            modifier = Modifier.testTag("parent_node_${parent.id}")
                                        ) {
                                            Text(
                                                text = "${parent.iconEmoji} ${parent.localizedName(isUk)}",
                                                color = if (isSelected) Color.White else Color(0xFFCBD5E1),
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (isUk) "Пов'язана характеристика *" else "Linked Character Attribute *",
                                color = Color(0xFFCBD5E1),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            val attrs = AttributeType.values().toList()
                            attrs.chunked(3).forEach { rowAttrs ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rowAttrs.forEach { attr ->
                                        val isSelected = selectedAttribute == attr
                                        Surface(
                                            onClick = { selectedAttribute = attr },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) attr.color.copy(alpha = 0.22f) else Color(0xFF10182A),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSelected) attr.color else Color(0xFF202B43)
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(text = attr.emoji, fontSize = 12.sp)
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = attr.displayName,
                                                    color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Save / Create Button
                Button(
                    onClick = {
                        if (skillName.isNotBlank()) {
                            val primaryCategory = selectedCategories.firstNotNullOfOrNull { label ->
                                SkillCategory.values().find {
                                    it != SkillCategory.ALL && it.titleEn.equals(label, ignoreCase = true)
                                }
                            } ?: SkillCategory.LIFE
                            if (onConfirmWithParent != null) {
                                onConfirmWithParent(
                                    skillName.trim(),
                                    skillName.trim(),
                                    primaryCategory,
                                    selectedAttribute,
                                    selectedEmoji,
                                    description.trim(),
                                    description.trim(),
                                    selectedColorHex,
                                    selectedCategories,
                                    selectedParentSkillId
                                )
                            } else {
                                onConfirm(
                                    skillName.trim(),
                                    skillName.trim(),
                                    primaryCategory,
                                    selectedAttribute,
                                    selectedEmoji,
                                    description.trim(),
                                    description.trim(),
                                    selectedColorHex,
                                    selectedCategories
                                )
                            }
                            onDismiss()
                        }
                    },
                    enabled = skillName.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("confirm_create_skill_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF8B3DFF),
                        disabledContainerColor = Color(0xFF1E293B)
                    )
                ) {
                    Text(
                        text = when {
                            isEditMode && isUk -> "Зберегти зміни"
                            isEditMode -> "Save Changes"
                            isUk -> "Створити навичку"
                            else -> "Create Skill"
                        },
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
