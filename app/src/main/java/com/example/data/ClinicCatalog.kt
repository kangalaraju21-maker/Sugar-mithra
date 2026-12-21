package com.example.data

enum class ClinicType(val code: String, val labelTe: String, val labelEn: String) {
    PHC("PHC", "PHC", "PHC"),
    GOVT("GOVT", "ప్రభుత్వ ఆసుపత్రి", "Govt Hospital"),
    PRIVATE("PRIVATE", "ప్రైవేట్", "Private"),
    PHARMACY("PHARMACY", "మెడికల్ స్టోర్", "Medical Store");

    companion object {
        fun fromCode(code: String): ClinicType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PHC
    }
}

enum class ClinicFilterMode(val labelTe: String, val labelEn: String) {
    ALL("అన్నీ", "All"),
    HOSPITALS("ఆసుపత్రులు", "Hospitals"),
    PHARMACIES("స్టోర్లు", "Stores"),
    LABS("ల్యాబ్స్", "Labs")
}

data class AreaChip(
    val query: String,
    val labelTe: String,
    val labelEn: String
) {
    val displayLabel: String
        get() = if (labelTe.isBlank()) labelEn else "$labelEn $labelTe"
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
    val isCustom: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val supportsTeleOrder: Boolean = false,
    val isCloud: Boolean = false,
    val cloudId: String? = null,
    val isOwnedByCurrentUser: Boolean = false,
    val openTimeText: String = "",
    val isLab: Boolean = false,
    val isLiveOsm: Boolean = false
)

object ClinicCatalog {
    val BHADRADRI_AREA_CHIPS: List<AreaChip> = listOf(
        AreaChip(query = "", labelTe = "", labelEn = "All"),
        AreaChip(query = "Kothagudem", labelTe = "కొత్తగూడెం", labelEn = "Kothagudem"),
        AreaChip(query = "Palwancha", labelTe = "పాల్వంచ", labelEn = "Palwancha"),
        AreaChip(query = "Yellandu", labelTe = "ఇల్లందు", labelEn = "Yellandu"),
        AreaChip(query = "Bhadrachalam", labelTe = "భద్రాచలం", labelEn = "Bhadrachalam")
    )

    val QUICK_AREAS: List<String> = listOf(
        "Kothagudem",
        "Palwancha",
        "Yellandu",
        "Bhadrachalam",
        "Nalgonda",
        "Hyderabad",
        "Vijayawada",
        "Guntur",
        "Suryapet",
        "Miryalaguda",
        "Tenali",
        "Warangal",
        "Khammam",
        "Visakhapatnam",
        "Tirupati"
    )

