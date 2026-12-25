package com.example.firebase

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

private const val PHONE_AUTH_TAG = "PhoneAuthHelper"
private val API_KEY_PATTERN = Regex("AIza[0-9A-Za-z_\\-]{20,}")
private val WEB_AUTH_CODE_PATTERN = Regex("auth/[a-z0-9-]+")

/**
 * Returns only the configured Firebase projectId (never exposes apiKey).
 */
fun getFirebaseProjectId(): String =
    runCatching { FirebaseApp.getInstance().options.projectId.orEmpty().trim() }
        .getOrDefault("")

sealed class PhoneAuthEvent {
    data class CodeSent(
        val verificationId: String,
        val resendToken: PhoneAuthProvider.ForceResendingToken
    ) : PhoneAuthEvent()

    data class Verified(
        val uid: String,
        val phoneNumber: String?
    ) : PhoneAuthEvent()

    data class Error(
        val messageEn: String,
        val messageTe: String,
        val errorCode: String = ""
    ) : PhoneAuthEvent() {
        fun localized(isTelugu: Boolean): String = if (isTelugu) messageTe else messageEn
    }
}

data class PhoneAuthErrorText(
    val messageEn: String,
    val messageTe: String
) {
    fun localized(isTelugu: Boolean): String = if (isTelugu) messageTe else messageEn
}

class LocalizedPhoneAuthException(
    val errorText: PhoneAuthErrorText,
    cause: Throwable? = null
) : IllegalStateException(errorText.messageEn, cause)

/**
 * Formats and validates a 10-digit Indian E.164 phone number (+91XXXXXXXXXX).
 * Also supports international dial codes if needed.
 * Returns null if invalid.
 */
fun buildValidatedE164(dialCode: String, rawLocalDigits: String): String? {
    val cleanCode = dialCode.filter { it.isDigit() }
    var local = rawLocalDigits.filter { it.isDigit() }
    if (local.startsWith("0") && local.length >= 10) {
        local = local.substring(1)
    }
    if (cleanCode.isEmpty()) return null
    val isValidLength = when (cleanCode) {
        "91" -> local.length == 10 && local[0] in '6'..'9'
        "1" -> local.length == 10
        "44" -> local.length in 9..11
        "971" -> local.length in 8..10
        "61" -> local.length in 9..10
        else -> local.length in 7..12
    }
    return if (isValidLength) "+$cleanCode$local" else null
}

/**
 * Starts real Firebase Phone Authentication SMS OTP verification.
 * Supports automatic SMS retrieval/instant verification via onVerificationCompleted
 * and resending via ForceResendingToken.
 */
fun startPhoneVerification(
    context: Context,
    e164Phone: String,
    resendToken: PhoneAuthProvider.ForceResendingToken? = null,
    onEvent: (PhoneAuthEvent) -> Unit
) {
    val activity = context.findActivity()
    if (activity == null) {
        onEvent(
            PhoneAuthEvent.Error(
                messageEn = "Unable to start phone verification on this screen. Please try again.",
                messageTe = "ఈ స్క్రీన్‌లో ఫోన్ ధృవీకరణ ప్రారంభించలేకపోయాము. మళ్లీ ప్రయత్నించండి."
            )
        )
        return
    }

    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            val auth = runCatching { Firebase.auth }.getOrNull()
            if (auth == null) {
                onEvent(
                    PhoneAuthEvent.Error(
                        messageEn = "Authentication service is unavailable right now.",
                        messageTe = "Firebase Auth ప్రస్తుతం అందుబాటులో లేదు."
                    )
                )
                return
            }
            auth.signInWithCredential(credential)
                .addOnSuccessListener { result ->
                    val user = result.user
                    if (user != null && user.uid.isNotBlank()) {
                        onEvent(PhoneAuthEvent.Verified(uid = user.uid, phoneNumber = user.phoneNumber ?: e164Phone))
                    } else {
                        onEvent(
                            PhoneAuthEvent.Error(
                                messageEn = "Sign-in did not complete. Please try again.",
                                messageTe = "సైన్-ఇన్ పూర్తికాలేదు. దయచేసి మళ్లీ ప్రయత్నించండి."
                            )
                        )
                    }
                }
                .addOnFailureListener { err ->
                    val authCode = extractFirebaseAuthCode(err)
                    Log.e(PHONE_AUTH_TAG, "Auto phone sign-in failed [$authCode]", err)
                    val mapped = mapPhoneAuthError(err)
                    onEvent(PhoneAuthEvent.Error(mapped.messageEn, mapped.messageTe, authCode))
                }
        }

        override fun onVerificationFailed(e: FirebaseException) {
            val authCode = extractFirebaseAuthCode(e)
            Log.e(PHONE_AUTH_TAG, "Phone verification failed [$authCode]: ${sanitizeAuthDetail(e.message.orEmpty())}", e)
            val mapped = mapPhoneAuthError(e)
            onEvent(PhoneAuthEvent.Error(mapped.messageEn, mapped.messageTe, authCode))
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            onEvent(PhoneAuthEvent.CodeSent(verificationId = verificationId, resendToken = token))
        }
    }

    val cleanE164 = e164Phone.filter { it.isDigit() || it == '+' }
    runCatching {
        val builder = PhoneAuthOptions.newBuilder(Firebase.auth)
            .setPhoneNumber(cleanE164)
            .setTimeout(30L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        if (resendToken != null) {
            builder.setForceResendingToken(resendToken)
        }
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }.onFailure { err ->
        val authCode = extractFirebaseAuthCode(err)
        Log.e(PHONE_AUTH_TAG, "Could not invoke verifyPhoneNumber [$authCode]", err)
        val mapped = mapPhoneAuthError(err)
        onEvent(PhoneAuthEvent.Error(mapped.messageEn, mapped.messageTe, authCode))
    }
}

