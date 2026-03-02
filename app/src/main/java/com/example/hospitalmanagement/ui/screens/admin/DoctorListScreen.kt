package com.example.hospitalmanagement.ui.screens.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hospitalmanagement.data.model.Doctor
import com.example.hospitalmanagement.ui.components.ConfirmationDialog
import com.example.hospitalmanagement.ui.components.DoctorCard
import com.example.hospitalmanagement.ui.theme.BluePrimary
import com.example.hospitalmanagement.viewmodel.DoctorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorListScreen(
    viewModel: DoctorViewModel,
    isAdmin: Boolean = true,
    onNavigateToAddEdit: (String?) -> Unit,
    onNavigateBack: () -> Unit
) {
    val doctors by viewModel.doctors.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var doctorToDelete by remember { mutableStateOf<Doctor?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isAdmin) "Manage Doctors" else "Our Doctors") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BluePrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = { onNavigateToAddEdit(null) },
                    containerColor = BluePrimary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Doctor")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (doctors.isEmpty()) {
                Text(
                    text = "No doctors available",
                    modifier = Modifier.align(Alignment.Center),
                    fontSize = 18.sp,
                    color = Color.Gray
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(doctors, key = { it.id }) { doctor ->
                        DoctorCard(
                            doctor = doctor,
                            isAdmin = isAdmin,
                            onEdit = { onNavigateToAddEdit(doctor.id) },
                            onDelete = { doctorToDelete = doctor },
                            onClick = { if (!isAdmin) onNavigateToAddEdit(doctor.id) }
                        )
                    }
                }
            }
        }

        doctorToDelete?.let { doctor ->
            ConfirmationDialog(
                title = "Delete Doctor",
                message = "Are you sure you want to remove Dr. ${doctor.name}?",
                onConfirm = {
                    viewModel.deleteDoctor(doctor.id)
                    doctorToDelete = null
                },
                onDismiss = { doctorToDelete = null }
            )
        }
    }
}
