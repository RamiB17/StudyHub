package com.example.studyhub.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyhub.data.FirebaseAuthRepository
import com.example.studyhub.models.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AdminHomeUiState {
    object Loading : AdminHomeUiState
    data class Success(val users: List<User>) : AdminHomeUiState
    data class Error(val message: String) : AdminHomeUiState
}

class AdminUsersViewModel(
    private val repository: FirebaseAuthRepository = FirebaseAuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<AdminHomeUiState>(AdminHomeUiState.Loading)
    val uiState: StateFlow<AdminHomeUiState> = _uiState.asStateFlow()

    init {
        fetchUsers()
    }

    fun fetchUsers() {
        viewModelScope.launch {
            _uiState.value = AdminHomeUiState.Loading
            repository.getListOfUsers()
                .onSuccess { users ->
                    _uiState.value = AdminHomeUiState.Success(users)
                }
                .onFailure { error ->
                    _uiState.value = AdminHomeUiState.Error(
                        error.message ?: "Failed to load users"
                    )
                }
        }
    }
}