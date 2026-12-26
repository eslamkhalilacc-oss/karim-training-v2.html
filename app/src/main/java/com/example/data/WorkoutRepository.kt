package com.example.data

import com.example.data.local.AppDao
import com.example.data.local.AppMetaEntity
import com.example.data.local.BodyWeightEntity
import com.example.data.local.CompletedExerciseEntity
import com.example.data.local.CompletedSessionEntity
import com.example.data.local.CustomExerciseEntity
import com.example.data.local.DailyNutritionEntity
import com.example.data.local.ExerciseLogEntity
import com.example.data.local.ExerciseSetEntity
import com.example.data.local.GroceryCheckEntity
import com.example.data.model.Exercise
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

data class DailyNutritionRecord(
    val waterCups: Int = 0,
    val completedMealIds: Set<String> = emptySet(),
)

data class ExerciseLogRecord(
    val weightKg: String,
    val repsDone: String,
    val updatedAt: Long,
)

data class BodyWeightRecord(
    val dateKey: String,
    val weightKg: Double,
    val recordedAt: Long,
)

data class ExerciseSetRecord(
    val id: String = UUID.randomUUID().toString(),
    val exerciseId: String,
    val setNumber: Int,
    val weightKg: String = "",
    val repsDone: String = "",
    val done: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

data class CustomExerciseRecord(
    val id: String,
    val dayId: String,
    val nameAr: String,
    val targetMuscle: String,
    val setsCount: Int,
    val repsLabel: String,
    val restSeconds: Int,
    val createdAt: Long,
) {
    fun toExercise(): Exercise = Exercise(
        id = id,
        nameAr = nameAr,
        nameEn = "Custom Exercise",
        animType = "custom",
        targetMuscle = targetMuscle.ifBlank { "تمرين مخصص" },
        secondaryMuscles = "حسب الأداء",
        sets = formatSetsArabic(setsCount),
        reps = repsLabel.ifBlank { "10 – 12 عدة" },
        restSeconds = restSeconds,
        restLabel = formatRestLabel(restSeconds),
        tempo = "2-1-2",
        rir = "RIR 1–2",
        cues = listOf("أدِّ التمرين بتحكم كامل وحافظ على ثبات الجذع طوال الحركة."),
        mistakes = listOf("تجنّب الاندفاع بالوزن أو تقصير مدى الحركة."),
        breathing = "زفير أثناء المجهود وشهيق أثناء العودة بتحكم.",
        alternative = "يمكنك تعديل عدد المجموعات أو حذف التمرين المضاف من صفحة التمرين.",
    )
}

fun formatSetsArabic(count: Int): String = when (count) {
    1 -> "مجموعة واحدة"
    2 -> "مجموعتان"
    in 3..10 -> "$count مجموعات"
    else -> "$count مجموعة"
}

fun formatRestLabel(seconds: Int): String =
    if (seconds >= 60 && seconds % 60 == 0) "${seconds / 60} د" else "${seconds} ث"

fun parseInitialSetCount(setsLabel: String): Int {
    val firstNum = Regex("\\d+").find(setsLabel)?.value?.toIntOrNull()
    return (firstNum ?: 3).coerceIn(1, 10)
}

class WorkoutRepository(private val dao: AppDao) {

    val completedExercises: Flow<Set<String>> = dao.observeCompletedExercises()
        .map { list -> list.filter { it.done }.map { it.id }.toSet() }

    val completedSessions: Flow<Set<String>> = dao.observeCompletedSessions()
        .map { list -> list.filter { it.done }.map { it.sessionKey }.toSet() }

    val dailyNutrition: Flow<Map<String, DailyNutritionRecord>> = dao.observeAllDailyNutrition()
        .map { list ->
            list.associate { entity ->
                val meals = if (entity.completedMealIdsCsv.isBlank()) {
                    emptySet()
                } else {
                    entity.completedMealIdsCsv.split(",").filter { it.isNotBlank() }.toSet()
                }
                entity.dateKey to DailyNutritionRecord(
                    waterCups = entity.waterCups.coerceIn(0, 16),
                    completedMealIds = meals,
                )
            }
        }

    val groceryChecks: Flow<Set<String>> = dao.observeGroceryChecks()
        .map { list -> list.filter { it.done }.map { it.itemId }.toSet() }

    val exerciseLogs: Flow<Map<String, ExerciseLogRecord>> = dao.observeExerciseLogs()
        .map { list ->
            list.associate { it.exerciseId to ExerciseLogRecord(it.weightKg, it.repsDone, it.updatedAt) }
        }

    val bodyWeights: Flow<List<BodyWeightRecord>> = dao.observeBodyWeights()
        .map { list -> list.map { BodyWeightRecord(it.dateKey, it.weightKg, it.recordedAt) } }

    val exerciseSets: Flow<Map<String, List<ExerciseSetRecord>>> = dao.observeExerciseSets()
        .map { list ->
            list.map {
                ExerciseSetRecord(
                    id = it.id,
                    exerciseId = it.exerciseId,
                    setNumber = it.setNumber,
                    weightKg = it.weightKg,
                    repsDone = it.repsDone,
                    done = it.done,
                    updatedAt = it.updatedAt,
                )
            }.groupBy { it.exerciseId }
        }

    val customExercises: Flow<List<CustomExerciseRecord>> = dao.observeCustomExercises()
        .map { list ->
            list.map {
                CustomExerciseRecord(
                    id = it.id,
                    dayId = it.dayId,
                    nameAr = it.nameAr,
                    targetMuscle = it.targetMuscle,
                    setsCount = it.setsCount,
                    repsLabel = it.repsLabel,
                    restSeconds = it.restSeconds,
                    createdAt = it.createdAt,
                )
            }
        }

    val appMeta: Flow<Map<String, String>> = dao.observeAppMeta()
        .map { list -> list.associate { it.key to it.value } }

    suspend fun toggleExercise(id: String, currentDone: Boolean) {
        dao.upsertCompletedExercise(CompletedExerciseEntity(id = id, done = !currentDone))
    }

    suspend fun resetExercises(ids: List<String>) {
        if (ids.isNotEmpty()) {
            dao.deleteCompletedExercisesByIds(ids)
        }
    }

    suspend fun toggleSession(sessionKey: String, currentDone: Boolean) {
        dao.upsertCompletedSession(CompletedSessionEntity(sessionKey = sessionKey, done = !currentDone))
    }

    suspend fun toggleMeal(dateKey: String, mealId: String) {
        val current = dao.getDailyNutritionOnce(dateKey)
        val meals = current?.completedMealIdsCsv
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?.toMutableSet() ?: mutableSetOf()
        if (!meals.add(mealId)) {
            meals.remove(mealId)
        }
        dao.upsertDailyNutrition(
            DailyNutritionEntity(
                dateKey = dateKey,
                waterCups = current?.waterCups ?: 0,
                completedMealIdsCsv = meals.joinToString(","),
            )
        )
    }

    suspend fun setWater(dateKey: String, targetCup: Int) {
        val current = dao.getDailyNutritionOnce(dateKey)
        val currentWater = current?.waterCups ?: 0
        val updatedWater = if (currentWater == targetCup) targetCup - 1 else targetCup
        dao.upsertDailyNutrition(
            DailyNutritionEntity(
                dateKey = dateKey,
                waterCups = updatedWater.coerceIn(0, 16),
                completedMealIdsCsv = current?.completedMealIdsCsv.orEmpty(),
            )
        )
    }

    suspend fun toggleGrocery(itemId: String, currentDone: Boolean) {
        dao.upsertGroceryCheck(GroceryCheckEntity(itemId = itemId, done = !currentDone))
    }

    suspend fun saveExerciseLog(exerciseId: String, weightKg: String, repsDone: String) {
        dao.upsertExerciseLog(
            ExerciseLogEntity(
                exerciseId = exerciseId,
                weightKg = weightKg.trim(),
                repsDone = repsDone.trim(),
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun saveBodyWeight(dateKey: String, weightKg: Double) {
        dao.upsertBodyWeight(
            BodyWeightEntity(
                dateKey = dateKey,
                weightKg = weightKg,
                recordedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun deleteBodyWeight(dateKey: String) {
        dao.deleteBodyWeight(dateKey)
    }

    suspend fun saveExerciseSets(exerciseId: String, sets: List<ExerciseSetRecord>) {
        val now = System.currentTimeMillis()
        dao.deleteSetsForExercise(exerciseId)
        val entities = sets.mapIndexed { index, set ->
            ExerciseSetEntity(
                id = set.id.ifBlank { UUID.randomUUID().toString() },
                exerciseId = exerciseId,
                setNumber = index + 1,
                weightKg = set.weightKg.trim(),
                repsDone = set.repsDone.trim(),
                done = set.done,
                updatedAt = now,
            )
        }
        if (entities.isNotEmpty()) {
            dao.upsertExerciseSets(entities)
            // Keep top-level summary log synced with last non-empty set
            val summarySet = entities.lastOrNull { it.weightKg.isNotBlank() || it.repsDone.isNotBlank() }
            if (summarySet != null) {
                dao.upsertExerciseLog(
                    ExerciseLogEntity(
                        exerciseId = exerciseId,
                        weightKg = summarySet.weightKg,
                        repsDone = summarySet.repsDone,
                        updatedAt = now,
                    )
                )
            }
        }
    }

    suspend fun resetSetsDone(exerciseIds: List<String>) {
        if (exerciseIds.isNotEmpty()) {
            dao.deleteSetsForExercises(exerciseIds)
        }
    }

    suspend fun addCustomExercise(
        dayId: String,
        nameAr: String,
        targetMuscle: String,
        setsCount: Int,
        repsLabel: String,
        restSeconds: Int,
    ) {
        val id = "custom_${UUID.randomUUID()}"
        dao.upsertCustomExercise(
            CustomExerciseEntity(
                id = id,
                dayId = dayId,
                nameAr = nameAr.trim(),
                targetMuscle = targetMuscle.trim().ifBlank { "تمرين مخصص" },
                setsCount = setsCount.coerceIn(1, 10),
                repsLabel = repsLabel.trim().ifBlank { "10 – 12 عدة" },
                restSeconds = restSeconds.coerceIn(15, 600),
                createdAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun deleteCustomExercise(exerciseId: String) {
        dao.deleteCustomExercise(exerciseId)
        dao.deleteSetsForExercise(exerciseId)
        dao.deleteCompletedExercisesByIds(listOf(exerciseId))
    }

    suspend fun ensureStartDate(todayKey: String) {
        if (dao.getMetaValue(META_START_DATE).isNullOrBlank()) {
            dao.upsertMeta(AppMetaEntity(META_START_DATE, todayKey))
        }
    }

    suspend fun setMeta(key: String, value: String) {
        dao.upsertMeta(AppMetaEntity(key, value))
    }

    companion object {
        const val META_START_DATE = "start_date"
        const val META_LAST_DAY_ID = "last_day_id"
        const val META_LAST_MONTH = "last_month"
    }
}
