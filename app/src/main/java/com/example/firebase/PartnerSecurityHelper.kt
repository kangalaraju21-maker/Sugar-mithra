package com.example.firebase

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.auth
import com.google.firebase.storage.StorageMetadata
import com.google.firebase.storage.storage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale

const val MAX_PARTNER_DOC_BYTES: Long = 5L * 1024L * 1024L

sealed class DocumentPrepareResult {
    data class Success(
        val localUri: Uri,
        val displayName: String,
        val mimeType: String,
        val sizeBytes: Long
    ) : DocumentPrepareResult()

    data object TooLarge : DocumentPrepareResult()
    data object InvalidDocument : DocumentPrepareResult()
}

object PartnerSecurityHelper {
    private const val DOC_CACHE_FOLDER = "partner_photos" // Reuses declared FileProvider cache-path

    private val ALLOWED_MIME_TYPES = setOf(
        "application/pdf",
        "image/jpeg",
        "image/jpg",
        "image/png",
        "image/webp"
    )

    fun normalizeLicense(raw: String): String =
        raw.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9]"), "")

    fun normalizeMobile(raw: String): String =
        raw.filter { it.isDigit() }

    fun normalizeEmail(raw: String): String =
        raw.trim().lowercase(Locale.US)

    /**
     * Generates a deterministic non-PII key ID for /partnerUniqueKeys/{keyHash}.
     */
    fun sha256Key(prefix: String, normalizedValue: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("${prefix}:$normalizedValue".toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }.take(40)
        return "${prefix}_$hex"
    }

    private fun docDir(context: Context): File {
        val dir = File(context.cacheDir, DOC_CACHE_FOLDER)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun queryDisplayName(context: Context, uri: Uri): String {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && c.moveToFirst() && !c.isNull(idx)) c.getString(idx) else null
            }
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: "license_document"
    }

    suspend fun validateAndCopyDocument(
        context: Context,
        sourceUri: Uri,
        fallbackMimeType: String = "image/jpeg"
    ): DocumentPrepareResult = withContext(Dispatchers.IO) {
        val size = PartnerPhotoHelper.getUriSizeBytes(context, sourceUri)
        if (size > MAX_PARTNER_DOC_BYTES) {
            return@withContext DocumentPrepareResult.TooLarge
        }

        val detectedMime = runCatching { context.contentResolver.getType(sourceUri) }.getOrNull()
            ?.lowercase(Locale.US)
            ?.takeIf { it in ALLOWED_MIME_TYPES }
            ?: run {
                val lowerName = queryDisplayName(context, sourceUri).lowercase(Locale.US)
                when {
                    lowerName.endsWith(".pdf") -> "application/pdf"
                    lowerName.endsWith(".png") -> "image/png"
                    lowerName.endsWith(".webp") -> "image/webp"
                    lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") -> "image/jpeg"
                    fallbackMimeType in ALLOWED_MIME_TYPES -> fallbackMimeType
                    else -> ""
                }
            }

        if (detectedMime.isEmpty()) {
            return@withContext DocumentPrepareResult.InvalidDocument
        }

        val ext = when (detectedMime) {
            "application/pdf" -> "pdf"
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }

        val displayName = queryDisplayName(context, sourceUri)
        val outFile = File(docDir(context), "lic_${System.currentTimeMillis()}.$ext")

        return@withContext runCatching {
            var totalBytes = 0L
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        totalBytes += read
                        if (totalBytes > MAX_PARTNER_DOC_BYTES) {
                            outFile.delete()
                            return@withContext DocumentPrepareResult.TooLarge
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: return@withContext DocumentPrepareResult.InvalidDocument

            if (totalBytes <= 0L) {
                outFile.delete()
                DocumentPrepareResult.InvalidDocument
            } else {
                DocumentPrepareResult.Success(
                    localUri = Uri.fromFile(outFile),
                    displayName = displayName,
                    mimeType = detectedMime,
                    sizeBytes = totalBytes
                )
            }
        }.getOrElse {
            runCatching { outFile.delete() }
            DocumentPrepareResult.InvalidDocument
        }
    }

    suspend fun uploadPartnerLicenseDocument(
        uid: String,
        collectionName: String,
        docId: String,
        localDocUri: Uri,
        mimeType: String
    ): Result<String> = try {
        val ext = when (mimeType.lowercase(Locale.US)) {
            "application/pdf" -> "pdf"
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        val ref = Firebase.storage.reference
            .child("partner_docs")
            .child(uid)
            .child(collectionName)
            .child("${docId}_license_${System.currentTimeMillis()}.$ext")

        val metadata = StorageMetadata.Builder()
            .setContentType(mimeType.ifBlank { "image/jpeg" })
            .build()

        ref.putFile(localDocUri, metadata).await()
        val downloadUrl = ref.downloadUrl.await().toString()
        Result.success(downloadUrl)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Checks whether the signed-in Firebase user's email is verified and matches [enteredEmail].
     */
    fun isEmailCurrentlyVerified(enteredEmail: String): Boolean {
        val user = runCatching { Firebase.auth.currentUser }.getOrNull() ?: return false
        val clean = normalizeEmail(enteredEmail)
        if (clean.isEmpty()) return false
        val authEmail = normalizeEmail(user.email.orEmpty())
        return user.isEmailVerified && authEmail == clean
    }

    /**
     * Checks whether the signed-in Firebase user already has [e164Phone] verified on their account.
     */
    fun isPhoneCurrentlyVerified(e164Phone: String): Boolean {
        val user = runCatching { Firebase.auth.currentUser }.getOrNull() ?: return false
        val targetDigits = normalizeMobile(e164Phone)
        val authDigits = normalizeMobile(user.phoneNumber.orEmpty())
        return targetDigits.isNotEmpty() && authDigits == targetDigits
    }

    suspend fun sendVerificationEmail(): Result<Unit> = try {
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("Please sign in first."))
        user.sendEmailVerification().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun refreshEmailVerification(enteredEmail: String): Result<Boolean> = try {
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("Please sign in first."))
        user.reload().await()
        val verified = isEmailCurrentlyVerified(enteredEmail)
        Result.success(verified)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Links the verified SMS OTP credential onto the currently signed-in Google user
     * so their Google UID & verified email remain intact.
     */
    suspend fun linkPhoneCredential(credential: PhoneAuthCredential, expectedE164: String): Result<Unit> = try {
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("Please sign in first."))
        if (isPhoneCurrentlyVerified(expectedE164)) {
            Result.success(Unit)
        } else {
            try {
                user.linkWithCredential(credential).await()
                Result.success(Unit)
            } catch (collision: FirebaseAuthUserCollisionException) {
                Result.failure(
                    IllegalStateException("This mobile number is already linked to another account.")
                )
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Starts real Firebase SMS OTP verification for partner onboarding.
     * Uses linkWithCredential (NOT signInWithCredential) so the signed-in Google account stays active.
     */
    fun startPartnerPhoneLinkVerification(
        context: Context,
        e164Phone: String,
        resendToken: com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken? = null,
        onCodeSent: (String, com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken) -> Unit,
        onAutoVerified: () -> Unit,
        onError: (String) -> Unit,
        onErrorCode: ((String) -> Unit)? = null
    ) {
        val activity = findHostActivity(context)
        if (activity == null) {
            onErrorCode?.invoke("auth/missing-activity")
            onError("Unable to start SMS OTP on this screen. Please try again.")
            return
        }
        val user = runCatching { Firebase.auth.currentUser }.getOrNull()
        if (user == null) {
            onErrorCode?.invoke("auth/requires-sign-in")
            onError("Please sign in with Google first.")
            return
        }
        if (isPhoneCurrentlyVerified(e164Phone)) {
            onAutoVerified()
            return
        }
        val callbacks = object : com.google.firebase.auth.PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                user.linkWithCredential(credential)
                    .addOnSuccessListener { onAutoVerified() }
                    .addOnFailureListener { err ->
                        if (isPhoneCurrentlyVerified(e164Phone)) {
                            onAutoVerified()
                        } else {
                            val code = extractFirebaseAuthCode(err)
                            android.util.Log.e("PartnerSecurity", "Partner OTP link failed [$code]", err)
                            onErrorCode?.invoke(code)
                            onError(mapPhoneAuthError(err).messageEn)
                        }
                    }
            }

            override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                val code = extractFirebaseAuthCode(e)
                android.util.Log.e("PartnerSecurity", "Partner OTP verification failed [$code]", e)
                onErrorCode?.invoke(code)
                onError(mapPhoneAuthError(e).messageEn)
            }

            override fun onCodeSent(
                verificationId: String,
                token: com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken
            ) {
                onCodeSent(verificationId, token)
            }
        }
        runCatching {
            val builder = com.google.firebase.auth.PhoneAuthOptions.newBuilder(Firebase.auth)
                .setPhoneNumber(e164Phone.filter { it.isDigit() || it == '+' })
                .setTimeout(60L, java.util.concurrent.TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(callbacks)
            if (resendToken != null) {
                builder.setForceResendingToken(resendToken)
            }
            com.google.firebase.auth.PhoneAuthProvider.verifyPhoneNumber(builder.build())
        }.onFailure { err ->
            val code = extractFirebaseAuthCode(err)
            android.util.Log.e("PartnerSecurity", "Could not start partner OTP [$code]", err)
            onErrorCode?.invoke(code)
            onError(mapPhoneAuthError(err).messageEn)
        }
    }

    suspend fun verifyPartnerPhoneOtpCode(
        verificationId: String,
        otpCode: String,
        expectedE164: String
    ): Result<Unit> {
        val cleanOtp = otpCode.filter { it.isDigit() }
        if (cleanOtp.length != 6) {
            return Result.failure(IllegalArgumentException("Enter the 6-digit OTP code."))
        }
        val credential = com.google.firebase.auth.PhoneAuthProvider.getCredential(verificationId, cleanOtp)
        return linkPhoneCredential(credential, expectedE164)
    }

    private fun findHostActivity(context: Context): android.app.Activity? {
        var ctx: Context? = context
        while (ctx is android.content.ContextWrapper) {
            if (ctx is android.app.Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }
}
