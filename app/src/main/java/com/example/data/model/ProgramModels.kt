package com.example.data.model

import androidx.annotation.DrawableRes

data class ClientProfile(
    val name: String,
    val age: Int,
    val heightCm: Int,
    val startWeightKg: Int,
    val targetWeight12wKg: Double,
    val targetWeight12wMaxKg: Double,
    val targetWeightLongKg: Int,
    val bmi: Double,
    val trainingDaysPerWeek: Int,
    val splitName: String,
    val goalTitle: String,
    val weeklyGainTarget: String,
    val bmr: Int,
    val tdee: Int,
    val dailyCalories: Int,
    val dailyProtein: Int,
    val dailyCarbs: Int,
    val dailyFats: Int,
    val waterLiters: Int,
    val sleepHours: String,
)

data class ScheduleDay(
    val day: String,
    val isWorkout: Boolean,
    val label: String,
    val sub: String,
    val targetDayId: String,
)

data class WarmupExercise(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val animType: String,
    val duration: String,
    val goal: String,
    val cue: String,
)

data class Exercise(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val animType: String,
    val targetMuscle: String,
    val secondaryMuscles: String,
    val sets: String,
    val reps: String,
    val restSeconds: Int,
    val restLabel: String,
    val tempo: String,
    val rir: String,
    val cues: List<String>,
    val mistakes: List<String>,
    val breathing: String,
    val alternative: String,
)

data class WorkoutDay(
    val id: String,
    val dayNumber: Int,
    val shortTitle: String,
    val title: String,
    val focus: String,
    val duration: String,
    val scheduleDay: String,
    val exercises: List<Exercise>,
)

data class MealItem(
    val name: String,
    val amount: String,
    val kcal: Int,
    val protein: Double,
    val carbs: Double,
    val fats: Double,
)

data class Meal(
    val id: String,
    val order: Int,
    val title: String,
    val timing: String,
    val totalKcal: Int,
    val protein: Int,
    val carbs: Int,
    val fats: Int,
    val items: List<MealItem>,
    val prepTip: String,
    val quickSwap: String,
)

data class SwapOption(
    val name: String,
    val portion: String,
)

data class SwapCategory(
    val id: String,
    val title: String,
    val note: String,
    val options: List<SwapOption>,
)

data class GroceryItem(
    val id: String,
    val label: String,
    val qty: String,
)

data class GroceryCategory(
    val id: String,
    val title: String,
    val items: List<GroceryItem>,
)

data class Supplement(
    val name: String,
    val dose: String,
    val priority: String,
    val note: String,
)

data class RuleItem(
    val title: String,
    val body: String,
)

data class MonthPhase(
    val month: Int,
    val title: String,
    val weeksLabel: String,
    val weekNumbers: List<Int>,
    val targetWeightRange: String,
    val calories: Int,
    val macrosText: String,
    val nutritionAdjustment: String,
    val trainingIntensity: String,
    val focus: String,
    val milestones: List<String>,
    val weekNotes: Map<Int, String>,
)

data class SlotItem(
    val key: String,
    val label: String,
)

data class PhotoArrow(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
)

data class PhotoAnimMeta(
    @DrawableRes val resId: Int,
    val focusX: Float,
    val focusY: Float,
    val dx: Float,
    val dy: Float,
    val muscleX: Float,
    val muscleY: Float,
    val arrows: List<PhotoArrow>,
)
