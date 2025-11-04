package com.todo.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.todo.app.data.TodoDatabase
import com.todo.app.data.auth.AuthRepository
import com.todo.app.data.auth.MicrosoftAuthHelper
import com.todo.app.data.keka.KekaGoalsRepository
import com.todo.app.repository.TodoRepository
import com.todo.app.ui.screens.*
import com.todo.app.ui.theme.TodoAppTheme
import com.todo.app.util.NotificationHelper
import com.todo.app.viewmodel.AuthViewModel
import com.todo.app.viewmodel.TodoViewModel

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        // Permission result handled
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Create notification channel
        NotificationHelper.createNotificationChannel(this)
        
        // Request notification permission on Android 13+ (API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        
        setContent {
            TodoAppTheme {
                var showLogin by remember { mutableStateOf(false) }
                var showKekaGoals by remember { mutableStateOf(false) }
                
                // Initialize repositories
                val authRepository = remember { AuthRepository(this@MainActivity) }
                val microsoftAuthHelper = remember { MicrosoftAuthHelper(this@MainActivity) }
                val goalsRepository = remember { KekaGoalsRepository(this@MainActivity) }
                
                // Check authentication status
                LaunchedEffect(Unit) {
                    val isAuthenticated = authRepository.isLoggedIn() || authRepository.isGuestMode()
                    showLogin = !isAuthenticated
                }
                
                when {
                    showLogin -> {
                        LoginScreen(
                            onLoginSuccess = { showLogin = false },
                            authRepository = authRepository,
                            microsoftAuthHelper = microsoftAuthHelper
                        )
                    }
                    showKekaGoals -> {
                        KekaGoalsScreen(
                            goalsRepository = goalsRepository,
                            onBack = { showKekaGoals = false }
                        )
                    }
                    else -> {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            val database = TodoDatabase.getDatabase(this)
                            val repository = TodoRepository(database.todoDao())
                            val viewModel: TodoViewModel = viewModel(
                                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                                        @Suppress("UNCHECKED_CAST")
                                        return TodoViewModel(repository, this@MainActivity) as T
                                    }
                                }
                            )
                            
                            // Intercept import action
                            TodoScreen(
                                viewModel = viewModel,
                                onImportObjectives = { showKekaGoals = true }
                            )
                        }
                    }
                }
            }
        }
    }
}

