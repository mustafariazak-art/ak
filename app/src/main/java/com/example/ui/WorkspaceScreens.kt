package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.NoteEntity
import com.example.data.local.TaskEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.NoteCard
import com.example.ui.components.TaskCard

@Composable
fun NotesTabContent(
    pinnedNotes: List<NoteEntity>,
    otherNotes: List<NoteEntity>,
    totalNoteCount: Int,
    searchQuery: String,
    isWideLayout: Boolean,
    onNoteClick: (NoteEntity) -> Unit,
    onTogglePin: (NoteEntity) -> Unit,
    onNewNoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (pinnedNotes.isEmpty() && otherNotes.isEmpty()) {
        val isSearching = searchQuery.isNotBlank() && totalNoteCount > 0
        EmptyStateView(
            imageRes = R.drawable.img_empty_notes_1796721376157,
            imageContentDescription = stringResource(R.string.empty_notes_title),
            title = stringResource(
                if (isSearching) R.string.empty_search_notes_title else R.string.empty_notes_title
            ),
            subtitle = stringResource(
                if (isSearching) R.string.empty_search_notes_subtitle else R.string.empty_notes_subtitle
            ),
            actionLabel = if (isSearching) null else stringResource(R.string.action_new_note),
            onActionClick = if (isSearching) null else onNewNoteClick,
            modifier = modifier.fillMaxSize()
        )
        return
    }

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(if (isWideLayout) 3 else 2),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalItemSpacing = 12.dp,
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 960.dp)
    ) {
        if (pinnedNotes.isNotEmpty()) {
            item(span = StaggeredGridItemSpan.FullLine) {
                SectionLabel(text = stringResource(R.string.section_pinned))
            }
            items(pinnedNotes, key = { "pinned_${it.id}" }) { note ->
                NoteCard(
                    note = note,
                    onClick = { onNoteClick(note) },
                    onTogglePin = { onTogglePin(note) }
                )
            }
        }

        if (otherNotes.isNotEmpty()) {
            if (pinnedNotes.isNotEmpty()) {
                item(span = StaggeredGridItemSpan.FullLine) {
                    SectionLabel(
                        text = stringResource(R.string.section_others),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
            items(otherNotes, key = { "other_${it.id}" }) { note ->
                NoteCard(
                    note = note,
                    onClick = { onNoteClick(note) },
                    onTogglePin = { onTogglePin(note) }
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(horizontal = 4.dp, vertical = 4.dp)
    )
}

@Composable
fun TasksTabContent(
    tasks: List<TaskEntity>,
    totalTaskCount: Int,
    completedTaskCount: Int,
    activeFilter: TaskFilter,
    searchQuery: String,
    onSelectFilter: (TaskFilter) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onTaskClick: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onClearCompleted: () -> Unit,
    onNewTaskClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
    ) {
        if (totalTaskCount > 0) {
            TaskProgressHeader(
                completedCount = completedTaskCount,
                totalCount = totalTaskCount,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskFilterChip(
                    label = stringResource(R.string.filter_all),
                    selected = activeFilter == TaskFilter.ALL,
                    onClick = { onSelectFilter(TaskFilter.ALL) },
                    testTag = "filter_chip_all"
                )
                TaskFilterChip(
                    label = stringResource(R.string.filter_active),
                    selected = activeFilter == TaskFilter.ACTIVE,
                    onClick = { onSelectFilter(TaskFilter.ACTIVE) },
                    testTag = "filter_chip_active"
                )
                TaskFilterChip(
                    label = stringResource(R.string.filter_done),
                    selected = activeFilter == TaskFilter.DONE,
                    onClick = { onSelectFilter(TaskFilter.DONE) },
                    testTag = "filter_chip_done"
                )
            }

            if (completedTaskCount > 0) {
                TextButton(
                    onClick = onClearCompleted,
                    modifier = Modifier.testTag("clear_done_tasks_button")
                ) {
                    Text(text = stringResource(R.string.action_clear_done))
                }
            }
        }

        if (tasks.isEmpty()) {
            val isSearching = searchQuery.isNotBlank()
            val isDoneEmpty = !isSearching && activeFilter == TaskFilter.DONE && totalTaskCount > 0
            EmptyStateView(
                imageRes = R.drawable.img_empty_tasks_1796721375259,
                imageContentDescription = stringResource(R.string.empty_tasks_title),
                title = stringResource(
                    when {
                        isSearching -> R.string.empty_search_tasks_title
                        isDoneEmpty -> R.string.empty_done_tasks_title
                        else -> R.string.empty_tasks_title
                    }
                ),
                subtitle = stringResource(
                    when {
                        isSearching -> R.string.empty_search_tasks_subtitle
                        isDoneEmpty -> R.string.empty_done_tasks_subtitle
                        else -> R.string.empty_tasks_subtitle
                    }
                ),
                actionLabel = if (isSearching || isDoneEmpty) null else stringResource(R.string.action_new_task),
                onActionClick = if (isSearching || isDoneEmpty) null else onNewTaskClick,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(tasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        onToggleComplete = { onToggleTask(task) },
                        onClick = { onTaskClick(task) },
                        onDelete = { onDeleteTask(task) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskProgressHeader(
    completedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val targetProgress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(),
        label = "taskProgress"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.tasks_progress_summary, completedCount, totalCount),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${(targetProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { animatedProgress },
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
        }
    }
}

@Composable
private fun TaskFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        modifier = Modifier.testTag(testTag)
    )
}
