package com.todo.app.data.auth

import android.content.Context
import com.todo.app.data.keka.KekaApiClient
import com.todo.app.data.keka.models.KekaAuthResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AuthRepository(private val context: Context) {
    private val apiService = KekaApiClient.apiService
    val secureStorage = SecureStorage(context)
    
    suspend fun loginWithEmailPassword(email: String, password: String): Result<KekaAuthResponse> {
        return try {
            val response = apiService.login(email, password)
            if (response.isSuccessful && response.body() != null) {
                val authResponse = response.body()!!
                secureStorage.saveAuthToken(authResponse.accessToken)
                secureStorage.saveRefreshToken(authResponse.refreshToken)
                secureStorage.saveUserEmail(email)
                Result.success(authResponse)
            } else {
                Result.failure(Exception("Login failed: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun loginWithMicrosoftToken(microsoftToken: String): Result<KekaAuthResponse> {
        return try {
            // Use Microsoft token to authenticate with Keka
            // This might require a different endpoint or token exchange
            val response = apiService.login(microsoftToken, "") // Adjust based on Keka API
            if (response.isSuccessful && response.body() != null) {
                val authResponse = response.body()!!
                secureStorage.saveAuthToken(authResponse.accessToken)
                secureStorage.saveRefreshToken(authResponse.refreshToken)
                Result.success(authResponse)
            } else {
                Result.failure(Exception("Microsoft login failed: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getAuthToken(): String? {
        return secureStorage.getAuthToken()
    }
    
    suspend fun isLoggedIn(): Boolean {
        return secureStorage.getAuthToken() != null
    }
    
    suspend fun loginAsGuest() {
        // Mark as guest user - no token needed, just a flag
        secureStorage.saveUserEmail("guest@todo.app")
    }
    
    suspend fun isGuestMode(): Boolean {
        val email = secureStorage.getUserEmail()
        return email == "guest@todo.app" && secureStorage.getAuthToken() == null
    }
    
    suspend fun logout() {
        secureStorage.clearAuthData()
    }
    
    suspend fun refreshAuthToken(): Result<String> {
        return try {
            val refreshToken = secureStorage.getRefreshToken()
            if (refreshToken != null) {
                val response = apiService.refreshToken(refreshToken)
                if (response.isSuccessful && response.body() != null) {
                    val authResponse = response.body()!!
                    secureStorage.saveAuthToken(authResponse.accessToken)
                    secureStorage.saveRefreshToken(authResponse.refreshToken)
                    Result.success(authResponse.accessToken)
                } else {
                    Result.failure(Exception("Token refresh failed"))
                }
            } else {
                Result.failure(Exception("No refresh token available"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

