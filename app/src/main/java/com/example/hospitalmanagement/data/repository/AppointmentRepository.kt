package com.example.hospitalmanagement.data.repository

import com.example.hospitalmanagement.data.model.Appointment
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AppointmentRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val appointmentsCollection = firestore.collection("appointments")

    suspend fun createAppointment(appointment: Appointment): Result<Unit> {
        return try {
            val docRef = appointmentsCollection.document()
            appointmentsCollection.document(docRef.id).set(appointment.copy(id = docRef.id)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAppointment(appointment: Appointment): Result<Unit> {
        return try {
            // Check business rule: user can edit only if status is pending
            // But usually this check is done in VM or UI. 
            // Here we just perform the update.
            appointmentsCollection.document(appointment.id).set(appointment).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAppointment(appointmentId: String): Result<Unit> {
        return try {
            appointmentsCollection.document(appointmentId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateStatus(appointmentId: String, status: String): Result<Unit> {
        return try {
            appointmentsCollection.document(appointmentId).update("status", status).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAppointmentsByUser(userId: String): Flow<List<Appointment>> = callbackFlow {
        val subscription = appointmentsCollection
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.toObjects(Appointment::class.java))
                }
            }
        awaitClose { subscription.remove() }
    }

    fun getAllAppointments(): Flow<List<Appointment>> = callbackFlow {
        val subscription = appointmentsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.toObjects(Appointment::class.java))
                }
            }
        awaitClose { subscription.remove() }
    }
}
