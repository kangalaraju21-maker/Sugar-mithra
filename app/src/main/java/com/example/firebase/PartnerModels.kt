package com.example.firebase

import androidx.annotation.Keep
import com.example.utils.CountryMode
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val VELACARE_ADMIN_EMAIL = AdminConfig.ADMIN_EMAIL
const val COLLECTION_DOCTORS = "doctors"
const val COLLECTION_MEDICAL_STORES = "medicalStores"
const val COLLECTION_DIAGNOSTIC_CENTERS = "diagnosticCenters"
const val COLLECTION_BOOKINGS = "bookings"
const val COLLECTION_USERS = "users"
const val COLLECTION_PARTNER_UNIQUE_KEYS = "partnerUniqueKeys"
const val COLLECTION_ADMIN_LOGS = "adminLogs"
const val COLLECTION_DOCTOR_REPORTS = "doctorReports"

val PARTNER_REJECTION_REASONS = listOf(
    "License is not clear",
    "Details do not match",
    "Fake document",
    "Other"
)

val DOCTOR_REPORT_REASONS = listOf(
    "Fake or invalid credentials",
    "Incorrect fees or overcharging",
    "Unprofessional behaviour",
    "Clinic details do not match",
    "Other"
)

class DuplicatePartnerFieldException(val fieldKey: String) : Exception("Already registered ($fieldKey)")

enum class PartnerType(val collectionName: String, val appIdPrefix: String) {
    DOCTOR(COLLECTION_DOCTORS, "DR"),
    MEDICAL_STORE(COLLECTION_MEDICAL_STORES, "MS"),
    DIAGNOSTIC_CENTER(COLLECTION_DIAGNOSTIC_CENTERS, "DC")
}

fun generateApplicationId(type: PartnerType): String {
    val year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
    val digits = (10000 + java.security.SecureRandom().nextInt(90000))
    return "VC-${type.appIdPrefix}-$year-$digits"
}

enum class PartnerStatus(val rawValue: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    DISABLED("Disabled");

    companion object {
        fun fromRaw(raw: String?): PartnerStatus =
            entries.firstOrNull { it.rawValue.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

fun isCurrentUserVerifiedAdmin(): Boolean {
    val user = runCatching { Firebase.auth.currentUser }.getOrNull() ?: return false
    val email = user.email?.trim().orEmpty()
    return user.isEmailVerified && email.isNotEmpty() && email.equals(VELACARE_ADMIN_EMAIL.trim(), ignoreCase = true)
}

fun partnerCurrencySymbol(countryCode: String): String = when (CountryMode.fromCode(countryCode)) {
    CountryMode.INDIA -> "₹"
    CountryMode.USA -> "$"
    CountryMode.UK -> "£"
    CountryMode.UAE -> "AED "
    CountryMode.CANADA -> "CA$"
    CountryMode.AUSTRALIA -> "A$"
}

fun formatPartnerAmount(countryCode: String, amount: Double): String {
    val sym = partnerCurrencySymbol(countryCode)
    val clean = if (amount % 1.0 == 0.0) amount.toLong().toString() else String.format("%.2f", amount)
    return "$sym$clean"
}

@Keep
@IgnoreExtraProperties
data class LabTestPrice(
    val name: String = "",
    val price: Double = 0.0
)

data class PartnerSubmissionResult(
    val docId: String,
    val collectionName: String,
    val applicationId: String,
    val partnerType: PartnerType,
    val displayName: String,
    val subtitle: String,
    val licenseNumber: String,
    val documentsCount: Int,
    val profilePhotoUrl: String,
    val countryCode: String,
    val status: PartnerStatus = PartnerStatus.PENDING,
    val rejectionReason: String = ""
)

@Keep
@IgnoreExtraProperties
data class AdminLogRecord(
    @DocumentId val id: String = "",
    val adminUid: String = "",
    val adminEmail: String = "",
    val action: String = "",
    val partnerId: String = "",
    val partnerName: String = "",
    val partnerCollection: String = "",
    val applicationId: String = "",
    val reason: String = "",
    val dateLabel: String = "",
    val timeLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DoctorReportRecord(
    @DocumentId val id: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val doctorRegNo: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val reason: String = "",
    val details: String = "",
    val status: String = "Open",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PartnerDoctor(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val mobile: String = "",
    val email: String = "",
    val country: String = "INDIA",
    val city: String = "",
    val address: String = "",
    val openingTime: String = "09:00 AM",
    val closingTime: String = "08:00 PM",
    val homeService: Boolean = false,
    val termsAccepted: Boolean = false,
    val status: String = PartnerStatus.PENDING.rawValue,
    val speciality: String = "",
    val qualification: String = "",
    val registrationNumber: String = "",
    val clinicFee: Double = 0.0,
    val videoFee: Double = 0.0,
    val availableDays: String = "",
    val timeSlots: String = "",
    val profilePhotoUrl: String = "",
    val applicationId: String = "",
    val licenseDocumentUrl: String = "",
    val documentsCount: Int = 0,
    val mobileVerified: Boolean = false,
    val emailVerified: Boolean = false,
    val rejectionReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: PartnerStatus get() = PartnerStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class PartnerMedicalStore(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val mobile: String = "",
    val email: String = "",
    val country: String = "INDIA",
    val city: String = "",
    val address: String = "",
    val openingTime: String = "08:00 AM",
    val closingTime: String = "10:00 PM",
    val homeService: Boolean = false,
    val termsAccepted: Boolean = false,
    val status: String = PartnerStatus.PENDING.rawValue,
    val storeName: String = "",
    val drugLicenseNumber: String = "",
    val deliveryCharge: Double = 0.0,
    val minOrderAmount: Double = 0.0,
    val acceptsPrescription: Boolean = false,
    val profilePhotoUrl: String = "",
    val applicationId: String = "",
    val licenseDocumentUrl: String = "",
    val documentsCount: Int = 0,
    val mobileVerified: Boolean = false,
    val emailVerified: Boolean = false,
    val rejectionReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: PartnerStatus get() = PartnerStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class PartnerDiagnosticCenter(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val mobile: String = "",
    val email: String = "",
    val country: String = "INDIA",
    val city: String = "",
    val address: String = "",
    val openingTime: String = "07:00 AM",
    val closingTime: String = "09:00 PM",
    val homeService: Boolean = false,
    val termsAccepted: Boolean = false,
    val status: String = PartnerStatus.PENDING.rawValue,
    val centerName: String = "",
    val labRegistrationNumber: String = "",
    val collectionCharge: Double = 0.0,
    val tests: List<LabTestPrice> = emptyList(),
    val profilePhotoUrl: String = "",
    val applicationId: String = "",
    val licenseDocumentUrl: String = "",
    val documentsCount: Int = 0,
    val mobileVerified: Boolean = false,
    val emailVerified: Boolean = false,
    val rejectionReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: PartnerStatus get() = PartnerStatus.fromRaw(status)
}

/**
 * Palette aligned 1:1 with VelaCare's locked app-wide theme (EmPalette):
 * dark green #0B3D2E, cream #FFF8E7, orange #F97316, and white #FFFFFF.
 */
object PartnerColors {
    val DarkGreen = com.example.ui.sahayam.EmPalette.Deep
    val Cream = com.example.ui.sahayam.EmPalette.MintBg
    val Orange = com.example.ui.sahayam.EmPalette.Orange
    val White = com.example.ui.sahayam.EmPalette.White
}
