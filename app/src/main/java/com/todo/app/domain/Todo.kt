package com.todo.app.domain

data class Todo(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val reminderTime: Long? = null,
    val priority: Int = 0
) {
    fun toEntity() = com.todo.app.data.TodoEntity(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        createdAt = createdAt,
        reminderTime = reminderTime,
        priority = priority
    )
    
    companion object {
        fun fromEntity(entity: com.todo.app.data.TodoEntity) = Todo(
            id = entity.id,
            title = entity.title,
            description = entity.description,
            isCompleted = entity.isCompleted,
            createdAt = entity.createdAt,
            reminderTime = entity.reminderTime,
            priority = entity.priority
        )
    }
}

