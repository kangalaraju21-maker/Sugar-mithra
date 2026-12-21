package com.example.firebase

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ClinicItem
import com.example.data.ClinicType
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private const val TAG = "CloudClinicRepository"
private const val CLINICS_COLLECTION = "clinics"
private const val USERS_COLLECTION = "users"

@Keep
@IgnoreExtraProperties
data class CloudClinic(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val type: String = "PHARMACY",
    val village: String = "",
    val phone: String = "",
    val address: String = "",
    val distanceKm: Double = 1.0,
    val open24Hours: Boolean = true,
    val supportsTeleOrder: Boolean = false,
    val published: Boolean = true,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toClinicItem(currentUid: String?): ClinicItem {
        val clinicType = ClinicType.fromCode(type)
        return ClinicItem(
            id = "cloud_$id",
            name = name,
            type = clinicType,
            village = village,
            distanceKm = distanceKm,
            phone = phone,
            open24Hours = open24Hours,
            address = address.ifBlank { "$name, $village" },
            isCustom = false,
            latitude = latitude,
            longitude = longitude,
            supportsTeleOrder = supportsTeleOrder || clinicType == ClinicType.PHARMACY,
            isCloud = true,
            cloudId = id,
            isOwnedByCurrentUser = !currentUid.isNullOrBlank() && ownerId == currentUid
        )
    }
}

sealed interface CloudDirectoryUiState {
    data object Loading : CloudDirectoryUiState
    data class Success(val clinics: List<CloudClinic>) : CloudDirectoryUiState
    data class Error(val message: String) : CloudDirectoryUiState
}

class CloudClinicRepository(context: Context) {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    )

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google to use cloud sync.")

    fun observePublishedClinics(): Flow<List<CloudClinic>> {
        // Guard against unauthenticated listener startup (rule enforces isSignedIn() && published == true)
        requireUserId()
        return db.collection(CLINICS_COLLECTION)
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        CloudClinic::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
            .catch { error ->
                handleFirestoreError(error, OperationType.LIST, CLINICS_COLLECTION)
                throw error
            }
    }

    suspend fun addClinic(
        name: String,
        village: String,
        phone: String,
        type: ClinicType,
        open24Hours: Boolean,
        distanceKm: Double,
        address: String,
        latitude: Double?,
        longitude: Double?,
        supportsTeleOrder: Boolean
    ): Result<String> {
        val path = CLINICS_COLLECTION
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(120)
            val cleanVillage = village.trim().take(80)
            val cleanPhone = phone.trim().take(24)
            val cleanAddress = address.trim().ifBlank { "$cleanName, $cleanVillage" }.take(240)
            if (cleanName.length < 2 || cleanVillage.length < 2 || cleanPhone.length < 6) {
                return Result.failure(
                    IllegalArgumentException("Name (min 2), city (min 2), and phone (min 6) are required.")
                )
            }
            val safeDistance = distanceKm.coerceIn(0.0, 5000.0)
            val validLat = latitude?.takeIf { it in -90.0..90.0 }
            val validLng = longitude?.takeIf { it in -180.0..180.0 }

            val docRef = db.collection(CLINICS_COLLECTION).document()
            // Strict allowlisted keys matching firestore.rules; never include @DocumentId "id"
            val payload = hashMapOf<String, Any?>(
                "ownerId" to uid,
                "name" to cleanName,
                "type" to type.code,
                "village" to cleanVillage,
                "phone" to cleanPhone,
                "address" to cleanAddress,
                "distanceKm" to safeDistance,
                "open24Hours" to open24Hours,
                "supportsTeleOrder" to (supportsTeleOrder || type == ClinicType.PHARMACY),
                "published" to true,
                "latitude" to validLat,
                "longitude" to validLng,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteClinic(clinicId: String): Result<Unit> {
        val cleanId = clinicId.trim()
        val path = "$CLINICS_COLLECTION/$cleanId"
        return try {
            requireUserId()
            if (cleanId.isEmpty()) {
                return Result.failure(IllegalArgumentException("Invalid clinic ID"))
            }
            db.collection(CLINICS_COLLECTION).document(cleanId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveUserArea(displayName: String?, areaName: String?): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "$USERS_COLLECTION/$uid"
        return try {
            val docRef = db.collection(USERS_COLLECTION).document(uid)
            val existing = docRef.get().await()
            val payload = hashMapOf<String, Any?>(
                "userId" to uid,
                "displayName" to displayName?.trim()?.take(80)?.ifBlank { null },
                "areaName" to areaName?.trim()?.take(80)?.ifBlank { null },
                "updatedAt" to FieldValue.serverTimestamp()
            ).apply {
                if (!existing.exists()) {
                    put("createdAt", FieldValue.serverTimestamp())
                }
            }.filterValues { it != null }

            docRef.set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}

class CloudDirectoryViewModel(
    private val repository: CloudClinicRepository,
    val userId: String
) : ViewModel() {

    val uiState: StateFlow<CloudDirectoryUiState> = repository.observePublishedClinics()
        .map<List<CloudClinic>, CloudDirectoryUiState> { clinics ->
            CloudDirectoryUiState.Success(clinics)
        }
        .catch { e ->
            // Two-tier exception handling: rethrow CancellationException unless it wraps a Firestore error
            val firestoreCause = (e as? FirebaseFirestoreException)
                ?: (e.cause as? FirebaseFirestoreException)
            if (e is CancellationException && firestoreCause == null) {
                throw e
            }
            Log.e(TAG, "Cloud directory listener error", e)
            emit(CloudDirectoryUiState.Error(firestoreCause?.message ?: e.message ?: "Cloud sync error"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CloudDirectoryUiState.Loading
        )

    fun addClinicToCloud(
        name: String,
        village: String,
        phone: String,
        type: ClinicType,
        open24Hours: Boolean,
        distanceKm: Double,
        address: String,
        latitude: Double?,
        longitude: Double?,
        supportsTeleOrder: Boolean,
        onResult: (Result<String>) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.addClinic(
                name = name,
                village = village,
                phone = phone,
                type = type,
                open24Hours = open24Hours,
                distanceKm = distanceKm,
                address = address,
                latitude = latitude,
                longitude = longitude,
                supportsTeleOrder = supportsTeleOrder
            )
            onResult(result)
        }
    }

    fun deleteClinicFromCloud(clinicId: String, onResult: (Result<Unit>) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.deleteClinic(clinicId)
            onResult(result)
        }
    }

    fun saveUserArea(displayName: String?, areaName: String?) {
        viewModelScope.launch {
            repository.saveUserArea(displayName, areaName)
        }
    }
}
