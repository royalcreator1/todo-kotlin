package com.todo.app.repository

import com.todo.app.data.TodoDao
import com.todo.app.domain.Todo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TodoRepository(private val todoDao: TodoDao) {
    fun getAllTodos(): Flow<List<Todo>> = todoDao.getAllTodos().map { entities ->
        entities.map { Todo.fromEntity(it) }
    }
    
    fun getPendingTodos(): Flow<List<Todo>> = todoDao.getPendingTodos().map { entities ->
        entities.map { Todo.fromEntity(it) }
    }
    
    fun getCompletedTodos(): Flow<List<Todo>> = todoDao.getCompletedTodos().map { entities ->
        entities.map { Todo.fromEntity(it) }
    }
    
    suspend fun getTodoById(id: Long): Todo? {
        return todoDao.getTodoById(id)?.let { Todo.fromEntity(it) }
    }
    
    suspend fun insertTodo(todo: Todo): Long {
        return todoDao.insertTodo(todo.toEntity())
    }
    
    suspend fun updateTodo(todo: Todo) {
        todoDao.updateTodo(todo.toEntity())
    }
    
    suspend fun deleteTodo(todo: Todo) {
        todoDao.deleteTodo(todo.toEntity())
    }
    
    suspend fun deleteCompletedTodos() {
        todoDao.deleteCompletedTodos()
    }
}

