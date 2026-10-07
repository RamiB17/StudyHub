package com.example.studyhub.ui.home

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(userId: String) {
    //TODO: need to add view model to get the user's data

    Text(
        text = "Welcome to StudyHub ",
        modifier = Modifier
            .fillMaxWidth()
            .padding(35.dp),
        textAlign = TextAlign.Center
    )
}