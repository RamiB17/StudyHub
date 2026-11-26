package com.example.studyhub.ui.student

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyhub.data.FirebaseAuthRepository
import com.example.studyhub.models.UserRole
import com.example.studyhub.ui.UserUiState
import com.example.studyhub.ui.UserViewModel
import com.example.studyhub.ui.student.course.CourseListComponent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userId: String,
    viewModel: UserViewModel = viewModel(),
    onSignOut: () -> Unit,
    onNavigateToCreateCourse: () -> Unit,
    onCourseClick: (String) -> Unit,
    onNavigateToStudyGroups: (isGroupLeader: Boolean) -> Unit,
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
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Text("Home")
                            },
                            actions = {
                                IconButton(
                                    onClick = {
                                        authRepository.signOut()
                                        onSignOut()
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Sign out"
                                    )
                                }
                            }
                        )
                    },
                    floatingActionButton = {
                        FloatingActionButton(onClick = onNavigateToCreateCourse) {
                            Icon(Icons.Default.Add, "Create Course")
                        }
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(5.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Welcome ${user.username}!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = {
                                onNavigateToStudyGroups(user.role == UserRole.GROUP_LEADER)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Find Study Groups")
                        }

                        CourseListComponent(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            onCourseClick = { course -> onCourseClick(course.id) }
                        )
                    }
                }
            }
        }
    }
}