package com.example.ui.partner

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.COLLECTION_DIAGNOSTIC_CENTERS
import com.example.firebase.COLLECTION_DOCTORS
import com.example.firebase.COLLECTION_MEDICAL_STORES
import com.example.firebase.PartnerDiagnosticCenter
import com.example.firebase.PartnerDoctor
import com.example.firebase.PartnerMedicalStore
import com.example.firebase.PartnerRepository
import com.example.firebase.PartnerStatus
import com.example.firebase.PartnerType
import com.example.firebase.formatPartnerAmount
import com.example.firebase.isCurrentUserVerifiedAdmin
import com.example.ui.sahayam.EmPalette
import com.example.utils.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

private enum class AdminSectionFilter {
    PENDING, APPROVED, INACTIVE
}

@Composable
fun PartnerAdminScreen(
    repository: PartnerRepository,
    lang: AppLanguage,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isAdmin = remember { isCurrentUserVerifiedAdmin() }

    var sectionFilter by remember { mutableStateOf(AdminSectionFilter.PENDING) }
    var activeTab by remember { mutableStateOf(PartnerType.DOCTOR) }

    var allDoctors by remember { mutableStateOf<List<PartnerDoctor>>(emptyList()) }
    var allStores by remember { mutableStateOf<List<PartnerMedicalStore>>(emptyList()) }
    var allLabs by remember { mutableStateOf<List<PartnerDiagnosticCenter>>(emptyList()) }
    var loadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isAdmin) {
        if (!isAdmin) return@LaunchedEffect
        launch {
            repository.observeAllDoctorsForAdmin()
                .catch { e -> if (e is CancellationException) throw e; loadError = e.message }
                .collect { allDoctors = it }
        }
        launch {
            repository.observeAllMedicalStoresForAdmin()
                .catch { e -> if (e is CancellationException) throw e; loadError = e.message }
                .collect { allStores = it }
        }
        launch {
            repository.observeAllDiagnosticCentersForAdmin()
                .catch { e -> if (e is CancellationException) throw e; loadError = e.message }
                .collect { allLabs = it }
        }
    }

    fun updateStatus(collection: String, id: String, newStatus: PartnerStatus) {
        scope.launch {
            val result = repository.setPartnerStatus(collection, id, newStatus)
            result.onSuccess {
                val msg = when (newStatus) {
                    PartnerStatus.APPROVED -> pt(lang, "Partner approved! Now visible to users.", "పార్ట్‌నర్ ఆమోదించబడ్డారు! ఇప్పుడు యూజర్లకు కనిపిస్తారు.", "पार्टनर स्वीकृत! अब उपयोगकर्ताओं को दिखेगा।", "கூட்டாளர் அனுமதிக்கப்பட்டார்!", "ಪಾಲುದಾರ ಅನುಮೋದಿಸಲಾಗಿದೆ!", "¡Socio aprobado!")
                    PartnerStatus.REJECTED -> pt(lang, "Partner rejected.", "పార్ట్‌నర్ తిరస్కరించబడ్డారు.", "पार्टनर अस्वीकृत।", "கூட்டாளர் நிராகரிக்கப்பட்டார்.", "ಪಾಲುದಾರ ತಿರಸ್ಕರಿಸಲಾಗಿದೆ.", "Socio rechazado.")
                    PartnerStatus.DISABLED -> pt(lang, "Partner disabled. Immediately hidden from users.", "పార్ట్‌నర్ డిసేబుల్ చేయబడ్డారు. యూజర్లకు వెంటనే కనిపించరు.", "पार्टनर निष्क्रिय। उपयोगकर्ताओं से तुरंत छिपा दिया गया।", "கூட்டாளர் முடக்கப்பட்டார்.", "ಪಾಲುದಾರ ನಿಷ್ಕ್ರಿಯಗೊಳಿಸಲಾಗಿದೆ.", "Socio desactivado.")
                    PartnerStatus.PENDING -> pt(lang, "Moved to Pending.", "పెండింగ్‌కు మార్చబడింది.", "लंबित में भेजा गया।", "நிலுவைக்கு மாற்றப்பட்டது.", "ಬಾಕಿಗೆ ಬದಲಾಯಿಸಲಾಗಿದೆ.", "Movido a pendiente.")
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }.onFailure { err ->
                Toast.makeText(context, err.message ?: pt(lang, "Action failed", "చర్య విఫలమైంది", "क्रिया विफल", "செயல் தோல்வி", "ಕ್ರಿಯೆ ವಿಫಲವಾಗಿದೆ", "Acción fallida"), Toast.LENGTH_LONG).show()
            }
        }
    }

    val filterPredicate: (PartnerStatus) -> Boolean = { st ->
        when (sectionFilter) {
            AdminSectionFilter.PENDING -> st == PartnerStatus.PENDING
            AdminSectionFilter.APPROVED -> st == PartnerStatus.APPROVED
            AdminSectionFilter.INACTIVE -> st == PartnerStatus.REJECTED || st == PartnerStatus.DISABLED
        }
    }

    val doctors = allDoctors.filter { filterPredicate(it.statusEnum) }
    val stores = allStores.filter { filterPredicate(it.statusEnum) }
    val labs = allLabs.filter { filterPredicate(it.statusEnum) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .navigationBarsPadding()
            .testTag("partner_admin_screen")
    ) {
        PartnerTopHeader(
            title = pt(lang, "Admin Panel • Partners", "అడ్మిన్ ప్యానెల్ • పార్ట్‌నర్లు", "एडमिन पैनल • पार्टनर", "நிர்வாகப் பலகம் • கூட்டாளர்கள்", "ಆಡ್ಮಿನ್ ಪ್ಯಾನೆಲ್ • ಪಾಲುದಾರರು", "Panel Admin • Socios"),
            subtitle = pt(lang, "Approve, reject, or disable doctors, stores & labs", "డాక్టర్లు, స్టోర్లు & ల్యాబ్‌లను ఆమోదించండి లేదా డిసేబుల్ చేయండి", "डॉक्टर, स्टोर और लैब स्वीकृत या निष्क्रिय करें", "மருத்துவர், மருந்தகம் & ஆய்வகத்தை நிர்வகிக்கவும்", "ವೈದ್ಯರು, ಸ್ಟೋರ್ & ಲ್ಯಾಬ್ ನಿರ್ವಹಿಸಿ", "Aprueba, rechaza o desactiva socios"),
            lang = lang,
            onBack = onBack,
            backTag = "admin_back_button"
        )

        if (!isAdmin) {
            Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmPalette.White,
                    border = BorderStroke(1.5.dp, EmPalette.Orange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = pt(lang, "Admin access is restricted to the verified VelaCare admin account.", "అడ్మిన్ అనుమతి కేవలం ధృవీకరించబడిన VelaCare అడ్మిన్ ఖాతాకు మాత్రమే.", "एडमिन पहुंच केवल सत्यापित VelaCare एडमिन खाते तक सीमित है।", "நிர்வாக அணுகல் சரிபார்க்கப்பட்ட கணக்கிற்கு மட்டுமே.", "ಆಡ್ಮಿನ್ ಪ್ರವೇಶ ಪರಿಶೀಲಿಸಿದ ಖಾತೆಗೆ ಮಾತ್ರ ಸೀಮಿತವಾಗಿದೆ.", "El acceso está restringido a la cuenta administrativa verificada."),
                        style = partnerTextStyle(lang, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep, lineHeight = 22.sp),
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
            return@Column
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val pendingTotal = allDoctors.count { it.statusEnum == PartnerStatus.PENDING } +
                    allStores.count { it.statusEnum == PartnerStatus.PENDING } +
                    allLabs.count { it.statusEnum == PartnerStatus.PENDING }
                val approvedTotal = allDoctors.count { it.statusEnum == PartnerStatus.APPROVED } +
                    allStores.count { it.statusEnum == PartnerStatus.APPROVED } +
                    allLabs.count { it.statusEnum == PartnerStatus.APPROVED }
                val inactiveTotal = allDoctors.count { it.statusEnum == PartnerStatus.REJECTED || it.statusEnum == PartnerStatus.DISABLED } +
                    allStores.count { it.statusEnum == PartnerStatus.REJECTED || it.statusEnum == PartnerStatus.DISABLED } +
                    allLabs.count { it.statusEnum == PartnerStatus.REJECTED || it.statusEnum == PartnerStatus.DISABLED }

                listOf(
                    Triple(AdminSectionFilter.PENDING, "${pt(lang, "Pending", "పెండింగ్", "लंबित", "நிலுவை", "ಬಾಕಿ", "Pendiente")} ($pendingTotal)", "admin_section_pending"),
                    Triple(AdminSectionFilter.APPROVED, "${pt(lang, "Approved", "ఆమోదం", "स्वीकृत", "அனுமதி", "ಅನುಮೋದನೆ", "Aprobado")} ($approvedTotal)", "admin_section_approved"),
                    Triple(AdminSectionFilter.INACTIVE, "${pt(lang, "Disabled", "డిసేబుల్", "निष्क्रिय", "முடக்கம்", "ನಿಷ್ಕ್ರಿಯ", "Inactivo")} ($inactiveTotal)", "admin_section_inactive")
                ).forEach { (filter, label, tag) ->
                    val selected = sectionFilter == filter
                    Surface(
                        onClick = { sectionFilter = filter },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) EmPalette.Orange else EmPalette.White,
                        border = BorderStroke(1.dp, if (selected) EmPalette.Orange else EmPalette.Border),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag(tag)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = label,
                                style = partnerTextStyle(lang, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (selected) EmPalette.White else EmPalette.Deep, lineHeight = 15.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Text(
                text = when (sectionFilter) {
                    AdminSectionFilter.PENDING -> pt(lang, "Pending Partners", "పెండింగ్ పార్ట్‌నర్లు", "लंबित पार्टनर", "நிலுவைக் கூட்டாளர்கள்", "ಬಾಕಿ ಪಾಲುದಾರರು", "Socios pendientes")
                    AdminSectionFilter.APPROVED -> pt(lang, "Approved Partners", "ఆమోదించిన పార్ట్‌నర్లు", "स्वीकृत पार्टनर", "அனுமதிக்கப்பட்ட கூட்டாளர்கள்", "ಅನುಮೋದಿತ ಪಾಲುದಾರರು", "Socios aprobados")
                    AdminSectionFilter.INACTIVE -> pt(lang, "Rejected / Disabled Partners", "తిరస్కరించిన / డిసేబుల్ చేసిన పార్ట్‌నర్లు", "अस्वीकृत / निष्क्रिय पार्टनर", "நிராகரிக்கப்பட்ட / முடக்கப்பட்டவர்கள்", "ತಿರಸ್ಕರಿಸಿದ / ನಿಷ್ಕ್ರಿಯ ಪಾಲುದಾರರು", "Socios rechazados o inactivos")
                },
                style = partnerTextStyle(lang, fontSize = 16.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    Triple(PartnerType.DOCTOR, "${pt(lang, "Doctors", "డాక్టర్లు", "डॉक्टर", "மருத்துவர்", "ವೈದ್ಯರು", "Médicos")} (${doctors.size})", "admin_tab_doctors"),
                    Triple(PartnerType.MEDICAL_STORE, "${pt(lang, "Stores", "స్టోర్లు", "स्टोर", "மருந்தகம்", "ಸ್ಟೋರ್", "Farmacias")} (${stores.size})", "admin_tab_stores"),
                    Triple(PartnerType.DIAGNOSTIC_CENTER, "${pt(lang, "Labs", "ల్యాబ్స్", "लैब", "ஆய்வகம்", "ಲ್ಯಾಬ್", "Labs")} (${labs.size})", "admin_tab_labs")
                ).forEach { (type, label, tag) ->
                    val selected = activeTab == type
                    Surface(
                        onClick = { activeTab = type },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) EmPalette.Deep else EmPalette.White,
                        border = BorderStroke(1.dp, if (selected) EmPalette.Deep else EmPalette.Border),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag(tag)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = label,
                                style = partnerTextStyle(lang, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selected) EmPalette.White else EmPalette.Deep, lineHeight = 16.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (!loadError.isNullOrBlank()) {
            Text(
                text = loadError.orEmpty(),
                style = partnerTextStyle(lang, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.Orange),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (activeTab) {
                PartnerType.DOCTOR -> {
                    if (doctors.isEmpty()) {
                        item { AdminEmptyCard(pt(lang, "No doctors in this tab.", "ఈ విభాగంలో డాక్టర్లు లేరు.", "इस टैब में कोई डॉक्टर नहीं।", "இந்தப் பிரிவில் மருத்துவர்கள் இல்லை.", "ಈ ವಿಭಾಗದಲ್ಲಿ ವೈದ್ಯರಿಲ್ಲ.", "No hay médicos en esta pestaña."), lang) }
                    } else {
                        items(doctors, key = { it.id }) { doc ->
                            AdminPartnerCard(
                                title = doc.ownerName,
                                subtitle = "${doc.speciality} • ${doc.qualification}",
                                status = doc.statusEnum,
                                details = listOf(
                                    "${pt(lang, "Reg No", "రిజిస్ట్రేషన్ నంబర్", "पंजीकरण सं.", "பதிவு எண்", "ನೋಂದಣಿ ಸಂ.", "Registro")}: ${doc.registrationNumber}",
                                    "${pt(lang, "Clinic Fee", "క్లినిక్ ఫీజు", "क्लिनिक शुल्क", "நேரடி கட்டணம்", "ಕ್ಲಿನಿಕ್ ಶುಲ್ಕ", "Clínica")}: ${formatPartnerAmount(doc.country, doc.clinicFee)} | ${pt(lang, "Video Fee", "వీడియో ఫీజు", "वीडियो शुल्क", "வீடியோ கட்டணம்", "ವೀಡಿಯೊ ಶುಲ್ಕ", "Video")}: ${formatPartnerAmount(doc.country, doc.videoFee)}",
                                    "${pt(lang, "Days", "రోజులు", "दिन", "நாட்கள்", "ದಿನಗಳು", "Días")}: ${doc.availableDays} • ${doc.timeSlots}",
                                    "${doc.openingTime} - ${doc.closingTime} • ${pt(lang, "Home Visit", "హోమ్ విజిట్", "होम विज़िट", "வீட்டு வருகை", "ಮನೆ ಭೇಟಿ", "Domicilio")}: ${partnerYesNo(lang, doc.homeService)}",
                                    "${doc.mobile} • ${doc.email}",
                                    "${doc.country} • ${doc.city}, ${doc.address}"
                                ),
                                lang = lang,
                                onApprove = { updateStatus(COLLECTION_DOCTORS, doc.id, PartnerStatus.APPROVED) },
                                onReject = { updateStatus(COLLECTION_DOCTORS, doc.id, PartnerStatus.REJECTED) },
                                onDisable = { updateStatus(COLLECTION_DOCTORS, doc.id, PartnerStatus.DISABLED) }
                            )
                        }
                    }
                }

                PartnerType.MEDICAL_STORE -> {
                    if (stores.isEmpty()) {
                        item { AdminEmptyCard(pt(lang, "No medical stores in this tab.", "ఈ విభాగంలో మెడికల్ స్టోర్లు లేవు.", "इस टैब में कोई मेडिकल स्टोर नहीं।", "இந்தப் பிரிவில் மருந்தகங்கள் இல்லை.", "ಈ ವಿಭಾಗದಲ್ಲಿ ಸ್ಟೋರ್‌ಗಳಿಲ್ಲ.", "No hay farmacias en esta pestaña."), lang) }
                    } else {
                        items(stores, key = { it.id }) { store ->
                            AdminPartnerCard(
                                title = store.storeName,
                                subtitle = "${pt(lang, "Owner", "యజమాని", "मालिक", "உரிமையாளர்", "ಮಾಲೀಕರು", "Responsable")}: ${store.ownerName}",
                                status = store.statusEnum,
                                details = listOf(
                                    "${pt(lang, "Drug License", "డ్రగ్ లైసెన్స్", "ड्रग लाइसेंस", "உரிம எண்", "ಡ್ರಗ್ ಲೈಸೆನ್ಸ್", "Licencia")}: ${store.drugLicenseNumber}",
                                    "${pt(lang, "Delivery", "డెలివరీ", "डिलीवरी", "டெலிவரி", "ಡೆಲಿವರಿ", "Envío")}: ${formatPartnerAmount(store.country, store.deliveryCharge)} | ${pt(lang, "Min Order", "కనీస ఆర్డర్", "न्यूनतम ऑर्डर", "குறைந்தபட்சம்", "ಕನಿಷ್ಠ ಆರ್ಡರ್", "Mín.")}: ${formatPartnerAmount(store.country, store.minOrderAmount)}",
                                    "${pt(lang, "Home Delivery", "హోమ్ డెలివరీ", "होम डिलीवरी", "வீட்டு டெலிவரி", "ಮನೆ ಡೆಲಿವರಿ", "Domicilio")}: ${partnerYesNo(lang, store.homeService)} • Rx: ${partnerYesNo(lang, store.acceptsPrescription)}",
                                    "${store.openingTime} - ${store.closingTime}",
                                    "${store.mobile} • ${store.email}",
                                    "${store.country} • ${store.city}, ${store.address}"
                                ),
                                lang = lang,
                                onApprove = { updateStatus(COLLECTION_MEDICAL_STORES, store.id, PartnerStatus.APPROVED) },
                                onReject = { updateStatus(COLLECTION_MEDICAL_STORES, store.id, PartnerStatus.REJECTED) },
                                onDisable = { updateStatus(COLLECTION_MEDICAL_STORES, store.id, PartnerStatus.DISABLED) }
                            )
                        }
                    }
                }

                PartnerType.DIAGNOSTIC_CENTER -> {
                    if (labs.isEmpty()) {
                        item { AdminEmptyCard(pt(lang, "No diagnostic centers in this tab.", "ఈ విభాగంలో డయాగ్నస్టిక్ సెంటర్లు లేవు.", "इस टैब में कोई लैब नहीं।", "இந்தப் பிரிவில் ஆய்வகங்கள் இல்லை.", "ಈ ವಿಭಾಗದಲ್ಲಿ ಲ್ಯಾಬ್‌ಗಳಿಲ್ಲ.", "No hay laboratorios en esta pestaña."), lang) }
                    } else {
                        items(labs, key = { it.id }) { lab ->
                            val testsText = lab.tests.joinToString(", ") { "${it.name}: ${formatPartnerAmount(lab.country, it.price)}" }
                            AdminPartnerCard(
                                title = lab.centerName,
                                subtitle = "${pt(lang, "Owner", "యజమాని", "मालिक", "உரிமையாளர்", "ಮಾಲೀಕರು", "Responsable")}: ${lab.ownerName}",
                                status = lab.statusEnum,
                                details = listOf(
                                    "${pt(lang, "Lab Reg No", "ల్యాబ్ రిజిస్ట్రేషన్ నంబర్", "लैब पंजीकरण सं.", "ஆய்வக எண்", "ಲ್ಯಾಬ್ ನೋಂದಣಿ ಸಂ.", "Registro")}: ${lab.labRegistrationNumber}",
                                    "${pt(lang, "Home Collection", "హోమ్ కలెక్షన్", "होम संग्रह", "வீட்டு சேகரிப்பு", "ಮನೆ ಸಂಗ್ರಹ", "Domicilio")}: ${partnerYesNo(lang, lab.homeService)} • ${formatPartnerAmount(lab.country, lab.collectionCharge)}",
                                    "${pt(lang, "Tests", "పరీక్షలు", "जांच", "சோதனைகள்", "ಪರೀಕ್ಷೆಗಳು", "Pruebas")} (${lab.tests.size}): $testsText",
                                    "${lab.openingTime} - ${lab.closingTime}",
                                    "${lab.mobile} • ${lab.email}",
                                    "${lab.country} • ${lab.city}, ${lab.address}"
                                ),
                                lang = lang,
                                onApprove = { updateStatus(COLLECTION_DIAGNOSTIC_CENTERS, lab.id, PartnerStatus.APPROVED) },
                                onReject = { updateStatus(COLLECTION_DIAGNOSTIC_CENTERS, lab.id, PartnerStatus.REJECTED) },
                                onDisable = { updateStatus(COLLECTION_DIAGNOSTIC_CENTERS, lab.id, PartnerStatus.DISABLED) }
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun AdminEmptyCard(message: String, lang: AppLanguage) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                text = message,
                style = partnerTextStyle(lang, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = EmPalette.Muted)
            )
        }
    }
}

@Composable
private fun AdminPartnerCard(
    title: String,
    subtitle: String,
    status: PartnerStatus,
    details: List<String>,
    lang: AppLanguage,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onDisable: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = partnerTextStyle(lang, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep, lineHeight = 22.sp))
                    Text(subtitle, style = partnerTextStyle(lang, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = EmPalette.Muted, lineHeight = 18.sp))
                }
                PartnerStatusBadge(status = status, lang = lang)
            }

            HorizontalDivider(color = EmPalette.Border)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                details.forEach { line ->
                    Text(line, style = partnerTextStyle(lang, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = EmPalette.Ink, lineHeight = 18.sp))
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when (status) {
                    PartnerStatus.PENDING -> {
                        Button(
                            onClick = onApprove,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep, contentColor = EmPalette.White),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_approve_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(pt(lang, "Approve", "ఆమోదించు", "स्वीकृत करें", "அனுமதி", "ಅನುಮೋದಿಸಿ", "Aprobar"), style = partnerTextStyle(lang, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.White))
                        }
                        OutlinedButton(
                            onClick = onReject,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, EmPalette.Orange),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_reject_button")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = EmPalette.Orange, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(pt(lang, "Reject", "తిరస్కరించు", "अस्वीकार करें", "நிராகரி", "ತಿರಸ್ಕರಿಸಿ", "Rechazar"), style = partnerTextStyle(lang, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.Orange))
                        }
                    }

                    PartnerStatus.APPROVED -> {
                        Button(
                            onClick = onDisable,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange, contentColor = EmPalette.White),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("admin_disable_button")
                        ) {
                            Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(pt(lang, "Disable Partner", "పార్ట్‌నర్‌ను డిసేబుల్ చేయండి", "पार्टनर निष्क्रिय करें", "கூட்டாளரை முடக்கு", "ಪಾಲುದಾರರನ್ನು ನಿಷ್ಕ್ರಿಯಗೊಳಿಸಿ", "Desactivar socio"), style = partnerTextStyle(lang, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = EmPalette.White))
                        }
                    }

                    PartnerStatus.REJECTED, PartnerStatus.DISABLED -> {
                        Button(
                            onClick = onApprove,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep, contentColor = EmPalette.White),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("admin_reapprove_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(pt(lang, "Approve Again", "మళ్లీ ఆమోదించండి", "फिर से स्वीकृत करें", "மீண்டும் அனுமதி", "ಮತ್ತೆ ಅನುಮೋದಿಸಿ", "Aprobar de nuevo"), style = partnerTextStyle(lang, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = EmPalette.White))
                        }
                    }
                }
            }
        }
    }
}
