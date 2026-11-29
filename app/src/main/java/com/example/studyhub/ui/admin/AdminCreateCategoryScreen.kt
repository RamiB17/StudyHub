package com.example.studyhub.ui.admin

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
import com.example.studyhub.validation.MAX_CATEGORY_DESCRIPTION_LENGTH
import com.example.studyhub.validation.MAX_CATEGORY_NAME_LENGTH
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCreateCategoryScreen(
    onNavigateBack: () -> Unit,
    category: Category? = null,
    onCreateCategory: (name: String, description: String) -> Unit = { _, _ -> },
    onUpdateCategory: (category: Category) -> Unit = {},
    repository: FirebaseModelRepository = remember { FirebaseModelRepository() }
) {
    val isEditMode = category != null
    var name by remember(category) { mutableStateOf(category?.name.orEmpty()) }
    var description by remember(category) { mutableStateOf(category?.description.orEmpty()) }
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf(false) }
    var descriptionError by remember { mutableStateOf(false) }
    var nameFocused by remember { mutableStateOf(false) }
    var descriptionFocused by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit category" else "Create category") },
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
                value = name,
                onValueChange = {
                    name = it
                    nameError = false
                },
                label = { Text("Name") },
                singleLine = true,
                enabled = !isLoading,
                isError = nameError,
                supportingText = {
                    if (nameError) {
                        Text(
                            if (name.isBlank()) "Name cannot be empty"
                            else "Name must be $MAX_CATEGORY_NAME_LENGTH characters or fewer"
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            nameFocused = true
                        } else if (nameFocused) {
                            nameError =
                                name.isBlank() || name.trim().length > MAX_CATEGORY_NAME_LENGTH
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
                minLines = 4,
                enabled = !isLoading,
                isError = descriptionError,
                supportingText = {
                    if (descriptionError) {
                        Text(
                            if (description.isBlank()) "Description cannot be empty"
                            else "Description must be $MAX_CATEGORY_DESCRIPTION_LENGTH characters or fewer"
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            descriptionFocused = true
                        } else if (descriptionFocused) {
                            descriptionError =
                                description.isBlank() ||
                                        description.trim().length > MAX_CATEGORY_DESCRIPTION_LENGTH
                        }
                    }
            )
            Button(
                enabled = !isLoading,
                onClick = {
                    nameError =
                        name.isBlank() || name.trim().length > MAX_CATEGORY_NAME_LENGTH
                    descriptionError =
                        description.isBlank() ||
                                description.trim().length > MAX_CATEGORY_DESCRIPTION_LENGTH

                    if (!nameError && !descriptionError) {
                        error = null
                        isLoading = true
                        scope.launch {
                            val savedCategory = Category(
                                id = category?.id ?: "0",
                                name = name.trim(),
                                description = description.trim()
                            )
                            val result = if (isEditMode) {
                                repository.updateCategory(savedCategory)
                            } else {
                                repository.createCategory(savedCategory)
                            }

                            result
                                .onSuccess {
                                    if (isEditMode) {
                                        onUpdateCategory(savedCategory)
                                    } else {
                                        onCreateCategory(
                                            savedCategory.name,
                                            savedCategory.description
                                        )
                                    }
                                }
                                .onFailure {
                                    error =
                                        it.message
                                            ?: "Unable to create category"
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
                    Text(if (isEditMode) "Save changes" else "Create category")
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