    val BHADRADRI_HOSPITALS: List<ClinicItem> = listOf(
        // Kothagudem (4)
        ClinicItem(
            id = "bk_h1",
            name = "Govt General Hospital",
            type = ClinicType.GOVT,
            village = "Kothagudem",
            distanceKm = 1.0,
            phone = "",
            open24Hours = true,
            address = "Kothagudem, Bhadradri Kothagudem, Telangana",
            latitude = 17.5514,
            longitude = 80.6197,
            openTimeText = "24 Hours"
        ),
        ClinicItem(
            id = "bk_h2",
            name = "Surya Multi Speciality Hospital",
            type = ClinicType.PRIVATE,
            village = "Kothagudem",
            distanceKm = 1.4,
            phone = "",
            open24Hours = true,
            address = "Ganesh Temple area, Kothagudem, Telangana",
            latitude = 17.5535,
            longitude = 80.6182,
            openTimeText = "24 Hours"
        ),
        ClinicItem(
            id = "bk_h3",
            name = "Star Hospital",
            type = ClinicType.PRIVATE,
            village = "Kothagudem",
            distanceKm = 1.8,
            phone = "+917981971015",
            open24Hours = true,
            address = "Bhadrachalam Road, Kothagudem, Telangana",
            latitude = 17.5562,
            longitude = 80.6250,
            openTimeText = "24 Hours"
        ),
        ClinicItem(
            id = "bk_h4",
            name = "JMJ Pranahita Super Speciality Hospital",
            type = ClinicType.PRIVATE,
            village = "Kothagudem",
            distanceKm = 2.1,
            phone = "",
            open24Hours = true,
            address = "Gajula Rajam Basthi Road, Kothagudem, Telangana",
            latitude = 17.5488,
            longitude = 80.6225,
            openTimeText = "24 Hours"
        ),
        // Palwancha (4)
        ClinicItem(
            id = "bk_h5",
            name = "Government Area Hospital",
            type = ClinicType.GOVT,
            village = "Palwancha",
            distanceKm = 1.0,
            phone = "",
            open24Hours = true,
            address = "Palwancha, Bhadradri Kothagudem, Telangana",
            latitude = 17.5965,
            longitude = 80.6952,
            openTimeText = "24 Hours"
        ),
        ClinicItem(
            id = "bk_h6",
            name = "Dr Ram Mohan Hospital",
            type = ClinicType.PRIVATE,
            village = "Palwancha",
            distanceKm = 1.3,
            phone = "",
            open24Hours = false,
            address = "Dr Rammohan Rao Hospital Road, Palwancha, Telangana",
            latitude = 17.5980,
            longitude = 80.6970,
            openTimeText = "Check timings"
        ),
        ClinicItem(
            id = "bk_h7",
            name = "Srija Hospital",
            type = ClinicType.PRIVATE,
            village = "Palwancha",
            distanceKm = 1.6,
            phone = "",
            open24Hours = false,
            address = "Forest Office Road, Palwancha, Telangana",
            latitude = 17.5948,
            longitude = 80.6935,
            openTimeText = "Check timings"
        ),
        ClinicItem(
            id = "bk_h8",
            name = "TV Ram Hospital",
            type = ClinicType.PRIVATE,
            village = "Palwancha",
            distanceKm = 1.9,
            phone = "",
            open24Hours = false,
            address = "Main Market Road, Palwancha, Telangana",
            latitude = 17.5955,
            longitude = 80.6982,
            openTimeText = "Check timings"
        ),
        // Yellandu (4)
        ClinicItem(
            id = "bk_h9",
            name = "Mana Hospital",
            type = ClinicType.PRIVATE,
            village = "Yellandu",
            distanceKm = 0.8,
            phone = "",
            open24Hours = true,
            address = "Bus Stand Centre, Yellandu, Telangana",
            latitude = 17.5945,
            longitude = 80.3312,
            openTimeText = "24 Hours"
        ),
        ClinicItem(
            id = "bk_h10",
            name = "Srinivasa Children Hospital",
            type = ClinicType.PRIVATE,
            village = "Yellandu",
            distanceKm = 1.1,
            phone = "+919550332500",
            open24Hours = false,
            address = "Jagadamba Center, Yellandu, Telangana",
            latitude = 17.5958,
            longitude = 80.3296,
            openTimeText = "Check timings"
        ),
        ClinicItem(
            id = "bk_h11",
            name = "Rao's Speciality Hospital",
            type = ClinicType.PRIVATE,
            village = "Yellandu",
            distanceKm = 1.4,
            phone = "+919866141615",
            open24Hours = true,
            address = "Yellandu, Bhadradri Kothagudem, Telangana",
            latitude = 17.5930,
            longitude = 80.3328,
            openTimeText = "24 Hours"
        ),
        ClinicItem(
            id = "bk_h12",
            name = "LVPEI Yellandu Eye",
            type = ClinicType.PRIVATE,
            village = "Yellandu",
            distanceKm = 1.7,
            phone = "+919465637462",
            open24Hours = false,
            address = "Yellandu, Bhadradri Kothagudem, Telangana",
            latitude = 17.5968,
            longitude = 80.3340,
            openTimeText = "Check timings"
        ),
        // Bhadrachalam (4)
        ClinicItem(
            id = "bk_h13",
            name = "Neeraja Multispeciality Hospital",
            type = ClinicType.PRIVATE,
            village = "Bhadrachalam",
            distanceKm = 0.9,
            phone = "+918688984986",
            open24Hours = true,
            address = "Bus Stand Out Gate, Bhadrachalam, Telangana",
            latitude = 17.6688,
            longitude = 80.8936,
            openTimeText = "24 Hours"
        ),
        ClinicItem(
            id = "bk_h14",
            name = "Jayabhrathi Multi Specialty Hospital",
            type = ClinicType.PRIVATE,
            village = "Bhadrachalam",
            distanceKm = 1.8,
            phone = "+918743233713",
            open24Hours = true,
            address = "NH30 Burgampahad, Bhadrachalam, Telangana",
            latitude = 17.6625,
            longitude = 80.8840,
            openTimeText = "24 Hours"
        ),
        ClinicItem(
            id = "bk_h15",
            name = "Padmavathi Hospitals",
            type = ClinicType.PRIVATE,
            village = "Bhadrachalam",
            distanceKm = 1.2,
            phone = "+919055456456",
            open24Hours = true,
            address = "UB Road, Bhadrachalam, Telangana",
            latitude = 17.6705,
            longitude = 80.8962,
            openTimeText = "24 Hours"
        ),
        ClinicItem(
            id = "bk_h16",
            name = "Sarojini Hospital",
            type = ClinicType.PRIVATE,
            village = "Bhadrachalam",
            distanceKm = 1.5,
            phone = "+918743233715",
            open24Hours = true,
            address = "Bhadrachalam, Bhadradri Kothagudem, Telangana",
            latitude = 17.6718,
            longitude = 80.8920,
            openTimeText = "24 Hours"
        )
    )

