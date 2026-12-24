package com.example.ui.partner

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.PartnerColors
import com.example.firebase.PartnerDiagnosticCenter
import com.example.firebase.PartnerDoctor
import com.example.firebase.PartnerMedicalStore
import com.example.firebase.PartnerRepository
import com.example.firebase.PartnerType
import com.example.firebase.formatPartnerAmount
import com.example.firebase.isCurrentUserVerifiedAdmin
import com.example.ui.theme.JakartaFont
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

private enum class PartnerHubTab {
    JOIN, MY_LISTINGS
}

@Composable
fun PartnerHubScreen(
    lang: AppLanguage,
    defaultCountry: CountryMode,
    defaultName: String,
    defaultMobile: String,
    onOpenAdminPanel: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val repository = remember(context) { PartnerRepository(context) }

    var authRefreshKey by remember { mutableIntStateOf(0) }
    val currentUser = remember(authRefreshKey) { runCatching { Firebase.auth.currentUser }.getOrNull() }
    val isAdmin = remember(authRefreshKey, currentUser?.uid) { isCurrentUserVerifiedAdmin() }

    var activeTab by remember { mutableStateOf(PartnerHubTab.JOIN) }
    var selectedTypeForNew by remember { mutableStateOf<PartnerType?>(null) }
    var editingDoctor by remember { mutableStateOf<PartnerDoctor?>(null) }
    var editingStore by remember { mutableStateOf<PartnerMedicalStore?>(null) }
    var editingLab by remember { mutableStateOf<PartnerDiagnosticCenter?>(null) }

    var myDoctors by remember { mutableStateOf<List<PartnerDoctor>>(emptyList()) }
    var myStores by remember { mutableStateOf<List<PartnerMedicalStore>>(emptyList()) }
    var myLabs by remember { mutableStateOf<List<PartnerDiagnosticCenter>>(emptyList()) }

    LaunchedEffect(currentUser?.uid) {
        val uid = currentUser?.uid ?: return@LaunchedEffect
        launch {
            repository.observeMyDoctors(uid)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { myDoctors = it }
        }
        launch {
            repository.observeMyMedicalStores(uid)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { myStores = it }
        }
        launch {
            repository.observeMyDiagnosticCenters(uid)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { myLabs = it }
        }
    }

    // Sub-screen: New registration form or Edit existing partner prices/timings
    when {
        editingDoctor != null -> {
            PartnerRegistrationFormScreen(
                partnerType = PartnerType.DOCTOR,
                lang = lang,
                defaultCountry = defaultCountry,
                editingDoctor = editingDoctor,
                repository = repository,
                onBack = { editingDoctor = null },
                onSubmitted = {
                    editingDoctor = null
                    activeTab = PartnerHubTab.MY_LISTINGS
                }
            )
            return
        }
        editingStore != null -> {
            PartnerRegistrationFormScreen(
                partnerType = PartnerType.MEDICAL_STORE,
                lang = lang,
                defaultCountry = defaultCountry,
                editingStore = editingStore,
                repository = repository,
                onBack = { editingStore = null },
                onSubmitted = {
                    editingStore = null
                    activeTab = PartnerHubTab.MY_LISTINGS
                }
            )
            return
        }
        editingLab != null -> {
            PartnerRegistrationFormScreen(
                partnerType = PartnerType.DIAGNOSTIC_CENTER,
                lang = lang,
                defaultCountry = defaultCountry,
                editingLab = editingLab,
                repository = repository,
                onBack = { editingLab = null },
                onSubmitted = {
                    editingLab = null
                    activeTab = PartnerHubTab.MY_LISTINGS
                }
            )
            return
        }
        selectedTypeForNew != null -> {
            PartnerRegistrationFormScreen(
                partnerType = selectedTypeForNew!!,
                lang = lang,
                defaultCountry = defaultCountry,
                defaultEmail = currentUser?.email.orEmpty(),
                defaultName = defaultName.ifBlank { currentUser?.displayName.orEmpty() },
                defaultMobile = defaultMobile,
                repository = repository,
                onBack = { selectedTypeForNew = null },
                onSubmitted = {
                    selectedTypeForNew = null
                    activeTab = PartnerHubTab.MY_LISTINGS
                }
            )
            return
        }
    }

    val totalMyListings = myDoctors.size + myStores.size + myLabs.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PartnerColors.Cream)
            .navigationBarsPadding()
            .testTag("partner_hub_screen")
    ) {
        PartnerTopHeader(
            title = pt(lang, "Join as Partner", "పార్ట్‌నర్‌గా జాయిన్ అవ్వండి"),
            subtitle = pt(
                lang,
                "Doctors, Medical Stores & Diagnostic Centers",
                "డాక్టర్లు, మెడికల్ స్టోర్లు & డయాగ్నస్టిక్ సెంటర్లు"
            ),
            lang = lang,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (currentUser == null) {
                PartnerGoogleSignInCard(
                    lang = lang,
                    onSignedIn = { authRefreshKey++ }
                )
            } else {
                // Admin Panel Quick Access Button (visible strictly to verified admin email)
                if (isAdmin) {
                    Surface(
                        onClick = onOpenAdminPanel,
                        shape = RoundedCornerShape(14.dp),
                        color = PartnerColors.Orange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("open_admin_panel_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = PartnerColors.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = pt(lang, "Admin Panel (Pending Partners)", "అడ్మిన్ ప్యానెల్ (పెండింగ్ పార్ట్‌నర్లు)"),
                                    fontFamily = partnerFont(lang),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = PartnerColors.White
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = PartnerColors.White
                            )
                        }
                    }
                }

                // 2 Tabs: Join as Partner | My Listings (Edit prices/timings)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple(PartnerHubTab.JOIN, pt(lang, "Register New", "కొత్త నమోదు"), "partner_tab_join"),
                        Triple(PartnerHubTab.MY_LISTINGS, pt(lang, "My Listings ($totalMyListings)", "నా నమోదులు ($totalMyListings)"), "partner_tab_my_listings")
                    ).forEach { (tab, label, tag) ->
                        val selected = activeTab == tab
                        Surface(
                            onClick = { activeTab = tab },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) PartnerColors.DarkGreen else PartnerColors.White,
                            border = BorderStroke(
                                1.2.dp,
                                if (selected) PartnerColors.DarkGreen else PartnerColors.DarkGreen.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag(tag)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    fontFamily = partnerFont(lang),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = if (selected) PartnerColors.White else PartnerColors.DarkGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (activeTab == PartnerHubTab.JOIN) {
                    Text(
                        text = pt(
                            lang,
                            "Choose your partner category:",
                            "మీ పార్ట్‌నర్ రకాన్ని ఎంచుకోండి:"
                        ),
                        fontFamily = partnerFont(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = PartnerColors.DarkGreen
                    )

                    PartnerTypeChoiceCard(
                        icon = Icons.Rounded.MedicalServices,
                        title = pt(lang, "Doctor", "డాక్టర్"),
                        subtitle = pt(
                            lang,
                            "Set your own clinic & video consultation fees, available days & slots.",
                            "మీ క్లినిక్ & వీడియో ఫీజులు, రోజులు & టైమ్ స్లాట్లు మీరే సెట్ చేసుకోండి."
                        ),
                        lang = lang,
                        testTag = "partner_choice_doctor",
                        onClick = { selectedTypeForNew = PartnerType.DOCTOR }
                    )

                    PartnerTypeChoiceCard(
                        icon = Icons.Rounded.LocalPharmacy,
                        title = pt(lang, "Medical Store", "మెడికల్ స్టోర్"),
                        subtitle = pt(
                            lang,
                            "Register pharmacy, drug license, delivery charges & prescription upload orders.",
                            "ఫార్మసీ, డ్రగ్ లైసెన్స్, డెలివరీ ఛార్జీలు & ప్రిస్క్రిప్షన్ ఆర్డర్లు నమోదు చేయండి."
                        ),
                        lang = lang,
                        testTag = "partner_choice_medical_store",
                        onClick = { selectedTypeForNew = PartnerType.MEDICAL_STORE }
                    )

                    PartnerTypeChoiceCard(
                        icon = Icons.Rounded.Biotech,
                        title = pt(lang, "Diagnostic Center", "డయాగ్నస్టిక్ సెంటర్"),
                        subtitle = pt(
                            lang,
                            "Add lab registration, home sample collection charge & tests list with prices.",
                            "ల్యాబ్ రిజిస్ట్రేషన్, హోమ్ కలెక్షన్ ఛార్జ్ & పరీక్షల ధరల జాబితా జోడించండి."
                        ),
                        lang = lang,
                        testTag = "partner_choice_diagnostic_center",
                        onClick = { selectedTypeForNew = PartnerType.DIAGNOSTIC_CENTER }
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PartnerColors.White,
                        border = BorderStroke(1.dp, PartnerColors.DarkGreen.copy(alpha = 0.16f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = pt(
                                lang,
                                "Note: New submissions start with 'Pending' status and are visible to users only after Admin approval.",
                                "గమనిక: కొత్త నమోదులు 'పెండింగ్' స్థితిలో సేవ్ అవుతాయి. అడ్మిన్ ఆమోదించిన తర్వాతే యూజర్లకు కనిపిస్తాయి."
                            ),
                            fontFamily = partnerFont(lang),
                            fontSize = 12.5.sp,
                            color = PartnerColors.DarkGreen.copy(alpha = 0.80f),
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    if (totalMyListings == 0) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PartnerColors.White,
                            border = BorderStroke(1.dp, PartnerColors.DarkGreen.copy(alpha = 0.16f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = pt(lang, "No partner listings yet.", "ఇంకా ఏ పార్ట్‌నర్ నమోదు లేదు."),
                                    fontFamily = partnerFont(lang),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = PartnerColors.DarkGreen
                                )
                                Button(
                                    onClick = { activeTab = PartnerHubTab.JOIN },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PartnerColors.Orange,
                                        contentColor = PartnerColors.White
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = pt(lang, "Register Now", "ఇప్పుడే నమోదు చేసుకోండి"),
                                        fontFamily = partnerFont(lang),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    myDoctors.forEach { doc ->
                        MyPartnerListingCard(
                            title = doc.ownerName,
                            category = pt(lang, "Doctor • ${doc.speciality}", "డాక్టర్ • ${doc.speciality}"),
                            status = doc.statusEnum,
                            priceLine = pt(
                                lang,
                                "Clinic: ${formatPartnerAmount(doc.country, doc.clinicFee)} | Video: ${formatPartnerAmount(doc.country, doc.videoFee)}",
                                "క్లినిక్: ${formatPartnerAmount(doc.country, doc.clinicFee)} | వీడియో: ${formatPartnerAmount(doc.country, doc.videoFee)}"
                            ),
                            timingLine = "${doc.openingTime} - ${doc.closingTime} • ${doc.availableDays}",
                            lang = lang,
                            onEdit = { editingDoctor = doc }
                        )
                    }

                    myStores.forEach { store ->
                        MyPartnerListingCard(
                            title = store.storeName,
                            category = pt(lang, "Medical Store • ${store.city}", "మెడికల్ స్టోర్ • ${store.city}"),
                            status = store.statusEnum,
                            priceLine = pt(
                                lang,
                                "Delivery: ${formatPartnerAmount(store.country, store.deliveryCharge)} | Min Order: ${formatPartnerAmount(store.country, store.minOrderAmount)}",
                                "డెలివరీ: ${formatPartnerAmount(store.country, store.deliveryCharge)} | కనీస ఆర్డర్: ${formatPartnerAmount(store.country, store.minOrderAmount)}"
                            ),
                            timingLine = "${store.openingTime} - ${store.closingTime}",
                            lang = lang,
                            onEdit = { editingStore = store }
                        )
                    }

                    myLabs.forEach { lab ->
                        MyPartnerListingCard(
                            title = lab.centerName,
                            category = pt(lang, "Diagnostic Center • ${lab.tests.size} tests", "డయాగ్నస్టిక్ సెంటర్ • ${lab.tests.size} పరీక్షలు"),
                            status = lab.statusEnum,
                            priceLine = pt(
                                lang,
                                "Home Collection: ${formatPartnerAmount(lab.country, lab.collectionCharge)}",
                                "హోమ్ కలెక్షన్: ${formatPartnerAmount(lab.country, lab.collectionCharge)}"
                            ),
                            timingLine = "${lab.openingTime} - ${lab.closingTime}",
                            lang = lang,
                            onEdit = { editingLab = lab }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PartnerTypeChoiceCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    lang: AppLanguage,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PartnerColors.White,
        border = BorderStroke(1.5.dp, PartnerColors.DarkGreen.copy(alpha = 0.22f)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = PartnerColors.DarkGreen,
                modifier = Modifier.size(50.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = PartnerColors.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    fontFamily = partnerFont(lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = PartnerColors.DarkGreen
                )
                Text(
                    text = subtitle,
                    fontFamily = partnerFont(lang),
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    color = PartnerColors.DarkGreen.copy(alpha = 0.78f)
                )
            }
            Surface(
                shape = CircleShape,
                color = PartnerColors.Orange,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = PartnerColors.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MyPartnerListingCard(
    title: String,
    category: String,
    status: com.example.firebase.PartnerStatus,
    priceLine: String,
    timingLine: String,
    lang: AppLanguage,
    onEdit: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PartnerColors.White,
        border = BorderStroke(1.2.dp, PartnerColors.DarkGreen.copy(alpha = 0.20f)),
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
                        text = category,
                        fontFamily = partnerFont(lang),
                        fontSize = 12.5.sp,
                        color = PartnerColors.DarkGreen.copy(alpha = 0.72f)
                    )
                }
                PartnerStatusBadge(status = status, lang = lang)
            }

            Text(
                text = priceLine,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = PartnerColors.Orange
            )
            Text(
                text = timingLine,
                fontFamily = JakartaFont,
                fontSize = 12.5.sp,
                color = PartnerColors.DarkGreen.copy(alpha = 0.80f)
            )

            Button(
                onClick = onEdit,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PartnerColors.DarkGreen,
                    contentColor = PartnerColors.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("partner_edit_listing_button")
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = pt(lang, "Edit Prices & Timings", "ధరలు & సమయాలు మార్చండి"),
                    fontFamily = partnerFont(lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
            }
        }
    }
}
