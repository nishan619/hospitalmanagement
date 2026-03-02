package com.example.hospitalmanagement.data.model

import com.google.firebase.Timestamp

data class Appointment(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val date: String = "",
    val time: String = "",
    val reason: String = "",
    val status: String = "pending", // "pending", "confirmed", "rejected"
    val createdAt: Timestamp = Timestamp.now()
)
