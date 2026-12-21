package com.example.features.workspace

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.database.WorkspaceGoalEntity
import com.example.database.WorkspaceIdeaEntity
import com.example.database.WorkspaceProjectEntity
import com.example.database.WorkspaceResourceEntity
import com.example.viewmodels.WorkspaceResourceCategory

@Composable
fun ProjectEditorDialog(
    initialProject: WorkspaceProjectEntity? = null,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        subtitle: String,
        category: String,
        description: String,
        status: String,
        priority: String,
        deadline: String,
        owner: String,
        tagsCsv: String,
        iconName: String,
        colorHex: Long,
        manualProgress: Int?
    ) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var title by remember { mutableStateOf(initialProject?.title ?: "") }
    var subtitle by remember { mutableStateOf(initialProject?.subtitle ?: "") }
    var category by remember { mutableStateOf(initialProject?.category ?: "App / Development") }
    var description by remember { mutableStateOf(initialProject?.description ?: "") }
    var status by remember { mutableStateOf(initialProject?.status ?: "ACTIVE") }
    var priority by remember { mutableStateOf(initialProject?.priority ?: "MEDIUM") }
    var deadline by remember { mutableStateOf(initialProject?.deadline ?: "") }
    var owner by remember { mutableStateOf(initialProject?.owner ?: "Me") }
    var tagsCsv by remember { mutableStateOf(initialProject?.tagsCsv ?: "") }
    var iconName by remember { mutableStateOf(initialProject?.iconName ?: "rocket") }
    var colorHex by remember { mutableStateOf(initialProject?.colorHex ?: 0xFFA3E635L) }
    var useManualProgress by remember { mutableStateOf(initialProject?.manualProgress != null) }
    var manualProgress by remember { mutableFloatStateOf((initialProject?.manualProgress ?: 0).toFloat()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.88f),
            shape = RoundedCornerShape(22.dp),
            color = WorkspaceColors.Surface,
            border = BorderStroke(1.dp, WorkspaceColors.Border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialProject == null) "New Project" else "Edit Project",
                        color = WorkspaceColors.TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = WorkspaceColors.TextSecondary)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WorkspaceTextField("Project Title *", title, { title = it }, "e.g. LevelUP")
                    WorkspaceTextField("Category / Subtitle", category, { category = it; if (subtitle.isBlank()) subtitle = it }, "e.g. App / Development")
                    WorkspaceTextField("Short Subtitle", subtitle, { subtitle = it }, "e.g. Core RPG Platform")

                    Text("Status", color = WorkspaceColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("ACTIVE", "PLANNING", "COMPLETED", "ARCHIVED").forEach { st ->
                            WorkspaceSelectChip(
                                label = st.lowercase().replaceFirstChar { it.uppercase() },
                                selected = status == st,
                                accentColor = WorkspaceColors.NeonGreen,
                                onClick = { status = st }
                            )
                        }
                    }

                    Text("Priority", color = WorkspaceColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("CRITICAL", "HIGH", "MEDIUM", "LOW").forEach { pr ->
                            val c = when (pr) {
                                "CRITICAL" -> WorkspaceColors.Crimson
                                "HIGH" -> WorkspaceColors.Amber
                                "MEDIUM" -> WorkspaceColors.NeonGreen
                                else -> WorkspaceColors.Cyan
                            }
                            WorkspaceSelectChip(
                                label = pr.lowercase().replaceFirstChar { it.uppercase() },
                                selected = priority == pr,
                                accentColor = c,
                                onClick = { priority = pr }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            WorkspaceTextField("Deadline (YYYY-MM-DD)", deadline, { deadline = it }, "2026-12-31")
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            WorkspaceTextField("Owner", owner, { owner = it }, "Me")
                        }
                    }

                    WorkspaceTextField("Tags (comma separated)", tagsCsv, { tagsCsv = it }, "Android, AI, Launch")

                    Text("Icon & Accent", color = WorkspaceColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        workspaceProjectIconOptions.forEach { (key, label) ->
                            val isSel = iconName == key
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSel) Color(colorHex).copy(alpha = 0.2f) else WorkspaceColors.SurfaceElevated)
                                    .border(
                                        1.dp,
                                        if (isSel) Color(colorHex) else WorkspaceColors.Border,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { iconName = key },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = workspaceProjectIcon(key),
                                    contentDescription = label,
                                    tint = if (isSel) Color(colorHex) else WorkspaceColors.TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        workspaceAccentOptions.forEach { hex ->
                            val isSel = colorHex == hex
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (isSel) 2.5.dp else 0.dp,
                                        color = if (isSel) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { colorHex = hex }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Manual Progress Override", color = WorkspaceColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Off = auto-computed from linked tasks & goals", color = WorkspaceColors.TextMuted, fontSize = 11.sp)
                        }
                        Switch(
                            checked = useManualProgress,
                            onCheckedChange = { useManualProgress = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = WorkspaceColors.NeonGreen)
                        )
                    }
                    if (useManualProgress) {
                        Column {
                            Text("Progress: ${manualProgress.toInt()}%", color = WorkspaceColors.NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Slider(
                                value = manualProgress,
                                onValueChange = { manualProgress = it },
                                valueRange = 0f..100f,
                                colors = SliderDefaults.colors(
                                    thumbColor = WorkspaceColors.NeonGreen,
                                    activeTrackColor = WorkspaceColors.NeonGreen
                                )
                            )
                        }
                    }

                    WorkspaceTextField("Description", description, { description = it }, "Project scope & notes...", singleLine = false)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onDelete != null) {
                        OutlinedButton(
                            onClick = onDelete,
                            border = BorderStroke(1.dp, WorkspaceColors.Crimson.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WorkspaceColors.Crimson),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Delete")
                        }
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(
                                    title,
                                    subtitle.ifBlank { category },
                                    category,
                                    description,
                                    status,
                                    priority,
                                    deadline,
                                    owner,
                                    tagsCsv,
                                    iconName,
                                    colorHex,
                                    if (useManualProgress) manualProgress.toInt() else null
                                )
                            }
                        },
                        enabled = title.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WorkspaceColors.NeonGreen,
                            contentColor = Color(0xFF061004)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (initialProject == null) "Create Project" else "Save Project", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun GoalEditorDialog(
    initialGoal: WorkspaceGoalEntity? = null,
    projects: List<WorkspaceProjectEntity>,
    defaultProjectId: String? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, projectId: String?, progress: Int, deadline: String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var title by remember { mutableStateOf(initialGoal?.title ?: "") }
    var description by remember { mutableStateOf(initialGoal?.description ?: "") }
    var selectedProjectId by remember { mutableStateOf(initialGoal?.projectId ?: defaultProjectId) }
    var progress by remember { mutableFloatStateOf((initialGoal?.progressPercent ?: 0).toFloat()) }
    var deadline by remember { mutableStateOf(initialGoal?.deadline ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = WorkspaceColors.Surface,
            border = BorderStroke(1.dp, WorkspaceColors.Border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialGoal == null) "New Goal" else "Edit Goal",
                        color = WorkspaceColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = WorkspaceColors.TextSecondary)
                    }
                }
                WorkspaceTextField("Goal Title *", title, { title = it }, "e.g. Release LevelUP v1.0")
                WorkspaceTextField("Deadline (optional YYYY-MM-DD)", deadline, { deadline = it }, "2026-12-15")
                ProjectPickerRow(projects, selectedProjectId) { selectedProjectId = it }
                Column {
                    Text("Progress: ${progress.toInt()}%", color = WorkspaceColors.NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Slider(
                        value = progress,
                        onValueChange = { progress = it },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = WorkspaceColors.NeonGreen,
                            activeTrackColor = WorkspaceColors.NeonGreen
                        )
                    )
                }
                WorkspaceTextField("Details", description, { description = it }, "Milestone notes...", singleLine = false)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    if (onDelete != null) {
                        OutlinedButton(
                            onClick = onDelete,
                            border = BorderStroke(1.dp, WorkspaceColors.Crimson.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WorkspaceColors.Crimson),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Delete") }
                    }
                    Button(
                        onClick = { if (title.isNotBlank()) onSave(title, description, selectedProjectId, progress.toInt(), deadline) },
                        enabled = title.isNotBlank(),
                        modifier = Modifier.weight(1f).height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WorkspaceColors.NeonGreen, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Save Goal", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
fun IdeaEditorDialog(
    initialIdea: WorkspaceIdeaEntity? = null,
    projects: List<WorkspaceProjectEntity>,
    defaultProjectId: String? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, category: String, status: String, projectId: String?) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var title by remember { mutableStateOf(initialIdea?.title ?: "") }
    var description by remember { mutableStateOf(initialIdea?.description ?: "") }
    var category by remember { mutableStateOf(initialIdea?.category ?: "Feature") }
    var status by remember { mutableStateOf(initialIdea?.status ?: "NEW") }
    var selectedProjectId by remember { mutableStateOf(initialIdea?.projectId ?: defaultProjectId) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = WorkspaceColors.Surface,
            border = BorderStroke(1.dp, WorkspaceColors.Border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialIdea == null) "New Idea" else "Edit Idea",
                        color = WorkspaceColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = WorkspaceColors.TextSecondary)
                    }
                }
                WorkspaceTextField("Idea Title *", title, { title = it }, "e.g. Offline sync mode")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Feature", "Business", "Design", "Content", "General").forEach { cat ->
                        WorkspaceSelectChip(cat, category == cat, WorkspaceColors.NeonGreen) { category = cat }
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("NEW" to "New", "IN_PROGRESS" to "In Progress", "ARCHIVED" to "Archived").forEach { (key, lbl) ->
                        WorkspaceSelectChip(lbl, status == key, WorkspaceColors.Cyan) { status = key }
                    }
                }
                ProjectPickerRow(projects, selectedProjectId) { selectedProjectId = it }
                WorkspaceTextField("Description", description, { description = it }, "Describe your idea...", singleLine = false)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    if (onDelete != null) {
                        OutlinedButton(
                            onClick = onDelete,
                            border = BorderStroke(1.dp, WorkspaceColors.Crimson.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WorkspaceColors.Crimson),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Delete") }
                    }
                    Button(
                        onClick = { if (title.isNotBlank()) onSave(title, description, category, status, selectedProjectId) },
                        enabled = title.isNotBlank(),
                        modifier = Modifier.weight(1f).height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WorkspaceColors.NeonGreen, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Save Idea", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
fun ResourceEditorDialog(
    initialResource: WorkspaceResourceEntity? = null,
    projects: List<WorkspaceProjectEntity>,
    defaultProjectId: String? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, urlOrRef: String, category: String, projectId: String?) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var title by remember { mutableStateOf(initialResource?.title ?: "") }
    var description by remember { mutableStateOf(initialResource?.description ?: "") }
    var urlOrRef by remember { mutableStateOf(initialResource?.urlOrRef ?: "") }
    var category by remember { mutableStateOf(initialResource?.category ?: "LINKS") }
    var selectedProjectId by remember { mutableStateOf(initialResource?.projectId ?: defaultProjectId) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = WorkspaceColors.Surface,
            border = BorderStroke(1.dp, WorkspaceColors.Border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialResource == null) "New Resource" else "Edit Resource",
                        color = WorkspaceColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = WorkspaceColors.TextSecondary)
                    }
                }
                WorkspaceTextField("Resource Title *", title, { title = it }, "e.g. Figma Design Kit")
                WorkspaceTextField("URL / Document Reference", urlOrRef, { urlOrRef = it }, "https://... or path")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WorkspaceResourceCategory.entries.filter { it != WorkspaceResourceCategory.ALL }.forEach { cat ->
                        WorkspaceSelectChip(cat.labelEn, category == cat.key, WorkspaceColors.NeonGreen) { category = cat.key }
                    }
                }
                ProjectPickerRow(projects, selectedProjectId) { selectedProjectId = it }
                WorkspaceTextField("Notes", description, { description = it }, "Context or usage notes...", singleLine = false)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    if (onDelete != null) {
                        OutlinedButton(
                            onClick = onDelete,
                            border = BorderStroke(1.dp, WorkspaceColors.Crimson.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WorkspaceColors.Crimson),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Delete") }
                    }
                    Button(
                        onClick = { if (title.isNotBlank()) onSave(title, description, urlOrRef, category, selectedProjectId) },
                        enabled = title.isNotBlank(),
                        modifier = Modifier.weight(1f).height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WorkspaceColors.NeonGreen, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Save Resource", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun ProjectPickerRow(
    projects: List<WorkspaceProjectEntity>,
    selectedProjectId: String?,
    onSelect: (String?) -> Unit
) {
    if (projects.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Linked Project (optional)", color = WorkspaceColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WorkspaceSelectChip("None", selectedProjectId == null, WorkspaceColors.TextSecondary) { onSelect(null) }
            projects.filter { it.status != "ARCHIVED" }.forEach { proj ->
                WorkspaceSelectChip(proj.title, selectedProjectId == proj.id, Color(proj.colorHex)) { onSelect(proj.id) }
            }
        }
    }
}

@Composable
fun WorkspaceTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        placeholder = { Text(placeholder, color = WorkspaceColors.TextMuted, fontSize = 13.sp) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        maxLines = if (singleLine) 1 else 4,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = WorkspaceColors.NeonGreen,
            unfocusedBorderColor = WorkspaceColors.Border,
            focusedContainerColor = WorkspaceColors.SurfaceElevated,
            unfocusedContainerColor = WorkspaceColors.SurfaceElevated,
            focusedTextColor = WorkspaceColors.TextPrimary,
            unfocusedTextColor = WorkspaceColors.TextPrimary,
            focusedLabelColor = WorkspaceColors.NeonGreen,
            unfocusedLabelColor = WorkspaceColors.TextSecondary
        )
    )
}

@Composable
fun WorkspaceSelectChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accentColor.copy(alpha = 0.16f) else WorkspaceColors.SurfaceElevated)
            .border(
                1.dp,
                if (selected) accentColor else WorkspaceColors.Border,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = if (selected) accentColor else WorkspaceColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
