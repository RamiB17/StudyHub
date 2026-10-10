package com.example.studyhub.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.studyhub.models.UserRole

@Composable
fun AdminHomeScreen(
    viewModel: AdminHomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                is AdminHomeUiState.Loading -> {
                    CircularProgressIndicator()
                }

                is AdminHomeUiState.Error -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Error: ${state.message}")
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.fetchUsers() }) {
                            Text("Retry")
                        }
                    }
                }

                is AdminHomeUiState.Success -> {
                    Text("Welcome admin. Here is a list of students")
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)

                    ) {
                        item {
                            Text(text = "Welcome admin! You are logged in as \"admin\".")
                            Text("List of users")
                        }

                        if (state.users.isEmpty()) {
                            item {
                                Text("No users found")
                            }
                        }
                        items(state.users) { user ->
                            var role = "Student"

                            if (user.role == UserRole.ADMIN) {
                                role = "Admin"
                            } else if (user.role == UserRole.GROUP_LEADER) {
                                role = "Study group leader"
                            }

                            Column(
                                modifier = Modifier.padding(bottom = 16.dp)
                            ) {
                                Text("Name: ${user.name}")
                                Text("Student number ${user.studentNumber}")
                                Text("Email ${user.email}")
                                Text("Role ${user.role}")
                            }

                            }
                        }
                    }
                }
            }
    }
}