package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SelfImprovement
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.ExerciseType
import com.example.ui.ExercisesHubScreen
import com.example.ui.HomeScreen
import com.example.ui.JournalScreen
import com.example.ui.RahaViewModel
import com.example.ui.exercises.BubblePopScreen
import com.example.ui.exercises.ReleaseCanvasScreen
import com.example.ui.exercises.ThoughtReframeScreen
import com.example.ui.exercises.WaveBreathingScreen
import com.example.ui.theme.RahaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RahaTheme {
                RahaApp()
            }
        }
    }
}

private data class NavItem(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
fun RahaApp(viewModel: RahaViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val navItems = remember {
        listOf(
            NavItem(
                tab = AppTab.HOME,
                label = "خانه",
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                tag = "nav_home"
            ),
            NavItem(
                tab = AppTab.EXERCISES,
                label = "تمرین‌ها",
                selectedIcon = Icons.Rounded.SelfImprovement,
                unselectedIcon = Icons.Outlined.SelfImprovement,
                tag = "nav_exercises"
            ),
            NavItem(
                tab = AppTab.JOURNAL,
                label = "دفترچه",
                selectedIcon = Icons.Rounded.Book,
                unselectedIcon = Icons.Outlined.Book,
                tag = "nav_journal"
            )
        )
    }

    val activeExercise = state.activeExercise
    if (activeExercise != null) {
        AnimatedContent(
            targetState = activeExercise,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "exercise_overlay"
        ) { exercise ->
            when (exercise) {
                ExerciseType.RELEASE_CANVAS -> ReleaseCanvasScreen(
                    onCompleteExercise = { sec, note ->
                        viewModel.logCompletedExercise(exercise, sec, note)
                    },
                    onBack = viewModel::closeExercise
                )
                ExerciseType.WAVE_BREATHING -> WaveBreathingScreen(
                    onCompleteExercise = { sec, note ->
                        viewModel.logCompletedExercise(exercise, sec, note)
                    },
                    onBack = viewModel::closeExercise
                )
                ExerciseType.BUBBLE_POP -> BubblePopScreen(
                    onCompleteExercise = { sec, note ->
                        viewModel.logCompletedExercise(exercise, sec, note)
                    },
                    onBack = viewModel::closeExercise
                )
                ExerciseType.THOUGHT_REFRAME -> ThoughtReframeScreen(
                    onCompleteExercise = { sec, note ->
                        viewModel.logCompletedExercise(exercise, sec, note)
                    },
                    onBack = viewModel::closeExercise
                )
            }
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        navItems.forEach { item ->
                            val selected = state.currentTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        navItems.forEach { item ->
                            val selected = state.currentTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = state.currentTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_content"
                    ) { tab ->
                        when (tab) {
                            AppTab.HOME -> HomeScreen(
                                state = state,
                                onNextMessage = viewModel::showNextDailyMessage,
                                onPreviousMessage = viewModel::showPreviousDailyMessage,
                                onToggleSaveMessage = viewModel::toggleBookmarkCurrentMessage,
                                onIntensityChange = viewModel::updateCheckInIntensity,
                                onFeelingSelect = viewModel::updateSelectedFeeling,
                                onNoteChange = viewModel::updateCheckInNote,
                                onSaveCheckIn = viewModel::saveCheckIn,
                                onLaunchExercise = viewModel::openExercise
                            )
                            AppTab.EXERCISES -> ExercisesHubScreen(
                                completedCount = state.exerciseLogs.size,
                                onLaunchExercise = viewModel::openExercise
                            )
                            AppTab.JOURNAL -> JournalScreen(
                                state = state,
                                onDeleteCheckIn = viewModel::deleteCheckIn,
                                onDeleteExerciseLog = viewModel::deleteExerciseLog,
                                onUnsaveMessage = { msgId ->
                                    viewModel.toggleBookmarkMessageById(msgId, currentlySaved = true)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
