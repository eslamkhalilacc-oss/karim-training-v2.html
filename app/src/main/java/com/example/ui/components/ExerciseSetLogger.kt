package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExerciseLogRecord
import com.example.data.ExerciseSetRecord
import com.example.data.parseInitialSetCount
import java.util.UUID

private data class SetRowDraft(
    val id: String,
    val weightKg: String,
    val repsDone: String,
    val done: Boolean,
)

@Composable
fun ExerciseSetLogger(
    exerciseId: String,
    defaultSetsLabel: String,
    savedSets: List<ExerciseSetRecord>,
    savedLog: ExerciseLogRecord?,
    onSaveSets: (List<ExerciseSetRecord>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = remember(exerciseId) {
        mutableStateListOf<SetRowDraft>().apply {
            addAll(buildInitialDrafts(defaultSetsLabel, savedSets, savedLog))
        }
    }
    var justSaved by remember(exerciseId) { mutableStateOf(false) }

    // Sync from database only when the persisted set IDs/count change externally
    val dbStamp = remember(savedSets) {
        savedSets.joinToString("|") { "${it.id}:${it.updatedAt}" }
    }
    LaunchedEffect(dbStamp) {
        if (savedSets.isNotEmpty() && !justSaved) {
            rows.clear()
            rows.addAll(
                savedSets.map {
                    SetRowDraft(
                        id = it.id,
                        weightKg = it.weightKg,
                        repsDone = it.repsDone,
                        done = it.done,
                    )
                },
            )
        }
    }

    fun persistCurrentRows() {
        val records = rows.mapIndexed { idx, draft ->
            ExerciseSetRecord(
                id = draft.id,
                exerciseId = exerciseId,
                setNumber = idx + 1,
                weightKg = draft.weightKg,
                repsDone = draft.repsDone,
                done = draft.done,
            )
        }
        onSaveSets(records)
    }

    val doneCount = rows.count { it.done }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.label_log_weight),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Text(
                        text = "$doneCount / ${rows.size} مجموعات",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            rows.forEachIndexed { index, row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Set number / quick done toggle chip (48dp touch target)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                rows[index] = row.copy(done = !row.done)
                                justSaved = false
                                persistCurrentRows()
                            }
                            .testTag("set_done_${exerciseId}_${index + 1}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (row.done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (row.done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            ),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (row.done) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = stringResource(R.string.cd_set_done),
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                } else {
                                    Text(
                                        text = "م${index + 1}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = row.weightKg,
                        onValueChange = { value ->
                            rows[index] = row.copy(weightKg = value)
                            justSaved = false
                        },
                        label = { Text("كجم") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("set_weight_${exerciseId}_${index + 1}"),
                        shape = RoundedCornerShape(10.dp),
                    )

                    OutlinedTextField(
                        value = row.repsDone,
                        onValueChange = { value ->
                            rows[index] = row.copy(repsDone = value)
                            justSaved = false
                        },
                        label = { Text(stringResource(R.string.label_reps_short)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("set_reps_${exerciseId}_${index + 1}"),
                        shape = RoundedCornerShape(10.dp),
                    )

                    if (rows.size > 1) {
                        IconButton(
                            onClick = {
                                rows.removeAt(index)
                                justSaved = false
                                persistCurrentRows()
                            },
                            modifier = Modifier.testTag("set_delete_${exerciseId}_${index + 1}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_set),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        val prev = rows.lastOrNull()
                        rows.add(
                            SetRowDraft(
                                id = UUID.randomUUID().toString(),
                                weightKg = prev?.weightKg.orEmpty(),
                                repsDone = prev?.repsDone.orEmpty(),
                                done = false,
                            ),
                        )
                        justSaved = false
                        persistCurrentRows()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("add_set_$exerciseId"),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.action_add_set), maxLines = 1)
                }

                Button(
                    onClick = {
                        persistCurrentRows()
                        justSaved = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("save_sets_$exerciseId"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = if (justSaved) Icons.Rounded.Check else Icons.Rounded.Save,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(
                            if (justSaved) R.string.log_saved_inline else R.string.action_save_sets,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private fun buildInitialDrafts(
    defaultSetsLabel: String,
    savedSets: List<ExerciseSetRecord>,
    savedLog: ExerciseLogRecord?,
): List<SetRowDraft> {
    if (savedSets.isNotEmpty()) {
        return savedSets.map {
            SetRowDraft(
                id = it.id,
                weightKg = it.weightKg,
                repsDone = it.repsDone,
                done = it.done,
            )
        }
    }
    val count = parseInitialSetCount(defaultSetsLabel)
    return (1..count).map { idx ->
        SetRowDraft(
            id = UUID.randomUUID().toString(),
            weightKg = if (idx == 1) savedLog?.weightKg.orEmpty() else "",
            repsDone = if (idx == 1) savedLog?.repsDone.orEmpty() else "",
            done = false,
        )
    }
}
