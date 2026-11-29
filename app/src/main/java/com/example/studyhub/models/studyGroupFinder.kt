package com.example.studyhub.models

data class StudyGroupFinder(
    val id: String,
    val name: String,
    val title: String,
    val code: String,
    val fieldName: String,
    val leaderId: String,
    val memberCount: Int,
    val capacity: Int,
)