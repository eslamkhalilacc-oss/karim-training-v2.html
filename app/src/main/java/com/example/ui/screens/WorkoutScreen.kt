package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExerciseLogRecord
import com.example.data.ExerciseSetRecord
import com.example.data.ProgramData
import com.example.data.model.Exercise
import com.example.data.model.WarmupExercise
import com.example.ui.MainUiState
import com.example.ui.components.AddExerciseDialog
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.CheckCircleButton
import com.example.ui.components.EditorialCard
import com.example.ui.components.ExerciseMediaBox
import com.example.ui.components.ExerciseSetLogger
import com.example.ui.components.KickerBadge
import com.example.ui.components.SpecTripleRow
import java.util.Locale

@Composable
fun WorkoutScreen(
    uiState: MainUiState,
    onSelectDay: (String) -> Unit,
    onToggleExercise: (String) -> Unit,
    onResetDay: (String) -> Unit,
    onSaveExerciseSets: (String, List<ExerciseSetRecord>) -> Unit,
    onAddCustomExercise: (String, String, String, Int, String, Int) -> Unit,
    onDeleteCustomExercise: (String) -> Unit,
    onToggleMediaMode: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onStartTimer: (String, Int) -> Unit,
    onShowMessage: (String) -> Unit,
    bottomPadding: PaddingValues,
) {
    val isWarmup = uiState.selectedDayId == "warmup"
    val currentDay = ProgramData.days.firstOrNull { it.id == uiState.selectedDayId }
        ?: ProgramData.days.first()
    val customForDay = uiState.customExercises
        .filter { it.dayId == currentDay.id }
        .map { it.toExercise() }
    val allExercises = currentDay.exercises + customForDay

    val dayResetMsg = stringResource(R.string.day_reset_done)
    val setsSavedMsg = stringResource(R.string.sets_saved_msg)
    val addedMsg = stringResource(R.string.exercise_added_msg)
    val deletedMsg = stringResource(R.string.exercise_deleted_msg)
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog && !isWarmup) {
        AddExerciseDialog(
            dayTitle = currentDay.shortTitle,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, muscle, setsCount, reps, restSec ->
                onAddCustomExercise(currentDay.id, name, muscle, setsCount, reps, restSec)
                showAddDialog = false
                onShowMessage(addedMsg)
            },
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 700.dp) 2 else 1

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = bottomPadding.calculateBottomPadding() + 92.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DayTabChip(
                        label = "الإحماء والوقفة",
                        active = isWarmup,
                        onClick = { onSelectDay("warmup") },
                        testTag = "day_chip_warmup",
                    )
                    ProgramData.days.forEach { day ->
                        DayTabChip(
                            label = day.shortTitle,
                            active = !isWarmup && day.id == currentDay.id,
                            onClick = { onSelectDay(day.id) },
                            testTag = "day_chip_${day.id}",
                        )
                    }
                }
            }

            if (isWarmup) {
                item {
                    EditorialCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "روتين الإحماء وتعديل الوقفة (6–8 دقائق)",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "يُنفذ قبل كل حصة لتنشيط الكتف الخلفي وفتح الصدر والحوض.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                val rows = ProgramData.warmup.chunked(columns)
                items(rows.size) { rowIndex ->
                    val rowItems = rows[rowIndex]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowItems.forEachIndexed { colIndex, item ->
                            val globalIdx = rowIndex * columns + colIndex
                            WarmupCard(
                                index = globalIdx + 1,
                                warmup = item,
                                showDiagram = "wu_${item.id}" in uiState.diagramModeKeys,
                                onToggleMedia = { onToggleMediaMode("wu_${item.id}") },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                val doneCount = allExercises.count { it.id in uiState.completedExercises }
                val progress = if (allExercises.isEmpty()) 0f else doneCount.toFloat() / allExercises.size
                val pct = (progress * 100).toInt()

                item {
                    EditorialCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                KickerBadge("${currentDay.scheduleDay} · ${currentDay.duration}")
                                Text(
                                    text = "$doneCount/${allExercises.size} ($pct%)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = currentDay.title,
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = currentDay.focus,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            AnimatedProgressBar(progress = progress)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = { showAddDialog = true },
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("add_exercise_btn"),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.action_add_exercise), maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        onResetDay(currentDay.id)
                                        onShowMessage(dayResetMsg)
                                    },
                                    enabled = doneCount > 0,
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .heightIn(min = 48.dp)
                                        .testTag("reset_day_${currentDay.id}"),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("تصفير اليوم", maxLines = 1)
                                }
                            }
                        }
                    }
                }

                val rows = allExercises.chunked(columns)
                items(rows.size) { rowIndex ->
                    val rowItems = rows[rowIndex]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowItems.forEachIndexed { colIndex, ex ->
                            val globalIdx = rowIndex * columns + colIndex
                            val isCustom = ex.id.startsWith("custom_")
                            ExerciseCard(
                                index = globalIdx + 1,
                                exercise = ex,
                                isCustom = isCustom,
                                completed = ex.id in uiState.completedExercises,
                                showDiagram = "ex_${ex.id}" in uiState.diagramModeKeys,
                                savedSets = uiState.exerciseSets[ex.id].orEmpty(),
                                savedLog = uiState.exerciseLogs[ex.id],
                                onToggleComplete = { onToggleExercise(ex.id) },
                                onSaveSets = { sets ->
                                    onSaveExerciseSets(ex.id, sets)
                                    onShowMessage(setsSavedMsg)
                                },
                                onDeleteCustom = {
                                    onDeleteCustomExercise(ex.id)
                                    onShowMessage(deletedMsg)
                                },
                                onToggleMedia = { onToggleMediaMode("ex_${ex.id}") },
                                onOpenDetail = { onOpenDetail(ex.id) },
                                onStartTimer = { onStartTimer(ex.nameAr, ex.restSeconds) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("add_exercise_bottom_btn"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_add_exercise))
                    }
                }
            }
        }
    }
}

