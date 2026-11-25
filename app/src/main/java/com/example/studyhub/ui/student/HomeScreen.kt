package com.example.studyhub.ui.student

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyhub.data.FirebaseAuthRepository
import com.example.studyhub.data.FirebaseModelRepository
import com.example.studyhub.ui.UserUiState
import com.example.studyhub.ui.UserViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.studyhub.ui.student.course.CourseListComponent
import com.example.studyhub.models.studyGroupFinder
import androidx.compose.foundation.layout.heightIn
import androidx.lifecycle.compose.collectAsStateWithLifecycle
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userId: String,
    viewModel: UserViewModel = viewModel(),
    onSignOut: () -> Unit,
    onNavigateToCreateCourse: () -> Unit,
    onCourseClick: (String) -> Unit,
    onManageGroups: () -> Unit = {},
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

                        if (user.role == com.example.studyhub.models.UserRole.GROUP_LEADER) {
                            Button(
                                onClick = onManageGroups,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Manage My Study Groups")
                            }
                        }

                        val search by viewModel.searchTextNow.collectAsStateWithLifecycle()
                        val groups by viewModel.groupsNow.collectAsStateWithLifecycle()
                        val searchError by viewModel.searchError.collectAsStateWithLifecycle()
                        val requestOfMembership by viewModel.reqNow.collectAsStateWithLifecycle()
                        val membershipError by viewModel.reqErrorNow.collectAsStateWithLifecycle()
                        val reqBusy by viewModel.reqBusyNow.collectAsStateWithLifecycle()


                        LaunchedEffect(userId) {
                            viewModel.loadStudyGroups()
                            viewModel.loadMembershipRequests()
                        }
                        OutlinedTextField(
                            value = search,
                            onValueChange = { viewModel.updateInSearch(it) },
                            label = { Text("search by course code, title, and category") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        val query = search.trim()
                        val matches = groups.filter { group ->
                            group.code.contains(
                                query,
                                ignoreCase = true
                            ) || group.fieldName.contains(
                                query,
                                ignoreCase = true
                            ) || group.title.contains(query, ignoreCase = true)
                        }

                        LazyColumn(modifier = Modifier.heightIn(max = 160.dp)) {
                            items(matches, key = {
                                it.id
                            })
                            { group ->
                                Text("${group.name} .${group.code} .${group.title} . ${group.fieldName}")
                            }
                        }

                        if (searchError.isNotEmpty()) {
                            Text(searchError)
                        }
                        if (membershipError.isNotEmpty()) {
                            Text(membershipError)
                        }

                        LazyColumn(modifier = Modifier.heightIn(max = 160.dp)) {
                            if (requestOfMembership.isNotEmpty()) {
                                item {
                                    Text("My requests")
                                    Button(
                                        onClick = { viewModel.loadMembershipRequests() },
                                        enabled = !reqBusy
                                    ) {
                                        Text("refresh Status")
                                    }
                                }
                                items(
                                    requestOfMembership,
                                    key = { request -> "request - ${request.groupId}" }) { request ->
                                    Text("${request.groupName} : ${request.status}")
                                }

                            }

                            items<studyGroupFinder>(
                                items = matches,
                                key = { group -> "group-${group.id}" }) { group ->
                                val savedReq =
                                    requestOfMembership.find { request ->
                                        request.groupId == group.id
                                    }
                                Column {
                                    Text("${group.name}_${group.code}_${group.title}_${group.fieldName}")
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
}}