/**
 * Verifies the user-entered 6-digit SMS OTP code against Firebase Phone Auth.
 */
suspend fun verifyPhoneOtpAndSignIn(
    verificationId: String,
    otpCode: String,
    displayName: String? = null
): Result<String> {
    val cleanCode = otpCode.filter { it.isDigit() }
    if (verificationId.isBlank() || cleanCode.length != 6) {
        return Result.failure(
            LocalizedPhoneAuthException(
                PhoneAuthErrorText(
                    messageEn = "Please enter the valid 6-digit OTP.",
                    messageTe = "దయచేసి సరైన 6 అంకెల OTP నమోదు చేయండి."
                )
            )
        )
    }
    return try {
        val credential = PhoneAuthProvider.getCredential(verificationId, cleanCode)
        val result = Firebase.auth.signInWithCredential(credential).await()
        val user = result.user
            ?: return Result.failure(
                LocalizedPhoneAuthException(
                    PhoneAuthErrorText(
                        messageEn = "Sign-in succeeded without a user ID. Please try again.",
                        messageTe = "లాగిన్ పూర్తికాలేదు. దయచేసి మళ్లీ ప్రయత్నించండి."
                    )
                )
            )

        val trimmedName = displayName?.trim().orEmpty()
        if (trimmedName.isNotEmpty() && user.displayName.isNullOrBlank()) {
            runCatching {
                val update = UserProfileChangeRequest.Builder()
                    .setDisplayName(trimmedName)
                    .build()
                user.updateProfile(update).await()
            }
        }
        Result.success(user.uid)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(PHONE_AUTH_TAG, "OTP sign-in failed", e)
        Result.failure(LocalizedPhoneAuthException(mapPhoneAuthError(e), e))
    }
}

/**
 * Saves the verified user's UID and mobile number in the Firestore `users/{uid}` document
 * using the configured custom database ID (never the default database).
 */