    val BHADRADRI_PHARMACIES: List<ClinicItem> = listOf(
        // Kothagudem (5)
        ClinicItem(
            id = "bk_p1",
            name = "MedPlus",
            type = ClinicType.PHARMACY,
            village = "Kothagudem",
            distanceKm = 0.6,
            phone = "+916300934914",
            open24Hours = false,
            address = "Bhajan Mandir Road, Kothagudem, Telangana",
            latitude = 17.5522,
            longitude = 80.6190,
            supportsTeleOrder = true,
            openTimeText = "7AM-11PM"
        ),
        ClinicItem(
            id = "bk_p2",
            name = "Apollo Pharmacy",
            type = ClinicType.PHARMACY,
            village = "Kothagudem",
            distanceKm = 0.9,
            phone = "+918121019130",
            open24Hours = false,
            address = "beside Sravanthi Hospital, Kothagudem, Telangana",
            latitude = 17.5538,
            longitude = 80.6212,
            supportsTeleOrder = true,
            openTimeText = "7AM-11PM"
        ),
        ClinicItem(
            id = "bk_p3",
            name = "Apollo Pharmacy",
            type = ClinicType.PHARMACY,
            village = "Kothagudem",
            distanceKm = 1.1,
            phone = "+917942813578",
            open24Hours = false,
            address = "opposite Stadium, Kothagudem, Telangana",
            latitude = 17.5504,
            longitude = 80.6175,
            supportsTeleOrder = true,
            openTimeText = ""
        ),
        ClinicItem(
            id = "bk_p4",
            name = "Naveen Medical Hall",
            type = ClinicType.PHARMACY,
            village = "Kothagudem",
            distanceKm = 1.2,
            phone = "",
            open24Hours = false,
            address = "Bhajan Mandir Road, Kothagudem, Telangana",
            latitude = 17.5525,
            longitude = 80.6194,
            supportsTeleOrder = false,
            openTimeText = ""
        ),
        ClinicItem(
            id = "bk_p5",
            name = "Sahithi Medical Stores",
            type = ClinicType.PHARMACY,
            village = "Kothagudem",
            distanceKm = 1.5,
            phone = "",
            open24Hours = false,
            address = "Kothagudem, Bhadradri Kothagudem, Telangana",
            latitude = 17.5510,
            longitude = 80.6208,
            supportsTeleOrder = false,
            openTimeText = ""
        ),
        // Palwancha (5)
        ClinicItem(
            id = "bk_p6",
            name = "Apollo Pharmacy",
            type = ClinicType.PHARMACY,
            village = "Palwancha",
            distanceKm = 0.7,
            phone = "+917942845589",
            open24Hours = false,
            address = "Market Road, Palwancha, Telangana",
            latitude = 17.5960,
            longitude = 80.6968,
            supportsTeleOrder = true,
            openTimeText = "7AM-11PM"
        ),
        ClinicItem(
            id = "bk_p7",
            name = "Med Life Medicals",
            type = ClinicType.PHARMACY,
            village = "Palwancha",
            distanceKm = 0.9,
            phone = "+919912455881",
            open24Hours = false,
            address = "RTC Bus Stand, Palwancha, Telangana",
            latitude = 17.5972,
            longitude = 80.6945,
            supportsTeleOrder = true,
            openTimeText = ""
        ),
        ClinicItem(
            id = "bk_p8",
            name = "Sri Hari Medical",
            type = ClinicType.PHARMACY,
            village = "Palwancha",
            distanceKm = 1.2,
            phone = "+918309690487",
            open24Hours = false,
            address = "Shastri Road, Palwancha, Telangana",
            latitude = 17.5952,
            longitude = 80.6960,
            supportsTeleOrder = true,
            openTimeText = ""
        ),
        ClinicItem(
            id = "bk_p9",
            name = "Janatha Medicals",
            type = ClinicType.PHARMACY,
            village = "Palwancha",
            distanceKm = 1.4,
            phone = "+919553240999",
            open24Hours = false,
            address = "Palwancha, Bhadradri Kothagudem, Telangana",
            latitude = 17.5968,
            longitude = 80.6980,
            supportsTeleOrder = true,
            openTimeText = ""
        ),
        ClinicItem(
            id = "bk_p10",
            name = "Kishore Medical Shop",
            type = ClinicType.PHARMACY,
            village = "Palwancha",
            distanceKm = 1.6,
            phone = "",
            open24Hours = false,
            address = "Tahsildar Office Road, Palwancha, Telangana",
            latitude = 17.5944,
            longitude = 80.6942,
            supportsTeleOrder = false,
            openTimeText = ""
        ),
        // Yellandu (5)
        ClinicItem(
            id = "bk_p11",
            name = "Apollo Pharmacy",
            type = ClinicType.PHARMACY,
            village = "Yellandu",
            distanceKm = 0.6,
            phone = "+918745255577",
            open24Hours = false,
            address = "Main Road, Yellandu, Telangana",
            latitude = 17.5950,
            longitude = 80.3318,
            supportsTeleOrder = false,
            openTimeText = "7AM-11PM"
        ),
        ClinicItem(
            id = "bk_p12",
            name = "National Medical Store",
            type = ClinicType.PHARMACY,
            village = "Yellandu",
            distanceKm = 0.9,
            phone = "+919705639521",
            open24Hours = false,
            address = "Yellandu, Bhadradri Kothagudem, Telangana",
            latitude = 17.5942,
            longitude = 80.3304,
            supportsTeleOrder = true,
            openTimeText = ""
        ),
        ClinicItem(
            id = "bk_p13",
            name = "Rammohan Medicals",
            type = ClinicType.PHARMACY,
            village = "Yellandu",
            distanceKm = 1.2,
            phone = "+919989191857",
            open24Hours = false,
            address = "24 Area, Yellandu, Telangana",
            latitude = 17.5975,
            longitude = 80.3322,
            supportsTeleOrder = true,
            openTimeText = ""
        ),
        ClinicItem(
            id = "bk_p14",
            name = "Jan Aushadhi Store",
            type = ClinicType.PHARMACY,
            village = "Yellandu",
            distanceKm = 1.3,
            phone = "+918022264021",
            open24Hours = false,
            address = "Aam Bazar, Yellandu, Telangana",
            latitude = 17.5936,
            longitude = 80.3292,
            supportsTeleOrder = false,
            openTimeText = ""
        ),
        ClinicItem(
            id = "bk_p15",
            name = "Eeshwar Medicals",
            type = ClinicType.PHARMACY,
            village = "Yellandu",
            distanceKm = 1.5,
            phone = "",
            open24Hours = false,
            address = "Yellandu, Bhadradri Kothagudem, Telangana",
            latitude = 17.5956,
            longitude = 80.3335,
            supportsTeleOrder = false,
            openTimeText = ""
        ),
        // Bhadrachalam (5)
        ClinicItem(
            id = "bk_p16",
            name = "Life Care Pharmacy",
            type = ClinicType.PHARMACY,
            village = "Bhadrachalam",
            distanceKm = 0.6,
            phone = "+917661982383",
            open24Hours = false,
            address = "Bridge Road, Bhadrachalam, Telangana",
            latitude = 17.6692,
            longitude = 80.8915,
            supportsTeleOrder = true,
            openTimeText = "7AM-11PM"
        ),
        ClinicItem(
            id = "bk_p17",
            name = "MedPlus",
            type = ClinicType.PHARMACY,
            village = "Bhadrachalam",
            distanceKm = 0.8,
            phone = "+919281017445",
            open24Hours = false,
            address = "ITDA Road, Bhadrachalam, Telangana",
            latitude = 17.6725,
            longitude = 80.8950,
            supportsTeleOrder = true,
            openTimeText = "7AM-11PM"
        ),
        ClinicItem(
            id = "bk_p18",
            name = "Sri Vishnu Medical",
            type = ClinicType.PHARMACY,
            village = "Bhadrachalam",
            distanceKm = 1.0,
            phone = "+919848586536",
            open24Hours = false,
            address = "UB Road, Bhadrachalam, Telangana",
            latitude = 17.6708,
            longitude = 80.8965,
            supportsTeleOrder = true,
            openTimeText = ""
        ),
        ClinicItem(
            id = "bk_p19",
            name = "Sri Rama Medical",
            type = ClinicType.PHARMACY,
            village = "Bhadrachalam",
            distanceKm = 1.2,
            phone = "+919912363439",
            open24Hours = false,
            address = "Old Market Road, Bhadrachalam, Telangana",
            latitude = 17.6680,
            longitude = 80.8948,
            supportsTeleOrder = true,
            openTimeText = ""
        ),
        ClinicItem(
            id = "bk_p20",
            name = "Sai Sagar Medical",
            type = ClinicType.PHARMACY,
            village = "Bhadrachalam",
            distanceKm = 1.4,
            phone = "+917073717999",
            open24Hours = false,
            address = "opposite Govt Hospital, Bhadrachalam, Telangana",
            latitude = 17.6712,
            longitude = 80.8930,
            supportsTeleOrder = true,
            openTimeText = ""
        )
    )

