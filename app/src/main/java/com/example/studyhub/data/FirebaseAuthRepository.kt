package com.example.studyhub.data

import com.example.studyhub.models.User
import com.example.studyhub.models.UserRole
import com.example.studyhub.validation.isValidUsername
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val users = firestore.collection("users")
    private val usernames = firestore.collection("usernames")
    suspend fun register(
        username: String,
        studentNumber: String,
        email: String,
        password: String,
        role: UserRole
    ): Result<User> {
        return try {
            val normalizedUsername = username.trim().lowercase()
            if (!isValidUsername(normalizedUsername)) {
                return Result.failure(
                    IllegalArgumentException(
                        "Username must be 3-20 characters and contain only letters, numbers, or underscores."
                    )
                )
            }
            if (usernames.document(normalizedUsername).get().await().exists()) {
                return Result.failure(Exception("Username already exists"))
            }

            val authResult = auth.createUserWithEmailAndPassword(
                email.trim(),
                password
            ).await()

            val firebaseUser = authResult.user
                ?: return Result.failure(Exception("Account creation failed"))

            val uid = firebaseUser.uid

            val userData = mapOf(
                "username" to normalizedUsername,
                "studentNumber" to studentNumber,
                "email" to email.trim(),
                "role" to role.name,
                "isEnabled" to true
            )

            val usernameData = mapOf(
                "uid" to uid,
                "email" to email.trim()
            )

            firestore.runBatch { batch ->
                batch.set(users.document(uid), userData)
                batch.set(usernames.document(normalizedUsername), usernameData)
            }.await()

            Result.success(
                User(
                    id = uid,
                    username = normalizedUsername,
                    studentNumber = studentNumber,
                    email = email.trim(),
                    role = role
                )
            )
        } catch (exception: Exception) {
            auth.currentUser?.delete()
            Result.failure(exception)
        }
    }

    suspend fun login(
        username: String,
        password: String
    ): Result<User> {
        return try {
            val normalizedUsername = username.trim().lowercase()

            if (normalizedUsername.isBlank() || normalizedUsername.contains("/")) {
                return Result.failure(Exception("Invalid username or password"))
            }

            val usernameDocument = usernames
                .document(normalizedUsername)
                .get()
                .await()

            if (!usernameDocument.exists()) {
                return Result.failure(Exception("Invalid username or password"))
            }

            val email = usernameDocument.getString("email")
                ?: return Result.failure(
                    Exception("Invalid username or password")
                )

            auth.signInWithEmailAndPassword(email, password).await()

            val firebaseUser = auth.currentUser
                ?: return Result.failure(Exception("Login failed"))

            val userDocument = users
                .document(firebaseUser.uid)
                .get()
                .await()

            if (!userDocument.exists()) {
                auth.signOut()
                return Result.failure(Exception("User profile not found"))
            }

            val isEnabled = userDocument.getBoolean("isEnabled") ?: false
            if (!isEnabled) {
                auth.signOut()
                return Result.failure(Exception("This account is disabled"))
            }

            val roleName = userDocument.getString("role")
                ?: return Result.failure(Exception("User role not found"))

            val user = User(
                id = firebaseUser.uid,
                username = userDocument.getString("username").orEmpty(),
                studentNumber = userDocument.getString("studentNumber").orEmpty(),
                email = userDocument.getString("email").orEmpty(),
                role = UserRole.valueOf(roleName),
                isEnabled = userDocument.getBoolean("isEnabled") ?: false
            )

            Result.success(user)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getUser(userId: String): Result<User> {
        return try {
            val userDocument = users.document(userId).get().await()
            if (!userDocument.exists()) {
                return Result.failure(Exception("User profile not found"))
            }

            val roleName = userDocument.getString("role")
                ?: return Result.failure(Exception("User role not found"))

            Result.success(
                User(
                    id = userId,
                    username = userDocument.getString("username").orEmpty(),
                    studentNumber = userDocument.getString("studentNumber").orEmpty(),
                    email = userDocument.getString("email").orEmpty(),
                    role = UserRole.valueOf(roleName),
                    isEnabled = userDocument.getBoolean("isEnabled") ?: false
                )
            )
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getCurrentUser(): Result<User> {
        if (auth.currentUser == null) {
            return Result.failure(Exception("No user is currently logged in"))
        }

        return getUser(auth.currentUser!!.uid)
    }

    suspend fun getListOfUsers(): Result<List<User>> {
        return try {
            val userSnapshot = users.get().await()

            val userList = userSnapshot.documents.mapNotNull { document ->
                val role = try {
                    UserRole.valueOf(document.getString("role") ?: "")
                } catch (_: IllegalArgumentException) {
                    UserRole.STUDENT
                }

                User(
                    id = document.id,
                    username = document.getString("username").orEmpty(),
                    studentNumber = document.getString("studentNumber").orEmpty(),
                    email = document.getString("email").orEmpty(),
                    role = role,
                    isEnabled = document.getBoolean("isEnabled") ?: true
                )
            }

            Result.success(
                userList
            )
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    fun signOut() {
        auth.signOut()
    }

    suspend fun deleteUser(userId: String): Result<Unit> {
        if (userId == auth.currentUser?.uid) {
            return Result.failure(Exception("Cannot delete the currently logged-in user"))
        }

        return try {
            val userDocument = users.document(userId).get().await()
            val username = userDocument.getString("username")

            if (username != null) {
                usernames.document(username).delete().await()
            }
            users.document(userId).delete().await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun setUserEnabled(userId: String, enabled: Boolean): Result<Unit> {
        if (userId == auth.currentUser?.uid) {
            return Result.failure(Exception("Cannot change the status of the currently logged-in user"))
        }

        return try {
            users.document(userId)
                .update("isEnabled", enabled)
                .await()
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}