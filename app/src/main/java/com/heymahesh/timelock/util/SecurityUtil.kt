package com.heymahesh.timelock.util

import java.security.MessageDigest

object SecurityUtil {

    private const val SALT = "TimeLock_Salt_2026_Secure"

    fun hashPin(pin: String): String {
        val salted = "$SALT:$pin"
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(salted.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    fun verifyPin(pin: String, storedHash: String?): Boolean {
        if (storedHash.isNull_orEmpty()) return true
        return hashPin(pin) == storedHash
    }
}

private fun String?.isNull_orEmpty(): Boolean = this == null || this.isEmpty()
