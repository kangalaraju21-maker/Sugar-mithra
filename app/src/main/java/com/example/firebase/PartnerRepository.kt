package com.example.firebase

import android.content.Context
import android.net.Uri
import com.example.R
import com.example.utils.CountryMode
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private val VALID_COUNTRIES = CountryMode.entries.map { it.code }.toSet()

class PartnerRepository(context: Context) {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    )

    private fun currentUserIdOrNull(): String? =
        runCatching { Firebase.auth.currentUser?.uid?.takeIf { it.isNotBlank() } }.getOrNull()

    private fun requireUserId(): String =
        currentUserIdOrNull()
            ?: throw IllegalStateException("Please sign in with Google first.")

    private fun DocumentSnapshot.toDoctorSafe(): PartnerDoctor? {
        val data = data ?: return null
        return PartnerDoctor(
            id = id,
            ownerId = data["ownerId"] as? String ?: "",
            ownerName = data["ownerName"] as? String ?: "",
            mobile = data["mobile"] as? String ?: "",
            email = data["email"] as? String ?: "",
            country = data["country"] as? String ?: "INDIA",
            city = data["city"] as? String ?: "",
            address = data["address"] as? String ?: "",
            openingTime = data["openingTime"] as? String ?: "",
            closingTime = data["closingTime"] as? String ?: "",
            homeService = data["homeService"] as? Boolean ?: false,
            termsAccepted = data["termsAccepted"] as? Boolean ?: false,
            status = data["status"] as? String ?: PartnerStatus.PENDING.rawValue,
            speciality = data["speciality"] as? String ?: "",
            qualification = data["qualification"] as? String ?: "",
            registrationNumber = data["registrationNumber"] as? String ?: "",
            clinicFee = (data["clinicFee"] as? Number)?.toDouble() ?: 0.0,
            videoFee = (data["videoFee"] as? Number)?.toDouble() ?: 0.0,
            availableDays = data["availableDays"] as? String ?: "",
            timeSlots = data["timeSlots"] as? String ?: "",
            profilePhotoUrl = data["profilePhotoUrl"] as? String ?: "",
            createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    private fun DocumentSnapshot.toMedicalStoreSafe(): PartnerMedicalStore? {
        val data = data ?: return null
        return PartnerMedicalStore(
            id = id,
            ownerId = data["ownerId"] as? String ?: "",
            ownerName = data["ownerName"] as? String ?: "",
            mobile = data["mobile"] as? String ?: "",
            email = data["email"] as? String ?: "",
            country = data["country"] as? String ?: "INDIA",
            city = data["city"] as? String ?: "",
            address = data["address"] as? String ?: "",
            openingTime = data["openingTime"] as? String ?: "",
            closingTime = data["closingTime"] as? String ?: "",
            homeService = data["homeService"] as? Boolean ?: false,
            termsAccepted = data["termsAccepted"] as? Boolean ?: false,
            status = data["status"] as? String ?: PartnerStatus.PENDING.rawValue,
            storeName = data["storeName"] as? String ?: "",
            drugLicenseNumber = data["drugLicenseNumber"] as? String ?: "",
            deliveryCharge = (data["deliveryCharge"] as? Number)?.toDouble() ?: 0.0,
            minOrderAmount = (data["minOrderAmount"] as? Number)?.toDouble() ?: 0.0,
            acceptsPrescription = data["acceptsPrescription"] as? Boolean ?: false,
            profilePhotoUrl = data["profilePhotoUrl"] as? String ?: "",
            createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    private fun DocumentSnapshot.toDiagnosticCenterSafe(): PartnerDiagnosticCenter? {
        val data = data ?: return null
        val rawTests = data["tests"] as? List<*> ?: emptyList<Any>()
        val parsedTests = rawTests.mapNotNull { item ->
            val map = item as? Map<*, *> ?: return@mapNotNull null
            val name = (map["name"] as? String)?.trim().orEmpty()
            val price = (map["price"] as? Number)?.toDouble() ?: 0.0
            if (name.isEmpty()) null else LabTestPrice(name = name, price = price)
        }
        return PartnerDiagnosticCenter(
            id = id,
            ownerId = data["ownerId"] as? String ?: "",
            ownerName = data["ownerName"] as? String ?: "",
            mobile = data["mobile"] as? String ?: "",
            email = data["email"] as? String ?: "",
            country = data["country"] as? String ?: "INDIA",
            city = data["city"] as? String ?: "",
            address = data["address"] as? String ?: "",
            openingTime = data["openingTime"] as? String ?: "",
            closingTime = data["closingTime"] as? String ?: "",
            homeService = data["homeService"] as? Boolean ?: false,
            termsAccepted = data["termsAccepted"] as? Boolean ?: false,
            status = data["status"] as? String ?: PartnerStatus.PENDING.rawValue,
            centerName = data["centerName"] as? String ?: "",
            labRegistrationNumber = data["labRegistrationNumber"] as? String ?: "",
            collectionCharge = (data["collectionCharge"] as? Number)?.toDouble() ?: 0.0,
            tests = parsedTests,
            profilePhotoUrl = data["profilePhotoUrl"] as? String ?: "",
            createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    // --- Real-time streams for Users (Approved ONLY) ---

    fun observeApprovedDoctors(): Flow<List<PartnerDoctor>> =
        observeQuery(
            query = db.collection(COLLECTION_DOCTORS).whereEqualTo("status", PartnerStatus.APPROVED.rawValue),
            path = COLLECTION_DOCTORS
        ) { it.toDoctorSafe() }

    fun observeApprovedMedicalStores(): Flow<List<PartnerMedicalStore>> =
        observeQuery(
            query = db.collection(COLLECTION_MEDICAL_STORES).whereEqualTo("status", PartnerStatus.APPROVED.rawValue),
            path = COLLECTION_MEDICAL_STORES
        ) { it.toMedicalStoreSafe() }

    fun observeApprovedDiagnosticCenters(): Flow<List<PartnerDiagnosticCenter>> =
        observeQuery(
            query = db.collection(COLLECTION_DIAGNOSTIC_CENTERS).whereEqualTo("status", PartnerStatus.APPROVED.rawValue),
            path = COLLECTION_DIAGNOSTIC_CENTERS
        ) { it.toDiagnosticCenterSafe() }

    // --- Real-time streams for Partner Self-Edit ---

    fun observeMyDoctors(uid: String): Flow<List<PartnerDoctor>> {
        if (uid.isBlank()) return emptyFlow()
        return observeQuery(
            query = db.collection(COLLECTION_DOCTORS).whereEqualTo("ownerId", uid),
            path = COLLECTION_DOCTORS
        ) { it.toDoctorSafe() }
    }

    fun observeMyMedicalStores(uid: String): Flow<List<PartnerMedicalStore>> {
        if (uid.isBlank()) return emptyFlow()
        return observeQuery(
            query = db.collection(COLLECTION_MEDICAL_STORES).whereEqualTo("ownerId", uid),
            path = COLLECTION_MEDICAL_STORES
        ) { it.toMedicalStoreSafe() }
    }

    fun observeMyDiagnosticCenters(uid: String): Flow<List<PartnerDiagnosticCenter>> {
        if (uid.isBlank()) return emptyFlow()
        return observeQuery(
            query = db.collection(COLLECTION_DIAGNOSTIC_CENTERS).whereEqualTo("ownerId", uid),
            path = COLLECTION_DIAGNOSTIC_CENTERS
        ) { it.toDiagnosticCenterSafe() }
    }

    // --- Real-time streams for Admin Panel ---

    fun observeAllDoctorsForAdmin(): Flow<List<PartnerDoctor>> {
        if (!isCurrentUserVerifiedAdmin()) return emptyFlow()
        return observeQuery(
            query = db.collection(COLLECTION_DOCTORS),
            path = COLLECTION_DOCTORS
        ) { it.toDoctorSafe() }
    }

    fun observeAllMedicalStoresForAdmin(): Flow<List<PartnerMedicalStore>> {
        if (!isCurrentUserVerifiedAdmin()) return emptyFlow()
        return observeQuery(
            query = db.collection(COLLECTION_MEDICAL_STORES),
            path = COLLECTION_MEDICAL_STORES
        ) { it.toMedicalStoreSafe() }
    }

    fun observeAllDiagnosticCentersForAdmin(): Flow<List<PartnerDiagnosticCenter>> {
        if (!isCurrentUserVerifiedAdmin()) return emptyFlow()
        return observeQuery(
            query = db.collection(COLLECTION_DIAGNOSTIC_CENTERS),
            path = COLLECTION_DIAGNOSTIC_CENTERS
        ) { it.toDiagnosticCenterSafe() }
    }

    private fun <T> observeQuery(
        query: Query,
        path: String,
        mapper: (DocumentSnapshot) -> T?
    ): Flow<List<T>> {
        if (currentUserIdOrNull() == null) return emptyFlow()
        return query.snapshots()
            .map { snapshot -> snapshot.documents.mapNotNull(mapper) }
            .catch { error ->
                handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    // --- Create (always Pending + termsAccepted = true) ---

    suspend fun registerDoctor(
        ownerName: String,
        mobile: String,
        email: String,
        country: CountryMode,
        city: String,
        address: String,
        openingTime: String,
        closingTime: String,
        homeService: Boolean,
        termsAccepted: Boolean,
        speciality: String,
        qualification: String,
        registrationNumber: String,
        clinicFee: Double,
        videoFee: Double,
        availableDays: String,
        timeSlots: String,
        localPhotoUri: Uri? = null
    ): Result<String> = try {
        val uid = requireUserId()
        if (!termsAccepted) {
            return Result.failure(IllegalArgumentException("Terms checkbox is compulsory."))
        }
        val cleanCountry = country.code.takeIf { it in VALID_COUNTRIES } ?: "INDIA"
        val docRef = db.collection(COLLECTION_DOCTORS).document()
        val photoUrl = if (localPhotoUri != null) {
            PartnerPhotoHelper.uploadPartnerPhoto(uid, COLLECTION_DOCTORS, docRef.id, localPhotoUri)
                .getOrElse { return Result.failure(it) }
        } else ""
        val payload = hashMapOf<String, Any>(
            "ownerId" to uid,
            "ownerName" to ownerName.trim().take(100),
            "mobile" to mobile.trim().take(24),
            "email" to email.trim().take(120),
            "country" to cleanCountry,
            "city" to city.trim().take(80),
            "address" to address.trim().take(300),
            "openingTime" to openingTime.trim().take(20),
            "closingTime" to closingTime.trim().take(20),
            "homeService" to homeService,
            "termsAccepted" to true,
            "status" to PartnerStatus.PENDING.rawValue,
            "speciality" to speciality.trim().take(100),
            "qualification" to qualification.trim().take(120),
            "registrationNumber" to registrationNumber.trim().take(80),
            "clinicFee" to clinicFee.coerceIn(0.0, 100000.0),
            "videoFee" to videoFee.coerceIn(0.0, 100000.0),
            "availableDays" to availableDays.trim().take(120),
            "timeSlots" to timeSlots.trim().take(200),
            "profilePhotoUrl" to photoUrl,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
        Result.success(docRef.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, COLLECTION_DOCTORS)
        Result.failure(e)
    }

    suspend fun registerMedicalStore(
        ownerName: String,
        mobile: String,
        email: String,
        country: CountryMode,
        city: String,
        address: String,
        openingTime: String,
        closingTime: String,
        homeService: Boolean,
        termsAccepted: Boolean,
        storeName: String,
        drugLicenseNumber: String,
        deliveryCharge: Double,
        minOrderAmount: Double,
        acceptsPrescription: Boolean,
        localPhotoUri: Uri? = null
    ): Result<String> = try {
        val uid = requireUserId()
        if (!termsAccepted) {
            return Result.failure(IllegalArgumentException("Terms checkbox is compulsory."))
        }
        val cleanCountry = country.code.takeIf { it in VALID_COUNTRIES } ?: "INDIA"
        val docRef = db.collection(COLLECTION_MEDICAL_STORES).document()
        val photoUrl = if (localPhotoUri != null) {
            PartnerPhotoHelper.uploadPartnerPhoto(uid, COLLECTION_MEDICAL_STORES, docRef.id, localPhotoUri)
                .getOrElse { return Result.failure(it) }
        } else ""
        val payload = hashMapOf<String, Any>(
            "ownerId" to uid,
            "ownerName" to ownerName.trim().take(100),
            "mobile" to mobile.trim().take(24),
            "email" to email.trim().take(120),
            "country" to cleanCountry,
            "city" to city.trim().take(80),
            "address" to address.trim().take(300),
            "openingTime" to openingTime.trim().take(20),
            "closingTime" to closingTime.trim().take(20),
            "homeService" to homeService,
            "termsAccepted" to true,
            "status" to PartnerStatus.PENDING.rawValue,
            "storeName" to storeName.trim().take(120),
            "drugLicenseNumber" to drugLicenseNumber.trim().take(80),
            "deliveryCharge" to deliveryCharge.coerceIn(0.0, 10000.0),
            "minOrderAmount" to minOrderAmount.coerceIn(0.0, 100000.0),
            "acceptsPrescription" to acceptsPrescription,
            "profilePhotoUrl" to photoUrl,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
        Result.success(docRef.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, COLLECTION_MEDICAL_STORES)
        Result.failure(e)
    }

    suspend fun registerDiagnosticCenter(
        ownerName: String,
        mobile: String,
        email: String,
        country: CountryMode,
        city: String,
        address: String,
        openingTime: String,
        closingTime: String,
        homeService: Boolean,
        termsAccepted: Boolean,
        centerName: String,
        labRegistrationNumber: String,
        collectionCharge: Double,
        tests: List<LabTestPrice>,
        localPhotoUri: Uri? = null
    ): Result<String> = try {
        val uid = requireUserId()
        if (!termsAccepted) {
            return Result.failure(IllegalArgumentException("Terms checkbox is compulsory."))
        }
        val cleanTests = tests
            .mapNotNull { t ->
                val name = t.name.trim().take(120)
                if (name.isEmpty()) null
                else mapOf(
                    "name" to name,
                    "price" to t.price.coerceIn(0.0, 100000.0)
                )
            }
            .take(100)
        if (cleanTests.isEmpty()) {
            return Result.failure(IllegalArgumentException("Add at least 1 test with price."))
        }
        val cleanCountry = country.code.takeIf { it in VALID_COUNTRIES } ?: "INDIA"
        val docRef = db.collection(COLLECTION_DIAGNOSTIC_CENTERS).document()
        val photoUrl = if (localPhotoUri != null) {
            PartnerPhotoHelper.uploadPartnerPhoto(uid, COLLECTION_DIAGNOSTIC_CENTERS, docRef.id, localPhotoUri)
                .getOrElse { return Result.failure(it) }
        } else ""
        val payload = hashMapOf<String, Any>(
            "ownerId" to uid,
            "ownerName" to ownerName.trim().take(100),
            "mobile" to mobile.trim().take(24),
            "email" to email.trim().take(120),
            "country" to cleanCountry,
            "city" to city.trim().take(80),
            "address" to address.trim().take(300),
            "openingTime" to openingTime.trim().take(20),
            "closingTime" to closingTime.trim().take(20),
            "homeService" to homeService,
            "termsAccepted" to true,
            "status" to PartnerStatus.PENDING.rawValue,
            "centerName" to centerName.trim().take(120),
            "labRegistrationNumber" to labRegistrationNumber.trim().take(80),
            "collectionCharge" to collectionCharge.coerceIn(0.0, 10000.0),
            "tests" to cleanTests,
            "profilePhotoUrl" to photoUrl,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
        Result.success(docRef.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, COLLECTION_DIAGNOSTIC_CENTERS)
        Result.failure(e)
    }

    // --- Partner Self-Edit (prices, timings, slots, home service, tests) ---

    suspend fun updateDoctorPricingAndTimings(
        docId: String,
        openingTime: String,
        closingTime: String,
        homeService: Boolean,
        clinicFee: Double,
        videoFee: Double,
        availableDays: String,
        timeSlots: String,
        localPhotoUri: Uri? = null,
        profilePhotoUrl: String? = null
    ): Result<Unit> = try {
        val uid = requireUserId()
        val updates = hashMapOf<String, Any>(
            "openingTime" to openingTime.trim().take(20),
            "closingTime" to closingTime.trim().take(20),
            "homeService" to homeService,
            "clinicFee" to clinicFee.coerceIn(0.0, 100000.0),
            "videoFee" to videoFee.coerceIn(0.0, 100000.0),
            "availableDays" to availableDays.trim().take(120),
            "timeSlots" to timeSlots.trim().take(200),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (localPhotoUri != null) {
            val uploaded = PartnerPhotoHelper.uploadPartnerPhoto(uid, COLLECTION_DOCTORS, docId, localPhotoUri)
                .getOrElse { return Result.failure(it) }
            updates["profilePhotoUrl"] = uploaded
        } else if (profilePhotoUrl != null) {
            updates["profilePhotoUrl"] = profilePhotoUrl
        }
        db.collection(COLLECTION_DOCTORS).document(docId).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "$COLLECTION_DOCTORS/$docId")
        Result.failure(e)
    }

    suspend fun updateMedicalStorePricingAndTimings(
        docId: String,
        openingTime: String,
        closingTime: String,
        homeService: Boolean,
        deliveryCharge: Double,
        minOrderAmount: Double,
        acceptsPrescription: Boolean,
        localPhotoUri: Uri? = null,
        profilePhotoUrl: String? = null
    ): Result<Unit> = try {
        val uid = requireUserId()
        val updates = hashMapOf<String, Any>(
            "openingTime" to openingTime.trim().take(20),
            "closingTime" to closingTime.trim().take(20),
            "homeService" to homeService,
            "deliveryCharge" to deliveryCharge.coerceIn(0.0, 10000.0),
            "minOrderAmount" to minOrderAmount.coerceIn(0.0, 100000.0),
            "acceptsPrescription" to acceptsPrescription,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (localPhotoUri != null) {
            val uploaded = PartnerPhotoHelper.uploadPartnerPhoto(uid, COLLECTION_MEDICAL_STORES, docId, localPhotoUri)
                .getOrElse { return Result.failure(it) }
            updates["profilePhotoUrl"] = uploaded
        } else if (profilePhotoUrl != null) {
            updates["profilePhotoUrl"] = profilePhotoUrl
        }
        db.collection(COLLECTION_MEDICAL_STORES).document(docId).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "$COLLECTION_MEDICAL_STORES/$docId")
        Result.failure(e)
    }

    suspend fun updateDiagnosticCenterPricingAndTimings(
        docId: String,
        openingTime: String,
        closingTime: String,
        homeService: Boolean,
        collectionCharge: Double,
        tests: List<LabTestPrice>,
        localPhotoUri: Uri? = null,
        profilePhotoUrl: String? = null
    ): Result<Unit> = try {
        val uid = requireUserId()
        val cleanTests = tests
            .mapNotNull { t ->
                val name = t.name.trim().take(120)
                if (name.isEmpty()) null
                else mapOf(
                    "name" to name,
                    "price" to t.price.coerceIn(0.0, 100000.0)
                )
            }
            .take(100)
        if (cleanTests.isEmpty()) {
            return Result.failure(IllegalArgumentException("Add at least 1 test with price."))
        }
        val updates = hashMapOf<String, Any>(
            "openingTime" to openingTime.trim().take(20),
            "closingTime" to closingTime.trim().take(20),
            "homeService" to homeService,
            "collectionCharge" to collectionCharge.coerceIn(0.0, 10000.0),
            "tests" to cleanTests,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (localPhotoUri != null) {
            val uploaded = PartnerPhotoHelper.uploadPartnerPhoto(uid, COLLECTION_DIAGNOSTIC_CENTERS, docId, localPhotoUri)
                .getOrElse { return Result.failure(it) }
            updates["profilePhotoUrl"] = uploaded
        } else if (profilePhotoUrl != null) {
            updates["profilePhotoUrl"] = profilePhotoUrl
        }
        db.collection(COLLECTION_DIAGNOSTIC_CENTERS).document(docId).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "$COLLECTION_DIAGNOSTIC_CENTERS/$docId")
        Result.failure(e)
    }

    // --- Admin Approval / Rejection / Disable ---

    suspend fun setPartnerStatus(
        collectionName: String,
        docId: String,
        newStatus: PartnerStatus
    ): Result<Unit> = try {
        requireUserId()
        val updates = hashMapOf<String, Any>(
            "status" to newStatus.rawValue,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection(collectionName).document(docId).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "$collectionName/$docId")
        Result.failure(e)
    }
}
