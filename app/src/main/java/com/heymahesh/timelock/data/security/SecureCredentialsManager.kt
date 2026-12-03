package com.heymahesh.timelock.data.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object SecureCredentialsManager {

    private const val PREFS_FILE = "timelock_secure_prefs"
    private const val KEY_DEVICE_ID = "device_id"
    private const val KEY_DEVICE_SECRET = "device_secret"
    private const val KEY_PUSH_TOKEN = "push_token"
    private const val KEY_APPROVAL_PUB_KEY = "cached_approval_pub_key"
    private const val KEY_CONSUMED_REQ_IDS = "consumed_request_ids"

    private fun getPrefs(context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                PREFS_FILE,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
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
}
