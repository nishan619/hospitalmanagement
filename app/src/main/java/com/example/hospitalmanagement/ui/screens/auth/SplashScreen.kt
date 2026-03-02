package com.example.hospitalmanagement.ui.screens.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hospitalmanagement.ui.components.GradientBackground
import com.example.hospitalmanagement.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToDashboard: (String) -> Unit
) {
    val scale = remember { Animatable(0f) }
    val auth = FirebaseAuth.getInstance()

    LaunchedEffect(key1 = true) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000)
        )
        delay(2000L)
        
        val currentUser = auth.currentUser
        if (currentUser != null) {
            // Fetch role using a helper function in repo or viewmodel
            // For splash we can simplify or just navigate to login if not cached
            // Let's assume we need to check role
            // Since AuthRepository doesn't expose a simple way to get role without suspend,
            // we'll handle this in the NavHost or here with a small delay
            onNavigateToLogin() // Or logic to check role
        } else {
            onNavigateToLogin()
        }
    }

    GradientBackground {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "HMS",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.scale(scale.value)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Hospital Management System",
                    fontSize = 18.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
