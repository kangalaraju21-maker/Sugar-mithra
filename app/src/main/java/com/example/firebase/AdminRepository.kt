package com.example.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

    fun observeAdminLogs(): Flow<List<AdminLogRecord>> {
        if (!isCurrentUserVerifiedAdmin()) return emptyFlow()
        return db.collection(COLLECTION_ADMIN_LOGS)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { it.toAdminLogSafe() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                handleFirestoreError(error, OperationType.LIST, COLLECTION_ADMIN_LOGS)
                throw error
            }
    }

    fun observeDoctorReports(): Flow<List<DoctorReportRecord>> {
        if (!isCurrentUserVerifiedAdmin()) return emptyFlow()
        return db.collection(COLLECTION_DOCTOR_REPORTS)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { it.toDoctorReportSafe() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                handleFirestoreError(error, OperationType.LIST, COLLECTION_DOCTOR_REPORTS)
                throw error
            }
    }

    /**
     * Atomically updates partner status (+ rejectionReason) and appends an immutable
     * audit log entry recording the signed-in admin's email, date, and time.
     */
    suspend fun setPartnerStatusWithLog(
        item: AdminPartnerItem,
        newStatus: PartnerStatus,
        rejectionReason: String = ""
    ): Result<Unit> = try {
        if (!isCurrentUserVerifiedAdmin()) {
            return Result.failure(SecurityException("Admin access required."))
        }
        val adminUser = Firebase.auth.currentUser
            ?: return Result.failure(SecurityException("Admin session missing."))
        val adminEmail = adminUser.email.orEmpty().trim().take(120)
        val now = Date()
        val dateLabel = SimpleDateFormat("dd MMM yyyy", Locale.US).format(now)
        val timeLabel = SimpleDateFormat("hh:mm a", Locale.US).format(now)

        val actionName = when (newStatus) {
            PartnerStatus.APPROVED -> if (item.status == PartnerStatus.DISABLED || item.status == PartnerStatus.REJECTED) "Enabled" else "Approved"
            PartnerStatus.REJECTED -> "Rejected"
            PartnerStatus.DISABLED -> "Disabled"
            PartnerStatus.PENDING -> "Disabled"
        }

        val cleanReason = if (newStatus == PartnerStatus.REJECTED) rejectionReason.trim().take(200) else ""

        val batch = db.batch()
        val partnerRef = db.collection(item.collectionName).document(item.docId)
        val partnerUpdates = hashMapOf<String, Any>(
            "status" to newStatus.rawValue,
            "rejectionReason" to cleanReason,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        batch.update(partnerRef, partnerUpdates)

        val logRef = db.collection(COLLECTION_ADMIN_LOGS).document()
        val logPayload = hashMapOf<String, Any>(
            "adminUid" to adminUser.uid,
            "adminEmail" to adminEmail,
            "action" to actionName,
            "partnerId" to item.docId.take(128),
            "partnerName" to item.displayName.take(140),
            "partnerCollection" to item.collectionName.take(40),
            "applicationId" to item.applicationId.take(40),
            "reason" to cleanReason,
            "dateLabel" to dateLabel,
            "timeLabel" to timeLabel,
            "createdAt" to FieldValue.serverTimestamp()
        )
        batch.set(logRef, logPayload)
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "${item.collectionName}/${item.docId}")
        Result.failure(e)
    }

    suspend fun updateDoctorReportStatus(
        report: DoctorReportRecord,
        newStatus: String
    ): Result<Unit> = try {
        if (!isCurrentUserVerifiedAdmin()) {
            return Result.failure(SecurityException("Admin access required."))
        }
        val adminUser = Firebase.auth.currentUser
            ?: return Result.failure(SecurityException("Admin session missing."))
        val adminEmail = adminUser.email.orEmpty().trim().take(120)
        val now = Date()
        val dateLabel = SimpleDateFormat("dd MMM yyyy", Locale.US).format(now)
        val timeLabel = SimpleDateFormat("hh:mm a", Locale.US).format(now)

        val batch = db.batch()
        batch.update(
            db.collection(COLLECTION_DOCTOR_REPORTS).document(report.id),
            hashMapOf<String, Any>("status" to newStatus)
        )
        batch.set(
            db.collection(COLLECTION_ADMIN_LOGS).document(),
            hashMapOf<String, Any>(
                "adminUid" to adminUser.uid,
                "adminEmail" to adminEmail,
                "action" to "ReportReviewed",
                "partnerId" to report.doctorId.take(128),
                "partnerName" to report.doctorName.take(140),
                "partnerCollection" to COLLECTION_DOCTORS,
                "applicationId" to report.doctorRegNo.take(40),
                "reason" to report.reason.take(200),
                "dateLabel" to dateLabel,
                "timeLabel" to timeLabel,
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "$COLLECTION_DOCTOR_REPORTS/${report.id}")
        Result.failure(e)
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

    private fun DocumentSnapshot.toAdminLogSafe(): AdminLogRecord? {
        val data = data ?: return null
        return AdminLogRecord(
            id = id,
            adminUid = (data["adminUid"] as? String).orEmpty(),
            adminEmail = (data["adminEmail"] as? String).orEmpty(),
            action = (data["action"] as? String).orEmpty(),
            partnerId = (data["partnerId"] as? String).orEmpty(),
            partnerName = (data["partnerName"] as? String).orEmpty(),
            partnerCollection = (data["partnerCollection"] as? String).orEmpty(),
            applicationId = (data["applicationId"] as? String).orEmpty(),
            reason = (data["reason"] as? String).orEmpty(),
            dateLabel = (data["dateLabel"] as? String).orEmpty(),
            timeLabel = (data["timeLabel"] as? String).orEmpty(),
            createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    private fun DocumentSnapshot.toDoctorReportSafe(): DoctorReportRecord? {
        val data = data ?: return null
        return DoctorReportRecord(
            id = id,
            doctorId = (data["doctorId"] as? String).orEmpty(),
            doctorName = (data["doctorName"] as? String).orEmpty(),
            doctorRegNo = (data["doctorRegNo"] as? String).orEmpty(),
            reporterId = (data["reporterId"] as? String).orEmpty(),
            reporterName = (data["reporterName"] as? String).orEmpty(),
            reason = (data["reason"] as? String).orEmpty(),
            details = (data["details"] as? String).orEmpty(),
            status = (data["status"] as? String).orEmpty().ifBlank { "Open" },
            createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }
}
