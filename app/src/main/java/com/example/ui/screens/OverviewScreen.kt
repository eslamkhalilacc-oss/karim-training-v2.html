package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BodyWeightRecord
import com.example.data.ProgramData
import com.example.ui.AppTab
import com.example.ui.DateUtils
import com.example.ui.MainUiState
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.EditorialCard
import com.example.ui.components.KickerBadge
import com.example.ui.components.KpiCard
import com.example.ui.theme.EmeraldTintBg
import com.example.ui.theme.EmeraldTintBorder
import com.example.ui.theme.HeroDarkBg
import java.util.Locale

@Composable
fun OverviewScreen(
    uiState: MainUiState,
    onNavigateTab: (AppTab) -> Unit,
    onOpenDay: (String) -> Unit,
    onSaveBodyWeight: (String) -> Boolean,
    onDeleteBodyWeight: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    bottomPadding: PaddingValues,
) {
    val profile = ProgramData.profile
    val waterToday = String.format(Locale.US, "%.1f", uiState.todayWaterCups * 0.25)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = bottomPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        HeroCopyCard(
                            onNavigateTab = onNavigateTab,
                            modifier = Modifier.weight(1.2f),
                        )
                        CoverImageCard(
                            modifier = Modifier
                                .weight(0.85f)
                                .height(300.dp),
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CoverImageCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            overlayTitle = profile.name,
                            overlaySubtitle = "برنامج 3 شهور (12 أسبوع · 48 حصة)",
                        )
                        HeroCopyCard(
                            onNavigateTab = onNavigateTab,
                            showHeader = false,
                        )
                    }
                }
            }

            item {
                val progress = uiState.totalSessionsDone / 48f
                EditorialCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "تقدم الـ 3 شهور",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "${uiState.totalSessionsDone} / 48 حصة (${(progress * 100).toInt()}%)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        AnimatedProgressBar(progress = progress)
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        KpiCard(
                            label = "البيانات الحالية",
                            value = "${profile.startWeightKg} كجم · ${profile.heightCm} سم",
                            subtitle = "العمر ~${profile.age} سنة · BMI ${profile.bmi}",
                            modifier = Modifier.weight(1f),
                        )
                        KpiCard(
                            label = "السعرات (تدرّج)",
                            value = "3100 → 3400",
                            subtitle = "الشهر 1: ${profile.dailyProtein}P · ${profile.dailyCarbs}C · ${profile.dailyFats}F",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        KpiCard(
                            label = "الهدف بعد 3 شهور",
                            value = "${profile.targetWeight12wKg} – ${profile.targetWeight12wMaxKg} كجم",
                            subtitle = "معدل ${profile.weeklyGainTarget}",
                            valueColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        KpiCard(
                            label = "إنجاز اليوم",
                            value = "$waterToday / 4.0 لتر",
                            subtitle = "اليوم ${uiState.selectedDayNumber} من 90 · ${uiState.todayWaterCups} كوب",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item {
                WeeklyWeightTrackerCard(
                    startWeightKg = profile.startWeightKg,
                    weights = uiState.bodyWeights,
                    onSaveBodyWeight = onSaveBodyWeight,
                    onDeleteBodyWeight = onDeleteBodyWeight,
                    onShowMessage = onShowMessage,
                )
            }

            item {
                ProfileDetailsCard()
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "التقسيم الأسبوعي (اضغط لفتح اليوم)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            item {
                val schedule = ProgramData.schedule
                val columns = if (isWide) 4 else 2
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    schedule.chunked(columns).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowItems.forEach { day ->
                                val clickable = day.targetDayId.isNotBlank()
                                EditorialCard(
                                    containerColor = if (day.isWorkout) {
                                        MaterialTheme.colorScheme.surface
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                                    },
                                    borderColor = if (day.isWorkout) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                    onClick = if (clickable) {
                                        { onOpenDay(day.targetDayId) }
                                    } else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("schedule_${day.day}"),
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = day.day,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            if (day.isWorkout) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = MaterialTheme.colorScheme.primaryContainer,
                                                ) {
                                                    Text(
                                                        text = "تمرين",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = day.label,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (day.isWorkout) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = day.sub,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CoverImageCard(
    modifier: Modifier = Modifier,
    overlayTitle: String? = null,
    overlaySubtitle: String? = null,
) {
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .background(HeroDarkBg),
    ) {
        Image(
            painter = painterResource(R.drawable.cover_program),
            contentDescription = stringResource(R.string.cd_cover_image),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        if (overlayTitle != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)),
                            startY = 80f,
                        )
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(18.dp),
            ) {
                if (overlaySubtitle != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                    ) {
                        Text(
                            text = overlaySubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Text(
                    text = overlayTitle,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun HeroCopyCard(
    onNavigateTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
    showHeader: Boolean = true,
) {
    EditorialCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (showHeader) {
                KickerBadge("برنامج 3 شهور (12 أسبوع · 48 حصة) · 4 أيام أسبوعيًا")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = ProgramData.profile.name,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            Text(
                text = "خطة متكاملة لمدة 90 يومًا تشمل 4 أيام تمرين علوي/سفلي بصور واقعية متحركة لكل تمرين (26 تمرين)، وخارطة تقدم لـ 3 شهور، والنظام الغذائي الكامل (تدرّج من 3100 إلى 3400 سعرة يوميًا) مع بدائل الأكل وقائمة المشتريات ومؤقت راحة مدمج.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { onNavigateTab(AppTab.ROADMAP) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_roadmap_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("خطة الـ 3 شهور", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onNavigateTab(AppTab.WORKOUT) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_workout_btn"),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("التمارين", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun WeeklyWeightTrackerCard(
    startWeightKg: Int,
    weights: List<BodyWeightRecord>,
    onSaveBodyWeight: (String) -> Boolean,
    onDeleteBodyWeight: (String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    var weightInput by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    val savedMsg = stringResource(R.string.weight_saved_msg)
    val latest = weights.firstOrNull()
    val currentVal = latest?.weightKg ?: startWeightKg.toDouble()
    val diffFromStart = currentVal - startWeightKg.toDouble()
    val diffText = String.format(Locale.US, "%+.1f كجم", diffFromStart)

    EditorialCard(
        containerColor = EmeraldTintBg,
        borderColor = EmeraldTintBorder,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonitorWeight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.title_weight_tracker),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = "البداية: $startWeightKg كجم · الحالي: ${String.format(Locale.US, "%.1f", currentVal)} كجم",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (latest != null) {
                    KickerBadge(
                        text = diffText,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = {
                        weightInput = it
                        showError = false
                    },
                    label = { Text(stringResource(R.string.hint_body_weight)) },
                    isError = showError,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    supportingText = if (showError) {
                        { Text(stringResource(R.string.error_invalid_weight)) }
                    } else null,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("body_weight_input"),
                    shape = RoundedCornerShape(10.dp),
                )
                Button(
                    onClick = {
                        val ok = onSaveBodyWeight(weightInput)
                        if (ok) {
                            weightInput = ""
                            showError = false
                            onShowMessage(savedMsg)
                        } else {
                            showError = true
                        }
                    },
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .heightIn(min = 52.dp)
                        .testTag("body_weight_save"),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(stringResource(R.string.action_save_weight), maxLines = 1)
                }
            }

            if (weights.isNotEmpty()) {
                HorizontalDivider(color = EmeraldTintBorder)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    weights.take(6).forEach { entry ->
                        val delta = entry.weightKg - startWeightKg.toDouble()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", entry.weightKg)} كجم (${String.format(Locale.US, "%+.1f", delta)} كجم)",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = DateUtils.formatArabicDate(entry.dateKey),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = { onDeleteBodyWeight(entry.dateKey) },
                                modifier = Modifier.testTag("delete_weight_${entry.dateKey}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_weight),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileDetailsCard() {
    val profile = ProgramData.profile
    EditorialCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.title_profile_details),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = "${stringResource(R.string.label_goal)} ${profile.goalTitle}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${stringResource(R.string.label_split)} ${profile.splitName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ProfileStatCell(
                    label = stringResource(R.string.label_bmr),
                    value = "${profile.bmr} سعرة",
                    modifier = Modifier.weight(1f),
                )
                ProfileStatCell(
                    label = stringResource(R.string.label_tdee),
                    value = "${profile.tdee} سعرة",
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ProfileStatCell(
                    label = stringResource(R.string.label_long_target),
                    value = "${profile.targetWeightLongKg} كجم",
                    modifier = Modifier.weight(1f),
                )
                ProfileStatCell(
                    label = stringResource(R.string.label_sleep),
                    value = profile.sleepHours,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ProfileStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
