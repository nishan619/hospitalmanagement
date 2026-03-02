package com.example.hospitalmanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hospitalmanagement.data.model.Doctor
import com.example.hospitalmanagement.data.repository.DoctorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class DoctorViewModel(private val repository: DoctorRepository = DoctorRepository()) : ViewModel() {

    private val _doctors = MutableStateFlow<List<Doctor>>(emptyList())
    val doctors: StateFlow<List<Doctor>> = _doctors.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        getDoctors()
    }

    private fun getDoctors() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getDoctors().collectLatest {
                _doctors.value = it
                _isLoading.value = false
            }
        }
    }

    fun addDoctor(doctor: Doctor) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.addDoctor(doctor).onFailure {
                _error.value = it.message ?: "Failed to add doctor"
            }
            _isLoading.value = false
        }
    }

    fun updateDoctor(doctor: Doctor) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.updateDoctor(doctor).onFailure {
                _error.value = it.message ?: "Failed to update doctor"
            }
            _isLoading.value = false
        }
    }

    fun deleteDoctor(doctorId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.deleteDoctor(doctorId).onFailure {
                _error.value = it.message ?: "Failed to delete doctor"
            }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}
