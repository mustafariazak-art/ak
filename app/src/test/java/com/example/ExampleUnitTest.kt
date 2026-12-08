package com.example

import com.example.data.local.NoteDao
import com.example.data.local.NoteEntity
import com.example.data.local.TaskDao
import com.example.data.local.TaskEntity
import com.example.data.local.TaskPriority
import com.example.data.repository.WorkspaceRepository
import com.example.ui.TaskFilter
import com.example.ui.TaskNoteViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleUnitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `notes can be created pinned searched and deleted`() = runTest(testDispatcher) {
        val repository = WorkspaceRepository(FakeNoteDao(), FakeTaskDao())
        val viewModel = TaskNoteViewModel(repository)
        val collectJob = launch { viewModel.uiState.collect {} }

        viewModel.saveNote(
            existingNote = null,
            title = "Design Ideas",
            content = "Warm terracotta palette with Outfit font",
            colorKey = "sand",
            isPinned = true
        )
        viewModel.saveNote(
            existingNote = null,
            title = "Shopping",
            content = "Coffee beans and oat milk",
            colorKey = "sage",
            isPinned = false
        )
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.totalNoteCount)
        assertEquals(1, viewModel.uiState.value.pinnedNotes.size)
        assertEquals(1, viewModel.uiState.value.otherNotes.size)

        viewModel.updateSearchQuery("coffee")
        advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.pinnedNotes.size)
        assertEquals(1, viewModel.uiState.value.otherNotes.size)

        val shoppingNote = viewModel.uiState.value.otherNotes.first()
        viewModel.deleteNote(shoppingNote)
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.totalNoteCount)

        collectJob.cancel()
    }

    @Test
    fun `tasks can be created toggled filtered and cleared`() = runTest(testDispatcher) {
        val repository = WorkspaceRepository(FakeNoteDao(), FakeTaskDao())
        val viewModel = TaskNoteViewModel(repository)
        val collectJob = launch { viewModel.uiState.collect {} }

        viewModel.saveTask(
            existingTask = null,
            title = "Review pull request",
            description = "Check Room DAO queries",
            priority = TaskPriority.HIGH,
            dueDateMillis = null
        )
        viewModel.saveTask(
            existingTask = null,
            title = "Water plants",
            description = "",
            priority = TaskPriority.LOW,
            dueDateMillis = null
        )
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.totalTaskCount)
        assertEquals(2, viewModel.uiState.value.activeTaskCount)

        val firstTask = viewModel.uiState.value.filteredTasks.first()
        viewModel.toggleTaskCompletion(firstTask)
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.completedTaskCount)
        assertEquals(1, viewModel.uiState.value.activeTaskCount)

        viewModel.selectTaskFilter(TaskFilter.DONE)
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.filteredTasks.size)
        assertTrue(viewModel.uiState.value.filteredTasks.first().isCompleted)

        viewModel.clearCompletedTasks()
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.totalTaskCount)
        assertFalse(repository.tasksFlow.first().first().isCompleted)

        collectJob.cancel()
    }
}

private class FakeNoteDao : NoteDao {
    private val items = MutableStateFlow<List<NoteEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAllNotes(): Flow<List<NoteEntity>> = items

    override suspend fun insertNote(note: NoteEntity): Long {
        val assigned = if (note.id == 0L) note.copy(id = nextId++) else note
        items.value = (items.value.filterNot { it.id == assigned.id } + assigned)
            .sortedWith(compareByDescending<NoteEntity> { it.isPinned }.thenByDescending { it.updatedAt })
        return assigned.id
    }

    override suspend fun updateNote(note: NoteEntity) {
        items.value = items.value.map { if (it.id == note.id) note else it }
    }

    override suspend fun deleteNote(note: NoteEntity) {
        items.value = items.value.filterNot { it.id == note.id }
    }

    override suspend fun setPinned(id: Long, isPinned: Boolean, updatedAt: Long) {
        items.value = items.value.map {
            if (it.id == id) it.copy(isPinned = isPinned, updatedAt = updatedAt) else it
        }
    }
}

private class FakeTaskDao : TaskDao {
    private val items = MutableStateFlow<List<TaskEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAllTasks(): Flow<List<TaskEntity>> = items

    override suspend fun insertTask(task: TaskEntity): Long {
        val assigned = if (task.id == 0L) task.copy(id = nextId++) else task
        items.value = items.value.filterNot { it.id == assigned.id } + assigned
        return assigned.id
    }

    override suspend fun updateTask(task: TaskEntity) {
        items.value = items.value.map { if (it.id == task.id) task else it }
    }

    override suspend fun deleteTask(task: TaskEntity) {
        items.value = items.value.filterNot { it.id == task.id }
    }

    override suspend fun setCompleted(id: Long, completed: Boolean, updatedAt: Long) {
        items.value = items.value.map {
            if (it.id == id) it.copy(isCompleted = completed, updatedAt = updatedAt) else it
        }
    }

    override suspend fun clearCompletedTasks() {
        items.value = items.value.filterNot { it.isCompleted }
    }
}
