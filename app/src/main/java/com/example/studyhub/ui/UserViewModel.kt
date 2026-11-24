package com.example.studyhub.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyhub.data.FirebaseAuthRepository
import com.example.studyhub.data.FirebaseModelRepository
import com.example.studyhub.models.studyGroupFinder
import com.example.studyhub.models.User
import com.example.studyhub.models.requestOfMembership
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
    private val repository: FirebaseAuthRepository = FirebaseAuthRepository()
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

    private val groups=MutableStateFlow<List<studyGroupFinder>>(emptyList())
    val groupsNow=groups.asStateFlow()

    private val searchForError = MutableStateFlow("")
    val searchError = searchForError.asStateFlow()

    fun updateInSearch(text: String){
        searchText.value=text
    }

    suspend fun loadStudyGroups(){
        searchText.value=""
        groups.value=emptyList()
        searchForError.value=""

        FirebaseModelRepository().listOfOpenStudyGroups()
            .onSuccess { listOfGroups -> groups.value = listOfGroups
            }
            .onFailure {
                searchForError.value=" Did not find study group."
            }
    }

    fun studyGroups(){
        viewModelScope.launch{
            searchText.value=""
            groups.value=emptyList()
            searchForError.value=""

            FirebaseModelRepository().listOfOpenStudyGroups()
                .onSuccess{
                    listOfGroups -> groups.value = listOfGroups
                }
                .onFailure{
                    searchForError.value = "Could not load study groups."
                }
        }
    }
    private val req = MutableStateFlow<List<requestOfMembership>>(emptyList())
    val reqNow = req.asStateFlow()
    private val reqError = MutableStateFlow("")
    val reqErrorNow = reqError.asStateFlow()
    private val reqBusy = MutableStateFlow(false)
    val reqBusyNow=reqBusy.asStateFlow()

    fun loadMembershipRequests(){
        if(reqBusy.value) {
            return
        }
        reqBusy.value = true
        reqError.value = ""

        viewModelScope.launch {
            try {
                FirebaseModelRepository().getMyMembershipRequests()
                    .onSuccess { reqBusy ->
                        req.value = reqBusy
                    }
                    .onFailure {
                        reqError.value = "No requests"
                    }
            }finally {
                    reqBusy.value = false
                }
            }
        }
        fun sendRequest(groupId: String){
        if(reqBusy.value){
            return
        }
        reqBusy.value =true
        reqError.value=""

        viewModelScope.launch{
            try{
                FirebaseModelRepository().requestForJoining(groupId)
                    .onSuccess { newRequest ->
                        req.value = req.value + newRequest
                    }
                    .onFailure{
                        exception -> val message = exception.message
                        if(message == null){
                            reqError.value = "request message not sent."
                        }else{
                            reqError.value =message
                        }
                    }
        }finally{
            reqBusy.value =false
            }
        }
        }
    }

}