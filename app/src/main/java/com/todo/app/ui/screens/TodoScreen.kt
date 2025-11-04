package com.todo.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.todo.app.domain.Todo
import com.todo.app.ui.components.AddTodoDialog
import com.todo.app.ui.components.TodoItem
import com.todo.app.ui.theme.*
import com.todo.app.viewmodel.FilterType
import com.todo.app.viewmodel.TodoViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TodoScreen(
    viewModel: TodoViewModel,
    onImportObjectives: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val todos = uiState.todos
    
    // Animated counter for completion
    val completedCount = remember(todos) { todos.count { it.isCompleted } }
    val totalCount = todos.size
    val completionPercentage = if (totalCount > 0) (completedCount.toFloat() / totalCount) else 0f
    
    val animatedProgress by animateFloatAsState(
        targetValue = completionPercentage,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "progress"
    )
    
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Todo Notes",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "$completedCount of $totalCount completed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    // Only show import button if user is logged in (not guest)
                    IconButton(
                        onClick = onImportObjectives,
                        enabled = true // Will check authentication in KekaGoalsScreen
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Import Objectives",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    if (uiState.filterType == FilterType.COMPLETED && completedCount > 0) {
                        IconButton(onClick = { viewModel.deleteCompletedTodos() }) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear Completed",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showAddDialog() },
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Todo",
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Progress bar
            if (totalCount > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Success, Accent)
                                )
                            )
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
            
            // Filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.filterType == FilterType.ALL,
                    onClick = { viewModel.setFilter(FilterType.ALL) },
                    label = { Text("All") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                FilterChip(
                    selected = uiState.filterType == FilterType.PENDING,
                    onClick = { viewModel.setFilter(FilterType.PENDING) },
                    label = { Text("Pending") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Pending,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                FilterChip(
                    selected = uiState.filterType == FilterType.COMPLETED,
                    onClick = { viewModel.setFilter(FilterType.COMPLETED) },
                    label = { Text("Completed") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
            
            // Todo list
            if (todos.isEmpty()) {
                EmptyState(
                    message = when (uiState.filterType) {
                        FilterType.PENDING -> "No pending tasks! 🎉"
                        FilterType.COMPLETED -> "Complete some tasks to see them here!"
                        FilterType.ALL -> "No tasks yet. Let's get started! 🚀"
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(
                        items = todos,
                        key = { it.id }
                    ) { todo ->
                        TodoItem(
                            todo = todo,
                            onToggleComplete = { viewModel.toggleTodoCompletion(todo) },
                            onDelete = { viewModel.deleteTodo(todo) },
                            onEdit = { viewModel.editTodo(todo) },
                            modifier = Modifier.animateItemPlacement()
                        )
                    }
                }
            }
            
            // Motivational message
            if (totalCount > 0 && completedCount < totalCount) {
                MotivationalMessage(completionPercentage)
            }
        }
    }
    
    // Add/Edit Dialog
    if (uiState.showAddDialog) {
        AddTodoDialog(
            todo = uiState.editingTodo,
            onDismiss = { viewModel.hideAddDialog() },
            onSave = { title, description, reminderTime, priority ->
                viewModel.saveTodo(title, description, reminderTime, priority)
                // Schedule reminder if set
                reminderTime?.let {
                    if (uiState.editingTodo == null) {
                        // New todo - need to get the ID after saving
                        // This would ideally be handled in the ViewModel
                    }
                }
            }
        )
    }
}

@Composable
fun EmptyState(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "✨",
                style = MaterialTheme.typography.displayLarge,
                fontSize = 64.sp
            )
            Text(
                text = message,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
    }
}

@Composable
fun MotivationalMessage(progress: Float) {
    val message = remember(progress) {
        when {
            progress >= 0.8f -> "Amazing work! Almost done! 🎉"
            progress >= 0.5f -> "Halfway there! Keep going! 💪"
            progress >= 0.2f -> "Great start! Keep it up! 🚀"
            else -> "Let's get started! 💫"
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = PrimaryStart.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = PrimaryStart
            )
        }
    }
}

