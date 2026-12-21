package com.example.shared.components.bottomsheet

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.UserStats
import com.example.database.RewardEntity
import com.example.database.RedeemedRewardEntity
import com.example.viewmodels.RewardUiState
import com.example.viewmodels.RewardViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardHubBottomSheet(
    userStats: UserStats,
    rewardViewModel: RewardViewModel,
    onDismiss: () -> Unit
) {
    val uiState by rewardViewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Dialog trigger states
    var showHowToEarnDialog by remember { mutableStateOf(false) }
    var showCreateRewardDialog by remember { mutableStateOf(false) }
    var rewardToEdit by remember { mutableStateOf<RewardEntity?>(null) }
    var rewardToRedeem by remember { mutableStateOf<RewardEntity?>(null) }
    var showAllHistoryDialog by remember { mutableStateOf(false) }

    // Show Snackbars on database changes
    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            rewardViewModel.clearSnackbar()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* Consume click */ },
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0D14)),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            border = BorderStroke(1.dp, Color(0xFF1D1F30))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Top drag line
                Box(
                    modifier = Modifier
                        .size(40.dp, 4.dp)
                        .background(Color(0xFF374151), CircleShape)
                        .align(Alignment.CenterHorizontally)
                        .clickable { onDismiss() }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Rewards Hub",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Spend your coins on real-life rewards.",
                            color = Color(0xFF9CA3AF),
                            fontSize = 12.sp
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { showHowToEarnDialog = true },
                            modifier = Modifier
                                .background(Color(0xFF161726), CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.HelpOutline,
                                contentDescription = "How to earn",
                                tint = Color(0xFFA855F7),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { onDismiss() },
                            modifier = Modifier
                                .background(Color(0xFF161726), CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.LightGray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Current balance banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF151624)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFF22243A))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            com.example.ui.components.MonarchCoin(
                                size = 36.dp,
                                glow = true,
                                animated = true
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Your Balance",
                                    color = Color(0xFF9CA3AF),
                                    fontSize = 12.sp
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${userStats.coins}",
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Coins",
                                        color = Color(0xFFA78BFA),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        // How to earn button
                        Button(
                            onClick = { showHowToEarnDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF231F41)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "How to earn?",
                                    color = Color(0xFFA855F7),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = Color(0xFFA855F7),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Category chips
                val categories = listOf("All", "Entertainment", "Food & Drinks", "Relax", "Custom")
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                        val isSelected = uiState.selectedCategory == category
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isSelected) Color(0xFF8B5CF6) else Color(0xFF151624),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    BorderStroke(1.dp, if (isSelected) Color(0xFFA78BFA) else Color(0xFF22243A)),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable { rewardViewModel.selectCategory(category) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = category,
                                color = if (isSelected) Color.White else Color(0xFF9CA3AF),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Main Content List
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val filteredRewards = uiState.rewards.filter {
                        uiState.selectedCategory == "All" ||
                        (uiState.selectedCategory == "Custom" && it.isCustom) ||
                        it.category == uiState.selectedCategory
                    }

                    items(filteredRewards) { reward ->
                        val canRedeem = userStats.coins >= reward.coinCost
                        val cardAlpha = if (canRedeem) 1f else 0.65f

                        var showMenu by remember { mutableStateOf(false) }

                        Box {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(cardAlpha),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                                border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Reward Icon circle
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(Color(0xFF1F2033), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = reward.icon,
                                            fontSize = 24.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    // Details
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = reward.name,
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (reward.isCustom) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .background(Color(0xFF3B245D), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "Custom",
                                                        color = Color(0xFFC084FC),
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                // Menu trigger
                                                IconButton(
                                                    onClick = { showMenu = true },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.MoreVert,
                                                        contentDescription = "Menu",
                                                        tint = Color.Gray,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }

                                        if (reward.description.isNotEmpty()) {
                                            Text(
                                                text = reward.description,
                                                color = Color(0xFF9CA3AF),
                                                fontSize = 11.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "Category: ${reward.category}",
                                            color = Color(0xFF6B7280),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Cost & Action
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            com.example.ui.components.MonarchCoin(
                                                size = 14.dp,
                                                glow = true
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${reward.coinCost}",
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        // Redeem button
                                        Button(
                                            onClick = {
                                                if (canRedeem) {
                                                    rewardToRedeem = reward
                                                }
                                            },
                                            enabled = canRedeem,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (canRedeem) Color(0xFF6D28D9) else Color(0xFF1E2030),
                                                contentColor = if (canRedeem) Color.White else Color(0xFF6B7280)
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Text(
                                                text = if (canRedeem) "Redeem" else "Need ${reward.coinCost - userStats.coins} more",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            // Dropdown menu for Custom Rewards
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                modifier = Modifier.background(Color(0xFF151624))
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Edit", color = Color.White) },
                                    onClick = {
                                        showMenu = false
                                        rewardToEdit = reward
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete", color = Color.Red) },
                                    onClick = {
                                        showMenu = false
                                        rewardViewModel.deleteReward(reward.id)
                                    }
                                )
                            }
                        }
                    }

                    // Dash button to create a custom reward
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showCreateRewardDialog = true },
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            border = BorderStroke(1.dp, Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFF3B82F6)))),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color(0xFF1E1F30), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add custom reward",
                                        tint = Color(0xFFA78BFA),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "New Custom Reward",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Add your own reward and set the coin cost",
                                        color = Color(0xFF9CA3AF),
                                        fontSize = 11.sp
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // Recent redemptions section
                    if (uiState.redeemedRewards.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Recent Rewards",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "View All",
                                    color = Color(0xFFA855F7),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { showAllHistoryDialog = true }
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        items(uiState.redeemedRewards.take(3)) { historical ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                                border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .background(Color(0xFF1F2033), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = historical.icon,
                                                fontSize = 18.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = historical.name,
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            val dateStr = try {
                                                val sdf = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
                                                sdf.format(Date(historical.redeemedAt))
                                            } catch (e: Exception) {
                                                "Today"
                                            }
                                            Text(
                                                text = dateStr,
                                                color = Color(0xFF6B7280),
                                                fontSize = 10.sp
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        com.example.ui.components.MonarchCoin(size = 13.dp, glow = false)
                                        Text(
                                            text = "-${historical.coinsSpent}",
                                            color = Color(0xFFEF4444),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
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

    // 1. "How to Earn Coins?" Dialog
    if (showHowToEarnDialog) {
        Dialog(onDismissRequest = { showHowToEarnDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                border = BorderStroke(1.dp, Color(0xFF22243A)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        com.example.ui.components.MonarchCoin(size = 22.dp, glow = true)
                        Text(
                            text = "How to Earn Coins?",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Complete real-life tasks and maintain healthy habits in the app to earn coins. Spend them here to reward yourself!",
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EarnRuleRow("🔴 Critical Tasks", "+10 Coins")
                        EarnRuleRow("🟡 Important Tasks", "+5 Coins")
                        EarnRuleRow("🟢 Normal Tasks", "+2 Coins")
                        EarnRuleRow("🔄 Daily Habits", "+2 Coins")
                        EarnRuleRow("🏆 Main & Daily Quests", "+10 to +50 Coins")
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = { showHowToEarnDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Got it", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // 2. "Redeem Confirmation" Dialog
    rewardToRedeem?.let { reward ->
        Dialog(onDismissRequest = { rewardToRedeem = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                border = BorderStroke(1.dp, Color(0xFF22243A)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Redeem Reward?",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(Color(0xFF1F2033), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(reward.icon, fontSize = 28.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = reward.name,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Cost:", color = Color(0xFF9CA3AF), fontSize = 13.sp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            com.example.ui.components.MonarchCoin(size = 14.dp, glow = true)
                            Text("${reward.coinCost} Coins", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("You'll have left:", color = Color(0xFF9CA3AF), fontSize = 13.sp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            com.example.ui.components.MonarchCoin(size = 14.dp, glow = true)
                            Text("${userStats.coins - reward.coinCost} Coins", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { rewardToRedeem = null },
                            border = BorderStroke(1.dp, Color(0xFF374151)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                rewardViewModel.redeemReward(reward) { success ->
                                    if (success) {
                                        rewardToRedeem = null
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D28D9)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Redeem", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // 3. Create Custom Reward Dialog
    if (showCreateRewardDialog) {
        CustomRewardEditDialog(
            titleLabel = "New Custom Reward",
            onDismiss = { showCreateRewardDialog = false },
            onSave = { name, desc, cat, cost, icon ->
                rewardViewModel.addCustomReward(name, desc, cat, cost, icon)
                showCreateRewardDialog = false
            }
        )
    }

    // 4. Edit Custom/Standard Reward Dialog
    rewardToEdit?.let { reward ->
        CustomRewardEditDialog(
            titleLabel = "Edit Reward",
            initialName = reward.name,
            initialDesc = reward.description,
            initialCategory = reward.category,
            initialCost = reward.coinCost,
            initialIcon = reward.icon,
            onDismiss = { rewardToEdit = null },
            onSave = { name, desc, cat, cost, icon ->
                rewardViewModel.updateReward(
                    id = reward.id,
                    name = name,
                    description = desc,
                    category = cat,
                    coinCost = cost,
                    icon = icon,
                    isCustom = reward.isCustom
                )
                rewardToEdit = null
            }
        )
    }

    // 5. View All Redemptions Dialog
    if (showAllHistoryDialog) {
        Dialog(onDismissRequest = { showAllHistoryDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0D14)),
                border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.7f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Redemption History",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { showAllHistoryDialog = false }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.redeemedRewards) { historical ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
                                border = BorderStroke(1.dp, Color(0xFF1D1F30)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .background(Color(0xFF1F2033), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = historical.icon,
                                                fontSize = 18.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = historical.name,
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            val dateStr = try {
                                                val sdf = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
                                                sdf.format(Date(historical.redeemedAt))
                                            } catch (e: Exception) {
                                                "Today"
                                            }
                                            Text(
                                                text = dateStr,
                                                color = Color(0xFF6B7280),
                                                fontSize = 10.sp
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        com.example.ui.components.MonarchCoin(size = 13.dp, glow = false)
                                        Text(
                                            text = "-${historical.coinsSpent}",
                                            color = Color(0xFFEF4444),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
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
}

@Composable
fun EarnRuleRow(title: String, gain: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF171826), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            com.example.ui.components.MonarchCoin(size = 12.dp, glow = true)
            Text(text = gain, color = Color(0xFF4ADE80), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// Dialog Composable for creating/editing rewards
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomRewardEditDialog(
    titleLabel: String,
    initialName: String = "",
    initialDesc: String = "",
    initialCategory: String = "Entertainment",
    initialCost: Int = 100,
    initialIcon: String = "🎮",
    onDismiss: () -> Unit,
    onSave: (name: String, desc: String, category: String, coinCost: Int, icon: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var desc by remember { mutableStateOf(initialDesc) }
    var category by remember { mutableStateOf(initialCategory) }
    var costText by remember { mutableStateOf(initialCost.toString()) }
    var icon by remember { mutableStateOf(initialIcon) }

    val categoriesList = listOf("Entertainment", "Food & Drinks", "Relax", "Custom")
    val defaultIcons = listOf("🎮", "🥤", "⚡", "🍔", "🎬", "🍿", "🍕", "🛌", "🎧", "📚", "✈️", "🛍️", "🌟")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF11121E)),
            border = BorderStroke(1.dp, Color(0xFF22243A)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text(
                    text = titleLabel,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Name
                Text("Reward Name", color = Color(0xFF9CA3AF), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("e.g. Play Games") },
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF161726),
                        unfocusedContainerColor = Color(0xFF161726),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Description
                Text("Description (optional)", color = Color(0xFF9CA3AF), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                TextField(
                    value = desc,
                    onValueChange = { desc = it },
                    placeholder = { Text("e.g. 60 minutes of fun") },
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF161726),
                        unfocusedContainerColor = Color(0xFF161726),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Category dropdown simulation
                Text("Category", color = Color(0xFF9CA3AF), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categoriesList) { cat ->
                        val isSelected = category == cat
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isSelected) Color(0xFF8B5CF6) else Color(0xFF161726),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { category = cat }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = cat, color = if (isSelected) Color.White else Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Coin Cost
                Text("Coin Cost", color = Color(0xFF9CA3AF), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                TextField(
                    value = costText,
                    onValueChange = { costText = it },
                    placeholder = { Text("e.g. 100") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF161726),
                        unfocusedContainerColor = Color(0xFF161726),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Icon / Emoji selector
                Text("Select Icon / Emoji", color = Color(0xFF9CA3AF), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Selected preview
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xFF1F2033), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = icon, fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(defaultIcons) { defaultIcon ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFF161726), CircleShape)
                                    .clickable { icon = defaultIcon },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = defaultIcon, fontSize = 20.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, Color(0xFF374151)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val finalCost = costText.toIntOrNull() ?: 0
                            if (name.isNotEmpty()) {
                                onSave(name, desc, category, finalCost, icon)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
