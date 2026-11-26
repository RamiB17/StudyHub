package com.example.studyhub.ui.student

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(5.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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

            if (searchError.isNotEmpty()) {
                Text(searchError)
            }
            if (membershipError.isNotEmpty()) {
                Text(membershipError)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (membershipRequests.isNotEmpty()) {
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
                        membershipRequests,
                        key = { request -> "request-${request.groupId}" }
                    ) { request ->
                        Text("${request.groupName} : ${request.status}")
                    }
                }

                items(
                    items = matches,
                    key = { group -> "group-${group.id}" }
                ) { group ->
                    val savedRequest = membershipRequests.find { request ->
                        request.groupId == group.id
                    }
                    Column {
                        Text("${group.name} - ${group.code} - ${group.title} - ${group.fieldName}")
                        if (savedRequest == null) {
                            Button(
                                onClick = { viewModel.sendRequest(group.id) },
                                enabled = !reqBusy
                            ) {
                                Text("Request to join")
                            }
                        } else {
                            Text("Request status: ${savedRequest.status}")
                        }
                    }
                }
            }
        }
    }
}
