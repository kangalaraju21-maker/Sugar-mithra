package com.example.ui.partner

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.firebase.DocumentPrepareResult
import com.example.firebase.PartnerPhotoHelper
import com.example.firebase.PartnerSecurityHelper
import com.example.firebase.buildValidatedE164
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import com.google.firebase.Firebase
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

import com.example.ui.sahayam.EmPalette

private object SecColors {
    val DarkGreen = EmPalette.Deep
    val Cream = EmPalette.MintBg
    val Orange = EmPalette.Orange
    val White = EmPalette.White
    val SoftGreen = EmPalette.Mint
    val SoftOrange = EmPalette.CardPeach
    val Border = EmPalette.Border
    val Muted = EmPalette.Muted
}

@Composable
fun PartnerMobileOtpSection(
    mobile: String,
    country: CountryMode,
    isVerified: Boolean,
    lang: AppLanguage,
    onVerifiedChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var otpSent by remember { mutableStateOf(false) }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var otpCode by remember { mutableStateOf("") }
    var isBusy by remember { mutableStateOf(false) }
    var otpError by remember { mutableStateOf<String?>(null) }

    val formattedE164 = remember(mobile, country) {
        val trimmed = mobile.trim()
        if (trimmed.startsWith("+") && trimmed.filter { it.isDigit() }.length >= 10) {
            "+" + trimmed.filter { it.isDigit() }
        } else {
            val dialDigits = country.dialCode.filter { it.isDigit() }
            buildValidatedE164(dialDigits, trimmed)
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isVerified) SecColors.SoftGreen else SecColors.Cream,
        border = BorderStroke(1.dp, if (isVerified) SecColors.DarkGreen else SecColors.Orange.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isVerified) Icons.Rounded.CheckCircle else Icons.Rounded.Sms,
                        contentDescription = null,
                        tint = if (isVerified) SecColors.DarkGreen else SecColors.Orange,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isVerified) {
                            pt(lang, "Mobile Verified via OTP", "మొబైల్ OTP ద్వారా ధృవీకరించబడింది", "मोबाइल OTP द्वारा सत्यापित", "மொபைல் OTP சரிபார்க்கப்பட்டது", "ಮೊಬೈಲ್ OTP ಪರಿಶೀಲಿಸಲಾಗಿದೆ", "Móvil verificado por OTP")
                        } else {
                            pt(lang, "Mobile OTP Verification *", "మొబైల్ OTP ధృవీకరణ *", "मोबाइल OTP सत्यापन *", "மொபைல் OTP சரிபார்ப்பு *", "ಮೊಬೈಲ್ OTP ಪರಿಶೀಲನೆ *", "Verificación móvil OTP *")
                        },
                        style = partnerTextStyle(
                            lang,
                            12.5.sp,
                            FontWeight.Bold,
                            if (isVerified) SecColors.DarkGreen else SecColors.Orange
                        )
                    )
                }

                if (!isVerified && !otpSent) {
                    OutlinedButton(
                        onClick = {
                            val e164 = formattedE164
                            if (e164 == null) {
                                otpError = pt(lang, "Enter a valid mobile number first.", "ముందుగా సరైన మొబైల్ నంబర్ నమోదు చేయండి.", "पहले मान्य मोबाइल नंबर दर्ज करें।", "முதலில் சரியான மொபைல் எண்ணை உள்ளிடவும்.", "ಮೊದಲು ಸರಿಯಾದ ಮೊಬೈಲ್ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ.", "Ingresa primero un número móvil válido.")
                                return@OutlinedButton
                            }
                            otpError = null
                            isBusy = true
                            PartnerSecurityHelper.startPartnerPhoneLinkVerification(
                                context = context,
                                e164Phone = e164,
                                resendToken = resendToken,
                                onCodeSent = { vId, token ->
                                    isBusy = false
                                    verificationId = vId
                                    resendToken = token
                                    otpSent = true
                                    Toast.makeText(
                                        context,
                                        pt(lang, "OTP sent to $e164", "$e164 కి OTP పంపబడింది", "$e164 पर OTP भेजा गया", "${e164}க்கு OTP அனுப்பப்பட்டது", "$e164 ಗೆ OTP ಕಳುಹಿಸಲಾಗಿದೆ", "OTP enviado a $e164"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                onAutoVerified = {
                                    isBusy = false
                                    otpSent = false
                                    onVerifiedChanged(true)
                                },
                                onError = { fallback ->
                                    isBusy = false
                                    if (otpError.isNullOrBlank()) otpError = fallback
                                },
                                onErrorCode = { code ->
                                    isBusy = false
                                    otpError = localizePartnerOtpError(code, lang)
                                }
                            )
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.2.dp, SecColors.DarkGreen),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SecColors.White,
                            contentColor = SecColors.DarkGreen
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("partner_send_otp_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(color = SecColors.DarkGreen, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        } else {
                            Text(
                                text = pt(lang, "Send OTP", "OTP పంపండి", "OTP भेजें", "OTP அனுப்பு", "OTP ಕಳುಹಿಸಿ", "Enviar OTP"),
                                style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, SecColors.DarkGreen),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (!isVerified && otpSent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PartnerTextField(
                        value = otpCode,
                        onValueChange = { otpCode = it.filter { ch -> ch.isDigit() }.take(6) },
                        label = pt(lang, "6-digit OTP", "6-అంకెల OTP", "6 अंकों का OTP", "6 இலக்க OTP", "6-ಅಂಕಿಯ OTP", "OTP de 6 dígitos"),
                        lang = lang,
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                        testTag = "partner_otp_code_input"
                    )
                    Button(
                        onClick = {
                            val vId = verificationId ?: return@Button
                            val e164 = formattedE164 ?: return@Button
                            isBusy = true
                            otpError = null
                            scope.launch {
                                val res = PartnerSecurityHelper.verifyPartnerPhoneOtpCode(vId, otpCode, e164)
                                isBusy = false
                                res.onSuccess {
                                    otpSent = false
                                    onVerifiedChanged(true)
                                }.onFailure { err ->
                                    otpError = err.localizedMessage ?: "Invalid OTP code."
                                }
                            }
                        },
                        enabled = !isBusy && otpCode.length == 6,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SecColors.DarkGreen,
                            contentColor = SecColors.White
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("partner_verify_otp_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(color = SecColors.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        } else {
                            Text(
                                text = pt(lang, "Verify", "ధృవీకరించు", "सत्यापित करें", "சரிபார்", "ಪರಿಶೀಲಿಸಿ", "Verificar"),
                                style = partnerTextStyle(lang, 12.5.sp, FontWeight.Bold, SecColors.White)
                            )
                        }
                    }
                }
                TextButton(
                    onClick = {
                        val e164 = formattedE164 ?: return@TextButton
                        otpError = null
                        isBusy = true
                        PartnerSecurityHelper.startPartnerPhoneLinkVerification(
                            context = context,
                            e164Phone = e164,
                            resendToken = resendToken,
                            onCodeSent = { vId, token ->
                                isBusy = false
                                verificationId = vId
                                resendToken = token
                                Toast.makeText(context, pt(lang, "OTP resent", "OTP మళ్లీ పంపబడింది", "OTP पुनः भेजा गया", "OTP மீண்டும் அனுப்பப்பட்டது", "OTP ಮರುಕಳುಹಿಸಲಾಗಿದೆ", "OTP reenviado"), Toast.LENGTH_SHORT).show()
                            },
                            onAutoVerified = {
                                isBusy = false
                                otpSent = false
                                onVerifiedChanged(true)
                            },
                            onError = { fallback ->
                                isBusy = false
                                if (otpError.isNullOrBlank()) otpError = fallback
                            },
                            onErrorCode = { code ->
                                isBusy = false
                                otpError = localizePartnerOtpError(code, lang)
                            }
                        )
                    },
                    enabled = !isBusy,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = pt(lang, "Resend OTP", "OTP మళ్లీ పంపండి", "OTP पुनः भेजें", "மீண்டும் OTP அனுப்பு", "OTP ಮರುಕಳುಹಿಸಿ", "Reenviar OTP"),
                        style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, SecColors.Orange)
                    )
                }
            }

            if (!otpError.isNullOrBlank()) {
                Text(
                    text = otpError.orEmpty(),
                    style = partnerTextStyle(lang, 11.5.sp, FontWeight.SemiBold, SecColors.Orange)
                )
            }
        }
    }
}

