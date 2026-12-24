package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.AdminPartnerItem
import com.example.firebase.PartnerStatus
import com.example.firebase.PartnerType
import com.example.ui.partner.PartnerAvatarCircle

@Composable
fun AdminPartnersTab(
    selectedType: PartnerType,
    onSelectType: (PartnerType) -> Unit,
    doctors: List<AdminPartnerItem>,
    stores: List<AdminPartnerItem>,
    labs: List<AdminPartnerItem>,
    isBusy: Boolean,
    onApprove: (AdminPartnerItem) -> Unit,
    onRequestReject: (AdminPartnerItem) -> Unit,
    onToggleEnabled: (AdminPartnerItem, Boolean) -> Unit,
    onViewDetails: (AdminPartnerItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeList = when (selectedType) {
        PartnerType.DOCTOR -> doctors
        PartnerType.MEDICAL_STORE -> stores
        PartnerType.DIAGNOSTIC_CENTER -> labs
    }.sortedBy {
        when (it.status) {
            PartnerStatus.PENDING -> 0
            PartnerStatus.APPROVED -> 1
            PartnerStatus.DISABLED -> 2
            PartnerStatus.REJECTED -> 3
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 3 sub-tabs: Doctors, Medical Stores, Diagnostic Centers
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = AdminPalette.White,
            border = BorderStroke(1.dp, AdminPalette.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PartnerSubTabButton(
                    label = "Doctors",
                    count = doctors.size,
                    selected = selectedType == PartnerType.DOCTOR,
                    onClick = { onSelectType(PartnerType.DOCTOR) },
                    testTag = "admin_subtab_doctors",
                    modifier = Modifier.weight(1f)
                )
                PartnerSubTabButton(
                    label = "Stores",
                    count = stores.size,
                    selected = selectedType == PartnerType.MEDICAL_STORE,
                    onClick = { onSelectType(PartnerType.MEDICAL_STORE) },
                    testTag = "admin_subtab_stores",
                    modifier = Modifier.weight(1f)
                )
                PartnerSubTabButton(
                    label = "Labs",
                    count = labs.size,
                    selected = selectedType == PartnerType.DIAGNOSTIC_CENTER,
                    onClick = { onSelectType(PartnerType.DIAGNOSTIC_CENTER) },
                    testTag = "admin_subtab_labs",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        val heading = when (selectedType) {
            PartnerType.DOCTOR -> "Doctors (${doctors.size})"
            PartnerType.MEDICAL_STORE -> "Medical Stores (${stores.size})"
            PartnerType.DIAGNOSTIC_CENTER -> "Diagnostic Centers (${labs.size})"
        }
        Text(
            text = heading,
            style = adminTextStyle(15.5.sp, FontWeight.Bold, AdminPalette.DarkGreen)
        )

        if (activeList.isEmpty()) {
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
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "No Partners Found",
                        style = adminTextStyle(15.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                    )
                    Text(
                        text = "Registered partners matching this tab and country filter will appear here.",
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
            activeList.forEach { partner ->
                AdminPartnerManageCard(
                    partner = partner,
                    isBusy = isBusy,
                    onApprove = { onApprove(partner) },
                    onRequestReject = { onRequestReject(partner) },
                    onToggleEnabled = { enabled -> onToggleEnabled(partner, enabled) },
                    onViewDetails = { onViewDetails(partner) }
                )
            }
        }
    }
}

@Composable
private fun PartnerSubTabButton(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) AdminPalette.DarkGreen else AdminPalette.White,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)) {
            Text(
                text = "$label ($count)",
                style = adminTextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) AdminPalette.White else AdminPalette.DarkGreenMuted
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminPartnerManageCard(
    partner: AdminPartnerItem,
    isBusy: Boolean,
    onApprove: () -> Unit,
    onRequestReject: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onViewDetails: () -> Unit
) {
    val isEnabled = partner.status == PartnerStatus.APPROVED
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AdminPalette.White,
        border = BorderStroke(1.dp, AdminPalette.Border),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PartnerStatusBadge(partner.status)
                        Text(
                            text = partner.countryMode.labelPrimary,
                            style = adminTextStyle(11.5.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted)
                        )
                    }
                }

                // Enable / Disable Toggle
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { checked -> onToggleEnabled(checked) },
                        enabled = !isBusy,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AdminPalette.White,
                            checkedTrackColor = AdminPalette.DarkGreen,
                            uncheckedThumbColor = AdminPalette.DarkGreen,
                            uncheckedTrackColor = AdminPalette.Cream,
                            uncheckedBorderColor = AdminPalette.Border
                        ),
                        modifier = Modifier.testTag("admin_toggle_${partner.docId}")
                    )
                    Text(
                        text = if (isEnabled) "Enabled" else "Hidden",
                        style = adminTextStyle(
                            10.5.sp,
                            FontWeight.Bold,
                            if (isEnabled) AdminPalette.DarkGreen else AdminPalette.DarkGreenMuted
                        )
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "${partner.city.ifBlank { "—" }} • ${partner.timings}",
                    style = adminTextStyle(12.5.sp, FontWeight.Medium, AdminPalette.DarkGreen)
                )
                Text(
                    text = "License / Reg: ${partner.licenseOrRegNo.ifBlank { "—" }}",
                    style = adminTextStyle(12.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = partner.feesSummary,
                    style = adminTextStyle(12.sp, FontWeight.SemiBold, AdminPalette.Orange),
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
                if (partner.status == PartnerStatus.PENDING) {
                    Button(
                        onClick = onApprove,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AdminPalette.DarkGreen,
                            contentColor = AdminPalette.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_partner_approve_${partner.docId}")
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Approve", style = adminTextStyle(12.5.sp, FontWeight.Bold, AdminPalette.White))
                    }
                    OutlinedButton(
                        onClick = onRequestReject,
                        enabled = !isBusy,
                        border = BorderStroke(1.2.dp, AdminPalette.RejectRed),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AdminPalette.RejectRed),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_partner_reject_${partner.docId}")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reject", style = adminTextStyle(12.5.sp, FontWeight.Bold, AdminPalette.RejectRed))
                    }
                } else {
                    Text(
                        text = "Applied ${partner.appliedDateFormatted}",
                        style = adminTextStyle(12.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedButton(
                    onClick = onViewDetails,
                    border = BorderStroke(1.dp, AdminPalette.Border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = AdminPalette.Cream,
                        contentColor = AdminPalette.DarkGreen
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_partner_details_${partner.docId}")
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Details", style = adminTextStyle(12.5.sp, FontWeight.Bold, AdminPalette.DarkGreen))
                }
            }
        }
    }
}
