package com.example.firebase

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.data.BpLogEntity
import com.example.data.EmergencyCardEntity
import com.example.data.MedicineEntity
import com.example.data.SugarLogEntity
import com.example.data.SugarMealType
import com.example.utils.HealthSafetyUtils
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val FAMILY_SHARES_COLLECTION = "familyShares"

@Keep
@IgnoreExtraProperties
data class FamilyShareSnapshot(
    @DocumentId val shareCode: String = "",
    val ownerId: String = "",
    val patientName: String = "",
    val latestSugar: String = "--",
    val latestSugarDate: String = "",
    val latestBp: String = "--/--",
    val latestBpDate: String = "",
    val medsTakenCount: Int = 0,
    val medsTotalCount: Int = 0,
    val missedMedsSummary: String = "",
    val medicinesSummary: String = "",
    val recentLogsSummary: String = "",
    val emergencyPhone: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

class FamilyLiveSyncRepository(context: Context) {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    )

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google to use Family Live Sync.")

    suspend fun publishSnapshot(
        shareCode: String,
        emergencyCard: EmergencyCardEntity,
        sugarLogs: List<SugarLogEntity>,
        bpLogs: List<BpLogEntity>,
        medicines: List<MedicineEntity>
    ): Result<Unit> {
        val cleanCode = shareCode.filter { it.isLetterOrDigit() }
        val path = "$FAMILY_SHARES_COLLECTION/$cleanCode"
        return try {
            val uid = requireUserId()
            if (cleanCode.length !in 6..12) {
                return Result.failure(IllegalArgumentException("Invalid family code."))
            }
            val todayKey = HealthSafetyUtils.todayDateKey()
            val lastSugar = sugarLogs.firstOrNull()
            val lastBp = bpLogs.firstOrNull()
            val takenCount = medicines.count { it.lastTakenDate == todayKey }.coerceIn(0, 200)
            val totalCount = medicines.size.coerceIn(0, 200)
            val missedList = medicines.filter { it.lastTakenDate != todayKey }
            val missedSummary = missedList
                .take(8)
                .joinToString(", ") { "${it.name} (${it.timeLabel})" }
                .take(500)
            val medsSummary = medicines
                .take(12)
                .joinToString("\n") { med ->
                    val status = if (med.lastTakenDate == todayKey) "✓ Taken" else "✕ Pending"
                    "$status • ${med.name} ${med.dose} (${med.timeLabel})"
                }
                .take(1000)
            val sugarLines = HealthSafetyUtils.filterSugarByDays(sugarLogs, 7)
                .sortedByDescending { it.timestamp }
                .take(6)
                .map { e ->
                    val meal = SugarMealType.fromCode(e.mealType).labelTe
                    "🩸 ${HealthSafetyUtils.formatShortDate(e.timestamp)} — ${e.value} mg/dL ($meal)"
                }
            val bpLines = HealthSafetyUtils.filterBpByDays(bpLogs, 7)
                .sortedByDescending { it.timestamp }
                .take(6)
                .map { e ->
                    "❤️ ${HealthSafetyUtils.formatShortDate(e.timestamp)} — ${e.systolic}/${e.diastolic} mmHg"
                }
            val recentSummary = (sugarLines + bpLines).joinToString("\n").take(1200)

            val docRef = db.collection(FAMILY_SHARES_COLLECTION).document(cleanCode)
            val exists = runCatching { docRef.get().await().exists() }.getOrDefault(false)
            val payload = hashMapOf<String, Any>(
                "ownerId" to uid,
                "patientName" to emergencyCard.name.trim().ifBlank { "కుటుంబ సభ్యుడు" }.take(80),
                "latestSugar" to (lastSugar?.let { "${it.value} mg/dL" } ?: "--").take(32),
                "latestSugarDate" to (lastSugar?.let { HealthSafetyUtils.formatShortDate(it.timestamp) } ?: "No entry").take(40),
                "latestBp" to (lastBp?.let { "${it.systolic}/${it.diastolic} mmHg" } ?: "--/--").take(32),
                "latestBpDate" to (lastBp?.let { HealthSafetyUtils.formatShortDate(it.timestamp) } ?: "No entry").take(40),
                "medsTakenCount" to takenCount,
                "medsTotalCount" to totalCount,
                "missedMedsSummary" to missedSummary,
                "medicinesSummary" to medsSummary,
                "recentLogsSummary" to recentSummary,
                "emergencyPhone" to emergencyCard.familyPhone.trim().take(24),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!exists) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.set(payload, SetOptions.merge()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeByShareCode(shareCode: String): Flow<FamilyShareSnapshot?> {
        requireUserId()
        val cleanCode = shareCode.filter { it.isLetterOrDigit() }
        val path = "$FAMILY_SHARES_COLLECTION/$cleanCode"
        return db.collection(FAMILY_SHARES_COLLECTION)
            .document(cleanCode)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        FamilyShareSnapshot::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else {
                    null
                }
            }
            .catch { error ->
                handleFirestoreError(error, OperationType.GET, path)
                throw error
            }
    }

    suspend fun deleteShare(shareCode: String): Result<Unit> {
        val cleanCode = shareCode.filter { it.isLetterOrDigit() }
        val path = "$FAMILY_SHARES_COLLECTION/$cleanCode"
        return try {
            requireUserId()
            db.collection(FAMILY_SHARES_COLLECTION).document(cleanCode).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
