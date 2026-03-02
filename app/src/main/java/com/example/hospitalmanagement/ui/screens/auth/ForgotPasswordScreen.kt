package com.example.hospitalmanagement.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hospitalmanagement.ui.components.FormTextField
import com.example.hospitalmanagement.ui.components.GradientBackground
import com.example.hospitalmanagement.ui.components.RoundedButton
import com.example.hospitalmanagement.viewmodel.AuthViewModel

@Composable
fun ForgotPasswordScreen(
    viewModel: AuthViewModel,
    onNavigateBack: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Forgot Password",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Enter your email to receive a reset link",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(48.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FormTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email"
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    if (isLoading) {
                        CircularProgressIndicator()
                    } else {
                        RoundedButton(
                            text = "SEND RESET EMAIL",
                            onClick = { viewModel.resetPassword(email) },
                            containerColor = com.example.hospitalmanagement.ui.theme.BluePrimary,
                            contentColor = Color.White
                        )
                    }

                    error?.let {
                        Text(it, color = if (it.contains("sent", true)) com.example.hospitalmanagement.ui.theme.Success else Color.Red, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            TextButton(onClick = onNavigateBack) {
                Text("Back to Login", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
