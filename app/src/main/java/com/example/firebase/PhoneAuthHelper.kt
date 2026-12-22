package com.example.firebase

import android.content.Context
import android.util.Log
import com.example.R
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
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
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

    data class Error(
        val messageEn: String,
        val messageTe: String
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
                    Log.e(PHONE_AUTH_TAG, "Auto phone sign-in failed", err)
                    val mapped = mapPhoneAuthError(err)
                    onEvent(PhoneAuthEvent.Error(mapped.messageEn, mapped.messageTe))
                }
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Log.e(PHONE_AUTH_TAG, "Phone verification failed: ${e.message}", e)
            val mapped = mapPhoneAuthError(e)
            onEvent(PhoneAuthEvent.Error(mapped.messageEn, mapped.messageTe))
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
            .setTimeout(30L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        if (resendToken != null) {
            builder.setForceResendingToken(resendToken)
        }
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }.onFailure { err ->
        Log.e(PHONE_AUTH_TAG, "Could not invoke verifyPhoneNumber", err)
        val mapped = mapPhoneAuthError(err)
        onEvent(PhoneAuthEvent.Error(mapped.messageEn, mapped.messageTe))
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

fun mapPhoneAuthError(err: Throwable): PhoneAuthErrorText {
    if (err is LocalizedPhoneAuthException) return err.errorText
    val code = (err as? FirebaseAuthException)?.errorCode.orEmpty()
    val msg = err.message.orEmpty().lowercase()
    return when {
        code == "ERROR_OPERATION_NOT_ALLOWED" ||
            msg.contains("operation-not-allowed") ||
            msg.contains("not enabled") ->
            PhoneAuthErrorText(
                messageEn = "Phone SMS OTP is not enabled in Firebase Console. Please enable Authentication → Phone.",
                messageTe = "Firebase Console లో Phone SMS OTP ఇంకా ఆన్ చేయలేదు. దయచేసి Authentication → Phone ను Enable చేయండి."
            )

        err is FirebaseTooManyRequestsException ||
            code == "ERROR_TOO_MANY_REQUESTS" ||
            code == "ERROR_QUOTA_EXCEEDED" ||
            msg.contains("quota") ->
            PhoneAuthErrorText(
                messageEn = "SMS quota exceeded or too many attempts. Please try again later.",
                messageTe = "OTP పరిమితి పూర్తయింది లేదా చాలా సార్లు ప్రయత్నించారు. కొద్దిసేపటి తర్వాత మళ్లీ ప్రయత్నించండి."
            )

        err is FirebaseAuthInvalidCredentialsException &&
            (code == "ERROR_INVALID_VERIFICATION_CODE" || msg.contains("verification code")) ->
            PhoneAuthErrorText(
                messageEn = "Wrong OTP code. Please enter the 6-digit code from your SMS.",
                messageTe = "తప్పు OTP కోడ్. మీ SMS లో వచ్చిన 6 అంకెల కోడ్‌ను సరిగ్గా నమోదు చేయండి."
            )

        code == "ERROR_SESSION_EXPIRED" || msg.contains("session expired") ->
            PhoneAuthErrorText(
                messageEn = "OTP expired. Please tap Resend OTP to get a new code.",
                messageTe = "OTP గడువు ముగిసింది. కొత్త కోడ్ కోసం 'OTP మళ్ళీ పంపండి' నొక్కండి."
            )

        code == "ERROR_INVALID_PHONE_NUMBER" || msg.contains("invalid format") || msg.contains("invalid phone") ->
            PhoneAuthErrorText(
                messageEn = "Invalid mobile number. Please enter a valid 10-digit Indian number.",
                messageTe = "మొబైల్ నంబర్ సరిగ్గా లేదు. దయచేసి సరైన 10 అంకెల భారత నంబర్ ఇవ్వండి."
            )

        msg.contains("missing client identifier") ||
            msg.contains("play integrity") ||
            msg.contains("recaptcha") ||
            msg.contains("app identifier") ->
            PhoneAuthErrorText(
                messageEn = "SMS verification could not verify this device (SHA-1 / Play Integrity required in Firebase).",
                messageTe = "ఈ ఫోన్‌ను SMS ధృవీకరణ గుర్తించలేకపోయింది (Firebase లో SHA-1 / Play Integrity సెటప్ అవసరం)."
            )

        msg.contains("network") || msg.contains("unable to resolve host") ->
            PhoneAuthErrorText(
                messageEn = "No internet connection. Please check your network and try again.",
                messageTe = "ఇంటర్నెట్ కనెక్షన్ లేదు. నెట్‌వర్క్ తనిఖీ చేసి మళ్లీ ప్రయత్నించండి."
            )

        else ->
            PhoneAuthErrorText(
                messageEn = "Phone verification failed. Please check your number and try again.",
                messageTe = "మొబైల్ ధృవీకరణ విఫలమైంది. దయచేసి నంబర్ తనిఖీ చేసి మళ్లీ ప్రయత్నించండి."
            )
    }
}
