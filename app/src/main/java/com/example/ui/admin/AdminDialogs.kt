package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.firebase.AdminPartnerItem
import com.example.firebase.PARTNER_REJECTION_REASONS
import com.example.firebase.PartnerStatus
import com.example.firebase.formatPartnerAmount
import com.example.ui.partner.PartnerAvatarCircle

@Composable
fun PartnerFullDetailsDialog(
    partner: AdminPartnerItem,
    isBusy: Boolean,
    onApprove: () -> Unit,
    onRequestReject: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AdminPalette.White,
            border = BorderStroke(1.dp, AdminPalette.Border),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header strip
                Surface(color = AdminPalette.DarkGreen, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PartnerAvatarCircle(
                            name = partner.displayName,
                            photoUrl = partner.profilePhotoUrl,
                            size = 56.dp,
                            containerColor = AdminPalette.Cream,
                            contentColor = AdminPalette.DarkGreen,
                            borderColor = AdminPalette.Orange
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = partner.displayName,
                                style = adminTextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AdminPalette.White
                                )
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AdminPillBadge(
                                    text = partner.typeLabel,
                                    containerColor = AdminPalette.Orange,
                                    contentColor = AdminPalette.White
                                )
                                AdminPillBadge(
                                    text = partner.status.rawValue,
                                    containerColor = AdminPalette.WhiteSoft,
                                    contentColor = AdminPalette.Cream
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("admin_details_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close details",
                                tint = AdminPalette.White
                            )
                        }
                    }
                }

                // Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Contact & Location
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AdminPalette.Cream,
                        border = BorderStroke(1.dp, AdminPalette.Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Contact & Location",
                                style = adminTextStyle(13.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                            )
                            DetailIconRow(Icons.Rounded.Call, partner.mobile.ifBlank { "—" })
                            DetailIconRow(Icons.Rounded.Email, partner.email.ifBlank { "—" })
                            DetailIconRow(
                                Icons.Rounded.LocationOn,
                                "${partner.address.ifBlank { "—" }}, ${partner.city.ifBlank { "—" }} • ${partner.countryMode.labelPrimary}"
                            )
                            if (partner.applicationId.isNotBlank()) {
                                DetailKeyValue("Application ID", partner.applicationId)
                            }
                            DetailKeyValue("Applied Date", partner.appliedDateFormatted)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AdminPillBadge(
                                    text = if (partner.mobileVerified) "Mobile Verified ✓" else "Mobile Unverified",
                                    containerColor = if (partner.mobileVerified) AdminPalette.DarkGreenSoft else AdminPalette.OrangeSoft,
                                    contentColor = if (partner.mobileVerified) AdminPalette.DarkGreen else AdminPalette.Orange,
                                    borderColor = AdminPalette.Border
                                )
                                AdminPillBadge(
                                    text = if (partner.emailVerified) "Email Verified ✓" else "Email Unverified",
                                    containerColor = if (partner.emailVerified) AdminPalette.DarkGreenSoft else AdminPalette.OrangeSoft,
                                    contentColor = if (partner.emailVerified) AdminPalette.DarkGreen else AdminPalette.Orange,
                                    borderColor = AdminPalette.Border
                                )
                            }
                            if (partner.licenseDocumentUrl.startsWith("https://")) {
                                val ctx = LocalContext.current
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(partner.licenseDocumentUrl)))
                                        }
                                    },
                                    border = BorderStroke(1.2.dp, AdminPalette.DarkGreen),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_view_license_doc_button")
                                ) {
                                    Icon(Icons.Rounded.Description, contentDescription = null, tint = AdminPalette.DarkGreen, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("View License Document", style = adminTextStyle(13.sp, FontWeight.Bold, AdminPalette.DarkGreen))
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = AdminPalette.DarkGreen, modifier = Modifier.size(15.dp))
                                }
                            }
                            if (partner.status == PartnerStatus.REJECTED && partner.rejectionReason.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = AdminPalette.OrangeSoft,
                                    border = BorderStroke(1.dp, AdminPalette.Orange),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = AdminPalette.Orange, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "Rejected: ${partner.rejectionReason}",
                                            style = adminTextStyle(12.5.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // License, Timings & Fees
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AdminPalette.Cream,
                        border = BorderStroke(1.dp, AdminPalette.Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Registration, Timings & Pricing",
                                style = adminTextStyle(13.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                            )
                            partner.detailRows.forEachIndexed { idx, (label, value) ->
                                DetailKeyValue(label, value)
                                if (idx < partner.detailRows.lastIndex) {
                                    HorizontalDivider(color = AdminPalette.Border, thickness = 0.7.dp)
                                }
                            }
                        }
                    }

                    // Lab tests price list if applicable
                    if (partner.tests.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = AdminPalette.Cream,
                            border = BorderStroke(1.dp, AdminPalette.Border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Diagnostic Tests (${partner.tests.size})",
                                    style = adminTextStyle(13.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                                )
                                partner.tests.forEachIndexed { idx, test ->
                                    DetailKeyValue(
                                        test.name,
                                        formatPartnerAmount(partner.country, test.price)
                                    )
                                    if (idx < partner.tests.lastIndex) {
                                        HorizontalDivider(color = AdminPalette.Border, thickness = 0.7.dp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Actions footer
                HorizontalDivider(color = AdminPalette.Border)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (partner.status) {
                        PartnerStatus.PENDING -> {
                            OutlinedButton(
                                onClick = onRequestReject,
                                enabled = !isBusy,
                                border = BorderStroke(1.2.dp, AdminPalette.RejectRed),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AdminPalette.RejectRed),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_details_reject_button")
                            ) {
                                Text(
                                    "Reject",
                                    style = adminTextStyle(14.sp, FontWeight.Bold, AdminPalette.RejectRed)
                                )
                            }
                            Button(
                                onClick = onApprove,
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AdminPalette.DarkGreen,
                                    contentColor = AdminPalette.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_details_approve_button")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Approve",
                                    style = adminTextStyle(14.sp, FontWeight.Bold, AdminPalette.White)
                                )
                            }
                        }

                        PartnerStatus.APPROVED -> {
                            OutlinedButton(
                                onClick = { onToggleEnabled(false) },
                                enabled = !isBusy,
                                border = BorderStroke(1.2.dp, AdminPalette.RejectRed),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AdminPalette.RejectRed),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_details_disable_button")
                            ) {
                                Text(
                                    "Disable Partner",
                                    style = adminTextStyle(14.sp, FontWeight.Bold, AdminPalette.RejectRed)
                                )
                            }
                        }

                        PartnerStatus.DISABLED, PartnerStatus.REJECTED -> {
                            Button(
                                onClick = { onToggleEnabled(true) },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AdminPalette.DarkGreen,
                                    contentColor = AdminPalette.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_details_enable_button")
                            ) {
                                Text(
                                    if (partner.status == PartnerStatus.REJECTED) "Re-Approve" else "Enable Partner",
                                    style = adminTextStyle(14.sp, FontWeight.Bold, AdminPalette.White)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailIconRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AdminPalette.Orange,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Text(
            text = text,
            style = adminTextStyle(13.sp, FontWeight.Medium, AdminPalette.DarkGreen)
        )
    }
}

@Composable
private fun DetailKeyValue(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = adminTextStyle(12.5.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted),
            modifier = Modifier.weight(0.46f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = adminTextStyle(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = AdminPalette.DarkGreen,
                textAlign = androidx.compose.ui.text.style.TextAlign.End
            ),
            modifier = Modifier.weight(0.54f)
        )
    }
}

@Composable
fun ApproveChecklistDialog(
    partnerName: String,
    partnerTypeLabel: String,
    isBusy: Boolean,
    onConfirmApprove: () -> Unit,
    onDismiss: () -> Unit
) {
    var checkLicenseClear by remember { mutableStateOf(false) }
    var checkLicenseMatches by remember { mutableStateOf(false) }
    var checkPhotoMatches by remember { mutableStateOf(false) }
    var checkNameMatches by remember { mutableStateOf(false) }
    val allChecked = checkLicenseClear && checkLicenseMatches && checkPhotoMatches && checkNameMatches

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AdminPalette.White,
        title = {
            Text(
                text = "Verify & Approve $partnerTypeLabel",
                style = adminTextStyle(18.sp, FontWeight.Bold, AdminPalette.DarkGreen)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Confirm all 4 security checks for $partnerName before approving:",
                    style = adminTextStyle(13.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted)
                )
                ChecklistRow("License photo is clear", checkLicenseClear, { checkLicenseClear = it }, "admin_check_license_clear")
                ChecklistRow("License number matches document", checkLicenseMatches, { checkLicenseMatches = it }, "admin_check_license_match")
                ChecklistRow("Profile photo matches document photo", checkPhotoMatches, { checkPhotoMatches = it }, "admin_check_photo_match")
                ChecklistRow("Name is the same everywhere", checkNameMatches, { checkNameMatches = it }, "admin_check_name_match")
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmApprove,
                enabled = !isBusy && allChecked,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AdminPalette.DarkGreen,
                    contentColor = AdminPalette.White,
                    disabledContainerColor = AdminPalette.DarkGreen.copy(alpha = 0.3f),
                    disabledContentColor = AdminPalette.White.copy(alpha = 0.8f)
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_confirm_approve_button")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Approve", style = adminTextStyle(14.sp, FontWeight.Bold, AdminPalette.White))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel", style = adminTextStyle(14.sp, FontWeight.SemiBold, AdminPalette.DarkGreen))
            }
        }
    )
}

@Composable
private fun ChecklistRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = AdminPalette.DarkGreen,
                uncheckedColor = AdminPalette.Orange,
                checkmarkColor = AdminPalette.White
            ),
            modifier = Modifier.testTag(testTag)
        )
        Text(
            text = label,
            style = adminTextStyle(13.sp, FontWeight.SemiBold, AdminPalette.DarkGreen),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun RejectConfirmDialog(
    partnerName: String,
    partnerTypeLabel: String,
    isBusy: Boolean,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedReason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AdminPalette.White,
        title = {
            Text(
                text = "Reject $partnerTypeLabel?",
                style = adminTextStyle(18.sp, FontWeight.Bold, AdminPalette.DarkGreen)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Select a compulsory reason for rejecting $partnerName:",
                    style = adminTextStyle(13.sp, FontWeight.Medium, AdminPalette.DarkGreenMuted)
                )
                PARTNER_REJECTION_REASONS.forEach { reason ->
                    val isSelected = selectedReason == reason
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { selectedReason = reason },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedReason = reason },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = AdminPalette.RejectRed,
                                unselectedColor = AdminPalette.DarkGreenMuted
                            )
                        )
                        Text(
                            text = reason,
                            style = adminTextStyle(
                                13.5.sp,
                                if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                AdminPalette.DarkGreen
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedReason) },
                enabled = !isBusy && selectedReason.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AdminPalette.RejectRed,
                    contentColor = AdminPalette.White,
                    disabledContainerColor = AdminPalette.RejectRed.copy(alpha = 0.3f),
                    disabledContentColor = AdminPalette.White.copy(alpha = 0.8f)
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_confirm_reject_button")
            ) {
                Text("Reject", style = adminTextStyle(14.sp, FontWeight.Bold, AdminPalette.White))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_cancel_reject_button")
            ) {
                Text("Cancel", style = adminTextStyle(14.sp, FontWeight.SemiBold, AdminPalette.DarkGreen))
            }
        }
    )
}

