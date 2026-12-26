package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ProgramData
import com.example.data.WorkoutRepository
import com.example.data.local.AppDatabase
import com.example.ui.AppTab
import com.example.ui.MainViewModel
import com.example.ui.components.ExerciseDetailSheet
import com.example.ui.components.RestTimerBar
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.RoadmapScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.WorkoutScreen
import com.example.ui.theme.KarimTrainingTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)
        val repository = WorkoutRepository(db.appDao())

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                KarimTrainingTheme {
                    val vm: MainViewModel = viewModel(factory = MainViewModel.Factory(repository))
                    KarimTrainingApp(viewModel = vm)
                }
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val navDestinations = listOf(
    NavDestination(AppTab.OVERVIEW, R.string.nav_overview, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_overview"),
    NavDestination(AppTab.ROADMAP, R.string.nav_roadmap, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_roadmap"),
    NavDestination(AppTab.WORKOUT, R.string.nav_workout, Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_workout"),
    NavDestination(AppTab.NUTRITION, R.string.nav_nutrition, Icons.Rounded.Restaurant, Icons.Outlined.Restaurant, "nav_nutrition"),
    NavDestination(AppTab.RULES, R.string.nav_rules, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_rules"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KarimTrainingApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Handle back navigation from modal or secondary tabs
    BackHandler(enabled = uiState.selectedExerciseId != null) {
        viewModel.closeExerciseDetail()
    }
    BackHandler(enabled = uiState.selectedExerciseId == null && uiState.activeTab != AppTab.OVERVIEW) {
        viewModel.selectTab(AppTab.OVERVIEW)
    }

    val topTitle = when (uiState.activeTab) {
        AppTab.OVERVIEW -> stringResource(R.string.app_name)
        AppTab.ROADMAP -> stringResource(R.string.nav_roadmap)
        AppTab.WORKOUT -> stringResource(R.string.nav_workout)
        AppTab.NUTRITION -> stringResource(R.string.nav_nutrition)
        AppTab.RULES -> stringResource(R.string.nav_rules)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = topTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = uiState.activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()),
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            navDestinations.forEach { dest ->
                                val selected = uiState.activeTab == dest.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    },
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }

                    val contentBottomPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding())
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (uiState.activeTab) {
                            AppTab.OVERVIEW -> OverviewScreen(
                                uiState = uiState,
                                onNavigateTab = viewModel::selectTab,
                                onOpenDay = { dayId -> viewModel.selectDay(dayId, navigateToWorkout = true) },
                                onSaveBodyWeight = viewModel::saveBodyWeight,
                                onDeleteBodyWeight = viewModel::deleteBodyWeight,
                                onShowMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                },
                                bottomPadding = contentBottomPadding,
                            )
                            AppTab.ROADMAP -> RoadmapScreen(
                                uiState = uiState,
                                onSelectMonth = { month -> viewModel.selectMonth(month, navigateToRoadmap = false) },
                                onToggleSession = viewModel::toggleSession,
                                bottomPadding = contentBottomPadding,
                            )
                            AppTab.WORKOUT -> WorkoutScreen(
                                uiState = uiState,
                                onSelectDay = { viewModel.selectDay(it, navigateToWorkout = false) },
                                onToggleExercise = viewModel::toggleExercise,
                                onResetDay = viewModel::resetDayExercises,
                                onSaveExerciseSets = viewModel::saveExerciseSets,
                                onAddCustomExercise = viewModel::addCustomExercise,
                                onDeleteCustomExercise = viewModel::deleteCustomExercise,
                                onToggleMediaMode = viewModel::toggleDiagramMode,
                                onOpenDetail = viewModel::openExerciseDetail,
                                onStartTimer = viewModel::startTimer,
                                onShowMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                },
                                bottomPadding = contentBottomPadding,
                            )
                            AppTab.NUTRITION -> NutritionScreen(
                                uiState = uiState,
                                historyKeys = viewModel.getHistoryDateKeys(),
                                onSelectMonth = { month -> viewModel.selectMonth(month, navigateToRoadmap = false) },
                                onSelectDate = viewModel::selectNutDate,
                                onToggleMeal = viewModel::toggleMeal,
                                onSetWaterCup = viewModel::setWaterCup,
                                onToggleGrocery = viewModel::toggleGrocery,
                                onBuildReport = viewModel::buildDailyWhatsAppReport,
                                onShowMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                },
                                bottomPadding = contentBottomPadding,
                            )
                            AppTab.RULES -> RulesScreen(
                                bottomPadding = contentBottomPadding,
                            )
                        }
                    }
                }

                // Floating rest timer positioned cleanly above the bottom bar
                val timer = uiState.timer
                AnimatedVisibility(
                    visible = timer != null,
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = if (useRail) 8.dp else innerPadding.calculateBottomPadding()),
                ) {
                    if (timer != null) {
                        RestTimerBar(
                            timer = timer,
                            onAdd15s = { viewModel.addTimerSeconds(15) },
                            onClose = viewModel::closeTimer,
                        )
                    }
                }
            }
        }
    }

    // Exercise Detail Bottom Sheet
    val selectedExercise = uiState.selectedExerciseId?.let { id ->
        ProgramData.findExercise(id)
            ?: uiState.customExercises.firstOrNull { it.id == id }?.toExercise()
    }
    if (selectedExercise != null) {
        ExerciseDetailSheet(
            exercise = selectedExercise,
            showDiagram = "modal_${selectedExercise.id}" in uiState.diagramModeKeys,
            savedLog = uiState.exerciseLogs[selectedExercise.id],
            onToggleMediaMode = { viewModel.toggleDiagramMode("modal_${selectedExercise.id}") },
            onStartTimer = { label, sec ->
                viewModel.startTimer(label, sec)
            },
            onSaveLog = { weight, reps ->
                viewModel.saveExerciseLog(selectedExercise.id, weight, reps)
            },
            onDismiss = viewModel::closeExerciseDetail,
        )
    }
}
