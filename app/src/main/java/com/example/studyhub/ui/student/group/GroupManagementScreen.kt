package com.example.studyhub.ui.student.group

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyhub.models.StudyGroup
import com.example.studyhub.models.Course

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupManagementScreen(
    onNavigateBack: () -> Unit,
    viewModel: GroupManagementViewModel = viewModel()
) {
    val groups by viewModel.groups.collectAsStateWithLifecycle()
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var editingGroup by remember {
        mutableStateOf<StudyGroup?>(null)
    }

    var deletingGroup by remember {
        mutableStateOf<StudyGroup?>(null)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Study Groups") },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text("Back")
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
            Button(
                onClick = { editingGroup = StudyGroup() },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create Study Group")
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
                Text("You have no study groups yet.")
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
                            Text("Capacity: ${group.capacity}")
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
                        }
                    }
                }
            }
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
