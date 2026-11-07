package com.example.studyhub.ui.student

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyhub.data.FirebaseAuthRepository
import com.example.studyhub.ui.UserUiState
import com.example.studyhub.ui.UserViewModel

@Composable
fun HomeScreen(
    userId: String,
    viewModel: UserViewModel = viewModel(),
    onSignOut: () -> Unit,
    onNavigateToCreateCourse: () -> Unit,
    authRepository: FirebaseAuthRepository = FirebaseAuthRepository()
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
                Text("Welcome ${user.username} ! You are logged in as `${user.role.name}`.")
                Scaffold { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Home",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Welcome admin!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = onNavigateToCreateCourse,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Create Course")
                        }
                        Button(
                            onClick = {
                                authRepository.signOut()
                                onSignOut()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Sign out")
                        }

                        CourseListComponent(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            onCourseClick = {
                                //TODO: open the course to see the details and options to edit or delete the course
                            }
                        )
                    }
                }
            }
        }

    }
}