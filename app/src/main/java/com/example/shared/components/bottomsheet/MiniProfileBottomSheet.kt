package com.example.shared.components.bottomsheet

import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.scale

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.animation.core.*
import com.example.CustomAvatar
import com.example.UserStats
import com.example.database.SettingsEntity
import com.example.features.profile.AvatarView
import com.example.features.profile.ProfileOptionItem
import com.example.HexagonXpBadge
import com.example.AboutSubDialog
import com.example.shared.components.dialogs.ConfirmationDialog
import com.example.getLevelForTitle
import com.example.TitleEmblem

@Composable
fun MiniProfileBottomSheet(
    userStats: UserStats,
    settings: SettingsEntity,
    onUpdateSettings: (SettingsEntity) -> Unit,
    onDismiss: () -> Unit,
    onUpdateName: (String) -> Unit,
    onUpdateAvatar: (Int) -> Unit,
    onUpdateCustomAvatar: (String) -> Unit,
    onUpdateTitle: (String) -> Unit,
    onWealthClick: () -> Unit,
    onVaultClick: () -> Unit,
    onCharacterClick: () -> Unit = {},
    onResetStats: () -> Unit
) {
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showChangeAvatarDialog by remember { mutableStateOf(false) }
    var showTitlesDialog by remember { mutableStateOf(false) }
    var showBadgesDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showStartOverConfirm by remember { mutableStateOf(false) }

    val currentLang = com.example.localization.LocalAppLanguage.current
    val s = com.example.localization.LocalStrings.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 64.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* Consume clicks */ }
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        if (dragAmount.y > 15f) {
                            onDismiss()
                        }
                    }
                },
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0D14)),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            border = BorderStroke(1.dp, Color(0xFF1D1F30))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Drag handle bar
                Box(
                    modifier = Modifier
                        .size(40.dp, 4.dp)
                        .background(Color(0xFF374151), CircleShape)
                        .clickable { onDismiss() }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Avatar and Profile Info Card (Clickable to open Character screen)
                Surface(
                    onClick = {
                        onDismiss()
                        onCharacterClick()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF121320),
                    border = BorderStroke(1.dp, Color(0xFF1E2035))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AvatarView(
                                avatarId = userStats.avatarId,
                                size = 64.dp,
                                borderColor = Color(0xFF8D6EFD),
                                borderWidth = 2.dp,
                                customAvatarUri = userStats.customAvatarUri
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = userStats.name,
                                        color = Color.White,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { showEditNameDialog = true },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit Profile",
                                            tint = Color(0xFF8D6EFD),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val selectedTitleLvl = getLevelForTitle(userStats.selectedTitle)
                                    if (selectedTitleLvl != null) {
                                        TitleEmblem(
                                            level = selectedTitleLvl,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = Color(0xFF8D6EFD),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = userStats.selectedTitle.ifBlank { "No titles yet" },
                                        color = Color(0xFF8D6EFD),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Open Character Attributes",
                                tint = Color(0xFF6B7280),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Level indicator: Level 12, progress bar
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Level ${userStats.level}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "${userStats.xp} / ${userStats.maxXp} XP",
                                    color = Color(0xFF8D6EFD),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            }

                            // Progress bar
                            val progressRatio = (userStats.xp.toFloat() / userStats.maxXp.toFloat()).coerceIn(0f, 1f)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .background(Color(0xFF161726), CircleShape)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progressRatio)
                                        .fillMaxHeight()
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(Color(0xFF8D6EFD), Color(0xFF00F0FF))
                                            ),
                                            CircleShape
                                        )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Stats row: Day Streak, Coins, Total XP
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Day Streak
                    Card(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                        border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Whatshot,
                                contentDescription = "Day Streak",
                                tint = Color(0xFFF97316),
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "${userStats.streak}",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Day Streak",
                                color = Color(0xFF9CA3AF),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Coins
                    Card(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                        border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            com.example.ui.components.MonarchCoin(
                                size = 26.dp,
                                glow = true
                            )
                            Text(
                                text = "${userStats.coins}",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = s.coins,
                                color = Color(0xFF9CA3AF),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Total XP
                    Card(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                        border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            HexagonXpBadge(modifier = Modifier.size(24.dp))
                            Text(
                                text = String.format("%,d", userStats.totalXp),
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = s.totalXp,
                                color = Color(0xFF9CA3AF),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                 // List of options
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileOptionItem(
                        icon = Icons.Default.Photo,
                        label = if (currentLang == com.example.localization.AppLanguage.UK) "Змінити аватар" else "Change Avatar",
                        onClick = { showChangeAvatarDialog = true }
                    )
                    ProfileOptionItem(
                        icon = Icons.Default.EmojiEvents,
                        label = if (currentLang == com.example.localization.AppLanguage.UK) "Титули" else "Titles",
                        onClick = { showTitlesDialog = true }
                    )
                    ProfileOptionItem(
                        icon = Icons.Default.MilitaryTech,
                        label = if (currentLang == com.example.localization.AppLanguage.UK) "Значки" else "Badges",
                        onClick = { showBadgesDialog = true }
                    )
                    ProfileOptionItem(
                        icon = Icons.Default.Settings,
                        label = s.settings,
                        onClick = { showSettingsDialog = true }
                    )
                    ProfileOptionItem(
                        icon = Icons.Default.Info,
                        label = if (currentLang == com.example.localization.AppLanguage.UK) "Про додаток" else "About",
                        onClick = { showAboutDialog = true }
                    )
                    ProfileOptionItem(
                        icon = Icons.Default.AccountBalanceWallet,
                        label = s.wealth,
                        onClick = onWealthClick
                    )
                    ProfileOptionItem(
                        icon = Icons.Default.FolderSpecial,
                        label = if (currentLang == com.example.localization.AppLanguage.UK) "Сховище" else "Vault",
                        onClick = onVaultClick
                    )
                    ProfileOptionItem(
                        icon = Icons.Default.Refresh,
                        label = if (currentLang == com.example.localization.AppLanguage.UK) "Почати спочатку" else "Start Over",
                        textColor = Color(0xFFEF4444),
                        onClick = { showStartOverConfirm = true }
                    )
                    ProfileOptionItem(
                        icon = Icons.Default.ExitToApp,
                        label = if (currentLang == com.example.localization.AppLanguage.UK) "Вийти" else "Log Out",
                        textColor = Color(0xFFEF4444),
                        onClick = { showLogoutConfirm = true }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Sub-dialogs
    if (showStartOverConfirm) {
        val context = LocalContext.current
        StartOverFullscreenDialog(
            onDismiss = { showStartOverConfirm = false },
            onConfirm = {
                onResetStats()
                showStartOverConfirm = false
                Toast.makeText(context, "Your progress has been successfully reset. Welcome back!", Toast.LENGTH_LONG).show()
            }
        )
    }
    if (showEditNameDialog) {
        EditProfileNameDialog(
            currentName = userStats.name,
            onDismiss = { showEditNameDialog = false },
            onConfirm = {
                onUpdateName(it)
                showEditNameDialog = false
            }
        )
    }

    if (showChangeAvatarDialog) {
        ChangeAvatarDialog(
            selectedAvatarId = userStats.avatarId,
            customAvatarUri = userStats.customAvatarUri,
            onDismiss = { showChangeAvatarDialog = false },
            onSelect = {
                onUpdateAvatar(it)
                showChangeAvatarDialog = false
            },
            onSelectCustom = {
                onUpdateCustomAvatar(it)
                showChangeAvatarDialog = false
            }
        )
    }

    if (showTitlesDialog) {
        TitlesDialog(
            selectedTitle = userStats.selectedTitle,
            unlockedTitles = userStats.unlockedTitles,
            onDismiss = { showTitlesDialog = false },
            onEquip = {
                onUpdateTitle(it)
                showTitlesDialog = false
            }
        )
    }

    if (showBadgesDialog) {
        BadgesDialog(
            unlockedBadges = userStats.unlockedBadges,
            onDismiss = { showBadgesDialog = false }
        )
    }

    if (showSettingsDialog) {
        SettingsSubDialog(
            settings = settings,
            onUpdateSettings = onUpdateSettings,
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showAboutDialog) {
        AboutSubDialog(onDismiss = { showAboutDialog = false })
    }

    if (showLogoutConfirm) {
        LogoutConfirmDialog(
            onDismiss = { showLogoutConfirm = false },
            onConfirm = {
                onResetStats()
                showLogoutConfirm = false
            }
        )
    }
}

@Composable
fun EditProfileNameDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var nameInput by remember { mutableStateOf(currentName) }
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Edit Profile Name",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Name", color = Color(0xFF9CA3AF)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF8D6EFD),
                        unfocusedBorderColor = Color(0xFF1D1F30)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (nameInput.isNotBlank()) {
                                onConfirm(nameInput)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ChangeAvatarDialog(
    selectedAvatarId: Int,
    customAvatarUri: String?,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit,
    onSelectCustom: (String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                if (inputStream != null) {
                    context.filesDir.listFiles()?.forEach { f ->
                        if (f.name.startsWith("custom_avatar_")) {
                            f.delete()
                        }
                    }
                    val fileName = "custom_avatar_${System.currentTimeMillis()}.png"
                    val file = java.io.File(context.filesDir, fileName)
                    val outputStream = java.io.FileOutputStream(file)
                    inputStream.copyTo(outputStream)
                    inputStream.close()
                    outputStream.close()
                    onSelectCustom(file.absolutePath)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onSelectCustom(uri.toString())
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Choose Your Avatar",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                val isCustomSelected = selectedAvatarId == -1 && !customAvatarUri.isNullOrEmpty()

                Surface(
                    onClick = {
                        launcher.launch("image/*")
                    },
                    color = Color(0xFF1D1F30),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isCustomSelected) Color(0xFF00F0FF) else Color(0xFF2C2F48)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isCustomSelected) {
                            AvatarView(
                                avatarId = -1,
                                size = 48.dp,
                                customAvatarUri = customAvatarUri,
                                borderColor = Color(0xFF00F0FF),
                                borderWidth = 2.dp
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color(0xFF2C2F48), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddAPhoto,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isCustomSelected) "Custom Photo Active" else "Upload Own Photo",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isCustomSelected) "Tap to change photo" else "Choose from gallery",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }

                        if (isCustomSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF00F0FF),
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFF1D1F30), modifier = Modifier.fillMaxWidth())

                Text(
                    text = "Or choose standard avatar:",
                    color = Color.Gray,
                    fontSize = 14.sp
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val rows = listOf(0..3, 4..7)
                    rows.forEach { range ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            range.forEach { id ->
                                val isSelected = id == selectedAvatarId && !isCustomSelected
                                Box(
                                    modifier = Modifier
                                        .clickable {
                                            onSelect(id)
                                        }
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AvatarView(
                                        avatarId = id,
                                        size = 56.dp,
                                        borderColor = if (isSelected) Color(0xFF00F0FF) else Color.Transparent,
                                        borderWidth = if (isSelected) 3.dp else 0.dp
                                    )
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .background(Color(0xFF00F0FF), CircleShape)
                                                .align(Alignment.BottomEnd),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color.Black,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color(0xFF8D6EFD))
                    }
                }
            }
        }
    }
}

@Composable
fun TitlesDialog(
    selectedTitle: String,
    unlockedTitles: List<String>,
    onDismiss: () -> Unit,
    onEquip: (String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Select Title",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                val activeTitles = unlockedTitles.filter { it.isNotEmpty() }

                if (activeTitles.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No titles unlocked yet",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.heightIn(max = 240.dp)
                    ) {
                        items(activeTitles) { titleName ->
                            val isEquipped = titleName == selectedTitle

                            Surface(
                                onClick = {
                                    if (!isEquipped) {
                                        onEquip(titleName)
                                    }
                                },
                                color = if (isEquipped) Color(0xFF8D6EFD).copy(alpha = 0.15f) else Color(0xFF161726).copy(alpha = 0.5f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isEquipped) Color(0xFF8D6EFD) else Color(0xFF1D1F30)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        val titleLvl = getLevelForTitle(titleName)
                                        if (titleLvl != null) {
                                            TitleEmblem(
                                                level = titleLvl,
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = titleName,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            )
                                        }
                                    }

                                    if (isEquipped) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFF8D6EFD).copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("Equipped", color = Color(0xFF8D6EFD), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Text(
                                            text = "Equip",
                                            color = Color(0xFF00F0FF),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun BadgesDialog(
    unlockedBadges: List<String>,
    onDismiss: () -> Unit
) {
    val badgesList = listOf(
        Triple("First Step", "Completed your first task", Icons.Default.CheckCircle),
        Triple("7-Day Warrior", "Maintained a 7-day streak", Icons.Default.Whatshot),
        Triple("Coin Collector", "Earned 100+ coins", Icons.Default.MonetizationOn),
        Triple("Main Quest Hero", "Complete a Main Quest", Icons.Default.EmojiEvents),
        Triple("Task Slayer", "Complete 10+ tasks", Icons.Default.FitnessCenter),
        Triple("Elite Explorer", "Complete all category quests", Icons.Default.Explore)
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Your Badges",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 280.dp)
                ) {
                    items(badgesList) { (badgeName, badgeDesc, icon) ->
                        val isUnlocked = unlockedBadges.contains(badgeName)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF161726).copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .border(1.dp, Color(0xFF1D1F30), RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        if (isUnlocked) Color(0xFF8D6EFD).copy(alpha = 0.2f) else Color(0xFF374151).copy(alpha = 0.1f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (badgeName == "Coin Collector") {
                                    com.example.ui.components.MonarchCoin(
                                        size = 24.dp,
                                        glow = isUnlocked
                                    )
                                } else {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = badgeName,
                                        tint = if (isUnlocked) Color(0xFF8D6EFD) else Color.White.copy(alpha = 0.3f),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = badgeName,
                                    color = if (isUnlocked) Color.White else Color.White.copy(alpha = 0.4f),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = badgeDesc,
                                    color = if (isUnlocked) Color(0xFF9CA3AF) else Color.White.copy(alpha = 0.25f),
                                    fontSize = 11.sp
                                )
                            }

                            if (isUnlocked) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF10B981).copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Unlocked", color = Color(0xFF10B981), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = Color.White.copy(alpha = 0.25f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsSubDialog(
    settings: SettingsEntity,
    onUpdateSettings: (SettingsEntity) -> Unit,
    onDismiss: () -> Unit,
    skillCoreIcon: String? = null,
    onOpenSkillCoreIconPicker: (() -> Unit)? = null
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val s = com.example.localization.LocalStrings.current
                val currentLang = com.example.localization.LocalAppLanguage.current

                Text(
                    text = s.appSettings,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                if (onOpenSkillCoreIconPicker != null) {
                    val isUk = currentLang == com.example.localization.AppLanguage.UK
                    Surface(
                        onClick = onOpenSkillCoreIconPicker,
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF181A2C),
                        border = BorderStroke(1.dp, Color(0xFF282B42)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFF8D6EFD)
                                )
                                Column {
                                    Text(
                                        text = if (isUk) "Профіль / Зовнішній вигляд" else "Profile / Appearance",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = if (isUk) "Іконка ядра навичок" else "Skill Core Icon",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF231747),
                                border = BorderStroke(1.dp, Color(0xFF8D6EFD).copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = if (!skillCoreIcon.isNullOrBlank()) skillCoreIcon else if (isUk) "Аватар" else "Avatar",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = Color(0xFF1D1F30))
                }

                // Language Selector
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = Color(0xFF8D6EFD))
                        Text(s.language, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        com.example.localization.AppLanguage.entries.forEach { lang ->
                            val isSelected = currentLang == lang
                            Surface(
                                onClick = {
                                    com.example.localization.LanguageManager.setLanguage(context, lang)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) Color(0xFF8D6EFD) else Color(0xFF1B1D2E),
                                border = BorderStroke(1.dp, if (isSelected) Color(0xFFA78BFA) else Color(0xFF282B42)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(text = lang.flag, fontSize = 16.sp, modifier = Modifier.padding(end = 6.dp))
                                    Text(
                                        text = lang.title,
                                        color = if (isSelected) Color.White else Color(0xFFB0B5C6),
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFF1D1F30))

                // Sound Effects
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(imageVector = Icons.Default.VolumeUp, contentDescription = null, tint = Color(0xFF8D6EFD))
                        Text(s.soundEffects, color = Color.White, fontSize = 14.sp)
                    }
                    Switch(
                        checked = settings.soundEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF8D6EFD)
                        )
                    )
                }

                HorizontalDivider(color = Color(0xFF1D1F30))

                // Haptic Feedback
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(imageVector = Icons.Default.TouchApp, contentDescription = null, tint = Color(0xFF8D6EFD))
                        Text(s.hapticFeedback, color = Color.White, fontSize = 14.sp)
                    }
                    Switch(
                        checked = settings.hapticFeedback,
                        onCheckedChange = { onUpdateSettings(settings.copy(hapticFeedback = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF8D6EFD)
                        )
                    )
                }

                HorizontalDivider(color = Color(0xFF1D1F30))

                // Push Notifications Global Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = Color(0xFF8D6EFD))
                        Text(s.notifications, color = Color.White, fontSize = 14.sp)
                    }
                    Switch(
                        checked = settings.notificationsEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(notificationsEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF8D6EFD)
                        )
                    )
                }

                if (settings.notificationsEnabled) {
                    HorizontalDivider(color = Color(0xFF1D1F30))
                    Text(
                        text = if (currentLang == com.example.localization.AppLanguage.UK) "Категорії сповіщень" else "Notification Categories",
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    // Task reminders
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(s.taskReminders, color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = settings.taskRemindersEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(taskRemindersEnabled = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF8D6EFD)
                            )
                        )
                    }

                    // Habit reminders
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(s.habitReminders, color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = settings.habitRemindersEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(habitRemindersEnabled = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF8D6EFD)
                            )
                        )
                    }

                    // Focus Session completion alerts
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(s.focusNotifications, color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = settings.focusNotificationsEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(focusNotificationsEnabled = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF8D6EFD)
                            )
                        )
                    }

                    // Daily Reminder
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(s.dailyReminder, color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = settings.dailyReminderEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(dailyReminderEnabled = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF8D6EFD)
                            )
                        )
                    }

                    // Streak Warning
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Streak Warning at 22:00", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = settings.streakWarningEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(streakWarningEnabled = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF8D6EFD)
                            )
                        )
                    }

                    // Quest Reminders
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Quest Inactive Alerts", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = settings.questRemindersEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(questRemindersEnabled = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF8D6EFD)
                            )
                        )
                    }

                    // Weekly Summary
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Weekly Summary Reports", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = settings.weeklySummaryEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(weeklySummaryEnabled = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF8D6EFD)
                            )
                        )
                    }

                    // Achievement & Level Up
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Achievement & Level Notifications", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = settings.achievementNotificationsEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(achievementNotificationsEnabled = it, levelUpNotificationsEnabled = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF8D6EFD)
                            )
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFF1D1F30))

                // Reduce Motion
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(imageVector = Icons.Default.Speed, contentDescription = null, tint = Color(0xFF8D6EFD))
                        Text(s.reduceMotion, color = Color.White, fontSize = 14.sp)
                    }
                    Switch(
                        checked = settings.reduceMotionEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(reduceMotionEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF8D6EFD)
                        )
                    )
                }

                HorizontalDivider(color = Color(0xFF1D1F30))

                // Beautiful Test Notification button
                Button(
                    onClick = {
                        com.example.services.NotificationHelper.triggerInstantTestNotification(context)
                        Toast.makeText(context, if (currentLang == com.example.localization.AppLanguage.UK) "Тестове сповіщення відправлено!" else "Instant Test Notification triggered!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6EFD)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                    Text(s.testNotification, color = Color.White, fontSize = 14.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(s.close, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun LogoutConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF12131F)),
            border = BorderStroke(1.dp, Color(0xFF1D1F30)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Are you sure you want to log out?",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Logging out will reset all your temporary local progress and game achievements.",
                    color = Color(0xFF9CA3AF),
                    fontSize = 13.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Yes, Reset & Log Out", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

data class VortexParticle(
    val angleRad: Float,
    val distanceRatio: Float,
    val size: Float,
    val speed: Float,
    val maxOpacity: Float,
    val phaseOffset: Float
)

@Composable
fun CosmicVortex(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "VortexTransition")
    
    // Slow, mysterious infinite rotation for the main system
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "VortexRotation"
    )

    // Dynamic phase for the radiating ray wave pulsation and particle movement
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "VortexWavePhase"
    )

    // Slow atmospheric breathing cycle (4.5 seconds to reverse, full cycle 9s, extremely subtle and natural)
    val glowOpacity by infiniteTransition.animateFloat(
        initialValue = 0.68f,
        targetValue = 0.96f,
        animationSpec = infiniteRepeatable(
            animation = tween(4500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "VortexGlow"
    )

    // Very subtle breathing scale for the entire portal (amplitude of 4% from 0.97 to 1.01)
    val breathScale = 0.97f + 0.04f * kotlin.math.sin(wavePhase)

    // Generate deterministic yet randomized particle parameters once and persist them
    // Fewer (38) and smaller dust particles strictly outside the ring for ambient background vibe
    val particles = remember {
        List(38) { index ->
            val angle = (Math.random() * 2 * Math.PI).toFloat()
            // Strictly outside the ring (ring is ~0.62f, we place them in [0.75f .. 1.45f])
            val distRatio = 0.75f + (Math.random() * 0.70f).toFloat()
            val size = (0.4f + Math.random() * 0.9f).toFloat() // very tiny, delicate particles
            val speed = (0.2f + Math.random() * 0.6f).toFloat()
            val maxOpacity = (0.20f + Math.random() * 0.40f).toFloat()
            val phaseOffset = (Math.random() * 2 * Math.PI).toFloat()
            VortexParticle(angle, distRatio, size, speed, maxOpacity, phaseOffset)
        }
    }

    Box(
        modifier = modifier.size(200.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val center = center
            val baseRadius = size.minDimension / 2f
            val ringRadius = baseRadius * 0.62f * breathScale

            // --- LAYER 1: Deep Central Dark Void (Base) ---
            drawCircle(
                color = Color(0xFF020205),
                radius = ringRadius,
                center = center
            )

            // --- LAYER 1.5: Subtle Internal Vignette (Purple Gradient Fading inwards) ---
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF020205),
                        Color(0xFF020205).copy(alpha = 0.95f),
                        Color(0xFF5B21B6).copy(alpha = 0.22f * glowOpacity),
                        Color.Transparent
                    ),
                    center = center,
                    radius = ringRadius
                ),
                radius = ringRadius,
                center = center
            )

            // --- LAYER 2: Massive Multi-Layered Soft External Glow (30-40% Bigger Aura) ---
            // 2.0 Ultra-wide soft purple dust cloud
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3B0764).copy(alpha = 0.15f * glowOpacity),
                        Color(0xFF1E1B4B).copy(alpha = 0.05f * glowOpacity),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius * 2.3f * breathScale
                ),
                radius = baseRadius * 2.3f * breathScale,
                center = center
            )

            // 2.1 Large soft outer purple aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF5B21B6).copy(alpha = 0.35f * glowOpacity),
                        Color(0xFF3B0764).copy(alpha = 0.12f * glowOpacity),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius * 1.8f * breathScale
                ),
                radius = baseRadius * 1.8f * breathScale,
                center = center
            )

            // 2.2 Medium rich violet halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF7C3AED).copy(alpha = 0.48f * glowOpacity),
                        Color(0xFF6D28D9).copy(alpha = 0.16f * glowOpacity),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius * 1.4f * breathScale
                ),
                radius = baseRadius * 1.4f * breathScale,
                center = center
            )

            // 2.3 Highly concentrated glow near the ring edge
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFA855F7).copy(alpha = 0.58f * glowOpacity),
                        Color(0xFF7C3AED).copy(alpha = 0.15f * glowOpacity),
                        Color.Transparent
                    ),
                    center = center,
                    radius = ringRadius * 1.45f
                ),
                radius = ringRadius * 1.45f,
                center = center
            )

            // --- LAYER 3: Long, Thin, Elegant Light Rays (Varying Lengths & Opacities) ---
            // Draw 60 thin radiating needle-rays
            val numRays = 60
            for (i in 0 until numRays) {
                // Slow rotation drift for the rays
                val rayAngleDeg = i * (360f / numRays) + (rotationAngle * 0.08f)
                val angleRad = Math.toRadians(rayAngleDeg.toDouble()).toFloat()

                // Symmetrical & non-symmetrical length distribution noise
                val lengthNoise = kotlin.math.sin(i * 1.7f) * 0.45f + kotlin.math.cos(i * 3.1f) * 0.22f
                val baseLength = baseRadius * breathScale * (0.80f + lengthNoise)
                
                // Breath factor for ray pulsing
                val breathFactor = kotlin.math.sin(wavePhase + i * 0.7f)
                val rayLength = baseLength * (0.90f + 0.10f * kotlin.math.abs(breathFactor))

                val startX = center.x + ringRadius * 0.98f * kotlin.math.cos(angleRad)
                val startY = center.y + ringRadius * 0.98f * kotlin.math.sin(angleRad)
                
                val endX = center.x + rayLength * kotlin.math.cos(angleRad)
                val endY = center.y + rayLength * kotlin.math.sin(angleRad)

                // High-frequency opacity noise: some rays are almost invisible, some stand out
                val opacityNoise = 0.15f + 0.55f * kotlin.math.abs(kotlin.math.sin(i * 2.3f))
                val opacity = opacityNoise * (0.35f + 0.65f * kotlin.math.abs(breathFactor))

                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFE9D5FF).copy(alpha = opacity),
                            Color(0xFF7C3AED).copy(alpha = opacity * 0.35f),
                            Color.Transparent
                        ),
                        start = androidx.compose.ui.geometry.Offset(startX, startY),
                        end = androidx.compose.ui.geometry.Offset(endX, endY)
                    ),
                    start = androidx.compose.ui.geometry.Offset(startX, startY),
                    end = androidx.compose.ui.geometry.Offset(endX, endY),
                    strokeWidth = 0.85.dp.toPx() // needle-sharp thin lines
                )
            }

            // --- LAYER 4: Continuous, Smooth, Uniform Glowing Ring (Thicker Volumetric Energy) ---
            // 4.1 Wide soft glowing stroke
            drawCircle(
                color = Color(0xFF7C3AED).copy(alpha = 0.14f * glowOpacity),
                radius = ringRadius,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 20.dp.toPx())
            )

            // 4.2 Medium soft glowing stroke
            drawCircle(
                color = Color(0xFFA855F7).copy(alpha = 0.28f * glowOpacity),
                radius = ringRadius,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 11.dp.toPx())
            )

            // 4.3 Light INTERNAL glow just inside the ring
            drawCircle(
                color = Color(0xFFC084FC).copy(alpha = 0.32f * glowOpacity),
                radius = ringRadius - 3.dp.toPx(),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 5.dp.toPx())
            )

            // 4.4 Sharp inner core stroke
            drawCircle(
                color = Color(0xFFD8B4FE).copy(alpha = 0.85f),
                radius = ringRadius,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.2.dp.toPx())
            )

            // 4.5 Ultra-bright hot core line
            drawCircle(
                color = Color.White.copy(alpha = 0.92f),
                radius = ringRadius,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6.dp.toPx())
            )

            // --- LAYER 5: Central Void Shield (Pure empty portal entrance) ---
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF020205),
                        Color(0xFF020205),
                        Color(0xFF1E1B4B).copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = ringRadius * 0.94f
                ),
                radius = ringRadius * 0.94f,
                center = center
            )

            // --- LAYER 6: Fine Particle Dust Storm (Floating, slow twinkle) ---
            particles.forEachIndexed { index, p ->
                val direction = if (index % 2 == 0) 1f else -1f
                // Slower orbit speed
                val currentAngle = p.angleRad + (rotationAngle * (Math.PI / 180f).toFloat() * p.speed * 0.05f * direction)
                
                // Very slow breath radial drift
                val radialBreath = kotlin.math.sin(wavePhase * 0.8f + p.phaseOffset)
                val currentDistance = baseRadius * breathScale * p.distanceRatio * (1f + 0.02f * radialBreath)

                val px = center.x + currentDistance * kotlin.math.cos(currentAngle)
                val py = center.y + currentDistance * kotlin.math.sin(currentAngle)

                // Slow twinkle effect cycle
                val twinkleFactor = kotlin.math.sin(wavePhase * 1.5f + p.phaseOffset)
                val currentOpacity = p.maxOpacity * (0.35f + 0.65f * kotlin.math.abs(twinkleFactor))

                // Delicate purple dust particle
                drawCircle(
                    color = Color(0xFFD8B4FE).copy(alpha = currentOpacity),
                    radius = p.size.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(px, py)
                )
            }
        }
    }
}

