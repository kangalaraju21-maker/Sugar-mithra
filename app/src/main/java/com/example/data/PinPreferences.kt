package com.example.data

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

class PinPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun hasPin(): Boolean = !prefs.getString(KEY_PIN_HASH, null).isNullOrEmpty()

    fun savePin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hash = hashPin(pin, salt)
        prefs.edit()
            .putString(KEY_PIN_SALT, saltB64)
            .putString(KEY_PIN_HASH, hash)
            .apply()
    }

    fun verifyPin(pin: String): Boolean {
        val savedSaltB64 = prefs.getString(KEY_PIN_SALT, null) ?: return false
        val savedHash = prefs.getString(KEY_PIN_HASH, null) ?: return false
        val salt = try {
            Base64.decode(savedSaltB64, Base64.NO_WRAP)
        } catch (_: IllegalArgumentException) {
            return false
        }
        return MessageDigest.isEqual(
            hashPin(pin, salt).toByteArray(Charsets.UTF_8),
            savedHash.toByteArray(Charsets.UTF_8)
        )
    }

    private fun hashPin(pin: String, salt: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        val bytes = digest.digest(pin.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun getOrCreateFamilyCode(): String {
        val existing = prefs.getString(KEY_FAMILY_CODE, null)
        if (!existing.isNullOrBlank() && existing.length == 6) return existing
        return regenerateFamilyCode()
    }

    fun regenerateFamilyCode(): String {
        val num = 100000 + SecureRandom().nextInt(900000)
        val code = num.toString()
        prefs.edit().putString(KEY_FAMILY_CODE, code).apply()
        return code
    }

    companion object {
        private const val PREFS_NAME = "sahayam_local_prefs"
        private const val KEY_PIN_HASH = "pin_hash_v1"
        private const val KEY_PIN_SALT = "pin_salt_v1"
        private const val KEY_FAMILY_CODE = "family_code_v1"
    }
}
