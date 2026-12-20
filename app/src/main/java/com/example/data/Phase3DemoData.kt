package com.example.data

enum class AlertLevel(val labelTe: String, val labelEn: String) {
    RED("ప్రమాదం", "Danger"),
    YELLOW("జాగ్రత్త", "Watch"),
    GREEN("సాధారణం", "Stable")
}

data class DemoAshaPatient(
    val id: String,
    val nameTe: String,
    val nameEn: String,
    val age: Int,
    val villageTe: String,
    val villageEn: String,
    val familyCode: String,
    val phone: String,
    val lastSugar: Int,
    val lastBpSystolic: Int,
    val lastBpDiastolic: Int,
    val lastWeightKg: Double,
    val medicineTakenToday: Boolean,
    val daysSinceLastLog: Int,
    val alertLevel: AlertLevel,
    val medicines: List<String>,
    val testsDue: List<String>,
    val history30DaySugar: List<Int>,
    val history30DayBp: List<String>,
    val history30DayWeight: List<Double>
)

data class DemoDoctor(
    val id: String,
    val nameTe: String,
    val nameEn: String,
    val specialityTe: String,
    val specialityEn: String,
    val languages: String,
    val feeLabel: String,
    val nextAvailable: String,
    val phone: String
)

data class DemoPharmacy(
    val id: String,
    val nameTe: String,
    val nameEn: String,
    val distanceLabel: String,
    val phone: String,
    val openHours: String
)

