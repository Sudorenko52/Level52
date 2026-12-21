package com.example.features.medical

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.database.CheckupEntity
import com.example.database.MedicationEntity
import com.example.database.SymptomEntryEntity
import com.example.database.VitalRecordEntity
import com.example.viewmodels.MedicalUiState

val MedicalBgColor = Color(0xFF07060F)
val MedicalCardBg = Color(0xFF131126)
val MedicalCardBorder = Color(0xFF2E264E)
val MedicalPurplePrimary = Color(0xFF8B5CF6)
val MedicalPurpleDark = Color(0xFF6D28D9)
val MedicalPurpleBright = Color(0xFFA855F7)
val MedicalPurpleNeon = Color(0xFFC084FC)
val MedicalTextWhite = Color.White
val MedicalTextMuted = Color(0xFF94A3B8)
val MedicalTextSubtle = Color(0xFF64748B)

@Composable
fun MedicalHeartEcgIcon(
    size: Dp = 46.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Ambient glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFA855F7).copy(alpha = 0.45f),
                        Color(0xFF7C3AED).copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.65f
                )
            )

            // Heart shape gradient
            val heartBrush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFC084FC),
                    Color(0xFFA855F7),
                    Color(0xFF7C3AED),
                    Color(0xFF4C1D95)
                )
            )

            val heartPath = Path().apply {
                moveTo(w * 0.5f, h * 0.85f)
                cubicTo(w * 0.15f, h * 0.65f, w * 0.05f, h * 0.35f, w * 0.28f, h * 0.22f)
                cubicTo(w * 0.42f, h * 0.15f, w * 0.5f, h * 0.32f, w * 0.5f, h * 0.32f)
                cubicTo(w * 0.5f, h * 0.32f, w * 0.58f, h * 0.15f, w * 0.72f, h * 0.22f)
                cubicTo(w * 0.95f, h * 0.35f, w * 0.85f, h * 0.65f, w * 0.5f, h * 0.85f)
                close()
            }
            drawPath(path = heartPath, brush = heartBrush)

            // ECG Pulse Line across the heart
            val ecgPath = Path().apply {
                moveTo(w * 0.2f, h * 0.52f)
                lineTo(w * 0.35f, h * 0.52f)
                lineTo(w * 0.42f, h * 0.38f)
                lineTo(w * 0.50f, h * 0.68f)
                lineTo(w * 0.58f, h * 0.44f)
                lineTo(w * 0.65f, h * 0.52f)
                lineTo(w * 0.80f, h * 0.52f)
            }
            drawPath(
                path = ecgPath,
                color = Color.White.copy(alpha = 0.9f),
                style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
            )
        }
    }
}

// Format vital timestamp consistently (e.g. "Today, 08:30" or "Sep 22, 2026")
fun formatVitalTimestamp(dateStr: String, timeStr: String = ""): String {
    if (dateStr.isBlank()) return "No data"
    return try {
        val today = java.time.LocalDate.now()
        val recordDate = java.time.LocalDate.parse(dateStr.trim())
        val timeDisplay = if (timeStr.isNotBlank()) ", $timeStr" else ""
        if (recordDate.isEqual(today)) {
            "Today$timeDisplay"
        } else {
            val dtf = java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy", java.util.Locale.ENGLISH)
            recordDate.format(dtf)
        }
    } catch (e: Exception) {
        if (timeStr.isNotBlank()) "$dateStr, $timeStr" else dateStr
    }
}

fun formatCheckupDate(dateStr: String): String {
    if (dateStr.isBlank()) return "No upcoming checkups"
    return try {
        val date = java.time.LocalDate.parse(dateStr.trim())
        val dtf = java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy", java.util.Locale.ENGLISH)
        date.format(dtf)
    } catch (e: Exception) {
        dateStr
    }
}