@Composable
fun PendingNotificationsDialog(
    pendingDoctors: Int,
    pendingStores: Int,
    pendingLabs: Int,
    openReports: Int = 0,
    onViewPartners: () -> Unit,
    onDismiss: () -> Unit
) {
    val total = pendingDoctors + pendingStores + pendingLabs
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AdminPalette.White,
        icon = {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = AdminPalette.Orange
            )
        },
        title = {
            Text(
                text = if (total == 0) "All Caught Up" else "$total Pending Approvals",
                style = adminTextStyle(18.sp, FontWeight.Bold, AdminPalette.DarkGreen)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (total == 0) {
                        "No partner applications are waiting for review right now."
                    } else {
                        "The following partner applications are waiting for verification:"
                    },
                    style = adminTextStyle(13.5.sp, FontWeight.Normal, AdminPalette.DarkGreenMuted)
                )
                DetailKeyValue("Doctors", "$pendingDoctors")
                DetailKeyValue("Medical Stores", "$pendingStores")
                DetailKeyValue("Diagnostic Centers", "$pendingLabs")
                if (openReports > 0) {
                    HorizontalDivider(color = AdminPalette.Border)
                    DetailKeyValue("Open Doctor Reports", "$openReports")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onViewPartners()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AdminPalette.DarkGreen,
                    contentColor = AdminPalette.White
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_notifications_review_button")
            ) {
                Text("Review Partners", style = adminTextStyle(13.5.sp, FontWeight.Bold, AdminPalette.White))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Close", style = adminTextStyle(13.5.sp, FontWeight.SemiBold, AdminPalette.DarkGreen))
            }
        }
    )
}

