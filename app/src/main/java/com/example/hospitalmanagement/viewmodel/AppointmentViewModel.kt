package com.example.hospitalmanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hospitalmanagement.data.model.Appointment
import com.example.hospitalmanagement.data.repository.AppointmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AppointmentViewModel(private val repository: AppointmentRepository = AppointmentRepository()) : ViewModel() {

    private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())
    val appointments: StateFlow<List<Appointment>> = _appointments.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun getAppointmentsByUser(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAppointmentsByUser(userId).collectLatest {
                _appointments.value = it
                _isLoading.value = false
            }
        }
    }

    fun getAllAppointments() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAllAppointments().collectLatest {
                _appointments.value = it
                _isLoading.value = false
            }
        }
    }

    fun createAppointment(appointment: Appointment) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.createAppointment(appointment).onFailure {
                _error.value = it.message ?: "Failed to book appointment"
            }
            _isLoading.value = false
        }
    }

    fun updateAppointment(appointment: Appointment) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.updateAppointment(appointment).onFailure {
                _error.value = it.message ?: "Failed to update appointment"
            }
            _isLoading.value = false
        }
    }

    fun deleteAppointment(appointmentId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.deleteAppointment(appointmentId).onFailure {
                _error.value = it.message ?: "Failed to delete appointment"
            }
            _isLoading.value = false
        }
    }

    fun updateStatus(appointmentId: String, status: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.updateStatus(appointmentId, status).onFailure {
                _error.value = it.message ?: "Failed to update status"
            }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}
