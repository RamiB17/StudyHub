package com.example.studyhub.models

data class StudyGroup(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val courseCode: String = "",
    val categoryName: String = "",
    val leaderId: String = "",
    val meetingDetails: String = "",
    val capacity: Int = 0,
    val active: Boolean = true,
    val memberIds: List<String> = emptyList()
)
