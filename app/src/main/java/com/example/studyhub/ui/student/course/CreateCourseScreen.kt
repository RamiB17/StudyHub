package com.example.studyhub.ui.student.course

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.Alignment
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
import com.example.studyhub.validation.isValidCourseCode
import com.example.studyhub.validation.isValidTerm
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCourseScreen(
    onNavigateBack: () -> Unit,
    course: Course? = null,
    onCreateCourse: (course: Course) -> Unit = {},
    onUpdateCourse: (course: Course) -> Unit = {},
    repository: FirebaseModelRepository = remember { FirebaseModelRepository() },
    auth: FirebaseAuthRepository = FirebaseAuthRepository()
) {
    val isEditMode = course != null
    var title by remember(course) { mutableStateOf(course?.title.orEmpty()) }
    var code by remember(course) { mutableStateOf(course?.code.orEmpty()) }
    var selectedCategory by remember(course) { mutableStateOf(course?.category) }
    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    var isCategoryMenuExpanded by remember { mutableStateOf(false) }
    var isLoadingCategories by remember { mutableStateOf(true) }
    var categoryLoadError by remember { mutableStateOf<String?>(null) }
    var term by remember(course) { mutableStateOf(course?.term.orEmpty()) }
    var location by remember(course) { mutableStateOf(course?.location.orEmpty()) }
    var imageIndex by remember(course) { mutableStateOf(course?.imageIndex ?: 1) }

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

    LaunchedEffect(categories, course) {
        if (course != null) {
            selectedCategory = categories.firstOrNull { it.id == course.category.id }
                ?: course.category
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Course" else "Create Course") },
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
                        Text("Enter a course code in the format ABC1234")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            codeFocused = true
                        } else if (codeFocused) {
                            codeError = !isValidCourseCode(code)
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
                            !isEditMode && categories.isEmpty() -> {
                                Text(
                                    "An admin needs to create categories before you can " +
                                            "create a course."
                                )
                            }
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
                        Text("Enter the four-digit course year")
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
                            termError = !isValidTerm(term)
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
                enabled = !isLoading && (isEditMode || categories.isNotEmpty()),
                onClick = {
                    titleError = title.isBlank()
                    codeError = !isValidCourseCode(code)
                    categoryError = selectedCategory == null
                    termError = !isValidTerm(term)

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
                            val savedCourse = Course(
                                id = course?.id ?: "0",
                                title = title,
                                code = code.trim().uppercase(),
                                imageIndex = imageIndex,
                                category = category,
                                term = term.trim(),
                                location = location,
                                owner = course?.owner ?: auth.getCurrentUser().getOrNull()
                                ?: run {
                                    error = "Unable to identify the course owner"
                                    isLoading = false
                                    return@launch
                                }
                            )
                            val result = if (isEditMode) {
                                repository.updateCourse(savedCourse)
                            } else {
                                repository.createCourse(savedCourse)
                            }

                            result
                                .onSuccess {
                                    if (isEditMode) {
                                        onUpdateCourse(savedCourse)
                                    } else {
                                        onCreateCourse(savedCourse)
                                    }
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
                    Text(if (isEditMode) "Save changes" else "Create a course")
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

@Composable
fun EditCourseScreen(
    courseId: String,
    onNavigateBack: () -> Unit,
    onCourseUpdated: (Course) -> Unit,
    repository: FirebaseModelRepository = remember { FirebaseModelRepository() }
) {
    var course by remember(courseId) { mutableStateOf<Course?>(null) }
    var error by remember(courseId) { mutableStateOf<String?>(null) }
    var isLoading by remember(courseId) { mutableStateOf(true) }

    LaunchedEffect(courseId, repository) {
        repository.getCourseById(courseId)
            .onSuccess {
                course = it
                if (it == null) {
                    error = "Course not found"
                }
            }
            .onFailure {
                error = it.message ?: "Unable to load course"
            }
        isLoading = false
    }

    when {
        isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        course != null -> {
            CreateCourseScreen(
                onNavigateBack = onNavigateBack,
                course = course,
                onUpdateCourse = onCourseUpdated,
                repository = repository
            )
        }

        else -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = error ?: "Unable to load course",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