@Composable
private fun DayTabChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun WarmupCard(
    index: Int,
    warmup: WarmupExercise,
    showDiagram: Boolean,
    onToggleMedia: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EditorialCard(modifier = modifier) {
        Column {
            ExerciseMediaBox(
                mediaKey = "wu_${warmup.id}",
                animType = warmup.animType,
                showDiagram = showDiagram,
                onToggleMode = onToggleMedia,
            )
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = String.format(Locale.US, "%02d", index) + " · ${warmup.duration}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = warmup.nameAr,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = warmup.nameEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = warmup.goal,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = warmup.cue,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ExerciseCard(
    index: Int,
    exercise: Exercise,
    isCustom: Boolean,
    completed: Boolean,
    showDiagram: Boolean,
    savedSets: List<ExerciseSetRecord>,
    savedLog: ExerciseLogRecord?,
    onToggleComplete: () -> Unit,
    onSaveSets: (List<ExerciseSetRecord>) -> Unit,
    onDeleteCustom: () -> Unit,
    onToggleMedia: () -> Unit,
    onOpenDetail: () -> Unit,
    onStartTimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EditorialCard(modifier = modifier) {
        Column {
            if (isCustom) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FitnessCenter,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        KickerBadge(
                            text = stringResource(R.string.badge_custom_exercise),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(
                        onClick = onDeleteCustom,
                        modifier = Modifier.testTag("delete_ex_${exercise.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_exercise),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            } else {
                ExerciseMediaBox(
                    mediaKey = "ex_${exercise.id}",
                    animType = exercise.animType,
                    showDiagram = showDiagram,
                    onToggleMode = onToggleMedia,
                    onClick = onOpenDetail,
                )
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = String.format(Locale.US, "%02d", index) + " · ${exercise.targetMuscle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = exercise.nameAr,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (!isCustom) {
                            Text(
                                text = exercise.nameEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    CheckCircleButton(
                        checked = completed,
                        onToggle = onToggleComplete,
                        testTag = "check_ex_${exercise.id}",
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                SpecTripleRow(
                    sets = exercise.sets,
                    reps = exercise.reps,
                    restLabel = exercise.restLabel,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    KickerBadge(
                        text = "${stringResource(R.string.label_tempo)}: ${exercise.tempo}",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    KickerBadge(
                        text = "${stringResource(R.string.label_rir)}: ${exercise.rir}",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                ExerciseSetLogger(
                    exerciseId = exercise.id,
                    defaultSetsLabel = exercise.sets,
                    savedSets = savedSets,
                    savedLog = savedLog,
                    onSaveSets = onSaveSets,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onStartTimer,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("timer_ex_${exercise.id}"),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${stringResource(R.string.action_start_rest)} ${exercise.restLabel}", maxLines = 1)
                    }
                    if (!isCustom) {
                        Button(
                            onClick = onOpenDetail,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("detail_ex_${exercise.id}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Text(stringResource(R.string.action_full_guide), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
