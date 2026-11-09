package com.example.studyhub.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import com.example.studyhub.models.Category
import kotlinx.coroutines.launch

@Composable
fun AdminEditCategoryRoute(
    categoryId: String,
    onNavigateBack: () -> Unit,
    onCategoryUpdated: () -> Unit,
    repository: FirebaseModelRepository = remember { FirebaseModelRepository() }
) {
    var category by remember(categoryId) { mutableStateOf<Category?>(null) }
    var error by remember(categoryId) { mutableStateOf<String?>(null) }

    LaunchedEffect(categoryId, repository) {
        repository.getCategoryById(categoryId)
            .onSuccess { loadedCategory ->
                category = loadedCategory
                if (loadedCategory == null) {
                    error = "Category not found"
                }
            }
            .onFailure { exception ->
                error = exception.message ?: "Unable to load category"
            }
    }

    when {
        category != null -> AdminEditCategoryScreen(
            category = category!!,
            onNavigateBack = onNavigateBack,
            onCategoryUpdated = onCategoryUpdated,
            repository = repository
        )
        error != null -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Text(text = error!!, color = MaterialTheme.colorScheme.error)
        }
        else -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminEditCategoryScreen(
    category: Category,
    onNavigateBack: () -> Unit,
    onCategoryUpdated: () -> Unit,
    repository: FirebaseModelRepository = remember { FirebaseModelRepository() }
) {
    var name by remember { mutableStateOf(category.name) }
    var description by remember { mutableStateOf(category.description) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf(false) }
    var descriptionError by remember { mutableStateOf(false) }
    var nameFocused by remember { mutableStateOf(false) }
    var descriptionFocused by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit category") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !isLoading) {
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
                        Text("Name cannot be empty")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            nameFocused = true
                        } else if (nameFocused) {
                            nameError = name.isBlank()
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
            Button(
                onClick = {
                    nameError = name.isBlank()
                    descriptionError = description.isBlank()

                    if (!nameError && !descriptionError) {
                        isLoading = true
                        error = null
                        scope.launch {
                            repository.updateCategory(
                                Category(
                                    category.id,
                                    name.trim(),
                                    description.trim()
                                )
                            )
                                .onSuccess { onCategoryUpdated() }
                                .onFailure {
                                    error = it.message ?: "Unable to update category"
                                }
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
                    CircularProgressIndicator()
                } else {
                    Text("Save changes")
                }
            }
            error?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
