package com.heymahesh.timelock.util

import android.content.Context
import com.heymahesh.timelock.data.security.SecureCredentialsManager
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object SecurityUtil {

    private const val ITERATIONS = 10_000
    private const val KEY_LENGTH = 256
    private const val MAX_ATTEMPTS = 5
    private const val LOCKOUT_DURATION_MS = 60_000L // 1 minute lockout

    fun getOrCreateSalt(context: Context): String {
        val existing = SecureCredentialsManager.getPinSalt(context)
        if (!existing.isNullOrBlank()) return existing

        val randomBytes = ByteArray(16)
        SecureRandom().nextBytes(randomBytes)
        val newSalt = randomBytes.joinToString("") { "%02x".format(it) }
        SecureCredentialsManager.savePinSalt(context, newSalt)
        return newSalt
    }

    fun hashPin(context: Context? = null, pin: String, customSalt: String? = null): String {
        val salt = customSalt ?: (context?.let { getOrCreateSalt(it) } ?: "TimeLock_Salt_Fallback_2026")
        val spec = PBEKeySpec(pin.toCharArray(), salt.toByteArray(Charsets.UTF_8), ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        return hash.joinToString("") { "%02x".format(it) }
    }

    fun isLockedOut(context: Context): Boolean {
        val lockoutUntil = SecureCredentialsManager.getLockoutUntil(context)
        return System.currentTimeMillis() < lockoutUntil
    }

    fun getRemainingLockoutSeconds(context: Context): Long {
        val lockoutUntil = SecureCredentialsManager.getLockoutUntil(context)
        val diff = lockoutUntil - System.currentTimeMillis()
        return (diff / 1000).coerceAtLeast(0)
    }

    fun verifyPin(context: Context? = null, pin: String, storedHash: String?, customSalt: String? = null): Boolean {
        // Fail-closed: if storedHash is null or empty when verification is requested, deny access
        if (storedHash.isNullOrEmpty()) {
            return false
        }

        if (context != null && isLockedOut(context)) {
            return false
        }

        val computed = hashPin(context, pin, customSalt)
        val matches = computed == storedHash

        if (context != null) {
            if (matches) {
                SecureCredentialsManager.setFailedAttempts(context, 0)
                SecureCredentialsManager.setLockoutUntil(context, 0L)
            } else {
                val failedCount = SecureCredentialsManager.getFailedAttempts(context) + 1
                SecureCredentialsManager.setFailedAttempts(context, failedCount)
                if (failedCount >= MAX_ATTEMPTS) {
                    SecureCredentialsManager.setLockoutUntil(context, System.currentTimeMillis() + LOCKOUT_DURATION_MS)
                    SecureCredentialsManager.setFailedAttempts(context, 0)
                }
            }
        }

        return matches
    }
}
