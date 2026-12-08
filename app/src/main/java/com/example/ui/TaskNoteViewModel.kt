package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.NoteEntity
import com.example.data.local.TaskEntity
import com.example.data.local.TaskPriority
import com.example.data.repository.WorkspaceRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    NOTES,
    TASKS
}

enum class TaskFilter {
    ALL,
    ACTIVE,
    DONE
}

sealed interface WorkspaceEvent {
    data class NoteDeleted(val note: NoteEntity) : WorkspaceEvent
    data class TaskDeleted(val task: TaskEntity) : WorkspaceEvent
    data object ClearedCompletedTasks : WorkspaceEvent
}

data class TaskNoteUiState(
    val selectedTab: AppTab = AppTab.NOTES,
    val searchQuery: String = "",
    val taskFilter: TaskFilter = TaskFilter.ALL,
    val pinnedNotes: List<NoteEntity> = emptyList(),
    val otherNotes: List<NoteEntity> = emptyList(),
    val totalNoteCount: Int = 0,
    val filteredTasks: List<TaskEntity> = emptyList(),
    val totalTaskCount: Int = 0,
    val activeTaskCount: Int = 0,
    val completedTaskCount: Int = 0,
    val isLoading: Boolean = true
)

class TaskNoteViewModel(
    private val repository: WorkspaceRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(AppTab.NOTES)
    private val _searchQuery = MutableStateFlow("")
    private val _taskFilter = MutableStateFlow(TaskFilter.ALL)

    private val _isNoteEditorOpen = MutableStateFlow(false)
    val isNoteEditorOpen: StateFlow<Boolean> = _isNoteEditorOpen.asStateFlow()

    private val _editingNote = MutableStateFlow<NoteEntity?>(null)
    val editingNote: StateFlow<NoteEntity?> = _editingNote.asStateFlow()

    private val _isTaskSheetOpen = MutableStateFlow(false)
    val isTaskSheetOpen: StateFlow<Boolean> = _isTaskSheetOpen.asStateFlow()

    private val _editingTask = MutableStateFlow<TaskEntity?>(null)
    val editingTask: StateFlow<TaskEntity?> = _editingTask.asStateFlow()

    private val _events = MutableSharedFlow<WorkspaceEvent>()
    val events: SharedFlow<WorkspaceEvent> = _events.asSharedFlow()

    val uiState: StateFlow<TaskNoteUiState> = combine(
        repository.notesFlow,
        repository.tasksFlow,
        _selectedTab,
        _searchQuery,
        _taskFilter
    ) { notes, tasks, tab, query, filter ->
        val normalizedQuery = query.trim().lowercase()

        val matchingNotes = if (normalizedQuery.isEmpty()) {
            notes
        } else {
            notes.filter {
                it.title.lowercase().contains(normalizedQuery) ||
                    it.content.lowercase().contains(normalizedQuery)
            }
        }

        val matchingTasks = tasks.filter { task ->
            val matchesFilter = when (filter) {
                TaskFilter.ALL -> true
                TaskFilter.ACTIVE -> !task.isCompleted
                TaskFilter.DONE -> task.isCompleted
            }
            val matchesQuery = normalizedQuery.isEmpty() ||
                task.title.lowercase().contains(normalizedQuery) ||
                task.description.lowercase().contains(normalizedQuery)
            matchesFilter && matchesQuery
        }

        val completedCount = tasks.count { it.isCompleted }
        val activeCount = tasks.size - completedCount

        TaskNoteUiState(
            selectedTab = tab,
            searchQuery = query,
            taskFilter = filter,
            pinnedNotes = matchingNotes.filter { it.isPinned },
            otherNotes = matchingNotes.filter { !it.isPinned },
            totalNoteCount = notes.size,
            filteredTasks = matchingTasks,
            totalTaskCount = tasks.size,
            activeTaskCount = activeCount,
            completedTaskCount = completedCount,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = TaskNoteUiState()
    )

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectTaskFilter(filter: TaskFilter) {
        _taskFilter.value = filter
    }

    fun openNewNoteEditor() {
        _editingNote.value = null
        _isNoteEditorOpen.value = true
    }

    fun openEditNoteEditor(note: NoteEntity) {
        _editingNote.value = note
        _isNoteEditorOpen.value = true
    }

    fun closeNoteEditor() {
        _isNoteEditorOpen.value = false
        _editingNote.value = null
    }

    fun saveNote(
        existingNote: NoteEntity?,
        title: String,
        content: String,
        colorKey: String,
        isPinned: Boolean
    ) {
        if (title.isBlank() && content.isBlank()) {
            if (existingNote != null) {
                deleteNote(existingNote)
            }
            closeNoteEditor()
            return
        }
        viewModelScope.launch {
            repository.saveNote(
                existingNote = existingNote,
                title = title,
                content = content,
                colorKey = colorKey,
                isPinned = isPinned
            )
            closeNoteEditor()
        }
    }

    fun toggleNotePin(note: NoteEntity) {
        viewModelScope.launch {
            repository.toggleNotePin(note)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
            _events.emit(WorkspaceEvent.NoteDeleted(note))
        }
    }

    fun restoreNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.restoreNote(note)
        }
    }

    fun openNewTaskSheet() {
        _editingTask.value = null
        _isTaskSheetOpen.value = true
    }

    fun openEditTaskSheet(task: TaskEntity) {
        _editingTask.value = task
        _isTaskSheetOpen.value = true
    }

    fun closeTaskSheet() {
        _isTaskSheetOpen.value = false
        _editingTask.value = null
    }

    fun saveTask(
        existingTask: TaskEntity?,
        title: String,
        description: String,
        priority: TaskPriority,
        dueDateMillis: Long?
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.saveTask(
                existingTask = existingTask,
                title = title,
                description = description,
                priority = priority,
                dueDateMillis = dueDateMillis
            )
            closeTaskSheet()
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(task)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
            _events.emit(WorkspaceEvent.TaskDeleted(task))
        }
    }

    fun restoreTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.restoreTask(task)
        }
    }

    fun clearCompletedTasks() {
        viewModelScope.launch {
            repository.clearCompletedTasks()
            _events.emit(WorkspaceEvent.ClearedCompletedTasks)
        }
    }
}
