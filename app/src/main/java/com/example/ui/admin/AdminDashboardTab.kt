package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.AdminPartnerItem
import com.example.firebase.BookingStats
import com.example.firebase.MonthlyCountryRevenue
import com.example.ui.partner.PartnerAvatarCircle

@Composable
fun AdminDashboardTab(
    totalUsers: Int,
    totalDoctors: Int,
    totalStores: Int,
    totalLabs: Int,
    bookingStats: BookingStats,
    monthlyRevenue: List<MonthlyCountryRevenue>,
    pendingPartners: List<AdminPartnerItem>,
    selectedCountryLabel: String,
    isBusy: Boolean,
    onViewAllPending: () -> Unit,
    onApprove: (AdminPartnerItem) -> Unit,
    onRequestReject: (AdminPartnerItem) -> Unit,
    onViewDetails: (AdminPartnerItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 4 real Firestore count cards (2x2 grid)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AdminCountCard(
                title = "Total Users",
                count = totalUsers,
                icon = Icons.Rounded.Groups,
                iconBg = AdminPalette.DarkGreenSoft,
                iconTint = AdminPalette.DarkGreen,
                modifier = Modifier.weight(1f)
            )
            AdminCountCard(
                title = "Doctors",
                count = totalDoctors,
                icon = Icons.Rounded.MedicalServices,
                iconBg = AdminPalette.OrangeSoft,
                iconTint = AdminPalette.Orange,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AdminCountCard(
                title = "Medical Stores",
                count = totalStores,
                icon = Icons.Rounded.LocalPharmacy,
                iconBg = AdminPalette.OrangeSoft,
                iconTint = AdminPalette.Orange,
                modifier = Modifier.weight(1f)
            )
            AdminCountCard(
                title = "Diagnostic Centers",
                count = totalLabs,
                icon = Icons.Rounded.Biotech,
                iconBg = AdminPalette.DarkGreenSoft,
                iconTint = AdminPalette.DarkGreen,
                modifier = Modifier.weight(1f)
            )
        }

        // Total Bookings card (Today / Upcoming / Completed)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = AdminPalette.White,
            border = BorderStroke(1.dp, AdminPalette.Border),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AdminPalette.DarkGreenSoft,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = AdminPalette.DarkGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Total Bookings",
                                style = adminTextStyle(14.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                            )
                            Text(
                                text = selectedCountryLabel,
                                style = adminTextStyle(11.5.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted)
                            )
                        }
                    }
                    Text(
                        text = "${bookingStats.total}",
                        style = adminTextStyle(26.sp, FontWeight.ExtraBold, AdminPalette.DarkGreen)
                    )
                }

                HorizontalDivider(color = AdminPalette.Border)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BookingMiniStat("Today", bookingStats.today, AdminPalette.Orange, Modifier.weight(1f))
                    BookingMiniStat("Upcoming", bookingStats.upcoming, AdminPalette.DarkGreen, Modifier.weight(1f))
                    BookingMiniStat("Completed", bookingStats.completed, AdminPalette.DarkGreen, Modifier.weight(1f))
                }
            }
        }

        // Total Revenue This Month (country-wise separate; currencies NEVER mixed)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = AdminPalette.DarkGreen,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AdminPalette.WhiteSoft,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = AdminPalette.Orange,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Total Revenue This Month",
                            style = adminTextStyle(14.5.sp, FontWeight.Bold, AdminPalette.White)
                        )
                        Text(
                            text = "Separated by country • No mixed currencies",
                            style = adminTextStyle(11.5.sp, FontWeight.Medium, AdminPalette.WhiteMuted)
                        )
                    }
                }

                if (monthlyRevenue.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AdminPalette.WhiteSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedCountryLabel,
                                style = adminTextStyle(13.sp, FontWeight.Medium, AdminPalette.Cream)
                            )
                            Text(
                                text = "0",
                                style = adminTextStyle(16.sp, FontWeight.ExtraBold, AdminPalette.White)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        monthlyRevenue.forEach { rev ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AdminPalette.WhiteSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = rev.countryLabel,
                                            style = adminTextStyle(13.5.sp, FontWeight.Bold, AdminPalette.Cream)
                                        )
                                        Text(
                                            text = "${rev.bookingCount} booking${if (rev.bookingCount == 1) "" else "s"}",
                                            style = adminTextStyle(11.sp, FontWeight.Medium, AdminPalette.WhiteMuted)
                                        )
                                    }
                                    Text(
                                        text = rev.formattedAmount,
                                        style = adminTextStyle(18.sp, FontWeight.ExtraBold, AdminPalette.White)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pending Partner Approvals Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Pending Partner Approvals",
                    style = adminTextStyle(16.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                )
                Surface(
                    shape = CircleShape,
                    color = AdminPalette.Orange
                ) {
                    Text(
                        text = "${pendingPartners.size}",
                        style = adminTextStyle(11.5.sp, FontWeight.Bold, AdminPalette.White),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            TextButton(
                onClick = onViewAllPending,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_view_all_pending_button")
            ) {
                Text(
                    text = "View All",
                    style = adminTextStyle(13.sp, FontWeight.Bold, AdminPalette.Orange)
                )
            }
        }

        if (pendingPartners.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AdminPalette.White,
                border = BorderStroke(1.dp, AdminPalette.Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "No Pending Approvals",
                        style = adminTextStyle(14.5.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                    )
                    Text(
                        text = "New partner registrations for $selectedCountryLabel will appear here for review.",
                        style = adminTextStyle(
                            12.5.sp,
                            FontWeight.Normal,
                            AdminPalette.DarkGreenMuted,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    )
                }
            }
        } else {
            pendingPartners.forEach { partner ->
                PendingPartnerApprovalCard(
                    partner = partner,
                    isBusy = isBusy,
                    onApprove = { onApprove(partner) },
                    onRequestReject = { onRequestReject(partner) },
                    onViewDetails = { onViewDetails(partner) }
                )
            }
        }
    }
}

