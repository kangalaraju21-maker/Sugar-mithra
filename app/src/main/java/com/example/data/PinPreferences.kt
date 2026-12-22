package com.example.data

import android.content.Context
import android.util.Base64
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import com.example.utils.UserRole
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
            .putInt(KEY_PIN_FAILED_COUNT, 0)
            .putLong(KEY_PIN_LOCKOUT_UNTIL, 0L)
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

    fun getPinFailedCount(): Int = prefs.getInt(KEY_PIN_FAILED_COUNT, 0)

    fun setPinFailedCount(count: Int) {
        prefs.edit().putInt(KEY_PIN_FAILED_COUNT, count).apply()
    }

    fun getPinLockoutUntil(): Long = prefs.getLong(KEY_PIN_LOCKOUT_UNTIL, 0L)

    fun setPinLockoutUntil(epochMillis: Long) {
        prefs.edit().putLong(KEY_PIN_LOCKOUT_UNTIL, epochMillis).apply()
    }

    fun resetPinLockout() {
        prefs.edit()
            .putInt(KEY_PIN_FAILED_COUNT, 0)
            .putLong(KEY_PIN_LOCKOUT_UNTIL, 0L)
            .apply()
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

    fun isDpdpAgreed(): Boolean = prefs.getBoolean(KEY_DPDP_AGREED, false)

    fun setDpdpAgreed(agreed: Boolean) {
        prefs.edit().putBoolean(KEY_DPDP_AGREED, agreed).apply()
    }

    fun isLanguageChosen(): Boolean = prefs.getBoolean(KEY_LANGUAGE_CHOSEN, false)

    fun setLanguageChosen(chosen: Boolean) {
        prefs.edit().putBoolean(KEY_LANGUAGE_CHOSEN, chosen).apply()
    }

    fun isCountryChosen(): Boolean = prefs.getBoolean(KEY_COUNTRY_CHOSEN, false)

    fun setCountryChosen(chosen: Boolean) {
        prefs.edit().putBoolean(KEY_COUNTRY_CHOSEN, chosen).apply()
    }

    fun isAuthIntroCompleted(): Boolean = prefs.getBoolean(KEY_AUTH_INTRO_COMPLETED, false)

    fun setAuthIntroCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_AUTH_INTRO_COMPLETED, completed).apply()
    }

    fun getUserRole(): UserRole? = UserRole.fromCode(prefs.getString(KEY_USER_ROLE, null))

    fun setUserRole(role: UserRole?) {
        prefs.edit().putString(KEY_USER_ROLE, role?.code).apply()
    }

    fun getUserName(): String = prefs.getString(KEY_USER_NAME, "").orEmpty()

    fun setUserName(name: String) {
        prefs.edit().putString(KEY_USER_NAME, name.trim()).apply()
    }

    fun getProfilePhotoPath(): String? = prefs.getString(KEY_PROFILE_PHOTO_PATH, null)?.takeIf { it.isNotBlank() }

    fun setProfilePhotoPath(path: String?) {
        if (path.isNullOrBlank()) {
            prefs.edit().remove(KEY_PROFILE_PHOTO_PATH).apply()
        } else {
            prefs.edit().putString(KEY_PROFILE_PHOTO_PATH, path).apply()
        }
    }

    fun getLanguage(): AppLanguage = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, null))

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun getCountryMode(): CountryMode = CountryMode.fromCode(prefs.getString(KEY_COUNTRY_MODE, null))

    fun setCountryMode(mode: CountryMode) {
        prefs.edit().putString(KEY_COUNTRY_MODE, mode.code).apply()
    }

    fun isWeightUnitLbs(): Boolean {
        return if (prefs.contains(KEY_WEIGHT_LBS)) {
            prefs.getBoolean(KEY_WEIGHT_LBS, false)
        } else {
            getCountryMode().defaultWeightLbs
        }
    }

    fun setWeightUnitLbs(useLbs: Boolean) {
        prefs.edit().putBoolean(KEY_WEIGHT_LBS, useLbs).apply()
    }

    fun getLastSyncMillis(): Long = prefs.getLong(KEY_LAST_SYNC_MILLIS, 0L)

    fun setLastSyncMillis(epochMillis: Long) {
        prefs.edit().putLong(KEY_LAST_SYNC_MILLIS, epochMillis).apply()
    }

    fun getPendingSyncCount(): Int = prefs.getInt(KEY_PENDING_SYNC_COUNT, 0)

    fun setPendingSyncCount(count: Int) {
        prefs.edit().putInt(KEY_PENDING_SYNC_COUNT, count.coerceAtLeast(0)).apply()
    }

    fun resetAllPreferencesExceptPin() {
        val salt = prefs.getString(KEY_PIN_SALT, null)
        val hash = prefs.getString(KEY_PIN_HASH, null)
        prefs.edit().clear().apply()
        if (salt != null && hash != null) {
            prefs.edit()
                .putString(KEY_PIN_SALT, salt)
                .putString(KEY_PIN_HASH, hash)
                .apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "sahayam_local_prefs"
        private const val KEY_PIN_HASH = "pin_hash_v1"
        private const val KEY_PIN_SALT = "pin_salt_v1"
        private const val KEY_FAMILY_CODE = "family_code_v1"
        private const val KEY_DPDP_AGREED = "dpdp_agreed_v1"
        private const val KEY_LANGUAGE_CHOSEN = "language_chosen_v1"
        private const val KEY_COUNTRY_CHOSEN = "country_chosen_v1"
        private const val KEY_AUTH_INTRO_COMPLETED = "auth_intro_completed_v1"
        private const val KEY_USER_ROLE = "user_role_v1"
        private const val KEY_USER_NAME = "user_name_v1"
        private const val KEY_PROFILE_PHOTO_PATH = "profile_photo_path_v1"
        private const val KEY_LANGUAGE = "app_language_v1"
        private const val KEY_COUNTRY_MODE = "country_mode_v1"
        private const val KEY_WEIGHT_LBS = "weight_unit_lbs_v1"
        private const val KEY_PIN_FAILED_COUNT = "pin_failed_count_v1"
        private const val KEY_PIN_LOCKOUT_UNTIL = "pin_lockout_until_v1"
        private const val KEY_LAST_SYNC_MILLIS = "last_sync_millis_v1"
        private const val KEY_PENDING_SYNC_COUNT = "pending_sync_count_v1"
    }
}
