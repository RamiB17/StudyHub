package com.example.studyhub.validation

const val MIN_USERNAME_LENGTH = 3
const val MAX_USERNAME_LENGTH = 20
const val MAX_CATEGORY_NAME_LENGTH = 50
const val MAX_CATEGORY_DESCRIPTION_LENGTH = 500

private val usernamePattern = Regex("[A-Za-z0-9_]+")
private val courseCodePattern = Regex("[A-Za-z]{3}[0-9]{4}")
private val termPattern = Regex("[0-9]{4}")

fun isValidUsername(username: String): Boolean {
    return username.length in MIN_USERNAME_LENGTH..MAX_USERNAME_LENGTH &&
            usernamePattern.matches(username)
}

fun isValidCourseCode(code: String): Boolean {
    return courseCodePattern.matches(code.trim())
}

fun isValidTerm(term: String): Boolean {
    return termPattern.matches(term.trim())
}
