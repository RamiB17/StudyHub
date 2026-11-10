package com.example.studyhub.ui.student.course

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyhub.data.FirebaseModelRepository
import com.example.studyhub.models.Course
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CourseDetailsUiState {
    data object Loading : CourseDetailsUiState
    data class Success(val course: Course) : CourseDetailsUiState
    data class Error(val message: String) : CourseDetailsUiState
}

class CourseDetailsViewModel(
    private val repository: FirebaseModelRepository = FirebaseModelRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow<CourseDetailsUiState>(CourseDetailsUiState.Loading)
    val uiState: StateFlow<CourseDetailsUiState> = _uiState.asStateFlow()

    fun loadCourse(courseId: String) {
        viewModelScope.launch {
            _uiState.value = CourseDetailsUiState.Loading
            repository.getCourseById(courseId)
                .onSuccess { course ->
                    _uiState.value = if (course == null) {
                        CourseDetailsUiState.Error("Course not found")
                    } else {
                        CourseDetailsUiState.Success(course)
                    }
                }
                .onFailure { exception ->
                    _uiState.value = CourseDetailsUiState.Error(
                        exception.message ?: "Unable to load course"
                    )
                }
        }
    }
}
