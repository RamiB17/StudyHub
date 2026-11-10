package com.example.studyhub.ui.admin

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.studyhub.data.FirebaseModelRepository
import com.example.studyhub.models.Category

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
        category != null -> AdminCreateCategoryScreen(
            onNavigateBack = onNavigateBack,
            category = category,
            onUpdateCategory = { onCategoryUpdated() },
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
