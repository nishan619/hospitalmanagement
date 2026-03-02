package com.example.hospitalmanagement.data.repository

import com.example.hospitalmanagement.data.model.Doctor
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class DoctorRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val doctorsCollection = firestore.collection("doctors")

    suspend fun addDoctor(doctor: Doctor): Result<Unit> {
        return try {
            val docRef = doctorsCollection.document()
            doctorsCollection.document(docRef.id).set(doctor.copy(id = docRef.id)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateDoctor(doctor: Doctor): Result<Unit> {
        return try {
            doctorsCollection.document(doctor.id).set(doctor).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteDoctor(doctorId: String): Result<Unit> {
        return try {
            doctorsCollection.document(doctorId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getDoctors(): Flow<List<Doctor>> = callbackFlow {
        val subscription = doctorsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val doctors = snapshot.toObjects(Doctor::class.java)
                trySend(doctors)
            }
        }
        awaitClose { subscription.remove() }
    }
}
