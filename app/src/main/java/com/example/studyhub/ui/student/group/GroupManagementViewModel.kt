package com.example.studyhub.ui.student.group

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyhub.data.FirebaseModelRepository
import com.example.studyhub.models.Course
import com.example.studyhub.models.MembershipRequest
import com.example.studyhub.models.StudyGroup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GroupManagementViewModel : ViewModel() {

    private val repository = FirebaseModelRepository()
    private var isAdminMode = false

    private val _groups = MutableStateFlow<List<StudyGroup>>(emptyList())
    val groups = _groups.asStateFlow()

    private val _courses = MutableStateFlow<List<Course>>(emptyList())
    val courses = _courses.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow("")
    val error = _error.asStateFlow()

    private val _membershipRequests = MutableStateFlow<List<MembershipRequest>>(emptyList())
    val membershipRequests = _membershipRequests.asStateFlow()

    private val _membershipLoading = MutableStateFlow(false)
    val membershipLoading = _membershipLoading.asStateFlow()

    private val _membershipError = MutableStateFlow("")
    val membershipError = _membershipError.asStateFlow()

    fun loadGroups(adminMode: Boolean = isAdminMode) {
        if (_loading.value) return

        isAdminMode = adminMode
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
        val result = if (isAdminMode) {
            repository.getAllStudyGroups()
        } else {
            repository.getMyStudyGroups()
        }
        result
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

    fun loadMembership(groupId: String) {
        if (_membershipLoading.value) return

        _membershipRequests.value = emptyList()
        runMembershipAction {
            refreshGroups()
            refreshMembership(groupId)
        }
    }

    fun decideMembership(groupId: String, studentId: String, accept: Boolean) {
        runMembershipAction {
            repository.decideMembershipRequest(groupId, studentId, accept)
                .onSuccess {
                    refreshGroups()
                    refreshMembership(groupId)
                }
                .onFailure {
                    _membershipError.value = it.message ?: "Unable to update this request."
                }
        }
    }

    fun removeMember(groupId: String, studentId: String) {
        runMembershipAction {
            repository.removeStudyGroupMember(groupId, studentId)
                .onSuccess {
                    refreshGroups()
                    refreshMembership(groupId)
                }
                .onFailure {
                    _membershipError.value = it.message ?: "Unable to remove this member."
                }
        }
    }

    private suspend fun refreshMembership(groupId: String) {
        repository.getGroupMembershipRequests(groupId)
            .onSuccess { _membershipRequests.value = it }
            .onFailure {
                _membershipError.value = it.message ?: "Unable to load membership requests."
            }
    }

    private fun runMembershipAction(action: suspend () -> Unit) {
        if (_membershipLoading.value) return

        _membershipLoading.value = true
        _membershipError.value = ""
        viewModelScope.launch {
            try {
                action()
            } finally {
                _membershipLoading.value = false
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
