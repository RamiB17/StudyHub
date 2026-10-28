package com.example.studyhub.models

import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: String,
    val title: String,
    val description: String,
    val status: String,
    val dueDate: Date,
) 
