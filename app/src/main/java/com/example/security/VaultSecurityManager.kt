package com.example.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest
import java.security.SecureRandom

class VaultSecurityManager(context: Context) {

    private val prefs: SharedPreferences = createEncryptedPrefs(context.applicationContext)

    init {
        val storedVersion = prefs.getInt(KEY_PIN_VERSION, 1)
        if (!prefs.contains(KEY_PIN_HASH) || !prefs.contains(KEY_PIN_SALT)) {
            setPin(DEFAULT_DEMO_PIN)
        } else if (storedVersion < CURRENT_PIN_VERSION) {
            if (verifyPin("1234")) {
                setPin(DEFAULT_DEMO_PIN)
            } else {
                prefs.edit().putInt(KEY_PIN_VERSION, CURRENT_PIN_VERSION).commit()
            }
        }
        if (!prefs.contains(KEY_DB_PASSPHRASE)) {
            val randomBytes = ByteArray(32)
            SecureRandom().nextBytes(randomBytes)
            val hex = randomBytes.joinToString("") { "%02x".format(it) }
            prefs.edit().putString(KEY_DB_PASSPHRASE, hex).commit()
        }
    }

    fun verifyPin(candidate: String): Boolean {
        if (candidate.length !in 4..8 || candidate.any { !it.isDigit() }) return false
        val salt = prefs.getString(KEY_PIN_SALT, null) ?: return false
        val expectedHash = prefs.getString(KEY_PIN_HASH, null) ?: return false
        return hashPin(candidate, salt) == expectedHash
    }

    fun setPin(newPin: String): Boolean {
        if (newPin.length !in 4..8 || newPin.any { !it.isDigit() }) return false
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val salt = saltBytes.joinToString("") { "%02x".format(it) }
        val hash = hashPin(newPin, salt)
        return prefs.edit()
            .putString(KEY_PIN_SALT, salt)
            .putString(KEY_PIN_HASH, hash)
            .putInt(KEY_PIN_VERSION, CURRENT_PIN_VERSION)
            .commit()
    }

    fun getDatabasePassphrase(): ByteArray {
        val hex = prefs.getString(KEY_DB_PASSPHRASE, "") ?: ""
        return hex.toByteArray(Charsets.UTF_8)
    }

    fun getSelectedLanguageCode(): String =
        prefs.getString(KEY_LANGUAGE_CODE, DEFAULT_LANGUAGE_CODE) ?: DEFAULT_LANGUAGE_CODE

    fun setSelectedLanguageCode(code: String) {
        prefs.edit().putString(KEY_LANGUAGE_CODE, code).apply()
    }

    fun isFirstPeriodGuideCompleted(): Boolean =
        prefs.getBoolean(KEY_FIRST_PERIOD_DONE, false)

    fun setFirstPeriodGuideCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_FIRST_PERIOD_DONE, completed).apply()
    }

    fun isStudyReminderEnabled(): Boolean =
        prefs.getBoolean(KEY_STUDY_REMINDER, false)

    fun setStudyReminderEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_STUDY_REMINDER, enabled).apply()
    }

    fun isAutoSpeakEnabled(): Boolean =
        prefs.getBoolean(KEY_AUTO_SPEAK_ENABLED, true)

    fun setAutoSpeakEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_SPEAK_ENABLED, enabled).apply()
    }

    fun getMathQuizScore(): Int =
        prefs.getInt(KEY_QUIZ_SCORE, 0)

    fun incrementMathQuizScore() {
        val next = getMathQuizScore() + 1
        prefs.edit().putInt(KEY_QUIZ_SCORE, next).apply()
    }

    private fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$salt:$pin".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun createEncryptedPrefs(appContext: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            appContext,
            PREFS_FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    companion object {
        private const val PREFS_FILE_NAME = "mathbuddy_secure_vault"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_PIN_VERSION = "pin_schema_version"
        private const val KEY_DB_PASSPHRASE = "db_passphrase_hex"
        private const val KEY_LANGUAGE_CODE = "selected_language_code"
        private const val KEY_FIRST_PERIOD_DONE = "first_period_guide_done"
        private const val KEY_STUDY_REMINDER = "study_reminder_enabled"
        private const val KEY_AUTO_SPEAK_ENABLED = "auto_speak_enabled"
        private const val KEY_QUIZ_SCORE = "math_quiz_score"

        private const val CURRENT_PIN_VERSION = 2
        const val DEFAULT_DEMO_PIN = "2015"
        const val DEFAULT_LANGUAGE_CODE = "hi-IN"
    }
}
