package com.todo.app.data.keka

import com.todo.app.data.auth.SecureStorage
import com.todo.app.data.keka.models.KekaGoal
import com.todo.app.data.keka.models.KekaGoalsResponse
import android.content.Context

class KekaGoalsRepository(private val context: Context) {
    private val apiService = KekaApiClient.apiService
    private val secureStorage = SecureStorage(context)
    
    suspend fun getGoals(): Result<List<KekaGoal>> {
        return try {
            val token = secureStorage.getAuthToken()
            if (token == null) {
                return Result.failure(Exception("Please log in to import objectives from Keka. Guest mode doesn't support Keka integration."))
            }
            
            val response = apiService.getGoals("Bearer $token")
            if (response.isSuccessful && response.body() != null) {
                val goalsResponse = response.body()!!
                val goals = goalsResponse.data ?: emptyList()
                Result.success(goals)
            } else {
                Result.failure(Exception("Failed to fetch goals: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getObjectives(): Result<List<KekaGoal>> {
        return try {
            val token = secureStorage.getAuthToken()
            if (token == null) {
                return Result.failure(Exception("Please log in to import objectives from Keka. Guest mode doesn't support Keka integration."))
            }
            
            val response = apiService.getObjectives("Bearer $token")
            if (response.isSuccessful && response.body() != null) {
                val goalsResponse = response.body()!!
                val goals = goalsResponse.data ?: emptyList()
                Result.success(goals)
            } else {
                Result.failure(Exception("Failed to fetch objectives: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