object Phase3DemoData {
    val ashaPatients: List<DemoAshaPatient> = listOf(
        DemoAshaPatient(
            id = "p1", nameTe = "లక్ష్మీ నరసమ్మ", nameEn = "Lakshmi Narasamma", age = 68,
            villageTe = "రామాపురం", villageEn = "Ramapuram", familyCode = "104821", phone = "9848011221",
            lastSugar = 318, lastBpSystolic = 186, lastBpDiastolic = 114, lastWeightKg = 64.2,
            medicineTakenToday = false, daysSinceLastLog = 4, alertLevel = AlertLevel.RED,
            medicines = listOf("Metformin 500mg (AM/PM)", "Amlodipine 5mg (AM)"),
            testsDue = listOf("HbA1c (Due Now)", "Kidney Test (Overdue 12 days)"),
            history30DaySugar = listOf(220, 248, 275, 290, 318),
            history30DayBp = listOf("150/92", "162/98", "174/106", "180/110", "186/114"),
            history30DayWeight = listOf(63.4, 63.7, 64.0, 64.1, 64.2)
        ),
        DemoAshaPatient(
            id = "p2", nameTe = "వెంకట రావు", nameEn = "Venkata Rao", age = 72,
            villageTe = "కృష్ణాపురం", villageEn = "Krishnapuram", familyCode = "205319", phone = "9848022332",
            lastSugar = 142, lastBpSystolic = 132, lastBpDiastolic = 84, lastWeightKg = 71.0,
            medicineTakenToday = true, daysSinceLastLog = 0, alertLevel = AlertLevel.GREEN,
            medicines = listOf("Glimepiride 1mg (AM)", "Telmisartan 40mg (AM)"),
            testsDue = listOf("Cholesterol (Due in 25 days)"),
            history30DaySugar = listOf(158, 152, 146, 145, 142),
            history30DayBp = listOf("138/88", "136/86", "134/84", "132/84", "132/84"),
            history30DayWeight = listOf(72.0, 71.6, 71.3, 71.1, 71.0)
        ),
        DemoAshaPatient(
            id = "p3", nameTe = "సీతాదేవి", nameEn = "Seethadevi", age = 64,
            villageTe = "మంగళగిరి", villageEn = "Mangalagiri", familyCode = "312940", phone = "9848033443",
            lastSugar = 248, lastBpSystolic = 158, lastBpDiastolic = 96, lastWeightKg = 68.5,
            medicineTakenToday = true, daysSinceLastLog = 1, alertLevel = AlertLevel.YELLOW,
            medicines = listOf("Sitagliptin 50mg (PM)", "Losartan 50mg (AM)"),
            testsDue = listOf("HbA1c (Due in 4 days)"),
            history30DaySugar = listOf(215, 224, 232, 240, 248),
            history30DayBp = listOf("144/88", "148/90", "152/92", "155/94", "158/96"),
            history30DayWeight = listOf(67.8, 68.0, 68.2, 68.3, 68.5)
        ),
        DemoAshaPatient(
            id = "p4", nameTe = "సుబ్బారావు", nameEn = "Subba Rao", age = 75,
            villageTe = "పెదకాకాని", villageEn = "Pedakakani", familyCode = "448215", phone = "9848044554",
            lastSugar = 66, lastBpSystolic = 128, lastBpDiastolic = 78, lastWeightKg = 58.2,
            medicineTakenToday = true, daysSinceLastLog = 0, alertLevel = AlertLevel.RED,
            medicines = listOf("Insulin Mixtard 12 Units (AM/PM)", "Aspirin 75mg"),
            testsDue = listOf("HbA1c (Overdue 6 days)"),
            history30DaySugar = listOf(124, 108, 92, 74, 66),
            history30DayBp = listOf("132/82", "130/80", "128/78", "126/78", "128/78"),
            history30DayWeight = listOf(59.5, 59.0, 58.7, 58.4, 58.2)
        ),
        DemoAshaPatient(
            id = "p5", nameTe = "పద్మావతి", nameEn = "Padmavathi", age = 61,
            villageTe = "రామాపురం", villageEn = "Ramapuram", familyCode = "557802", phone = "9848055665",
            lastSugar = 136, lastBpSystolic = 124, lastBpDiastolic = 80, lastWeightKg = 60.8,
            medicineTakenToday = true, daysSinceLastLog = 1, alertLevel = AlertLevel.GREEN,
            medicines = listOf("Metformin 500mg (AM)"),
            testsDue = listOf("All tests up to date"),
            history30DaySugar = listOf(148, 144, 140, 138, 136),
            history30DayBp = listOf("128/82", "126/80", "126/80", "124/80", "124/80"),
            history30DayWeight = listOf(61.2, 61.1, 61.0, 60.9, 60.8)
        ),
        DemoAshaPatient(
            id = "p6", nameTe = "నారాయణమూర్తి", nameEn = "Narayana Murthy", age = 70,
            villageTe = "తాడేపల్లి", villageEn = "Tadepalli", familyCode = "663144", phone = "9848066776",
            lastSugar = 235, lastBpSystolic = 152, lastBpDiastolic = 94, lastWeightKg = 76.4,
            medicineTakenToday = false, daysSinceLastLog = 5, alertLevel = AlertLevel.YELLOW,
            medicines = listOf("Dapagliflozin 10mg (AM)", "Ramipril 5mg (PM)"),
            testsDue = listOf("Kidney Test (Due in 2 days)", "Cholesterol (Due Soon)"),
            history30DaySugar = listOf(202, 210, 222, 228, 235),
            history30DayBp = listOf("140/88", "144/90", "148/92", "150/94", "152/94"),
            history30DayWeight = listOf(75.8, 76.0, 76.1, 76.2, 76.4)
        ),
        DemoAshaPatient(
            id = "p7", nameTe = "కనకదుర్గ", nameEn = "Kanaka Durga", age = 66,
            villageTe = "విజయవాడ రూరల్", villageEn = "Vijayawada Rural", familyCode = "774908", phone = "9848077887",
            lastSugar = 165, lastBpSystolic = 138, lastBpDiastolic = 86, lastWeightKg = 62.0,
            medicineTakenToday = true, daysSinceLastLog = 3, alertLevel = AlertLevel.YELLOW,
            medicines = listOf("Vildagliptin 50mg (AM)", "Amlodipine 2.5mg (PM)"),
            testsDue = listOf("HbA1c (Due in 15 days)"),
            history30DaySugar = listOf(155, 158, 160, 162, 165),
            history30DayBp = listOf("134/82", "134/84", "136/84", "138/86", "138/86"),
            history30DayWeight = listOf(62.2, 62.1, 62.1, 62.0, 62.0)
        ),
        DemoAshaPatient(
            id = "p8", nameTe = "రామకృష్ణ", nameEn = "Ramakrishna", age = 69,
            villageTe = "మంగళగిరి", villageEn = "Mangalagiri", familyCode = "889201", phone = "9848088998",
            lastSugar = 118, lastBpSystolic = 122, lastBpDiastolic = 76, lastWeightKg = 67.3,
            medicineTakenToday = true, daysSinceLastLog = 0, alertLevel = AlertLevel.GREEN,
            medicines = listOf("Metformin 500mg (AM)"),
            testsDue = listOf("All tests up to date"),
            history30DaySugar = listOf(128, 125, 122, 120, 118),
            history30DayBp = listOf("126/80", "124/78", "122/78", "122/76", "122/76"),
            history30DayWeight = listOf(67.8, 67.7, 67.5, 67.4, 67.3)
        ),
        DemoAshaPatient(
            id = "p9", nameTe = "సత్యవతి", nameEn = "Satyavathi", age = 74,
            villageTe = "పెదకాకాని", villageEn = "Pedakakani", familyCode = "901234", phone = "9848099009",
            lastSugar = 332, lastBpSystolic = 176, lastBpDiastolic = 104, lastWeightKg = 69.9,
            medicineTakenToday = false, daysSinceLastLog = 6, alertLevel = AlertLevel.RED,
            medicines = listOf("Metformin + Glimepiride (AM/PM)", "Olmesartan 20mg (AM)"),
            testsDue = listOf("HbA1c (Overdue 18 days)", "Kidney Test (Overdue 8 days)"),
            history30DaySugar = listOf(260, 282, 300, 315, 332),
            history30DayBp = listOf("156/94", "162/98", "168/100", "172/102", "176/104"),
            history30DayWeight = listOf(69.0, 69.2, 69.5, 69.7, 69.9)
        ),
        DemoAshaPatient(
            id = "p10", nameTe = "శ్రీనివాస రావు", nameEn = "Srinivasa Rao", age = 63,
            villageTe = "కృష్ణాపురం", villageEn = "Krishnapuram", familyCode = "915678", phone = "9848012340",
            lastSugar = 132, lastBpSystolic = 130, lastBpDiastolic = 82, lastWeightKg = 73.1,
            medicineTakenToday = true, daysSinceLastLog = 1, alertLevel = AlertLevel.GREEN,
            medicines = listOf("Teneligliptin 20mg (AM)", "Bisoprolol 5mg (AM)"),
            testsDue = listOf("Cholesterol (Due in 40 days)"),
            history30DaySugar = listOf(140, 138, 135, 134, 132),
            history30DayBp = listOf("132/84", "130/82", "130/82", "130/82", "130/82"),
            history30DayWeight = listOf(73.5, 73.4, 73.3, 73.2, 73.1)
        )
    )

