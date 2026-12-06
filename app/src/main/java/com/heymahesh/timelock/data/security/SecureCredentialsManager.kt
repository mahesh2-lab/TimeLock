package com.heymahesh.timelock.data.security

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.io.File

object SecureCredentialsManager {

    private const val ENCRYPTED_PREFS_FILE = "timelock_encrypted_credentials"
    private const val LEGACY_PLAIN_PREFS_FILE = "timelock_secure_prefs_v2"
    private const val LEGACY_OLD_PREFS_FILE = "timelock_secure_prefs"

    private const val KEY_DEVICE_ID = "device_id"
    private const val KEY_DEVICE_SECRET = "device_secret"
    private const val KEY_PUSH_TOKEN = "push_token"
    private const val KEY_APPROVAL_PUB_KEY = "cached_approval_pub_key"
    private const val KEY_CONSUMED_REQ_IDS = "consumed_request_ids"
    private const val KEY_PIN_SALT = "pin_salt"
    private const val KEY_PIN_LOCKOUT_UNTIL = "pin_lockout_until"
    private const val KEY_PIN_FAILED_ATTEMPTS = "pin_failed_attempts"

    @Volatile
    private var instance: SharedPreferences? = null

    @Synchronized
    private fun getPrefs(context: Context): SharedPreferences {
        instance?.let { return it }

        val prefs = createEncryptedPrefs(context)
        migrateLegacyPrefs(context, prefs)
        instance = prefs
        return prefs
    }

    private fun createEncryptedPrefs(context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context.applicationContext)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context.applicationContext,
                ENCRYPTED_PREFS_FILE,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            Log.e("SecureCreds", "Failed to initialize EncryptedSharedPreferences, resetting keys safely", e)
            deletePrefsFile(context, ENCRYPTED_PREFS_FILE)
            val masterKey = MasterKey.Builder(context.applicationContext)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context.applicationContext,
                ENCRYPTED_PREFS_FILE,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }
    }

    private fun migrateLegacyPrefs(context: Context, newPrefs: SharedPreferences) {
        val appCtx = context.applicationContext
        for (legacyName in listOf(LEGACY_PLAIN_PREFS_FILE, LEGACY_OLD_PREFS_FILE)) {
            val legacyPrefs = appCtx.getSharedPreferences(legacyName, Context.MODE_PRIVATE)
            val legacyId = legacyPrefs.getString(KEY_DEVICE_ID, "") ?: ""
            val legacySecret = legacyPrefs.getString(KEY_DEVICE_SECRET, "") ?: ""
            val legacyToken = legacyPrefs.getString(KEY_PUSH_TOKEN, null)

            if (legacyId.isNotBlank() && (newPrefs.getString(KEY_DEVICE_ID, "").isNullOrBlank())) {
                newPrefs.edit()
                    .putString(KEY_DEVICE_ID, legacyId)
                    .putString(KEY_DEVICE_SECRET, legacySecret)
                    .apply {
                        if (!legacyToken.isNullOrBlank()) putString(KEY_PUSH_TOKEN, legacyToken)
                    }
                    .apply()
            }
            legacyPrefs.edit().clear().apply()
            deletePrefsFile(context, legacyName)
        }
    }

    private fun deletePrefsFile(context: Context, prefsName: String) {
        try {
            val sharedPrefsDir = File(context.applicationContext.filesDir.parent, "shared_prefs")
            val xmlFile = File(sharedPrefsDir, "$prefsName.xml")
            val bakFile = File(sharedPrefsDir, "$prefsName.bak")
            if (xmlFile.exists()) xmlFile.delete()
            if (bakFile.exists()) bakFile.delete()
        } catch (_: Exception) {
        }
    }

    fun getDeviceId(context: Context): String {
        return getPrefs(context).getString(KEY_DEVICE_ID, "") ?: ""
    }

    fun getDeviceSecret(context: Context): String {
        return getPrefs(context).getString(KEY_DEVICE_SECRET, "") ?: ""
    }

    fun getPushToken(context: Context): String? {
        return getPrefs(context).getString(KEY_PUSH_TOKEN, null)
    }

    fun saveCredentials(context: Context, deviceId: String, deviceSecret: String) {
        getPrefs(context).edit()
            .putString(KEY_DEVICE_ID, deviceId)
            .putString(KEY_DEVICE_SECRET, deviceSecret)
            .apply()
    }

    fun savePushToken(context: Context, token: String) {
        getPrefs(context).edit().putString(KEY_PUSH_TOKEN, token).apply()
    }

    fun clearCredentials(context: Context) {
        getPrefs(context).edit()
            .remove(KEY_DEVICE_ID)
            .remove(KEY_DEVICE_SECRET)
            .apply()
    }

    fun getCachedApprovalPublicKey(context: Context): String? {
        return getPrefs(context).getString(KEY_APPROVAL_PUB_KEY, null)
    }

    fun saveApprovalPublicKey(context: Context, pemPublicKey: String) {
        getPrefs(context).edit().putString(KEY_APPROVAL_PUB_KEY, pemPublicKey).apply()
    }

    fun isRequestIdConsumed(context: Context, requestId: String): Boolean {
        val set = getPrefs(context).getStringSet(KEY_CONSUMED_REQ_IDS, emptySet()) ?: emptySet()
        return set.contains(requestId)
    }

    fun markRequestIdConsumed(context: Context, requestId: String) {
        val prefs = getPrefs(context)
        val currentSet = prefs.getStringSet(KEY_CONSUMED_REQ_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()
        currentSet.add(requestId)
        prefs.edit().putStringSet(KEY_CONSUMED_REQ_IDS, currentSet).apply()
    }

    fun getPinSalt(context: Context): String? {
        return getPrefs(context).getString(KEY_PIN_SALT, null)
    }

    fun savePinSalt(context: Context, salt: String) {
        getPrefs(context).edit().putString(KEY_PIN_SALT, salt).apply()
    }

    fun getLockoutUntil(context: Context): Long {
        return getPrefs(context).getLong(KEY_PIN_LOCKOUT_UNTIL, 0L)
    }

    fun setLockoutUntil(context: Context, timestamp: Long) {
        getPrefs(context).edit().putLong(KEY_PIN_LOCKOUT_UNTIL, timestamp).apply()
    }

    fun getFailedAttempts(context: Context): Int {
        return getPrefs(context).getInt(KEY_PIN_FAILED_ATTEMPTS, 0)
    }

    fun setFailedAttempts(context: Context, count: Int) {
        getPrefs(context).edit().putInt(KEY_PIN_FAILED_ATTEMPTS, count).apply()
    }
}
