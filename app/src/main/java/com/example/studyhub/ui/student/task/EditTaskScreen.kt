package com.example.studyhub.ui.student.task

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.studyhub.data.FirebaseModelRepository
import com.example.studyhub.models.Task

@Composable
fun EditTaskScreen(
    taskId: String,
    onNavigateBack: () -> Unit,
    onSaved: () -> Unit,
    repository: FirebaseModelRepository = remember { FirebaseModelRepository() }
) {
    var task by remember { mutableStateOf<Task?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(repository, taskId) {
        repository.getTaskById(taskId)
            .onSuccess { loadedTask ->
                if (loadedTask == null) error = "Task not found" else task = loadedTask
            }
            .onFailure { error = it.message ?: "Unable to load task" }
    }

    when {
        error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(error ?: "Unable to load task")
        }

        task == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        else -> CreateTaskScreen(
            course = task!!.course,
            task = task,
            onNavigateBack = onNavigateBack,
            onSaved = onSaved,
            repository = repository
        )
    }
}
