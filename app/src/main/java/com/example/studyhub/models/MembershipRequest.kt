package com.example.studyhub.models

data class MembershipRequest(
    val groupId: String,
    val groupName: String,
    val status: String,
    val studentId: String ="",
    val studentName: String = "",
)