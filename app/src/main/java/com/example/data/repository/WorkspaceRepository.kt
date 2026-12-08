package com.example.data.repository

import com.example.data.local.NoteDao
import com.example.data.local.NoteEntity
import com.example.data.local.TaskDao
import com.example.data.local.TaskEntity
import com.example.data.local.TaskPriority
import kotlinx.coroutines.flow.Flow

class WorkspaceRepository(
    private val noteDao: NoteDao,
    private val taskDao: TaskDao
) {
    val notesFlow: Flow<List<NoteEntity>> = noteDao.observeAllNotes()
    val tasksFlow: Flow<List<TaskEntity>> = taskDao.observeAllTasks()

    suspend fun saveNote(
        existingNote: NoteEntity?,
        title: String,
        content: String,
        colorKey: String,
        isPinned: Boolean
    ) {
        val now = System.currentTimeMillis()
        val trimmedTitle = title.trim()
        val trimmedContent = content.trimEnd()
        if (existingNote == null) {
            noteDao.insertNote(
                NoteEntity(
                    title = trimmedTitle,
                    content = trimmedContent,
                    colorKey = colorKey,
                    isPinned = isPinned,
                    createdAt = now,
                    updatedAt = now
                )
            )
        } else {
            noteDao.updateNote(
                existingNote.copy(
                    title = trimmedTitle,
                    content = trimmedContent,
                    colorKey = colorKey,
                    isPinned = isPinned,
                    updatedAt = now
                )
            )
        }
    }

    suspend fun restoreNote(note: NoteEntity) {
        noteDao.insertNote(note)
    }

    suspend fun toggleNotePin(note: NoteEntity) {
        noteDao.setPinned(note.id, !note.isPinned, System.currentTimeMillis())
    }

    suspend fun deleteNote(note: NoteEntity) {
        noteDao.deleteNote(note)
    }

    suspend fun saveTask(
        existingTask: TaskEntity?,
        title: String,
        description: String,
        priority: TaskPriority,
        dueDateMillis: Long?
    ) {
        val now = System.currentTimeMillis()
        val trimmedTitle = title.trim()
        val trimmedDesc = description.trim()
        if (existingTask == null) {
            taskDao.insertTask(
                TaskEntity(
                    title = trimmedTitle,
                    description = trimmedDesc,
                    isCompleted = false,
                    priority = priority.name,
                    dueDateMillis = dueDateMillis,
                    createdAt = now,
                    updatedAt = now
                )
            )
        } else {
            taskDao.updateTask(
                existingTask.copy(
                    title = trimmedTitle,
                    description = trimmedDesc,
                    priority = priority.name,
                    dueDateMillis = dueDateMillis,
                    updatedAt = now
                )
            )
        }
    }

    suspend fun restoreTask(task: TaskEntity) {
        taskDao.insertTask(task)
    }

    suspend fun toggleTaskCompletion(task: TaskEntity) {
        taskDao.setCompleted(task.id, !task.isCompleted, System.currentTimeMillis())
    }

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.deleteTask(task)
    }

    suspend fun clearCompletedTasks() {
        taskDao.clearCompletedTasks()
    }
}
