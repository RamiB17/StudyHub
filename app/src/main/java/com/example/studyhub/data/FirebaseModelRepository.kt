package com.example.studyhub.data

import com.example.studyhub.models.Category
import com.example.studyhub.models.Course
import com.example.studyhub.models.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.tasks.await

class FirebaseModelRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val authRepository: FirebaseAuthRepository = FirebaseAuthRepository(),
) {
    private val categories = firestore.collection("categories")
    private val courses = firestore.collection("courses")
    private val tasks = firestore.collection("tasks")

    // ###### Categories  ######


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

    // ###### Course ######

    /**
     * Function that maps all the fields of course to the matching field in the database
     */
    fun courseMapping(course: Course): Map<String, Any?> {
        return mapOf(
            "title" to course.title,
            "code" to course.code,
            "imageIndex" to course.imageIndex,
            "category" to course.category.id,
            "term" to course.term,
            "location" to course.location,
            "owner" to course.owner.id
        )
    }

    suspend fun createCourse(course: Course): Result<Unit> {
        return try {
            val courseData = courseMapping(course)
            firestore.collection("courses")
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
            if (course.owner.id != auth.currentUser?.uid) {
                return Result.failure(Exception("You are not the owner of this course"))
            }

            val courseData = courseMapping(course)
            firestore.collection("courses")
                .document(course.id)
                .set(courseData)
                .await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun deleteCourse(course: Course): Result<Unit> {
        if (course.owner.id != auth.currentUser?.uid) {
            return Result.failure(Exception("You are not the owner of this course"))
        }

        return try {
            firestore.collection("courses")
                .document(course.id)
                .delete()
                .await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getListOfCourse(): Result<List<Course>> {
        return try {
            val courseSnapshot = courses.get().await()
            val categories = getListOfCategories().getOrElse { return Result.failure(it) }
            val categoriesById = categories.associateBy { it.id }
            Result.success(
                courseSnapshot.documents.map { document ->
                    getCourseFromDocument(document, categoriesById).getOrElse {
                        return Result.failure(it)
                    }
                }
            )
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getCourseById(courseId: String): Result<Course?> {
        return try {
            val document = courses.document(courseId).get().await()
            if (!document.exists()) {
                return Result.success(null)
            }

            val categories = getListOfCategories().getOrElse { return Result.failure(it) }
            getCourseFromDocument(document, categories.associateBy { it.id })
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    private suspend fun getCourseFromDocument(
        document: DocumentSnapshot,
        categoriesById: Map<String, Category>
    ): Result<Course> {
        val categoryId = document.getString("category").orEmpty()
        val category = categoriesById[categoryId]
            ?: return Result.failure(IllegalStateException("Category not found: $categoryId"))
        val ownerId = document.getString("owner")
            ?: return Result.failure(
                IllegalStateException("Owner not found for course: ${document.id}")
            )

        return authRepository.getUser(ownerId).map { owner ->
            Course(
                id = document.id,
                title = document.getString("title").orEmpty(),
                code = document.getString("code").orEmpty(),
                imageIndex = document.getLong("imageIndex")?.toInt()?.coerceIn(1, 8) ?: 1,
                category = category,
                term = document.getString("term").orEmpty(),
                location = document.getString("location"),
                owner = owner
            )
        }
    }


    // ###### Tasks ######

    fun taskMapping(task: Task): Map<String, Any?> {
        return mapOf(
            "courseId" to task.course.id,
            "title" to task.title,
            "description" to task.description,
            "status" to task.status,
            "dueDate" to task.dueDate
        )
    }

    suspend fun getListOfTasks(courseId: String): Result<List<Task>> {
        return try {
            val taskSnapshot = tasks.whereEqualTo("courseId", courseId).get().await()
            val course = getCourseById(courseId).getOrElse { return Result.failure(it) }
                ?: return Result.failure(IllegalStateException("Course not found: $courseId"))

            val taskList = taskSnapshot.documents.mapNotNull { document ->
                val timestamp = document.getTimestamp("dueDate")
                    ?: throw IllegalStateException("Missing dueDate")

                val dueDate = timestamp.toDate()
                Task(
                    id = document.id,
                    course = course,
                    title = document.getString("title").orEmpty(),
                    description = document.getString("description").orEmpty(),
                    status = document.getString("status").orEmpty(),
                    dueDate = dueDate,
                )
            }

            Result.success(taskList)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getTaskById(taskId: String): Result<Task?> {
        return try {
            val documentSnapshot = tasks.document(taskId).get().await()
            if (documentSnapshot.exists()) {
                val timestamp = documentSnapshot.getTimestamp("dueDate")
                    ?: throw IllegalStateException("Missing dueDate")
                val courseId = documentSnapshot.getString("courseId")
                    ?: throw IllegalStateException("Missing courseId")
                val course = getCourseById(courseId).getOrElse { return Result.failure(it) }
                    ?: return Result.failure(IllegalStateException("Course not found: $courseId"))

                val dueDate = timestamp.toDate()
                val task = Task(
                    id = documentSnapshot.id,
                    course = course,
                    title = documentSnapshot.getString("title").orEmpty(),
                    description = documentSnapshot.getString("description").orEmpty(),
                    status = documentSnapshot.getString("status").orEmpty(),
                    dueDate = dueDate,
                )
                Result.success(task)
            } else {
                Result.success(null)
            }
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun createTask(task: Task): Result<Unit> {
        return try {
            val taskData = taskMapping(task)
            firestore.collection("tasks")
                .add(taskData)
                .await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun updateTask(task: Task): Result<Unit> {
        return try {
            val taskData = taskMapping(task)
            firestore.collection("tasks")
                .document(task.id)
                .set(taskData)
                .await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        return try {
            firestore.collection("tasks")
                .document(taskId)
                .delete()
                .await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

}