// 1. BIOCHARGE CARD (Compact premium card for Energy & Recovery)
@Composable
fun BioChargeCard(
    currentValue: Int,
    onDetailsClick: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onDetailsClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF15112B)),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Brush.horizontalGradient(
            listOf(
                Color(0xFF6D28D9).copy(alpha = 0.8f),
                Color(0xFFD97706).copy(alpha = 0.45f)
            )
        ))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFA855F7).copy(alpha = 0.12f),
                            Color(0xFFF59E0B).copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.4f),
                        radius = size.width * 0.5f
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Header row: ⚡ BIOCHARGE, + Add BioCharge button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2E1A47)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⚡", fontSize = 13.sp)
                        }
                        Text(
                            text = "BIOCHARGE",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF261D45))
                            .border(1.dp, Color(0xFF4C3375), RoundedCornerShape(8.dp))
                            .clickable(onClick = onAddClick)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "+ Add BioCharge",
                            color = Color(0xFFC084FC),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Middle row: [ 62 / 100 ] on left, [ ENERGY ] gauge on right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$currentValue",
                                color = Color.White,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.5).sp
                            )
                            Text(
                                text = " / 100",
                                color = Color(0xFFA78BFA),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 5.dp, start = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Energy & Recovery",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Current level",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.5.sp
                        )
                    }

                    // Compact Energy Meter
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF2A1C47))
                                .border(1.dp, Color(0xFF6D28D9).copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "ENERGY",
                                color = Color(0xFFFBBF24),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                        }

                        // Compact Circular Gauge
                        Box(
                            modifier = Modifier.size(52.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 5.dp.toPx()
                                val arcRadius = (size.minDimension - strokeWidth) / 2
                                val center = Offset(size.width / 2, size.height / 2)

                                drawCircle(
                                    color = Color(0xFF261D42),
                                    radius = arcRadius,
                                    center = center,
                                    style = Stroke(width = strokeWidth)
                                )

                                val sweep = (currentValue.coerceIn(0, 100) / 100f) * 360f
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        listOf(
                                            Color(0xFFF59E0B),
                                            Color(0xFFA855F7),
                                            Color(0xFF38BDF8),
                                            Color(0xFFF59E0B)
                                        )
                                    ),
                                    startAngle = -90f,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "$currentValue%",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom row: "View details →"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "View details →",
                        color = Color(0xFFC084FC),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onDetailsClick)
                            .padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}

// 2. SLEEP OVERVIEW CARD (Per ТЗ: 7h 32m | Deep 1h 42m, REM 1h 35m, Light 4h 15m | Source: Zepp)
@Composable
fun SleepOverviewCard(
    totalDurationText: String,
    deepText: String,
    remText: String,
    lightText: String,
    sourceText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MedicalCardBg),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MedicalCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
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
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E1B4B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🌙", fontSize = 12.sp)
                    }
                    Text(
                        text = "SLEEP",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF1E1B4B))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Source: $sourceText",
                        color = Color(0xFFA5B4FC),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = totalDurationText,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Sleep Stage Distribution Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.25f)
                        .fillMaxHeight()
                        .background(Color(0xFF4338CA))
                )
                Spacer(modifier = Modifier.width(2.dp))
                Box(
                    modifier = Modifier
                        .weight(0.22f)
                        .fillMaxHeight()
                        .background(Color(0xFF818CF8))
                )
                Spacer(modifier = Modifier.width(2.dp))
                Box(
                    modifier = Modifier
                        .weight(0.53f)
                        .fillMaxHeight()
                        .background(Color(0xFF38BDF8))
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF4338CA)))
                    Text("Deep $deepText", color = MedicalTextMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF818CF8)))
                    Text("REM $remText", color = MedicalTextMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF38BDF8)))
                    Text("Light $lightText", color = MedicalTextMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

// 3. HEART RATE OVERVIEW CARD (Per ТЗ: 62 bpm | Resting: 58 bpm | Today: 52–104 bpm | Source: Zepp)
@Composable
fun HeartRateOverviewCard(
    currentBpmText: String,
    restingBpmText: String,
    todayRangeText: String,
    sourceText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MedicalCardBg),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MedicalCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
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
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF3F1426)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("❤️", fontSize = 12.sp)
                    }
                    Text(
                        text = "HEART RATE",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF261223))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Source: $sourceText",
                        color = Color(0xFFF472B6),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = currentBpmText,
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Resting: $restingBpmText",
                        color = MedicalTextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Today",
                        color = MedicalTextSubtle,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = todayRangeText,
                        color = Color(0xFFF43F5E),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// 4. BLOOD OXYGEN OVERVIEW CARD (Per ТЗ: 95% | Last measurement: 15:46 | Source: Zepp)
