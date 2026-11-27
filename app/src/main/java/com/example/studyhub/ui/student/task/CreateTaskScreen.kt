package com.example.studyhub.ui.student.task

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import com.example.studyhub.data.FirebaseModelRepository
import com.example.studyhub.models.Course
import com.example.studyhub.models.Task
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CreateTaskRoute(
    courseId: String,
    onNavigateBack: () -> Unit,
    onSaved: () -> Unit,
    repository: FirebaseModelRepository = remember { FirebaseModelRepository() }
) {
    var course by remember { mutableStateOf<Course?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(repository, courseId) {
        repository.getCourseById(courseId)
            .onSuccess { loadedCourse ->
                if (loadedCourse == null) error = "Course not found" else course = loadedCourse
            }
            .onFailure { error = it.message ?: "Unable to load course" }
    }

    when {
        error != null -> Text(error ?: "Unable to load course")
        course == null -> Text("Loading course...")
        else -> CreateTaskScreen(
            course = course!!,
            onNavigateBack = onNavigateBack,
            onSaved = onSaved,
            repository = repository
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskScreen(
    course: Course,
    task: Task? = null,
    onNavigateBack: () -> Unit,
    onSaved: () -> Unit,
    repository: FirebaseModelRepository = remember { FirebaseModelRepository() }
) {
    val editMode = task != null
    val canEditAllFields = task?.createdBy?.id == FirebaseAuth.getInstance().currentUser?.uid
    var title by remember(task) { mutableStateOf(task?.title.orEmpty()) }
    var description by remember(task) { mutableStateOf(task?.description.orEmpty()) }
    var status by remember(task) { mutableStateOf(task?.status ?: "Not Completed") }
    var dueDate by remember(task) {
        mutableStateOf(task?.let { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(it.dueDate) }
            .orEmpty())
    }
    var error by remember { mutableStateOf<String?>(null) }
    var titleError by remember { mutableStateOf(false) }
    var descriptionError by remember { mutableStateOf(false) }
    var dueDateError by remember { mutableStateOf(false) }
    var titleFocused by remember { mutableStateOf(false) }
    var descriptionFocused by remember { mutableStateOf(false) }
    var dueDateFocused by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val statuses = listOf("Completed", "Not Completed")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (editMode) "Edit Task" else "Create Task") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = false
                },
                label = { Text("Title") },
                singleLine = true,
                enabled = !saving && (!editMode || canEditAllFields),
                isError = titleError,
                supportingText = {
                    if (titleError) {
                        Text("Title cannot be empty")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            titleFocused = true
                        } else if (titleFocused) {
                            titleError = title.isBlank()
                        }
                    }
            )
            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                    descriptionError = false
                },
                label = { Text("Description") },
                enabled = !saving && (!editMode || canEditAllFields),
                isError = descriptionError,
                supportingText = {
                    if (descriptionError) {
                        Text("Description cannot be empty")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            descriptionFocused = true
                        } else if (descriptionFocused) {
                            descriptionError = description.isBlank()
                        }
                    }
            )
            ExposedDropdownMenuBox(
                expanded = statusExpanded,
                onExpandedChange = { if (!saving) statusExpanded = !statusExpanded }
            ) {
                OutlinedTextField(
                    status, {}, readOnly = true, label = { Text("Status") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(statusExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, !saving)
                )
                ExposedDropdownMenu(statusExpanded, { statusExpanded = false }) {
                    statuses.forEach {
                        DropdownMenuItem(
                            text = { Text(it) },
                            onClick = { status = it; statusExpanded = false }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = dueDate,
                onValueChange = {
                    dueDate = it
                    dueDateError = false
                },
                label = { Text("Due date (yyyy-MM-dd)") },
                singleLine = true,
                enabled = !saving && (!editMode || canEditAllFields),
                isError = dueDateError,
                supportingText = {
                    if (dueDateError) {
                        Text("Enter a valid date as yyyy-MM-dd")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            dueDateFocused = true
                        } else if (dueDateFocused) {
                            dueDateError = !isValidDate(dueDate)
                        }
                    }
            )
            Button(
                enabled = !saving,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    titleError = title.isBlank()
                    descriptionError = description.isBlank()
                    dueDateError = !isValidDate(dueDate)
                    val parsedDate = parseDate(dueDate)

                    if (!titleError && !descriptionError && !dueDateError && parsedDate != null) {
                        saving = true
                        error = null
                        val saved = Task(
                            id = task?.id ?: "new",
                            course = course,
                            title = title.trim(),
                            description = description.trim(),
                            status = status,
                            dueDate = parsedDate,
                            createdBy = task?.createdBy
                        )
                        scope.launch {
                            val result = if (editMode) {
                                repository.updateTask(saved)
                            } else {
                                repository.createTask(saved)
                            }
                            result.onSuccess { onSaved() }
                                .onFailure {
                                    saving = false
                                    error = it.message ?: "Unable to save task"
                                }
                        }
                    }
                }
            ) {
                Text(if (editMode) "Save Changes" else "Create Task")
            }

            error?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

private fun parseDate(value: String): Date? {
    return try {
        SimpleDateFormat("yyyy-MM-dd", Locale.CANADA).apply {
            isLenient = false
        }.parse(value)
    } catch (_: ParseException) {
        null
    }
}

private fun isValidDate(value: String): Boolean {
    return parseDate(value) != null
}
