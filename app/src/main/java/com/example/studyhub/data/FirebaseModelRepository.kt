package com.example.studyhub.data

import com.example.studyhub.models.Category
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseModelRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val categories = firestore.collection("categories")

    suspend fun createCategory(name: String, description: String): Result<Unit> {
        return try {
            val categoryData = mapOf(
                "name" to name,
                "description" to description
            )

            firestore.collection("categories")
                .add(categoryData)
                .await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun updateCategory(
        categoryId: String,
        name: String,
        description: String
    ): Result<Unit> {
        return try {
            val categoryData = mapOf(
                "name" to name,
                "description" to description
            )

            firestore.collection("categories")
                .document(categoryId)
                .set(categoryData)
                .await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }


    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        return try {
            firestore.collection("categories")
                .document(categoryId)
                .delete()
                .await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getListOfCategories(): Result<List<Category>> {
        return try {
            val categorySnapshot = categories.get().await()

            val categoryList = categorySnapshot.documents.mapNotNull { document ->
                Category(
                    id = document.id,
                    name = document.getString("name").orEmpty(),
                    description = document.getString("description").orEmpty()
                )
            }

            Result.success(
                categoryList
            )
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}