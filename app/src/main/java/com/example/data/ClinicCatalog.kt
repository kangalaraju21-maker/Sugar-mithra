package com.example.data

enum class ClinicType(val code: String, val labelTe: String, val labelEn: String) {
    PHC("PHC", "PHC", "PHC"),
    GOVT("GOVT", "ప్రభుత్వ ఆసుపత్రి", "Govt Hospital"),
    PRIVATE("PRIVATE", "ప్రైవేట్", "Private");

    companion object {
        fun fromCode(code: String): ClinicType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PHC
    }
}

data class ClinicItem(
    val id: String,
    val name: String,
    val type: ClinicType,
    val village: String,
    val distanceKm: Double,
    val phone: String,
    val open24Hours: Boolean,
    val address: String,
    val isCustom: Boolean = false
)

object ClinicCatalog {
    val DEMO_CLINICS: List<ClinicItem> = listOf(
        ClinicItem(
            id = "c1",
            name = "PHC Nalgonda Rural",
            type = ClinicType.PHC,
            village = "Nalgonda",
            distanceKm = 1.2,
            phone = "08682223401",
            open24Hours = true,
            address = "Main Road, Near Bus Stand, Nalgonda, Telangana"
        ),
        ClinicItem(
            id = "c2",
            name = "Government General Hospital",
            type = ClinicType.GOVT,
            village = "Nalgonda",
            distanceKm = 2.8,
            phone = "08682223108",
            open24Hours = true,
            address = "Collectorate Road, Nalgonda, Telangana"
        ),
        ClinicItem(
            id = "c3",
            name = "PHC Miryalaguda",
            type = ClinicType.PHC,
            village = "Miryalaguda",
            distanceKm = 3.5,
            phone = "08689242111",
            open24Hours = false,
            address = "Panchayat Street, Miryalaguda, Telangana"
        ),
        ClinicItem(
            id = "c4",
            name = "Sri Sai Care Clinic",
            type = ClinicType.PRIVATE,
            village = "Suryapet",
            distanceKm = 4.1,
            phone = "08684221456",
            open24Hours = false,
            address = "MG Road, Opposite Post Office, Suryapet"
        ),
        ClinicItem(
            id = "c5",
            name = "Area Govt Hospital Suryapet",
            type = ClinicType.GOVT,
            village = "Suryapet",
            distanceKm = 4.9,
            phone = "08684221108",
            open24Hours = true,
            address = "Khammam Cross Road, Suryapet, Telangana"
        ),
        ClinicItem(
            id = "c6",
            name = "PHC Tenali East",
            type = ClinicType.PHC,
            village = "Tenali",
            distanceKm = 5.6,
            phone = "08644225678",
            open24Hours = true,
            address = "Canal Bank Road, Tenali, Andhra Pradesh"
        ),
        ClinicItem(
            id = "c7",
            name = "Government District Hospital Guntur",
            type = ClinicType.GOVT,
            village = "Guntur",
            distanceKm = 6.4,
            phone = "08632222108",
            open24Hours = true,
            address = "Station Road, Kothapet, Guntur, AP"
        ),
        ClinicItem(
            id = "c8",
            name = "Lakshmi Nursing Home",
            type = ClinicType.PRIVATE,
            village = "Vijayawada",
            distanceKm = 7.2,
            phone = "08662473300",
            open24Hours = true,
            address = "Suryaraopet, Vijayawada, Andhra Pradesh"
        ),
        ClinicItem(
            id = "c9",
            name = "PHC Warangal Town",
            type = ClinicType.PHC,
            village = "Warangal",
            distanceKm = 8.0,
            phone = "08702441234",
            open24Hours = false,
            address = "Fort Road, Warangal, Telangana"
        ),
        ClinicItem(
            id = "c10",
            name = "Rama Devi Community Clinic",
            type = ClinicType.PRIVATE,
            village = "Khammam",
            distanceKm = 9.5,
            phone = "08742234567",
            open24Hours = false,
            address = "Wyra Road, Near Market, Khammam"
        )
    )
}
