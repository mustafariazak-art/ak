package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.AppDatabase
import com.example.data.repository.WorkspaceRepository
import com.example.ui.AppTab
import com.example.ui.NotesTabContent
import com.example.ui.TaskNoteUiState
import com.example.ui.TaskNoteViewModel
import com.example.ui.TasksTabContent
import com.example.ui.WorkspaceEvent
import com.example.ui.components.NoteEditorScreen
import com.example.ui.components.TaskEditorSheet
import com.example.ui.theme.TaskNoteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaskNoteTheme {
                TaskNoteApp()
            }
        }
    }
}

@Composable
fun TaskNoteApp() {
    val viewModel: TaskNoteViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = AppDatabase.getInstance(app)
                TaskNoteViewModel(WorkspaceRepository(db.noteDao(), db.taskDao()))
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isNoteEditorOpen by viewModel.isNoteEditorOpen.collectAsStateWithLifecycle()
    val editingNote by viewModel.editingNote.collectAsStateWithLifecycle()
    val isTaskSheetOpen by viewModel.isTaskSheetOpen.collectAsStateWithLifecycle()
    val editingTask by viewModel.editingTask.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is WorkspaceEvent.NoteDeleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_note_deleted),
                        actionLabel = context.getString(R.string.action_undo),
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.restoreNote(event.note)
                    }
                }
                is WorkspaceEvent.TaskDeleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_task_deleted),
                        actionLabel = context.getString(R.string.action_undo),
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.restoreTask(event.task)
                    }
                }
                WorkspaceEvent.ClearedCompletedTasks -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_cleared_done),
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isWideLayout) {
                WorkspaceNavigationRail(
                    selectedTab = uiState.selectedTab,
                    onSelectTab = viewModel::selectTab
                )
            }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = if (isWideLayout) WindowInsets.safeDrawing else WindowInsets.navigationBars,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!isWideLayout) {
                        WorkspaceBottomBar(
                            selectedTab = uiState.selectedTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                },
                floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = {
                            if (uiState.selectedTab == AppTab.NOTES) {
                                viewModel.openNewNoteEditor()
                            } else {
                                viewModel.openNewTaskSheet()
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null
                            )
                        },
                        text = {
                            Text(
                                text = stringResource(
                                    if (uiState.selectedTab == AppTab.NOTES) {
                                        R.string.action_new_note
                                    } else {
                                        R.string.action_new_task
                                    }
                                )
                            )
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("main_fab")
                    )
                },
                modifier = Modifier.weight(1f)
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .then(if (!isWideLayout) Modifier.statusBarsPadding() else Modifier),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    WorkspaceTopHeader(
                        uiState = uiState,
                        onSearchQueryChange = viewModel::updateSearchQuery
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        when (uiState.selectedTab) {
                            AppTab.NOTES -> {
                                NotesTabContent(
                                    pinnedNotes = uiState.pinnedNotes,
                                    otherNotes = uiState.otherNotes,
                                    totalNoteCount = uiState.totalNoteCount,
                                    searchQuery = uiState.searchQuery,
                                    isWideLayout = isWideLayout,
                                    onNoteClick = viewModel::openEditNoteEditor,
                                    onTogglePin = viewModel::toggleNotePin,
                                    onNewNoteClick = viewModel::openNewNoteEditor
                                )
                            }
                            AppTab.TASKS -> {
                                TasksTabContent(
                                    tasks = uiState.filteredTasks,
                                    totalTaskCount = uiState.totalTaskCount,
                                    completedTaskCount = uiState.completedTaskCount,
                                    activeFilter = uiState.taskFilter,
                                    searchQuery = uiState.searchQuery,
                                    onSelectFilter = viewModel::selectTaskFilter,
                                    onToggleTask = viewModel::toggleTaskCompletion,
                                    onTaskClick = viewModel::openEditTaskSheet,
                                    onDeleteTask = viewModel::deleteTask,
                                    onClearCompleted = viewModel::clearCompletedTasks,
                                    onNewTaskClick = viewModel::openNewTaskSheet
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isNoteEditorOpen,
            enter = fadeIn() + slideInVertically { it / 10 },
            exit = fadeOut() + slideOutVertically { it / 10 }
        ) {
            NoteEditorScreen(
                note = editingNote,
                onSave = { title, content, colorKey, isPinned ->
                    viewModel.saveNote(
                        existingNote = editingNote,
                        title = title,
                        content = content,
                        colorKey = colorKey,
                        isPinned = isPinned
                    )
                },
                onDelete = viewModel::deleteNote,
                onClose = viewModel::closeNoteEditor
            )
        }

        if (isTaskSheetOpen) {
            TaskEditorSheet(
                task = editingTask,
                onSave = { title, description, priority, dueDateMillis ->
                    viewModel.saveTask(
                        existingTask = editingTask,
                        title = title,
                        description = description,
                        priority = priority,
                        dueDateMillis = dueDateMillis
                    )
                },
                onDismiss = viewModel::closeTaskSheet
            )
        }
    }
}

@Composable
private fun WorkspaceTopHeader(
    uiState: TaskNoteUiState,
    onSearchQueryChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 960.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "${uiState.totalNoteCount} notes · ${uiState.activeTaskCount} active",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text(
                    text = stringResource(
                        if (uiState.selectedTab == AppTab.NOTES) {
                            R.string.search_placeholder_notes
                        } else {
                            R.string.search_placeholder_tasks
                        }
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.cd_search_icon),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchQueryChange("") },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("clear_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_clear_search)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("workspace_search_input")
        )
    }
}

@Composable
private fun WorkspaceBottomBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        NavigationBarItem(
            selected = selectedTab == AppTab.NOTES,
            onClick = { onSelectTab(AppTab.NOTES) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == AppTab.NOTES) {
                        Icons.Filled.Description
                    } else {
                        Icons.Outlined.Description
                    },
                    contentDescription = stringResource(R.string.nav_notes)
                )
            },
            label = { Text(stringResource(R.string.nav_notes)) },
            modifier = Modifier.testTag("nav_notes_tab")
        )
        NavigationBarItem(
            selected = selectedTab == AppTab.TASKS,
            onClick = { onSelectTab(AppTab.TASKS) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == AppTab.TASKS) {
                        Icons.Filled.CheckCircle
                    } else {
                        Icons.Outlined.CheckCircle
                    },
                    contentDescription = stringResource(R.string.nav_tasks)
                )
            },
            label = { Text(stringResource(R.string.nav_tasks)) },
            modifier = Modifier.testTag("nav_tasks_tab")
        )
    }
}

@Composable
private fun WorkspaceNavigationRail(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        NavigationRailItem(
            selected = selectedTab == AppTab.NOTES,
            onClick = { onSelectTab(AppTab.NOTES) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == AppTab.NOTES) {
                        Icons.Filled.Description
                    } else {
                        Icons.Outlined.Description
                    },
                    contentDescription = stringResource(R.string.nav_notes)
                )
            },
            label = { Text(stringResource(R.string.nav_notes)) },
            modifier = Modifier.testTag("nav_rail_notes_tab")
        )
        Spacer(modifier = Modifier.height(8.dp))
        NavigationRailItem(
            selected = selectedTab == AppTab.TASKS,
            onClick = { onSelectTab(AppTab.TASKS) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == AppTab.TASKS) {
                        Icons.Filled.CheckCircle
                    } else {
                        Icons.Outlined.CheckCircle
                    },
                    contentDescription = stringResource(R.string.nav_tasks)
                )
            },
            label = { Text(stringResource(R.string.nav_tasks)) },
            modifier = Modifier.testTag("nav_rail_tasks_tab")
        )
    }
}