    val demoDoctors: List<DemoDoctor> = listOf(
        DemoDoctor(
            id = "d1", nameTe = "డా. రాజేశ్వరి దేవి", nameEn = "Dr. Rajeswari Devi",
            specialityTe = "షుగర్ & జనరల్ ఫిజీషియన్", specialityEn = "Diabetes & General Physician",
            languages = "తెలుగు, English", feeLabel = "₹300 / $15", nextAvailable = "Today, 05:00 PM", phone = "9848100001"
        ),
        DemoDoctor(
            id = "d2", nameTe = "డా. శ్రీధర్ రెడ్డి", nameEn = "Dr. Sridhar Reddy",
            specialityTe = "బీపీ & గుండె నిపుణుడు", specialityEn = "BP & Heart Specialist",
            languages = "తెలుగు, हिन्दी, English", feeLabel = "₹400 / $20", nextAvailable = "Today, 06:30 PM", phone = "9848100002"
        ),
        DemoDoctor(
            id = "d3", nameTe = "డా. అనిత కుమార్", nameEn = "Dr. Anita Kumar",
            specialityTe = "డయాబెటిస్ కేర్", specialityEn = "Diabetes & Senior Care",
            languages = "English, తెలుగు, Español", feeLabel = "₹350 / $18", nextAvailable = "Tomorrow, 10:00 AM", phone = "9848100003"
        ),
        DemoDoctor(
            id = "d4", nameTe = "డా. మోహన్ బాబు", nameEn = "Dr. Mohan Babu",
            specialityTe = "ఫ్యామిలీ డాక్టర్", specialityEn = "Family Medicine (BP/Sugar)",
            languages = "తెలుగు, தமிழ், ಕನ್ನಡ", feeLabel = "₹250 / $12", nextAvailable = "Tomorrow, 11:30 AM", phone = "9848100004"
        )
    )

    val demoPharmacies: List<DemoPharmacy> = listOf(
        DemoPharmacy(
            id = "ph1", nameTe = "శ్రీ లక్ష్మీ మెడికల్స్", nameEn = "Sri Lakshmi Medicals",
            distanceLabel = "0.4 km • Near Main Road", phone = "9848200011", openHours = "8:00 AM – 10:00 PM"
        ),
        DemoPharmacy(
            id = "ph2", nameTe = "జన ఔషధి కేంద్రం", nameEn = "Jan Aushadhi Kendra (Generic)",
            distanceLabel = "0.9 km • PHC Junction", phone = "9848200022", openHours = "9:00 AM – 9:00 PM"
        ),
        DemoPharmacy(
            id = "ph3", nameTe = "ఆరోగ్య ఫార్మసీ", nameEn = "Arogya 24x7 Pharmacy",
            distanceLabel = "1.4 km • Hospital Road", phone = "9848200033", openHours = "Open 24 Hours"
        )
    )
}
