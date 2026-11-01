package com.example.studyhub.data

import com.example.studyhub.models.Category
import com.example.studyhub.models.Course
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseModelRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val categories = firestore.collection("categories")
    private val course = firestore.collection("courses")


    /**
     * Function that maps all the fields of category to the matching field in the database
     */
    fun categoryMapping(category: Category): Map<String, Any?> {
        return mapOf(
            "name" to category.name,
            "description" to category.description
        )
    }

    suspend fun createCategory(category: Category): Result<Unit> {
        return try {
            val categoryData = categoryMapping(category)
            firestore.collection("categories")
                .add(categoryData)
                .await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun updateCategory(
        category: Category
    ): Result<Unit> {
        return try {
            val categoryData = categoryMapping(category)
            firestore.collection("categories")
                .document(category.id)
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

    suspend fun getCategoryById(categoryId: String): Result<Category?> {
        return try {
            val documentSnapshot = categories.document(categoryId).get().await()
            if (documentSnapshot.exists()) {
                val category = Category(
                    id = documentSnapshot.id,
                    name = documentSnapshot.getString("name").orEmpty(),
                    description = documentSnapshot.getString("description").orEmpty()
                )
                Result.success(category)
            } else {
                Result.success(null)
            }
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }


    /**
     * Function that maps all the fields of course to the matching field in the database
     */
    fun courseMapping(course: Course): Map<String, Any?> {
        return mapOf(
            "title" to course.title,
            "code" to course.code,
            "category" to course.category.id,
            "term" to course.term,
            "location" to course.location
        )
    }

    suspend fun createCourse(course: Course): Result<Unit> {
        return try {
            val courseData = courseMapping(course)
            firestore.collection("course")
                .add(courseData)
                .await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun updateCourse(
        course: Course
    ): Result<Unit> {
        return try {
            val courseData = courseMapping(course)
            firestore.collection("course")
                .document(course.id)
                .set(courseData)
                .await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }


    suspend fun deleteCourse(courseId: String): Result<Unit> {
        return try {
            firestore.collection("categories")
                .document(courseId)
                .delete()
                .await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getListOfCourse(): Result<List<Course>> {
        return try {
            val courseSnapshot = course.get().await()
            val courseList = mutableListOf<Course>()

            val categories = getListOfCategories().getOrElse { return Result.failure(it) }
            val categoriesById = categories.associateBy { it.id }

            for (document in courseSnapshot.documents) {
                val categoryId = document.getString("category").orEmpty()
                val category = categoriesById[categoryId]
                    ?: return Result.failure(
                        IllegalStateException("Category not found: $categoryId")
                    )

                courseList.add(
                    Course(
                        id = document.id,
                        title = document.getString("title").orEmpty(),
                        code = document.getString("code").orEmpty(),
                        category = category,
                        term = document.getString("term").orEmpty(),
                        location = document.getString("location")
                    )
                )
            }

            Result.success(courseList)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

}