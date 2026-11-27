package com.example.studyhub.ui.student

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyhub.ui.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyGroupsScreen(
    userId: String,
    isGroupLeader: Boolean,
    onManageGroups: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: UserViewModel = viewModel()
) {
    val search by viewModel.searchTextNow.collectAsStateWithLifecycle()
    val groups by viewModel.groupsNow.collectAsStateWithLifecycle()
    val searchError by viewModel.searchError.collectAsStateWithLifecycle()
    val membershipRequests by viewModel.membershipRequests.collectAsStateWithLifecycle()
    val membershipError by viewModel.membershipRequestError.collectAsStateWithLifecycle()
    val reqBusy by viewModel.isMembershipRequestBusy.collectAsStateWithLifecycle()

    LaunchedEffect(userId) {
        viewModel.loadStudyGroups()
        viewModel.loadMembershipRequests()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study Groups") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.loadMembershipRequests() },
                        enabled = !reqBusy && membershipRequests.isNotEmpty()
                    ) {
                        Text("Refresh")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isGroupLeader) {
                Button(
                    onClick = onManageGroups,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Manage My Study Groups")
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { viewModel.updateInSearch(it) },
                label = { Text("Search course code, title, or category") },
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

            if (searchError.isNotEmpty()) {
                Text(
                    text = searchError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (membershipError.isNotEmpty()) {
                Text(
                    text = membershipError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = matches,
                    key = { group -> "group-${group.id}" }
                ) { group ->
                    val savedRequest = membershipRequests.find { request ->
                        request.groupId == group.id
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = group.name,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = group.title,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = "${group.code} · ${group.fieldName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            HorizontalDivider()
                            when {
                                group.leaderId == userId -> {
                                    Text(
                                        text = "Your group",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                savedRequest != null -> {
                                    Text(
                                        text = "Request status: ${savedRequest.status}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                else -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Button(
                                            onClick = { viewModel.sendRequest(group.id) },
                                            enabled = !reqBusy
                                        ) {
                                            Text("Request to join")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
