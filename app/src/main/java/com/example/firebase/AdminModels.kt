package com.example.firebase

import androidx.annotation.Keep
import com.example.utils.CountryMode
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class BookingStatus(val rawValue: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    companion object {
        fun fromRaw(raw: String?): BookingStatus =
            entries.firstOrNull { it.rawValue.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class AdminUserRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val phoneNumber: String = "",
    val areaName: String = "",
    val country: String = "",
    val createdAt: Timestamp? = null
) {
    val safeName: String
        get() = displayName.trim().ifEmpty { "User" }

    val safePhone: String
        get() = phoneNumber.trim().ifEmpty { "Not provided" }

    val safeCountryCode: String
        get() = CountryMode.entries
            .firstOrNull { it.code.equals(country.trim(), ignoreCase = true) }
            ?.code ?: ""

    val safeCountryLabel: String
        get() = CountryMode.entries
            .firstOrNull { it.code.equals(country.trim(), ignoreCase = true) }
            ?.labelPrimary ?: areaName.trim().ifEmpty { "Not specified" }

    val joinDateFormatted: String
        get() = formatAdminDate(createdAt)
}

@Keep
@IgnoreExtraProperties
data class AdminBookingRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val partnerId: String = "",
    val partnerName: String = "",
    val partnerType: String = "",
    val country: String = "INDIA",
    val date: String = "",
    val time: String = "",
    val totalAmount: Double = 0.0,
    val status: String = BookingStatus.PENDING.rawValue,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val statusEnum: BookingStatus
        get() = BookingStatus.fromRaw(status)

    val formattedAmount: String
        get() = formatPartnerAmount(country, totalAmount)

    val countryLabel: String
        get() = CountryMode.fromCode(country).labelPrimary

    val partnerTypeLabel: String
        get() = when (partnerType.uppercase(Locale.US)) {
            "DOCTOR" -> "Doctor"
            "MEDICAL_STORE" -> "Medical Store"
            "DIAGNOSTIC_CENTER" -> "Diagnostic Center"
            else -> "Partner"
        }
}

data class AdminPartnerItem(
    val docId: String,
    val collectionName: String,
    val partnerType: PartnerType,
    val typeLabel: String,
    val displayName: String,
    val ownerName: String,
    val mobile: String,
    val email: String,
    val country: String,
    val city: String,
    val address: String,
    val licenseOrRegNo: String,
    val timings: String,
    val homeService: Boolean,
    val homeServiceLabel: String,
    val feesSummary: String,
    val detailRows: List<Pair<String, String>>,
    val tests: List<LabTestPrice> = emptyList(),
    val status: PartnerStatus,
    val profilePhotoUrl: String = "",
    val applicationId: String = "",
    val licenseDocumentUrl: String = "",
    val documentsCount: Int = 0,
    val mobileVerified: Boolean = false,
    val emailVerified: Boolean = false,
    val rejectionReason: String = "",
    val createdAt: Timestamp? = null,
    val appliedDateFormatted: String = formatAdminDate(createdAt)
) {
    val countryMode: CountryMode
        get() = CountryMode.fromCode(country)
}

data class BookingStats(
    val total: Int = 0,
    val today: Int = 0,
    val upcoming: Int = 0,
    val completed: Int = 0
)

data class MonthlyCountryRevenue(
    val countryCode: String,
    val countryLabel: String,
    val totalAmount: Double,
    val bookingCount: Int,
    val formattedAmount: String
)

fun formatAdminDate(timestamp: Timestamp?): String {
    if (timestamp == null) return "—"
    return runCatching {
        SimpleDateFormat("dd MMM yyyy", Locale.US).format(timestamp.toDate())
    }.getOrDefault("—")
}

private fun parseBookingDate(raw: String): Calendar? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    val patterns = listOf("yyyy-MM-dd", "dd-MM-yyyy", "dd/MM/yyyy", "dd MMM yyyy", "MMM dd, yyyy")
    for (pattern in patterns) {
        val parsed = runCatching {
            val fmt = SimpleDateFormat(pattern, Locale.US)
            fmt.isLenient = false
            fmt.parse(trimmed)
        }.getOrNull()
        if (parsed != null) {
            return Calendar.getInstance().apply {
                time = parsed
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
    }
    return null
}

private fun todayStart(): Calendar = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}

fun computeBookingStats(bookings: List<AdminBookingRecord>): BookingStats {
    val today = todayStart()
    var todayCount = 0
    var upcomingCount = 0
    var completedCount = 0
    bookings.forEach { booking ->
        val status = booking.statusEnum
        if (status == BookingStatus.COMPLETED) {
            completedCount++
        }
        val cal = parseBookingDate(booking.date)
        if (cal != null && status != BookingStatus.CANCELLED) {
            val sameDay = cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
            if (sameDay) {
                todayCount++
            } else if (cal.after(today) && status != BookingStatus.COMPLETED) {
                upcomingCount++
            }
        } else if (status == BookingStatus.PENDING || status == BookingStatus.CONFIRMED) {
            upcomingCount++
        }
    }
    return BookingStats(
        total = bookings.size,
        today = todayCount,
        upcoming = upcomingCount,
        completed = completedCount
    )
}

fun computeMonthlyRevenueByCountry(bookings: List<AdminBookingRecord>): List<MonthlyCountryRevenue> {
    val now = Calendar.getInstance()
    val currentYear = now.get(Calendar.YEAR)
    val currentMonth = now.get(Calendar.MONTH)

    val monthBookings = bookings.filter { booking ->
        if (booking.statusEnum == BookingStatus.CANCELLED) return@filter false
        val cal = parseBookingDate(booking.date) ?: booking.createdAt?.toDate()?.let { d ->
            Calendar.getInstance().apply { time = d }
        } ?: return@filter false
        cal.get(Calendar.YEAR) == currentYear && cal.get(Calendar.MONTH) == currentMonth
    }

    return monthBookings
        .groupBy { CountryMode.fromCode(it.country).code }
        .entries
        .map { (countryCode, items) ->
            val sum = items.sumOf { it.totalAmount }
            val mode = CountryMode.fromCode(countryCode)
            MonthlyCountryRevenue(
                countryCode = mode.code,
                countryLabel = mode.labelPrimary,
                totalAmount = sum,
                bookingCount = items.size,
                formattedAmount = formatPartnerAmount(mode.code, sum)
            )
        }
        .sortedBy { it.countryCode }
}

fun PartnerDoctor.toAdminItem(): AdminPartnerItem = AdminPartnerItem(
    docId = id,
    collectionName = COLLECTION_DOCTORS,
    partnerType = PartnerType.DOCTOR,
    typeLabel = "Doctor",
    displayName = ownerName.ifBlank { "Doctor" },
    ownerName = ownerName,
    mobile = mobile,
    email = email,
    country = country,
    city = city,
    address = address,
    licenseOrRegNo = registrationNumber,
    timings = "$openingTime – $closingTime",
    homeService = homeService,
    homeServiceLabel = if (homeService) "Home Visit Available" else "Clinic Only",
    feesSummary = "Clinic ${formatPartnerAmount(country, clinicFee)} • Video ${formatPartnerAmount(country, videoFee)}",
    detailRows = listOf(
        "Speciality" to speciality.ifBlank { "—" },
        "Qualification" to qualification.ifBlank { "—" },
        "Registration No." to registrationNumber.ifBlank { "—" },
        "Clinic Fee" to formatPartnerAmount(country, clinicFee),
        "Video Fee" to formatPartnerAmount(country, videoFee),
        "Available Days" to availableDays.ifBlank { "—" },
        "Time Slots" to timeSlots.ifBlank { "—" },
        "Timings" to "$openingTime – $closingTime",
        "Home Visit" to if (homeService) "Yes" else "No"
    ),
    status = statusEnum,
    profilePhotoUrl = profilePhotoUrl,
    applicationId = applicationId,
    licenseDocumentUrl = licenseDocumentUrl,
    documentsCount = documentsCount,
    mobileVerified = mobileVerified,
    emailVerified = emailVerified,
    rejectionReason = rejectionReason,
    createdAt = createdAt
)

fun PartnerMedicalStore.toAdminItem(): AdminPartnerItem = AdminPartnerItem(
    docId = id,
    collectionName = COLLECTION_MEDICAL_STORES,
    partnerType = PartnerType.MEDICAL_STORE,
    typeLabel = "Medical Store",
    displayName = storeName.ifBlank { ownerName.ifBlank { "Medical Store" } },
    ownerName = ownerName,
    mobile = mobile,
    email = email,
    country = country,
    city = city,
    address = address,
    licenseOrRegNo = drugLicenseNumber,
    timings = "$openingTime – $closingTime",
    homeService = homeService,
    homeServiceLabel = if (homeService) "Home Delivery Available" else "Store Pickup Only",
    feesSummary = "Delivery ${formatPartnerAmount(country, deliveryCharge)} • Min Order ${formatPartnerAmount(country, minOrderAmount)}",
    detailRows = listOf(
        "Store Name" to storeName.ifBlank { "—" },
        "Owner Name" to ownerName.ifBlank { "—" },
        "Drug License No." to drugLicenseNumber.ifBlank { "—" },
        "Delivery Charge" to formatPartnerAmount(country, deliveryCharge),
        "Min Order Amount" to formatPartnerAmount(country, minOrderAmount),
        "Accepts Prescription" to if (acceptsPrescription) "Yes" else "No",
        "Home Delivery" to if (homeService) "Yes" else "No",
        "Timings" to "$openingTime – $closingTime"
    ),
    status = statusEnum,
    profilePhotoUrl = profilePhotoUrl,
    applicationId = applicationId,
    licenseDocumentUrl = licenseDocumentUrl,
    documentsCount = documentsCount,
    mobileVerified = mobileVerified,
    emailVerified = emailVerified,
    rejectionReason = rejectionReason,
    createdAt = createdAt
)

fun PartnerDiagnosticCenter.toAdminItem(): AdminPartnerItem = AdminPartnerItem(
    docId = id,
    collectionName = COLLECTION_DIAGNOSTIC_CENTERS,
    partnerType = PartnerType.DIAGNOSTIC_CENTER,
    typeLabel = "Diagnostic Center",
    displayName = centerName.ifBlank { ownerName.ifBlank { "Diagnostic Center" } },
    ownerName = ownerName,
    mobile = mobile,
    email = email,
    country = country,
    city = city,
    address = address,
    licenseOrRegNo = labRegistrationNumber,
    timings = "$openingTime – $closingTime",
    homeService = homeService,
    homeServiceLabel = if (homeService) "Home Sample Collection" else "Center Visit Only",
    feesSummary = "Collection ${formatPartnerAmount(country, collectionCharge)} • ${tests.size} Tests",
    detailRows = listOf(
        "Center Name" to centerName.ifBlank { "—" },
        "Owner Name" to ownerName.ifBlank { "—" },
        "Lab Reg. No." to labRegistrationNumber.ifBlank { "—" },
        "Sample Collection Charge" to formatPartnerAmount(country, collectionCharge),
        "Home Collection" to if (homeService) "Yes" else "No",
        "Timings" to "$openingTime – $closingTime",
        "Listed Tests" to "${tests.size}"
    ),
    tests = tests,
    status = statusEnum,
    profilePhotoUrl = profilePhotoUrl,
    applicationId = applicationId,
    licenseDocumentUrl = licenseDocumentUrl,
    documentsCount = documentsCount,
    mobileVerified = mobileVerified,
    emailVerified = emailVerified,
    rejectionReason = rejectionReason,
    createdAt = createdAt
)
