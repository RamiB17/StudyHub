package com.example.studyhub.ui.student.group

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyhub.data.FirebaseModelRepository
import com.example.studyhub.models.Course
import com.example.studyhub.models.StudyGroup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GroupManagementViewModel : ViewModel() {

    private val repository = FirebaseModelRepository()

    private val _groups = MutableStateFlow<List<StudyGroup>>(emptyList())
    val groups = _groups.asStateFlow()

    private val _courses = MutableStateFlow<List<Course>>(emptyList())
    val courses = _courses.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow("")
    val error = _error.asStateFlow()

    init {
        loadGroups()
    }

    fun loadGroups() {
        if (_loading.value) return

        viewModelScope.launch {
            _loading.value = true
            _error.value = ""

            try {
                refreshGroups()

                repository.getListOfCourse()
                    .onSuccess { _courses.value = it }
                    .onFailure {
                        _error.value = it.message ?: "Unable to load courses."
                    }
            } finally {
                _loading.value = false
            }
        }
    }

    private suspend fun refreshGroups() {
        repository.getMyStudyGroups()
            .onSuccess { _groups.value = it }
            .onFailure {
                _error.value = it.message ?: "Unable to load groups."
            }
    }

    private fun performAction(
        action: suspend () -> Result<*>
    ) {
        if (_loading.value) return

        viewModelScope.launch {
            _loading.value = true
            _error.value = ""

            try {
                action()
                    .onSuccess { refreshGroups() }
                    .onFailure {
                        _error.value = it.message ?: "Operation failed."
                    }
            } finally {
                _loading.value = false
            }
        }
    }

    fun createGroup(group: StudyGroup) {
        performAction {
            repository.createStudyGroup(group)
        }
    }

    fun updateGroup(group: StudyGroup) {
        performAction {
            repository.updateStudyGroup(group)
        }
    }

    fun setGroupActive(groupId: String, active: Boolean) {
        performAction {
            repository.setStudyGroupActive(groupId, active)
        }
    }

    fun deleteGroup(groupId: String) {
        performAction {
            repository.deleteStudyGroup(groupId)
        }
    }
}
