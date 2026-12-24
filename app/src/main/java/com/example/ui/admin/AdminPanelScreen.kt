package com.example.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.AdminBookingRecord
import com.example.firebase.AdminLogRecord
import com.example.firebase.AdminPartnerItem
import com.example.firebase.AdminRepository
import com.example.firebase.AdminUserRecord
import com.example.firebase.BookingStatus
import com.example.firebase.DoctorReportRecord
import com.example.firebase.PartnerDiagnosticCenter
import com.example.firebase.PartnerDoctor
import com.example.firebase.PartnerMedicalStore
import com.example.firebase.PartnerStatus
import com.example.firebase.PartnerType
import com.example.firebase.computeBookingStats
import com.example.firebase.computeMonthlyRevenueByCountry
import com.example.firebase.isCurrentUserVerifiedAdmin
import com.example.firebase.toAdminItem
import com.example.ui.sahayam.VelaCareLogo
import com.example.utils.CountryMode
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

enum class AdminNavTab(val label: String, val icon: ImageVector, val testTag: String) {
    DASHBOARD("Dashboard", Icons.Rounded.Dashboard, "admin_nav_dashboard"),
    PARTNERS("Partners", Icons.Rounded.Handshake, "admin_nav_partners"),
    BOOKINGS("Bookings", Icons.Rounded.CalendarMonth, "admin_nav_bookings"),
    USERS("Users", Icons.Rounded.Groups, "admin_nav_users"),
    MORE("More", Icons.Rounded.MoreHoriz, "admin_nav_more")
}

