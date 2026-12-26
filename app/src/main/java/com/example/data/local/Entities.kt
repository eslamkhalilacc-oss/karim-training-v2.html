package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completed_exercises")
data class CompletedExerciseEntity(
    @PrimaryKey val id: String,
    val done: Boolean,
)

@Entity(tableName = "completed_sessions")
data class CompletedSessionEntity(
    @PrimaryKey val sessionKey: String,
    val done: Boolean,
)

@Entity(tableName = "daily_nutrition")
data class DailyNutritionEntity(
    @PrimaryKey val dateKey: String,
    val waterCups: Int = 0,
    val completedMealIdsCsv: String = "",
)

@Entity(tableName = "grocery_checks")
data class GroceryCheckEntity(
    @PrimaryKey val itemId: String,
    val done: Boolean,
)

@Entity(tableName = "exercise_logs")
data class ExerciseLogEntity(
    @PrimaryKey val exerciseId: String,
    val weightKg: String,
    val repsDone: String,
    val updatedAt: Long,
)

@Entity(tableName = "body_weights")
data class BodyWeightEntity(
    @PrimaryKey val dateKey: String,
    val weightKg: Double,
    val recordedAt: Long,
)

@Entity(tableName = "exercise_sets")
data class ExerciseSetEntity(
    @PrimaryKey val id: String,
    val exerciseId: String,
    val setNumber: Int,
    val weightKg: String,
    val repsDone: String,
    val done: Boolean,
    val updatedAt: Long,
)

@Entity(tableName = "custom_exercises")
data class CustomExerciseEntity(
    @PrimaryKey val id: String,
    val dayId: String,
    val nameAr: String,
    val targetMuscle: String,
    val setsCount: Int,
    val repsLabel: String,
    val restSeconds: Int,
    val createdAt: Long,
)

@Entity(tableName = "app_meta")
data class AppMetaEntity(
    @PrimaryKey val key: String,
    val value: String,
)
