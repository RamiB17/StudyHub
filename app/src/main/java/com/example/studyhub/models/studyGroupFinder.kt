package com.example.studyhub.models

import kotlinx.serialization.Serializable;

data class studyGroupFinder(
    val id: String,
    val name: String,
    val title: String,
    val code: String,
    val fieldName: String,
)
{
}