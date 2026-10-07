package com.example.studyhub.models

import kotlinx.serialization.Serializable

private val studentPermissions = setOf<Permission>(
    Permission.MANAGE_OWN_COURSES,
    Permission.MANAGE_OWN_ASSIGNMENTS,
    Permission.REQUEST_JOIN_GROUP
)

@Serializable
enum class UserRole(val permissions: Set<Permission>) {
    STUDENT(
        permissions = studentPermissions
    ),
    GROUP_LEADER(
        permissions = studentPermissions + setOf(
            Permission.CREATE_STUDY_GROUP,
            Permission.MANAGE_GROUP_MEMBERS

        )
    ),
    ADMIN(
        permissions = setOf(
            Permission.MANAGE_CATEGORIES,
            Permission.ENABLE_DISABLE_ACCOUNT,
            Permission.MODERATE_GROUPS,
            Permission.CREATE_STUDY_GROUP,
            Permission.VIEW_USERS,
        )
    );
}