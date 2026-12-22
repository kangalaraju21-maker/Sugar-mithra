package com.example.firebase

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

private const val PHONE_AUTH_TAG = "PhoneAuthHelper"

sealed class PhoneAuthEvent {
    data class CodeSent(
        val verificationId: String,
        val resendToken: PhoneAuthProvider.ForceResendingToken
    ) : PhoneAuthEvent()

    data class Verified(
        val uid: String,
        val phoneNumber: String?
    ) : PhoneAuthEvent()

    data class Error(val messageTe: String) : PhoneAuthEvent()
}

/**
 * Formats and validates an E.164 international phone number from a dial code and local digits.
 * Returns null if the number length is invalid.
 */
fun buildValidatedE164(dialCode: String, rawLocalDigits: String): String? {
    val cleanCode = dialCode.filter { it.isDigit() }
    var local = rawLocalDigits.filter { it.isDigit() }
    // Strip single leading trunk 0 if user typed e.g. 09876543210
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
 * Requires Phone Sign-In provider + SHA-1/SHA-256 to be enabled in Firebase Console.
 * Never fakes or bypasses OTP verification.
 */
fun startPhoneVerification(
    context: Context,
    e164Phone: String,
    resendToken: PhoneAuthProvider.ForceResendingToken? = null,
    onEvent: (PhoneAuthEvent) -> Unit
) {
    val activity = context.findActivity()
    if (activity == null) {
        onEvent(PhoneAuthEvent.Error("ఫోన్ ధృవీకరణ ప్రారంభించలేకపోయాము / Activity unavailable"))
        return
    }

    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            // Instant auto-retrieval or auto-verification on real Android devices
            val auth = runCatching { Firebase.auth }.getOrNull()
            if (auth == null) {
                onEvent(PhoneAuthEvent.Error("Firebase Auth సిద్ధంగా లేదు / Auth unavailable"))
                return
            }
            auth.signInWithCredential(credential)
                .addOnSuccessListener { result ->
                    val user = result.user
                    if (user != null && user.uid.isNotBlank()) {
                        onEvent(PhoneAuthEvent.Verified(uid = user.uid, phoneNumber = user.phoneNumber))
                    } else {
                        onEvent(PhoneAuthEvent.Error("సైన్-ఇన్ పూర్తికాలేదు. మళ్లీ ప్రయత్నించండి."))
                    }
                }
                .addOnFailureListener { err ->
                    Log.e(PHONE_AUTH_TAG, "Auto phone sign-in failed", err)
                    onEvent(PhoneAuthEvent.Error(mapPhoneAuthError(err)))
                }
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Log.e(PHONE_AUTH_TAG, "Phone verification failed: ${e.message}", e)
            onEvent(PhoneAuthEvent.Error(mapPhoneAuthError(e)))
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            onEvent(PhoneAuthEvent.CodeSent(verificationId = verificationId, resendToken = token))
        }
    }

    runCatching {
        val builder = PhoneAuthOptions.newBuilder(Firebase.auth)
            .setPhoneNumber(e164Phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        if (resendToken != null) {
            builder.setForceResendingToken(resendToken)
        }
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }.onFailure { err ->
        Log.e(PHONE_AUTH_TAG, "Could not invoke verifyPhoneNumber", err)
        onEvent(PhoneAuthEvent.Error(mapPhoneAuthError(err)))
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
        return Result.failure(IllegalArgumentException("6 అంకెల OTP నమోదు చేయండి / Enter valid 6-digit OTP"))
    }
    return try {
        val credential = PhoneAuthProvider.getCredential(verificationId, cleanCode)
        val result = Firebase.auth.signInWithCredential(credential).await()
        val user = result.user
            ?: return Result.failure(IllegalStateException("Sign-in succeeded without a user ID"))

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
        Result.failure(IllegalStateException(mapPhoneAuthError(e), e))
    }
}

private fun mapPhoneAuthError(err: Throwable): String {
    val code = (err as? FirebaseAuthException)?.errorCode.orEmpty()
    val msg = err.message.orEmpty().lowercase()
    return when {
        code == "ERROR_OPERATION_NOT_ALLOWED" || msg.contains("operation-not-allowed") || msg.contains("not enabled") ->
            "Firebase Console లో Phone SMS OTP ఇంకా ఆన్ చేయలేదు. దయచేసి Google తో సైన్ ఇన్ చేయండి లేదా Firebase Console → Authentication → Phone ను Enable చేయండి."
        err is FirebaseTooManyRequestsException || code == "ERROR_TOO_MANY_REQUESTS" ->
            "చాలా సార్లు ప్రయత్నించారు. కొద్దిసేపటి తర్వాత మళ్లీ ప్రయత్నించండి / Too many attempts."
        err is FirebaseAuthInvalidCredentialsException && (code == "ERROR_INVALID_VERIFICATION_CODE" || msg.contains("verification code")) ->
            "తప్పు OTP కోడ్. SMS లో వచ్చిన 6 అంకెలు సరిగ్గా నమోదు చేయండి / Invalid OTP."
        code == "ERROR_SESSION_EXPIRED" ->
            "OTP గడువు ముగిసింది. మళ్లీ 'OTP పంపండి' నొక్కండి / OTP expired."
        code == "ERROR_INVALID_PHONE_NUMBER" || msg.contains("invalid format") ->
            "మొబైల్ నంబర్ సరిగ్గా లేదు. దయచేసి దేశ కోడ్ & నంబర్ తనిఖీ చేయండి / Invalid phone number."
        msg.contains("missing client identifier") || msg.contains("play integrity") || msg.contains("recaptcha") || msg.contains("app identifier") ->
            "ఈ ఫోన్/ఎమ్యులేటర్‌లో SMS ధృవీకరణ అందుబాటులో లేదు (SHA-1/Play Integrity అవసరం). దయచేసి Google తో సైన్ ఇన్ చేయండి లేదా ఆఫ్‌లైన్ పిన్ వాడండి."
        msg.contains("network") ->
            "ఇంటర్నెట్ కనెక్షన్ లేదు. నెట్‌వర్క్ తనిఖీ చేయండి / No internet connection."
        else ->
            "మొబైల్ ధృవీకరణ విఫలమైంది. Google తో సైన్ ఇన్ చేయండి లేదా మళ్లీ ప్రయత్నించండి."
    }
}
