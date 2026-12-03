package com.heymahesh.timelock.data.security

import android.content.Context
import android.util.Base64
import org.bouncycastle.crypto.params.Ed25519PublicKeyParameters
import org.bouncycastle.crypto.signers.Ed25519Signer
import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo
import org.json.JSONObject
import java.time.Instant

data class ApprovalPayload(
    val requestId: String,
    val pairId: String,
    val limitedDevice: String,
    val appPackage: String,
    val approvedMinutes: Int,
    val decidedAt: String,
    val validUntil: String
)

data class SignedApprovalData(
    val payload: ApprovalPayload,
    val signature: String,
    val algorithm: String = "Ed25519"
)

object ApprovalVerifier {

    fun parsePemPublicKey(pem: String): ByteArray {
        val cleanPem = pem
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replace("\\s".toRegex(), "")
        val spkiBytes = Base64.decode(cleanPem, Base64.DEFAULT)
        val spki = SubjectPublicKeyInfo.getInstance(spkiBytes)
        val keyData = spki.publicKeyData.bytes
        return keyData
    }

    fun verifyApprovalSignature(
        pemPublicKey: String,
        payload: ApprovalPayload,
        signatureBase64: String
    ): Boolean {
        return try {
            val pubKeyBytes = parsePemPublicKey(pemPublicKey)
            val compactJson = constructExactCompactJson(payload)
            val messageBytes = compactJson.toByteArray(Charsets.UTF_8)
            val sigBytes = Base64.decode(signatureBase64, Base64.DEFAULT)

            val signer = Ed25519Signer()
            val pubKeyParams = Ed25519PublicKeyParameters(pubKeyBytes, 0)
            signer.init(false, pubKeyParams)
            signer.update(messageBytes, 0, messageBytes.size)
            signer.verifySignature(sigBytes)
        } catch (_: Exception) {
            false
        }
    }

    fun verifyAndConsumeApproval(
        context: Context,
        pemPublicKey: String,
        approvalData: SignedApprovalData,
        localDeviceId: String
    ): Boolean {
        val payload = approvalData.payload

        if (payload.limitedDevice != localDeviceId) return false

        if (SecureCredentialsManager.isRequestIdConsumed(context, payload.requestId)) return false

        try {
            val validUntilInstant = Instant.parse(payload.validUntil)
            if (Instant.now().isAfter(validUntilInstant)) return false
        } catch (_: Exception) {
            return false
        }

        val isValid = verifyApprovalSignature(pemPublicKey, payload, approvalData.signature)
        if (isValid) {
            SecureCredentialsManager.markRequestIdConsumed(context, payload.requestId)
        }
        return isValid
    }

    fun constructExactCompactJson(payload: ApprovalPayload): String {
        return "{\"request_id\":\"${payload.requestId}\",\"pair_id\":\"${payload.pairId}\",\"limited_device\":\"${payload.limitedDevice}\",\"app_package\":\"${payload.appPackage}\",\"approved_minutes\":${payload.approvedMinutes},\"decided_at\":\"${payload.decidedAt}\",\"valid_until\":\"${payload.validUntil}\"}"
    }

    fun parseApprovalData(json: JSONObject): SignedApprovalData {
        val payloadObj = json.getJSONObject("payload")
        val payload = ApprovalPayload(
            requestId = payloadObj.getString("request_id"),
            pairId = payloadObj.getString("pair_id"),
            limitedDevice = payloadObj.getString("limited_device"),
            appPackage = payloadObj.getString("app_package"),
            approvedMinutes = payloadObj.getInt("approved_minutes"),
            decidedAt = payloadObj.getString("decided_at"),
            validUntil = payloadObj.getString("valid_until")
        )
        return SignedApprovalData(
            payload = payload,
            signature = json.getString("signature"),
            algorithm = json.optString("algorithm", "Ed25519")
        )
    }
}
