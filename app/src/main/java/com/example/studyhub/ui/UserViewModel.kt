package com.example.studyhub.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyhub.data.FirebaseAuthRepository
import com.example.studyhub.data.FirebaseModelRepository
import com.example.studyhub.models.MembershipRequest
import com.example.studyhub.models.StudyGroupDetails
import com.example.studyhub.models.StudyGroupFinder
import com.example.studyhub.models.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface UserUiState {
    object Loading : UserUiState
    data class Success(val user: User) : UserUiState
    data class Error(val message: String) : UserUiState
}

class UserViewModel(
    private val repository: FirebaseAuthRepository = FirebaseAuthRepository(),
    private val modelRepository: FirebaseModelRepository = FirebaseModelRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<UserUiState>(UserUiState.Loading)
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    fun loadUser(userId: String) {
        viewModelScope.launch {
            _uiState.value = UserUiState.Loading

            repository.getUser(userId)
                .onSuccess { user ->
                    _uiState.value = UserUiState.Success(user)
                }
                .onFailure { exception ->
                    _uiState.value = UserUiState.Error(
                        exception.message ?: "An unexpected error occurred."
                    )
                }
        }
    }

    private val searchText = MutableStateFlow("")
    val searchTextNow = searchText.asStateFlow()

    private val groups = MutableStateFlow<List<StudyGroupFinder>>(emptyList())
    val groupsNow = groups.asStateFlow()

    private val searchErrorFlow = MutableStateFlow("")
    val searchError = searchErrorFlow.asStateFlow()

    fun updateInSearch(text: String) {
        searchText.value = text
    }

    fun loadStudyGroups() {
        viewModelScope.launch {
            groups.value = emptyList()
            searchErrorFlow.value = ""

            modelRepository.listOfOpenStudyGroups()
                .onSuccess { groups.value = it }
                .onFailure {
                    searchErrorFlow.value = it.message ?: "Unable to load study groups."
                }
        }
    }

    private val _studyGroupDetails = MutableStateFlow<StudyGroupDetails?>(null)
    val studyGroupDetails = _studyGroupDetails.asStateFlow()
    private val _studyGroupDetailsLoading = MutableStateFlow(false)
    val studyGroupDetailsLoading = _studyGroupDetailsLoading.asStateFlow()
    private val _studyGroupDetailsError = MutableStateFlow("")
    val studyGroupDetailsError = _studyGroupDetailsError.asStateFlow()

    fun loadStudyGroupDetails(groupId: String) {
        if (_studyGroupDetailsLoading.value) return

        _studyGroupDetails.value = null
        _studyGroupDetailsError.value = ""
        _studyGroupDetailsLoading.value = true

        viewModelScope.launch {
            try {
                modelRepository.getOpenStudyGroupDetails(groupId)
                    .onSuccess { _studyGroupDetails.value = it }
                    .onFailure {
                        _studyGroupDetailsError.value =
                            it.message ?: "Unable to load study group details."
                    }
            } finally {
                _studyGroupDetailsLoading.value = false
            }
        }
    }

    private val _membershipRequests = MutableStateFlow<List<MembershipRequest>>(emptyList())
    val membershipRequests: StateFlow<List<MembershipRequest>> = _membershipRequests.asStateFlow()
    private val _membershipRequestError = MutableStateFlow("")
    val membershipRequestError: StateFlow<String> = _membershipRequestError.asStateFlow()
    private val _isMembershipRequestBusy = MutableStateFlow(false)
    val isMembershipRequestBusy: StateFlow<Boolean> = _isMembershipRequestBusy.asStateFlow()

    fun loadMembershipRequests() {
        if (_isMembershipRequestBusy.value) {
            return
        }
        _isMembershipRequestBusy.value = true
        _membershipRequestError.value = ""

        viewModelScope.launch {
            try {
                modelRepository.getMyMembershipRequests()
                    .onSuccess { requests ->
                        _membershipRequests.value = requests
                    }
                    .onFailure { exception ->
                        _membershipRequestError.value =
                            exception.message ?: "Unable to load membership requests."
                    }
            } finally {
                _isMembershipRequestBusy.value = false
            }
        }
    }

    fun sendRequest(groupId: String) {
        if (_isMembershipRequestBusy.value) {
            return
        }
        _isMembershipRequestBusy.value = true
        _membershipRequestError.value = ""

        viewModelScope.launch {
            try {
                modelRepository.requestForJoining(groupId)
                    .onSuccess { newRequest ->
                        _membershipRequests.value += newRequest
                    }
                    .onFailure { exception ->
                        _membershipRequestError.value =
                            exception.message ?: "Unable to send membership request."
                    }
            } finally {
                _isMembershipRequestBusy.value = false
            }
        }
    }

    fun leaveStudyGroup(groupId: String) {
        if (_isMembershipRequestBusy.value) {
            return
        }
        _isMembershipRequestBusy.value = true
        _membershipRequestError.value = ""

        viewModelScope.launch {
            try {
                modelRepository.leaveStudyGroup(groupId)
                    .onSuccess {
                        _membershipRequests.value =
                            _membershipRequests.value.filterNot { it.groupId == groupId }
                        loadStudyGroups()
                        loadStudyGroupDetails(groupId)
                    }
                    .onFailure { exception ->
                        _membershipRequestError.value =
                            exception.message ?: "Unable to leave this study group."
                    }
            } finally {
                _isMembershipRequestBusy.value = false
            }
        }
    }
}
