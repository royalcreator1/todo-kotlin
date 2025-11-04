package com.todo.app.util

import android.content.Context
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.todo.app.data.TodoDatabase
import com.todo.app.repository.TodoRepository
import kotlinx.coroutines.runBlocking
import java.util.concurrent.TimeUnit

class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val todoId = inputData.getLong("todo_id", -1)
        if (todoId == -1L) return Result.failure()
        
        val database = TodoDatabase.getDatabase(applicationContext)
        val repository = TodoRepository(database.todoDao())
        
        return runBlocking {
            repository.getTodoById(todoId)?.let { todo ->
                if (!todo.isCompleted) {
                    NotificationHelper.showNotification(
                        applicationContext,
                        todo.id,
                        todo.title,
                        todo.description
                    )
                    Result.success()
                } else {
                    Result.success()
                }
            } ?: Result.failure()
        }
    }
    
    companion object {
        fun scheduleReminder(context: Context, todoId: Long, reminderTime: Long) {
            val delay = reminderTime - System.currentTimeMillis()
            if (delay > 0) {
                // Cancel any existing reminder for this todo
                cancelReminder(context, todoId)
                
                val workRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .setInputData(androidx.work.Data.Builder().putLong("todo_id", todoId).build())
                    .addTag("todo_reminder_$todoId")
                    .build()
                
                WorkManager.getInstance(context).enqueue(workRequest)
            }
        }
        
        fun cancelReminder(context: Context, todoId: Long) {
            WorkManager.getInstance(context).cancelAllWorkByTag("todo_reminder_$todoId")
        }
    }
}