@Composable
private fun AdminCountCard(
    title: String,
    count: Int,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AdminPalette.White,
        border = BorderStroke(1.dp, AdminPalette.Border),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = iconBg,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = "$count",
                    style = adminTextStyle(26.sp, FontWeight.ExtraBold, AdminPalette.DarkGreen)
                )
            }
            Text(
                text = title,
                style = adminTextStyle(12.5.sp, FontWeight.SemiBold, AdminPalette.DarkGreenMuted),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BookingMiniStat(
    label: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = AdminPalette.Cream,
        border = BorderStroke(1.dp, AdminPalette.Border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "$count",
                style = adminTextStyle(20.sp, FontWeight.ExtraBold, accent)
            )
            Text(
                text = label,
                style = adminTextStyle(11.5.sp, FontWeight.SemiBold, AdminPalette.DarkGreenMuted),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PendingPartnerApprovalCard(
    partner: AdminPartnerItem,
    isBusy: Boolean,
    onApprove: () -> Unit,
    onRequestReject: () -> Unit,
    onViewDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AdminPalette.White,
        border = BorderStroke(1.dp, AdminPalette.Border),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PartnerAvatarCircle(
                    name = partner.displayName,
                    photoUrl = partner.profilePhotoUrl,
                    size = 48.dp,
                    containerColor = AdminPalette.DarkGreen,
                    contentColor = AdminPalette.White,
                    borderColor = AdminPalette.Border
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = partner.displayName,
                        style = adminTextStyle(15.5.sp, FontWeight.Bold, AdminPalette.DarkGreen),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    PartnerTypeBadge(partner.partnerType)
                }
                Text(
                    text = partner.appliedDateFormatted,
                    style = adminTextStyle(11.5.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "${partner.countryMode.labelPrimary} • ${partner.city.ifBlank { "—" }}",
                    style = adminTextStyle(13.sp, FontWeight.Medium, AdminPalette.DarkGreen)
                )
                Text(
                    text = "License / Reg: ${partner.licenseOrRegNo.ifBlank { "—" }}",
                    style = adminTextStyle(12.5.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(color = AdminPalette.Border)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onApprove,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AdminPalette.DarkGreen,
                        contentColor = AdminPalette.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("admin_approve_${partner.docId}")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Approve", style = adminTextStyle(13.sp, FontWeight.Bold, AdminPalette.White))
                }

                OutlinedButton(
                    onClick = onRequestReject,
                    enabled = !isBusy,
                    border = BorderStroke(1.2.dp, AdminPalette.RejectRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AdminPalette.RejectRed),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("admin_reject_${partner.docId}")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reject", style = adminTextStyle(13.sp, FontWeight.Bold, AdminPalette.RejectRed))
                }

                Surface(
                    onClick = onViewDetails,
                    shape = RoundedCornerShape(10.dp),
                    color = AdminPalette.Cream,
                    border = BorderStroke(1.dp, AdminPalette.Border),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("admin_view_details_${partner.docId}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = "View details for ${partner.displayName}",
                            tint = AdminPalette.DarkGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
