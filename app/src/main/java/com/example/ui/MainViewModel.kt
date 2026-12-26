package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BodyWeightRecord
import com.example.data.CustomExerciseRecord
import com.example.data.DailyNutritionRecord
import com.example.data.ExerciseLogRecord
import com.example.data.ExerciseSetRecord
import com.example.data.ProgramData
import com.example.data.WorkoutRepository
import com.example.data.model.MonthPhase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class AppTab {
    OVERVIEW,
    ROADMAP,
    WORKOUT,
    NUTRITION,
    RULES,
}

data class TimerState(
    val label: String,
    val remainingSeconds: Int,
)

data class MainUiState(
    val activeTab: AppTab = AppTab.OVERVIEW,
    val selectedDayId: String = "upper-a",
    val selectedMonth: Int = 1,
    val todayKey: String = DateUtils.todayKey(),
    val selectedNutDate: String = DateUtils.todayKey(),
    val startDateKey: String = DateUtils.todayKey(),
    val completedExercises: Set<String> = emptySet(),
    val completedSessions: Set<String> = emptySet(),
    val dailyNutrition: Map<String, DailyNutritionRecord> = emptyMap(),
    val groceryChecks: Set<String> = emptySet(),
    val exerciseLogs: Map<String, ExerciseLogRecord> = emptyMap(),
    val bodyWeights: List<BodyWeightRecord> = emptyList(),
    val exerciseSets: Map<String, List<ExerciseSetRecord>> = emptyMap(),
    val customExercises: List<CustomExerciseRecord> = emptyList(),
    val diagramModeKeys: Set<String> = emptySet(),
    val selectedExerciseId: String? = null,
    val timer: TimerState? = null,
) {
    val totalSessionsDone: Int get() = completedSessions.size
    val currentNutrition: DailyNutritionRecord
        get() = dailyNutrition[selectedNutDate] ?: DailyNutritionRecord()
    val todayWaterCups: Int
        get() = (dailyNutrition[todayKey]?.waterCups ?: 0)
    val selectedDayNumber: Int
        get() = (DateUtils.dayDiff(startDateKey, selectedNutDate) + 1).coerceAtLeast(1)
    val activePhase: MonthPhase
        get() = ProgramData.months.firstOrNull { it.month == selectedMonth } ?: ProgramData.months.first()
    val latestBodyWeight: BodyWeightRecord?
        get() = bodyWeights.firstOrNull()
}

object DateUtils {
    private val keyFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayKey(): String = keyFormat.format(Calendar.getInstance().time)

    fun addDays(dateKey: String, delta: Int): String {
        val cal = parseCalendar(dateKey)
        cal.add(Calendar.DAY_OF_YEAR, delta)
        return keyFormat.format(cal.time)
    }

    fun dayDiff(fromKey: String, toKey: String): Int {
        val a = parseCalendar(fromKey).apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val b = parseCalendar(toKey).apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        return Math.round((b.timeInMillis - a.timeInMillis) / 86_400_000.0).toInt()
    }

    fun formatArabicDate(dateKey: String): String {
        return try {
            val cal = parseCalendar(dateKey)
            SimpleDateFormat("EEE d MMM", Locale.forLanguageTag("ar-EG")).format(cal.time)
        } catch (_: Exception) {
            dateKey
        }
    }

