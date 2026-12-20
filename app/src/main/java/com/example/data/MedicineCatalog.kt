package com.example.data

enum class MedicineCategory(
    val code: String,
    val labelTe: String,
    val labelEn: String
) {
    SUGAR("SUGAR", "షుగర్ మాత్రలు", "Sugar Tablets"),
    BP("BP", "బీపీ మాత్రలు", "BP Tablets"),
    INSULIN("INSULIN", "ఇన్సులిన్", "Insulin");

    companion object {
        fun fromCode(code: String): MedicineCategory =
            entries.firstOrNull { it.code == code } ?: SUGAR
    }
}

data class MedicineOption(
    val teluguName: String,
    val englishName: String,
    val brands: String = "",
    val isOther: Boolean = false
) {
    val displayKey: String get() = "$teluguName / $englishName"
    fun matches(query: String): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        return teluguName.lowercase().contains(q) ||
            englishName.lowercase().contains(q) ||
            brands.lowercase().contains(q)
    }
}

data class WhenOption(
    val labelTe: String,
    val labelEn: String,
    val defaultTime: String
) {
    val combined: String get() = "$labelTe / $labelEn"
}

object MedicineCatalog {

    val SUGAR_TABLETS: List<MedicineOption> = listOf(
        MedicineOption("మెట్‌ఫార్మిన్", "Metformin", "Glycomet, Glucophage"),
        MedicineOption("గ్లిమెపిరైడ్", "Glimepiride", "Amaryl, Glimy"),
        MedicineOption("గ్లిక్లాజైడ్", "Gliclazide", "Diamicron, Glizid"),
        MedicineOption("గ్లిపిజైడ్", "Glipizide", "Glynase"),
        MedicineOption("సిటాగ్లిప్టిన్", "Sitagliptin", "Januvia, Istavel"),
        MedicineOption("విల్డాగ్లిప్టిన్", "Vildagliptin", "Galvus, Jalra"),
        MedicineOption("టెనెలిగ్లిప్టిన్", "Teneligliptin", "Tenepure, Tenglyn"),
        MedicineOption("డాపాగ్లిఫ్లోజిన్", "Dapagliflozin", "Forxiga, Oxra"),
        MedicineOption("ఎంపాగ్లిఫ్లోజిన్", "Empagliflozin", "Jardiance, Gibtulio"),
        MedicineOption("కానాగ్లిఫ్లోజిన్", "Canagliflozin", "Invokana, Prominad"),
        MedicineOption("పియోగ్లిటాజోన్", "Pioglitazone", "Pioz"),
        MedicineOption("వోగ్లిబోస్", "Voglibose", "Volix"),
        MedicineOption("అకార్బోస్", "Acarbose", "Glucobay"),
        MedicineOption("రెపాగ్లినైడ్", "Repaglinide", "Eurepa"),
        MedicineOption("మెట్‌ఫార్మిన్ + గ్లిమెపిరైడ్", "Metformin + Glimepiride", "Glycomet GP, Glimy M"),
        MedicineOption("మెట్‌ఫార్మిన్ + సిటాగ్లిప్టిన్", "Metformin + Sitagliptin", "Janumet, Istamet"),
        MedicineOption("మెట్‌ఫార్మిన్ + డాపాగ్లిఫ్లోజిన్", "Metformin + Dapagliflozin", "Oxramet, Forxiga M"),
        MedicineOption("ఇతరం", "Other - type manually", "", isOther = true)
    )

