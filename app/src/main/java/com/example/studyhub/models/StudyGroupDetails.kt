package com.example.studyhub.models

data class StudyGroupDetails(
    val group: StudyGroup,
    val members: List<User>,
    val canViewMembers: Boolean
)
