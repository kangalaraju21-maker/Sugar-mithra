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
import com.example.firebase.PartnerColors
import com.example.firebase.PartnerDiagnosticCenter
import com.example.firebase.PartnerDoctor
import com.example.firebase.PartnerMedicalStore
import com.example.firebase.PartnerRepository
import com.example.firebase.PartnerStatus
import com.example.firebase.PartnerType
import com.example.firebase.formatPartnerAmount
import com.example.firebase.isCurrentUserVerifiedAdmin
import com.example.ui.theme.JakartaFont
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
                .catch { e ->
                    if (e is CancellationException) throw e
                    loadError = e.message
                }
                .collect { allDoctors = it }
        }
        launch {
            repository.observeAllMedicalStoresForAdmin()
                .catch { e ->
                    if (e is CancellationException) throw e
                    loadError = e.message
                }
                .collect { allStores = it }
        }
        launch {
            repository.observeAllDiagnosticCentersForAdmin()
                .catch { e ->
                    if (e is CancellationException) throw e
                    loadError = e.message
                }
                .collect { allLabs = it }
        }
    }

    fun updateStatus(collection: String, id: String, newStatus: PartnerStatus) {
        scope.launch {
            val result = repository.setPartnerStatus(collection, id, newStatus)
            result.onSuccess {
                val msg = when (newStatus) {
                    PartnerStatus.APPROVED -> pt(lang, "Partner approved! Now visible to users.", "పార్ట్‌నర్ ఆమోదించబడ్డారు! ఇప్పుడు యూజర్లకు కనిపిస్తారు.")
                    PartnerStatus.REJECTED -> pt(lang, "Partner rejected.", "పార్ట్‌నర్ తిరస్కరించబడ్డారు.")
                    PartnerStatus.DISABLED -> pt(lang, "Partner disabled. Immediately hidden from users.", "పార్ట్‌నర్ డిసేబుల్ చేయబడ్డారు. యూజర్లకు వెంటనే కనిపించరు.")
                    PartnerStatus.PENDING -> pt(lang, "Moved to Pending.", "పెండింగ్‌కు మార్చబడింది.")
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }.onFailure { err ->
                Toast.makeText(
                    context,
                    err.message ?: pt(lang, "Action failed", "చర్య విఫలమైంది"),
                    Toast.LENGTH_LONG
                ).show()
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
            .background(PartnerColors.Cream)
            .navigationBarsPadding()
            .testTag("partner_admin_screen")
    ) {
        PartnerTopHeader(
            title = pt(lang, "Admin Panel • Partners", "అడ్మిన్ ప్యానెల్ • పార్ట్‌నర్లు"),
            subtitle = pt(
                lang,
                "Approve, reject, or disable doctors, stores & labs",
                "డాక్టర్లు, స్టోర్లు & ల్యాబ్‌లను ఆమోదించండి లేదా డిసేబుల్ చేయండి"
            ),
            lang = lang,
            onBack = onBack,
            backTag = "admin_back_button"
        )

        if (!isAdmin) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PartnerColors.White,
                    border = BorderStroke(1.5.dp, PartnerColors.Orange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = pt(
                            lang,
                            "Admin access is restricted to the verified VelaCare admin account.",
                            "అడ్మిన్ అనుమతి కేవలం ధృవీకరించబడిన VelaCare అడ్మిన్ ఖాతాకు మాత్రమే."
                        ),
                        fontFamily = partnerFont(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = PartnerColors.DarkGreen,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Section Filter: Pending Partners / Approved / Rejected & Disabled
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                    Triple(AdminSectionFilter.PENDING, pt(lang, "Pending ($pendingTotal)", "పెండింగ్ ($pendingTotal)"), "admin_section_pending"),
                    Triple(AdminSectionFilter.APPROVED, pt(lang, "Approved ($approvedTotal)", "ఆమోదం ($approvedTotal)"), "admin_section_approved"),
                    Triple(AdminSectionFilter.INACTIVE, pt(lang, "Disabled ($inactiveTotal)", "డిసేబుల్ ($inactiveTotal)"), "admin_section_inactive")
                ).forEach { (filter, label, tag) ->
                    val selected = sectionFilter == filter
                    Surface(
                        onClick = { sectionFilter = filter },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) PartnerColors.Orange else PartnerColors.White,
                        border = BorderStroke(
                            1.dp,
                            if (selected) PartnerColors.Orange else PartnerColors.DarkGreen.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag(tag)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = label,
                                fontFamily = partnerFont(lang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = if (selected) PartnerColors.White else PartnerColors.DarkGreen,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Heading explicitly matching "Pending Partners" requirement
            Text(
                text = when (sectionFilter) {
                    AdminSectionFilter.PENDING -> pt(lang, "Pending Partners", "పెండింగ్ పార్ట్‌నర్లు")
                    AdminSectionFilter.APPROVED -> pt(lang, "Approved Partners", "ఆమోదించిన పార్ట్‌నర్లు")
                    AdminSectionFilter.INACTIVE -> pt(lang, "Rejected / Disabled Partners", "తిరస్కరించిన / డిసేబుల్ చేసిన పార్ట్‌నర్లు")
                },
                fontFamily = partnerFont(lang),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = PartnerColors.DarkGreen
            )

            // 3 Partner Type Tabs: Doctors | Medical Stores | Diagnostic Centers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    Triple(PartnerType.DOCTOR, pt(lang, "Doctors (${doctors.size})", "డాక్టర్లు (${doctors.size})"), "admin_tab_doctors"),
                    Triple(PartnerType.MEDICAL_STORE, pt(lang, "Stores (${stores.size})", "స్టోర్లు (${stores.size})"), "admin_tab_stores"),
                    Triple(PartnerType.DIAGNOSTIC_CENTER, pt(lang, "Labs (${labs.size})", "ల్యాబ్స్ (${labs.size})"), "admin_tab_labs")
                ).forEach { (type, label, tag) ->
                    val selected = activeTab == type
                    Surface(
                        onClick = { activeTab = type },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) PartnerColors.DarkGreen else PartnerColors.White,
                        border = BorderStroke(
                            1.dp,
                            if (selected) PartnerColors.DarkGreen else PartnerColors.DarkGreen.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag(tag)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = label,
                                fontFamily = partnerFont(lang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = if (selected) PartnerColors.White else PartnerColors.DarkGreen,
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
                color = PartnerColors.Orange,
                fontFamily = partnerFont(lang),
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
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
                        item { AdminEmptyCard(pt(lang, "No doctors in this tab.", "ఈ విభాగంలో డాక్టర్లు లేరు."), lang) }
                    } else {
                        items(doctors, key = { it.id }) { doc ->
                            AdminPartnerCard(
                                title = doc.ownerName,
                                subtitle = "${doc.speciality} • ${doc.qualification}",
                                status = doc.statusEnum,
                                details = listOf(
                                    pt(lang, "Reg No: ${doc.registrationNumber}", "రిజిస్ట్రేషన్ నంబర్: ${doc.registrationNumber}"),
                                    pt(lang, "Clinic Fee: ${formatPartnerAmount(doc.country, doc.clinicFee)} | Video Fee: ${formatPartnerAmount(doc.country, doc.videoFee)}", "క్లినిక్ ఫీజు: ${formatPartnerAmount(doc.country, doc.clinicFee)} | వీడియో ఫీజు: ${formatPartnerAmount(doc.country, doc.videoFee)}"),
                                    pt(lang, "Days: ${doc.availableDays} • Slots: ${doc.timeSlots}", "రోజులు: ${doc.availableDays} • స్లాట్లు: ${doc.timeSlots}"),
                                    "${doc.openingTime} - ${doc.closingTime} • ${if (doc.homeService) pt(lang, "Home Visit: Yes", "హోమ్ విజిట్: అవును") else pt(lang, "Home Visit: No", "హోమ్ విజిట్: కాదు")}",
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
                        item { AdminEmptyCard(pt(lang, "No medical stores in this tab.", "ఈ విభాగంలో మెడికల్ స్టోర్లు లేవు."), lang) }
                    } else {
                        items(stores, key = { it.id }) { store ->
                            AdminPartnerCard(
                                title = store.storeName,
                                subtitle = pt(lang, "Owner: ${store.ownerName}", "యజమాని: ${store.ownerName}"),
                                status = store.statusEnum,
                                details = listOf(
                                    pt(lang, "Drug License: ${store.drugLicenseNumber}", "డ్రగ్ లైసెన్స్: ${store.drugLicenseNumber}"),
                                    pt(lang, "Delivery Charge: ${formatPartnerAmount(store.country, store.deliveryCharge)} | Min Order: ${formatPartnerAmount(store.country, store.minOrderAmount)}", "డెలివరీ ఛార్జ్: ${formatPartnerAmount(store.country, store.deliveryCharge)} | కనీస ఆర్డర్: ${formatPartnerAmount(store.country, store.minOrderAmount)}"),
                                    pt(lang, "Home Delivery: ${if (store.homeService) "Yes" else "No"} • Rx Upload: ${if (store.acceptsPrescription) "Yes" else "No"}", "హోమ్ డెలివరీ: ${if (store.homeService) "అవును" else "కాదు"} • ప్రిస్క్రిప్షన్: ${if (store.acceptsPrescription) "అవును" else "కాదు"}"),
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
                        item { AdminEmptyCard(pt(lang, "No diagnostic centers in this tab.", "ఈ విభాగంలో డయాగ్నస్టిక్ సెంటర్లు లేవు."), lang) }
                    } else {
                        items(labs, key = { it.id }) { lab ->
                            val testsText = lab.tests.joinToString(", ") {
                                "${it.name}: ${formatPartnerAmount(lab.country, it.price)}"
                            }
                            AdminPartnerCard(
                                title = lab.centerName,
                                subtitle = pt(lang, "Owner: ${lab.ownerName}", "యజమాని: ${lab.ownerName}"),
                                status = lab.statusEnum,
                                details = listOf(
                                    pt(lang, "Lab Reg No: ${lab.labRegistrationNumber}", "ల్యాబ్ రిజిస్ట్రేషన్ నంబర్: ${lab.labRegistrationNumber}"),
                                    pt(lang, "Home Collection: ${if (lab.homeService) "Yes" else "No"} • Charge: ${formatPartnerAmount(lab.country, lab.collectionCharge)}", "హోమ్ కలెక్షన్: ${if (lab.homeService) "అవును" else "కాదు"} • ఛార్జ్: ${formatPartnerAmount(lab.country, lab.collectionCharge)}"),
                                    pt(lang, "Tests (${lab.tests.size}): $testsText", "పరీక్షలు (${lab.tests.size}): $testsText"),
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
        color = PartnerColors.White,
        border = BorderStroke(1.dp, PartnerColors.DarkGreen.copy(alpha = 0.16f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = message,
                fontFamily = partnerFont(lang),
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = PartnerColors.DarkGreen.copy(alpha = 0.72f)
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
        color = PartnerColors.White,
        border = BorderStroke(1.2.dp, PartnerColors.DarkGreen.copy(alpha = 0.20f)),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = title,
                        fontFamily = partnerFont(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = PartnerColors.DarkGreen
                    )
                    Text(
                        text = subtitle,
                        fontFamily = partnerFont(lang),
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        color = PartnerColors.DarkGreen.copy(alpha = 0.75f)
                    )
                }
                PartnerStatusBadge(status = status, lang = lang)
            }

            HorizontalDivider(color = PartnerColors.DarkGreen.copy(alpha = 0.12f))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                details.forEach { line ->
                    Text(
                        text = line,
                        fontFamily = JakartaFont,
                        fontSize = 12.5.sp,
                        color = PartnerColors.DarkGreen.copy(alpha = 0.88f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (status) {
                    PartnerStatus.PENDING -> {
                        Button(
                            onClick = onApprove,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PartnerColors.DarkGreen,
                                contentColor = PartnerColors.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("admin_approve_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = pt(lang, "Approve", "ఆమోదించు"),
                                fontFamily = partnerFont(lang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                        OutlinedButton(
                            onClick = onReject,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, PartnerColors.Orange),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("admin_reject_button")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = PartnerColors.Orange, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = pt(lang, "Reject", "తిరస్కరించు"),
                                fontFamily = partnerFont(lang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = PartnerColors.Orange
                            )
                        }
                    }

                    PartnerStatus.APPROVED -> {
                        Button(
                            onClick = onDisable,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PartnerColors.Orange,
                                contentColor = PartnerColors.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("admin_disable_button")
                        ) {
                            Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = pt(lang, "Disable Partner", "పార్ట్‌నర్‌ను డిసేబుల్ చేయండి"),
                                fontFamily = partnerFont(lang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    PartnerStatus.REJECTED, PartnerStatus.DISABLED -> {
                        Button(
                            onClick = onApprove,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PartnerColors.DarkGreen,
                                contentColor = PartnerColors.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("admin_reapprove_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = pt(lang, "Approve Again", "మళ్లీ ఆమోదించండి"),
                                fontFamily = partnerFont(lang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
