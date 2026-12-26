package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CompletedExerciseEntity::class,
        CompletedSessionEntity::class,
        DailyNutritionEntity::class,
        GroceryCheckEntity::class,
        ExerciseLogEntity::class,
        BodyWeightEntity::class,
        ExerciseSetEntity::class,
        CustomExerciseEntity::class,
        AppMetaEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `exercise_sets` (" +
                        "`id` TEXT NOT NULL, " +
                        "`exerciseId` TEXT NOT NULL, " +
                        "`setNumber` INTEGER NOT NULL, " +
                        "`weightKg` TEXT NOT NULL, " +
                        "`repsDone` TEXT NOT NULL, " +
                        "`done` INTEGER NOT NULL, " +
                        "`updatedAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `custom_exercises` (" +
                        "`id` TEXT NOT NULL, " +
                        "`dayId` TEXT NOT NULL, " +
                        "`nameAr` TEXT NOT NULL, " +
                        "`targetMuscle` TEXT NOT NULL, " +
                        "`setsCount` INTEGER NOT NULL, " +
                        "`repsLabel` TEXT NOT NULL, " +
                        "`restSeconds` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))",
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "karim_training_db",
                )
                    .addMigrations(MIGRATION_2_3)
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
