package com.example.ui.sahayam

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.SahayamFamilyMember
import com.example.data.SahayamUserProfile
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.rememberProfilePhotoPicker
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import java.util.UUID

private val PROFILE_LANGUAGES = listOf("Telugu", "English", "Hindi", "Tamil", "Kannada")

/**
 * Screen 6 — Corporate Premium Profile & Family Hub.
 * Photo picker, Name/Age/Mobile/Blood Group/Weight/Height, Language switcher, Family Members, Settings, Help, Logout.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SahayamProfileScreen(
    user: SahayamUserProfile,
    profilePhotoPath: String?,
    familyMembers: List<SahayamFamilyMember>,
    onUpdatePhoto: (String) -> Unit,
    onUpdateUser: (SahayamUserProfile) -> Unit,
    onSaveFamilyMembers: (List<SahayamFamilyMember>) -> Unit,
    onOpenEmergencyCard: () -> Unit,
    onOpenFamilyShare: () -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val openPhotoPicker = rememberProfilePhotoPicker(onPhotoSaved = onUpdatePhoto)

    var showEditHealth by remember { mutableStateOf(false) }
    var showAddFamily by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag("sahayam_profile_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BilingualLabel(
            te = "నా ప్రొఫైల్",
            en = "Profile, Family & Preferences",
            teSize = 25.sp,
            enSize = 13.sp
        )

        // User Hero Card
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileAvatar(
                    photoPath = profilePhotoPath,
                    size = 92.dp,
                    borderColor = EmPalette.Primary,
                    borderWidth = 3.dp,
                    showCameraBadge = true,
                    contentDescription = user.name,
                    onClick = openPhotoPicker,
                    modifier = Modifier.testTag("profile_photo_button")
                )
                Text(
                    text = user.name,
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = EmPalette.Ink
                )
                Text(
                    text = "${user.fullNumber}  •  ${user.role}",
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.5.sp,
                    color = EmPalette.Muted
                )
                EmeraldStatusPill(label = "Age ${user.age} yrs")
            }
        }

        // Vitals Summary: Blood Group | Weight | Height
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BilingualLabel(te = "ఆరోగ్య వివరాలు", en = "Basic Health Metrics", teSize = 17.sp, enSize = 12.sp)
                    TextButton(onClick = { showEditHealth = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Rounded.Edit, null, tint = EmPalette.Primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", color = EmPalette.Primary, fontWeight = FontWeight.Bold)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricBox("బ్లడ్ గ్రూప్", "Blood", user.bloodGroup, Modifier.weight(1f))
                    MetricBox("బరువు", "Weight", "${user.weightKg} kg", Modifier.weight(1f))
                    MetricBox("ఎత్తు", "Height", "${user.heightCm} cm", Modifier.weight(1f))
                }
            }
        }

        // Language Switcher: Telugu, English, Hindi, Tamil, Kannada
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BilingualLabel(te = "భాష మార్చండి", en = "App Language", teSize = 17.sp, enSize = 12.sp)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PROFILE_LANGUAGES.forEach { lang ->
                        val active = user.language.equals(lang, ignoreCase = true)
                        Surface(
                            onClick = {
                                onUpdateUser(user.copy(language = lang))
                                Toast.makeText(context, "భాష మార్చబడింది: $lang", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) EmPalette.Primary else EmPalette.MintBg,
                            border = BorderStroke(1.dp, if (active) EmPalette.Primary else EmPalette.Border),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                                Text(
                                    text = lang,
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (active) EmPalette.White else EmPalette.Deep
                                )
                            }
                        }
                    }
                }
            }
        }

        // Family Members Section
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BilingualLabel(te = "కుటుంబ సభ్యులు", en = "Family Contacts", teSize = 17.sp, enSize = 12.sp)
                    Surface(
                        onClick = { showAddFamily = true },
                        shape = RoundedCornerShape(10.dp),
                        color = EmPalette.Mint,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Add, null, tint = EmPalette.Deep, modifier = Modifier.size(18.dp))
                            Text("Add", color = EmPalette.Deep, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        }
                    }
                }

                if (familyMembers.isEmpty()) {
                    Text(
                        text = "కుటుంబ సభ్యులను చేర్చడానికి + Add నొక్కండి.",
                        fontFamily = NotoTeluguFont,
                        fontSize = 14.sp,
                        color = EmPalette.Muted
                    )
                } else {
                    familyMembers.forEach { member ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(EmPalette.MintBg, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.name, fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = EmPalette.Ink)
                                Text("${member.relation} • ${member.phone}", fontFamily = NotoTeluguFont, fontSize = 12.5.sp, color = EmPalette.Muted)
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        val clean = member.phone.filter { it.isDigit() || it == '+' }
                                        if (clean.isNotBlank()) {
                                            runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))) }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Rounded.Call, "Call", tint = EmPalette.Primary)
                                }
                                IconButton(
                                    onClick = {
                                        onSaveFamilyMembers(familyMembers.filterNot { it.id == member.id })
                                    }
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = EmPalette.Muted)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Emergency Card | Family Share | Settings | Help | Logout
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                ProfileRow(Icons.Rounded.Badge, "అత్యవసర కార్డు", "Emergency Card", onOpenEmergencyCard)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                ProfileRow(Icons.Rounded.Groups, "కుటుంబం షేర్ కోడ్", "Family Share Code", onOpenFamilyShare)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                ProfileRow(Icons.Rounded.Settings, "సెట్టింగ్స్", "App Settings", onOpenSettings)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                ProfileRow(Icons.AutoMirrored.Rounded.HelpOutline, "సహాయం", "Help & 108 Emergency", { showHelpDialog = true })
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                ProfileRow(Icons.AutoMirrored.Rounded.Logout, "లాగౌట్", "Logout", { showLogoutConfirm = true }, isDanger = true)
            }
        }

        Spacer(modifier = Modifier.height(104.dp))
    }

    if (showEditHealth) {
        EditHealthDialog(
            user = user,
            onDismiss = { showEditHealth = false },
            onSave = { name, age, bg, wt, ht ->
                onUpdateUser(user.copy(name = name, age = age, bloodGroup = bg, weightKg = wt, heightCm = ht))
                showEditHealth = false
            }
        )
    }

    if (showAddFamily) {
        AddFamilyDialog(
            onDismiss = { showAddFamily = false },
            onAdd = { name, relation, phone ->
                onSaveFamilyMembers(
                    familyMembers + SahayamFamilyMember(
                        id = UUID.randomUUID().toString(),
                        name = name,
                        relation = relation,
                        phone = phone
                    )
                )
                showAddFamily = false
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = EmPalette.White,
            title = { BilingualLabel(te = "సహాయం", en = "Help & Emergency Support") },
            text = {
                Text(
                    text = "• మీ డేటా అంతా ఈ ఫోన్‌లోనే ఆఫ్‌లైన్‌లో భద్రపరచబడుతుంది.\n• అత్యవసర పరిస్థితిలో 108 కి కాల్ చేయండి.\n• వాయిస్ ఐకాన్ నొక్కితే తెలుగులో వినవచ్చు.",
                    fontFamily = NotoTeluguFont,
                    fontSize = 15.sp,
                    color = EmPalette.Ink,
                    lineHeight = 22.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:108"))) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Primary)
                ) {
                    Text("Call 108")
                }
            },
            dismissButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("OK", color = EmPalette.Muted) }
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = EmPalette.White,
            title = { BilingualLabel(te = "లాగౌట్ చేయాలా?", en = "Confirm Logout") },
            text = {
                Text(
                    text = "మీ ఆరోగ్య రీడింగ్స్ ఫోన్‌లోనే సురక్షితంగా ఉంటాయి. మళ్ళీ మొబైల్ నంబర్‌తో లాగిన్ అవ్వవచ్చు.",
                    fontFamily = NotoTeluguFont,
                    fontSize = 15.sp,
                    color = EmPalette.Ink
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.AlertRed)
                ) {
                    Text("Logout")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showLogoutConfirm = false }) {
                    Text("Cancel", color = EmPalette.Ink)
                }
            }
        )
    }
}

@Composable
private fun MetricBox(te: String, en: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(EmPalette.MintBg, RoundedCornerShape(14.dp))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontFamily = JakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = EmPalette.Deep)
        Text(te, fontFamily = NotoTeluguFont, fontSize = 11.5.sp, color = EmPalette.Ink)
        Text(en, fontFamily = JakartaFont, fontSize = 10.5.sp, color = EmPalette.Muted)
    }
}

@Composable
private fun ProfileRow(icon: ImageVector, te: String, en: String, onClick: () -> Unit, isDanger: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = CircleShape, color = if (isDanger) EmPalette.AlertTint else EmPalette.Mint, modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = if (isDanger) EmPalette.AlertRed else EmPalette.Deep, modifier = Modifier.size(20.dp))
                }
            }
            BilingualLabel(te = te, en = en, teSize = 16.sp, enSize = 11.5.sp, teColor = if (isDanger) EmPalette.AlertRed else EmPalette.Ink)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = EmPalette.Muted)
    }
}

@Composable
private fun EditHealthDialog(
    user: SahayamUserProfile,
    onDismiss: () -> Unit,
    onSave: (name: String, age: String, bg: String, wt: String, ht: String) -> Unit
) {
    var name by remember { mutableStateOf(user.name) }
    var age by remember { mutableStateOf(user.age) }
    var bg by remember { mutableStateOf(user.bloodGroup) }
    var wt by remember { mutableStateOf(user.weightKg) }
    var ht by remember { mutableStateOf(user.heightCm) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = EmPalette.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BilingualLabel(te = "ప్రొఫైల్ & ఆరోగ్య వివరాలు", en = "Update Profile & Health Metrics")
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text("Name / పేరు") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Age / వయసు") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bg,
                        onValueChange = { bg = it.take(5) },
                        label = { Text("Blood (O+)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = wt,
                        onValueChange = { wt = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Weight (kg)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ht,
                        onValueChange = { ht = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Height (cm)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Cancel", color = EmPalette.Muted) }
                    Button(
                        onClick = {
                            onSave(
                                name.trim().ifBlank { user.name },
                                age.ifBlank { user.age },
                                bg.trim().ifBlank { "O+" },
                                wt.ifBlank { "68" },
                                ht.ifBlank { "165" }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Primary),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("Save") }
                }
            }
        }
    }
}

@Composable
private fun AddFamilyDialog(onDismiss: () -> Unit, onAdd: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("Son / కొడుకు") }
    var phone by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = EmPalette.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BilingualLabel(te = "కుటుంబ సభ్యుడిని చేర్చండి", en = "Add Family Member")
                OutlinedTextField(value = name, onValueChange = { name = it.take(30) }, label = { Text("Name / పేరు") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = relation, onValueChange = { relation = it.take(24) }, label = { Text("Relation / బంధుత్వం") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it.filter { c -> c.isDigit() || c == '+' }.take(14) }, label = { Text("Phone / ఫోన్") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border), modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel", color = EmPalette.Muted) }
                    Button(
                        onClick = { if (name.isNotBlank() && phone.length >= 8) onAdd(name.trim(), relation.trim(), phone.trim()) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Primary),
                        modifier = Modifier.weight(1f)
                    ) { Text("Add") }
                }
            }
        }
    }
}
