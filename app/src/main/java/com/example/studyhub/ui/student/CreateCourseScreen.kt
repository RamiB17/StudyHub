package com.example.studyhub.ui.student

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import com.example.studyhub.data.FirebaseModelRepository
import com.example.studyhub.models.Category
import com.example.studyhub.models.Course
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCourseScreen(
    onNavigateBack: () -> Unit,
    onCreateCourse: (course: Course) -> Unit = {},
    repository: FirebaseModelRepository = remember { FirebaseModelRepository() }
) {
    var title by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") } //TODO: not a string, but association?
    var term by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }

    var titleError by remember { mutableStateOf(false) }
    var codeError by remember { mutableStateOf(false) }
    var categoryError by remember { mutableStateOf(false) }
    var termError by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf(false) }

    var titleFocused by remember { mutableStateOf(false) }
    var codeFocused by remember { mutableStateOf(false) }
    var categoryFocused by remember { mutableStateOf(false) }
    var termFocused by remember { mutableStateOf(false) }
    var locationFocused by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Course") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = false
                },
                label = { Text("Title") },
                singleLine = true,
                enabled = !isLoading,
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
                value = code,
                onValueChange = {
                    code = it
                    codeError = false
                },
                label = { Text("Code") },
                singleLine = true,
                enabled = !isLoading,
                isError = codeError,
                supportingText = {
                    if (codeError) {
                        Text("Code cannot be empty")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            codeFocused = true
                        } else if (codeFocused) {
                            codeError = code.isBlank()
                        }
                    }
            )
            OutlinedTextField(
                value = category,
                onValueChange = {
                    category = it
                    categoryError = false
                },
                label = { Text("Category ID") },
                singleLine = true,
                enabled = !isLoading,
                isError = categoryError,
                supportingText = {
                    if (categoryError) {
                        Text("Category ID cannot be empty")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            categoryFocused = true
                        } else if (categoryFocused) {
                            categoryError = category.isBlank()
                        }
                    }
            )
            OutlinedTextField(
                value = term,
                onValueChange = {
                    term = it
                    termError = false
                },
                label = { Text("Term") },
                singleLine = true,
                enabled = !isLoading,
                isError = termError,
                supportingText = {
                    if (termError) {
                        Text("Term cannot be empty")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            termFocused = true
                        } else if (termFocused) {
                            termError = term.isBlank()
                        }
                    }
            )
            OutlinedTextField(
                value = location,
                onValueChange = {
                    location = it
                    locationError = false
                },
                label = { Text("Location") },
                singleLine = true,
                enabled = !isLoading,
                isError = locationError,
                supportingText = {
                    if (locationError) {
                        Text("Location cannot be empty")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            locationFocused = true
                        } else if (locationFocused) {
                            locationError = location.isBlank()
                        }
                    }
            )
            Button(
                enabled = !isLoading,
                onClick = {
                    titleError = title.isBlank()
                    codeError = code.isBlank()
                    categoryError = category.isBlank()
                    termError = term.isBlank()
                    locationError = location.isBlank()

                    if (!titleError && !codeError && !categoryError && !termError && !locationError) {
                        error = null
                        isLoading = true
                        scope.launch {
                            val course = Course(
                                id = "0",
                                title = title,
                                code = code,
                                category = Category(
                                    id = category,
                                    name = category,
                                    description = ""
                                ),
                                term = term,
                                location = location
                            )
                            val result = repository.createCourse(course)

                            result
                                .onSuccess {
                                    onCreateCourse(course)
                                }
                                .onFailure {
                                    error =
                                        it.message
                                            ?: "Unable to create course"
                                }
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
                    CircularProgressIndicator()
                } else {
                    Text("Create a course")
                }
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
