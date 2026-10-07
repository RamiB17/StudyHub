package com.example.studyhub.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyhub.ui.UserUiState
import com.example.studyhub.ui.UserViewModel

@Composable
fun HomeScreen(
    userId: String,
    viewModel: UserViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(userId) {
        viewModel.loadUser(userId)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when (val state = uiState) {
            is UserUiState.Loading -> {
                CircularProgressIndicator()
            }

            is UserUiState.Error -> {
                Button(onClick = { viewModel.loadUser(userId) }) {
                    Text("Error: ${state.message}. Retry?")
                }
            }

            is UserUiState.Success -> {
                val user = state.user

                if (user.role.name == "ADMIN") {
                    AdminHomeScreen(user)
                } else {
                    Text("Welcome ${user.name} ! You are logged in as `${user.role.name}`.")
                }
            }
        }

    }
}