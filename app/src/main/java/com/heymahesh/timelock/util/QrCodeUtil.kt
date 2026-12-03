package com.heymahesh.timelock.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter
import java.net.URLDecoder
import java.net.URLEncoder

data class FriendQrData(
    val name: String,
    val code: String,
    val deviceId: String = ""
)

object QrCodeUtil {

    private const val SCHEME_PREFIX = "timelock://add-friend"

    fun createFriendPayload(name: String, code: String, deviceId: String = ""): String {
        val safeName = try { URLEncoder.encode(name.trim(), "UTF-8") } catch (_: Exception) { name.trim() }
        val safeCode = try { URLEncoder.encode(code.trim(), "UTF-8") } catch (_: Exception) { code.trim() }
        val safeDevice = try { URLEncoder.encode(deviceId.trim(), "UTF-8") } catch (_: Exception) { deviceId.trim() }
        return "$SCHEME_PREFIX?name=$safeName&code=$safeCode&device_id=$safeDevice"
    }

    fun parseFriendQrContent(content: String): FriendQrData? {
        val trimmed = content.trim()
        if (trimmed.startsWith(SCHEME_PREFIX) || trimmed.contains("add-friend?")) {
            return try {
                val queryParams = trimmed.substringAfter("?", "").split("&").associate { param ->
                    val parts = param.split("=")
                    val key = parts.getOrNull(0) ?: ""
                    val value = parts.getOrNull(1) ?: ""
                    val decodedValue = try { URLDecoder.decode(value, "UTF-8") } catch (_: Exception) { value }
                    key to decodedValue
                }

                val name = queryParams["name"] ?: ""
                val code = queryParams["code"] ?: ""
                val deviceId = queryParams["device_id"] ?: ""

                if (code.isNotBlank() || name.isNotBlank()) {
                    FriendQrData(name = name, code = code, deviceId = deviceId)
                } else null
            } catch (_: Exception) {
                null
            }
        }
        if (trimmed.length == 6 && trimmed.all { it.isDigit() }) {
            return FriendQrData(name = "Friend", code = trimmed)
        }
        return null
    }

    fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap? {
        if (content.isBlank()) return null
        return try {
            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE
                }
            }
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun decodeQrBitmap(bitmap: Bitmap): String? {
        return try {
            val width = bitmap.width
            val height = bitmap.height
            val pixels = IntArray(width * height)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

            val source = RGBLuminanceSource(width, height, pixels)
            val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
            val result = MultiFormatReader().decode(binaryBitmap)
            result?.text
        } catch (_: Exception) {
            null
        }
    }
}
