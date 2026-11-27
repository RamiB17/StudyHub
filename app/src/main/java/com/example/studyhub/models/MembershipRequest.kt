package com.example.studyhub.models

data class MembershipRequest(
    val groupId: String,
    val groupName: String,
    val status: String,
    val student: User
) {
    val studentId: String
        get() = student.id
}