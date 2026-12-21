package com.example.features.medical

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.database.BioChargeHistoryPoint
import com.example.database.CheckupEntity
import com.example.database.MedicationEntity
import com.example.database.VitalRecordEntity
import com.example.viewmodels.MedicalUiState
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// 1. ADD VITAL DIALOG (Manual metrics only per ТЗ: Weight, Blood Pressure, Temperature)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddVitalDialog(
    initialType: String = "WEIGHT",
    onDismiss: () -> Unit,
    onSave: (type: String, val1: Float, val2: Float, unit: String, date: String, time: String, notes: String) -> Unit
) {
    val types = listOf(
        "WEIGHT" to "Weight",
        "BLOOD_PRESSURE" to "Blood Pressure",
        "TEMPERATURE" to "Temperature"
    )

    var selectedType by remember {
        mutableStateOf(if (types.any { it.first == initialType }) initialType else "WEIGHT")
    }
    var value1 by remember { mutableStateOf("") }
    var value2 by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    var time by remember {
        mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")))
    }
    var notes by remember { mutableStateOf("") }

    val currentUnit = when (selectedType) {
        "WEIGHT" -> "kg"
        "BLOOD_PRESSURE" -> "mmHg"
        "TEMPERATURE" -> "°C"
        else -> ""
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131126)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF2E264E))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Add Manually",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Log real manual measurements. Automated vitals sync via Zepp & Health Connect.",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                Text(
                    text = "METRIC TYPE",
                    color = Color(0xFFA78BFA),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                // Type Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    types.forEach { (typeId, typeLabel) ->
                        val isSelected = selectedType == typeId
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) Color(0xFF7C3AED) else Color(0xFF1E1A38))
                                .border(
                                    1.dp,
                                    if (isSelected) Color(0xFFA855F7) else Color(0xFF332A59),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    selectedType = typeId
                                    value1 = ""
                                    value2 = ""
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = typeLabel,
                                color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Input values with realistic placeholders
                if (selectedType == "BLOOD_PRESSURE") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = value1,
                            onValueChange = { value1 = it },
                            label = { Text("Systolic (mmHg)") },
                            placeholder = { Text("120", color = Color(0xFF64748B)) },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = medicalTextFieldColors()
                        )
                        OutlinedTextField(
                            value = value2,
                            onValueChange = { value2 = it },
                            label = { Text("Diastolic (mmHg)") },
                            placeholder = { Text("80", color = Color(0xFF64748B)) },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = medicalTextFieldColors()
                        )
                    }
                } else if (selectedType == "WEIGHT") {
                    OutlinedTextField(
                        value = value1,
                        onValueChange = { value1 = it },
                        label = { Text("Weight (kg)") },
                        placeholder = { Text("65.0", color = Color(0xFF64748B)) },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = medicalTextFieldColors()
                    )
                } else {
                    OutlinedTextField(
                        value = value1,
                        onValueChange = { value1 = it },
                        label = { Text("Temperature (°C)") },
                        placeholder = { Text("36.6", color = Color(0xFF64748B)) },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = medicalTextFieldColors()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date (YYYY-MM-DD)") },
                        modifier = Modifier.weight(1f),
                        colors = medicalTextFieldColors()
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Time (HH:mm)") },
                        modifier = Modifier.weight(1f),
                        colors = medicalTextFieldColors()
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    placeholder = { Text("e.g. Morning fasting measurement", color = Color(0xFF64748B)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = medicalTextFieldColors()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color(0xFF94A3B8))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val v1 = value1.toFloatOrNull() ?: if (selectedType == "WEIGHT") 65f else if (selectedType == "BLOOD_PRESSURE") 120f else 36.6f
                            val v2 = value2.toFloatOrNull() ?: if (selectedType == "BLOOD_PRESSURE") 80f else 0f
                            onSave(selectedType, v1, v2, currentUnit, date, time, notes)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save Entry", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 2. ADD SYMPTOM DIALOG
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSymptomDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, severity: String, duration: String, notes: String, startDate: String, time: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }
    var severity by remember { mutableStateOf("Mild") }
    var duration by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    var time by remember { mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))) }

    val categories = listOf("General", "Pain", "Respiratory", "Digestive", "Skin", "Neurological")
    val severities = listOf("Mild", "Moderate", "Severe")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131126)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF2E264E))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Log Symptom",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Symptom Name (e.g. Headache)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = medicalTextFieldColors()
                )

                Text(
                    text = "SEVERITY",
                    color = Color(0xFFA78BFA),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    severities.forEach { sev ->
                        val isSelected = severity == sev
                        val color = when (sev) {
                            "Mild" -> Color(0xFF34D399)
                            "Moderate" -> Color(0xFFFBBF24)
                            else -> Color(0xFFEF4444)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) color.copy(alpha = 0.25f) else Color(0xFF1E1A38))
                                .border(
                                    1.dp,
                                    if (isSelected) color else Color(0xFF332A59),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { severity = sev }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = sev,
                                color = if (isSelected) color else Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Duration (e.g. 2 hours, Since morning)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = medicalTextFieldColors()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("Start Date") },
                        modifier = Modifier.weight(1f),
                        colors = medicalTextFieldColors()
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Time") },
                        modifier = Modifier.weight(1f),
                        colors = medicalTextFieldColors()
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / triggers") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = medicalTextFieldColors()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color(0xFF94A3B8))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onSave(name, category, severity, duration, notes, startDate, time)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save Symptom", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 3. ADD MEDICATION DIALOG
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMedicationDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, dose: String, unit: String, freq: String, time: String, start: String, end: String, notes: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("mg") }
    var frequency by remember { mutableStateOf("Daily") }
    var time by remember { mutableStateOf("09:00") }
    var startDate by remember { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    var endDate by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val units = listOf("mg", "IU", "ml", "caps", "drops")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131126)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF2E264E))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Add Medication",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Medication Name (e.g. Vitamin D3)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = medicalTextFieldColors()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = dosage,
                        onValueChange = { dosage = it },
                        label = { Text("Dosage (e.g. 2000)") },
                        modifier = Modifier.weight(1.2f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = medicalTextFieldColors()
                    )

                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit (mg, IU)") },
                        modifier = Modifier.weight(0.8f),
                        colors = medicalTextFieldColors()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = frequency,
                        onValueChange = { frequency = it },
                        label = { Text("Frequency (e.g. Daily)") },
                        modifier = Modifier.weight(1f),
                        colors = medicalTextFieldColors()
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Schedule Time") },
                        modifier = Modifier.weight(1f),
                        colors = medicalTextFieldColors()
                    )
                }

                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("Start Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = medicalTextFieldColors()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (e.g. take with food)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = medicalTextFieldColors()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color(0xFF94A3B8))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onSave(name, dosage, unit, frequency, time, startDate, endDate, notes)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save Medication", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 4. MEDICATION DETAIL DIALOG
@Composable
fun MedicationDetailDialog(
    medication: MedicationEntity,
    onDismiss: () -> Unit,
    onTaken: () -> Unit,
    onSkip: () -> Unit,
    onDelete: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131126)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF2E264E))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = medication.name,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Dosage: ${medication.dosage} ${medication.unit}",
                    color = Color(0xFFA78BFA),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Schedule: ${medication.reminderTime} • ${medication.frequency}",
                    color = Color(0xFF94A3B8),
                    fontSize = 13.sp
                )

                Text(
                    text = "Started: ${medication.startDate}",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp
                )

                if (medication.notes.isNotBlank()) {
                    Text(
                        text = "Notes: ${medication.notes}",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDelete) {
                        Text("Delete", color = Color(0xFFEF4444), fontSize = 12.sp)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (medication.todayStatus != "Taken" && medication.todayStatus != "Skipped") {
                            OutlinedButton(
                                onClick = onSkip,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF94A3B8)),
                                border = BorderStroke(1.dp, Color(0xFF3B3363)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Skip")
                            }
                        }
                        if (medication.todayStatus != "Taken") {
                            Button(
                                onClick = onTaken,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("✓ Mark Taken")
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF064E3B).copy(alpha = 0.6f))
                                    .border(1.dp, Color(0xFF10B981).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text("✓ Taken Today", color = Color(0xFF34D399), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 5. ADD CHECKUP DIALOG
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCheckupDialog(
    onDismiss: () -> Unit,
    onSave: (type: String, date: String, time: String, doctorOrClinic: String, notes: String, repeat: String) -> Unit
) {
    var type by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now().plusWeeks(2).format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    var time by remember { mutableStateOf("10:00") }
    var doctorOrClinic by remember { mutableStateOf("") }
    var repeatInterval by remember { mutableStateOf("None") }
    var notes by remember { mutableStateOf("") }

    val quickTypes = listOf("Dentist", "Blood Test", "General Checkup", "Ophthalmologist", "Specialist")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131126)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF2E264E))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Schedule Checkup",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                // Quick type selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickTypes.take(3).forEach { qt ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (type == qt) Color(0xFF7C3AED) else Color(0xFF1E1A38))
                                .clickable { type = qt }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = qt,
                                color = if (type == qt) Color.White else Color(0xFF94A3B8),
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = type,
                    onValueChange = { type = it },
                    label = { Text("Checkup / Procedure Type") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = medicalTextFieldColors()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date (YYYY-MM-DD)") },
                        modifier = Modifier.weight(1.2f),
                        colors = medicalTextFieldColors()
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Time (HH:mm)") },
                        modifier = Modifier.weight(0.8f),
                        colors = medicalTextFieldColors()
                    )
                }

                OutlinedTextField(
                    value = doctorOrClinic,
                    onValueChange = { doctorOrClinic = it },
                    label = { Text("Doctor or Clinic") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = medicalTextFieldColors()
                )

                OutlinedTextField(
                    value = repeatInterval,
                    onValueChange = { repeatInterval = it },
                    label = { Text("Repeat Interval (e.g. Every 6 months)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = medicalTextFieldColors()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / instructions") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = medicalTextFieldColors()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color(0xFF94A3B8))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (type.isNotBlank()) {
                                onSave(type, date, time, doctorOrClinic, notes, repeatInterval)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save Checkup", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 6. CHECKUP DETAIL DIALOG
@Composable
fun CheckupDetailDialog(
    checkup: CheckupEntity,
    onDismiss: () -> Unit,
    onComplete: (String) -> Unit,
    onDelete: () -> Unit
) {
    var resultText by remember { mutableStateOf(checkup.result) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131126)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF2E264E))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = checkup.type,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Scheduled: ${formatCheckupDate(checkup.date)}${if (checkup.time.isNotBlank()) " at " + checkup.time else ""}",
                    color = Color(0xFFA78BFA),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )

                if (checkup.doctorOrClinic.isNotBlank()) {
                    Text(
                        text = "Location/Doctor: ${checkup.doctorOrClinic}",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.5.sp
                    )
                }

                if (checkup.notes.isNotBlank()) {
                    Text(
                        text = "Notes: ${checkup.notes}",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }

                if (checkup.status == "Upcoming") {
                    OutlinedTextField(
                        value = resultText,
                        onValueChange = { resultText = it },
                        label = { Text("Findings / Results (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = medicalTextFieldColors()
                    )
                } else if (checkup.result.isNotBlank()) {
                    Text(
                        text = "Result: ${checkup.result}",
                        color = Color(0xFF34D399),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDelete) {
                        Text("Delete", color = Color(0xFFEF4444), fontSize = 12.sp)
                    }

                    if (checkup.status == "Upcoming") {
                        Button(
                            onClick = { onComplete(resultText) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("✓ Complete Checkup")
                        }
                    } else {
                        TextButton(onClick = onDismiss) {
                            Text("Close", color = Color(0xFFA78BFA))
                        }
                    }
                }
            }
        }
    }
}

// 7. ADD NOTE DIALOG
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNoteDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, text: String, category: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }

    val categories = listOf("General", "Laboratory", "Doctor Advice", "Lifestyle", "Prescription")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131126)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF2E264E))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Add Medical Note",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Note Title") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = medicalTextFieldColors()
                )

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Note Details") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    maxLines = 5,
                    colors = medicalTextFieldColors()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color(0xFF94A3B8))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(title, text, category)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save Note", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 8. MEDICAL SETTINGS DIALOG (Per ТЗ: Health Connect integration, connection status, Sync Now, Connected Data)
