package com.heymahesh.timelock.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

class UpdateRepository {

    suspend fun checkForUpdate(): Result<UpdateInfo> = withContext(Dispatchers.IO) {
        // First try standard GitHub Releases REST API for latest release body notes
        val githubApiResult = fetchFromGitHubReleasesApi()
        if (githubApiResult.isSuccess) {
            return@withContext githubApiResult
        }

        // Fallback to update.json endpoint
        fetchFromUpdateJson()
    }

    private fun fetchFromGitHubReleasesApi(): Result<UpdateInfo> {
        return try {
            val url = URL("https://api.github.com/repos/${UpdateConfig.OWNER}/${UpdateConfig.REPO}/releases/latest")
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("User-Agent", "TimeLock-Android-App")

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                return Result.failure(Exception("GitHub API HTTP Error: ${connection.responseCode}"))
            }

            val jsonText = connection.inputStream.bufferedReader().use { it.readText() }
            val jsonObject = JSONObject(jsonText)

            val tagName = jsonObject.getString("tag_name").removePrefix("v")
            val releaseNotes = jsonObject.optString("body", "").trim()
            val assets = jsonObject.optJSONArray("assets")

            var apkUrl = ""
            var sha256 = ""
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name", "")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url", "")
                        break
                    }
                }
            }

            // Extract numeric version code from tag (e.g. "1.2.3" -> 10203)
            val parts = tagName.split(".")
            val vCode = try {
                val major = parts.getOrNull(0)?.toIntOrNull() ?: 1
                val minor = parts.getOrNull(1)?.toIntOrNull() ?: 0
                val patch = parts.getOrNull(2)?.toIntOrNull() ?: 0
                major * 10000 + minor * 100 + patch
            } catch (_: Exception) {
                100
            }

            if (apkUrl.isBlank()) {
                return Result.failure(Exception("No APK asset found in GitHub release"))
            }

            Result.success(
                UpdateInfo(
                    versionCode = vCode,
                    versionName = tagName,
                    apkUrl = apkUrl,
                    sha256 = sha256,
                    force = false,
                    notes = releaseNotes
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun fetchFromUpdateJson(): Result<UpdateInfo> {
        return try {
            val url = URL(UpdateConfig.GITHUB_RELEASES_URL)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.setRequestProperty("User-Agent", "TimeLock-Android-App")

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                return Result.failure(Exception("HTTP Error: ${connection.responseCode}"))
            }

            val jsonText = connection.inputStream.bufferedReader().use { it.readText() }
            val jsonObject = JSONObject(jsonText)

            val notes = jsonObject.optString("notes")
                .ifBlank { jsonObject.optString("body") }
                .ifBlank { jsonObject.optString("changelog") }
                .ifBlank { jsonObject.optString("releaseNotes") }

            val updateInfo = UpdateInfo(
                versionCode = jsonObject.getInt("versionCode"),
                versionName = jsonObject.getString("versionName"),
                apkUrl = jsonObject.getString("apkUrl"),
                sha256 = jsonObject.optString("sha256", ""),
                force = jsonObject.optBoolean("force", false),
                notes = notes
            )
            Result.success(updateInfo)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadApk(
        updateInfo: UpdateInfo,
        destinationFile: File,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val url = URL(updateInfo.apkUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                return@withContext Result.failure(Exception("HTTP Error: ${connection.responseCode}"))
            }

            val fileLength = connection.contentLength
            connection.inputStream.use { input ->
                FileOutputStream(destinationFile).use { output ->
                    val data = ByteArray(8192)
                    var total: Long = 0
                    var count: Int
                    while (input.read(data).also { count = it } != -1) {
                        total += count
                        output.write(data, 0, count)
                        if (fileLength > 0) {
                            onProgress(total.toFloat() / fileLength.toFloat())
                        }
                    }
                }
            }
            Result.success(destinationFile)
        } catch (e: Exception) {
            destinationFile.delete()
            Result.failure(e)
        }
    }

    suspend fun verifySha256(file: File, expectedSha256: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { fis ->
                val buffer = ByteArray(8192)
                var read: Int
                while (fis.read(buffer).also { read = it } != -1) {
                    digest.update(buffer, 0, read)
                }
            }
            val hash = digest.digest().joinToString("") { "%02x".format(it) }
            hash.equals(expectedSha256, ignoreCase = true)
        } catch (e: Exception) {
            false
        }
    }
}
