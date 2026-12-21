package com.example.features.workspace

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.PriorityTask
import com.example.database.WorkspaceGoalEntity
import com.example.services.CurrencyService
import com.example.viewmodels.WorkspaceFinanceSummary
import com.example.viewmodels.WorkspaceProjectSummary
import com.example.viewmodels.WorkspaceUiState

@Composable
fun WorkspaceOverviewTab(
    uiState: WorkspaceUiState,
    onOpenProject: (String) -> Unit,
    onNewProjectClick: () -> Unit,
    onToggleTask: (String) -> Unit,
    onOpenTask: (PriorityTask) -> Unit,
    onOpenAllTasks: () -> Unit,
    onQuickCaptureTask: () -> Unit,
    onQuickCaptureNote: () -> Unit,
    onQuickCaptureIdea: () -> Unit,
    onViewAllGoals: () -> Unit,
    onToggleGoal: (WorkspaceGoalEntity) -> Unit,
    onOpenGoal: (WorkspaceGoalEntity) -> Unit,
    onOpenFinance: () -> Unit,
    onOpenCalendar: () -> Unit
) {
    val activeProjects = uiState.projectSummaries
        .filter { it.project.status == "ACTIVE" || it.project.status == "PLANNING" }
        .take(4)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Active Projects 2x2 Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Active Projects",
                color = WorkspaceColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "+ New Project",
                color = WorkspaceColors.NeonGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .testTag("overview_new_project_button")
                    .clickable(onClick = onNewProjectClick)
                    .padding(vertical = 4.dp, horizontal = 4.dp)
            )
        }

        if (activeProjects.isEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("overview_empty_projects_card"),
                color = WorkspaceColors.Surface.copy(alpha = 0.92f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, WorkspaceColors.Border)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "No active projects yet",
                        color = WorkspaceColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Create your first project to link Tasks, Vault Notes, Goals, Ideas & Resources.",
                        color = WorkspaceColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Button(
                        onClick = onNewProjectClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WorkspaceColors.NeonGreen,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Create Project", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            val rows = activeProjects.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { summary ->
                            ActiveProjectGridCard(
                                summary = summary,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenProject(summary.project.id) }
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 2. Two-column block: This Week (Real Tasks) & Quick Capture
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left: This Week (Shared LevelUP Tasks)
            Surface(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight()
                    .testTag("overview_this_week_card"),
                color = WorkspaceColors.Surface.copy(alpha = 0.94f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, WorkspaceColors.Border)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.clickable(onClick = onOpenCalendar)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Calendar",
                                tint = WorkspaceColors.NeonGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "This Week",
                                color = WorkspaceColors.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Tasks",
                            tint = WorkspaceColors.NeonGreen,
                            modifier = Modifier
                                .size(18.dp)
                                .testTag("overview_open_tasks_arrow")
                                .clickable(onClick = onOpenAllTasks)
                        )
                    }

                    val previewTasks = uiState.thisWeekTasks.take(4)
                    if (previewTasks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clickable(onClick = onQuickCaptureTask),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No tasks this week.\nTap + Task to add one.",
                                color = WorkspaceColors.TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        previewTasks.forEachIndexed { idx, task ->
                            if (idx > 0) {
                                HorizontalDivider(color = WorkspaceColors.Border.copy(alpha = 0.7f), thickness = 0.7.dp)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onOpenTask(task) }
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (task.completed) WorkspaceColors.NeonGreen else Color.Transparent)
                                        .border(
                                            1.3.dp,
                                            if (task.completed) WorkspaceColors.NeonGreen else WorkspaceColors.TextMuted,
                                            RoundedCornerShape(5.dp)
                                        )
                                        .clickable { onToggleTask(task.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (task.completed) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Done",
                                            tint = Color.Black,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = task.title,
                                    color = if (task.completed) WorkspaceColors.TextMuted else WorkspaceColors.TextPrimary,
                                    fontSize = 12.5.sp,
                                    textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Right: Quick Capture 2x2
            Surface(
                modifier = Modifier
                    .weight(1.0f)
                    .fillMaxHeight()
                    .testTag("overview_quick_capture_card"),
                color = WorkspaceColors.Surface.copy(alpha = 0.94f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, WorkspaceColors.Border)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = WorkspaceColors.NeonGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Quick Capture",
                            color = WorkspaceColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickCaptureButton(
                            label = "Task",
                            icon = Icons.Default.Add,
                            accent = WorkspaceColors.NeonGreen,
                            tag = "quick_capture_task",
                            modifier = Modifier.weight(1f),
                            onClick = onQuickCaptureTask
                        )
                        QuickCaptureButton(
                            label = "Note",
                            icon = Icons.Default.Description,
                            accent = WorkspaceColors.NeonGreen,
                            tag = "quick_capture_note",
                            modifier = Modifier.weight(1f),
                            onClick = onQuickCaptureNote
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickCaptureButton(
                            label = "Idea",
                            icon = Icons.Default.Lightbulb,
                            accent = WorkspaceColors.NeonGreen,
                            tag = "quick_capture_idea",
                            modifier = Modifier.weight(1f),
                            onClick = onQuickCaptureIdea
                        )
                        QuickCaptureButton(
                            label = "Project",
                            icon = Icons.Default.Folder,
                            accent = WorkspaceColors.NeonGreen,
                            tag = "quick_capture_project",
                            modifier = Modifier.weight(1f),
                            onClick = onNewProjectClick
                        )
                    }
                }
            }
        }

        // 3. Goals Summary Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("overview_goals_card"),
            color = WorkspaceColors.Surface.copy(alpha = 0.92f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, WorkspaceColors.Border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrackChanges,
                            contentDescription = null,
                            tint = WorkspaceColors.NeonGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Goals",
                            color = WorkspaceColors.TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "View All →",
                        color = WorkspaceColors.NeonGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .testTag("overview_goals_view_all")
                            .clickable(onClick = onViewAllGoals)
                    )
                }

                val previewGoals = uiState.goals.sortedBy { it.isCompleted }.take(3)
                if (previewGoals.isEmpty()) {
                    Text(
                        text = "No workspace goals yet. Tap View All → to add milestones.",
                        color = WorkspaceColors.TextMuted,
                        fontSize = 12.sp
                    )
                } else {
                    previewGoals.forEach { goal ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenGoal(goal) }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (goal.isCompleted) WorkspaceColors.NeonGreen else Color.Transparent)
                                    .border(
                                        1.3.dp,
                                        if (goal.isCompleted) WorkspaceColors.NeonGreen else WorkspaceColors.TextMuted,
                                        RoundedCornerShape(5.dp)
                                    )
                                    .clickable { onToggleGoal(goal) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (goal.isCompleted) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Done",
                                        tint = Color.Black,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }

                            Text(
                                text = goal.title,
                                color = if (goal.isCompleted) WorkspaceColors.TextMuted else WorkspaceColors.TextPrimary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1.3f)
                            )

                            val pct = if (goal.isCompleted) 100 else goal.progressPercent.coerceIn(0, 100)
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
                                            Brush.horizontalGradient(
                                                listOf(WorkspaceColors.NeonGreenDark, WorkspaceColors.NeonGreen)
                                            ),
                                            CircleShape
                                        )
                                )
                            }

                            Text(
                                text = "$pct%",
                                color = WorkspaceColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 4. Read-only Finance Summary Card (from existing WealthViewModel / Room Wealth tables)
        if (uiState.settings.showFinanceSummaryInOverview) {
            WorkspaceFinanceSummaryCard(
                finance = uiState.financeSummary,
                onOpenWealth = onOpenFinance
            )
        }
    }
}