    val DEMO_CLINICS: List<ClinicItem> = BHADRADRI_HOSPITALS + BHADRADRI_PHARMACIES + listOf(
        // Nalgonda Hospitals & Medical Stores
        ClinicItem(
            id = "c1",
            name = "PHC Nalgonda Rural",
            type = ClinicType.PHC,
            village = "Nalgonda",
            distanceKm = 1.2,
            phone = "08682223401",
            open24Hours = true,
            address = "Main Road, Near Bus Stand, Nalgonda, Telangana",
            latitude = 17.0575,
            longitude = 79.2684
        ),
        ClinicItem(
            id = "c2",
            name = "Government General Hospital",
            type = ClinicType.GOVT,
            village = "Nalgonda",
            distanceKm = 2.8,
            phone = "08682223108",
            open24Hours = true,
            address = "Collectorate Road, Nalgonda, Telangana",
            latitude = 17.0497,
            longitude = 79.2690
        ),
        ClinicItem(
            id = "m1",
            name = "శ్రీ సాయి మెడికల్ స్టోర్ / Sri Sai Medical Store",
            type = ClinicType.PHARMACY,
            village = "Nalgonda",
            distanceKm = 0.8,
            phone = "9848011223",
            open24Hours = true,
            address = "Clock Tower Road, Nalgonda, Telangana",
            latitude = 17.0542,
            longitude = 79.2670,
            supportsTeleOrder = true
        ),
        ClinicItem(
            id = "m2",
            name = "జన ఔషధి మెడికల్స్ / Jan Aushadhi Medicals",
            type = ClinicType.PHARMACY,
            village = "Nalgonda",
            distanceKm = 1.5,
            phone = "9848022334",
            open24Hours = false,
            address = "Hospital Road, Nalgonda, Telangana",
            latitude = 17.0510,
            longitude = 79.2662,
            supportsTeleOrder = true
        ),
        // Miryalaguda
        ClinicItem(
            id = "c3",
            name = "PHC Miryalaguda",
            type = ClinicType.PHC,
            village = "Miryalaguda",
            distanceKm = 3.5,
            phone = "08689242111",
            open24Hours = false,
            address = "Panchayat Street, Miryalaguda, Telangana",
            latitude = 16.8726,
            longitude = 79.5660
        ),
        ClinicItem(
            id = "m3",
            name = "ఆరోగ్య మెడికల్ షాప్ / Arogya Medical Shop",
            type = ClinicType.PHARMACY,
            village = "Miryalaguda",
            distanceKm = 1.1,
            phone = "9848033445",
            open24Hours = true,
            address = "Bus Stand Circle, Miryalaguda, Telangana",
            latitude = 16.8740,
            longitude = 79.5625,
            supportsTeleOrder = true
        ),
        // Suryapet
        ClinicItem(
            id = "c4",
            name = "Sri Sai Care Clinic",
            type = ClinicType.PRIVATE,
            village = "Suryapet",
            distanceKm = 4.1,
            phone = "08684221456",
            open24Hours = false,
            address = "MG Road, Opposite Post Office, Suryapet",
            latitude = 17.1439,
            longitude = 79.6239
        ),
        ClinicItem(
            id = "c5",
            name = "Area Govt Hospital Suryapet",
            type = ClinicType.GOVT,
            village = "Suryapet",
            distanceKm = 4.9,
            phone = "08684221108",
            open24Hours = true,
            address = "Khammam Cross Road, Suryapet, Telangana",
            latitude = 17.1398,
            longitude = 79.6311
        ),
        ClinicItem(
            id = "m4",
            name = "లక్ష్మి మెడికల్ & జనరల్ / Lakshmi Medicals",
            type = ClinicType.PHARMACY,
            village = "Suryapet",
            distanceKm = 0.9,
            phone = "9848044556",
            open24Hours = true,
            address = "Main Road, Suryapet, Telangana",
            latitude = 17.1422,
            longitude = 79.6254,
            supportsTeleOrder = true
        ),
        // Tenali
        ClinicItem(
            id = "c6",
            name = "PHC Tenali East",
            type = ClinicType.PHC,
            village = "Tenali",
            distanceKm = 5.6,
            phone = "08644225678",
            open24Hours = true,
            address = "Canal Bank Road, Tenali, Andhra Pradesh",
            latitude = 16.2430,
            longitude = 80.6400
        ),
        // Guntur
        ClinicItem(
            id = "c7",
            name = "Government District Hospital Guntur",
            type = ClinicType.GOVT,
            village = "Guntur",
            distanceKm = 6.4,
            phone = "08632222108",
            open24Hours = true,
            address = "Station Road, Kothapet, Guntur, AP",
            latitude = 16.3067,
            longitude = 80.4365
        ),
        ClinicItem(
            id = "m5",
            name = "బాలాజీ 24x7 మెడికల్స్ / Balaji 24x7 Pharmacy",
            type = ClinicType.PHARMACY,
            village = "Guntur",
            distanceKm = 1.2,
            phone = "9848055667",
            open24Hours = true,
            address = "Brodipet 2nd Line, Guntur, Andhra Pradesh",
            latitude = 16.3016,
            longitude = 80.4321,
            supportsTeleOrder = true
        ),
        // Vijayawada
        ClinicItem(
            id = "c8",
            name = "Lakshmi Nursing Home",
            type = ClinicType.PRIVATE,
            village = "Vijayawada",
            distanceKm = 7.2,
            phone = "08662473300",
            open24Hours = true,
            address = "Suryaraopet, Vijayawada, Andhra Pradesh",
            latitude = 16.5122,
            longitude = 80.6322
        ),
        ClinicItem(
            id = "m6",
            name = "కనకదుర్గ ఫార్మసీ / Kanakadurga Pharmacy",
            type = ClinicType.PHARMACY,
            village = "Vijayawada",
            distanceKm = 1.0,
            phone = "9848066778",
            open24Hours = true,
            address = "MG Road, Labbipet, Vijayawada, AP",
            latitude = 16.5062,
            longitude = 80.6480,
            supportsTeleOrder = true
        ),
        // Hyderabad
        ClinicItem(
            id = "c11",
            name = "Osmania General Hospital",
            type = ClinicType.GOVT,
            village = "Hyderabad",
            distanceKm = 2.4,
            phone = "04024600146",
            open24Hours = true,
            address = "Afzal Gunj, Hyderabad, Telangana",
            latitude = 17.3753,
            longitude = 78.4744
        ),
        ClinicItem(
            id = "c12",
            name = "Gandhi Hospital",
            type = ClinicType.GOVT,
            village = "Hyderabad",
            distanceKm = 3.8,
            phone = "04027505566",
            open24Hours = true,
            address = "Musheerabad, Secunderabad, Hyderabad",
            latitude = 17.4245,
            longitude = 78.5032
        ),
        ClinicItem(
            id = "m7",
            name = "సహాయం ఫార్మసీ / Sahayam 24x7 Medicals",
            type = ClinicType.PHARMACY,
            village = "Hyderabad",
            distanceKm = 0.7,
            phone = "9848077889",
            open24Hours = true,
            address = "Ameerpet Main Road, Hyderabad, Telangana",
            latitude = 17.4375,
            longitude = 78.4483,
            supportsTeleOrder = true
        ),
        // Warangal
        ClinicItem(
            id = "c9",
            name = "PHC Warangal Town",
            type = ClinicType.PHC,
            village = "Warangal",
            distanceKm = 8.0,
            phone = "08702441234",
            open24Hours = false,
            address = "Fort Road, Warangal, Telangana",
            latitude = 17.9689,
            longitude = 79.5941
        ),
        ClinicItem(
            id = "m8",
            name = "కాకతీయ మెడికల్ స్టోర్ / Kakatiya Medical Store",
            type = ClinicType.PHARMACY,
            village = "Warangal",
            distanceKm = 1.4,
            phone = "9848088990",
            open24Hours = true,
            address = "Hanamkonda Chowrasta, Warangal, Telangana",
            latitude = 18.0080,
            longitude = 79.5584,
            supportsTeleOrder = true
        ),
        // Khammam
        ClinicItem(
            id = "c10",
            name = "Rama Devi Community Clinic",
            type = ClinicType.PRIVATE,
            village = "Khammam",
            distanceKm = 9.5,
            phone = "08742234567",
            open24Hours = false,
            address = "Wyra Road, Near Market, Khammam",
            latitude = 17.2473,
            longitude = 80.1514
        ),
        // Visakhapatnam
        ClinicItem(
            id = "c13",
            name = "King George Hospital (KGH)",
            type = ClinicType.GOVT,
            village = "Visakhapatnam",
            distanceKm = 2.0,
            phone = "08912564891",
            open24Hours = true,
            address = "Maharanipeta, Visakhapatnam, AP",
            latitude = 17.7042,
            longitude = 83.3075
        ),
        ClinicItem(
            id = "m9",
            name = "విశాఖ మెడికల్ స్టోర్ / Vizag Medical Store",
            type = ClinicType.PHARMACY,
            village = "Visakhapatnam",
            distanceKm = 1.0,
            phone = "9848099001",
            open24Hours = true,
            address = "MVP Colony, Visakhapatnam, AP",
            latitude = 17.7410,
            longitude = 83.3370,
            supportsTeleOrder = true
        ),
        // Tirupati
        ClinicItem(
            id = "c14",
            name = "SVRR Govt General Hospital",
            type = ClinicType.GOVT,
            village = "Tirupati",
            distanceKm = 2.5,
            phone = "08772287777",
            open24Hours = true,
            address = "Alipiri Road, Tirupati, Andhra Pradesh",
            latitude = 13.6288,
            longitude = 79.4192
        ),
        ClinicItem(
            id = "m10",
            name = "శ్రీ వేంకటేశ్వర మెడికల్స్ / Tirumala Medicals",
            type = ClinicType.PHARMACY,
            village = "Tirupati",
            distanceKm = 0.8,
            phone = "9848001122",
            open24Hours = true,
            address = "Prakasam Road, Tirupati, Andhra Pradesh",
            latitude = 13.6310,
            longitude = 79.4235,
            supportsTeleOrder = true
        )
    )
}
