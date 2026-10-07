package com.example.studyhub.models

import kotlinx.serialization.Serializable

@Serializable
enum class Permission {
    MANAGE_OWN_COURSES,
    MANAGE_OWN_ASSIGNMENTS,
    REQUEST_JOIN_GROUP,
    CREATE_STUDY_GROUP,
    MANAGE_GROUP_MEMBERS,
    MANAGE_CATEGORIES,
    VIEW_USERS,
    ENABLE_DISABLE_ACCOUNT,
    MODERATE_GROUPS,
}