    private fun parseCalendar(dateKey: String): Calendar {
        val parts = dateKey.split("-").mapNotNull { it.toIntOrNull() }
        return Calendar.getInstance().apply {
            if (parts.size == 3) {
                set(parts[0], parts[1] - 1, parts[2], 12, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
    }
}

class MainViewModel(private val repository: WorkoutRepository) : ViewModel() {

    private val localNav = MutableStateFlow(LocalNavState())
    private val timerState = MutableStateFlow<TimerState?>(null)
    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureStartDate(DateUtils.todayKey())
        }
    }

    private val persistedState = combine(
        repository.completedExercises,
        repository.completedSessions,
        repository.dailyNutrition,
        repository.groceryChecks,
        repository.exerciseLogs,
    ) { doneEx, doneSess, dailyNut, groceries, logs ->
        PersistedBundle(doneEx, doneSess, dailyNut, groceries, logs)
    }

    private val extrasState = combine(
        repository.bodyWeights,
        repository.exerciseSets,
        repository.customExercises,
    ) { weights, sets, customEx ->
        ExtrasBundle(weights, sets, customEx)
    }

    val uiState: StateFlow<MainUiState> = combine(
        localNav,
        persistedState,
        extrasState,
        repository.appMeta,
        timerState,
    ) { nav, persisted, extras, meta, timer ->
        val today = DateUtils.todayKey()
        val startDate = meta[WorkoutRepository.META_START_DATE] ?: today
        MainUiState(
            activeTab = nav.activeTab,
            selectedDayId = nav.selectedDayId,
            selectedMonth = nav.selectedMonth,
            todayKey = today,
            selectedNutDate = nav.selectedNutDate,
            startDateKey = startDate,
            completedExercises = persisted.doneEx,
            completedSessions = persisted.doneSess,
            dailyNutrition = persisted.dailyNut,
            groceryChecks = persisted.groceries,
            exerciseLogs = persisted.logs,
            bodyWeights = extras.weights,
            exerciseSets = extras.sets,
            customExercises = extras.customEx,
            diagramModeKeys = nav.diagramModeKeys,
            selectedExerciseId = nav.selectedExerciseId,
            timer = timer,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    fun selectTab(tab: AppTab) {
        localNav.value = localNav.value.copy(activeTab = tab)
    }

    fun selectDay(dayId: String, navigateToWorkout: Boolean = true) {
        localNav.value = localNav.value.copy(
            selectedDayId = dayId,
            activeTab = if (navigateToWorkout) AppTab.WORKOUT else localNav.value.activeTab,
        )
    }

    fun selectMonth(month: Int, navigateToRoadmap: Boolean = false) {
        localNav.value = localNav.value.copy(
            selectedMonth = month,
            activeTab = if (navigateToRoadmap) AppTab.ROADMAP else localNav.value.activeTab,
        )
    }

    fun selectNutDate(dateKey: String) {
        val today = DateUtils.todayKey()
        if (dateKey <= today) {
            localNav.value = localNav.value.copy(selectedNutDate = dateKey)
        }
    }

    fun toggleDiagramMode(mediaKey: String) {
        val current = localNav.value.diagramModeKeys
        val updated = if (mediaKey in current) current - mediaKey else current + mediaKey
        localNav.value = localNav.value.copy(diagramModeKeys = updated)
    }

    fun openExerciseDetail(exerciseId: String) {
        localNav.value = localNav.value.copy(selectedExerciseId = exerciseId)
    }

    fun closeExerciseDetail() {
        localNav.value = localNav.value.copy(selectedExerciseId = null)
    }

    fun toggleExercise(id: String) {
        val doneNow = id in uiState.value.completedExercises
        viewModelScope.launch { repository.toggleExercise(id, doneNow) }
    }

    fun toggleSession(sessionKey: String) {
        val doneNow = sessionKey in uiState.value.completedSessions
        viewModelScope.launch { repository.toggleSession(sessionKey, doneNow) }
    }

    fun toggleMeal(mealId: String) {
        val dateKey = uiState.value.selectedNutDate
        viewModelScope.launch { repository.toggleMeal(dateKey, mealId) }
    }

    fun setWaterCup(cupNumber: Int) {
        val dateKey = uiState.value.selectedNutDate
        viewModelScope.launch { repository.setWater(dateKey, cupNumber) }
    }

    fun toggleGrocery(itemId: String) {
        val doneNow = itemId in uiState.value.groceryChecks
        viewModelScope.launch { repository.toggleGrocery(itemId, doneNow) }
    }

    fun resetDayExercises(dayId: String) {
        val day = ProgramData.days.firstOrNull { it.id == dayId } ?: return
        val customIds = uiState.value.customExercises.filter { it.dayId == dayId }.map { it.id }
        val allIds = day.exercises.map { it.id } + customIds
        viewModelScope.launch { repository.resetExercises(allIds) }
    }

    fun saveExerciseSets(exerciseId: String, sets: List<ExerciseSetRecord>) {
        viewModelScope.launch { repository.saveExerciseSets(exerciseId, sets) }
    }

    fun addCustomExercise(
        dayId: String,
        nameAr: String,
        targetMuscle: String,
        setsCount: Int,
        repsLabel: String,
        restSeconds: Int,
    ) {
        viewModelScope.launch {
            repository.addCustomExercise(dayId, nameAr, targetMuscle, setsCount, repsLabel, restSeconds)
        }
    }

    fun deleteCustomExercise(exerciseId: String) {
        viewModelScope.launch { repository.deleteCustomExercise(exerciseId) }
    }

    fun saveExerciseLog(exerciseId: String, weightKg: String, repsDone: String) {
        viewModelScope.launch { repository.saveExerciseLog(exerciseId, weightKg, repsDone) }
    }

    fun saveBodyWeight(weightText: String): Boolean {
        val normalized = weightText.trim().replace(',', '.')
        val value = normalized.toDoubleOrNull() ?: return false
        if (value !in 30.0..250.0) return false
        val dateKey = DateUtils.todayKey()
        viewModelScope.launch { repository.saveBodyWeight(dateKey, value) }
        return true
    }

    fun deleteBodyWeight(dateKey: String) {
        viewModelScope.launch { repository.deleteBodyWeight(dateKey) }
    }

    fun startTimer(label: String, seconds: Int) {
        timerJob?.cancel()
        timerState.value = TimerState(label = label, remainingSeconds = seconds.coerceAtLeast(1))
        timerJob = viewModelScope.launch {
            while ((timerState.value?.remainingSeconds ?: 0) > 0) {
                delay(1_000L)
                val current = timerState.value ?: break
                timerState.value = current.copy(remainingSeconds = (current.remainingSeconds - 1).coerceAtLeast(0))
            }
        }
    }

    fun addTimerSeconds(delta: Int) {
        val current = timerState.value ?: return
        val wasZero = current.remainingSeconds == 0
        timerState.value = current.copy(remainingSeconds = current.remainingSeconds + delta)
        if (wasZero) {
            startTimer(current.label, current.remainingSeconds + delta)
        }
    }

    fun closeTimer() {
        timerJob?.cancel()
        timerJob = null
        timerState.value = null
    }

    fun buildDailyWhatsAppReport(): String {
        val state = uiState.value
        val rec = state.currentNutrition
        val phase = state.activePhase
        val eatenMeals = ProgramData.meals.filter { it.id in rec.completedMealIds }
        val totalKcal = eatenMeals.sumOf { it.totalKcal }
        val waterLiters = String.format(Locale.US, "%.2f", rec.waterCups * 0.25)
        val dateLabel = DateUtils.formatArabicDate(state.selectedNutDate)
        val latestWeight = state.latestBodyWeight
        return buildString {
            appendLine("تقرير متابعة: ${ProgramData.profile.name}")
            appendLine("اليوم ${state.selectedDayNumber} ($dateLabel) · الشهر ${phase.month}")
            appendLine("الوجبات: ${eatenMeals.size}/${ProgramData.meals.size}")
            appendLine("السعرات: $totalKcal / ${phase.calories} سعرة")
            appendLine("المياه: $waterLiters / 4.00 لتر")
            if (latestWeight != null) {
                val wStr = String.format(Locale.US, "%.1f", latestWeight.weightKg)
                val diff = latestWeight.weightKg - ProgramData.profile.startWeightKg
                val diffStr = String.format(Locale.US, "%+.1f", diff)
                appendLine("آخر وزن مسجّل: $wStr كجم ($diffStr عن البداية)")
            }
            append("الحصص المكتملة: ${state.totalSessionsDone}/48")
        }
    }

    fun getHistoryDateKeys(): List<String> {
        val state = uiState.value
        val all = mutableSetOf(state.todayKey, state.selectedNutDate)
        all.addAll(state.dailyNutrition.keys)
        return all.filter { it <= state.todayKey }.sorted().takeLast(10)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    private data class LocalNavState(
        val activeTab: AppTab = AppTab.OVERVIEW,
        val selectedDayId: String = "upper-a",
        val selectedMonth: Int = 1,
        val selectedNutDate: String = DateUtils.todayKey(),
        val diagramModeKeys: Set<String> = emptySet(),
        val selectedExerciseId: String? = null,
    )

    private data class PersistedBundle(
        val doneEx: Set<String>,
        val doneSess: Set<String>,
        val dailyNut: Map<String, DailyNutritionRecord>,
        val groceries: Set<String>,
        val logs: Map<String, ExerciseLogRecord>,
    )

    private data class ExtrasBundle(
        val weights: List<BodyWeightRecord>,
        val sets: Map<String, List<ExerciseSetRecord>>,
        val customEx: List<CustomExerciseRecord>,
    )

    class Factory(private val repository: WorkoutRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
