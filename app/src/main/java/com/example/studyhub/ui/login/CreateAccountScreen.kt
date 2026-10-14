
package com.example.studyhub.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyhub.R
import com.example.studyhub.data.FirebaseAuthRepository
import com.example.studyhub.models.UserRole
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAccountScreen(
    onNavigateBack: () -> Unit,
    onAccountCreated: () -> Unit = onNavigateBack,
    repository: FirebaseAuthRepository = remember { FirebaseAuthRepository() }
) {
    val scope = rememberCoroutineScope()

    var username by remember { mutableStateOf("") }
    var studentNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    // Study Group Leader checkbox state
    var isStudyGroupLeader by remember { mutableStateOf(false) }

    var registrationError by remember { mutableStateOf<String?>(null) }

    var usernameError by remember { mutableStateOf(false) }
    var studentNumberError by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var confirmPasswordError by remember { mutableStateOf(false) }

    var usernameFocused by remember { mutableStateOf(false) }
    var studentNumberFocused by remember { mutableStateOf(false) }
    var emailFocused by remember { mutableStateOf(false) }
    var passwordFocused by remember { mutableStateOf(false) }
    var confirmPasswordFocused by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = "Account Registration")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = stringResource(R.string.create_account),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            // Username
            OutlinedTextField(
                value = username,
                onValueChange = {
                    username = it
                    usernameError = false
                },
                label = {
                    Text(text = stringResource(R.string.username))
                },
                singleLine = true,
                isError = usernameError,
                supportingText = {
                    if (usernameError) {
                        Text(
                            text = stringResource(R.string.invalid_username)
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            usernameFocused = true
                        } else if (usernameFocused) {
                            usernameError = username.isBlank()
                        }
                    }
            )

            // Student Number
            OutlinedTextField(
                value = studentNumber,
                onValueChange = {
                    studentNumber = it
                    studentNumberError = false
                },
                label = {
                    Text(text = stringResource(R.string.student_number))
                },
                singleLine = true,
                isError = studentNumberError,
                supportingText = {
                    if (studentNumberError) {
                        Text(
                            text = stringResource(
                                R.string.invalid_student_number
                            )
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            studentNumberFocused = true
                        } else if (studentNumberFocused) {
                            studentNumberError =
                                invalidStudentNumber(studentNumber)
                        }
                    }
            )

            // Email
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    emailError = false
                },
                label = {
                    Text(text = stringResource(R.string.email))
                },
                singleLine = true,
                isError = emailError,
                supportingText = {
                    if (emailError) {
                        Text(
                            text = stringResource(R.string.invalid_email)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            emailFocused = true
                        } else if (emailFocused) {
                            emailError = invalidEmail(email)
                        }
                    }
            )

            // Password
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    passwordError = false
                },
                label = {
                    Text(text = stringResource(R.string.password))
                },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                isError = passwordError,
                supportingText = {
                    if (passwordError) {
                        Text(
                            text = stringResource(
                                R.string.invalid_password_creation
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            passwordFocused = true
                        } else if (passwordFocused) {
                            passwordError = password.length < 6
                        }
                    }
            )

            // Confirm Password
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    confirmPasswordError = false
                },
                label = {
                    Text(
                        text = stringResource(R.string.confirm_password)
                    )
                },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                isError = confirmPasswordError,
                supportingText = {
                    if (confirmPasswordError) {
                        Text(
                            text = stringResource(
                                R.string.not_matching_password
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            confirmPasswordFocused = true
                        } else if (confirmPasswordFocused) {
                            confirmPasswordError =
                                confirmPassword != password ||
                                        confirmPassword.isBlank()
                        }
                    }
            )

            // Study Group Leader Checkbox
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isStudyGroupLeader,
                    onCheckedChange = {
                        isStudyGroupLeader = it
                    }
                )

                Text(
                    text = "Register as Study Group Leader",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            // Display registration errors
            if (registrationError != null) {
                Text(
                    text = registrationError!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Create Account
            Button(
                onClick = {
                    registrationError = null

                    usernameError = username.isBlank()
                    studentNumberError =
                        invalidStudentNumber(studentNumber)
                    emailError = invalidEmail(email)
                    passwordError = password.length < 6
                    confirmPasswordError =
                        confirmPassword != password ||
                                confirmPassword.isBlank()

                    if (
                        !usernameError &&
                        !studentNumberError &&
                        !emailError &&
                        !passwordError &&
                        !confirmPasswordError
                    ) {

                        // Determine account role
                        val selectedRole = if (isStudyGroupLeader) {
                            UserRole.GROUP_LEADER
                        } else {
                            UserRole.STUDENT
                        }

                        scope.launch {
                            val result = repository.register(
                                username = username,
                                studentNumber = studentNumber,
                                email = email,
                                password = password,
                                role = selectedRole
                            )

                            result
                                .onSuccess {
                                    onAccountCreated()
                                }
                                .onFailure {
                                    registrationError =
                                        it.message
                                            ?: "Unable to create account"
                                }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Text(
                    text = stringResource(R.string.create_account)
                )
            }
        }
    }
}

// Student number validation
fun invalidStudentNumber(studentNumber: String): Boolean {
    return studentNumber.length != 9 ||
            !studentNumber.all { it.isDigit() }
}
