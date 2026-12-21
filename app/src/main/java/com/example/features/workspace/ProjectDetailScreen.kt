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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import com.example.PriorityTask
import com.example.database.VaultNoteEntity
import com.example.database.WorkspaceGoalEntity
import com.example.database.WorkspaceIdeaEntity
import com.example.database.WorkspaceProjectEntity
import com.example.database.WorkspaceResourceEntity
import com.example.viewmodels.WorkspaceProjectSummary

private enum class ProjectDetailTab(val label: String) {
    OVERVIEW("Overview"),
    GOALS("Goals"),
    IDEAS("Ideas"),
    RESOURCES("Resources")
}

@Composable
fun ProjectDetailScreen(
    summary: WorkspaceProjectSummary,
    linkedTasks: List<PriorityTask>,
    linkedNotes: List<VaultNoteEntity>,
    linkedGoals: List<WorkspaceGoalEntity>,
    linkedIdeas: List<WorkspaceIdeaEntity>,
    linkedResources: List<WorkspaceResourceEntity>,
    onBack: () -> Unit,
    onEditProject: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenNotes: () -> Unit,
    onAddTask: () -> Unit,
    onToggleTask: (String) -> Unit,
    onOpenTask: (PriorityTask) -> Unit,
    onAddNote: () -> Unit,
    onAddGoal: () -> Unit,
    onToggleGoal: (WorkspaceGoalEntity) -> Unit,
    onEditGoal: (WorkspaceGoalEntity) -> Unit,
    onDeleteGoal: (String) -> Unit,
    onAddIdea: () -> Unit,
    onEditIdea: (WorkspaceIdeaEntity) -> Unit,
    onCycleIdeaStatus: (WorkspaceIdeaEntity) -> Unit,
    onDeleteIdea: (String) -> Unit,
    onAddResource: () -> Unit,
    onEditResource: (WorkspaceResourceEntity) -> Unit,
    onDeleteResource: (String) -> Unit,
    onUpdateStreamProgress: (WorkspaceProjectEntity, String, Int) -> Unit,
    onOpenTeamSharing: () -> Unit
) {
    val proj = summary.project
    val accent = Color(proj.colorHex)
    var activeTab by remember { mutableStateOf(ProjectDetailTab.OVERVIEW) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("project_detail_header"),
            color = WorkspaceColors.Surface.copy(alpha = 0.96f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(WorkspaceColors.SurfaceElevated)
                            .border(1.dp, WorkspaceColors.Border, CircleShape)
                            .testTag("project_detail_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Workspace",
                            tint = WorkspaceColors.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.16f))
                            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = workspaceProjectIcon(proj.iconName),
                            contentDescription = proj.title,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = proj.title,
                            color = WorkspaceColors.TextPrimary,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = proj.category,
                            color = WorkspaceColors.TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onEditProject,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(WorkspaceColors.SurfaceElevated)
                            .border(1.dp, WorkspaceColors.Border, CircleShape)
                            .testTag("project_detail_edit_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Project",
                            tint = WorkspaceColors.NeonGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Status & Priority pills + Progress
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPillBadge(proj.status, accent)
                    val priColor = when (proj.priority) {
                        "CRITICAL" -> WorkspaceColors.Crimson
                        "HIGH" -> WorkspaceColors.Amber
                        "MEDIUM" -> WorkspaceColors.NeonGreen
                        else -> WorkspaceColors.Cyan
                    }
                    StatusPillBadge(proj.priority, priColor)
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "${summary.progressPercent}%",
                        color = accent,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(WorkspaceColors.SurfaceMuted)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(summary.progressPercent.coerceIn(0, 100) / 100f)
                            .background(
                                Brush.horizontalGradient(listOf(accent.copy(alpha = 0.75f), accent)),
                                CircleShape
                            )
                    )
                }

                // Prominent module connectors: Open Tasks (X) & Open Notes (Y)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenTasks,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("project_open_tasks_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WorkspaceColors.NeonGreen,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(Icons.Default.CheckCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Open Tasks (${linkedTasks.size})",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenNotes,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("project_open_notes_btn"),
                        border = BorderStroke(1.dp, WorkspaceColors.Cyan.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WorkspaceColors.Cyan),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Open Notes (${linkedNotes.size})",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                // Quick pre-linked actions row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProjectQuickActionPill("+ Task", WorkspaceColors.NeonGreen, "project_add_task_btn", onAddTask)
                    ProjectQuickActionPill("+ Note", WorkspaceColors.Cyan, "project_add_note_btn", onAddNote)
                    ProjectQuickActionPill("+ Goal", WorkspaceColors.Emerald, "project_add_goal_btn", onAddGoal)
                    ProjectQuickActionPill("+ Idea", WorkspaceColors.Amber, "project_add_idea_btn", onAddIdea)
                    ProjectQuickActionPill("+ Resource", WorkspaceColors.Purple, "project_add_resource_btn", onAddResource)
                }
            }
        }

        // Inner Tabs: Overview | Goals | Ideas | Resources
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProjectDetailTab.entries.forEach { tab ->
                val countSuffix = when (tab) {
                    ProjectDetailTab.OVERVIEW -> ""
                    ProjectDetailTab.GOALS -> " (${linkedGoals.size})"
                    ProjectDetailTab.IDEAS -> " (${linkedIdeas.size})"
                    ProjectDetailTab.RESOURCES -> " (${linkedResources.size})"
                }
                WorkspaceSelectChip(
                    label = "${tab.label}$countSuffix",
                    selected = activeTab == tab,
                    accentColor = WorkspaceColors.NeonGreen,
                    onClick = { activeTab = tab }
                )
            }
        }

        when (activeTab) {
            ProjectDetailTab.OVERVIEW -> {
                // Info Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = WorkspaceColors.Surface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, WorkspaceColors.Border)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Info", color = WorkspaceColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        InfoGridRow("Status", proj.status, "Priority", proj.priority)
                        InfoGridRow(
                            "Deadline",
                            proj.deadline.ifBlank { "Not set" },
                            "Owner",
                            proj.owner.ifBlank { "Me" }
                        )
                        InfoGridRow(
                            "Category",
                            proj.category,
                            "Tasks Done",
                            "${summary.completedTasksCount} / ${summary.linkedTasksCount}"
                        )

                        if (summary.tags.isNotEmpty()) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                summary.tags.forEach { tag ->
                                    StatusPillBadge("#$tag", WorkspaceColors.Cyan)
                                }
                            }
                        }

                        if (proj.description.isNotBlank()) {
                            HorizontalDivider(color = WorkspaceColors.Border)
                            Text(
                                text = proj.description,
                                color = WorkspaceColors.TextSecondary,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }

                        HorizontalDivider(color = WorkspaceColors.Border)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenTeamSharing),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (summary.collaborators.isEmpty()) "Team: Solo (Tap to invite)" else "Team: ${summary.collaborators.joinToString(", ")}",
                                color = WorkspaceColors.TextSecondary,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Manage →",
                                color = WorkspaceColors.NeonGreen,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Project Progress Streams Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = WorkspaceColors.Surface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, WorkspaceColors.Border)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Project Progress",
                            color = WorkspaceColors.TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        summary.progressStreams.forEach { stream ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stream.name,
                                    color = WorkspaceColors.TextPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.width(105.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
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
                                            .fillMaxWidth(stream.percent.coerceIn(0, 100) / 100f)
                                            .background(accent, CircleShape)
                                    )
                                }
                                Text(
                                    text = "${stream.percent}%",
                                    color = accent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(34.dp)
                                )
                                IconButton(
                                    onClick = { onUpdateStreamProgress(proj, stream.name, stream.percent - 10) },
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(WorkspaceColors.SurfaceElevated)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease ${stream.name}", tint = WorkspaceColors.TextSecondary, modifier = Modifier.size(14.dp))
                                }
                                IconButton(
                                    onClick = { onUpdateStreamProgress(proj, stream.name, stream.percent + 10) },
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(WorkspaceColors.SurfaceElevated)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase ${stream.name}", tint = WorkspaceColors.NeonGreen, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }

                // Recent Linked Tasks Preview (real shared Tasks)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = WorkspaceColors.Surface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, WorkspaceColors.Border)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Linked Tasks (${linkedTasks.size})",
                                color = WorkspaceColors.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable(onClick = onOpenTasks)
                            ) {
                                Text("View All", color = WorkspaceColors.NeonGreen, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = WorkspaceColors.NeonGreen, modifier = Modifier.size(14.dp))
                            }
                        }

                        if (linkedTasks.isEmpty()) {
                            Text(
                                text = "No tasks linked yet. Tap + Task to create one in LevelUP Tasks.",
                                color = WorkspaceColors.TextMuted,
                                fontSize = 12.sp
                            )
                        } else {
                            linkedTasks.take(4).forEach { task ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenTask(task) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(if (task.completed) WorkspaceColors.NeonGreen else Color.Transparent)
                                            .border(1.3.dp, if (task.completed) WorkspaceColors.NeonGreen else WorkspaceColors.TextMuted, RoundedCornerShape(5.dp))
                                            .clickable { onToggleTask(task.id) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (task.completed) {
                                            Icon(Icons.Default.Check, contentDescription = "Done", tint = Color.Black, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                    Text(
                                        text = task.title,
                                        color = if (task.completed) WorkspaceColors.TextMuted else WorkspaceColors.TextPrimary,
                                        fontSize = 13.sp,
                                        textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = com.example.utils.PlannerDateHelper.formatForTaskDisplay(
                                            dateStr = task.date,
                                            createdAt = task.createdAt,
                                            isCompleted = task.completed
                                        ),
                                        color = WorkspaceColors.TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            ProjectDetailTab.GOALS -> {
                if (linkedGoals.isEmpty()) {
                    WorkspaceEmptySectionCard("No goals linked to ${proj.title}", "Tap + Goal above to set project milestones.")
                } else {
                    linkedGoals.forEach { goal ->
                        val pct = if (goal.isCompleted) 100 else goal.progressPercent.coerceIn(0, 100)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEditGoal(goal) },
                            color = WorkspaceColors.Surface.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, WorkspaceColors.Border)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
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
                                        Icon(Icons.Default.Check, contentDescription = "Done", tint = Color.Black, modifier = Modifier.size(12.dp))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(goal.title, color = WorkspaceColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text("$pct% completed", color = WorkspaceColors.TextSecondary, fontSize = 11.5.sp)
                                }
                                IconButton(onClick = { onDeleteGoal(goal.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = WorkspaceColors.TextMuted, modifier = Modifier.size(17.dp))
                                }
                            }
                        }
                    }
                }
            }

            ProjectDetailTab.IDEAS -> {
                if (linkedIdeas.isEmpty()) {
                    WorkspaceEmptySectionCard("No ideas linked to ${proj.title}", "Tap + Idea above to brainstorm features.")
                } else {
                    linkedIdeas.forEach { idea ->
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
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, WorkspaceColors.Border)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = badgeColor, modifier = Modifier.size(18.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(idea.title, color = WorkspaceColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    if (idea.description.isNotBlank()) {
                                        Text(idea.description, color = WorkspaceColors.TextSecondary, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                StatusPillBadge(
                                    status = idea.status.replace('_', ' '),
                                    color = badgeColor,
                                    modifier = Modifier.clickable { onCycleIdeaStatus(idea) }
                                )
                                IconButton(onClick = { onDeleteIdea(idea.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = WorkspaceColors.TextMuted, modifier = Modifier.size(17.dp))
                                }
                            }
                        }
                    }
                }
            }

            ProjectDetailTab.RESOURCES -> {
                if (linkedResources.isEmpty()) {
                    WorkspaceEmptySectionCard("No resources linked to ${proj.title}", "Tap + Resource above to store links or docs.")
                } else {
                    linkedResources.forEach { res ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEditResource(res) },
                            color = WorkspaceColors.Surface.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, WorkspaceColors.Border)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (res.category == "LINKS") Icons.Default.Link else Icons.Default.Description,
                                    contentDescription = null,
                                    tint = WorkspaceColors.Cyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(res.title, color = WorkspaceColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    if (res.urlOrRef.isNotBlank()) {
                                        Text(res.urlOrRef, color = WorkspaceColors.Cyan, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                IconButton(onClick = { onDeleteResource(res.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = WorkspaceColors.TextMuted, modifier = Modifier.size(17.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectQuickActionPill(
    label: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .testTag(tag)
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.14f))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun InfoGridRow(
    label1: String,
    value1: String,
    label2: String,
    value2: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label1, color = WorkspaceColors.TextMuted, fontSize = 11.sp)
            Text(value1, color = WorkspaceColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(label2, color = WorkspaceColors.TextMuted, fontSize = 11.sp)
            Text(value2, color = WorkspaceColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
