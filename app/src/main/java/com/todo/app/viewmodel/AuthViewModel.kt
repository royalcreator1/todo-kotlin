package com.todo.app.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.todo.app.data.auth.AuthRepository
import com.todo.app.data.auth.MicrosoftAuthHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val errorMessage: String? = null,
    val email: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val microsoftAuthHelper: MicrosoftAuthHelper
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
    
    init {
        checkAuthStatus()
    }
    
    private fun checkAuthStatus() {
        viewModelScope.launch {
            val isLoggedIn = authRepository.isLoggedIn() || authRepository.isGuestMode()
            _uiState.value = _uiState.value.copy(
                isAuthenticated = isLoggedIn,
                email = null // Get email from secure storage if needed
            )
        }
    }
    
    fun loginAsGuest() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            authRepository.loginAsGuest()
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                isAuthenticated = true,
                email = "Guest"
            )
        }
    }
    
    fun loginWithEmailPassword(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            val result = authRepository.loginWithEmailPassword(email, password)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = true,
                        email = email
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = false,
                        errorMessage = exception.message ?: "Login failed"
                    )
                }
            )
        }
    }
    
    fun loginWithMicrosoft(activity: Activity) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            val msResult = microsoftAuthHelper.signIn(activity)
            msResult.fold(
                onSuccess = { authResult ->
                    val token = authResult.accessToken
                    val email = authResult.account?.username
                    
                    // Use Microsoft token to authenticate with Keka
                    val kekaResult = authRepository.loginWithMicrosoftToken(token)
                    kekaResult.fold(
                        onSuccess = {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                isAuthenticated = true,
                                email = email,
                                errorMessage = null
                            )
                        },
                        onFailure = { exception ->
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                isAuthenticated = false,
                                errorMessage = exception.message ?: "Keka authentication failed"
                            )
                        }
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = false,
                        errorMessage = exception.message ?: "Microsoft sign-in failed"
                    )
                }
            )
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            microsoftAuthHelper.signOut()
            _uiState.value = AuthUiState()
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

