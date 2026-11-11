package com.example.studyhub.models

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.util.Date

@Serializable
data class Task(
    val id: String,
    val course: Course,
    val title: String,
    val description: String,
    val status: String,
    @Contextual
    val dueDate: Date,
    val createdBy: User? = null,
) 