    val BP_TABLETS: List<MedicineOption> = listOf(
        MedicineOption("అమ్లోడిపిన్", "Amlodipine", "Amlong, Stamlo"),
        MedicineOption("టెల్మిసార్టన్", "Telmisartan", "Telma, Telsartan"),
        MedicineOption("లొసార్టన్", "Losartan", "Losar, Repace"),
        MedicineOption("ఒల్మెసార్టన్", "Olmesartan", "Olmezest, Olmy"),
        MedicineOption("వల్సార్టన్", "Valsartan", "Valent"),
        MedicineOption("రామిప్రిల్", "Ramipril", "Cardace"),
        MedicineOption("ఎనాలాప్రిల్", "Enalapril", "Envas"),
        MedicineOption("లిసినోప్రిల్", "Lisinopril", "Listril"),
        MedicineOption("అటెనోలోల్", "Atenolol", "Aten"),
        MedicineOption("మెటోప్రోలోల్", "Metoprolol", "Metolar, Betaloc"),
        MedicineOption("బిసోప్రోలోల్", "Bisoprolol", "Concor"),
        MedicineOption("నెబివోలోల్", "Nebivolol", "Nebicard"),
        MedicineOption("హైడ్రోక్లోరోథియాజైడ్", "Hydrochlorothiazide", "Aquazide"),
        MedicineOption("క్లోర్‌థాలిడోన్", "Chlorthalidone", "Chlorthal"),
        MedicineOption("ఫ్యూరోసెమైడ్", "Furosemide", "Lasix"),
        MedicineOption("స్పైరోనోలాక్టోన్", "Spironolactone", "Aldactone"),
        MedicineOption("ప్రజోసిన్", "Prazosin", "Minipress"),
        MedicineOption("క్లోనిడిన్", "Clonidine", "Arkamin"),
        MedicineOption("టెల్మిసార్టన్ + అమ్లోడిపిన్", "Telmisartan + Amlodipine", "Telma AM, Telsartan AM"),
        MedicineOption("టెల్మిసార్టన్ + హైడ్రోక్లోరోథియాజైడ్", "Telmisartan + HCTZ", "Telma H"),
        MedicineOption("అమ్లోడిపిన్ + అటెనోలోల్", "Amlodipine + Atenolol", "Amlong A"),
        MedicineOption("ఇతరం", "Other - type manually", "", isOther = true)
    )

    val INSULINS: List<MedicineOption> = listOf(
        MedicineOption("ఇన్సులిన్ గ్లార్జిన్", "Insulin Glargine", "Lantus, Basalog, Toujeo"),
        MedicineOption("ఇన్సులిన్ డెటెమిర్", "Insulin Detemir", "Levemir"),
        MedicineOption("ఇన్సులిన్ డెగ్లూడెక్", "Insulin Degludec", "Tresiba"),
        MedicineOption("ఇన్సులిన్ ఆస్పార్ట్", "Insulin Aspart", "NovoRapid, Fiasp"),
        MedicineOption("ఇన్సులిన్ లిస్ప్రో", "Insulin Lispro", "Humalog"),
        MedicineOption("ఇన్సులిన్ గ్లూలిసిన్", "Insulin Glulisine", "Apidra"),
        MedicineOption("రెగ్యులర్ ఇన్సులిన్", "Regular Insulin", "Actrapid, Humulin R"),
        MedicineOption("NPH ఇన్సులిన్", "NPH Insulin", "Insulatard, Humulin N"),
        MedicineOption("ప్రీమిక్స్ 30/70", "Premix 30/70", "Mixtard 30, Huminsulin 30/70"),
        MedicineOption("ప్రీమిక్స్ ఆస్పార్ట్ 30", "Premix Aspart 30", "NovoMix 30"),
        MedicineOption("ప్రీమిక్స్ లిస్ప్రో 25/50", "Premix Lispro", "Humalog Mix"),
        MedicineOption("ఇతరం", "Other - type manually", "", isOther = true)
    )

    fun listFor(category: MedicineCategory): List<MedicineOption> = when (category) {
        MedicineCategory.SUGAR -> SUGAR_TABLETS
        MedicineCategory.BP -> BP_TABLETS
        MedicineCategory.INSULIN -> INSULINS
    }

    val TABLET_DOSES: List<String> = listOf(
        "250mg", "500mg", "850mg", "1000mg",
        "1mg", "2mg", "2.5mg", "5mg",
        "10mg", "20mg", "40mg", "50mg", "100mg"
    )

    val WHEN_OPTIONS: List<WhenOption> = listOf(
        WhenOption("ఉదయం తినకముందు", "Before Breakfast", "ఉదయం 7:30 AM"),
        WhenOption("ఉదయం తిన్న తర్వాత", "After Breakfast", "ఉదయం 9:00 AM"),
        WhenOption("మధ్యాహ్నం", "Afternoon", "మధ్యాహ్నం 1:30 PM"),
        WhenOption("రాత్రి తినకముందు", "Before Dinner", "రాత్రి 7:30 PM"),
        WhenOption("రాత్రి తిన్న తర్వాత", "After Dinner", "రాత్రి 9:00 PM"),
        WhenOption("పడుకునే ముందు", "Before Bed", "రాత్రి 10:00 PM")
    )
}
