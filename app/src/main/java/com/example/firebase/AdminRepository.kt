package com.example.firebase

import android.content.Context
import com.example.R
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Firestore repository exclusively for the verified VelaCare Admin Panel.
 * Every stream and write validates [isCurrentUserVerifiedAdmin] client-side in addition
 * to server-side enforcement in firestore.rules.
 */
class AdminRepository(context: Context) {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    )
    private val partnerRepository = PartnerRepository(context)

    fun observeAllDoctors(): Flow<List<PartnerDoctor>> =
        partnerRepository.observeAllDoctorsForAdmin()

    fun observeAllMedicalStores(): Flow<List<PartnerMedicalStore>> =
        partnerRepository.observeAllMedicalStoresForAdmin()

    fun observeAllDiagnosticCenters(): Flow<List<PartnerDiagnosticCenter>> =
        partnerRepository.observeAllDiagnosticCentersForAdmin()

    fun observeAllUsers(): Flow<List<AdminUserRecord>> {
        if (!isCurrentUserVerifiedAdmin()) return emptyFlow()
        return db.collection(COLLECTION_USERS)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { it.toAdminUserSafe() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                handleFirestoreError(error, OperationType.LIST, COLLECTION_USERS)
                throw error
            }
    }

    fun observeAllBookings(): Flow<List<AdminBookingRecord>> {
        if (!isCurrentUserVerifiedAdmin()) return emptyFlow()
        return db.collection(COLLECTION_BOOKINGS)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { it.toAdminBookingSafe() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                handleFirestoreError(error, OperationType.LIST, COLLECTION_BOOKINGS)
                throw error
            }
    }

    suspend fun setPartnerStatus(
        collectionName: String,
        docId: String,
        newStatus: PartnerStatus
    ): Result<Unit> {
        if (!isCurrentUserVerifiedAdmin()) {
            return Result.failure(SecurityException("Admin access required."))
        }
        return partnerRepository.setPartnerStatus(collectionName, docId, newStatus)
    }

    suspend fun updateBookingStatus(
        bookingId: String,
        newStatus: BookingStatus
    ): Result<Unit> = try {
        if (!isCurrentUserVerifiedAdmin()) {
            return Result.failure(SecurityException("Admin access required."))
        }
        db.collection(COLLECTION_BOOKINGS)
            .document(bookingId)
            .update(
                hashMapOf<String, Any>(
                    "status" to newStatus.rawValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "$COLLECTION_BOOKINGS/$bookingId")
        Result.failure(e)
    }

    private fun DocumentSnapshot.toAdminUserSafe(): AdminUserRecord? {
        val data = data ?: return null
        return AdminUserRecord(
            id = id,
            userId = (data["userId"] as? String).orEmpty().ifBlank { id },
            displayName = (data["displayName"] as? String).orEmpty(),
            phoneNumber = (data["phoneNumber"] as? String).orEmpty(),
            areaName = (data["areaName"] as? String).orEmpty(),
            country = (data["country"] as? String).orEmpty(),
            createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    private fun DocumentSnapshot.toAdminBookingSafe(): AdminBookingRecord? {
        val data = data ?: return null
        return AdminBookingRecord(
            id = id,
            userId = (data["userId"] as? String).orEmpty(),
            userName = (data["userName"] as? String).orEmpty(),
            partnerId = (data["partnerId"] as? String).orEmpty(),
            partnerName = (data["partnerName"] as? String).orEmpty(),
            partnerType = (data["partnerType"] as? String).orEmpty(),
            country = (data["country"] as? String).orEmpty().ifBlank { "INDIA" },
            date = (data["date"] as? String).orEmpty(),
            time = (data["time"] as? String).orEmpty(),
            totalAmount = (data["totalAmount"] as? Number)?.toDouble() ?: 0.0,
            status = (data["status"] as? String).orEmpty().ifBlank { BookingStatus.PENDING.rawValue },
            createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }
}
