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

enum class PartnerType(val collectionName: String) {
    DOCTOR(COLLECTION_DOCTORS),
    MEDICAL_STORE(COLLECTION_MEDICAL_STORES),
    DIAGNOSTIC_CENTER(COLLECTION_DIAGNOSTIC_CENTERS)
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
    return user.isEmailVerified && user.email.equals(VELACARE_ADMIN_EMAIL, ignoreCase = true)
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
