package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.ReportProblem
import com.example.firebase.AdminBookingRecord
import com.example.firebase.AdminLogRecord
import com.example.firebase.AdminPartnerItem
import com.example.firebase.AdminUserRecord
import com.example.firebase.BookingStatus
import com.example.firebase.DoctorReportRecord
import com.example.firebase.PartnerStatus
import com.example.utils.CountryMode

@Composable
fun AdminBookingsTab(
    bookings: List<AdminBookingRecord>,
    selectedCountryLabel: String,
    isBusy: Boolean,
    onUpdateStatus: (AdminBookingRecord, BookingStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Bookings (${bookings.size})",
                style = adminTextStyle(16.sp, FontWeight.Bold, AdminPalette.DarkGreen)
            )
            AdminPillBadge(
                text = selectedCountryLabel,
                containerColor = AdminPalette.DarkGreenSoft,
                contentColor = AdminPalette.DarkGreen,
                borderColor = AdminPalette.Border
            )
        }

        if (bookings.isEmpty()) {
            AdminEmptyCard(
                icon = Icons.Rounded.CalendarMonth,
                title = "No Bookings Yet",
                message = "Real customer bookings saved to Firestore for $selectedCountryLabel will appear here."
            )
        } else {
            bookings.forEach { booking ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AdminPalette.White,
                    border = BorderStroke(1.dp, AdminPalette.Border),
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
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = booking.userName.ifBlank { "Customer" },
                                    style = adminTextStyle(15.sp, FontWeight.Bold, AdminPalette.DarkGreen),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${booking.partnerName.ifBlank { "Partner" }} • ${booking.partnerTypeLabel}",
                                    style = adminTextStyle(12.5.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BookingStatusBadge(booking.statusEnum)
                        }

                        HorizontalDivider(color = AdminPalette.Border)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = AdminPalette.Orange,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${booking.date.ifBlank { "—" }} • ${booking.time.ifBlank { "—" }}",
                                    style = adminTextStyle(12.5.sp, FontWeight.Medium, AdminPalette.DarkGreen)
                                )
                            }
                            Text(
                                text = booking.formattedAmount,
                                style = adminTextStyle(16.sp, FontWeight.ExtraBold, AdminPalette.DarkGreen)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = booking.countryLabel,
                                style = adminTextStyle(11.5.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted)
                            )
                            if (booking.statusEnum == BookingStatus.PENDING || booking.statusEnum == BookingStatus.CONFIRMED) {
                                Button(
                                    onClick = { onUpdateStatus(booking, BookingStatus.COMPLETED) },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AdminPalette.DarkGreen,
                                        contentColor = AdminPalette.White
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_booking_complete_${booking.id}")
                                ) {
                                    Text(
                                        "Mark Completed",
                                        style = adminTextStyle(12.sp, FontWeight.Bold, AdminPalette.White)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminUsersTab(
    users: List<AdminUserRecord>,
    selectedCountryLabel: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Registered Users (${users.size})",
                style = adminTextStyle(16.sp, FontWeight.Bold, AdminPalette.DarkGreen)
            )
            AdminPillBadge(
                text = selectedCountryLabel,
                containerColor = AdminPalette.DarkGreenSoft,
                contentColor = AdminPalette.DarkGreen,
                borderColor = AdminPalette.Border
            )
        }

        if (users.isEmpty()) {
            AdminEmptyCard(
                icon = Icons.Rounded.Groups,
                title = "No Users Found",
                message = "Registered users matching $selectedCountryLabel will appear here from Firestore."
            )
        } else {
            users.forEach { user ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AdminPalette.White,
                    border = BorderStroke(1.dp, AdminPalette.Border),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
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
                            color = AdminPalette.Cream,
                            border = BorderStroke(1.dp, AdminPalette.Border),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = AdminPalette.DarkGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = user.safeName,
                                style = adminTextStyle(14.5.sp, FontWeight.Bold, AdminPalette.DarkGreen),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = null,
                                    tint = AdminPalette.Orange,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = user.safePhone,
                                    style = adminTextStyle(12.5.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = user.safeCountryLabel,
                                style = adminTextStyle(12.sp, FontWeight.SemiBold, AdminPalette.DarkGreen)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Joined",
                                style = adminTextStyle(10.5.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted)
                            )
                            Text(
                                text = user.joinDateFormatted,
                                style = adminTextStyle(12.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminMoreTab(
    allPartners: List<AdminPartnerItem>,
    allUsers: List<AdminUserRecord>,
    allBookings: List<AdminBookingRecord>,
    doctorReports: List<DoctorReportRecord> = emptyList(),
    adminLogs: List<AdminLogRecord> = emptyList(),
    isBusy: Boolean = false,
    onMarkReportReviewed: (DoctorReportRecord) -> Unit = {},
    onDisableReportedDoctor: (DoctorReportRecord) -> Unit = {},
    onExitPanel: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Doctor Reports section
        val openReportsCount = doctorReports.count { it.status.equals("Open", ignoreCase = true) }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = AdminPalette.White,
            border = BorderStroke(1.dp, if (openReportsCount > 0) AdminPalette.Orange else AdminPalette.Border),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReportProblem,
                            contentDescription = null,
                            tint = AdminPalette.Orange
                        )
                        Text(
                            text = "Doctor Reports (${doctorReports.size})",
                            style = adminTextStyle(15.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                        )
                    }
                    if (openReportsCount > 0) {
                        AdminPillBadge(
                            text = "$openReportsCount Open",
                            containerColor = AdminPalette.Orange,
                            contentColor = AdminPalette.White
                        )
                    }
                }

                if (doctorReports.isEmpty()) {
                    Text(
                        text = "No doctor safety reports submitted by users.",
                        style = adminTextStyle(12.5.sp, FontWeight.Normal, AdminPalette.DarkGreenMuted)
                    )
                } else {
                    doctorReports.forEachIndexed { idx, report ->
                        val isOpen = report.status.equals("Open", ignoreCase = true)
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = report.doctorName.ifBlank { "Doctor" },
                                    style = adminTextStyle(14.sp, FontWeight.Bold, AdminPalette.DarkGreen),
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                AdminPillBadge(
                                    text = report.status,
                                    containerColor = if (isOpen) AdminPalette.OrangeSoft else AdminPalette.DarkGreenSoft,
                                    contentColor = if (isOpen) AdminPalette.Orange else AdminPalette.DarkGreen
                                )
                            }
                            Text(
                                text = "Reason: ${report.reason}",
                                style = adminTextStyle(12.5.sp, FontWeight.SemiBold, AdminPalette.DarkGreen)
                            )
                            if (report.details.isNotBlank()) {
                                Text(
                                    text = report.details,
                                    style = adminTextStyle(12.sp, FontWeight.Normal, AdminPalette.DarkGreenMuted)
                                )
                            }
                            Text(
                                text = "Reported by: ${report.reporterName.ifBlank { "Patient" }} • Reg: ${report.doctorRegNo.ifBlank { "—" }}",
                                style = adminTextStyle(11.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted)
                            )
                            if (isOpen) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onDisableReportedDoctor(report) },
                                        enabled = !isBusy,
                                        border = BorderStroke(1.dp, AdminPalette.RejectRed),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Text("Disable Doctor", style = adminTextStyle(12.sp, FontWeight.Bold, AdminPalette.RejectRed))
                                    }
                                    Button(
                                        onClick = { onMarkReportReviewed(report) },
                                        enabled = !isBusy,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AdminPalette.DarkGreen,
                                            contentColor = AdminPalette.White
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Text("Mark Reviewed", style = adminTextStyle(12.sp, FontWeight.Bold, AdminPalette.White))
                                    }
                                }
                            }
                        }
                        if (idx < doctorReports.lastIndex) {
                            HorizontalDivider(color = AdminPalette.Border, thickness = 0.8.dp)
                        }
                    }
                }
            }
        }

        // Admin Audit Logs section
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = AdminPalette.White,
            border = BorderStroke(1.dp, AdminPalette.Border),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = AdminPalette.DarkGreen
                    )
                    Text(
                        text = "Admin Audit Log (${adminLogs.size})",
                        style = adminTextStyle(15.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                    )
                }

                if (adminLogs.isEmpty()) {
                    Text(
                        text = "Every approval, rejection, and moderation action is recorded here automatically.",
                        style = adminTextStyle(12.5.sp, FontWeight.Normal, AdminPalette.DarkGreenMuted)
                    )
                } else {
                    adminLogs.take(20).forEachIndexed { idx, log ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${log.action} • ${log.partnerName.ifBlank { "Partner" }}",
                                    style = adminTextStyle(13.sp, FontWeight.Bold, AdminPalette.DarkGreen),
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${log.dateLabel} ${log.timeLabel}".trim(),
                                    style = adminTextStyle(10.5.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted)
                                )
                            }
                            Text(
                                text = "By: ${log.adminEmail.ifBlank { "Admin" }}",
                                style = adminTextStyle(11.5.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted)
                            )
                            if (log.reason.isNotBlank()) {
                                Text(
                                    text = "Reason: ${log.reason}",
                                    style = adminTextStyle(11.5.sp, FontWeight.SemiBold, AdminPalette.Orange)
                                )
                            }
                        }
                        if (idx < adminLogs.take(20).lastIndex) {
                            HorizontalDivider(color = AdminPalette.Border, thickness = 0.8.dp)
                        }
                    }
                }
            }
        }
        // Regional Footprint (existing 6 countries only)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = AdminPalette.White,
            border = BorderStroke(1.dp, AdminPalette.Border),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = AdminPalette.Orange
                    )
                    Text(
                        text = "6-Country Live Summary",
                        style = adminTextStyle(15.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                    )
                }

                CountryMode.entries.forEachIndexed { idx, country ->
                    val partnersInCountry = allPartners.filter { it.country.equals(country.code, ignoreCase = true) }
                    val approvedCount = partnersInCountry.count { it.status == PartnerStatus.APPROVED }
                    val pendingCount = partnersInCountry.count { it.status == PartnerStatus.PENDING }
                    val usersCount = allUsers.count { it.safeCountryCode.equals(country.code, ignoreCase = true) }
                    val bookingsCount = allBookings.count { it.country.equals(country.code, ignoreCase = true) }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = country.labelPrimary,
                                style = adminTextStyle(13.5.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                            )
                            Text(
                                text = "$approvedCount live • $pendingCount pending • $usersCount users",
                                style = adminTextStyle(11.5.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted)
                            )
                        }
                        AdminPillBadge(
                            text = "$bookingsCount bookings",
                            containerColor = AdminPalette.Cream,
                            contentColor = AdminPalette.DarkGreen,
                            borderColor = AdminPalette.Border
                        )
                    }
                    if (idx < CountryMode.entries.lastIndex) {
                        HorizontalDivider(color = AdminPalette.Border, thickness = 0.8.dp)
                    }
                }
            }
        }

        // Security Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = AdminPalette.White,
            border = BorderStroke(1.dp, AdminPalette.Border),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = AdminPalette.DarkGreen
                    )
                    Text(
                        text = "Security & Access Control",
                        style = adminTextStyle(15.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                    )
                }
                Text(
                    text = "Admin access is restricted to the verified administrator account configured in AdminConfig.kt and enforced on the server by Firestore Security Rules. Standard users cannot view or open this panel.",
                    style = adminTextStyle(13.sp, FontWeight.Normal, AdminPalette.DarkGreenMuted)
                )
            }
        }

        // Navigation & Session Actions
        Button(
            onClick = onExitPanel,
            colors = ButtonDefaults.buttonColors(
                containerColor = AdminPalette.DarkGreen,
                contentColor = AdminPalette.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("admin_more_return_app_button")
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Back to VelaCare App", style = adminTextStyle(14.sp, FontWeight.Bold, AdminPalette.White))
        }

        OutlinedButton(
            onClick = onSignOut,
            border = BorderStroke(1.2.dp, AdminPalette.Border),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = AdminPalette.White,
                contentColor = AdminPalette.DarkGreen
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("admin_more_signout_button")
        ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Sign Out", style = adminTextStyle(14.sp, FontWeight.Bold, AdminPalette.DarkGreen))
        }
    }
}

@Composable
private fun AdminEmptyCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    message: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AdminPalette.White,
        border = BorderStroke(1.dp, AdminPalette.Border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = AdminPalette.Cream,
                border = BorderStroke(1.dp, AdminPalette.Border),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = AdminPalette.DarkGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Text(
                text = title,
                style = adminTextStyle(15.sp, FontWeight.Bold, AdminPalette.DarkGreen)
            )
            Text(
                text = message,
                style = adminTextStyle(
                    12.5.sp,
                    FontWeight.Normal,
                    AdminPalette.DarkGreenMuted,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            )
        }
    }
}