@Composable
fun BloodOxygenOverviewCard(
    valueText: String,
    lastMeasurementText: String,
    sourceText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MedicalCardBg),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MedicalCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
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
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0F2F38)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🫁", fontSize = 12.sp)
                    }
                    Text(
                        text = "BLOOD OXYGEN",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF0C2B33))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Source: $sourceText",
                        color = Color(0xFF38BDF8),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = valueText,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Last measurement: $lastMeasurementText",
                    color = MedicalTextMuted,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// 5. ACTIVITY OVERVIEW CARD (Per ТЗ: 9 897 steps | 6.8 km | 420 kcal | Source: Zepp)
@Composable
fun ActivityOverviewCard(
    stepsText: String,
    distanceText: String,
    caloriesText: String,
    sourceText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MedicalCardBg),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MedicalCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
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
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2E200B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⚡", fontSize = 12.sp)
                    }
                    Text(
                        text = "ACTIVITY",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF261908))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Source: $sourceText",
                        color = Color(0xFFFBBF24),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stepsText,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("📍", fontSize = 12.sp)
                    Text(text = distanceText, color = MedicalTextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("🔥", fontSize = 12.sp)
                    Text(text = caloriesText, color = MedicalTextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// 6. HEALTH CONNECT INTEGRATION CARD (Settings / Overview Banner)
@Composable
fun HealthConnectStatusBanner(
    isConnected: Boolean,
    isSyncing: Boolean,
    onSyncClick: () -> Unit,
    onConfigureClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onConfigureClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF100E26)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (isConnected) Color(0xFF1E3A8A).copy(alpha = 0.6f) else Color(0xFF4C3375))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(if (isConnected) Color(0xFF10B981) else Color(0xFFF59E0B))
                )
                Text(
                    text = if (isConnected) "HEALTH CONNECT • CONNECTED" else "HEALTH CONNECT • DISCONNECTED",
                    color = if (isConnected) Color(0xFF34D399) else Color(0xFFFBBF24),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }

            Button(
                onClick = onSyncClick,
                enabled = !isSyncing,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Sync",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text("Sync Now", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 7. VITALS METRIC CARD (Interactive grid item for Vitals section)
@Composable
fun VitalMetricCard(
    icon: String,
    label: String,
    value: String,
    subtitle: String? = null,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(86.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MedicalCardBg),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MedicalCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(text = icon, fontSize = 13.5.sp)
                    Text(
                        text = label,
                        color = MedicalTextMuted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Details for $label",
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(14.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = value,
                    color = if (value == "—" || value == "No data") MedicalTextSubtle else MedicalTextWhite,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.weight(1f, fill = false)
                )

                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = subtitle,
                        color = Color(0xFFFBBF24),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 1.dp)
                    )
                }
            }
        }
    }
}

// 8. MODULE ROWS (Symptoms, Medications, Checkups, Notes)
@Composable
fun MedicalRowItemCard(
    icon: String,
    title: String,
    subtitle: String,
    statusText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MedicalCardBg),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MedicalCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1A1733))
                    .border(1.dp, Color(0xFF3B3363), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = MedicalTextWhite,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = MedicalTextMuted,
                    fontSize = 11.5.sp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = statusText,
                    color = MedicalTextMuted,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MedicalTextSubtle,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// 9. HEALTH CONTRIBUTION CARD (Discipline & Vitality — Clean, truthful RPG attribution)
@Composable
fun HealthContributionCard(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MedicalCardBg),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MedicalCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "HEALTH CONTRIBUTION",
                color = MedicalTextMuted,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("❤️", fontSize = 14.sp)
                    Text(
                        text = "+ Vitality",
                        color = Color(0xFF34D399),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("🎯", fontSize = 14.sp)
                    Text(
                        text = "+ Discipline",
                        color = Color(0xFFA78BFA),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Healthy sleep (7h+), 8,000+ daily steps, taking medications and logging health data fuel character progression.",
                color = MedicalTextSubtle,
                fontSize = 10.5.sp,
                lineHeight = 14.sp
            )
        }
    }
}

// 10. QUICK LOG BUTTON
@Composable
fun QuickLogButton(
    icon: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF16132D)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFF2E2452))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = icon, fontSize = 13.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