private fun localizePartnerOtpError(code: String, lang: AppLanguage): String = when (code) {
    "auth/play-store-integrity-unavailable" -> pt(
        lang,
        "Play Store is unavailable or outdated for SMS verification. Update Play Store on a real device or use a Firebase test number.",
        "SMS ధృవీకరణకు Play Store అందుబాటులో లేదు లేదా పాత వెర్షన్‌లో ఉంది. ఫోన్‌లో Play Store అప్‌డేట్ చేయండి లేదా టెస్ట్ నంబర్ వాడండి.",
        "SMS सत्यापन के लिए Play Store अनुपलब्ध या पुराना है। Play Store अपडेट करें या Firebase टेस्ट नंबर उपयोग करें।",
        "SMS சரிபார்ப்புக்கு Play Store கிடைக்கவில்லை அல்லது பழையது. Play Store ஐ புதுப்பிக்கவும் அல்லது சோதனை எண்ணைப் பயன்படுத்தவும்.",
        "SMS ಪರಿಶೀಲನೆಗೆ Play Store ಲಭ್ಯವಿಲ್ಲ ಅಥವಾ ಹಳೆಯದಾಗಿದೆ. Play Store ನವೀಕರಿಸಿ ಅಥವಾ ಪರೀಕ್ಷಾ ಸಂಖ್ಯೆ ಬಳಸಿ.",
        "Play Store no está disponible o está desactualizado para verificar por SMS. Actualízalo o usa un número de prueba."
    )
    "auth/recaptcha-not-configured" -> pt(
        lang,
        "reCAPTCHA fallback is not configured in Firebase Console. Update Play Store or enable reCAPTCHA Enterprise.",
        "Firebase Console లో reCAPTCHA సెటప్ చేయలేదు. Play Store అప్‌డేట్ చేయండి లేదా reCAPTCHA Enterprise ఆన్ చేయండి.",
        "Firebase Console में reCAPTCHA सेटअप नहीं है। Play Store अपडेट करें या reCAPTCHA Enterprise सक्षम करें।",
        "Firebase Console இல் reCAPTCHA அமைக்கப்படவில்லை. Play Store புதுப்பிக்கவும் அல்லது reCAPTCHA Enterprise இயக்கவும்.",
        "Firebase Console ನಲ್ಲಿ reCAPTCHA ಕಾನ್ಫಿಗರ್ ಆಗಿಲ್ಲ. Play Store ನವೀಕರಿಸಿ ಅಥವಾ reCAPTCHA Enterprise ಸಕ್ರಿಯಗೊಳಿಸಿ.",
        "reCAPTCHA no está configurado en Firebase Console. Actualiza Play Store o activa reCAPTCHA Enterprise."
    )
    "auth/invalid-app-credential", "auth/captcha-check-failed", "auth/missing-client-identifier", "auth/app-not-authorized" -> pt(
        lang,
        "App verification failed. Please update Play Store and check SHA-1 / Play Integrity settings in Firebase Console.",
        "యాప్ ధృవీకరణ విఫలమైంది. Play Store అప్‌డేట్ చేసి Firebase Console లో SHA-1 / Play Integrity తనిఖీ చేయండి.",
        "ऐप सत्यापन विफल रहा। Play Store अपडेट करें और Firebase Console में SHA-1 / Play Integrity जांचें।",
        "பயன்பாட்டுச் சரிபார்ப்பு தோல்வியடைந்தது. Play Store புதுப்பித்து Firebase Console இல் SHA-1 / Play Integrity சரிபார்க்கவும்.",
        "ಅಪ್ಲಿಕೇಶನ್ ಪರಿಶೀಲನೆ ವಿಫಲವಾಗಿದೆ. Play Store ನವೀಕರಿಸಿ ಮತ್ತು Firebase Console ನಲ್ಲಿ SHA-1 / Play Integrity ಪರಿಶೀಲಿಸಿ.",
        "Falló la verificación de la app. Actualiza Play Store y revisa SHA-1 / Play Integrity en Firebase Console."
    )
    "auth/operation-not-allowed", "auth/billing-not-enabled", "auth/sms-region-not-enabled" -> pt(
        lang,
        "SMS OTP service is not fully enabled in Firebase Console yet.",
        "Firebase Console లో SMS OTP సేవ ఇంకా పూర్తిగా ఆన్ చేయలేదు.",
        "Firebase Console में SMS OTP सेवा अभी पूरी तरह सक्षम नहीं है।",
        "Firebase Console இல் SMS OTP சேவை இன்னும் முழுமையாக இயக்கப்படவில்லை.",
        "Firebase Console ನಲ್ಲಿ SMS OTP ಸೇವೆ ಇನ್ನೂ ಪೂರ್ಣವಾಗಿ ಸಕ್ರಿಯವಾಗಿಲ್ಲ.",
        "El servicio SMS OTP aún no está habilitado por completo en Firebase Console."
    )
    "auth/too-many-requests", "auth/quota-exceeded" -> pt(
        lang,
        "Too many OTP attempts. Please wait a while and try again.",
        "చాలా సార్లు ప్రయత్నించారు. కొద్దిసేపు ఆగి మళ్లీ ప్రయత్నించండి.",
        "बहुत अधिक प्रयास किए गए। थोड़ी देर प्रतीक्षा कर पुनः प्रयास करें।",
        "பல முறை முயற்சி செய்யப்பட்டது. சற்று காத்திருந்து மீண்டும் முயற்சிக்கவும்.",
        "ಹಲವು ಬಾರಿ ಪ್ರಯತ್ನಿಸಲಾಗಿದೆ. ಸ್ವಲ್ಪ ಸಮಯ ಕಾದು ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ.",
        "Demasiados intentos. Espera un momento e inténtalo de nuevo."
    )
    "auth/network-request-failed" -> pt(
        lang,
        "No internet connection. Check your network and try again.",
        "ఇంటర్నెట్ కనెక్షన్ లేదు. నెట్‌వర్క్ తనిఖీ చేసి మళ్లీ ప్రయత్నించండి.",
        "इंटरनेट कनेक्शन नहीं है। नेटवर्क जांचकर पुनः प्रयास करें।",
        "இணைய இணைப்பு இல்லை. நெட்வொர்க்கைச் சரிபார்த்து மீண்டும் முயற்சிக்கவும்.",
        "ಇಂಟರ್ನೆಟ್ ಸಂಪರ್ಕವಿಲ್ಲ. ನೆಟ್‌ವರ್ಕ್ ಪರಿಶೀಲಿಸಿ ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ.",
        "Sin conexión a internet. Revisa tu red e inténtalo de nuevo."
    )
    "auth/invalid-phone-number" -> pt(
        lang,
        "Invalid mobile number. Enter a valid number with country code.",
        "సరైన మొబైల్ నంబర్ కాదు. కంట్రీ కోడ్‌తో సరైన నంబర్ నమోదు చేయండి.",
        "अमान्य मोबाइल नंबर। कंट्री कोड के साथ सही नंबर दर्ज करें।",
        "தவறான மொபைல் எண். நாட்டுக் குறியீட்டுடன் சரியான எண்ணை உள்ளிடவும்.",
        "ತಪ್ಪಾದ ಮೊಬೈಲ್ ಸಂಖ್ಯೆ. ಕಂಟ್ರಿ ಕೋಡ್‌ನೊಂದಿಗೆ ಸರಿಯಾದ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ.",
        "Número móvil inválido. Ingresa un número válido con código de país."
    )
    "auth/requires-sign-in" -> pt(
        lang,
        "Please sign in with Google first.",
        "దయచేసి ముందుగా Google తో సైన్ ఇన్ చేయండి.",
        "कृपया पहले Google से साइन इन करें।",
        "முதலில் Google மூலம் உள்நுழையவும்.",
        "ದಯವಿಟ್ಟು ಮೊದಲು Google ಮೂಲಕ ಸೈನ್ ಇನ್ ಮಾಡಿ.",
        "Inicia sesión con Google primero."
    )
    else -> pt(
        lang,
        "Could not send OTP right now. Please try again on a device with updated Play Store.",
        "ప్రస్తుతం OTP పంపలేకపోయాము. అప్‌డేట్ అయిన Play Store ఉన్న ఫోన్‌లో మళ్లీ ప్రయత్నించండి.",
        "अभी OTP भेजा नहीं जा सका। कृपया अपडेटेड Play Store वाले डिवाइस पर पुनः प्रयास करें।",
        "இப்போது OTP அனுப்ப முடியவில்லை. புதுப்பிக்கப்பட்ட Play Store கொண்ட சாதனத்தில் மீண்டும் முயற்சிக்கவும்.",
        "ಈಗ OTP ಕಳುಹಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ. ನವೀಕರಿಸಿದ Play Store ಇರುವ ಸಾಧನದಲ್ಲಿ ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ.",
        "No se pudo enviar el OTP ahora. Inténtalo en un dispositivo con Play Store actualizado."
    )
}

