package com.example.features.vault

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.database.VaultNoteEntity
import com.example.viewmodels.VaultCategory
import com.example.viewmodels.VaultSortOrder
import com.example.viewmodels.VaultUiState
import com.example.viewmodels.VaultViewModel
import com.example.localization.LocalStrings
import com.example.localization.AppStrings
import com.example.localization.getLocalizedTitle
import java.text.SimpleDateFormat
import java.util.*

import androidx.compose.foundation.border
import com.example.database.WorkspaceProjectEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
    viewModel: VaultViewModel,
    onBack: () -> Unit,
    projectFilterTitle: String? = null,
    onClearProjectFilter: (() -> Unit)? = null,
    availableProjects: List<WorkspaceProjectEntity> = emptyList(),
    defaultProjectId: String? = null
) {
    val s = LocalStrings.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    var noteToEdit by remember { mutableStateOf<VaultNoteEntity?>(null) }
    
    Scaffold(
        containerColor = Color(0xFF090A0F),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.displayCutout,
                title = {
                    Column {
                        Text(
                            text = if (projectFilterTitle != null) "${s.vault} • $projectFilterTitle" else s.vault,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = s.vaultSubtitle,
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .background(Color(0xFF8D6EFD).copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = s.createNote,
                            tint = Color(0xFF8D6EFD)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF090A0F)
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.projectFilterId != null && projectFilterTitle != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFA3E635).copy(alpha = 0.12f))
                        .border(1.dp, Color(0xFFA3E635).copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Project: $projectFilterTitle",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (onClearProjectFilter != null) {
                        Text(
                            text = "Show All",
                            color = Color(0xFFA3E635),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onClearProjectFilter() }
                        )
                    }
                }
            }
            // Search Bar & Sort
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = { Text(s.searchNotes, color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = s.search, tint = Color.Gray) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF8D6EFD),
                        unfocusedBorderColor = Color.DarkGray,
                        focusedContainerColor = Color(0xFF161823),
                        unfocusedContainerColor = Color(0xFF161823),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )
                
                var showSortMenu by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(Icons.Default.Tune, contentDescription = "Sort", tint = Color.Gray)
                    }
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false },
                        modifier = Modifier.background(Color(0xFF1E1E2E))
                    ) {
                        DropdownMenuItem(
                            text = { Text(s.sortNewest, color = Color.White) },
                            onClick = { 
                                viewModel.setSortOrder(VaultSortOrder.NEWEST)
                                showSortMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(s.sortOldest, color = Color.White) },
                            onClick = { 
                                viewModel.setSortOrder(VaultSortOrder.OLDEST)
                                showSortMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(s.sortAlphabetical, color = Color.White) },
                            onClick = { 
                                viewModel.setSortOrder(VaultSortOrder.ALPHABETICAL)
                                showSortMenu = false
                            }
                        )
                    }
                }
            }
            
            // Categories
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(VaultCategory.entries) { category ->
                    val isSelected = uiState.selectedCategory == category
                    val categoryTitle = category.getLocalizedTitle(s)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) Color(category.color) else Color(0xFF161823))
                            .clickable { viewModel.selectCategory(category) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (category == VaultCategory.ALL) categoryTitle else "${category.iconRes} $categoryTitle",
                            color = if (isSelected) Color.White else Color.Gray,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Notes Grid
            if (uiState.notes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = "Empty",
                            tint = Color.DarkGray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(s.vaultEmpty, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(s.vaultEmptySubtitle, color = Color.Gray, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD))
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Create")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.createNote)
                        }
                    }
                }
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalItemSpacing = 12.dp
                ) {
                    items(uiState.notes) { note ->
                        VaultNoteCard(
                            note = note,
                            onClick = { noteToEdit = note },
                            onTogglePin = { viewModel.togglePin(note) },
                            onDelete = { viewModel.deleteNote(note) }
                        )
                    }
                    
                    item(span = androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan.FullLine) {
                        Spacer(modifier = Modifier.height(110.dp))
                    }
                }
            }
        }
    }
    
    // Editor BottomSheet/Dialog
    if (showCreateDialog || noteToEdit != null) {
        VaultNoteEditor(
            initialNote = noteToEdit,
            availableProjects = availableProjects,
            defaultProjectId = defaultProjectId ?: uiState.projectFilterId,
            onDismiss = {
                showCreateDialog = false
                noteToEdit = null
            },
            onSave = { title, content, category, projectId ->
                if (noteToEdit != null) {
                    viewModel.updateNote(
                        note = noteToEdit!!,
                        newTitle = title,
                        newContent = content,
                        newCategory = category,
                        projectId = projectId,
                        updateProjectLink = true
                    )
                } else {
                    viewModel.addNote(title, content, category, projectId = projectId)
                }
                showCreateDialog = false
                noteToEdit = null
            }
        )
    }
}

