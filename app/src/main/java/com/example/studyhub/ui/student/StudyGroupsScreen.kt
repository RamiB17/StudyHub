package com.example.studyhub.ui.student

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    val studyGroupDetails by viewModel.studyGroupDetails.collectAsStateWithLifecycle()
    val studyGroupDetailsLoading by viewModel.studyGroupDetailsLoading.collectAsStateWithLifecycle()
    val studyGroupDetailsError by viewModel.studyGroupDetailsError.collectAsStateWithLifecycle()
    var selectedGroupId by remember { mutableStateOf<String?>(null) }
    var groupPendingLeaveId by remember { mutableStateOf<String?>(null) }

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
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !studyGroupDetailsLoading) {
                                selectedGroupId = group.id
                                viewModel.loadStudyGroupDetails(group.id)
                            }
                    ) {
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

                                group.memberCount >= group.capacity -> {
                                    Text(
                                        text = "Group is full",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.error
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

            selectedGroupId?.let { groupId ->
                val details = studyGroupDetails?.takeIf { it.group.id == groupId }

                AlertDialog(
                    onDismissRequest = {
                        selectedGroupId = null
                        groupPendingLeaveId = null
                    },
                    title = { Text(details?.group?.name ?: "Study Group Details") },
                    text = {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 400.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (studyGroupDetailsLoading) {
                                item {
                                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                }
                            }
                            if (studyGroupDetailsError.isNotBlank()) {
                                item {
                                    Text(
                                        studyGroupDetailsError,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            details?.let { groupDetails ->
                                val group = groupDetails.group
                                item { Text("${group.courseCode} - ${group.courseTitle}") }
                                item { Text("Category: ${group.categoryName}") }
                                item { Text(group.description) }
                                item { Text("Meeting: ${group.meetingDetails}") }
                                item { Text("Members: ${group.memberIds.size} / ${group.capacity}") }
                                item {
                                    Text(if (group.active) "Status: Active" else "Status: Inactive")
                                }
                                if (groupDetails.canViewMembers) {
                                    item { Text("Members:") }
                                    if (groupDetails.members.isEmpty()) {
                                        item { Text("- No members yet.") }
                                    }
                                    items(groupDetails.members, key = { it.id }) { member ->
                                        Text("- " + member.username.ifBlank { member.id })
                                    }
                                } else {
                                    item { Text("Only group members can see the member list.") }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                selectedGroupId = null
                                groupPendingLeaveId = null
                            }
                        ) {
                            Text("Close")
                        }
                    },
                    dismissButton = {
                        details?.takeIf { userId in it.group.memberIds }?.let { groupDetails ->
                            TextButton(
                                onClick = { groupPendingLeaveId = groupDetails.group.id },
                                enabled = !reqBusy && !studyGroupDetailsLoading
                            ) {
                                Text("Leave group")
                            }
                        }
                    }
                )

                groupPendingLeaveId?.let { groupId ->
                    val groupName = details?.group?.name ?: "this study group"
                    AlertDialog(
                        onDismissRequest = {
                            if (!reqBusy) groupPendingLeaveId = null
                        },
                        title = { Text("Leave study group?") },
                        text = { Text("Are you sure you want to leave $groupName?") },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    viewModel.leaveStudyGroup(groupId)
                                    groupPendingLeaveId = null
                                    selectedGroupId = null
                                },
                                enabled = !reqBusy
                            ) {
                                Text("Leave")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { groupPendingLeaveId = null },
                                enabled = !reqBusy
                            ) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }
        }
    }
}
