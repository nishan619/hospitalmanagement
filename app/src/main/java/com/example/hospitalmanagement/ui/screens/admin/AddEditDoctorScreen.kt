package com.example.hospitalmanagement.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hospitalmanagement.data.model.Doctor
import com.example.hospitalmanagement.ui.components.FormTextField
import com.example.hospitalmanagement.ui.components.RoundedButton
import com.example.hospitalmanagement.ui.theme.BluePrimary
import com.example.hospitalmanagement.viewmodel.DoctorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditDoctorScreen(
    viewModel: DoctorViewModel,
    doctorId: String? = null,
    onNavigateBack: () -> Unit
) {
    val doctors by viewModel.doctors.collectAsState()
    val existingDoctor = doctors.find { it.id == doctorId }

    var name by remember { mutableStateOf(existingDoctor?.name ?: "") }
    var specialization by remember { mutableStateOf(existingDoctor?.specialization ?: "") }
    var experience by remember { mutableStateOf(existingDoctor?.experience?.toString() ?: "") }
    var fee by remember { mutableStateOf(existingDoctor?.fee?.toString() ?: "") }
    
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (doctorId == null) "Add Doctor" else "Edit Doctor") },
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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FormTextField(value = name, onValueChange = { name = it }, label = "Doctor Name")
            FormTextField(value = specialization, onValueChange = { specialization = it }, label = "Specialization")
            FormTextField(value = experience, onValueChange = { experience = it }, label = "Experience (Years)", keyboardType = KeyboardType.Number)
            FormTextField(value = fee, onValueChange = { fee = it }, label = "Consultation Fee ($)", keyboardType = KeyboardType.Decimal)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                RoundedButton(
                    text = if (doctorId == null) "SAVE DOCTOR" else "UPDATE DOCTOR",
                    onClick = {
                        val doctor = Doctor(
                            id = doctorId ?: "",
                            name = name,
                            specialization = specialization,
                            experience = experience.toIntOrNull() ?: 0,
                            fee = fee.toDoubleOrNull() ?: 0.0
                        )
                        if (doctorId == null) viewModel.addDoctor(doctor) else viewModel.updateDoctor(doctor)
                        onNavigateBack()
                    },
                    containerColor = BluePrimary,
                    contentColor = Color.White
                )
            }
        }
    }
}
