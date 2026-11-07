package com.example.studyhub.models

import kotlinx.serialization.Serializable

@Serializable
data class Course(
    val id: String,
    val title: String,
    val code: String,
    val imageIndex: Int = 1,
    val category: Category,
    val term: String,
    val location: String?,
    val owner: User
) 