suspend fun savePhoneUserToFirestore(
    context: Context,
    uid: String,
    phoneNumber: String,
    displayName: String? = null
): Result<Unit> {
    if (uid.isBlank()) {
        return Result.failure(IllegalArgumentException("Missing authenticated user ID"))
    }
    val cleanPhone = phoneNumber.trim()
    val path = "users/$uid"
    return try {
        val dbId = context.applicationContext.getString(R.string.firestore_database_id)
        val db = FirebaseFirestore.getInstance(dbId)
        val docRef = db.collection("users").document(uid)
        val snapshot = docRef.get().await()

        val trimmedName = displayName?.trim()?.take(80).orEmpty()
        if (snapshot.exists()) {
            val updates = buildMap<String, Any> {
                if (cleanPhone.isNotEmpty()) put("phoneNumber", cleanPhone)
                if (trimmedName.isNotEmpty()) put("displayName", trimmedName)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.update(updates).await()
        } else {
            val payload = buildMap<String, Any> {
                put("userId", uid)
                if (cleanPhone.isNotEmpty()) put("phoneNumber", cleanPhone)
                if (trimmedName.isNotEmpty()) put("displayName", trimmedName)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, path)
        Result.failure(e)
    }
}

private fun sanitizeAuthDetail(raw: String): String {
    val cleaned = raw
        .replace(API_KEY_PATTERN, "[REDACTED]")
        .replace(Regex("\\s+"), " ")
        .trim()
    return if (cleaned.length > 110) cleaned.take(107) + "..." else cleaned
}

/**
 * Extracts and normalizes the real Firebase Auth error code into the standard `auth/...` format.
 */
fun extractFirebaseAuthCode(err: Throwable): String {
    val rawCode = (err as? FirebaseAuthException)?.errorCode.orEmpty().trim()
    val rawUpper = rawCode.uppercase()
    val msg = err.message.orEmpty()
    val msgLower = msg.lowercase()
    val msgUpper = msg.uppercase()

    // Check explicit backend bracketed reasons FIRST (Firebase Android SDK wraps status 17006
    // SMS region policy blocks under ERROR_OPERATION_NOT_ALLOWED and billing under ERROR_INTERNAL_ERROR).
    when {
        msgUpper.contains("SMS UNABLE TO BE SENT UNTIL THIS REGION ENABLED") ||
            msgUpper.contains("17006") -> return "auth/sms-region-not-enabled"
        msgUpper.contains("BILLING_NOT_ENABLED") -> return "auth/billing-not-enabled"
        msgUpper.contains("CONFIGURATION_NOT_FOUND") -> return "auth/configuration-not-found"
        msgUpper.contains("OPERATION_NOT_ALLOWED") -> return "auth/operation-not-allowed"
        msgUpper.contains("QUOTA_EXCEEDED") -> return "auth/quota-exceeded"
        msgUpper.contains("TOO_MANY_REQUESTS") -> return "auth/too-many-requests"
        msgUpper.contains("INTEGRITY API ERROR (-9)") ||
            msgUpper.contains("CANNOT_BIND_TO_SERVICE") ||
            msgUpper.contains("BINDING TO THE SERVICE IN THE PLAY STORE HAS FAILED") -> return "auth/play-store-integrity-unavailable"
        msgUpper.contains("NO RECAPTCHA ENTERPRISE SITEKEY") ||
            msgUpper.contains("FAILED TO INITIALIZE RECAPTCHA CONFIG") -> return "auth/recaptcha-not-configured"
        msgUpper.contains("INVALID_APP_CREDENTIAL") -> return "auth/invalid-app-credential"
        msgUpper.contains("CAPTCHA_CHECK_FAILED") -> return "auth/captcha-check-failed"
        msgUpper.contains("APP_NOT_AUTHORIZED") -> return "auth/app-not-authorized"
    }

    if (rawUpper.isNotEmpty()) {
        return when (rawUpper) {
            "ERROR_OPERATION_NOT_ALLOWED" -> "auth/operation-not-allowed"
            "ERROR_QUOTA_EXCEEDED" -> "auth/quota-exceeded"
            "ERROR_TOO_MANY_REQUESTS" -> "auth/too-many-requests"
            "ERROR_INVALID_APP_CREDENTIAL" -> "auth/invalid-app-credential"
            "ERROR_CAPTCHA_CHECK_FAILED" -> "auth/captcha-check-failed"
            "ERROR_APP_NOT_AUTHORIZED" -> "auth/app-not-authorized"
            "ERROR_INVALID_PHONE_NUMBER" -> "auth/invalid-phone-number"
            "ERROR_INVALID_VERIFICATION_CODE" -> "auth/invalid-verification-code"
            "ERROR_INVALID_VERIFICATION_ID" -> "auth/invalid-verification-id"
            "ERROR_SESSION_EXPIRED" -> "auth/code-expired"
            "ERROR_MISSING_CLIENT_IDENTIFIER" -> "auth/missing-client-identifier"
            "ERROR_MISSING_VERIFICATION_CODE" -> "auth/missing-verification-code"
            "ERROR_MISSING_PHONE_NUMBER" -> "auth/missing-phone-number"
            "ERROR_NETWORK_REQUEST_FAILED" -> "auth/network-request-failed"
            "ERROR_USER_DISABLED" -> "auth/user-disabled"
            "ERROR_WEB_CONTEXT_ALREADY_PRESENTED" -> "auth/web-context-already-presented"
            "ERROR_WEB_CONTEXT_CANCELED" -> "auth/web-context-cancelled"
            "ERROR_INTERNAL_ERROR" -> "auth/internal-error"
            else -> "auth/" + rawUpper.removePrefix("ERROR_").lowercase().replace('_', '-')
        }
    }

    if (err is FirebaseTooManyRequestsException) return "auth/too-many-requests"
    WEB_AUTH_CODE_PATTERN.find(msgLower)?.value?.let { return it }

    return when {
        msgUpper.contains("OPERATION_NOT_ALLOWED") -> "auth/operation-not-allowed"
        msgUpper.contains("BILLING_NOT_ENABLED") -> "auth/billing-not-enabled"
        msgUpper.contains("CONFIGURATION_NOT_FOUND") -> "auth/configuration-not-found"
        msgUpper.contains("QUOTA_EXCEEDED") -> "auth/quota-exceeded"
        msgUpper.contains("TOO_MANY_REQUESTS") -> "auth/too-many-requests"
        msgUpper.contains("INTEGRITY API ERROR (-9)") ||
            msgUpper.contains("CANNOT_BIND_TO_SERVICE") ||
            msgUpper.contains("BINDING TO THE SERVICE IN THE PLAY STORE HAS FAILED") -> "auth/play-store-integrity-unavailable"
        msgUpper.contains("NO RECAPTCHA ENTERPRISE SITEKEY") ||
            msgUpper.contains("FAILED TO INITIALIZE RECAPTCHA CONFIG") -> "auth/recaptcha-not-configured"
        msgUpper.contains("INVALID_APP_CREDENTIAL") -> "auth/invalid-app-credential"
        msgUpper.contains("CAPTCHA_CHECK_FAILED") -> "auth/captcha-check-failed"
        msgUpper.contains("APP_NOT_AUTHORIZED") -> "auth/app-not-authorized"
        msgUpper.contains("MISSING_CLIENT_IDENTIFIER") -> "auth/missing-client-identifier"
        msgLower.contains("unable to resolve host") || msgLower.contains("network error") ||
            msgLower.contains("failed to connect") -> "auth/network-request-failed"
        else -> err::class.java.simpleName.ifBlank { "auth/unknown-error" }
    }
}

fun mapPhoneAuthError(err: Throwable): PhoneAuthErrorText {
    if (err is LocalizedPhoneAuthException) return err.errorText
    val authCode = extractFirebaseAuthCode(err)
    val sanitizedDetail = sanitizeAuthDetail(err.message.orEmpty())
    return when (authCode) {
        "auth/operation-not-allowed" ->
            PhoneAuthErrorText(
                messageEn = "Phone SMS OTP is not enabled in Firebase Console. Please enable Authentication → Phone. ($authCode)",
                messageTe = "Firebase Console లో Phone SMS OTP ఇంకా ఆన్ చేయలేదు. దయచేసి Authentication → Phone ను Enable చేయండి. ($authCode)"
            )

        "auth/billing-not-enabled" ->
            PhoneAuthErrorText(
                messageEn = "Firebase SMS billing is not enabled for this project. Enable billing or use a test phone number. ($authCode)",
                messageTe = "ఈ Firebase ప్రాజెక్ట్‌కు SMS బిల్లింగ్ ఆన్ చేయలేదు. బిల్లింగ్ Enable చేయండి లేదా టెస్ట్ ఫోన్ నంబర్ వాడండి. ($authCode)"
            )

        "auth/configuration-not-found" ->
            PhoneAuthErrorText(
                messageEn = "Firebase Authentication is not configured for this project yet. ($authCode)",
                messageTe = "ఈ ప్రాజెక్ట్‌లో Firebase Authentication ఇంకా సెట్ చేయలేదు. ($authCode)"
            )

        "auth/sms-region-not-enabled" ->
            PhoneAuthErrorText(
                messageEn = "SMS sending to India (+91) is blocked. Enable India (+91) in Firebase Console → Authentication → Settings → SMS region policy. ($authCode)",
                messageTe = "భారతదేశానికి (+91) SMS పంపడం బ్లాక్‌లో ఉంది. Firebase Console → Authentication → Settings → SMS region policy లో India (+91) Allow చేయండి. ($authCode)"
            )

        "auth/quota-exceeded" ->
            PhoneAuthErrorText(
                messageEn = "SMS quota exceeded. Please try again later. ($authCode)",
                messageTe = "SMS OTP పరిమితి పూర్తయింది. కొద్దిసేపటి తర్వాత మళ్లీ ప్రయత్నించండి. ($authCode)"
            )

        "auth/too-many-requests" ->
            PhoneAuthErrorText(
                messageEn = "Too many attempts. Please wait a while and try again. ($authCode)",
                messageTe = "చాలా సార్లు ప్రయత్నించారు. కొద్దిసేపు ఆగి మళ్లీ ప్రయత్నించండి. ($authCode)"
            )

        "auth/invalid-app-credential" ->
            PhoneAuthErrorText(
                messageEn = "App verification failed. Check SHA-1 / SHA-256 and Play Integrity in Firebase Console. ($authCode)",
                messageTe = "యాప్ ధృవీకరణ విఫలమైంది. Firebase Console లో SHA-1 / SHA-256 మరియు Play Integrity తనిఖీ చేయండి. ($authCode)"
            )

        "auth/captcha-check-failed" ->
            PhoneAuthErrorText(
                messageEn = "Captcha verification failed. Please try again. ($authCode)",
                messageTe = "Captcha ధృవీకరణ విఫలమైంది. దయచేసి మళ్లీ ప్రయత్నించండి. ($authCode)"
            )

        "auth/app-not-authorized" ->
            PhoneAuthErrorText(
                messageEn = "This app is not authorized for Phone Auth. Check package name and SHA-1 in Firebase Console. ($authCode)",
                messageTe = "ఈ యాప్‌కు Phone Auth అనుమతి లేదు. Firebase Console లో package name మరియు SHA-1 తనిఖీ చేయండి. ($authCode)"
            )

        "auth/play-store-integrity-unavailable" ->
            PhoneAuthErrorText(
                messageEn = "Google Play Store is unavailable or outdated for SMS verification. Update Play Store on a real device, or use a Firebase test phone number in the emulator. ($authCode)",
                messageTe = "SMS ధృవీకరణకు Google Play Store అందుబాటులో లేదు లేదా పాత వెర్షన్‌లో ఉంది. అసలు ఫోన్‌లో Play Store అప్‌డేట్ చేయండి లేదా ఎమ్యులేటర్‌లో Firebase టెస్ట్ నంబర్ వాడండి. ($authCode)"
            )

        "auth/recaptcha-not-configured" ->
            PhoneAuthErrorText(
                messageEn = "reCAPTCHA fallback is not configured for this Firebase project. Update Google Play Store or enable reCAPTCHA Enterprise in Firebase / Google Cloud Console. ($authCode)",
                messageTe = "ఈ Firebase ప్రాజెక్ట్‌లో reCAPTCHA ఫాల్‌బ్యాక్ సెటప్ చేయలేదు. Google Play Store అప్‌డేట్ చేయండి లేదా Firebase / Google Cloud Console లో reCAPTCHA Enterprise ఆన్ చేయండి. ($authCode)"
            )

        "auth/missing-client-identifier" ->
            PhoneAuthErrorText(
                messageEn = "Missing client identifier for SMS verification. Check SHA-1 / Play Integrity in Firebase. ($authCode)",
                messageTe = "SMS ధృవీకరణకు client identifier లేదు. Firebase లో SHA-1 / Play Integrity తనిఖీ చేయండి. ($authCode)"
            )

        "auth/invalid-phone-number" ->
            PhoneAuthErrorText(
                messageEn = "Invalid mobile number. Use +91 followed by 10 digits with no spaces. ($authCode)",
                messageTe = "మొబైల్ నంబర్ సరిగ్గా లేదు. స్పేస్ లేకుండా +91 మరియు 10 అంకెలు నమోదు చేయండి. ($authCode)"
            )

        "auth/invalid-verification-code" ->
            PhoneAuthErrorText(
                messageEn = "Wrong OTP code. Please enter the 6-digit code from your SMS. ($authCode)",
                messageTe = "తప్పు OTP కోడ్. మీ SMS లో వచ్చిన 6 అంకెల కోడ్‌ను సరిగ్గా నమోదు చేయండి. ($authCode)"
            )

        "auth/code-expired" ->
            PhoneAuthErrorText(
                messageEn = "OTP expired. Please tap Resend OTP to get a new code. ($authCode)",
                messageTe = "OTP గడువు ముగిసింది. కొత్త కోడ్ కోసం 'OTP మళ్ళీ పంపండి' నొక్కండి. ($authCode)"
            )

        "auth/network-request-failed" ->
            PhoneAuthErrorText(
                messageEn = "No internet connection. Please check your network and try again. ($authCode)",
                messageTe = "ఇంటర్నెట్ కనెక్షన్ లేదు. నెట్‌వర్క్ తనిఖీ చేసి మళ్లీ ప్రయత్నించండి. ($authCode)"
            )

        else -> {
            val detailSuffix = if (sanitizedDetail.isNotBlank() && !sanitizedDetail.equals(authCode, ignoreCase = true)) {
                " — $sanitizedDetail"
            } else ""
            PhoneAuthErrorText(
                messageEn = "Phone verification failed ($authCode)$detailSuffix",
                messageTe = "మొబైల్ ధృవీకరణ విఫలమైంది ($authCode)$detailSuffix"
            )
        }
    }
}
