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
            applicationId = data["applicationId"] as? String ?: "",
            licenseDocumentUrl = data["licenseDocumentUrl"] as? String ?: "",
            documentsCount = (data["documentsCount"] as? Number)?.toInt() ?: 0,
            mobileVerified = data["mobileVerified"] as? Boolean ?: false,
            emailVerified = data["emailVerified"] as? Boolean ?: false,
            rejectionReason = data["rejectionReason"] as? String ?: "",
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
            applicationId = data["applicationId"] as? String ?: "",
            licenseDocumentUrl = data["licenseDocumentUrl"] as? String ?: "",
            documentsCount = (data["documentsCount"] as? Number)?.toInt() ?: 0,
            mobileVerified = data["mobileVerified"] as? Boolean ?: false,
            emailVerified = data["emailVerified"] as? Boolean ?: false,
            rejectionReason = data["rejectionReason"] as? String ?: "",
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
            applicationId = data["applicationId"] as? String ?: "",
            licenseDocumentUrl = data["licenseDocumentUrl"] as? String ?: "",
            documentsCount = (data["documentsCount"] as? Number)?.toInt() ?: 0,
            mobileVerified = data["mobileVerified"] as? Boolean ?: false,
            emailVerified = data["emailVerified"] as? Boolean ?: false,
            rejectionReason = data["rejectionReason"] as? String ?: "",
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

    // --- Real-time status tracking for Application Submitted / Track Status ---

    fun observePartnerSubmission(
        collectionName: String,
        docId: String
    ): Flow<PartnerSubmissionResult?> {
        if (currentUserIdOrNull() == null || docId.isBlank()) return emptyFlow()
        return db.collection(collectionName).document(docId)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) return@map null
                when (collectionName) {
                    COLLECTION_DOCTORS -> snap.toDoctorSafe()?.let { d ->
                        val sub = listOf(d.qualification, d.speciality).filter { it.isNotBlank() }.joinToString(" — ")
                        PartnerSubmissionResult(
                            docId = d.id,
                            collectionName = COLLECTION_DOCTORS,
                            applicationId = d.applicationId.ifBlank { "VC-DR-PENDING" },
                            partnerType = PartnerType.DOCTOR,
                            displayName = d.ownerName,
                            subtitle = sub.ifBlank { "Doctor" },
                            licenseNumber = d.registrationNumber,
                            documentsCount = d.documentsCount,
                            profilePhotoUrl = d.profilePhotoUrl,
                            countryCode = d.country,
                            status = d.statusEnum,
                            rejectionReason = d.rejectionReason
                        )
                    }
                    COLLECTION_MEDICAL_STORES -> snap.toMedicalStoreSafe()?.let { s ->
                        PartnerSubmissionResult(
                            docId = s.id,
                            collectionName = COLLECTION_MEDICAL_STORES,
                            applicationId = s.applicationId.ifBlank { "VC-MS-PENDING" },
                            partnerType = PartnerType.MEDICAL_STORE,
                            displayName = s.storeName.ifBlank { s.ownerName },
                            subtitle = "Medical Store • ${s.city}",
                            licenseNumber = s.drugLicenseNumber,
                            documentsCount = s.documentsCount,
                            profilePhotoUrl = s.profilePhotoUrl,
                            countryCode = s.country,
                            status = s.statusEnum,
                            rejectionReason = s.rejectionReason
                        )
                    }
                    COLLECTION_DIAGNOSTIC_CENTERS -> snap.toDiagnosticCenterSafe()?.let { c ->
                        PartnerSubmissionResult(
                            docId = c.id,
                            collectionName = COLLECTION_DIAGNOSTIC_CENTERS,
                            applicationId = c.applicationId.ifBlank { "VC-DC-PENDING" },
                            partnerType = PartnerType.DIAGNOSTIC_CENTER,
                            displayName = c.centerName.ifBlank { c.ownerName },
                            subtitle = "Diagnostic Center • ${c.tests.size} tests",
                            licenseNumber = c.labRegistrationNumber,
                            documentsCount = c.documentsCount,
                            profilePhotoUrl = c.profilePhotoUrl,
                            countryCode = c.country,
                            status = c.statusEnum,
                            rejectionReason = c.rejectionReason
                        )
                    }
                    else -> null
                }
            }
            .catch { error ->
                handleFirestoreError(error, OperationType.GET, "$collectionName/$docId")
                throw error
            }
    }

    // --- Duplicate key check (license, mobile, email) via non-PII SHA-256 lock docs ---

    suspend fun checkDuplicatePartnerKeys(
        licenseNumber: String,
        mobile: String,
        email: String
    ): Result<Unit> = try {
        requireUserId()
        val licKey = PartnerSecurityHelper.sha256Key("lic", PartnerSecurityHelper.normalizeLicense(licenseNumber))
        val mobKey = PartnerSecurityHelper.sha256Key("mob", PartnerSecurityHelper.normalizeMobile(mobile))
        val emlKey = PartnerSecurityHelper.sha256Key("eml", PartnerSecurityHelper.normalizeEmail(email))

        val col = db.collection(COLLECTION_PARTNER_UNIQUE_KEYS)
        if (col.document(licKey).get().await().exists()) {
            return Result.failure(DuplicatePartnerFieldException("license"))
        }
        if (col.document(mobKey).get().await().exists()) {
            return Result.failure(DuplicatePartnerFieldException("mobile"))
        }
        if (col.document(emlKey).get().await().exists()) {
            return Result.failure(DuplicatePartnerFieldException("email"))
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- Create (always Pending + termsAccepted + mobileVerified + emailVerified + license doc + unique keys) ---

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
        localPhotoUri: Uri? = null,
        localLicenseDocUri: Uri? = null,
        licenseDocMimeType: String = "image/jpeg",
        mobileVerified: Boolean = false,
        emailVerified: Boolean = false
    ): Result<PartnerSubmissionResult> = try {
        val uid = requireUserId()
        if (!termsAccepted) {
            return Result.failure(IllegalArgumentException("Terms checkbox is compulsory."))
        }
        if (!mobileVerified) {
            return Result.failure(IllegalArgumentException("Please verify your mobile number via OTP."))
        }
        if (!emailVerified) {
            return Result.failure(IllegalArgumentException("Please verify your email address."))
        }
        if (localLicenseDocUri == null) {
            return Result.failure(IllegalArgumentException("License document upload is compulsory."))
        }
        checkDuplicatePartnerKeys(registrationNumber, mobile, email)
            .getOrElse { return Result.failure(it) }

        val cleanCountry = country.code.takeIf { it in VALID_COUNTRIES } ?: "INDIA"
        val docRef = db.collection(COLLECTION_DOCTORS).document()
        val applicationId = generateApplicationId(PartnerType.DOCTOR)

        val licenseUrl = PartnerSecurityHelper.uploadPartnerLicenseDocument(
            uid, COLLECTION_DOCTORS, docRef.id, localLicenseDocUri, licenseDocMimeType
        ).getOrElse { return Result.failure(it) }

        val photoUrl = if (localPhotoUri != null) {
            PartnerPhotoHelper.uploadPartnerPhoto(uid, COLLECTION_DOCTORS, docRef.id, localPhotoUri)
                .getOrElse { return Result.failure(it) }
        } else ""

        val docsCount = if (photoUrl.isNotBlank()) 2 else 1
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
            "applicationId" to applicationId,
            "licenseDocumentUrl" to licenseUrl,
            "documentsCount" to docsCount,
            "mobileVerified" to true,
            "emailVerified" to true,
            "rejectionReason" to "",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        commitPartnerWithUniqueKeys(docRef, payload, PartnerType.DOCTOR, uid, registrationNumber, mobile, email)
        val subtitle = listOf(qualification.trim(), speciality.trim()).filter { it.isNotBlank() }.joinToString(" — ")
        Result.success(
            PartnerSubmissionResult(
                docId = docRef.id,
                collectionName = COLLECTION_DOCTORS,
                applicationId = applicationId,
                partnerType = PartnerType.DOCTOR,
                displayName = ownerName.trim(),
                subtitle = subtitle.ifBlank { "Doctor" },
                licenseNumber = registrationNumber.trim(),
                documentsCount = docsCount,
                profilePhotoUrl = photoUrl,
                countryCode = cleanCountry
            )
        )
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
        localPhotoUri: Uri? = null,
        localLicenseDocUri: Uri? = null,
        licenseDocMimeType: String = "image/jpeg",
        mobileVerified: Boolean = false,
        emailVerified: Boolean = false
    ): Result<PartnerSubmissionResult> = try {
        val uid = requireUserId()
        if (!termsAccepted) {
            return Result.failure(IllegalArgumentException("Terms checkbox is compulsory."))
        }
        if (!mobileVerified) {
            return Result.failure(IllegalArgumentException("Please verify your mobile number via OTP."))
        }
        if (!emailVerified) {
            return Result.failure(IllegalArgumentException("Please verify your email address."))
        }
        if (localLicenseDocUri == null) {
            return Result.failure(IllegalArgumentException("Drug license document upload is compulsory."))
        }
        checkDuplicatePartnerKeys(drugLicenseNumber, mobile, email)
            .getOrElse { return Result.failure(it) }

        val cleanCountry = country.code.takeIf { it in VALID_COUNTRIES } ?: "INDIA"
        val docRef = db.collection(COLLECTION_MEDICAL_STORES).document()
        val applicationId = generateApplicationId(PartnerType.MEDICAL_STORE)

        val licenseUrl = PartnerSecurityHelper.uploadPartnerLicenseDocument(
            uid, COLLECTION_MEDICAL_STORES, docRef.id, localLicenseDocUri, licenseDocMimeType
        ).getOrElse { return Result.failure(it) }

        val photoUrl = if (localPhotoUri != null) {
            PartnerPhotoHelper.uploadPartnerPhoto(uid, COLLECTION_MEDICAL_STORES, docRef.id, localPhotoUri)
                .getOrElse { return Result.failure(it) }
        } else ""

        val docsCount = if (photoUrl.isNotBlank()) 2 else 1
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
            "applicationId" to applicationId,
            "licenseDocumentUrl" to licenseUrl,
            "documentsCount" to docsCount,
            "mobileVerified" to true,
            "emailVerified" to true,
            "rejectionReason" to "",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        commitPartnerWithUniqueKeys(docRef, payload, PartnerType.MEDICAL_STORE, uid, drugLicenseNumber, mobile, email)
        Result.success(
            PartnerSubmissionResult(
                docId = docRef.id,
                collectionName = COLLECTION_MEDICAL_STORES,
                applicationId = applicationId,
                partnerType = PartnerType.MEDICAL_STORE,
                displayName = storeName.trim().ifBlank { ownerName.trim() },
                subtitle = "Medical Store • ${city.trim()}",
                licenseNumber = drugLicenseNumber.trim(),
                documentsCount = docsCount,
                profilePhotoUrl = photoUrl,
                countryCode = cleanCountry
            )
        )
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
        localPhotoUri: Uri? = null,
        localLicenseDocUri: Uri? = null,
        licenseDocMimeType: String = "image/jpeg",
        mobileVerified: Boolean = false,
        emailVerified: Boolean = false
    ): Result<PartnerSubmissionResult> = try {
        val uid = requireUserId()
        if (!termsAccepted) {
            return Result.failure(IllegalArgumentException("Terms checkbox is compulsory."))
        }
        if (!mobileVerified) {
            return Result.failure(IllegalArgumentException("Please verify your mobile number via OTP."))
        }
        if (!emailVerified) {
            return Result.failure(IllegalArgumentException("Please verify your email address."))
        }
        if (localLicenseDocUri == null) {
            return Result.failure(IllegalArgumentException("Lab registration document upload is compulsory."))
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
        checkDuplicatePartnerKeys(labRegistrationNumber, mobile, email)
            .getOrElse { return Result.failure(it) }

        val cleanCountry = country.code.takeIf { it in VALID_COUNTRIES } ?: "INDIA"
        val docRef = db.collection(COLLECTION_DIAGNOSTIC_CENTERS).document()
        val applicationId = generateApplicationId(PartnerType.DIAGNOSTIC_CENTER)

        val licenseUrl = PartnerSecurityHelper.uploadPartnerLicenseDocument(
            uid, COLLECTION_DIAGNOSTIC_CENTERS, docRef.id, localLicenseDocUri, licenseDocMimeType
        ).getOrElse { return Result.failure(it) }

        val photoUrl = if (localPhotoUri != null) {
            PartnerPhotoHelper.uploadPartnerPhoto(uid, COLLECTION_DIAGNOSTIC_CENTERS, docRef.id, localPhotoUri)
                .getOrElse { return Result.failure(it) }
        } else ""

        val docsCount = if (photoUrl.isNotBlank()) 2 else 1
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
            "applicationId" to applicationId,
            "licenseDocumentUrl" to licenseUrl,
            "documentsCount" to docsCount,
            "mobileVerified" to true,
            "emailVerified" to true,
            "rejectionReason" to "",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        commitPartnerWithUniqueKeys(docRef, payload, PartnerType.DIAGNOSTIC_CENTER, uid, labRegistrationNumber, mobile, email)
        Result.success(
            PartnerSubmissionResult(
                docId = docRef.id,
                collectionName = COLLECTION_DIAGNOSTIC_CENTERS,
                applicationId = applicationId,
                partnerType = PartnerType.DIAGNOSTIC_CENTER,
                displayName = centerName.trim().ifBlank { ownerName.trim() },
                subtitle = "Diagnostic Center • ${cleanTests.size} tests",
                licenseNumber = labRegistrationNumber.trim(),
                documentsCount = docsCount,
                profilePhotoUrl = photoUrl,
                countryCode = cleanCountry
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, COLLECTION_DIAGNOSTIC_CENTERS)
        Result.failure(e)
    }

    private suspend fun commitPartnerWithUniqueKeys(
        partnerDocRef: com.google.firebase.firestore.DocumentReference,
        payload: HashMap<String, Any>,
        partnerType: PartnerType,
        uid: String,
        licenseNumber: String,
        mobile: String,
        email: String
    ) {
        val batch = db.batch()
        batch.set(partnerDocRef, payload)
        val lockPayload = hashMapOf<String, Any>(
            "ownerId" to uid,
            "partnerType" to partnerType.name,
            "createdAt" to FieldValue.serverTimestamp()
        )
        val col = db.collection(COLLECTION_PARTNER_UNIQUE_KEYS)
        batch.set(
            col.document(PartnerSecurityHelper.sha256Key("lic", PartnerSecurityHelper.normalizeLicense(licenseNumber))),
            lockPayload
        )
        batch.set(
            col.document(PartnerSecurityHelper.sha256Key("mob", PartnerSecurityHelper.normalizeMobile(mobile))),
            lockPayload
        )
        batch.set(
            col.document(PartnerSecurityHelper.sha256Key("eml", PartnerSecurityHelper.normalizeEmail(email))),
            lockPayload
        )
        batch.commit().await()
    }

    // --- User Safety Reporting for Doctors ---

    suspend fun submitDoctorReport(
        doctor: PartnerDoctor,
        reason: String,
        details: String
    ): Result<Unit> = try {
        val uid = requireUserId()
        val reporterName = runCatching {
            Firebase.auth.currentUser?.displayName?.trim().orEmpty()
        }.getOrDefault("").ifBlank { "Patient" }.take(100)
        val reportPayload = hashMapOf<String, Any>(
            "doctorId" to doctor.id.take(128),
            "doctorName" to doctor.ownerName.trim().take(120),
            "doctorRegNo" to doctor.registrationNumber.trim().take(80),
            "reporterId" to uid,
            "reporterName" to reporterName,
            "reason" to reason.trim().take(120),
            "details" to details.trim().take(500),
            "status" to "Open",
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection(COLLECTION_DOCTOR_REPORTS).document().set(reportPayload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, COLLECTION_DOCTOR_REPORTS)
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

    // --- User Bookings (Doctor / Medical Store / Diagnostic Center) ---

    suspend fun createBooking(
        userName: String,
        partnerId: String,
        partnerName: String,
        partnerType: PartnerType,
        countryCode: String,
        dateLabel: String,
        timeLabel: String,
        totalAmount: Double
    ): Result<String> = try {
        val uid = requireUserId()
        val cleanCountry = countryCode.takeIf { it in VALID_COUNTRIES } ?: "INDIA"
        val cleanDate = dateLabel.trim().let {
            if (it.length >= 8) it.take(20)
            else java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.US).format(java.util.Date())
        }
        val cleanTime = timeLabel.trim().ifBlank { "10:00 AM" }.take(30)
        val docRef = db.collection(COLLECTION_BOOKINGS).document()
        val payload = hashMapOf<String, Any>(
            "userId" to uid,
            "userName" to userName.trim().ifBlank { "Patient" }.take(100),
            "partnerId" to partnerId.trim().ifBlank { "partner" }.take(128),
            "partnerName" to partnerName.trim().ifBlank { "Partner" }.take(120),
            "partnerType" to partnerType.name,
            "country" to cleanCountry,
            "date" to cleanDate,
            "time" to cleanTime,
            "totalAmount" to totalAmount.coerceIn(0.0, 1000000.0),
            "status" to "Pending",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
        Result.success(docRef.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, COLLECTION_BOOKINGS)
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