@Composable
fun PartnerEmailVerifySection(
    email: String,
    isVerified: Boolean,
    lang: AppLanguage,
    onVerifiedChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isBusy by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    val signedInEmail = remember { runCatching { Firebase.auth.currentUser?.email.orEmpty() }.getOrDefault("") }
    val emailMatchesAccount = signedInEmail.isNotBlank() &&
        PartnerSecurityHelper.normalizeEmail(email) == PartnerSecurityHelper.normalizeEmail(signedInEmail)

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isVerified) SecColors.SoftGreen else SecColors.Cream,
        border = BorderStroke(1.dp, if (isVerified) SecColors.DarkGreen else SecColors.Orange.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isVerified) Icons.Rounded.CheckCircle else Icons.Rounded.Email,
                        contentDescription = null,
                        tint = if (isVerified) SecColors.DarkGreen else SecColors.Orange,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = if (isVerified) {
                                pt(lang, "Email Verified", "ఇమెయిల్ ధృవీకరించబడింది", "ईमेल सत्यापित", "மின்னஞ்சல் சரிபார்க்கப்பட்டது", "ಇಮೇಲ್ ಪರಿಶೀಲಿಸಲಾಗಿದೆ", "Correo verificado")
                            } else {
                                pt(lang, "Email Verification Required *", "ఇమెయిల్ ధృవీకరణ అవసరం *", "ईमेल सत्यापन आवश्यक *", "மின்னஞ்சல் சரிபார்ப்பு தேவை *", "ಇಮೇಲ್ ಪರಿಶೀಲನೆ ಅಗತ್ಯ *", "Verificación de correo requerida *")
                            },
                            style = partnerTextStyle(
                                lang,
                                12.5.sp,
                                FontWeight.Bold,
                                if (isVerified) SecColors.DarkGreen else SecColors.Orange
                            )
                        )
                        if (!isVerified && !emailMatchesAccount && signedInEmail.isNotBlank()) {
                            Text(
                                text = pt(
                                    lang,
                                    "Use your signed-in email: $signedInEmail",
                                    "లాగిన్ అయిన ఇమెయిల్ వాడండి: $signedInEmail",
                                    "साइन-इन ईमेल उपयोग करें: $signedInEmail",
                                    "உள்நுழைந்த மின்னஞ்சலைப் பயன்படுத்தவும்: $signedInEmail",
                                    "ಸೈನ್-ಇನ್ ಇಮೇಲ್ ಬಳಸಿ: $signedInEmail",
                                    "Usa tu correo conectado: $signedInEmail"
                                ),
                                style = partnerTextStyle(lang, 11.sp, FontWeight.Medium, SecColors.Muted),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (!isVerified) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (!emailMatchesAccount) {
                                emailError = pt(
                                    lang,
                                    "Email must match your signed-in Google email.",
                                    "ఇమెయిల్ మీ లాగిన్ అయిన Google ఇమెయిల్‌తో సరిపోలాలి.",
                                    "ईमेल आपके साइन-इन Google ईमेल से मेल खाना चाहिए।",
                                    "மின்னஞ்சல் உங்கள் Google மின்னஞ்சலுடன் பொருந்த வேண்டும்.",
                                    "ಇಮೇಲ್ ನಿಮ್ಮ Google ಇಮೇಲ್‌ಗೆ ಹೊಂದಿಕೆಯಾಗಬೇಕು.",
                                    "El correo debe coincidir con tu cuenta Google."
                                )
                                return@OutlinedButton
                            }
                            emailError = null
                            isBusy = true
                            scope.launch {
                                val res = PartnerSecurityHelper.sendVerificationEmail()
                                isBusy = false
                                res.onSuccess {
                                    Toast.makeText(
                                        context,
                                        pt(lang, "Verification email sent!", "వెరిఫికేషన్ ఇమెయిల్ పంపబడింది!", "सत्यापन ईमेल भेजा गया!", "சரிபார்ப்பு மின்னஞ்சல் அனுப்பப்பட்டது!", "ಪರಿಶೀಲನೆ ಇಮೇಲ್ ಕಳುಹಿಸಲಾಗಿದೆ!", "Correo de verificación enviado"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }.onFailure { err ->
                                    emailError = err.localizedMessage ?: "Failed to send verification email."
                                }
                            }
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SecColors.DarkGreen),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SecColors.White,
                            contentColor = SecColors.DarkGreen
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("partner_send_email_verify_button")
                    ) {
                        Text(
                            text = pt(lang, "Send Link", "లింక్ పంపండి", "लिंक भेजें", "இணைப்பு அனுப்பு", "ಲಿಂಕ್ ಕಳುಹಿಸಿ", "Enviar enlace"),
                            style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, SecColors.DarkGreen),
                            maxLines = 1
                        )
                    }
                    Button(
                        onClick = {
                            emailError = null
                            isBusy = true
                            scope.launch {
                                val res = PartnerSecurityHelper.refreshEmailVerification(email)
                                isBusy = false
                                res.onSuccess { ok ->
                                    onVerifiedChanged(ok)
                                    if (!ok) {
                                        emailError = pt(
                                            lang,
                                            "Not verified yet. Open the link in your email inbox.",
                                            "ఇంకా ధృవీకరించబడలేదు. మీ ఇమెయిల్‌లోని లింక్‌ను తెరవండి.",
                                            "अभी तक सत्यापित नहीं। अपने ईमेल में लिंक खोलें।",
                                            "இன்னும் சரிபார்க்கப்படவில்லை. மின்னஞ்சல் இணைப்பைத் திறக்கவும்.",
                                            "ಇನ್ನೂ ಪರಿಶೀಲಿಸಲಾಗಿಲ್ಲ. ಇಮೇಲ್ ಲಿಂಕ್ ತೆರೆಯಿರಿ.",
                                            "Aún no verificado. Abre el enlace en tu correo."
                                        )
                                    }
                                }.onFailure { err ->
                                    emailError = err.localizedMessage ?: "Could not refresh status."
                                }
                            }
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SecColors.DarkGreen,
                            contentColor = SecColors.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("partner_check_email_verify_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(color = SecColors.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        } else {
                            Text(
                                text = pt(lang, "Check Status", "స్థితి చూడండి", "जाँच करें", "சரிபார்", "ಪರಿಶೀಲಿಸಿ", "Comprobar"),
                                style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, SecColors.White),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (!emailError.isNullOrBlank()) {
                Text(
                    text = emailError.orEmpty(),
                    style = partnerTextStyle(lang, 11.5.sp, FontWeight.SemiBold, SecColors.Orange)
                )
            }
        }
    }
}

@Composable
fun PartnerLicenseDocumentCard(
    heading: String,
    selectedFileName: String?,
    docError: String?,
    lang: AppLanguage,
    onDocumentSelected: (Uri, String, String) -> Unit,
    onClearDocument: () -> Unit,
    onError: (String?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showChooser by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val tooLargeMsg = pt(
        lang,
        "Document must be less than 5 MB",
        "డాక్యుమెంట్ 5 MB కంటే తక్కువ ఉండాలి",
        "दस्तावेज़ 5 MB से कम होना चाहिए",
        "ஆவணம் 5 MB-க்கும் குறைவாக இருக்க வேண்டும்",
        "ದಾಖಲೆ 5 MB ಗಿಂತ ಕಡಿಮೆ ಇರಬೇಕು",
        "El documento debe pesar menos de 5 MB"
    )
    val invalidMsg = pt(
        lang,
        "Invalid file. Please upload PDF, JPG or PNG.",
        "చెల్లని ఫైల్. దయచేసి PDF, JPG లేదా PNG అప్‌లోడ్ చేయండి.",
        "अमान्य फ़ाइल। कृपया PDF, JPG या PNG अपलोड करें।",
        "தவறான கோப்பு. PDF, JPG அல்லது PNG பதிவேற்றவும்.",
        "ಅಮಾನ್ಯ ಫೈಲ್. PDF, JPG ಅಥವಾ PNG ಅಪ್‌ಲೋಡ್ ಮಾಡಿ.",
        "Archivo no válido. Sube PDF, JPG o PNG."
    )

    fun processUri(uri: Uri, fallbackMime: String) {
        isProcessing = true
        onError(null)
        scope.launch {
            when (val res = PartnerSecurityHelper.validateAndCopyDocument(context, uri, fallbackMime)) {
                is DocumentPrepareResult.Success -> onDocumentSelected(res.localUri, res.displayName, res.mimeType)
                DocumentPrepareResult.TooLarge -> onError(tooLargeMsg)
                DocumentPrepareResult.InvalidDocument -> onError(invalidMsg)
            }
            isProcessing = false
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) processUri(uri, "application/pdf")
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) processUri(uri, "image/jpeg")
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { ok ->
        val captured = pendingCameraUri
        pendingCameraUri = null
        if (ok && captured != null) processUri(captured, "image/jpeg")
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = PartnerPhotoHelper.createCameraCaptureUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            onError(pt(lang, "Camera permission is required.", "కెమెరా అనుమతి అవసరం.", "कैमरा अनुमति आवश्यक है।", "கேமரா அனுமதி தேவை.", "ಕ್ಯಾಮೆರಾ ಅನುಮತಿ ಅಗತ್ಯ.", "Se requiere permiso de cámara."))
        }
    }

    val hasDoc = !selectedFileName.isNullOrBlank()

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (hasDoc) SecColors.SoftGreen else SecColors.White,
            border = BorderStroke(
                width = if (hasDoc) 1.5.dp else 1.2.dp,
                color = if (hasDoc) SecColors.DarkGreen else SecColors.Orange
            ),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (hasDoc) SecColors.DarkGreen else SecColors.SoftOrange,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isProcessing) {
                            CircularProgressIndicator(
                                color = if (hasDoc) SecColors.White else SecColors.Orange,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (hasDoc) Icons.Rounded.CheckCircle else Icons.Rounded.Description,
                                contentDescription = null,
                                tint = if (hasDoc) SecColors.White else SecColors.Orange,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = heading,
                        style = partnerTextStyle(lang, 14.sp, FontWeight.Bold, SecColors.DarkGreen),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (hasDoc) {
                            selectedFileName.orEmpty()
                        } else {
                            pt(
                                lang,
                                "PDF, JPG or PNG up to 5 MB (Compulsory)",
                                "PDF, JPG లేదా PNG గరిష్టంగా 5 MB (తప్పనిసరి)",
                                "PDF, JPG या PNG अधिकतम 5 MB (अनिवार्य)",
                                "PDF, JPG அல்லது PNG 5 MB வரை (கட்டாயம்)",
                                "PDF, JPG ಅಥವಾ PNG ಗರಿಷ್ಠ 5 MB (ಕಡ್ಡಾಯ)",
                                "PDF, JPG o PNG hasta 5 MB (Obligatorio)"
                            )
                        },
                        style = partnerTextStyle(
                            lang,
                            11.5.sp,
                            if (hasDoc) FontWeight.SemiBold else FontWeight.Medium,
                            if (hasDoc) SecColors.DarkGreen else SecColors.Muted
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (hasDoc) {
                    IconButton(
                        onClick = onClearDocument,
                        modifier = Modifier.testTag("partner_remove_license_doc_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = pt(lang, "Remove document", "డాక్యుమెంట్ తొలగించు", "दस्तावेज़ हटाएं", "ஆவணத்தை நீக்கு", "ದಾಖಲೆ ತೆಗೆಯಿರಿ", "Quitar documento"),
                            tint = SecColors.Orange
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = { showChooser = true },
                        enabled = !isProcessing,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.2.dp, SecColors.DarkGreen),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SecColors.White,
                            contentColor = SecColors.DarkGreen
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("partner_upload_license_doc_button")
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = pt(lang, "Upload", "అప్‌లోడ్", "अपलोड", "பதிவேற்று", "ಅಪ್‌ಲೋಡ್", "Subir"),
                            style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, SecColors.DarkGreen),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (!docError.isNullOrBlank()) {
            Text(
                text = docError,
                style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, SecColors.Orange),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }

    if (showChooser) {
        AlertDialog(
            onDismissRequest = { showChooser = false },
            containerColor = SecColors.White,
            title = {
                Text(
                    text = heading,
                    style = partnerTextStyle(lang, 16.5.sp, FontWeight.Bold, SecColors.DarkGreen)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = {
                            showChooser = false
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                val uri = PartnerPhotoHelper.createCameraCaptureUri(context)
                                pendingCameraUri = uri
                                cameraLauncher.launch(uri)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = SecColors.Cream,
                        border = BorderStroke(1.dp, SecColors.Border),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = SecColors.DarkGreen)
                            Text(pt(lang, "Take Photo with Camera", "కెమెరాతో ఫోటో తీయండి", "कैमरे से फोटो लें", "கேமராவில் புகைப்படம் எடுக்கவும்", "ಕ್ಯಾಮೆರಾದಿಂದ ಫೋಟೋ ತೆಗೆಯಿರಿ", "Tomar foto"), style = partnerTextStyle(lang, 14.sp, FontWeight.SemiBold, SecColors.DarkGreen))
                        }
                    }

                    Surface(
                        onClick = {
                            showChooser = false
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = SecColors.Cream,
                        border = BorderStroke(1.dp, SecColors.Border),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = SecColors.Orange)
                            Text(pt(lang, "Select Image from Gallery", "గ్యాలరీ నుండి ఎంచుకోండి", "गैलरी से चुनें", "கேலரியில் இருந்து தேர்ந்தெடுக்கவும்", "ಗ್ಯಾಲರಿಯಿಂದ ಆಯ್ಕೆಮಾಡಿ", "Elegir de galería"), style = partnerTextStyle(lang, 14.sp, FontWeight.SemiBold, SecColors.DarkGreen))
                        }
                    }

                    Surface(
                        onClick = {
                            showChooser = false
                            pdfLauncher.launch(arrayOf("application/pdf", "image/*"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = SecColors.Cream,
                        border = BorderStroke(1.dp, SecColors.Border),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = SecColors.DarkGreen)
                            Text(pt(lang, "Choose PDF Document", "PDF డాక్యుమెంట్ ఎంచుకోండి", "PDF दस्तावेज़ चुनें", "PDF ஆவணத்தைத் தேர்ந்தெடுக்கவும்", "PDF ದಾಖಲೆ ಆಯ್ಕೆಮಾಡಿ", "Elegir PDF"), style = partnerTextStyle(lang, 14.sp, FontWeight.SemiBold, SecColors.DarkGreen))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showChooser = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(pt(lang, "Cancel", "రద్దు", "रद्द करें", "ரத்து செய்", "ರದ್ದುಮಾಡಿ", "Cancelar"), style = partnerTextStyle(lang, 14.sp, FontWeight.Bold, SecColors.DarkGreen))
                }
            }
        )
    }
}
