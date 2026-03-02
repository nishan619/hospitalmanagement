package com.example.hospitalmanagement.ui.screens.user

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hospitalmanagement.data.model.Appointment
import com.example.hospitalmanagement.ui.components.FormTextField
import com.example.hospitalmanagement.ui.components.RoundedButton
import com.example.hospitalmanagement.ui.theme.BluePrimary
import com.example.hospitalmanagement.viewmodel.AppointmentViewModel
import com.example.hospitalmanagement.viewmodel.AuthViewModel
import com.example.hospitalmanagement.viewmodel.DoctorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookEditAppointmentScreen(
    viewModel: AppointmentViewModel,
    doctorViewModel: DoctorViewModel,
    authViewModel: AuthViewModel,
    appointmentId: String? = null,
    doctorId: String? = null,
    onNavigateBack: () -> Unit
) {
    val doctors by doctorViewModel.doctors.collectAsState()
    val appointments by viewModel.appointments.collectAsState()
    val user by authViewModel.currentUser.collectAsState()
    
    val existingAppointment = appointments.find { it.id == appointmentId }
    val selectedDoctor = doctors.find { it.id == (doctorId ?: existingAppointment?.doctorId) }

    var date by remember { mutableStateOf(existingAppointment?.date ?: "") }
    var time by remember { mutableStateOf(existingAppointment?.time ?: "") }
    var reason by remember { mutableStateOf(existingAppointment?.reason ?: "") }
    
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (appointmentId == null) "Book Appointment" else "Edit Appointment") },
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
            selectedDoctor?.let {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = BluePrimary.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Doctor: Dr. ${it.name}", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = BluePrimary)
                        Text(text = "Specialization: ${it.specialization}", fontSize = 14.sp)
                        Text(text = "Fee: $${it.fee}", fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    }
                }
            }

            FormTextField(value = date, onValueChange = { date = it }, label = "Date (e.g. Oct 25, 2023)")
            FormTextField(value = time, onValueChange = { time = it }, label = "Time (e.g. 10:30 AM)")
            FormTextField(value = reason, onValueChange = { reason = it }, label = "Reason for visit")
            
            Spacer(modifier = Modifier.height(24.dp))
            
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                RoundedButton(
                    text = if (appointmentId == null) "CONFIRM BOOKING" else "UPDATE APPOINTMENT",
                    onClick = {
                        if (user != null && selectedDoctor != null) {
                            val appointment = Appointment(
                                id = appointmentId ?: "",
                                userId = user!!.uid,
                                userName = user!!.name,
                                doctorId = selectedDoctor.id,
                                doctorName = selectedDoctor.name,
                                date = date,
                                time = time,
                                reason = reason,
                                status = existingAppointment?.status ?: "pending"
                            )
                            if (appointmentId == null) {
                                viewModel.createAppointment(appointment)
                            } else {
                                viewModel.updateAppointment(appointment)
                            }
                            onNavigateBack()
                        }
                    },
                    containerColor = BluePrimary,
                    contentColor = Color.White,
                    enabled = date.isNotEmpty() && time.isNotEmpty() && reason.isNotEmpty()
                )
            }
        }
    }
}
