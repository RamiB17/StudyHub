package com.example.studyhub.ui.student

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studyhub.data.FirebaseAuthRepository
import com.example.studyhub.data.FirebaseModelRepository
import com.example.studyhub.models.Category
import com.example.studyhub.models.Course
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCourseScreen(
    onNavigateBack: () -> Unit,
    onCreateCourse: (course: Course) -> Unit = {},
    repository: FirebaseModelRepository = remember { FirebaseModelRepository() },
    auth: FirebaseAuthRepository = FirebaseAuthRepository()
) {
    var title by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    var isCategoryMenuExpanded by remember { mutableStateOf(false) }
    var isLoadingCategories by remember { mutableStateOf(true) }
    var categoryLoadError by remember { mutableStateOf<String?>(null) }
    var term by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var imageIndex by remember { mutableStateOf(1) }

    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }

    var titleError by remember { mutableStateOf(false) }
    var codeError by remember { mutableStateOf(false) }
    var categoryError by remember { mutableStateOf(false) }
    var termError by remember { mutableStateOf(false) }

    var titleFocused by remember { mutableStateOf(false) }
    var codeFocused by remember { mutableStateOf(false) }
    var categoryFocused by remember { mutableStateOf(false) }
    var termFocused by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(repository) {
        isLoadingCategories = true
        categoryLoadError = null
        repository.getListOfCategories()
            .onSuccess { categories = it }
            .onFailure {
                categoryLoadError = it.message ?: "Unable to load categories"
            }
        isLoadingCategories = false
    }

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
            ExposedDropdownMenuBox(
                expanded = isCategoryMenuExpanded,
                onExpandedChange = {
                    if (!isLoading && !isLoadingCategories && categoryLoadError == null) {
                        isCategoryMenuExpanded = !isCategoryMenuExpanded
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedCategory?.name.orEmpty(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    placeholder = { Text("Select a category") },
                    singleLine = true,
                    enabled = !isLoading && !isLoadingCategories && categoryLoadError == null,
                    isError = categoryError || categoryLoadError != null,
                    supportingText = {
                        when {
                            categoryError -> Text("Select a category")
                            categoryLoadError != null -> {
                                Text(categoryLoadError ?: "Unable to load categories")
                            }

                            isLoadingCategories -> Text("Loading categories...")
                        }
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = isCategoryMenuExpanded
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(
                            type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = !isLoading &&
                                    !isLoadingCategories &&
                                    categoryLoadError == null
                        )
                        .onFocusChanged { state ->
                            if (state.isFocused) {
                                categoryFocused = true
                            } else if (categoryFocused) {
                                categoryError = selectedCategory == null
                            }
                        }
                )
                ExposedDropdownMenu(
                    expanded = isCategoryMenuExpanded,
                    onDismissRequest = { isCategoryMenuExpanded = false }
                ) {
                    categories.forEach { categoryOption ->
                        DropdownMenuItem(
                            text = { Text(categoryOption.name) },
                            onClick = {
                                selectedCategory = categoryOption
                                categoryError = false
                                isCategoryMenuExpanded = false
                            }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = term,
                onValueChange = {
                    if (it.all { char -> char.isDigit() }) {
                        term = it
                        termError = false
                    }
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
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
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
                },
                label = { Text("Location") },
                singleLine = true,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
            )
            Text(
                text = "Choose a course image",
                style = MaterialTheme.typography.titleMedium
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(CourseImageResourceIds) { index, imageResource ->
                    val optionIndex = index + 1
                    Image(
                        painter = painterResource(imageResource),
                        contentDescription = "Course image $optionIndex",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(112.dp)
                            .height(72.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .border(
                                width = if (imageIndex == optionIndex) 3.dp else 1.dp,
                                color = if (imageIndex == optionIndex) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    Color.Transparent
                                },
                                shape = MaterialTheme.shapes.medium
                            )
                            .clickable { imageIndex = optionIndex }
                    )
                }
            }
            Button(
                enabled = !isLoading,
                onClick = {
                    titleError = title.isBlank()
                    codeError = code.isBlank()
                    categoryError = selectedCategory == null
                    termError = term.isBlank()

                    if (!titleError && !codeError && !categoryError && !termError) {
                        error = null
                        isLoading = true
                        scope.launch {
                            val category = selectedCategory
                            if (category == null) {
                                categoryError = true
                                isLoading = false
                                return@launch
                            }
                            val course = Course(
                                id = "0",
                                title = title,
                                code = code,
                                imageIndex = imageIndex,
                                category = category,
                                term = term,
                                location = location,
                                owner = auth.getCurrentUser().getOrNull() ?: return@launch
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
