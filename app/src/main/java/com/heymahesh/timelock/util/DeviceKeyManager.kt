package com.heymahesh.timelock.util

import android.content.Context
import android.util.Base64
import org.bouncycastle.crypto.generators.Ed25519KeyPairGenerator
import org.bouncycastle.crypto.generators.X25519KeyPairGenerator
import org.bouncycastle.crypto.params.Ed25519KeyGenerationParameters
import org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters
import org.bouncycastle.crypto.params.Ed25519PublicKeyParameters
import org.bouncycastle.crypto.params.X25519KeyGenerationParameters
import org.bouncycastle.crypto.params.X25519PrivateKeyParameters
import org.bouncycastle.crypto.params.X25519PublicKeyParameters
import org.bouncycastle.crypto.signers.Ed25519Signer
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

data class DeviceKeys(
    val deviceId: String,
    val signPubBytes: ByteArray,
    val signPrivBytes: ByteArray,
    val dhPubBytes: ByteArray,
    val dhPrivBytes: ByteArray
) {
    val signPubBase64Url: String get() = DeviceKeyManager.toBase64Url(signPubBytes)
    val dhPubBase64Url: String get() = DeviceKeyManager.toBase64Url(dhPubBytes)
}

data class SignedHeaders(
    val deviceId: String,
    val timestamp: String,
    val nonce: String,
    val signature: String
)

object DeviceKeyManager {

    private const val PREFS_NAME = "timelock_device_crypto_prefs"
    private const val KEY_DEVICE_ID = "device_id"
    private const val KEY_SIGN_PUB = "sign_pub"
    private const val KEY_SIGN_PRIV = "sign_priv"
    private const val KEY_DH_PUB = "dh_pub"
    private const val KEY_DH_PRIV = "dh_priv"

    fun getOrGenerateKeys(context: Context): DeviceKeys {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val storedDeviceId = prefs.getString(KEY_DEVICE_ID, "") ?: ""
        val storedSignPub = prefs.getString(KEY_SIGN_PUB, null)
        val storedSignPriv = prefs.getString(KEY_SIGN_PRIV, null)
        val storedDhPub = prefs.getString(KEY_DH_PUB, null)
        val storedDhPriv = prefs.getString(KEY_DH_PRIV, null)

        if (storedSignPub != null && storedSignPriv != null && storedDhPub != null && storedDhPriv != null) {
            return DeviceKeys(
                deviceId = storedDeviceId,
                signPubBytes = fromBase64Url(storedSignPub),
                signPrivBytes = fromBase64Url(storedSignPriv),
                dhPubBytes = fromBase64Url(storedDhPub),
                dhPrivBytes = fromBase64Url(storedDhPriv)
            )
        }

        val random = SecureRandom()
        val edGen = Ed25519KeyPairGenerator()
        edGen.init(Ed25519KeyGenerationParameters(random))
        val edPair = edGen.generateKeyPair()
        val edPub = (edPair.public as Ed25519PublicKeyParameters).encoded
        val edPriv = (edPair.private as Ed25519PrivateKeyParameters).encoded

        val xGen = X25519KeyPairGenerator()
        xGen.init(X25519KeyGenerationParameters(random))
        val xPair = xGen.generateKeyPair()
        val xPub = (xPair.public as X25519PublicKeyParameters).encoded
        val xPriv = (xPair.private as X25519PrivateKeyParameters).encoded

        val generatedDeviceId = storedDeviceId.ifBlank { UUID.randomUUID().toString() }

        prefs.edit()
            .putString(KEY_DEVICE_ID, generatedDeviceId)
            .putString(KEY_SIGN_PUB, toBase64Url(edPub))
            .putString(KEY_SIGN_PRIV, toBase64Url(edPriv))
            .putString(KEY_DH_PUB, toBase64Url(xPub))
            .putString(KEY_DH_PRIV, toBase64Url(xPriv))
            .apply()

        return DeviceKeys(
            deviceId = generatedDeviceId,
            signPubBytes = edPub,
            signPrivBytes = edPriv,
            dhPubBytes = xPub,
            dhPrivBytes = xPriv
        )
    }

    fun saveDeviceId(context: Context, deviceId: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_DEVICE_ID, deviceId).apply()
    }

    fun computeRegisterProof(keys: DeviceKeys): String {
        val payloadToSign = "register\n${keys.signPubBase64Url}\n${keys.dhPubBase64Url}".toByteArray(Charsets.UTF_8)
        val signer = Ed25519Signer()
        val privParams = Ed25519PrivateKeyParameters(keys.signPrivBytes, 0)
        signer.init(true, privParams)
        signer.update(payloadToSign, 0, payloadToSign.size)
        val sigBytes = signer.generateSignature()
        return toBase64Url(sigBytes)
    }

    fun buildSignedHeaders(
        keys: DeviceKeys,
        method: String,
        pathWithQuery: String,
        bodyBytes: ByteArray
    ): SignedHeaders {
        val timestamp = (System.currentTimeMillis() / 1000L).toString()
        val nonce = UUID.randomUUID().toString()

        val bodySha256Hex = sha256Hex(bodyBytes)
        val canonicalMethod = method.uppercase()
        val canonicalString = "$canonicalMethod\n$pathWithQuery\n$timestamp\n$nonce\n$bodySha256Hex"

        val signer = Ed25519Signer()
        val privParams = Ed25519PrivateKeyParameters(keys.signPrivBytes, 0)
        signer.init(true, privParams)
        val inputBytes = canonicalString.toByteArray(Charsets.UTF_8)
        signer.update(inputBytes, 0, inputBytes.size)
        val sigBytes = signer.generateSignature()
        val signatureBase64Url = toBase64Url(sigBytes)

        return SignedHeaders(
            deviceId = keys.deviceId,
            timestamp = timestamp,
            nonce = nonce,
            signature = signatureBase64Url
        )
    }

    private fun sha256Hex(data: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(data)
        return hash.joinToString("") { "%02x".format(it) }
    }

    fun toBase64Url(bytes: ByteArray): String {
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun fromBase64Url(base64Url: String): ByteArray {
        return Base64.decode(base64Url, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }
}