@Composable
fun MedicalSettingsDialog(
    healthConnectState: com.example.viewmodels.HealthConnectUiState = com.example.viewmodels.HealthConnectUiState(),
    onSyncNow: () -> Unit = {},
    onRequestPermissions: () -> Unit = {},
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131126)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF2E264E))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Health Connect & Integrations",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = "HEALTH CONNECT STATUS",
                    color = Color(0xFFA78BFA),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                // Health Connect Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1733)),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (healthConnectState.isConnected) Color(0xFF10B981).copy(alpha = 0.5f) else Color(0xFF332A59))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "HEALTH CONNECT",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (healthConnectState.isConnected) Color(0xFF10B981) else Color(0xFFF59E0B))
                                )
                                Text(
                                    text = if (healthConnectState.isConnected) "Connected" else "Not Connected",
                                    color = if (healthConnectState.isConnected) Color(0xFF34D399) else Color(0xFFFBBF24),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Divider(color = Color(0xFF262045), thickness = 1.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Source", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            Text(healthConnectState.sourceName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Device", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            Text(healthConnectState.deviceName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Last Sync", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            Text(healthConnectState.lastSyncFormatted, color = Color(0xFFA78BFA), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onSyncNow,
                                enabled = !healthConnectState.isSyncing,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(38.dp)
                            ) {
                                if (healthConnectState.isSyncing) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Syncing...", fontSize = 12.sp)
                                } else {
                                    Text("Sync Now", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (!healthConnectState.isConnected) {
                                OutlinedButton(
                                    onClick = onRequestPermissions,
                                    border = BorderStroke(1.dp, Color(0xFF7C3AED)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC084FC)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).height(38.dp)
                                ) {
                                    Text("Connect", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        healthConnectState.syncMessage?.let { msg ->
                            Text(
                                text = msg,
                                color = Color(0xFF38BDF8),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }

                // CONNECTED DATA SECTION (Per ТЗ checklist)
                Text(
                    text = "CONNECTED DATA",
                    color = Color(0xFFA78BFA),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF16142B)),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF262045))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val connectedItems = listOf(
                            "Sleep",
                            "Heart Rate",
                            "Resting Heart Rate",
                            "Blood Oxygen (SpO₂)",
                            "Steps",
                            "Exercise & Workouts",
                            "Calories",
                            "Respiratory Rate",
                            "VO₂ Max",
                            "Weight"
                        )

                        connectedItems.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("✓", color = Color(0xFF34D399), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(item, color = Color.White, fontSize = 12.5.sp)
                                }
                                Text(
                                    text = if (healthConnectState.isConnected) "Read active" else "Not available",
                                    color = if (healthConnectState.isConnected) Color(0xFF34D399) else Color(0xFF64748B),
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "• LevelUP utilizes Android Health Connect read-only permissions without modifying your Zepp data.\n• BioCharge is tracked separately as a manual/readiness indicator.",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF261D45)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun medicalTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedContainerColor = Color(0xFF1A1733),
    unfocusedContainerColor = Color(0xFF1A1733),
    cursorColor = Color(0xFFA855F7),
    focusedBorderColor = Color(0xFFA855F7),
    unfocusedBorderColor = Color(0xFF332A59),
    focusedLabelColor = Color(0xFFA855F7),
    unfocusedLabelColor = Color(0xFF94A3B8)
)

// 10. ADD BIOCHARGE DIALOG (Range 0-100, manual entry for Energy & Recovery)
@Composable
fun AddBioChargeDialog(
    initialValue: Int = 62,
    onDismiss: () -> Unit,
    onSave: (value: Int, date: String, time: String) -> Unit
) {
    val today = LocalDate.now()
    val now = LocalTime.now()
    val dtfDisplay = DateTimeFormatter.ofPattern("MMM d, yyyy", java.util.Locale.ENGLISH)
    val dtfIso = DateTimeFormatter.ISO_LOCAL_DATE
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    var bioChargeText by remember { mutableStateOf(initialValue.toString()) }
    var dateDisplay by remember { mutableStateOf(today.format(dtfDisplay)) }
    var dateIso by remember { mutableStateOf(today.format(dtfIso)) }
    var timeText by remember { mutableStateOf(now.format(timeFormatter)) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131126)),
            border = BorderStroke(1.dp, Color(0xFF2E264E)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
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
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2E1A47)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⚡", fontSize = 14.sp)
                        }
                        Column {
                            Text(
                                text = "Add BioCharge",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Energy & Recovery (0–100)",
                                color = Color(0xFFA78BFA),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF1E1A38))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "MANUAL",
                            color = Color(0xFFA78BFA),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // BioCharge Field
                Text(
                    text = "BioCharge",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = bioChargeText,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() }
                        if (filtered.length <= 3) {
                            bioChargeText = filtered
                            val num = filtered.toIntOrNull()
                            errorMessage = if (num != null && num > 100) "Range must be 0–100" else null
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("62", color = Color(0xFF64748B)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = medicalTextFieldColors(),
                    trailingIcon = {
                        Text(
                            text = "/ 100",
                            color = Color(0xFFA78BFA),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    }
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = Color(0xFFEF4444),
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Date Field
                Text(
                    text = "Date",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = dateDisplay,
                    onValueChange = { dateDisplay = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Sep 23, 2026", color = Color(0xFF64748B)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = medicalTextFieldColors()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Time Field
                Text(
                    text = "Time",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = timeText,
                    onValueChange = { timeText = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("10:20", color = Color(0xFF64748B)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = medicalTextFieldColors()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons: Cancel, Save
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF2E264E)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF94A3B8))
                    ) {
                        Text("Cancel", fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            val v = bioChargeText.toIntOrNull()?.coerceIn(0, 100) ?: 62
                            onSave(v, dateIso, timeText)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
                    ) {
                        Text("Save", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 11. BIOCHARGE DETAIL DIALOG (7-day history, average, highest, lowest, chart)
@Composable
fun BioChargeDetailDialog(
    currentValue: Int,
    history: List<BioChargeHistoryPoint>,
    average: Int,
    highest: Int,
    lowest: Int,
    onAddClick: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131126)),
            border = BorderStroke(1.dp, Color(0xFF2E264E)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header: ⚡ BIOCHARGE, close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("⚡", fontSize = 18.sp)
                        Text(
                            text = "BIOCHARGE",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Score Display: 62 / 100, Energy & Recovery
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
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = " / 100",
                                color = Color(0xFFA78BFA),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 5.dp, start = 2.dp)
                            )
                        }
                        Text(
                            text = "Energy & Recovery",
                            color = Color(0xFFC084FC),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF261D45))
                            .border(1.dp, Color(0xFF4C3375), RoundedCornerShape(8.dp))
                            .clickable(onClick = onAddClick)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "+ Add BioCharge",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color(0xFF231D42), thickness = 1.dp)
                Spacer(modifier = Modifier.height(14.dp))

                // 7 DAY HISTORY Header
                Text(
                    text = "7 DAY HISTORY",
                    color = Color(0xFFA78BFA),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 3 Stats: Average, Highest, Lowest
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatPill(label = "Average", value = "$average", color = Color(0xFF94A3B8), modifier = Modifier.weight(1f))
                    StatPill(label = "Highest", value = "$highest", color = Color(0xFF10B981), modifier = Modifier.weight(1f))
                    StatPill(label = "Lowest", value = "$lowest", color = Color(0xFF38BDF8), modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 7 DAY BAR CHART (Canvas)
                BioChargeHistoryChart(
                    history = history,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 7-day readings list
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF17142E))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    history.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.dayLabel,
                                color = if (item.isToday) Color.White else Color(0xFF94A3B8),
                                fontSize = 12.sp,
                                fontWeight = if (item.isToday) FontWeight.Bold else FontWeight.Normal
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(70.dp)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color(0xFF261D42))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth((item.value.coerceIn(0, 100) / 100f))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(Color(0xFF7C3AED), Color(0xFFF59E0B))
                                                )
                                            )
                                    )
                                }
                                Text(
                                    text = "${item.value}",
                                    color = if (item.isToday) Color(0xFFFBBF24) else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(28.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Close Button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF261D45))
                ) {
                    Text("Close", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// 12. BIOCHARGE HISTORY CHART (Custom Canvas)
@Composable
fun BioChargeHistoryChart(
    history: List<BioChargeHistoryPoint>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (history.isEmpty()) return@Canvas
        val count = history.size
        val barWidth = 20.dp.toPx()
        val spacing = (size.width - (barWidth * count)) / (count + 1)
        val chartHeight = size.height - 18.dp.toPx()

        history.forEachIndexed { index, point ->
            val x = spacing + index * (barWidth + spacing)
            val barH = (point.value.coerceIn(0, 100) / 100f) * chartHeight
            val y = chartHeight - barH

            val barBrush = if (point.isToday) {
                Brush.verticalGradient(
                    listOf(Color(0xFFF59E0B), Color(0xFFA855F7))
                )
            } else {
                Brush.verticalGradient(
                    listOf(Color(0xFF8B5CF6), Color(0xFF4C1D95))
                )
            }

            drawRoundRect(
                brush = barBrush,
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
        }
    }
}

// 13. STAT PILL
@Composable
fun StatPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF181530))
            .border(1.dp, Color(0xFF2A234E), RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = label, color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, color = color, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

// 14. VITAL HISTORY & DETAILED STATISTICS DIALOG (Per ТЗ: interactive metric details, charts, real data)
data class MetricHistoryChartPoint(
    val label: String,
    val value: Float,
    val displayValue: String
)

@Composable
fun MetricHistoryCanvasChart(
    points: List<MetricHistoryChartPoint>,
    isBarChart: Boolean = false,
    unit: String = "",
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(130.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF16142B))
                .border(1.dp, Color(0xFF262045), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("📈", fontSize = 20.sp)
                Text(
                    text = "No graph data for this period",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        return
    }

    val minVal = points.minOf { it.value }
    val maxVal = points.maxOf { it.value }
    val range = if (maxVal - minVal > 0.001f) maxVal - minVal else 1f
    val safeMin = (minVal - range * 0.1f).coerceAtLeast(0f)
    val safeMax = maxVal + range * 0.15f
    val safeRange = (safeMax - safeMin).coerceAtLeast(1f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF16142B))
            .border(1.dp, Color(0xFF262045), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(115.dp)
        ) {
            val w = size.width
            val h = size.height
            val n = points.size

            // Draw horizontal guideline grid
            val gridSteps = 3
            for (i in 0..gridSteps) {
                val y = h * (i.toFloat() / gridSteps)
                drawLine(
                    color = Color(0xFF262045),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f
                )
            }

            if (isBarChart) {
                // Bar chart
                val barWidth = (w / n * 0.55f).coerceIn(8f, 26f)
                val spacing = w / n
                points.forEachIndexed { i, pt ->
                    val x = i * spacing + spacing / 2f - barWidth / 2f
                    val barH = ((pt.value - safeMin) / safeRange * h).coerceIn(4f, h)
                    val y = h - barH
                    val isLast = i == points.lastIndex
                    val brush = if (isLast) {
                        Brush.verticalGradient(listOf(Color(0xFFF59E0B), Color(0xFFA855F7)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFFA855F7), Color(0xFF6366F1)))
                    }
                    drawRoundRect(
                        brush = brush,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barH),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                }
            } else {
                // Line chart with gradient fill
                if (n == 1) {
                    val pt = points[0]
                    val x = w / 2f
                    val y = h / 2f
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFFA855F7), Color(0xFF7C3AED))),
                        radius = 8f,
                        center = Offset(x, y)
                    )
                    drawCircle(color = Color.White, radius = 4f, center = Offset(x, y))
                } else {
                    val path = Path()
                    val fillPath = Path()
                    val spacing = w / (n - 1).coerceAtLeast(1)

                    val coords = points.mapIndexed { i, pt ->
                        val x = i * spacing
                        val y = h - ((pt.value - safeMin) / safeRange * h).coerceIn(6f, h - 6f)
                        Offset(x, y)
                    }

                    coords.forEachIndexed { i, offset ->
                        if (i == 0) {
                            path.moveTo(offset.x, offset.y)
                            fillPath.moveTo(offset.x, h)
                            fillPath.lineTo(offset.x, offset.y)
                        } else {
                            val prev = coords[i - 1]
                            val midX = (prev.x + offset.x) / 2f
                            path.cubicTo(midX, prev.y, midX, offset.y, offset.x, offset.y)
                            fillPath.cubicTo(midX, prev.y, midX, offset.y, offset.x, offset.y)
                        }
                    }

                    fillPath.lineTo(coords.last().x, h)
                    fillPath.close()

                    // Fill under curve
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFFA855F7).copy(alpha = 0.35f), Color.Transparent)
                        )
                    )

                    // Line stroke
                    drawPath(
                        path = path,
                        color = Color(0xFFC084FC),
                        style = Stroke(width = 5f)
                    )

                    // Data point circles
                    coords.forEachIndexed { i, offset ->
                        val isLast = i == coords.lastIndex
                        drawCircle(
                            color = if (isLast) Color(0xFFF59E0B) else Color(0xFFA855F7),
                            radius = if (isLast) 7f else 5f,
                            center = offset
                        )
                        drawCircle(color = Color.White, radius = 2.5f, center = offset)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // X-axis labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val labelCount = points.size.coerceAtMost(6)
            val step = (points.size.toFloat() / labelCount).coerceAtLeast(1f)
            for (i in 0 until labelCount) {
                val idx = (i * step).toInt().coerceAtMost(points.lastIndex)
                Text(
                    text = points[idx].label,
                    color = Color(0xFF94A3B8),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun MetricDetailStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF191632))
            .border(1.dp, Color(0xFF2C244E), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Column {
            Text(
                text = label,
                color = Color(0xFFA78BFA),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = if (value == "No data") Color(0xFF64748B) else Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun VitalHistoryDialog(
    vitalType: String,
    uiState: MedicalUiState? = null,
    allRecords: List<VitalRecordEntity>,
    onAddClick: () -> Unit,
    onDeleteRecord: (String) -> Unit,
    onDismiss: () -> Unit
) {
    data class MetricMeta(
        val icon: String,
        val title: String,
        val unit: String,
        val description: String,
        val isManual: Boolean = false,
        val isBarChart: Boolean = false
    )

    val meta = when (vitalType) {
        "SLEEP" -> MetricMeta("🌙", "Sleep", "hrs", "Sleep duration and restorative sleep stages", isManual = false, isBarChart = true)
        "STEPS" -> MetricMeta("🚶", "Steps", "steps", "Daily step count and ambulatory movement", isManual = false, isBarChart = true)
        "HEART_RATE" -> MetricMeta("❤️", "Heart Rate", "bpm", "Cardiovascular pulse rate throughout the day", isManual = false, isBarChart = false)
        "RESTING_HR" -> MetricMeta("💓", "Resting HR", "bpm", "Baseline resting heart rate during inactivity", isManual = false, isBarChart = false)
        "SPO2" -> MetricMeta("🫁", "Blood Oxygen", "%", "Arterial blood oxygen saturation percentage", isManual = false, isBarChart = false)
        "CALORIES" -> MetricMeta("🔥", "Calories", "kcal", "Active metabolic energy burned throughout the day", isManual = false, isBarChart = true)
        "RESPIRATORY_RATE" -> MetricMeta("💨", "Respiratory Rate", "rpm", "Breaths per minute during rest or sleep", isManual = false, isBarChart = false)
        "WEIGHT" -> MetricMeta("⚖️", "Weight", "kg", "Body mass and composition tracking", isManual = true, isBarChart = false)
        "BLOOD_PRESSURE" -> MetricMeta("🩺", "Blood Pressure", "mmHg", "Systolic and diastolic arterial blood pressure", isManual = true, isBarChart = false)
        "TEMPERATURE" -> MetricMeta("🌡️", "Body Temp", "°C", "Body temperature measurement", isManual = true, isBarChart = false)
        else -> MetricMeta("📊", vitalType, "", "Health metric tracking", isManual = true, isBarChart = false)
    }

    val typeRecords = remember(allRecords, vitalType) {
        when (vitalType) {
            "SLEEP" -> allRecords.filter { it.type == "SLEEP" }
            "STEPS" -> allRecords.filter { it.type == "STEPS" || it.type == "ACTIVITY" }
            "CALORIES" -> allRecords.filter { it.type == "CALORIES" || (it.type == "ACTIVITY" && it.notes.contains("kcal")) }
            else -> allRecords.filter { it.type == vitalType }
        }.sortedByDescending { it.timestamp }
    }

    val latestRecord = typeRecords.firstOrNull()

    // 7D / 30D period selector
    var selectedPeriod by remember { mutableStateOf("7D") }

    val periodFilteredRecords = remember(typeRecords, selectedPeriod) {
        val days = if (selectedPeriod == "7D") 7 else 30
        val cutoff = LocalDate.now().minusDays(days.toLong())
        typeRecords.filter {
            try {
                !LocalDate.parse(it.date).isBefore(cutoff)
            } catch (e: Exception) { true }
        }
    }

    // Prepare chart points
    val chartPoints = remember(periodFilteredRecords, vitalType, selectedPeriod) {
        if (vitalType == "SLEEP") {
            // Group by date to aggregate total sleep per day (main sleep + naps) per ТЗ
            val groupedByDate = periodFilteredRecords.groupBy { it.date }
            groupedByDate.keys.sorted().map { dateStr ->
                val sessions = groupedByDate[dateStr] ?: emptyList()
                val totalMins = sessions.sumOf { (it.valuePrimary * 60 + it.valueSecondary).toInt() }
                val hrs = totalMins / 60f
                val label = try {
                    val d = LocalDate.parse(dateStr)
                    d.format(DateTimeFormatter.ofPattern("dd/MM"))
                } catch (e: Exception) {
                    dateStr.takeLast(5)
                }
                val th = totalMins / 60
                val tm = totalMins % 60
                val display = if (th > 0 && tm > 0) "${th}h ${tm}m" else if (th > 0) "${th}h" else "${tm}m"
                MetricHistoryChartPoint(label, hrs, display)
            }
        } else {
            periodFilteredRecords.sortedBy { it.timestamp }.map { rec ->
                val label = try {
                    val d = LocalDate.parse(rec.date)
                    d.format(DateTimeFormatter.ofPattern("dd/MM"))
                } catch (e: Exception) {
                    rec.date.takeLast(5)
                }
                when (vitalType) {
                    "STEPS" -> MetricHistoryChartPoint(label, rec.valuePrimary, "%,d".format(Locale.US, rec.valuePrimary.toLong()))
                    "CALORIES" -> MetricHistoryChartPoint(label, rec.valuePrimary, "${rec.valuePrimary.toInt()} kcal")
                    "WEIGHT" -> MetricHistoryChartPoint(label, rec.valuePrimary, "%.1f kg".format(Locale.US, rec.valuePrimary))
                    else -> MetricHistoryChartPoint(label, rec.valuePrimary, "${rec.valuePrimary.toInt()} ${meta.unit}".trim())
                }
            }
        }
    }

    // Top large display value
    val currentLargeValue = when (vitalType) {
        "SLEEP" -> uiState?.mainSleepDisplayValue ?: latestRecord?.let { "${it.valuePrimary.toInt()}h ${it.valueSecondary.toInt()}m" } ?: "No data"
        "STEPS" -> uiState?.stepsDisplayValue ?: latestRecord?.let { "%,d".format(Locale.US, it.valuePrimary.toLong()) } ?: "No data"
        "HEART_RATE" -> uiState?.heartRateDisplayValue ?: latestRecord?.let { "${it.valuePrimary.toInt()} bpm" } ?: "No data"
        "RESTING_HR" -> uiState?.restingHrDisplayValue ?: latestRecord?.let { "${it.valuePrimary.toInt()} bpm" } ?: "No data"
        "SPO2" -> uiState?.spo2DisplayValue ?: latestRecord?.let { "${it.valuePrimary.toInt()}%" } ?: "No data"
        "CALORIES" -> uiState?.caloriesDisplayValue ?: latestRecord?.let { "${it.valuePrimary.toInt()} kcal" } ?: "No data"
        "RESPIRATORY_RATE" -> uiState?.respiratoryRateDisplayValue ?: latestRecord?.let { "${it.valuePrimary.toInt()} rpm" } ?: "No data"
        "WEIGHT" -> uiState?.weightDisplayValue ?: latestRecord?.let { "%.1f kg".format(Locale.US, it.valuePrimary) } ?: "No data"
        "BLOOD_PRESSURE" -> uiState?.latestBp?.let { "${it.valuePrimary.toInt()}/${it.valueSecondary.toInt()} mmHg" } ?: latestRecord?.let { "${it.valuePrimary.toInt()}/${it.valueSecondary.toInt()} mmHg" } ?: "No data"
        "TEMPERATURE" -> uiState?.latestTemp?.let { "%.1f °C".format(Locale.US, it.valuePrimary) } ?: latestRecord?.let { "%.1f °C".format(Locale.US, it.valuePrimary) } ?: "No data"
        else -> latestRecord?.let { "${it.valuePrimary}" } ?: "No data"
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .clip(RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131126)),
            border = BorderStroke(1.dp, Color(0xFF2E264E)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Header: Icon + Title + Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(meta.icon, fontSize = 22.sp)
                        Column {
                            Text(
                                text = meta.title.uppercase(Locale.ROOT),
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = meta.description,
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // 2. Large Current Value Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF191632)),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFF2C244E))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CURRENT / TODAY",
                                color = Color(0xFFA78BFA),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))

                            if (vitalType == "SLEEP") {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = currentLargeValue,
                                        color = if (currentLargeValue == "No data") Color(0xFF64748B) else Color.White,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    if (currentLargeValue != "No data") {
                                        Text(
                                            text = "Main sleep",
                                            color = Color(0xFFA78BFA),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(bottom = 3.dp)
                                        )
                                    }
                                }

                                if (uiState?.latestNapDisplayValue != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFF2E200B))
                                                .border(1.dp, Color(0xFFD97706).copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "+ ${uiState.latestNapDisplayValue} nap",
                                                color = Color(0xFFFBBF24),
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = "Total today: ${uiState.totalSleepTodayDisplayValue}",
                                            color = Color(0xFFCBD5E1),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                } else if (uiState?.totalSleepTodayDisplayValue != null && uiState.totalSleepTodayDisplayValue != "No data") {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "Total today: ${uiState.totalSleepTodayDisplayValue}",
                                        color = Color(0xFFCBD5E1),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                val mainRecord = uiState?.latestMainSleep ?: latestRecord
                                mainRecord?.let {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "Woke up: ${formatVitalTimestamp(it.date, it.time)}",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 10.5.sp
                                    )
                                }
                            } else {
                                Text(
                                    text = currentLargeValue,
                                    color = if (currentLargeValue == "No data") Color(0xFF64748B) else Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black
                                )
                                latestRecord?.let {
                                    Text(
                                        text = "Latest: ${formatVitalTimestamp(it.date, it.time)}",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                        }

                        if (meta.isManual) {
                            Button(
                                onClick = onAddClick,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("+ Log", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 3. Metric-Specific Breakdown Section
                when (vitalType) {
                    "SLEEP" -> {
                        // Sleep Stages timeline bar if stages exist
                        val deepStr = uiState?.sleepDeepText.orEmpty()
                        val remStr = uiState?.sleepRemText.orEmpty()
                        val lightStr = uiState?.sleepLightText.orEmpty()
                        if (deepStr.isNotBlank() || remStr.isNotBlank() || lightStr.isNotBlank()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "SLEEP STAGES",
                                    color = Color(0xFFA78BFA),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                // Timeline segments
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                // Timeline segments
                                ) {
                                    Box(modifier = Modifier.weight(0.22f).fillMaxHeight().background(Color(0xFF6366F1)))
                                    Box(modifier = Modifier.weight(0.21f).fillMaxHeight().background(Color(0xFFA855F7)))
                                    Box(modifier = Modifier.weight(0.52f).fillMaxHeight().background(Color(0xFF38BDF8)))
                                    Box(modifier = Modifier.weight(0.05f).fillMaxHeight().background(Color(0xFFF59E0B)))
                                }
                            }
                        }

                        // 4 Breakdown pills (Deep, REM, Light, Average)
                        val avgSleepMins = if (periodFilteredRecords.isNotEmpty()) {
                            val grouped = periodFilteredRecords.groupBy { it.date }
                            val dailyTotals = grouped.values.map { dayList ->
                                dayList.sumOf { (it.valuePrimary * 60 + it.valueSecondary).toInt() }
                            }
                            dailyTotals.average().toInt()
                        } else 0
                        val avgSleepText = if (avgSleepMins > 0) "${avgSleepMins / 60}h ${avgSleepMins % 60}m" else "No data"

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricDetailStatPill(
                                label = "Deep Sleep",
                                value = if (deepStr.isNotBlank()) deepStr else "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "REM",
                                value = if (remStr.isNotBlank()) remStr else "No data",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricDetailStatPill(
                                label = "Light Sleep",
                                value = if (lightStr.isNotBlank()) lightStr else "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Daily Avg",
                                value = avgSleepText,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    "STEPS" -> {
                        val avgSteps = if (periodFilteredRecords.isNotEmpty()) {
                            periodFilteredRecords.map { it.valuePrimary }.average().toLong()
                        } else 0L
                        val avgStepsText = if (avgSteps > 0) "%,d".format(Locale.US, avgSteps) else "No data"

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricDetailStatPill(
                                label = "Distance",
                                value = uiState?.activityDistanceText ?: "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Calories",
                                value = uiState?.activityCaloriesText ?: "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Daily Avg",
                                value = avgStepsText,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    "HEART_RATE" -> {
                        val avgHr = if (periodFilteredRecords.isNotEmpty()) {
                            periodFilteredRecords.map { it.valuePrimary }.average().toInt()
                        } else 0
                        val avgHrText = if (avgHr > 0) "$avgHr bpm" else "No data"

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricDetailStatPill(
                                label = "Resting HR",
                                value = uiState?.restingHrDisplayValue ?: "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Today Range",
                                value = uiState?.heartRateTodayRangeText?.ifBlank { "No data" } ?: "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Period Avg",
                                value = avgHrText,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    "RESTING_HR" -> {
                        val avgRhr = if (periodFilteredRecords.isNotEmpty()) {
                            periodFilteredRecords.map { it.valuePrimary }.average().toInt()
                        } else 0
                        val minRhr = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.minOf { it.valuePrimary }.toInt() else 0
                        val maxRhr = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.maxOf { it.valuePrimary }.toInt() else 0

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricDetailStatPill(
                                label = "Average",
                                value = if (avgRhr > 0) "$avgRhr bpm" else "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Lowest",
                                value = if (minRhr > 0) "$minRhr bpm" else "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Highest",
                                value = if (maxRhr > 0) "$maxRhr bpm" else "No data",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    "SPO2" -> {
                        val avgSpo2 = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.map { it.valuePrimary }.average().toInt() else 0
                        val minSpo2 = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.minOf { it.valuePrimary }.toInt() else 0
                        val maxSpo2 = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.maxOf { it.valuePrimary }.toInt() else 0

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricDetailStatPill(
                                label = "Average",
                                value = if (avgSpo2 > 0) "$avgSpo2%" else "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Min SpO₂",
                                value = if (minSpo2 > 0) "$minSpo2%" else "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Max SpO₂",
                                value = if (maxSpo2 > 0) "$maxSpo2%" else "No data",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    "CALORIES" -> {
                        val avgCal = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.map { it.valuePrimary }.average().toInt() else 0
                        val maxCal = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.maxOf { it.valuePrimary }.toInt() else 0
                        val totalCal = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.map { it.valuePrimary }.sum().toInt() else 0

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricDetailStatPill(
                                label = "Daily Avg",
                                value = if (avgCal > 0) "$avgCal kcal" else "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Highest Day",
                                value = if (maxCal > 0) "$maxCal kcal" else "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Total Burned",
                                value = if (totalCal > 0) "$totalCal kcal" else "No data",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    "RESPIRATORY_RATE" -> {
                        val avgResp = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.map { it.valuePrimary }.average().toInt() else 0
                        val minResp = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.minOf { it.valuePrimary }.toInt() else 0
                        val maxResp = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.maxOf { it.valuePrimary }.toInt() else 0

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricDetailStatPill(
                                label = "Average",
                                value = if (avgResp > 0) "$avgResp rpm" else "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Min Rate",
                                value = if (minResp > 0) "$minResp rpm" else "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Max Rate",
                                value = if (maxResp > 0) "$maxResp rpm" else "No data",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    "WEIGHT" -> {
                        val prevWeight = if (typeRecords.size >= 2) typeRecords[1].valuePrimary else 0f
                        val prevText = if (prevWeight > 0f) "%.1f kg".format(Locale.US, prevWeight) else "No data"
                        val changeText = if (typeRecords.size >= 2) {
                            val diff = typeRecords[0].valuePrimary - typeRecords[1].valuePrimary
                            (if (diff > 0) "+%.1f kg" else "%.1f kg").format(Locale.US, diff)
                        } else "No data"
                        val avgWeight = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.map { it.valuePrimary }.average().toFloat() else 0f
                        val avgText = if (avgWeight > 0f) "%.1f kg".format(Locale.US, avgWeight) else "No data"

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricDetailStatPill(
                                label = "Previous",
                                value = prevText,
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Change",
                                value = changeText,
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Period Avg",
                                value = avgText,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    "BLOOD_PRESSURE" -> {
                        val avgSys = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.map { it.valuePrimary }.average().toInt() else 0
                        val avgDia = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.map { it.valueSecondary }.average().toInt() else 0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricDetailStatPill(
                                label = "Avg Systolic",
                                value = if (avgSys > 0) "$avgSys mmHg" else "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Avg Diastolic",
                                value = if (avgDia > 0) "$avgDia mmHg" else "No data",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    "TEMPERATURE" -> {
                        val avgTemp = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.map { it.valuePrimary }.average().toFloat() else 0f
                        val maxTemp = if (periodFilteredRecords.isNotEmpty()) periodFilteredRecords.maxOf { it.valuePrimary } else 0f
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricDetailStatPill(
                                label = "Average Temp",
                                value = if (avgTemp > 0f) "%.1f °C".format(Locale.US, avgTemp) else "No data",
                                modifier = Modifier.weight(1f)
                            )
                            MetricDetailStatPill(
                                label = "Highest",
                                value = if (maxTemp > 0f) "%.1f °C".format(Locale.US, maxTemp) else "No data",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 4. Period Selector & Canvas Chart (7D / 30D)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "STATISTICS & TRENDS",
                        color = Color(0xFFA78BFA),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("7D", "30D").forEach { period ->
                            val isSelected = selectedPeriod == period
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) Color(0xFF7C3AED) else Color(0xFF1E1A38))
                                    .clickable { selectedPeriod = period }
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = period,
                                    color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                // Render Canvas Chart
                MetricHistoryCanvasChart(
                    points = chartPoints,
                    isBarChart = meta.isBarChart,
                    unit = meta.unit
                )

                // 5. Recorded History List
                Text(
                    text = "RECORDED HISTORY",
                    color = Color(0xFFA78BFA),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                if (periodFilteredRecords.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No records found for this period.",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        periodFilteredRecords.forEach { record ->
                            val isSleep = record.type == "SLEEP"
                            val sameDaySleeps = if (isSleep) allRecords.filter { it.type == "SLEEP" && it.date == record.date } else emptyList()
                            val mainSleepOfDay = if (isSleep) sameDaySleeps.maxByOrNull { (it.valuePrimary * 60 + it.valueSecondary).toInt() } else null
                            val isNap = isSleep && sameDaySleeps.size > 1 && record.id != mainSleepOfDay?.id

                            val recordValDisplay = when (record.type) {
                                "BLOOD_PRESSURE" -> "${record.valuePrimary.toInt()}/${record.valueSecondary.toInt()} ${record.unit}"
                                "WEIGHT" -> "%.1f ${record.unit}".format(Locale.US, record.valuePrimary)
                                "SLEEP" -> {
                                    val h = record.valuePrimary.toInt()
                                    val m = record.valueSecondary.toInt()
                                    when {
                                        h > 0 && m > 0 -> "${h}h ${m}m"
                                        h > 0 -> "${h}h"
                                        else -> "${m}m"
                                    }
                                }
                                "STEPS" -> "${"%,d".format(Locale.US, record.valuePrimary.toLong())} ${record.unit}"
                                else -> "${record.valuePrimary.toInt()} ${record.unit}"
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF16142B))
                                    .border(1.dp, Color(0xFF262045), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = recordValDisplay,
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (isSleep) {
                                            if (isNap) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(Color(0xFF2E200B))
                                                        .border(1.dp, Color(0xFFD97706).copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                                ) {
                                                    Text(
                                                        text = "Nap",
                                                        color = Color(0xFFFBBF24),
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(Color(0xFF261D45))
                                                        .border(1.dp, Color(0xFF7C3AED).copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                                ) {
                                                    Text(
                                                        text = "Main sleep",
                                                        color = Color(0xFFA78BFA),
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFF1E1A38))
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = record.dataSource,
                                                color = Color(0xFF94A3B8),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    val timeLabel = when {
                                        isNap -> "Nap at ${record.time}, ${formatVitalTimestamp(record.date)}"
                                        isSleep -> "Woke up at ${record.time}, ${formatVitalTimestamp(record.date)}"
                                        else -> formatVitalTimestamp(record.date, record.time)
                                    }
                                    Text(
                                        text = timeLabel,
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.sp
                                    )
                                    if (record.notes.isNotBlank()) {
                                        Text(
                                            text = record.notes,
                                            color = Color(0xFFCBD5E1),
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { onDeleteRecord(record.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete record",
                                        tint = Color(0xFFEF4444).copy(alpha = 0.8f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF261D45)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
