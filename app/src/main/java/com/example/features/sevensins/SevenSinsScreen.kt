package com.example.features.sevensins

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Shield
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
import com.example.localization.LocalStrings
import com.example.ui.components.SevenSinsModuleIcon

data class SinTracker(
    val id: String,
    val name: String,
    val virtue: String,
    val description: String,
    var cleanDays: Int,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SevenSinsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current

    var sins by remember {
        mutableStateOf(
            listOf(
                SinTracker("1", "Pride (Гординя)", "Humility (Смирення)", "Ego check, listen before speaking", 28, Color(0xFFFBBF24)),
                SinTracker("2", "Greed (Жадібність)", "Generosity (Щедрість)", "Abundance mindset, sharing value", 19, Color(0xFF10B981)),
                SinTracker("3", "Lust (Хтивість)", "Chastity & Focus (Цнотливість)", "Dopamine mastery, energy transmutation", 42, Color(0xFFF43F5E)),
                SinTracker("4", "Envy (Заздрість)", "Gratitude (Вдячність)", "Celebrating others' success", 35, Color(0xFF38BDF8)),
                SinTracker("5", "Gluttony (Обжерливість)", "Temperance (Помірність)", "Mindful consumption, fasting", 14, Color(0xFFA78BFA)),
                SinTracker("6", "Wrath (Гнів)", "Patience & Peace (Терпіння)", "Stoic calm, emotional control", 21, Color(0xFFEF4444)),
                SinTracker("7", "Sloth (Лінощі)", "Diligence (Старанність)", "Instant execution, zero procrastination", 30, Color(0xFF818CF8))
            )
        )
    }

    val totalCleanDays = sins.sumOf { it.cleanDays }
    val averageStreak = totalCleanDays / sins.size

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF090A0F),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SevenSinsModuleIcon(size = 28.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = s.moduleSevenSins,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("seven_sins_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F101A)
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Willpower Fortress Header
            item {
                Surface(
                    color = Color(0xFF131524),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFF262840)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Willpower & Mastery Score",
                                    color = Color(0xFF9CA3AF),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$averageStreak",
                                        color = Color.White,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = " days avg clean streak",
                                        color = Color(0xFF8E95A5),
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                                    )
                                }
                            }

                            // Discipline XP buff badge
                            Surface(
                                color = Color(0xFF221E38),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "🛡️ +100 DIS XP",
                                    color = Color(0xFFD8B4FE),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Clean Days: $totalCleanDays", color = Color(0xFFCBD5E1), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Status: Unyielding Will", color = Color(0xFF10B981), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Sins List Header
            item {
                Text(
                    text = "Vices vs. Virtues",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Sins List
            items(sins, key = { it.id }) { sin ->
                Surface(
                    color = Color(0xFF131524),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFF262840)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = CircleShape,
                                color = sin.color.copy(alpha = 0.18f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = sin.color,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = sin.name,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = sin.virtue,
                                    color = sin.color,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = sin.description,
                                    color = Color(0xFF8E95A5),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${sin.cleanDays}d",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Resisted",
                                color = Color(0xFF10B981),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(90.dp)) }
        }
    }
}
