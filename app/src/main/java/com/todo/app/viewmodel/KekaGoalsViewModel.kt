package com.todo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.todo.app.data.keka.KekaGoalsRepository
import com.todo.app.data.keka.models.KekaGoal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class KekaGoalsUiState(
    val goals: List<KekaGoal> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isRefreshing: Boolean = false
)

class KekaGoalsViewModel(
    private val goalsRepository: KekaGoalsRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(KekaGoalsUiState())
    val uiState: StateFlow<KekaGoalsUiState> = _uiState.asStateFlow()
    
    fun loadGoals() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            val result = goalsRepository.getGoals()
            result.fold(
                onSuccess = { goals ->
                    _uiState.value = _uiState.value.copy(
                        goals = goals,
                        isLoading = false
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Failed to load goals"
                    )
                }
            )
        }
    }
    
    fun loadObjectives() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            val result = goalsRepository.getObjectives()
            result.fold(
                onSuccess = { goals ->
                    _uiState.value = _uiState.value.copy(
                        goals = goals,
                        isLoading = false
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Failed to load objectives"
                    )
                }
            )
        }
    }
    
    fun refreshGoals() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true, errorMessage = null)
            
            val result = goalsRepository.getGoals()
            result.fold(
                onSuccess = { goals ->
                    _uiState.value = _uiState.value.copy(
                        goals = goals,
                        isRefreshing = false
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isRefreshing = false,
                        errorMessage = exception.message ?: "Failed to refresh goals"
                    )
                }
            )
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

