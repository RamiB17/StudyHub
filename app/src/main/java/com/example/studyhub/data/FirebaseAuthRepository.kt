package com.example.studyhub.data

import com.example.studyhub.models.User
import com.example.studyhub.models.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val users = firestore.collection("users")
    private val names = firestore.collection("names")
    suspend fun register(
        name: String,
        studentNumber: String,
        email: String,
        password: String,
        role: UserRole
    ): Result<User> {
        return try {
            val normalizedName = name.trim().lowercase()
            if (names.document(normalizedName).get().await().exists()) {
                return Result.failure(Exception("Name already exists"))
            }

            val authResult = auth.createUserWithEmailAndPassword(
                email.trim(),
                password
            ).await()

            val firebaseUser = authResult.user
                ?: return Result.failure(Exception("Account creation failed"))

            val uid = firebaseUser.uid

            val userData = mapOf(
                "name" to normalizedName,
                "email" to email.trim(),
                "role" to role.name,
                "isEnabled" to true
            )

            val nameData = mapOf(
                "uid" to uid,
                "email" to email.trim()
            )

            firestore.runBatch { batch ->
                batch.set(users.document(uid), userData)
                batch.set(names.document(normalizedName), nameData)
            }.await()

            Result.success(
                User(
                    id = uid,
                    name = normalizedName,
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
            val normalizedName = username.trim().lowercase()

            if (normalizedName.isBlank() || normalizedName.contains("/")) {
                return Result.failure(Exception("Invalid username or password"))
            }

            val nameDocument = names
                .document(normalizedName)
                .get()
                .await()

            if (!nameDocument.exists()) {
                return Result.failure(Exception("Invalid username or password"))
            }

            val email = nameDocument.getString("email")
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
                name = userDocument.getString("name").orEmpty(),
                studentNumber = userDocument.getString("studentNumber").orEmpty(),
                email = userDocument.getString("email").orEmpty(),
                role = UserRole.valueOf(roleName),
                isEnabled = isEnabled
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
                    name = userDocument.getString("name").orEmpty(),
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
                    name = document.getString("name").orEmpty(),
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
}