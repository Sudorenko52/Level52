package com.example.models

enum class PlannerItemStatus {
    PLANNED,
    CURRENT,
    COMPLETED,
    MISSED,
    SKIPPED
}

data class PlannerItem(
    val id: String,
    val title: String,
    val date: String,            // ISO format "YYYY-MM-DD" e.g. "2026-09-09"
    val startTime: String,       // "14:00" (HH:mm)
    val endTime: String,         // "15:00" (HH:mm)
    val category: String = "General", // "Study", "Gym", "Work", "Health", "Routine", "General"
    val colorHex: Long = 0xFF8D6EFD,
    val iconName: String = "General",
    val description: String = "",
    val status: PlannerItemStatus = PlannerItemStatus.PLANNED,
    val taskId: String? = null,
    val habitId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