@Composable
fun AdminProfileDialog(
    displayName: String,
    onExitPanel: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AdminPalette.White,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = AdminPalette.DarkGreen
            )
        },
        title = {
            Text(
                text = "Administrator Session",
                style = adminTextStyle(18.sp, FontWeight.Bold, AdminPalette.DarkGreen)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = displayName.ifBlank { "Verified Admin" },
                    style = adminTextStyle(15.sp, FontWeight.Bold, AdminPalette.DarkGreen)
                )
                AdminPillBadge(
                    text = "Verified Administrator Access",
                    containerColor = AdminPalette.OrangeSoft,
                    contentColor = AdminPalette.Orange,
                    borderColor = AdminPalette.OrangeBorder
                )
                Text(
                    text = "This session has live moderation access to partner approvals, bookings, and user counts protected by Firestore Security Rules.",
                    style = adminTextStyle(13.sp, FontWeight.Normal, AdminPalette.DarkGreenMuted)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onExitPanel()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AdminPalette.DarkGreen,
                    contentColor = AdminPalette.White
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_profile_back_button")
            ) {
                Text("Return to App", style = adminTextStyle(13.5.sp, FontWeight.Bold, AdminPalette.White))
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = {
                    onDismiss()
                    onSignOut()
                },
                border = BorderStroke(1.dp, AdminPalette.Border),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_profile_signout_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = AdminPalette.DarkGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Sign Out", style = adminTextStyle(13.5.sp, FontWeight.SemiBold, AdminPalette.DarkGreen))
            }
        }
    )
}