@Composable
fun StartOverFullscreenDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    var isResetting by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF020205))
                .windowInsetsPadding(WindowInsets.displayCutout)
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            // Cancel / Close button in the top left
            IconButton(
                onClick = { if (!isResetting) onDismiss() },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .background(Color(0xFF1E1B4B).copy(alpha = 0.3f), CircleShape)
                    .size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cancel",
                    tint = Color(0xFF94A3B8)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Centered Title at the top
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 24.dp)
                ) {
                    Text(
                        text = if (isResetting) "Resetting..." else "Start Over",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        textAlign = TextAlign.Center
                    )
                }

                // Middle: Beautiful animated Cosmic Vortex Portal
                val scale by animateFloatAsState(if (isResetting) 1.5f else 1f, tween(1500, easing = LinearEasing))
                CosmicVortex(
                    modifier = Modifier
                        .size(240.dp)
                        .scale(scale)
                )

                // Bottom Block with warning text and the confirmation button
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 320.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "All progress will be reset.",
                            color = Color(0xFF94A3B8),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "This action cannot be undone.",
                            color = Color(0xFF64748B),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Sleek Red Outlined Button
                    OutlinedButton(
                        onClick = {
                            if (isResetting) return@OutlinedButton
                            isResetting = true
                            coroutineScope.launch {
                                delay(1200)
                                android.widget.Toast.makeText(
                                    context,
                                    "✨ A New Journey Begins\nYour character has been reset.\nGood luck on your next adventure.",
                                    android.widget.Toast.LENGTH_LONG
                                ).show()
                                onConfirm()
                            }
                        },
                        enabled = !isResetting,
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color(0xFFEF4444),
                            disabledContentColor = Color(0xFFEF4444).copy(alpha = 0.5f)
                        ),
                        border = BorderStroke(1.5.dp, if (isResetting) Color(0xFFEF4444).copy(alpha = 0.5f) else Color(0xFFEF4444)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (isResetting) {
                            CircularProgressIndicator(
                                color = Color(0xFFEF4444),
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Start Over",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
