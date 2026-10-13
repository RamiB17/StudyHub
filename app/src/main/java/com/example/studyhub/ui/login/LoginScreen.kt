package com.example.studyhub.ui.login

import android.util.Patterns.EMAIL_ADDRESS
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import com.example.studyhub.models.User
import kotlinx.coroutines.launch


@Composable
fun LoginScreen(
    onNavigateToCreate: () -> Unit,
    onLoginSuccess: (User) -> Unit = {},
    repository: FirebaseAuthRepository = remember { FirebaseAuthRepository() }
) {
    val scope = rememberCoroutineScope()
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var usernameError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.welcome_back),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
        )

        OutlinedTextField(
            value = username,
            onValueChange = {
                username = it
                usernameError = false
                loginError = null
            },
            label = {
                Text(
                    text = stringResource(R.string.username)
                )
            },
            singleLine = true,
            isError = usernameError,
            supportingText = {
                if (usernameError) {
                    Text(text = stringResource(R.string.invalid_username))

                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .onFocusChanged { state ->
                    if (!state.isFocused && username.isNotEmpty()) {
                        usernameError = username.isBlank()
                    }
                }
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                passwordError = false
                loginError = null
            },
            label = {
                Text(
                    text = stringResource(R.string.password)
                )
            },
            visualTransformation = PasswordVisualTransformation(),
            isError = passwordError,
            supportingText = {
                if (passwordError) {
                    Text(
                        text = stringResource(R.string.invalid_password)
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )

        if (loginError != null) {
            Text(
                text = loginError!!,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Button(
            onClick = {
                loginError = null
                passwordError = password.isEmpty()
                usernameError = username.isBlank()

                if (!usernameError && !passwordError) {
                    scope.launch {
                        val result = repository.login(
                            username = username.trim(),
                            password = password
                        )

                        result
                            .onSuccess { user ->
                                onLoginSuccess(user)
                            }
                            .onFailure { exception ->
                                loginError = exception.message
                                    ?: "Invalid username or password"
                            }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.login)
            )
        }
        TextButton(
            onClick = {
                onNavigateToCreate()
            }
        ) {
            Text(
                text = stringResource(R.string.no_account),
            )
        }
    }
}

fun invalidEmail(email: String): Boolean {
    return email.isEmpty() || !EMAIL_ADDRESS
        .matcher(email)
        .matches()
}