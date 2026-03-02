package com.example.hospitalmanagement.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hospitalmanagement.ui.components.GradientBackground
import com.example.hospitalmanagement.viewmodel.AuthViewModel

@Composable
fun AdminDashboard(
    authViewModel: AuthViewModel,
    onNavigateToDoctorList: () -> Unit,
    onNavigateToAppointmentList: () -> Unit,
    onLogout: () -> Unit
) {
    val user by authViewModel.currentUser.collectAsState()

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Admin Panel",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                IconButton(onClick = {
                    authViewModel.logout()
                    onLogout()
                }) {
                    Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.White)
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Welcome, ${user?.name ?: "Admin"}",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.height(48.dp))

            DashboardCard(
                title = "Manage Doctors",
                description = "Add, update or remove doctors",
                onClick = onNavigateToDoctorList
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            DashboardCard(
                title = "Manage Appointments",
                description = "Confirm or reject patient requests",
                onClick = onNavigateToAppointmentList
            )
        }
    }
}

@Composable
fun DashboardCard(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(text = title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = com.example.hospitalmanagement.ui.theme.BluePrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = description, fontSize = 14.sp, color = Color.Gray)
        }
    }
}