@Composable
fun VaultNoteCard(
    note: VaultNoteEntity,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalStrings.current
    val categoryInfo = VaultCategory.entries.find { it.title == note.category } ?: VaultCategory.ALL
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161823))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (categoryInfo != VaultCategory.ALL) {
                        Text(text = categoryInfo.iconRes, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = categoryInfo.getLocalizedTitle(s), color = Color(categoryInfo.color), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onTogglePin, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = if (note.isPinned) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = if (note.isPinned) s.unpin else s.pin,
                            tint = if (note.isPinned) Color(0xFFFFC107) else Color.DarkGray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = s.deleteNote,
                            tint = Color.DarkGray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = note.title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            if (note.content.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                // Format checkmarks for display
                val displayContent = note.content
                    .replace("[ ]", "☐")
                    .replace("[x]", "☑")
                    .replace("- [ ]", "☐")
                    .replace("- [x]", "☑")
                    
                Text(
                    text = displayContent,
                    color = Color.LightGray,
                    fontSize = 13.sp,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = formatTimeAgo(note.updatedAt, s),
                color = Color.DarkGray,
                fontSize = 11.sp
            )
        }
    }
    
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = Color(0xFF1E1E2E),
            title = { Text(s.deleteNote, color = Color.White) },
            text = { Text(s.deleteNoteWarning, color = Color.LightGray) },
            confirmButton = {
                TextButton(onClick = { 
                    showDeleteConfirm = false
                    onDelete() 
                }) {
                    Text(s.delete, color = Color(0xFFEF4444))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(s.cancel, color = Color.Gray)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultNoteEditor(
    initialNote: VaultNoteEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String?) -> Unit,
    availableProjects: List<WorkspaceProjectEntity> = emptyList(),
    defaultProjectId: String? = null
) {
    val s = LocalStrings.current
    var title by remember { mutableStateOf(initialNote?.title ?: "") }
    var content by remember { mutableStateOf(initialNote?.content ?: "") }
    var selectedCategory by remember { mutableStateOf(
        VaultCategory.entries.find { it.title == initialNote?.category } ?: VaultCategory.PERSONAL
    ) }
    var selectedProjectId by remember { mutableStateOf<String?>(initialNote?.projectId ?: defaultProjectId) }
    
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .clip(RoundedCornerShape(24.dp)),
            color = Color(0xFF161823)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = s.close, tint = Color.White)
                    }
                    
                    Text(
                        text = if (initialNote == null) s.newNote else s.editNote,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    
                    TextButton(
                        onClick = { 
                            if (title.isBlank()) title = s.untitledNote
                            onSave(title, content, selectedCategory.title, selectedProjectId) 
                        }
                    ) {
                        Text(s.save, color = Color(0xFF8D6EFD), fontWeight = FontWeight.Bold)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Category Selector
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(VaultCategory.entries.filter { it != VaultCategory.ALL }) { category ->
                        val isSelected = selectedCategory == category
                        val categoryTitle = category.getLocalizedTitle(s)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) Color(category.color).copy(alpha = 0.2f) else Color(0xFF1E1E2E))
                                .clickable { selectedCategory = category }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = category.iconRes, fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = categoryTitle,
                                    color = if (isSelected) Color(category.color) else Color.Gray,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                if (availableProjects.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            val isNone = selectedProjectId == null
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isNone) Color(0xFF2B2E42) else Color(0xFF1E1E2E))
                                    .clickable { selectedProjectId = null }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text("No Project", color = if (isNone) Color.White else Color.Gray, fontSize = 11.sp)
                            }
                        }
                        items(availableProjects.filter { it.status != "ARCHIVED" }) { proj ->
                            val isProjSel = selectedProjectId == proj.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isProjSel) Color(0xFFA3E635).copy(alpha = 0.2f) else Color(0xFF1E1E2E))
                                    .border(
                                        1.dp,
                                        if (isProjSel) Color(0xFFA3E635) else Color.Transparent,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedProjectId = proj.id }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = proj.title,
                                    color = if (isProjSel) Color(0xFFA3E635) else Color.Gray,
                                    fontSize = 11.sp,
                                    fontWeight = if (isProjSel) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text(s.noteTitle, color = Color.Gray, fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                    singleLine = true
                )
                
                HorizontalDivider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 8.dp))
                
                // Toolbar (Checklist, Bullet)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    IconButton(onClick = { content += "\n- [ ] " }) {
                        Icon(Icons.Default.CheckBox, contentDescription = s.addCheckbox, tint = Color.Gray)
                    }
                    IconButton(onClick = { content += "\n• " }) {
                        Icon(Icons.Default.FormatListBulleted, contentDescription = s.addBullet, tint = Color.Gray)
                    }
                }
                
                // Content Input
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text(s.startWriting, color = Color.Gray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 16.sp, lineHeight = 24.sp)
                )
            }
        }
    }
}

fun formatTimeAgo(timeMs: Long, s: AppStrings): String {
    val now = System.currentTimeMillis()
    val diff = now - timeMs
    
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24
    
    return when {
        days > 1 -> {
            val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            sdf.format(Date(timeMs))
        }
        days == 1L -> s.timeYesterday
        hours > 0 -> s.timeHoursAgoFormat(hours)
        minutes > 0 -> s.timeMinutesAgoFormat(minutes)
        else -> s.timeJustNow
    }
}