// 11. SYMPTOM CARD
@Composable
fun SymptomCard(
    symptom: SymptomEntryEntity,
    onResolve: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val severityColor = when (symptom.intensity.lowercase()) {
        "mild" -> Color(0xFF34D399)
        "moderate" -> Color(0xFFFBBF24)
        "severe" -> Color(0xFFEF4444)
        else -> Color(0xFFA78BFA)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MedicalCardBg),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MedicalCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = symptom.name,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(severityColor.copy(alpha = 0.2f))
                            .border(1.dp, severityColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = symptom.intensity,
                            color = severityColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (symptom.status == "Active") Color(0xFF311042) else Color(0xFF0F2E22))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = symptom.status,
                        color = if (symptom.status == "Active") Color(0xFFE879F9) else Color(0xFF34D399),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Started: ${formatCheckupDate(symptom.date)}",
                    color = MedicalTextMuted,
                    fontSize = 11.5.sp
                )
                if (symptom.duration.isNotBlank()) {
                    Text("•", color = MedicalTextSubtle, fontSize = 11.sp)
                    Text(
                        text = symptom.duration,
                        color = MedicalTextMuted,
                        fontSize = 11.5.sp
                    )
                }
            }

            if (symptom.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = symptom.description,
                    color = Color(0xFFCBD5E1),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (symptom.status == "Active") {
                    TextButton(onClick = onResolve) {
                        Text("✓ Mark Resolved", color = Color(0xFF34D399), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
                TextButton(onClick = onDelete) {
                    Text("Delete", color = Color(0xFFEF4444), fontSize = 11.5.sp)
                }
            }
        }
    }
}

// 12. MEDICATION CARD
@Composable
fun MedicationItemCard(
    medication: MedicationEntity,
    onTaken: () -> Unit,
    onSkip: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColor = when (medication.todayStatus) {
        "Taken" -> Color(0xFF34D399)
        "Skipped" -> Color(0xFF94A3B8)
        "Due" -> Color(0xFFF59E0B)
        "Missed" -> Color(0xFFEF4444)
        else -> Color(0xFFA78BFA) // Upcoming
    }

    val displayStatus = when (medication.todayStatus) {
        "Taken" -> "✓ Taken"
        "Skipped" -> "Skipped"
        "Due" -> "Due"
        else -> "Upcoming"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MedicalCardBg),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MedicalCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF231C42)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("💊", fontSize = 18.sp)
                    }
                    Column {
                        Text(
                            text = medication.name,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${medication.dosage} ${medication.unit} • ${medication.frequency}",
                            color = MedicalTextMuted,
                            fontSize = 11.5.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusColor.copy(alpha = 0.2f))
                        .border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = displayStatus,
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Schedule: ${medication.reminderTime}",
                    color = Color(0xFFA78BFA),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (medication.todayStatus != "Taken") {
                        Button(
                            onClick = onTaken,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("✓ Taken", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF064E3B).copy(alpha = 0.6f))
                                .border(1.dp, Color(0xFF10B981).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("Taken today", color = Color(0xFF34D399), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (medication.todayStatus != "Taken" && medication.todayStatus != "Skipped") {
                        OutlinedButton(
                            onClick = onSkip,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF94A3B8)),
                            border = BorderStroke(1.dp, Color(0xFF3B3363)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Skip", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// 13. CHECKUP CARD
@Composable
fun CheckupItemCard(
    checkup: CheckupEntity,
    onComplete: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUpcoming = checkup.status == "Upcoming"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MedicalCardBg),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MedicalCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF231C42)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🩺", fontSize = 18.sp)
                    }
                    Column {
                        Text(
                            text = checkup.type,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (checkup.doctorOrClinic.isNotBlank()) checkup.doctorOrClinic else "Medical Appointment",
                            color = MedicalTextMuted,
                            fontSize = 11.5.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isUpcoming) Color(0xFF311042) else Color(0xFF0F2E22))
                        .border(
                            1.dp,
                            if (isUpcoming) Color(0xFFA855F7) else Color(0xFF34D399),
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = checkup.status,
                        color = if (isUpcoming) Color(0xFFE879F9) else Color(0xFF34D399),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Date: ${formatCheckupDate(checkup.date)}${if (checkup.time.isNotBlank()) " • " + checkup.time else ""}",
                    color = Color(0xFFA78BFA),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )

                if (isUpcoming) {
                    Button(
                        onClick = onComplete,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("✓ Complete", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (checkup.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = checkup.notes,
                    color = MedicalTextMuted,
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )
            }
        }
    }
}
