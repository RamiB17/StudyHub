package com.example.studyhub.ui.student.group

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.studyhub.models.Course
import com.example.studyhub.models.StudyGroup

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupManagementScreen(
    onNavigateBack: () -> Unit,
    isAdmin: Boolean = false,
    viewModel: GroupManagementViewModel = viewModel()
) {
    val groups by viewModel.groups.collectAsStateWithLifecycle()
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val membershipRequests by viewModel.membershipRequests.collectAsStateWithLifecycle()
    val membershipLoading by viewModel.membershipLoading.collectAsStateWithLifecycle()
    val membershipError by viewModel.membershipError.collectAsStateWithLifecycle()

    var editingGroup by remember {
        mutableStateOf<StudyGroup?>(null)
    }

    var deletingGroup by remember {
        mutableStateOf<StudyGroup?>(null)
    }
    var membershipGroupId by remember { mutableStateOf<String?>(null) }
    var memberPendingRemovalId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isAdmin) {
        viewModel.loadGroups(isAdmin)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isAdmin) "Student Groups" else "My Study Groups") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.loadGroups() },
                        enabled = !loading
                    ) {
                        Text("Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!isAdmin) {
                Button(
                    onClick = { editingGroup = StudyGroup() },
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Create Study Group")
                }
            }

            if (loading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (error.isNotBlank()) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (groups.isEmpty() && !loading) {
                Text(
                    if (isAdmin) "There are no student groups yet."
                    else "You have no study groups yet."
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(groups, key = { it.id }) { group ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                group.name,
                                style = MaterialTheme.typography.titleLarge
                            )

                            Text("${group.courseCode} - ${group.courseTitle}")
                            Text(group.description)
                            Text("Meeting: ${group.meetingDetails}")
                            Text("Members: ${group.memberIds.size} / ${group.capacity}")
                            Text(
                                if (group.active) "Status: Active"
                                else "Status: Inactive"
                            )

                            Row {
                                TextButton(
                                    onClick = { editingGroup = group },
                                    enabled = !loading
                                ) {
                                    Text("Edit")
                                }

                                TextButton(
                                    onClick = {
                                        viewModel.setGroupActive(
                                            group.id,
                                            !group.active
                                        )
                                    },
                                    enabled = !loading
                                ) {
                                    Text(
                                        if (group.active) "Deactivate"
                                        else "Activate"
                                    )
                                }

                                TextButton(
                                    onClick = { deletingGroup = group },
                                    enabled = !loading
                                ) {
                                    Text("Delete")
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    memberPendingRemovalId = null
                                    viewModel.loadMembership(group.id)
                                    membershipGroupId = group.id
                                },
                                enabled = !loading
                            ) {
                                Text("Members and Requests")
                            }
                        }
                    }
                }
            }
        }
    }

    groups.find { it.id == membershipGroupId }?.let { group ->
        val pending = membershipRequests.filter { it.status == "pending" }
        val namesById = membershipRequests.associate { it.studentId to it.student.username }
        val full = group.memberIds.size >= group.capacity

        AlertDialog(
            onDismissRequest = {
                if (!membershipLoading) {
                    membershipGroupId = null
                    memberPendingRemovalId = null
                }
            },
            title = { Text(group.name) },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (membershipLoading) {
                        item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    }
                    if (membershipError.isNotBlank()) {
                        item { Text(membershipError, color = MaterialTheme.colorScheme.error) }
                    }

                    item { Text("Members: ${group.memberIds.size} / ${group.capacity}") }
                    if (group.memberIds.isEmpty()) {
                        item { Text("No members yet.") }
                    }
                    items(group.memberIds) { memberId ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                namesById[memberId].orEmpty().ifBlank { memberId },
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { memberPendingRemovalId = memberId },
                                enabled = !membershipLoading
                            ) {
                                Text("Remove")
                            }
                        }
                    }

                    item { Text("Pending requests") }
                    if (full) {
                        item { Text("This group is full.") }
                    }
                    if (pending.isEmpty() && !membershipLoading && membershipError.isBlank()) {
                        item { Text("No pending requests.") }
                    }
                    items(pending, key = { it.studentId }) { request ->
                        Column {
                            Text(request.student.username.ifBlank { request.studentId })
                            Row {
                                TextButton(
                                    onClick = {
                                        viewModel.decideMembership(
                                            group.id,
                                            request.studentId,
                                            true
                                        )
                                    },
                                    enabled = !membershipLoading && !full
                                ) {
                                    Text("Accept")
                                }
                                TextButton(
                                    onClick = {
                                        viewModel.decideMembership(
                                            group.id,
                                            request.studentId,
                                            false
                                        )
                                    },
                                    enabled = !membershipLoading
                                ) {
                                    Text("Reject")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        membershipGroupId = null
                        memberPendingRemovalId = null
                    },
                    enabled = !membershipLoading
                ) {
                    Text("Close")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.loadMembership(group.id) },
                    enabled = !membershipLoading
                ) {
                    Text("Refresh")
                }
            }
        )

        memberPendingRemovalId?.let { studentId ->
            val memberName = namesById[studentId].orEmpty().ifBlank { studentId }
            AlertDialog(
                onDismissRequest = {
                    if (!membershipLoading) memberPendingRemovalId = null
                },
                title = { Text("Remove group member?") },
                text = {
                    Text("Remove $memberName from ${group.name}?")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.removeMember(group.id, studentId)
                            memberPendingRemovalId = null
                        },
                        enabled = !membershipLoading
                    ) {
                        Text("Remove")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { memberPendingRemovalId = null },
                        enabled = !membershipLoading
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }

    editingGroup?.let { group ->
        GroupFormDialog(
            group = group,
            courses = courses,
            onDismiss = { editingGroup = null },
            onSave = { updatedGroup ->
                if (group.id.isBlank()) {
                    viewModel.createGroup(updatedGroup)
                } else {
                    viewModel.updateGroup(updatedGroup)
                }

                editingGroup = null
            }
        )
    }

    deletingGroup?.let { group ->
        AlertDialog(
            onDismissRequest = { deletingGroup = null },
            title = { Text("Delete Study Group") },
            text = {
                Text("Are you sure you want to delete ${group.name}?")
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteGroup(group.id)
                    deletingGroup = null
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingGroup = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupFormDialog(
    group: StudyGroup,
    courses: List<Course>,
    onDismiss: () -> Unit,
    onSave: (StudyGroup) -> Unit
) {
    var name by remember { mutableStateOf(group.name) }
    var description by remember { mutableStateOf(group.description) }
    var meeting by remember { mutableStateOf(group.meetingDetails) }
    var capacity by remember {
        mutableStateOf(
            if (group.capacity > 0) group.capacity.toString() else ""
        )
    }

    var selectedCourse by remember {
        mutableStateOf(courses.find { it.id == group.courseId })
    }

    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (group.id.isBlank()) "Create Study Group"
                else "Edit Study Group"
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Group name") }
                    )
                }

                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") }
                    )
                }

                item {
                    Box {
                        OutlinedButton(
                            onClick = { expanded = true },
                            enabled = group.id.isBlank()
                        ) {
                            Text(
                                selectedCourse?.code
                                    ?: group.courseCode.ifBlank {
                                        "Select course"
                                    }
                            )
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            courses.forEach { course ->
                                DropdownMenuItem(
                                    text = {
                                        Text("${course.code} - ${course.title}")
                                    },
                                    onClick = {
                                        selectedCourse = course
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = meeting,
                        onValueChange = { meeting = it },
                        label = { Text("Meeting details") }
                    )
                }

                item {
                    OutlinedTextField(
                        value = capacity,
                        onValueChange = { capacity = it },
                        label = { Text("Maximum capacity") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() &&
                        (capacity.toIntOrNull() ?: 0) > 0 &&
                        (selectedCourse != null || group.courseId.isNotBlank()),
                onClick = {
                    val course = selectedCourse

                    onSave(
                        group.copy(
                            name = name.trim(),
                            description = description.trim(),
                            meetingDetails = meeting.trim(),
                            capacity = capacity.toIntOrNull() ?: 0,
                            courseId = course?.id ?: group.courseId,
                            courseTitle = course?.title ?: group.courseTitle,
                            courseCode = course?.code ?: group.courseCode,
                            categoryName = course?.category?.name
                                ?: group.categoryName
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
