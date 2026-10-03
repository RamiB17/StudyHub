package com.example.studyhub.models

data class User(
    val id: String,
    val name: String,
    val studentNumber: String,
    val email: String,
    val role: UserRole,
    val isEnabled: Boolean = true
) {
    fun hasPermission(permission: Permission): Boolean {
        return role.permissions.contains(permission)
    }
}
