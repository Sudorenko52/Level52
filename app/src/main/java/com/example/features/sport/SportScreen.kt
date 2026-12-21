package com.example.features.sport

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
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
import com.example.ui.components.SportModuleIcon
import kotlinx.coroutines.launch

data class WorkoutExercise(
    val id: String,
    val name: String,
    val sets: String,
    val repsOrDuration: String,
    val weightKg: String,
    val isCompleted: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SportScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val sportContext = androidx.compose.ui.platform.LocalContext.current
    val db = remember(sportContext) { com.example.database.AppDatabase.getDatabase(sportContext) }
    val challengeRepo = remember(db) { com.example.database.ChallengeRepository(db) }
    val coroutineScope = rememberCoroutineScope()
    val allWorkouts by challengeRepo.getAllSportWorkoutsFlow().collectAsState(initial = emptyList())
    val completedWorkouts = remember(allWorkouts) {
        allWorkouts.filter { it.status.equals("COMPLETED", ignoreCase = true) }
    }
    val todayIso = com.example.utils.rememberCurrentLocalDateIso()
    val weekStartIso = remember(todayIso) {
        val (startMs, _) = com.example.features.wealth.WeekUtils.getWeekBounds(
            com.example.utils.PlannerDateHelper.parseIsoToCalendar(todayIso)?.timeInMillis ?: System.currentTimeMillis()
        )
        com.example.utils.PlannerDateHelper.formatEpochToIso(startMs)
    }
    val weekEndIso = remember(weekStartIso) { com.example.utils.PlannerDateHelper.addDays(weekStartIso, 6) }
    val weeklyWorkoutsDone = remember(completedWorkouts, weekStartIso, weekEndIso) {
        completedWorkouts.count { it.dateIso in weekStartIso..weekEndIso }
    }
    val weeklyWorkoutsTarget = 5
    val workoutStreakDays = remember(completedWorkouts, todayIso) {
        val dates = completedWorkouts.map { it.dateIso }.toSet()
        var streak = 0
        var cursor = if (dates.contains(todayIso)) todayIso else com.example.utils.PlannerDateHelper.addDays(todayIso, -1)
        while (dates.contains(cursor)) {
            streak++
            cursor = com.example.utils.PlannerDateHelper.addDays(cursor, -1)
        }
        streak
    }

    var exercises by remember {
        mutableStateOf(
            listOf(
                WorkoutExercise("1", "Barbell Bench Press", "4 sets", "8-10 reps", "85 kg", true),
                WorkoutExercise("2", "Incline Dumbbell Press", "3 sets", "10-12 reps", "28 kg", true),
                WorkoutExercise("3", "Weighted Dips", "3 sets", "12 reps", "+15 kg", false),
                WorkoutExercise("4", "Cable Flyes & Triceps Pushdown", "4 sets", "15 reps", "35 kg", false)
            )
        )
    }

    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var newExName by remember { mutableStateOf("") }
    var newExSets by remember { mutableStateOf("") }
    var newExReps by remember { mutableStateOf("") }
    var newExWeight by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF090A0F),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SportModuleIcon(size = 28.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = s.moduleSport,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("sport_back_button")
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

            // Strength & Hunter Workout Status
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
                                    text = "Weekly Workout Progress",
                                    color = Color(0xFF9CA3AF),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$weeklyWorkoutsDone",
                                        color = Color.White,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = " / $weeklyWorkoutsTarget sessions (${completedWorkouts.size} total)",
                                        color = Color(0xFF8E95A5),
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                                    )
                                }
                            }

                            // Strength XP buff badge
                            Surface(
                                color = Color(0xFF14273E),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "💪 +50 STR XP",
                                    color = Color(0xFF7DD3FC),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        LinearProgressIndicator(
                            progress = { (weeklyWorkoutsDone.toFloat() / weeklyWorkoutsTarget.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = Color(0xFF38BDF8),
                            trackColor = Color(0xFF1E2034)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("🔥 Workout Streak: $workoutStreakDays days", color = Color(0xFFFBBF24), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("⚡ Total Logged: ${completedWorkouts.size}", color = Color(0xFFA78BFA), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        var workoutLoggedMessage by remember { mutableStateOf<String?>(null) }
                        Button(
                            onClick = {
                                val workoutId = "sport_${System.currentTimeMillis()}"
                                coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                    challengeRepo.insertSportWorkout(
                                        com.example.models.SportWorkout(
                                            id = workoutId,
                                            title = "Upper Body Hypertrophy",
                                            durationMinutes = 45,
                                            dateIso = todayIso,
                                            status = "COMPLETED"
                                        )
                                    )
                                    com.example.services.challenges.ChallengeEventBus.emitWorkoutCompleted(
                                        workoutId = workoutId,
                                        title = "Upper Body Hypertrophy",
                                        minutes = 45
                                    )
                                }
                                try {
                                    com.example.services.SkillManager.getInstance(sportContext).trainSkill(
                                        skillId = "workouts",
                                        minutes = 45,
                                        xpEarned = 50,
                                        notes = "Sport Workout Completed",
                                        recordId = workoutId
                                    )
                                } catch (_: Exception) {}
                                workoutLoggedMessage = "Workout logged • Challenge progress updated!"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sport_complete_workout_button")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Complete Workout (+50 STR XP)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        if (workoutLoggedMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = workoutLoggedMessage!!,
                                color = Color(0xFF34D399),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (completedWorkouts.isNotEmpty()) {
                item {
                    Text(
                        text = "Logged Workouts (${completedWorkouts.size})",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(completedWorkouts.take(10), key = { it.id }) { workout ->
                    Surface(
                        color = Color(0xFF131524),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFF262840)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = workout.title,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${workout.dateIso} • ${workout.durationMinutes} min",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 12.sp
                                )
                            }
                            TextButton(
                                onClick = {
                                    coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                        challengeRepo.cancelOrDeleteSportWorkout(workout.id, deletePermanently = true)
                                        challengeRepo.deleteEventsByReference(workout.id, com.example.models.ChallengeSourceModule.SPORT)
                                        com.example.services.challenges.ChallengeEventBus.emitSportUpdated(workout.id, "Workout removed")
                                    }
                                },
                                modifier = Modifier.testTag("sport_delete_workout_${workout.id}")
                            ) {
                                Text("Delete", color = Color(0xFFFCA5A5), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Routine Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Today's Routine: Upper Body Hypertrophy",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { showAddExerciseDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("add_exercise_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Ex", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Exercise items
            items(exercises, key = { it.id }) { ex ->
                Surface(
                    onClick = {
                        exercises = exercises.map {
                            if (it.id == ex.id) it.copy(isCompleted = !it.isCompleted) else it
                        }
                    },
                    color = if (ex.isCompleted) Color(0xFF151D2A) else Color(0xFF131524),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        if (ex.isCompleted) Color(0xFF0284C7).copy(alpha = 0.5f) else Color(0xFF262840)
                    ),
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
                                color = if (ex.isCompleted) Color(0xFF0369A1) else Color(0xFF1E2034),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (ex.isCompleted) Icons.Default.CheckCircle else Icons.Default.FitnessCenter,
                                        contentDescription = null,
                                        tint = if (ex.isCompleted) Color.White else Color(0xFF38BDF8),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = ex.name,
                                    color = if (ex.isCompleted) Color(0xFF94A3B8) else Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${ex.sets} × ${ex.repsOrDuration} • ${ex.weightKg}",
                                    color = Color(0xFF8E95A5),
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Text(
                            text = if (ex.isCompleted) "DONE" else "START",
                            color = if (ex.isCompleted) Color(0xFF38BDF8) else Color(0xFF64748B),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(90.dp)) }
        }
    }

    if (showAddExerciseDialog) {
        AlertDialog(
            onDismissRequest = { showAddExerciseDialog = false },
            containerColor = Color(0xFF131524),
            shape = RoundedCornerShape(20.dp),
            title = {
                Text("Add Exercise", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newExName,
                        onValueChange = { newExName = it },
                        label = { Text("Exercise name") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = Color(0xFF2B2E48)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newExSets,
                        onValueChange = { newExSets = it },
                        label = { Text("Sets (e.g. 3 sets)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = Color(0xFF2B2E48)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newExReps,
                        onValueChange = { newExReps = it },
                        label = { Text("Reps (e.g. 10 reps)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = Color(0xFF2B2E48)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newExWeight,
                        onValueChange = { newExWeight = it },
                        label = { Text("Weight (e.g. 50 kg)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = Color(0xFF2B2E48)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newExName.isNotBlank()) {
                            exercises = exercises + WorkoutExercise(
                                id = System.currentTimeMillis().toString(),
                                name = newExName,
                                sets = if (newExSets.isNotBlank()) newExSets else "3 sets",
                                repsOrDuration = if (newExReps.isNotBlank()) newExReps else "10 reps",
                                weightKg = if (newExWeight.isNotBlank()) newExWeight else "Bodyweight",
                                isCompleted = false
                            )
                            newExName = ""
                            newExSets = ""
                            newExReps = ""
                            newExWeight = ""
                            showAddExerciseDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                ) {
                    Text("Add", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddExerciseDialog = false }) {
                    Text("Cancel", color = Color(0xFF9CA3AF))
                }
            }
        )
    }
}