@Composable
private fun ActiveProjectGridCard(
    summary: WorkspaceProjectSummary,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val accent = Color(summary.project.colorHex)
    Surface(
        modifier = modifier
            .testTag("workspace_active_project_${summary.project.id}")
            .clickable(onClick = onClick),
        color = WorkspaceColors.Surface.copy(alpha = 0.94f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f))
                        .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = workspaceProjectIcon(summary.project.iconName),
                        contentDescription = summary.project.title,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = summary.project.title,
                            color = WorkspaceColors.TextPrimary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${summary.progressPercent}%",
                            color = accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        text = summary.project.subtitle.ifBlank { summary.project.category },
                        color = WorkspaceColors.TextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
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
        }
    }
}

@Composable
private fun QuickCaptureButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .testTag(tag)
            .clickable(onClick = onClick),
        color = WorkspaceColors.SurfaceElevated,
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(1.dp, WorkspaceColors.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = WorkspaceColors.TextPrimary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun WorkspaceFinanceSummaryCard(
    finance: WorkspaceFinanceSummary,
    onOpenWealth: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("overview_finance_summary_card")
            .clickable(onClick = onOpenWealth),
        color = WorkspaceColors.Surface.copy(alpha = 0.92f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, WorkspaceColors.Border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        tint = WorkspaceColors.NeonGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Finance Overview",
                        color = WorkspaceColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Open Wealth →",
                    color = WorkspaceColors.NeonGreen,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FinanceMetricPill(
                    label = "Net Worth",
                    value = CurrencyService.formatUah(finance.netWorthUah),
                    valueColor = WorkspaceColors.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                FinanceMetricPill(
                    label = "30d Income",
                    value = CurrencyService.formatUah(finance.monthIncomeUah),
                    valueColor = WorkspaceColors.NeonGreen,
                    modifier = Modifier.weight(1f)
                )
                FinanceMetricPill(
                    label = "30d Expense",
                    value = CurrencyService.formatUah(finance.monthExpensesUah),
                    valueColor = WorkspaceColors.Crimson,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun FinanceMetricPill(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(WorkspaceColors.SurfaceElevated)
            .border(1.dp, WorkspaceColors.Border, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            color = WorkspaceColors.TextMuted,
            fontSize = 10.sp,
            maxLines = 1
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
