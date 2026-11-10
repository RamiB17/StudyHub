package com.example.studyhub.ui.student

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.studyhub.data.FirebaseModelRepository
import com.example.studyhub.models.Course

@Composable
fun CourseListComponent(
    onCourseClick: (Course) -> Unit,
    modifier: Modifier = Modifier,
    repository: FirebaseModelRepository = remember { FirebaseModelRepository() },
    imagePathForCourse: (index: Int, course: Course) -> String = { _, course ->
        course.imageIndex.toString()
    }
) {
    var courses by remember { mutableStateOf<List<Course>?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun loadCourses() {
        courses = null
        errorMessage = null
    }

    LaunchedEffect(repository, courses, errorMessage) {
        if (courses == null && errorMessage == null) {
            repository.getListOfCourse()
                .onSuccess { courses = it }
                .onFailure { errorMessage = it.message ?: "Unable to load courses." }
        }
    }

    when {
        errorMessage != null -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Button(onClick = ::loadCourses) {
                    Text("Error: ${errorMessage}. Retry")
                }
            }
        }

        courses == null -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        courses.orEmpty().isEmpty() -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No courses available yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        else -> {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 240.dp),
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(
                    items = courses.orEmpty(),
                    key = { _, course -> course.id }
                ) { index, course ->
                    CourseComponent(
                        course = course,
                        imagePath = imagePathForCourse(index, course),
                        onClick = onCourseClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
