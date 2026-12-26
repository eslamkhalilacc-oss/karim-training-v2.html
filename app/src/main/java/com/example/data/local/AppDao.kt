package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM completed_exercises")
    fun observeCompletedExercises(): Flow<List<CompletedExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompletedExercise(entity: CompletedExerciseEntity)

    @Query("DELETE FROM completed_exercises WHERE id IN (:ids)")
    suspend fun deleteCompletedExercisesByIds(ids: List<String>)

    @Query("SELECT * FROM completed_sessions")
    fun observeCompletedSessions(): Flow<List<CompletedSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompletedSession(entity: CompletedSessionEntity)

    @Query("SELECT * FROM daily_nutrition")
    fun observeAllDailyNutrition(): Flow<List<DailyNutritionEntity>>

    @Query("SELECT * FROM daily_nutrition WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyNutritionOnce(dateKey: String): DailyNutritionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyNutrition(entity: DailyNutritionEntity)

    @Query("SELECT * FROM grocery_checks")
    fun observeGroceryChecks(): Flow<List<GroceryCheckEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGroceryCheck(entity: GroceryCheckEntity)

    @Query("SELECT * FROM exercise_logs")
    fun observeExerciseLogs(): Flow<List<ExerciseLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExerciseLog(entity: ExerciseLogEntity)

    @Query("SELECT * FROM body_weights ORDER BY dateKey DESC")
    fun observeBodyWeights(): Flow<List<BodyWeightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBodyWeight(entity: BodyWeightEntity)

    @Query("DELETE FROM body_weights WHERE dateKey = :dateKey")
    suspend fun deleteBodyWeight(dateKey: String)

    @Query("SELECT * FROM exercise_sets ORDER BY exerciseId, setNumber ASC")
    fun observeExerciseSets(): Flow<List<ExerciseSetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExerciseSets(entities: List<ExerciseSetEntity>)

    @Query("DELETE FROM exercise_sets WHERE exerciseId = :exerciseId")
    suspend fun deleteSetsForExercise(exerciseId: String)

    @Query("DELETE FROM exercise_sets WHERE exerciseId IN (:exerciseIds)")
    suspend fun deleteSetsForExercises(exerciseIds: List<String>)

    @Query("SELECT * FROM custom_exercises ORDER BY createdAt ASC")
    fun observeCustomExercises(): Flow<List<CustomExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomExercise(entity: CustomExerciseEntity)

    @Query("DELETE FROM custom_exercises WHERE id = :id")
    suspend fun deleteCustomExercise(id: String)

    @Query("SELECT * FROM app_meta")
    fun observeAppMeta(): Flow<List<AppMetaEntity>>

    @Query("SELECT value FROM app_meta WHERE `key` = :key LIMIT 1")
    suspend fun getMetaValue(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeta(entity: AppMetaEntity)
}
