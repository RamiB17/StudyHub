package com.example.studyhub.data

import com.example.studyhub.models.Category
import com.example.studyhub.models.Course
import com.example.studyhub.models.MembershipRequest
import com.example.studyhub.models.StudyGroup
import com.example.studyhub.models.StudyGroupDetails
import com.example.studyhub.models.StudyGroupFinder
import com.example.studyhub.models.Task
import com.example.studyhub.validation.MAX_CATEGORY_DESCRIPTION_LENGTH
import com.example.studyhub.validation.MAX_CATEGORY_NAME_LENGTH
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await


class FirebaseModelRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val authRepository: FirebaseAuthRepository = FirebaseAuthRepository(),
) {
    private val categories = firestore.collection("categories")
    private val courses = firestore.collection("courses")
    private val tasks = firestore.collection("tasks")
    private val studyGroups = firestore.collection("studyGroups")

    // ###### Categories  ######


    /**
     * Function that maps all the fields of category to the matching field in the database
     */
    fun categoryMapping(category: Category): Map<String, Any?> {
        return mapOf(
            "name" to category.name.trim(),
            "description" to category.description.trim()
        )
    }

    suspend fun createCategory(category: Category): Result<Unit> {
        return try {
            validateCategory(category)
            val categoryData = categoryMapping(category)
            categories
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
            validateCategory(category, category.id)
            val categoryData = categoryMapping(category)
            categories
                .document(category.id)
                .set(categoryData)
                .await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    private suspend fun validateCategory(
        category: Category,
        excludedCategoryId: String? = null
    ) {
        val name = category.name.trim()
        val description = category.description.trim()
        require(name.isNotEmpty()) { "Category name cannot be empty." }
        require(name.length <= MAX_CATEGORY_NAME_LENGTH) {
            "Category name must be $MAX_CATEGORY_NAME_LENGTH characters or fewer."
        }
        require(description.isNotEmpty()) { "Category description cannot be empty." }
        require(description.length <= MAX_CATEGORY_DESCRIPTION_LENGTH) {
            "Category description must be $MAX_CATEGORY_DESCRIPTION_LENGTH characters or fewer."
        }

        val existingCategories = getListOfCategories().getOrElse { throw it }
        require(
            existingCategories.none {
                it.id != excludedCategoryId && it.name.trim().equals(name, ignoreCase = true)
            }
        ) { "A category with this name already exists." }
    }


    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        return try {
            val categoryCourses = courses
                .whereEqualTo("category", categoryId)
                .get()
                .await()

            val categoryTasks = categoryCourses.documents.flatMap { courseDocument ->
                tasks
                    .whereEqualTo("courseId", courseDocument.id)
                    .get()
                    .await()
                    .documents
            }

            firestore.runBatch { batch ->
                categoryTasks.forEach { taskDocument ->
                    batch.delete(taskDocument.reference)
                }
                categoryCourses.documents.forEach { courseDocument ->
                    batch.delete(courseDocument.reference)
                }
                batch.delete(categories.document(categoryId))
            }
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
            val tasks = firestore.collection("tasks")
                .whereEqualTo("courseId", course.id)
                .get()
                .await()

            firestore.runBatch { batch ->
                tasks.documents.forEach { document ->
                    batch.delete(document.reference)
                }
                batch.delete(
                    firestore.collection("courses").document(course.id)
                )
            }.await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getListOfCourse(): Result<List<Course>> {
        return try {
            val ownerId = auth.currentUser?.uid
                ?: return Result.failure(IllegalStateException("No user is currently logged in"))
            val courseSnapshot = courses.whereEqualTo("owner", ownerId).get().await()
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
            "dueDate" to task.dueDate,
            "createdBy" to task.createdBy?.id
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
                val createdById = document.getString("createdBy")
                val createdBy = if (createdById.isNullOrBlank()) {
                    null
                } else {
                    authRepository.getUser(createdById).getOrElse { return Result.failure(it) }
                }

                val dueDate = timestamp.toDate()
                Task(
                    id = document.id,
                    course = course,
                    title = document.getString("title").orEmpty(),
                    description = document.getString("description").orEmpty(),
                    status = document.getString("status").orEmpty(),
                    dueDate = dueDate,
                    createdBy = createdBy,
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
                val createdById = documentSnapshot.getString("createdBy")
                val createdBy = if (createdById.isNullOrBlank()) {
                    null
                } else {
                    authRepository.getUser(createdById).getOrElse { return Result.failure(it) }
                }

                val dueDate = timestamp.toDate()
                val task = Task(
                    id = documentSnapshot.id,
                    course = course,
                    title = documentSnapshot.getString("title").orEmpty(),
                    description = documentSnapshot.getString("description").orEmpty(),
                    status = documentSnapshot.getString("status").orEmpty(),
                    dueDate = dueDate,
                    createdBy = createdBy,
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
            val currentUserId = auth.currentUser?.uid
                ?: return Result.failure(Exception("You must be logged in to create a task"))
            val currentUser = authRepository.getUser(currentUserId)
                .getOrElse { return Result.failure(it) }
            val taskData = taskMapping(task.copy(createdBy = currentUser))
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
            val currentUserId = auth.currentUser?.uid
                ?: return Result.failure(Exception("You must be logged in to update a task"))
            val taskData = if (task.createdBy?.id == currentUserId) {
                taskMapping(task)
            } else {
                mapOf("status" to task.status)
            }
            firestore.collection("tasks")
                .document(task.id)
                .update(taskData)
                .await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        return try {
            val currentUserId = auth.currentUser?.uid
                ?: return Result.failure(Exception("You must be logged in to delete a task"))
            val taskDocument = tasks.document(taskId).get().await()
            if (!taskDocument.exists()) {
                return Result.failure(Exception("Task not found"))
            }
            if (taskDocument.getString("createdBy") != currentUserId) {
                return Result.failure(Exception("You are not the creator of this task"))
            }
            taskDocument.reference.delete().await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun listOfOpenStudyGroups(): Result<List<StudyGroupFinder>> {
        return try {
            val groupOfClass = firestore.collection("studyGroups")
                .whereEqualTo("active", true)
                .get()
                .await()

            val listOfGroups = groupOfClass.documents.map { document ->
                StudyGroupFinder(
                    id = document.id,
                    name = document.getString("name").orEmpty(),
                    title = document.getString("courseTitle").orEmpty(),
                    code = document.getString("courseCode").orEmpty(),
                    fieldName = document.getString("categoryName").orEmpty(),
                    leaderId = document.getString("leaderId").orEmpty(),
                    memberCount = (document.get("memberIds") as? List<*>)
                        ?.filterIsInstance<String>()
                        ?.size ?: 0,
                    capacity = document.getLong("capacity")?.toInt() ?: 0
                )
            }
            Result.success(listOfGroups)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getOpenStudyGroupDetails(groupId: String): Result<StudyGroupDetails> {
        return try {
            val document = studyGroups.document(groupId).get().await()
            check(document.exists() && document.getBoolean("active") == true) {
                "This study group is no longer available."
            }

            val memberIds = (document.get("memberIds") as? List<*>)
                ?.filterIsInstance<String>()
                ?: emptyList()
            val group = StudyGroup(
                id = document.id,
                name = document.getString("name").orEmpty(),
                description = document.getString("description").orEmpty(),
                courseId = document.getString("courseId").orEmpty(),
                courseTitle = document.getString("courseTitle").orEmpty(),
                courseCode = document.getString("courseCode").orEmpty(),
                categoryName = document.getString("categoryName").orEmpty(),
                leaderId = document.getString("leaderId").orEmpty(),
                meetingDetails = document.getString("meetingDetails").orEmpty(),
                capacity = document.getLong("capacity")?.toInt() ?: 0,
                active = true,
                memberIds = memberIds
            )
            val currentUserId = auth.currentUser?.uid
            val canViewMembers =
                currentUserId == group.leaderId || currentUserId?.let(memberIds::contains) == true
            val members = if (canViewMembers) {
                memberIds.map { memberId ->
                    authRepository.getUser(memberId).getOrElse { return Result.failure(it) }
                }
            } else {
                emptyList()
            }

            Result.success(StudyGroupDetails(group, members, canViewMembers))
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getMyMembershipRequests(): Result<List<MembershipRequest>> {
        val user = auth.currentUser

        if (user == null) {
            return Result.failure(Exception("Please sign in first."))
        }
        val id = user.uid

        return try {
            val student = authRepository.getUser(id).getOrElse {
                return Result.failure(it)
            }
            val groupOfClass = firestore.collection("membershipRequests")
                .whereEqualTo("studentId", id)
                .get()
                .await()
            val newGroup = groupOfClass.documents.map { document ->
                MembershipRequest(
                    groupId = document.getString("groupId").orEmpty(),
                    groupName = document.getString("groupName").orEmpty(),
                    status = document.getString("status").orEmpty(),
                    student = student
                )
            }
            Result.success(newGroup)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun requestForJoining(groupId: String): Result<MembershipRequest> {
        val user = auth.currentUser
        if (user == null) {
            return Result.failure(Exception("Please sign in first."))
        }

        val id = user.uid
        val refGroup = firestore.collection("studyGroups").document(groupId)
        val refRequest = firestore.collection("membershipRequests").document("${groupId}+${id}")

        return try {
            val student = authRepository.getUser(id).getOrElse {
                return Result.failure(it)
            }
            val req = firestore.runTransaction { transaction ->
                val group = transaction.get(refGroup)
                val requestExist = transaction.get(refRequest)

                check(group.getBoolean("active") == true) {
                    "No active study group."
                }
                check(group.getString("leaderId") != id) {
                    "Leading group."
                }
                check(!requestExist.exists()) {
                    "Sent request for group"
                }

                val name = group.getString("name").orEmpty()

                transaction.set(
                    refRequest, mapOf(
                        "groupId" to groupId,
                        "groupName" to name,
                        "studentId" to id,
                        "status" to "pending",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                MembershipRequest(groupId, name, "pending", student)
            }.await()
            Result.success(req)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getGroupMembershipRequests(
        groupId: String
    ): Result<List<MembershipRequest>> {
        val userId = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Please sign in first."))

        return try {
            val group = studyGroups.document(groupId).get().await()
            val user = firestore.collection("users").document(userId).get().await()
            val isEnabledAdmin =
                user.getString("role") == "ADMIN" && user.getBoolean("isEnabled") == true
            check(group.getString("leaderId") == userId || isEnabledAdmin) {
                "Only the owning group leader or an enabled admin can view these requests."
            }
            val requests =
                firestore.collection("membershipRequests").whereEqualTo("groupId", groupId).get()
                    .await()

            val membershipRequests = requests.documents.map { document ->
                val studentId = document.getString("studentId").orEmpty()
                val student = authRepository.getUser(studentId).getOrElse {
                    return Result.failure(it)
                }
                MembershipRequest(
                    groupId = document.getString("groupId").orEmpty(),
                    groupName = document.getString("groupName").orEmpty(),
                    status = document.getString("status").orEmpty(),
                    student = student
                )
            }
            Result.success(membershipRequests)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun decideMembershipRequest(
        groupId: String,
        studentId: String,
        accept: Boolean
    ): Result<Unit> {
        val userId = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Please sign in first."))

        return try {
            val groupRef = studyGroups.document(groupId)
            val requestRef = firestore.collection("membershipRequests")
                .document("$groupId+$studentId")
            val userRef = firestore.collection("users").document(userId)

            firestore.runTransaction { transaction ->
                val group = transaction.get(groupRef)
                val user = transaction.get(userRef)
                val isEnabledAdmin =
                    user.getString("role") == "ADMIN" && user.getBoolean("isEnabled") == true
                val isEnabledOwner =
                    group.getString("leaderId") == userId &&
                            user.getString("role") == "GROUP_LEADER" &&
                            user.getBoolean("isEnabled") == true
                check(isEnabledOwner || isEnabledAdmin) {
                    "Only the owning group leader or an enabled admin can manage these requests."
                }

                val request = transaction.get(requestRef)
                check(
                    request.getString("groupId") == groupId &&
                            request.getString("studentId") == studentId &&
                            request.getString("status") == "pending"
                ) {
                    "This request is no longer pending."
                }

                if (accept) {
                    val members = (group.get("memberIds") as? List<*>).orEmpty()
                    val capacity = group.getLong("capacity") ?: 0L
                    check(studentId !in members) { "This student is already a member." }
                    check(members.size.toLong() < capacity) { "This study group is full." }

                    transaction.update(
                        groupRef,
                        mapOf(
                            "memberIds" to FieldValue.arrayUnion(studentId),
                            "lastApprovedStudentId" to studentId
                        )
                    )
                }

                transaction.update(requestRef, "status", if (accept) "accepted" else "rejected")
            }.await()

            Result.success(Unit)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun removeStudyGroupMember(
        groupId: String,
        studentId: String
    ): Result<Unit> {
        val userId = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Please sign in first."))

        return try {
            val groupRef = studyGroups.document(groupId)
            val userRef = firestore.collection("users").document(userId)
            val requestRef = firestore.collection("membershipRequests")
                .document("$groupId+$studentId")

            firestore.runTransaction { transaction ->
                val group = transaction.get(groupRef)
                val user = transaction.get(userRef)
                val request = transaction.get(requestRef)

                check(group.exists()) {
                    "Study group does not exist."
                }

                val isEnabledAdmin =
                    user.getString("role") == "ADMIN" && user.getBoolean("isEnabled") == true
                val isEnabledOwner =
                    group.getString("leaderId") == userId &&
                            user.getString("role") == "GROUP_LEADER" &&
                            user.getBoolean("isEnabled") == true
                val isSelfRemoval = studentId == userId
                check(isEnabledOwner || isEnabledAdmin || isSelfRemoval) {
                    "Only the member, owning group leader, or an enabled admin can remove members."
                }

                val members = (group.get("memberIds") as? List<*>).orEmpty()
                check(studentId in members) {
                    "This student is not a member of the study group."
                }

                transaction.update(groupRef, "memberIds", FieldValue.arrayRemove(studentId))
                if (request.getString("status") == "accepted") {
                    transaction.delete(requestRef)
                }
            }.await()

            Result.success(Unit)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun leaveStudyGroup(groupId: String): Result<Unit> {
        val userId = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Please sign in first."))
        return removeStudyGroupMember(groupId, userId)
    }


    // ###### Study Groups ######

    suspend fun createStudyGroup(
        group: StudyGroup
    ): Result<String> {
        return try {
            val userId = auth.currentUser?.uid
                ?: return Result.failure(
                    Exception("Please sign in first.")
                )

            val userDocument = firestore.collection("users")
                .document(userId)
                .get()
                .await()

            check(userDocument.getString("role") == "GROUP_LEADER") {
                "Only group leaders can create study groups."
            }

            require(group.name.isNotBlank()) {
                "Group name is required."
            }

            require(group.capacity > 0) {
                "Capacity must be greater than zero."
            }

            require(group.courseId.isNotBlank()) {
                "Please select a course."
            }

            val course = courses.document(group.courseId)
                .get()
                .await()

            check(course.exists()) {
                "Course does not exist."
            }

            val categoryId = course.getString("category").orEmpty()

            val categoryName = if (categoryId.isNotBlank()) {
                categories.document(categoryId)
                    .get()
                    .await()
                    .getString("name").orEmpty()
            } else {
                ""
            }

            val groupData = mapOf(
                "name" to group.name.trim(),
                "description" to group.description,
                "courseId" to group.courseId,
                "courseTitle" to course.getString("title").orEmpty(),
                "courseCode" to course.getString("code").orEmpty(),
                "categoryName" to categoryName,
                "leaderId" to userId,
                "meetingDetails" to group.meetingDetails,
                "capacity" to group.capacity,
                "active" to group.active,
                "memberIds" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp()
            )

            val document = studyGroups.add(groupData).await()

            Result.success(document.id)

        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }


    private fun studyGroupFromDocument(document: DocumentSnapshot): StudyGroup {
        return StudyGroup(
            id = document.id,
            name = document.getString("name").orEmpty(),
            description = document.getString("description").orEmpty(),
            courseId = document.getString("courseId").orEmpty(),
            courseTitle = document.getString("courseTitle").orEmpty(),
            courseCode = document.getString("courseCode").orEmpty(),
            categoryName = document.getString("categoryName").orEmpty(),
            leaderId = document.getString("leaderId").orEmpty(),
            meetingDetails = document.getString("meetingDetails").orEmpty(),
            capacity = document.getLong("capacity")?.toInt() ?: 0,
            active = document.getBoolean("active") ?: false,
            memberIds = (document.get("memberIds") as? List<*>)
                ?.filterIsInstance<String>() ?: emptyList()
        )
    }

    suspend fun getAllStudyGroups(): Result<List<StudyGroup>> {
        val userId = auth.currentUser?.uid
            ?: return Result.failure(Exception("Please sign in first."))

        return try {
            val user = firestore.collection("users").document(userId).get().await()
            check(user.getString("role") == "ADMIN" && user.getBoolean("isEnabled") == true) {
                "Only enabled admins can view all study groups."
            }

            val documents = studyGroups.get().await()
            Result.success(documents.documents.map(::studyGroupFromDocument))
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getMyStudyGroups(): Result<List<StudyGroup>> {
        return try {
            val userId = auth.currentUser?.uid
                ?: return Result.failure(
                    Exception("Please sign in first.")
                )

            val documents = studyGroups
                .whereEqualTo("leaderId", userId)
                .get()
                .await()

            val groups = documents.documents.map(::studyGroupFromDocument)

            Result.success(groups)

        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }


    suspend fun updateStudyGroup(
        group: StudyGroup
    ): Result<Unit> {
        return try {
            val userId = auth.currentUser?.uid
                ?: return Result.failure(
                    Exception("Please sign in first.")
                )

            require(group.name.isNotBlank()) {
                "Group name is required."
            }

            require(group.capacity > 0) {
                "Capacity must be greater than zero."
            }

            val reference = studyGroups.document(group.id)
            val userReference = firestore.collection("users").document(userId)

            firestore.runTransaction { transaction ->
                val document = transaction.get(reference)
                val user = transaction.get(userReference)

                check(document.exists()) {
                    "Study group does not exist."
                }

                val isEnabledAdmin =
                    user.getString("role") == "ADMIN" && user.getBoolean("isEnabled") == true
                check(document.getString("leaderId") == userId || isEnabledAdmin) {
                    "Only the owning group leader or an enabled admin can edit this group."
                }

                val members = document.get("memberIds") as? List<*>
                    ?: emptyList<String>()

                require(group.capacity >= members.size) {
                    "Capacity cannot be lower than the current member count."
                }

                transaction.update(
                    reference,
                    mapOf(
                        "name" to group.name.trim(),
                        "description" to group.description,
                        "meetingDetails" to group.meetingDetails,
                        "capacity" to group.capacity,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(Unit)

        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun setStudyGroupActive(
        groupId: String,
        active: Boolean
    ): Result<Unit> {
        return try {
            val userId = auth.currentUser?.uid
                ?: return Result.failure(
                    Exception("Please sign in first.")
                )

            val reference = studyGroups.document(groupId)
            val userReference = firestore.collection("users").document(userId)

            firestore.runTransaction { transaction ->
                val document = transaction.get(reference)
                val user = transaction.get(userReference)

                check(document.exists()) {
                    "Study group does not exist."
                }

                val isEnabledAdmin =
                    user.getString("role") == "ADMIN" && user.getBoolean("isEnabled") == true
                check(document.getString("leaderId") == userId || isEnabledAdmin) {
                    "Only the owning group leader or an enabled admin can change its status."
                }

                transaction.update(reference, "active", active)
            }.await()

            Result.success(Unit)

        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }


    suspend fun deleteStudyGroup(
        groupId: String
    ): Result<Unit> {
        return try {
            val userId = auth.currentUser?.uid
                ?: return Result.failure(
                    Exception("Please sign in first.")
                )

            val reference = studyGroups.document(groupId)
            val userReference = firestore.collection("users").document(userId)

            firestore.runTransaction { transaction ->
                val document = transaction.get(reference)
                val user = transaction.get(userReference)

                check(document.exists()) {
                    "Study group does not exist."
                }

                val isEnabledAdmin =
                    user.getString("role") == "ADMIN" && user.getBoolean("isEnabled") == true
                check(document.getString("leaderId") == userId || isEnabledAdmin) {
                    "Only the owning group leader or an enabled admin can delete this group."
                }

                transaction.delete(reference)
            }.await()

            Result.success(Unit)

        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

}