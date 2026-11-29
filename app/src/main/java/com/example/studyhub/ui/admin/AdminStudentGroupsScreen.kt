package com.example.studyhub.ui.admin

import androidx.compose.runtime.Composable
import com.example.studyhub.ui.student.group.GroupManagementScreen

@Composable
fun AdminStudentGroupsScreen(
    onNavigateBack: () -> Unit
) {
    GroupManagementScreen(
        onNavigateBack = onNavigateBack,
        isAdmin = true
    )
}
