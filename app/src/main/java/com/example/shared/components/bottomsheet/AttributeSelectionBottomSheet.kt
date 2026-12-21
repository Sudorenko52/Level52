package com.example.shared.components.bottomsheet

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.models.AttributeType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class AttributeOptionItem(
    val id: String?, // null for None
    val displayName: String,
    val description: String,
    val iconEmoji: String,
    val colorHex: Long
)

val defaultAttributeOptions = listOf(
    AttributeOptionItem(
        id = AttributeType.STRENGTH.id,
        displayName = "Strength",
        description = "Increase physical power and endurance.",
        iconEmoji = "💪",
        colorHex = 0xFFFF3B30 // Red
    ),
    AttributeOptionItem(
        id = AttributeType.INTELLIGENCE.id,
        displayName = "Intelligence",
        description = "Improve knowledge and learning.",
        iconEmoji = "🧠",
        colorHex = 0xFFA855F7 // Purple
    ),
    AttributeOptionItem(
        id = AttributeType.VITALITY.id,
        displayName = "Vitality",
        description = "Improve health and recovery.",
        iconEmoji = "❤️",
        colorHex = 0xFF22C55E // Green
    ),
    AttributeOptionItem(
        id = AttributeType.WEALTH.id,
        displayName = "Wealth",
        description = "Develop financial skills.",
        iconEmoji = "💰",
        colorHex = 0xFFF97316 // Orange
    ),
    AttributeOptionItem(
        id = AttributeType.CHARISMA.id,
        displayName = "Charisma",
        description = "Improve communication and social influence.",
        iconEmoji = "✨",
        colorHex = 0xFFEAB308 // Gold
    ),
    AttributeOptionItem(
        id = null,
        displayName = "None",
        description = "Do not assign a primary attribute.",
        iconEmoji = "⚡",
        colorHex = 0xFF64748B // Gray
    )
)

/**
 * Modern RPG-style Field Trigger for selecting Character Attribute
 */
@Composable
fun AttributeSelectorField(
    selectedAttributeId: String?,
    onFieldClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "CHARACTER ATTRIBUTE",
    optionalTag: String = "(OPTIONAL)"
) {
    val selectedItem = defaultAttributeOptions.find {
        it.id != null && (it.id.equals(selectedAttributeId, ignoreCase = true) || it.displayName.equals(selectedAttributeId, ignoreCase = true))
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            Text(
                text = label,
                color = Color(0xFF94A3B8),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            if (optionalTag.isNotEmpty()) {
                Text(
                    text = optionalTag,
                    color = Color(0xFF64748B),
                    fontSize = 11.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF13162C))
                .border(
                    BorderStroke(
                        1.dp,
                        if (selectedItem != null) Color(selectedItem.colorHex).copy(alpha = 0.4f) else Color(0xFF1E213D)
                    ),
                    RoundedCornerShape(12.dp)
                )
                .clickable { onFieldClick() }
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (selectedItem != null) {
                        Text(
                            text = selectedItem.iconEmoji,
                            fontSize = 18.sp
                        )
                        Text(
                            text = selectedItem.displayName,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            text = "None",
                            color = Color(0xFF64748B),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Select Attribute",
                    tint = Color(0xFF9CA3AF),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Premium RPG-styled Bottom Sheet Selector for Character Attributes
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttributeSelectionBottomSheet(
    selectedAttributeId: String?,
    onAttributeSelected: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var tempSelectedId by remember { mutableStateOf(selectedAttributeId) }
    var clickedItemId by remember { mutableStateOf<String?>(null) }
    var isSelecting by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onDismiss() },
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1122)),
                border = BorderStroke(1.dp, Color(0xFF1E213D)),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* Consume clicks inside sheet */ }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    // Top Drag Handle Bar
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = 16.dp)
                            .width(40.dp)
                            .height(4.dp)
                            .background(Color(0xFF333752), CircleShape)
                    )

                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Choose Main Attribute",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = "Select which attribute this task or habit will improve.",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 20.dp)
                    )

                    // Attribute Option Cards List
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 480.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        defaultAttributeOptions.forEach { item ->
                            val isSelected = (item.id == null && tempSelectedId == null) ||
                                    (item.id != null && tempSelectedId != null &&
                                            (item.id.equals(tempSelectedId, ignoreCase = true) || item.displayName.equals(tempSelectedId, ignoreCase = true)))

                            val isClicked = clickedItemId == item.displayName

                            // Scale animation on click (~102%)
                            val targetScale = if (isClicked) 1.02f else 1.0f
                            val animatedScale by animateFloatAsState(
                                targetValue = targetScale,
                                animationSpec = tween(durationMillis = 120),
                                label = "scaleAnim"
                            )

                            val accentColor = Color(item.colorHex)

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .scale(animatedScale)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) {
                                            accentColor.copy(alpha = 0.08f)
                                        } else {
                                            Color(0xFF13162C)
                                        }
                                    )
                                    .border(
                                        BorderStroke(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) accentColor else Color(0xFF1E213D)
                                        ),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable(enabled = !isSelecting) {
                                        if (isSelecting) return@clickable
                                        isSelecting = true
                                        clickedItemId = item.displayName
                                        tempSelectedId = item.id

                                        coroutineScope.launch {
                                            delay(180) // Short feedback delay for glow & scale effect
                                            onAttributeSelected(item.id)
                                            onDismiss()
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        // Colored Icon Box (Icon container)
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .background(
                                                    color = accentColor.copy(alpha = 0.15f),
                                                    shape = RoundedCornerShape(12.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = item.iconEmoji,
                                                fontSize = 22.sp
                                            )
                                        }

                                        // Title & Description
                                        Column {
                                            Text(
                                                text = item.displayName,
                                                color = Color.White,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = item.description,
                                                color = Color(0xFF94A3B8),
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Selection Indicator (Check mark on right)
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .background(accentColor, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}
