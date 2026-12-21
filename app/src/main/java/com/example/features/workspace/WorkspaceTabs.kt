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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.database.WorkspaceGoalEntity
import com.example.database.WorkspaceIdeaEntity
import com.example.database.WorkspaceResourceEntity
import com.example.viewmodels.WorkspaceGoalFilter
import com.example.viewmodels.WorkspaceIdeaFilter
import com.example.viewmodels.WorkspaceProjectFilter
import com.example.viewmodels.WorkspaceProjectSummary
import com.example.viewmodels.WorkspaceResourceCategory

@Composable
fun WorkspaceProjectsTab(
    summaries: List<WorkspaceProjectSummary>,
    onOpenProject: (String) -> Unit,
    onNewProject: () -> Unit
) {
    var filter by remember { mutableStateOf(WorkspaceProjectFilter.ALL) }
    val filtered = remember(summaries, filter) {
        when (filter) {
            WorkspaceProjectFilter.ALL -> summaries.filter { it.project.status != "ARCHIVED" }
            WorkspaceProjectFilter.ACTIVE -> summaries.filter { it.project.status == "ACTIVE" }
            WorkspaceProjectFilter.PLANNING -> summaries.filter { it.project.status == "PLANNING" }
            WorkspaceProjectFilter.COMPLETED -> summaries.filter { it.project.status == "COMPLETED" }
            WorkspaceProjectFilter.ARCHIVED -> summaries.filter { it.project.status == "ARCHIVED" }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Projects (${filtered.size})",
                color = WorkspaceColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = onNewProject,
                colors = ButtonDefaults.buttonColors(containerColor = WorkspaceColors.NeonGreen, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(34.dp).testTag("projects_tab_new_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("New Project", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WorkspaceProjectFilter.entries.forEach { f ->
                WorkspaceSelectChip(
                    label = f.name.lowercase().replaceFirstChar { it.uppercase() },
                    selected = filter == f,
                    accentColor = WorkspaceColors.NeonGreen,
                    onClick = { filter = f }
                )
            }
        }

        if (filtered.isEmpty()) {
            WorkspaceEmptySectionCard("No projects in this filter", "Tap + New Project to create one.")
        } else {
            filtered.forEach { summary ->
                ProjectListCard(summary = summary, onClick = { onOpenProject(summary.project.id) })
            }
        }
    }
}

@Composable
private fun ProjectListCard(
    summary: WorkspaceProjectSummary,
    onClick: () -> Unit
) {
    val proj = summary.project
    val accent = Color(proj.colorHex)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("project_list_card_${proj.id}")
            .clickable(onClick = onClick),
        color = WorkspaceColors.Surface.copy(alpha = 0.94f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(accent.copy(alpha = 0.16f))
                        .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = workspaceProjectIcon(proj.iconName),
                        contentDescription = proj.title,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = proj.title,
                        color = WorkspaceColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = proj.category,
                        color = WorkspaceColors.TextSecondary,
                        fontSize = 11.5.sp
                    )
                }

                StatusPillBadge(proj.status, accent)
            }

            // Live shared data stats: X Tasks • Y Notes • Z Ideas
            Text(
                text = "${summary.linkedTasksCount} Tasks • ${summary.linkedNotesCount} Notes • ${summary.linkedIdeasCount} Ideas",
                color = WorkspaceColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(WorkspaceColors.SurfaceMuted)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(summary.progressPercent.coerceIn(0, 100) / 100f)
                            .background(accent, CircleShape)
                    )
                }
                Text(
                    text = "${summary.progressPercent}%",
                    color = accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
fun WorkspaceGoalsTab(
    goals: List<WorkspaceGoalEntity>,
    projectTitleMap: Map<String, String>,
    onNewGoal: () -> Unit,
    onToggleGoal: (WorkspaceGoalEntity) -> Unit,
    onEditGoal: (WorkspaceGoalEntity) -> Unit,
    onDeleteGoal: (String) -> Unit
) {
    var filter by remember { mutableStateOf(WorkspaceGoalFilter.ALL) }
    val filtered = remember(goals, filter) {
        when (filter) {
            WorkspaceGoalFilter.ALL -> goals
            WorkspaceGoalFilter.ACTIVE -> goals.filter { !it.isCompleted }
            WorkspaceGoalFilter.COMPLETED -> goals.filter { it.isCompleted }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Goals (${filtered.size})", color = WorkspaceColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = onNewGoal,
                colors = ButtonDefaults.buttonColors(containerColor = WorkspaceColors.NeonGreen, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(34.dp).testTag("goals_tab_new_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("New Goal", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WorkspaceGoalFilter.entries.forEach { f ->
                WorkspaceSelectChip(f.name.lowercase().replaceFirstChar { it.uppercase() }, filter == f, WorkspaceColors.NeonGreen) { filter = f }
            }
        }

        if (filtered.isEmpty()) {
            WorkspaceEmptySectionCard("No goals yet", "Add measurable milestones and link them to your projects.")
        } else {
            filtered.forEach { goal ->
                val projName = goal.projectId?.let { projectTitleMap[it] }
                val pct = if (goal.isCompleted) 100 else goal.progressPercent.coerceIn(0, 100)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEditGoal(goal) },
                    color = WorkspaceColors.Surface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(1.dp, WorkspaceColors.Border)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (goal.isCompleted) WorkspaceColors.NeonGreen else Color.Transparent)
                                    .border(1.5.dp, if (goal.isCompleted) WorkspaceColors.NeonGreen else WorkspaceColors.TextMuted, RoundedCornerShape(6.dp))
                                    .clickable { onToggleGoal(goal) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (goal.isCompleted) {
                                    Icon(Icons.Default.Check, contentDescription = "Done", tint = Color.Black, modifier = Modifier.size(13.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = goal.title,
                                    color = if (goal.isCompleted) WorkspaceColors.TextMuted else WorkspaceColors.TextPrimary,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = if (goal.isCompleted) TextDecoration.LineThrough else null
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (projName != null) {
                                        Text(projName, color = WorkspaceColors.NeonGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    if (goal.deadline.isNotBlank()) {
                                        Text("Due ${goal.deadline}", color = WorkspaceColors.TextMuted, fontSize = 11.sp)
                                    }
                                }
                            }
                            IconButton(onClick = { onDeleteGoal(goal.id) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = WorkspaceColors.TextMuted, modifier = Modifier.size(18.dp))
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(WorkspaceColors.SurfaceMuted)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(pct / 100f)
                                        .background(
                                            Brush.horizontalGradient(listOf(WorkspaceColors.NeonGreenDark, WorkspaceColors.NeonGreen)),
                                            CircleShape
                                        )
                                )
                            }
                            Text("$pct%", color = WorkspaceColors.NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkspaceIdeasTab(
    ideas: List<WorkspaceIdeaEntity>,
    projectTitleMap: Map<String, String>,
    onNewIdea: () -> Unit,
    onEditIdea: (WorkspaceIdeaEntity) -> Unit,
    onCycleStatus: (WorkspaceIdeaEntity) -> Unit,
    onDeleteIdea: (String) -> Unit
) {
    var filter by remember { mutableStateOf(WorkspaceIdeaFilter.ALL) }
    val filtered = remember(ideas, filter) {
        when (filter) {
            WorkspaceIdeaFilter.ALL -> ideas.filter { it.status != "ARCHIVED" }
            WorkspaceIdeaFilter.NEW -> ideas.filter { it.status == "NEW" }
            WorkspaceIdeaFilter.IN_PROGRESS -> ideas.filter { it.status == "IN_PROGRESS" }
            WorkspaceIdeaFilter.ARCHIVED -> ideas.filter { it.status == "ARCHIVED" }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ideas (${filtered.size})", color = WorkspaceColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = onNewIdea,
                colors = ButtonDefaults.buttonColors(containerColor = WorkspaceColors.NeonGreen, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(34.dp).testTag("ideas_tab_new_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("New Idea", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WorkspaceIdeaFilter.entries.forEach { f ->
                val lbl = when (f) {
                    WorkspaceIdeaFilter.ALL -> "All"
                    WorkspaceIdeaFilter.NEW -> "New"
                    WorkspaceIdeaFilter.IN_PROGRESS -> "In Progress"
                    WorkspaceIdeaFilter.ARCHIVED -> "Archived"
                }
                WorkspaceSelectChip(lbl, filter == f, WorkspaceColors.NeonGreen) { filter = f }
            }
        }

        if (filtered.isEmpty()) {
            WorkspaceEmptySectionCard("No ideas captured yet", "Brainstorm new features, experiments, or business concepts.")
        } else {
            filtered.forEach { idea ->
                val projName = idea.projectId?.let { projectTitleMap[it] }
                val badgeColor = when (idea.status) {
                    "IN_PROGRESS" -> WorkspaceColors.Cyan
                    "ARCHIVED" -> WorkspaceColors.TextMuted
                    else -> WorkspaceColors.NeonGreen
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEditIdea(idea) },
                    color = WorkspaceColors.Surface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(1.dp, WorkspaceColors.Border)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = badgeColor, modifier = Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(idea.title, color = WorkspaceColors.TextPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(idea.category, color = WorkspaceColors.TextSecondary, fontSize = 11.sp)
                                    if (projName != null) {
                                        Text("• $projName", color = WorkspaceColors.NeonGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            StatusPillBadge(
                                status = idea.status.replace('_', ' '),
                                color = badgeColor,
                                modifier = Modifier.clickable { onCycleStatus(idea) }
                            )
                            IconButton(onClick = { onDeleteIdea(idea.id) }, modifier = Modifier.size(26.dp)) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = WorkspaceColors.TextMuted, modifier = Modifier.size(17.dp))
                            }
                        }
                        if (idea.description.isNotBlank()) {
                            Text(
                                text = idea.description,
                                color = WorkspaceColors.TextSecondary,
                                fontSize = 12.5.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkspaceResourcesTab(
    resources: List<WorkspaceResourceEntity>,
    projectTitleMap: Map<String, String>,
    onNewResource: () -> Unit,
    onEditResource: (WorkspaceResourceEntity) -> Unit,
    onDeleteResource: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(WorkspaceResourceCategory.ALL) }
    val filtered = remember(resources, selectedCategory) {
        if (selectedCategory == WorkspaceResourceCategory.ALL) resources
        else resources.filter { it.category == selectedCategory.key }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Resources (${filtered.size})", color = WorkspaceColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = onNewResource,
                colors = ButtonDefaults.buttonColors(containerColor = WorkspaceColors.NeonGreen, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(34.dp).testTag("resources_tab_new_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Resource", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WorkspaceResourceCategory.entries.forEach { cat ->
                WorkspaceSelectChip(cat.labelEn, selectedCategory == cat, WorkspaceColors.NeonGreen) { selectedCategory = cat }
            }
        }

        if (filtered.isEmpty()) {
            WorkspaceEmptySectionCard("No resources saved", "Keep links, docs, design references, and templates organized here.")
        } else {
            filtered.forEach { res ->
                val projName = res.projectId?.let { projectTitleMap[it] }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEditResource(res) },
                    color = WorkspaceColors.Surface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(1.dp, WorkspaceColors.Border)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(WorkspaceColors.Cyan.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (res.category == "LINKS") Icons.Default.Link else Icons.Default.Description,
                                contentDescription = null,
                                tint = WorkspaceColors.Cyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(res.title, color = WorkspaceColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            if (res.urlOrRef.isNotBlank()) {
                                Text(res.urlOrRef, color = WorkspaceColors.Cyan, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(res.category.lowercase().replaceFirstChar { it.uppercase() }, color = WorkspaceColors.TextMuted, fontSize = 11.sp)
                                if (projName != null) {
                                    Text("• $projName", color = WorkspaceColors.NeonGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        IconButton(onClick = { onDeleteResource(res.id) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = WorkspaceColors.TextMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusPillBadge(
    status: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = status,
            color = color,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun WorkspaceEmptySectionCard(title: String, subtitle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = WorkspaceColors.Surface.copy(alpha = 0.90f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, WorkspaceColors.Border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, color = WorkspaceColors.TextPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = WorkspaceColors.TextSecondary, fontSize = 12.sp)
        }
    }
}