@Composable
fun AdminPanelScreen(
    onBack: () -> Unit,
    repository: AdminRepository? = null
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val repo = remember(context, repository) { repository ?: AdminRepository(context) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val currentUser = remember { runCatching { Firebase.auth.currentUser }.getOrNull() }
    val isAdmin = remember(currentUser?.uid) { isCurrentUserVerifiedAdmin() }

    // Hard gate: non-admins cannot view or load any admin data even if navigated directly.
    if (!isAdmin) {
        AdminRestrictedScreen(onBack = onBack)
        return
    }

    var activeTab by remember { mutableStateOf(AdminNavTab.DASHBOARD) }
    var selectedPartnerSubTab by remember { mutableStateOf(PartnerType.DOCTOR) }
    var selectedCountryCode by remember { mutableStateOf<String?>(null) } // null = All Countries

    var rawDoctors by remember { mutableStateOf<List<PartnerDoctor>>(emptyList()) }
    var rawStores by remember { mutableStateOf<List<PartnerMedicalStore>>(emptyList()) }
    var rawLabs by remember { mutableStateOf<List<PartnerDiagnosticCenter>>(emptyList()) }
    var rawUsers by remember { mutableStateOf<List<AdminUserRecord>>(emptyList()) }
    var rawBookings by remember { mutableStateOf<List<AdminBookingRecord>>(emptyList()) }
    var rawLogs by remember { mutableStateOf<List<AdminLogRecord>>(emptyList()) }
    var rawReports by remember { mutableStateOf<List<DoctorReportRecord>>(emptyList()) }

    var isBusy by remember { mutableStateOf(false) }
    var detailsPartner by remember { mutableStateOf<AdminPartnerItem?>(null) }
    var approveTarget by remember { mutableStateOf<AdminPartnerItem?>(null) }
    var rejectTarget by remember { mutableStateOf<AdminPartnerItem?>(null) }
    var showNotifications by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }

    LaunchedEffect(repo, currentUser?.uid) {
        launch {
            repo.observeAllDoctors()
                .catch { e ->
                    if (e is CancellationException) throw e
                    snackbarHostState.showSnackbar("Unable to load doctors right now.")
                }
                .collect { rawDoctors = it }
        }
        launch {
            repo.observeAllMedicalStores()
                .catch { e ->
                    if (e is CancellationException) throw e
                    snackbarHostState.showSnackbar("Unable to load medical stores right now.")
                }
                .collect { rawStores = it }
        }
        launch {
            repo.observeAllDiagnosticCenters()
                .catch { e ->
                    if (e is CancellationException) throw e
                    snackbarHostState.showSnackbar("Unable to load diagnostic centers right now.")
                }
                .collect { rawLabs = it }
        }
        launch {
            repo.observeAllUsers()
                .catch { e ->
                    if (e is CancellationException) throw e
                    snackbarHostState.showSnackbar("Unable to load user directory right now.")
                }
                .collect { rawUsers = it }
        }
        launch {
            repo.observeAllBookings()
                .catch { e ->
                    if (e is CancellationException) throw e
                    snackbarHostState.showSnackbar("Unable to load bookings right now.")
                }
                .collect { rawBookings = it }
        }
        launch {
            repo.observeAdminLogs()
                .catch { e ->
                    if (e is CancellationException) throw e
                }
                .collect { rawLogs = it }
        }
        launch {
            repo.observeDoctorReports()
                .catch { e ->
                    if (e is CancellationException) throw e
                }
                .collect { rawReports = it }
        }
    }

    val allDoctorItems = remember(rawDoctors) { rawDoctors.map { it.toAdminItem() } }
    val allStoreItems = remember(rawStores) { rawStores.map { it.toAdminItem() } }
    val allLabItems = remember(rawLabs) { rawLabs.map { it.toAdminItem() } }
    val allPartnerItems = remember(allDoctorItems, allStoreItems, allLabItems) {
        allDoctorItems + allStoreItems + allLabItems
    }

    val filteredDoctors = remember(allDoctorItems, selectedCountryCode) {
        if (selectedCountryCode == null) allDoctorItems
        else allDoctorItems.filter { it.country.equals(selectedCountryCode, ignoreCase = true) }
    }
    val filteredStores = remember(allStoreItems, selectedCountryCode) {
        if (selectedCountryCode == null) allStoreItems
        else allStoreItems.filter { it.country.equals(selectedCountryCode, ignoreCase = true) }
    }
    val filteredLabs = remember(allLabItems, selectedCountryCode) {
        if (selectedCountryCode == null) allLabItems
        else allLabItems.filter { it.country.equals(selectedCountryCode, ignoreCase = true) }
    }
    val filteredUsers = remember(rawUsers, selectedCountryCode) {
        if (selectedCountryCode == null) rawUsers
        else rawUsers.filter { it.safeCountryCode.equals(selectedCountryCode, ignoreCase = true) }
    }
    val filteredBookings = remember(rawBookings, selectedCountryCode) {
        if (selectedCountryCode == null) rawBookings
        else rawBookings.filter { it.country.equals(selectedCountryCode, ignoreCase = true) }
    }

    val pendingDoctors = remember(filteredDoctors) { filteredDoctors.filter { it.status == PartnerStatus.PENDING } }
    val pendingStores = remember(filteredStores) { filteredStores.filter { it.status == PartnerStatus.PENDING } }
    val pendingLabs = remember(filteredLabs) { filteredLabs.filter { it.status == PartnerStatus.PENDING } }
    val pendingAllFiltered = remember(pendingDoctors, pendingStores, pendingLabs) {
        (pendingDoctors + pendingStores + pendingLabs).sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    val totalPendingGlobal = remember(allPartnerItems) {
        allPartnerItems.count { it.status == PartnerStatus.PENDING }
    }

    val openReportsGlobal = remember(rawReports) {
        rawReports.count { it.status.equals("Open", ignoreCase = true) }
    }

    val bookingStats = remember(filteredBookings) { computeBookingStats(filteredBookings) }
    val monthlyRevenue = remember(filteredBookings) { computeMonthlyRevenueByCountry(filteredBookings) }

    val selectedCountryLabel = remember(selectedCountryCode) {
        selectedCountryCode?.let { CountryMode.fromCode(it).labelPrimary } ?: "All Countries"
    }

    fun updatePartnerStatus(item: AdminPartnerItem, newStatus: PartnerStatus, rejectionReason: String = "") {
        if (isBusy) return
        isBusy = true
        scope.launch {
            val res = repo.setPartnerStatusWithLog(item, newStatus, rejectionReason)
            isBusy = false
            res.onSuccess {
                detailsPartner = null
                approveTarget = null
                rejectTarget = null
                val verb = when (newStatus) {
                    PartnerStatus.APPROVED -> "approved & visible to users"
                    PartnerStatus.REJECTED -> "rejected"
                    PartnerStatus.DISABLED -> "disabled & hidden from users"
                    PartnerStatus.PENDING -> "moved to Pending"
                }
                snackbarHostState.showSnackbar("${item.displayName} $verb.")
            }.onFailure { err ->
                snackbarHostState.showSnackbar(err.localizedMessage ?: "Failed to update partner status.")
            }
        }
    }

    fun updateBooking(booking: AdminBookingRecord, newStatus: BookingStatus) {
        if (isBusy) return
        isBusy = true
        scope.launch {
            val res = repo.updateBookingStatus(booking.id, newStatus)
            isBusy = false
            res.onSuccess {
                snackbarHostState.showSnackbar("Booking marked as ${newStatus.rawValue}.")
            }.onFailure { err ->
                snackbarHostState.showSnackbar(err.localizedMessage ?: "Failed to update booking.")
            }
        }
    }

    fun signOutAdmin() {
        runCatching { Firebase.auth.signOut() }
        onBack()
    }

    Scaffold(
        containerColor = AdminPalette.Cream,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = AdminPalette.DarkGreen,
                    contentColor = AdminPalette.White
                )
            }
        },
        topBar = {
            AdminTopHeader(
                pendingCount = totalPendingGlobal + openReportsGlobal,
                onOpenNotifications = { showNotifications = true },
                onOpenProfile = { showProfileDialog = true }
            )
        },
        bottomBar = {
            AdminBottomNavigationBar(
                activeTab = activeTab,
                onSelectTab = { activeTab = it }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Country filter strip (All Countries + existing 6 countries only)
            AdminCountryFilterBar(
                selectedCountryCode = selectedCountryCode,
                onSelectCountry = { selectedCountryCode = it }
            )

            when (activeTab) {
                AdminNavTab.DASHBOARD -> AdminDashboardTab(
                    totalUsers = filteredUsers.size,
                    totalDoctors = filteredDoctors.size,
                    totalStores = filteredStores.size,
                    totalLabs = filteredLabs.size,
                    bookingStats = bookingStats,
                    monthlyRevenue = monthlyRevenue,
                    pendingPartners = pendingAllFiltered,
                    selectedCountryLabel = selectedCountryLabel,
                    isBusy = isBusy,
                    onViewAllPending = {
                        selectedPartnerSubTab = when {
                            pendingDoctors.isNotEmpty() -> PartnerType.DOCTOR
                            pendingStores.isNotEmpty() -> PartnerType.MEDICAL_STORE
                            pendingLabs.isNotEmpty() -> PartnerType.DIAGNOSTIC_CENTER
                            else -> PartnerType.DOCTOR
                        }
                        activeTab = AdminNavTab.PARTNERS
                    },
                    onApprove = { approveTarget = it },
                    onRequestReject = { rejectTarget = it },
                    onViewDetails = { detailsPartner = it }
                )

                AdminNavTab.PARTNERS -> AdminPartnersTab(
                    selectedType = selectedPartnerSubTab,
                    onSelectType = { selectedPartnerSubTab = it },
                    doctors = filteredDoctors,
                    stores = filteredStores,
                    labs = filteredLabs,
                    isBusy = isBusy,
                    onApprove = { approveTarget = it },
                    onRequestReject = { rejectTarget = it },
                    onToggleEnabled = { item, enable ->
                        updatePartnerStatus(
                            item,
                            if (enable) PartnerStatus.APPROVED else PartnerStatus.DISABLED
                        )
                    },
                    onViewDetails = { detailsPartner = it }
                )

                AdminNavTab.BOOKINGS -> AdminBookingsTab(
                    bookings = filteredBookings,
                    selectedCountryLabel = selectedCountryLabel,
                    isBusy = isBusy,
                    onUpdateStatus = { booking, status -> updateBooking(booking, status) }
                )

                AdminNavTab.USERS -> AdminUsersTab(
                    users = filteredUsers,
                    selectedCountryLabel = selectedCountryLabel
                )

                AdminNavTab.MORE -> AdminMoreTab(
                    allPartners = allPartnerItems,
                    allUsers = rawUsers,
                    allBookings = rawBookings,
                    doctorReports = rawReports,
                    adminLogs = rawLogs,
                    isBusy = isBusy,
                    onMarkReportReviewed = { report ->
                        if (!isBusy) {
                            isBusy = true
                            scope.launch {
                                val res = repo.updateDoctorReportStatus(report, "Reviewed")
                                isBusy = false
                                res.onSuccess {
                                    snackbarHostState.showSnackbar("Report marked as Reviewed.")
                                }.onFailure { err ->
                                    snackbarHostState.showSnackbar(err.localizedMessage ?: "Failed to update report.")
                                }
                            }
                        }
                    },
                    onDisableReportedDoctor = { report ->
                        val docItem = allDoctorItems.firstOrNull { it.docId == report.doctorId }
                        if (docItem != null) {
                            updatePartnerStatus(docItem, PartnerStatus.DISABLED)
                        } else {
                            scope.launch {
                                snackbarHostState.showSnackbar("Doctor listing not found.")
                            }
                        }
                    },
                    onExitPanel = onBack,
                    onSignOut = { signOutAdmin() }
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    detailsPartner?.let { partner ->
        PartnerFullDetailsDialog(
            partner = partner,
            isBusy = isBusy,
            onApprove = {
                detailsPartner = null
                approveTarget = partner
            },
            onRequestReject = {
                detailsPartner = null
                rejectTarget = partner
            },
            onToggleEnabled = { enable ->
                updatePartnerStatus(
                    partner,
                    if (enable) PartnerStatus.APPROVED else PartnerStatus.DISABLED
                )
            },
            onDismiss = { detailsPartner = null }
        )
    }

    approveTarget?.let { partner ->
        ApproveChecklistDialog(
            partnerName = partner.displayName,
            partnerTypeLabel = partner.typeLabel,
            isBusy = isBusy,
            onConfirmApprove = { updatePartnerStatus(partner, PartnerStatus.APPROVED) },
            onDismiss = { approveTarget = null }
        )
    }

    rejectTarget?.let { partner ->
        RejectConfirmDialog(
            partnerName = partner.displayName,
            partnerTypeLabel = partner.typeLabel,
            isBusy = isBusy,
            onConfirm = { reason -> updatePartnerStatus(partner, PartnerStatus.REJECTED, reason) },
            onDismiss = { rejectTarget = null }
        )
    }

    if (showNotifications) {
        PendingNotificationsDialog(
            pendingDoctors = allDoctorItems.count { it.status == PartnerStatus.PENDING },
            pendingStores = allStoreItems.count { it.status == PartnerStatus.PENDING },
            pendingLabs = allLabItems.count { it.status == PartnerStatus.PENDING },
            openReports = openReportsGlobal,
            onViewPartners = {
                selectedCountryCode = null
                activeTab = AdminNavTab.PARTNERS
            },
            onDismiss = { showNotifications = false }
        )
    }

    if (showProfileDialog) {
        AdminProfileDialog(
            displayName = currentUser?.displayName ?: "Verified Admin",
            onExitPanel = onBack,
            onSignOut = { signOutAdmin() },
            onDismiss = { showProfileDialog = false }
        )
    }
}

@Composable
private fun AdminTopHeader(
    pendingCount: Int,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Surface(
        color = AdminPalette.DarkGreen,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VelaCareLogo(size = 40.dp)

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Admin Panel",
                        style = adminTextStyle(19.sp, FontWeight.ExtraBold, AdminPalette.White),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = AdminPalette.Orange
                    ) {
                        Text(
                            text = "Admin",
                            style = adminTextStyle(10.5.sp, FontWeight.Bold, AdminPalette.White),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "VelaCare Operations Console",
                    style = adminTextStyle(11.5.sp, FontWeight.Medium, AdminPalette.WhiteMuted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Notification Bell
            Box {
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("admin_notifications_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = "Pending approvals notifications",
                        tint = AdminPalette.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                if (pendingCount > 0) {
                    Surface(
                        shape = CircleShape,
                        color = AdminPalette.Orange,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-6).dp, y = 6.dp)
                    ) {
                        Text(
                            text = if (pendingCount > 99) "99+" else "$pendingCount",
                            style = adminTextStyle(9.5.sp, FontWeight.Bold, AdminPalette.White),
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            // Admin Profile Icon
            IconButton(
                onClick = onOpenProfile,
                modifier = Modifier.testTag("admin_profile_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountCircle,
                    contentDescription = "Administrator profile",
                    tint = AdminPalette.Cream,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun AdminCountryFilterBar(
    selectedCountryCode: String?,
    onSelectCountry: (String?) -> Unit
) {
    Surface(
        color = AdminPalette.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CountryFilterChip(
                    label = "All Countries",
                    selected = selectedCountryCode == null,
                    onClick = { onSelectCountry(null) },
                    testTag = "admin_filter_all"
                )
                CountryMode.entries.forEach { country ->
                    CountryFilterChip(
                        label = country.labelPrimary,
                        selected = selectedCountryCode == country.code,
                        onClick = { onSelectCountry(country.code) },
                        testTag = "admin_filter_${country.code.lowercase()}"
                    )
                }
            }
            HorizontalDivider(color = AdminPalette.Border, thickness = 1.dp)
        }
    }
}

@Composable
private fun CountryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) AdminPalette.DarkGreen else AdminPalette.Cream,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) AdminPalette.DarkGreen else AdminPalette.Border
        ),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = adminTextStyle(
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) AdminPalette.White else AdminPalette.DarkGreen
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AdminBottomNavigationBar(
    activeTab: AdminNavTab,
    onSelectTab: (AdminNavTab) -> Unit
) {
    Surface(
        color = AdminPalette.White,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = AdminPalette.Border, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AdminNavTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { onSelectTab(tab) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) AdminPalette.DarkGreenSoft else AdminPalette.White,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag(tab.testTag)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (selected) AdminPalette.Orange else AdminPalette.DarkGreenMuted,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = tab.label,
                                style = adminTextStyle(
                                    fontSize = 10.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) AdminPalette.DarkGreen else AdminPalette.DarkGreenMuted
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminRestrictedScreen(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminPalette.Cream)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AdminPalette.White,
            border = BorderStroke(1.dp, AdminPalette.Border),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = AdminPalette.OrangeSoft,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = AdminPalette.Orange,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Text(
                    text = "Restricted Access",
                    style = adminTextStyle(19.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                )
                Text(
                    text = "This area is available only to the verified VelaCare administrator account.",
                    style = adminTextStyle(
                        13.5.sp,
                        FontWeight.Normal,
                        AdminPalette.DarkGreenMuted,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                )
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AdminPalette.DarkGreen,
                        contentColor = AdminPalette.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("admin_restricted_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Go Back", style = adminTextStyle(14.sp, FontWeight.Bold, AdminPalette.White))
                }
            }
        }
    }
}
