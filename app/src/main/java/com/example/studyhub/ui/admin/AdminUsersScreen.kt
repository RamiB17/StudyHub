package com.example.studyhub.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyhub.models.User
import com.example.studyhub.models.UserRole
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersScreen(
    onNavigateBack: () -> Unit,
    viewModel: AdminUsersViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var deletingUserId by remember { mutableStateOf<String?>(null) }
    var updatingUserId by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Users") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        when (val state = uiState) {
            AdminHomeUiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is AdminHomeUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = "Error: ${state.message}")
                    Button(onClick = viewModel::fetchUsers) {
                        Text("Retry")
                    }
                }
            }

            is AdminHomeUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Users",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (state.users.isEmpty()) {
                        item {
                            Text("No users found")
                        }
                    }
                    error?.let { message ->
                        item {
                            Text(
                                text = message,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    items(state.users, key = User::id) { user ->
                        UserCard(
                            user = user,
                            isDeleting = deletingUserId == user.id,
                            isUpdating = updatingUserId == user.id,
                            onDelete = {
                                if (deletingUserId == null && updatingUserId == null) {
                                    deletingUserId = user.id
                                    error = null
                                    scope.launch {
                                        viewModel.deleteUser(user.id)
                                            .onFailure {
                                                error = it.message ?: "Unable to delete user"
                                            }
                                        deletingUserId = null
                                    }
                                }
                            },
                            onSetEnabled = {
                                if (deletingUserId == null && updatingUserId == null) {
                                    updatingUserId = user.id
                                    error = null
                                    scope.launch {
                                        viewModel.setUserEnabled(user.id, !user.isEnabled)
                                            .onFailure {
                                                error = it.message ?: "Unable to update user status"
                                            }
                                        updatingUserId = null
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UserCard(
    user: User,
    isDeleting: Boolean = false,
    isUpdating: Boolean = false,
    modifier: Modifier = Modifier,
    onDelete: () -> Unit,
    onSetEnabled: () -> Unit
) {
    val role = when (user.role) {
        UserRole.ADMIN -> "Admin"
        UserRole.GROUP_LEADER -> "Study group leader"
        UserRole.STUDENT -> "Student"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${user.username} (${user.studentNumber.takeIf { it.isNotEmpty() } ?: "N/A"})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = user.email,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = when (user.role) {
                    UserRole.ADMIN -> MaterialTheme.colorScheme.tertiaryContainer
                    UserRole.STUDENT -> MaterialTheme.colorScheme.primaryContainer
                    UserRole.GROUP_LEADER -> MaterialTheme.colorScheme.secondaryContainer
                }
            ) {
                Text(
                    text = role,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = onDelete,
                    enabled = !isDeleting && !isUpdating
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator()
                    } else {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete user"
                        )
                    }
                }
                Button(
                    onClick = onSetEnabled,
                    enabled = !isDeleting && !isUpdating
                ) {
                    if (isUpdating) {
                        CircularProgressIndicator()
                    } else {
                        Text(if (user.isEnabled) "Disable" else "Enable")
                    }
                }
            }
        }
    }
}
