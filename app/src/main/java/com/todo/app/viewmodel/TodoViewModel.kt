package com.todo.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.todo.app.domain.Todo
import com.todo.app.repository.TodoRepository
import com.todo.app.util.ReminderWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class FilterType {
    ALL, PENDING, COMPLETED
}

data class TodoUiState(
    val todos: List<Todo> = emptyList(),
    val filterType: FilterType = FilterType.ALL,
    val isLoading: Boolean = false,
    val showAddDialog: Boolean = false,
    val editingTodo: Todo? = null
)

class TodoViewModel(
    private val repository: TodoRepository,
    private val context: Context? = null
) : ViewModel() {
    private val _uiState = MutableStateFlow(TodoUiState())
    val uiState: StateFlow<TodoUiState> = _uiState.asStateFlow()
    
    init {
        loadTodos()
    }
    
    private fun loadTodos() {
        viewModelScope.launch {
            when (_uiState.value.filterType) {
                FilterType.ALL -> repository.getAllTodos().collect { todos ->
                    _uiState.value = _uiState.value.copy(todos = todos)
                }
                FilterType.PENDING -> repository.getPendingTodos().collect { todos ->
                    _uiState.value = _uiState.value.copy(todos = todos)
                }
                FilterType.COMPLETED -> repository.getCompletedTodos().collect { todos ->
                    _uiState.value = _uiState.value.copy(todos = todos)
                }
            }
        }
    }
    
    fun setFilter(filterType: FilterType) {
        _uiState.value = _uiState.value.copy(filterType = filterType)
        loadTodos()
    }
    
    fun showAddDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = true, editingTodo = null)
    }
    
    fun hideAddDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = false, editingTodo = null)
    }
    
    fun editTodo(todo: Todo) {
        _uiState.value = _uiState.value.copy(showAddDialog = true, editingTodo = todo)
    }
    
    fun saveTodo(title: String, description: String, reminderTime: Long?, priority: Int) {
        viewModelScope.launch {
            val existingTodo = _uiState.value.editingTodo
            val todo = existingTodo?.copy(
                title = title,
                description = description,
                reminderTime = reminderTime,
                priority = priority
            ) ?: Todo(
                title = title,
                description = description,
                reminderTime = reminderTime,
                priority = priority
            )
            
            val todoId = if (existingTodo != null) {
                // Cancel old reminder if it exists
                context?.let { ctx ->
                    ReminderWorker.cancelReminder(ctx, existingTodo.id)
                }
                repository.updateTodo(todo)
                todo.id
            } else {
                val newId = repository.insertTodo(todo)
                todo.copy(id = newId).id
            }
            
            // Schedule reminder if set
            context?.let { ctx ->
                if (reminderTime != null && reminderTime > System.currentTimeMillis()) {
                    ReminderWorker.scheduleReminder(ctx, todoId, reminderTime)
                } else if (reminderTime == null) {
                    // Cancel reminder if it was removed
                    ReminderWorker.cancelReminder(ctx, todoId)
                }
            }
            
            hideAddDialog()
        }
    }
    
    fun toggleTodoCompletion(todo: Todo) {
        viewModelScope.launch {
            val updatedTodo = todo.copy(isCompleted = !todo.isCompleted)
            repository.updateTodo(updatedTodo)
            
            // Cancel reminder if todo is completed
            if (updatedTodo.isCompleted) {
                context?.let { ctx ->
                    ReminderWorker.cancelReminder(ctx, todo.id)
                }
            } else if (todo.reminderTime != null && todo.reminderTime!! > System.currentTimeMillis()) {
                // Reschedule reminder if todo is uncompleted and has a future reminder
                context?.let { ctx ->
                    ReminderWorker.scheduleReminder(ctx, todo.id, todo.reminderTime!!)
                }
            }
        }
    }
    
    fun deleteTodo(todo: Todo) {
        viewModelScope.launch {
            // Cancel reminder before deleting
            context?.let { ctx ->
                ReminderWorker.cancelReminder(ctx, todo.id)
            }
            repository.deleteTodo(todo)
        }
    }
    
    fun deleteCompletedTodos() {
        viewModelScope.launch {
            repository.deleteCompletedTodos()
        }
    }
    
    fun importKekaObjectives() {
        // This will be handled by MainActivity to navigate to KekaGoalsScreen
        // or trigger the import action
    }
}

