package com.example.features.workspace

import android.content.Intent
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.PriorityTask
import com.example.database.WorkspaceIdeaEntity
import com.example.database.WorkspaceProjectEntity
import com.example.viewmodels.WorkspaceCalendarEvent
import com.example.viewmodels.WorkspaceCalendarSource
import com.example.viewmodels.WorkspaceProjectSummary
import com.example.viewmodels.WorkspaceSettingsState
import com.example.viewmodels.WorkspaceUiState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class WorkspaceMoreDestination(val title: String, val subtitle: String, val icon: ImageVector) {
    CALENDAR("Calendar", "Tasks, Planner & Deadlines", Icons.Default.CalendarMonth),
    RESOURCES("Resources", "Links, Docs & Templates", Icons.Default.FolderCopy),
    TEAM_SHARING("Team / Sharing", "Collaborators & Project Share", Icons.Default.Group),
    ARCHIVE("Archive", "Archived Projects & Ideas", Icons.Default.Archive),
    SETTINGS("Workspace Settings", "Overview & Progress Rules", Icons.Default.Settings),
    EXPORT_BACKUP("Export / Backup", "JSON Snapshot & Share", Icons.Default.Download),
    SYNC("Sync", "Unified LevelUP Data Bridge", Icons.Default.CloudSync)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceMoreBottomSheet(
    onDismiss: () -> Unit,
    onSelect: (WorkspaceMoreDestination) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = WorkspaceColors.Surface,
        contentColor = WorkspaceColors.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Workspace Tools",
                color = WorkspaceColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            WorkspaceMoreDestination.entries.forEach { dest ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("more_item_${dest.name.lowercase()}")
                        .clickable {
                            onDismiss()
                            onSelect(dest)
                        },
                    color = WorkspaceColors.SurfaceElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, WorkspaceColors.Border)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(WorkspaceColors.NeonGreen.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = dest.icon,
                                contentDescription = dest.title,
                                tint = WorkspaceColors.NeonGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dest.title, color = WorkspaceColors.TextPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                            Text(dest.subtitle, color = WorkspaceColors.TextSecondary, fontSize = 11.5.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreSubHeader(title: String, subtitle: String, onBack: () -> Unit, trailing: @Composable (() -> Unit)? = null) {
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
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = WorkspaceColors.TextPrimary, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = WorkspaceColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = WorkspaceColors.TextSecondary, fontSize = 11.5.sp)
        }
        trailing?.invoke()
    }
}

@Composable
fun WorkspaceCalendarScreen(
    events: List<WorkspaceCalendarEvent>,
    onBack: () -> Unit,
    onAddTask: () -> Unit,
    onToggleTask: (String) -> Unit,
    onOpenTask: (PriorityTask) -> Unit
) {
    var sourceFilter by remember { mutableStateOf<WorkspaceCalendarSource?>(null) }
    val filtered = remember(events, sourceFilter) {
        if (sourceFilter == null) events else events.filter { it.source == sourceFilter }
    }
    val grouped = remember(filtered) { filtered.groupBy { it.dateIso } }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MoreSubHeader(
            title = "Workspace Calendar",
            subtitle = "Aggregated from Tasks, Planner & Deadlines",
            onBack = onBack,
            trailing = {
                Button(
                    onClick = onAddTask,
                    colors = ButtonDefaults.buttonColors(containerColor = WorkspaceColors.NeonGreen, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Task", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WorkspaceSelectChip("All", sourceFilter == null, WorkspaceColors.NeonGreen) { sourceFilter = null }
            WorkspaceSelectChip("Tasks", sourceFilter == WorkspaceCalendarSource.TASK, WorkspaceColors.NeonGreen) {
                sourceFilter = WorkspaceCalendarSource.TASK
            }
            WorkspaceSelectChip("Planner", sourceFilter == WorkspaceCalendarSource.PLANNER, WorkspaceColors.Cyan) {
                sourceFilter = WorkspaceCalendarSource.PLANNER
            }
            WorkspaceSelectChip("Deadlines", sourceFilter == WorkspaceCalendarSource.PROJECT_DEADLINE, WorkspaceColors.Amber) {
                sourceFilter = WorkspaceCalendarSource.PROJECT_DEADLINE
            }
        }

        if (grouped.isEmpty()) {
            WorkspaceEmptySectionCard("No scheduled items", "Dated Tasks, Planner blocks, and Deadlines appear here automatically.")
        } else {
            grouped.forEach { (dateIso, dayEvents) ->
                Text(
                    text = dateIso,
                    color = WorkspaceColors.NeonGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
                dayEvents.forEach { ev ->
                    val badgeColor = when (ev.source) {
                        WorkspaceCalendarSource.TASK -> WorkspaceColors.NeonGreen
                        WorkspaceCalendarSource.PLANNER -> WorkspaceColors.Cyan
                        WorkspaceCalendarSource.PROJECT_DEADLINE -> Color(ev.accentColorHex)
                        WorkspaceCalendarSource.GOAL_DEADLINE -> WorkspaceColors.Purple
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = ev.taskRef != null) {
                                ev.taskRef?.let(onOpenTask)
                            },
                        color = WorkspaceColors.Surface.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, WorkspaceColors.Border)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (ev.taskRef != null) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (ev.isCompleted) WorkspaceColors.NeonGreen else Color.Transparent)
                                        .border(1.3.dp, if (ev.isCompleted) WorkspaceColors.NeonGreen else WorkspaceColors.TextMuted, RoundedCornerShape(5.dp))
                                        .clickable { onToggleTask(ev.taskRef.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (ev.isCompleted) {
                                        Icon(Icons.Default.Check, contentDescription = "Done", tint = Color.Black, modifier = Modifier.size(12.dp))
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(badgeColor)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ev.title,
                                    color = if (ev.isCompleted) WorkspaceColors.TextMuted else WorkspaceColors.TextPrimary,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = if (ev.isCompleted) TextDecoration.LineThrough else null,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (ev.time.isNotBlank()) {
                                        Text(ev.time, color = WorkspaceColors.TextSecondary, fontSize = 11.sp)
                                    }
                                    if (!ev.projectTitle.isNullOrBlank()) {
                                        Text("• ${ev.projectTitle}", color = WorkspaceColors.NeonGreen, fontSize = 11.sp)
                                    }
                                }
                            }

                            StatusPillBadge(
                                status = ev.source.name.replace("_DEADLINE", "").lowercase().replaceFirstChar { it.uppercase() },
                                color = badgeColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkspaceTeamScreen(
    summaries: List<WorkspaceProjectSummary>,
    onBack: () -> Unit,
    onUpdateCollaborators: (WorkspaceProjectEntity, List<String>) -> Unit
) {
    val context = LocalContext.current
    var newName by remember { mutableStateOf("") }
    var activeProjectForAdd by remember(summaries) {
        mutableStateOf(summaries.firstOrNull { it.project.status != "ARCHIVED" }?.project?.id)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MoreSubHeader(
            title = "Team & Sharing",
            subtitle = "Manage collaborators & share project briefs",
            onBack = onBack
        )

        val activeList = summaries.filter { it.project.status != "ARCHIVED" }
        if (activeList.isEmpty()) {
            WorkspaceEmptySectionCard("No active projects", "Create a project first to add collaborators or share updates.")
        } else {
            Surface(
                color = WorkspaceColors.Surface.copy(alpha = 0.94f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, WorkspaceColors.Border)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Invite Collaborator", color = WorkspaceColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeList.forEach { s ->
                            WorkspaceSelectChip(s.project.title, activeProjectForAdd == s.project.id, Color(s.project.colorHex)) {
                                activeProjectForAdd = s.project.id
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            WorkspaceTextField("Name or @handle", newName, { newName = it }, "@alex or Alex")
                        }
                        Button(
                            onClick = {
                                val target = activeList.find { it.project.id == activeProjectForAdd }
                                if (target != null && newName.isNotBlank()) {
                                    onUpdateCollaborators(target.project, target.collaborators + newName.trim())
                                    newName = ""
                                }
                            },
                            enabled = newName.isNotBlank() && activeProjectForAdd != null,
                            colors = ButtonDefaults.buttonColors(containerColor = WorkspaceColors.NeonGreen, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text("Add", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            activeList.forEach { s ->
                val proj = s.project
                Surface(
                    color = WorkspaceColors.Surface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, WorkspaceColors.Border)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(proj.title, color = WorkspaceColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text("${s.progressPercent}% • ${s.linkedTasksCount} tasks • ${s.linkedNotesCount} notes", color = WorkspaceColors.TextSecondary, fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    val shareBody = buildString {
                                        appendLine("LevelUP Workspace — ${proj.title}")
                                        appendLine("Status: ${proj.status} (${s.progressPercent}%)")
                                        appendLine("Tasks: ${s.completedTasksCount}/${s.linkedTasksCount} done | Notes: ${s.linkedNotesCount} | Ideas: ${s.linkedIdeasCount}")
                                        if (proj.deadline.isNotBlank()) appendLine("Deadline: ${proj.deadline}")
                                    }
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareBody)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share ${proj.title}"))
                                },
                                border = BorderStroke(1.dp, WorkspaceColors.NeonGreen.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = WorkspaceColors.NeonGreen),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Share", fontSize = 12.sp)
                            }
                        }

                        if (s.collaborators.isEmpty()) {
                            Text("Solo project — no collaborators yet", color = WorkspaceColors.TextMuted, fontSize = 12.sp)
                        } else {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                s.collaborators.forEach { member ->
                                    StatusPillBadge(
                                        status = "$member ✕",
                                        color = WorkspaceColors.Cyan,
                                        modifier = Modifier.clickable {
                                            onUpdateCollaborators(proj, s.collaborators.filter { it != member })
                                        }
                                    )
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
fun WorkspaceArchiveScreen(
    archivedProjects: List<WorkspaceProjectSummary>,
    archivedIdeas: List<WorkspaceIdeaEntity>,
    onBack: () -> Unit,
    onRestoreProject: (WorkspaceProjectEntity) -> Unit,
    onDeleteProject: (String) -> Unit,
    onRestoreIdea: (WorkspaceIdeaEntity) -> Unit,
    onDeleteIdea: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MoreSubHeader("Archive", "Archived Projects & Ideas", onBack = onBack)

        if (archivedProjects.isEmpty() && archivedIdeas.isEmpty()) {
            WorkspaceEmptySectionCard("Archive is empty", "Archived projects and ideas will appear here.")
        } else {
            if (archivedProjects.isNotEmpty()) {
                Text("Archived Projects (${archivedProjects.size})", color = WorkspaceColors.TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                archivedProjects.forEach { s ->
                    Surface(
                        color = WorkspaceColors.Surface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, WorkspaceColors.Border)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.project.title, color = WorkspaceColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(s.project.category, color = WorkspaceColors.TextMuted, fontSize = 11.5.sp)
                            }
                            IconButton(onClick = { onRestoreProject(s.project) }) {
                                Icon(Icons.Default.Restore, contentDescription = "Restore", tint = WorkspaceColors.NeonGreen)
                            }
                            IconButton(onClick = { onDeleteProject(s.project.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = WorkspaceColors.Crimson)
                            }
                        }
                    }
                }
            }
            if (archivedIdeas.isNotEmpty()) {
                Text("Archived Ideas (${archivedIdeas.size})", color = WorkspaceColors.TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                archivedIdeas.forEach { idea ->
                    Surface(
                        color = WorkspaceColors.Surface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, WorkspaceColors.Border)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(idea.title, color = WorkspaceColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(idea.category, color = WorkspaceColors.TextMuted, fontSize = 11.5.sp)
                            }
                            IconButton(onClick = { onRestoreIdea(idea) }) {
                                Icon(Icons.Default.Restore, contentDescription = "Restore", tint = WorkspaceColors.NeonGreen)
                            }
                            IconButton(onClick = { onDeleteIdea(idea.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = WorkspaceColors.Crimson)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkspaceSettingsScreen(
    settings: WorkspaceSettingsState,
    onBack: () -> Unit,
    onUpdateSettings: (WorkspaceSettingsState) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MoreSubHeader("Workspace Settings", "Customize Overview & Progress Calculation", onBack = onBack)

        SettingsToggleCard(
            title = "Show Finance Overview in Workspace",
            subtitle = "Display read-only Net Worth, Income & Expenses from Wealth",
            checked = settings.showFinanceSummaryInOverview,
            onCheckedChange = { onUpdateSettings(settings.copy(showFinanceSummaryInOverview = it)) }
        )
        SettingsToggleCard(
            title = "Auto-Compute Project Progress",
            subtitle = "Derive project % automatically from linked LevelUP Tasks & Goals",
            checked = settings.autoComputeProjectProgress,
            onCheckedChange = { onUpdateSettings(settings.copy(autoComputeProjectProgress = it)) }
        )
        SettingsToggleCard(
            title = "Real-time Unified Sync",
            subtitle = "Keep Tasks, Vault Notes, Planner & Wealth continuously synchronized",
            checked = settings.autoSyncEnabled,
            onCheckedChange = { onUpdateSettings(settings.copy(autoSyncEnabled = it)) }
        )
    }
}

@Composable
private fun SettingsToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        color = WorkspaceColors.Surface.copy(alpha = 0.94f),
        shape = RoundedCornerShape(15.dp),
        border = BorderStroke(1.dp, WorkspaceColors.Border)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, color = WorkspaceColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = WorkspaceColors.TextSecondary, fontSize = 11.5.sp)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedTrackColor = WorkspaceColors.NeonGreen)
            )
        }
    }
}

@Composable
fun WorkspaceExportBackupScreen(
    lastBackupTimestamp: Long,
    onBack: () -> Unit,
    onExportJson: suspend () -> String
) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var exportedJson by remember { mutableStateOf("") }
    var copiedFeedback by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MoreSubHeader("Export / Backup", "Generate a portable JSON backup of Workspace", onBack = onBack)

        Surface(
            color = WorkspaceColors.Surface.copy(alpha = 0.94f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, WorkspaceColors.Border)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val backupText = if (lastBackupTimestamp > 0L) {
                    "Last backup: ${SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(lastBackupTimestamp))}"
                } else {
                    "No backup generated yet"
                }
                Text(backupText, color = WorkspaceColors.TextSecondary, fontSize = 12.5.sp)

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            scope.launch {
                                exportedJson = onExportJson()
                                copiedFeedback = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WorkspaceColors.NeonGreen, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generate JSON", fontWeight = FontWeight.Bold)
                    }

                    if (exportedJson.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(exportedJson))
                                copiedFeedback = true
                            },
                            border = BorderStroke(1.dp, WorkspaceColors.Cyan.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WorkspaceColors.Cyan),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (copiedFeedback) "Copied" else "Copy")
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/json"
                                    putExtra(Intent.EXTRA_TEXT, exportedJson)
                                }
                                context.startActivity(Intent.createChooser(intent, "Export LevelUP Workspace"))
                            },
                            border = BorderStroke(1.dp, WorkspaceColors.Border),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WorkspaceColors.TextPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
                        }
                    }
                }

                if (exportedJson.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(WorkspaceColors.Bg)
                            .border(1.dp, WorkspaceColors.Border, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = exportedJson,
                            color = WorkspaceColors.NeonGreen,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WorkspaceSyncScreen(
    uiState: WorkspaceUiState,
    onBack: () -> Unit,
    onTriggerSync: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MoreSubHeader("Unified Data Sync", "Single Data System → Many Views", onBack = onBack)

        Surface(
            color = WorkspaceColors.Surface.copy(alpha = 0.94f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, WorkspaceColors.NeonGreen.copy(alpha = 0.35f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val formattedSync = SimpleDateFormat("MMM dd, yyyy HH:mm:ss", Locale.getDefault())
                    .format(Date(uiState.settings.lastSyncTimestamp))
                Text(
                    text = "Live Room Database Bridge Active",
                    color = WorkspaceColors.NeonGreen,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Last verified: $formattedSync",
                    color = WorkspaceColors.TextSecondary,
                    fontSize = 12.sp
                )
                HorizontalDivider(color = WorkspaceColors.Border)
                SyncCountRow("Shared LevelUP Tasks", uiState.allTasks.size)
                SyncCountRow("Shared Vault Notes", uiState.allNotes.size)
                SyncCountRow("Wealth Accounts Linked", uiState.financeSummary.accountsCount)
                SyncCountRow("Workspace Projects", uiState.projectSummaries.size)
                SyncCountRow("Workspace Goals", uiState.goals.size)
                SyncCountRow("Workspace Ideas", uiState.ideas.size)
                SyncCountRow("Workspace Resources", uiState.resources.size)

                Button(
                    onClick = onTriggerSync,
                    colors = ButtonDefaults.buttonColors(containerColor = WorkspaceColors.NeonGreen, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Verify & Sync Now", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SyncCountRow(label: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = WorkspaceColors.TextSecondary, fontSize = 13.sp)
        Text(count.toString(), color = WorkspaceColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
