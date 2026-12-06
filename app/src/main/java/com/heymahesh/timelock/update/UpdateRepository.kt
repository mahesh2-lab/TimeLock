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
        // First try standard GitHub Releases REST API
        val githubApiResult = fetchFromGitHubReleasesApi()
        if (githubApiResult.isSuccess) {
            return@withContext githubApiResult
        }

        // Fallback to update.json endpoint directly
        fetchFromUpdateJson()
    }

    private fun fetchFromGitHubReleasesApi(): Result<UpdateInfo> {
        return try {
            val connection = openConnectionWithRedirects(UpdateConfig.GITHUB_API_LATEST_RELEASE_URL)
            connection.setRequestProperty("Accept", "application/vnd.github+json")

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                connection.disconnect()
                return Result.failure(Exception("GitHub API HTTP Error: ${connection.responseCode}"))
            }

            val jsonText = connection.inputStream.bufferedReader().use { it.readText() }
            connection.disconnect()
            val jsonObject = JSONObject(jsonText)

            val tagName = jsonObject.optString("tag_name", "").removePrefix("v")
            val releaseNotes = jsonObject.optString("body", "").trim()
            val assets = jsonObject.optJSONArray("assets")

            var updateJsonUrl: String? = null
            var apkUrl: String? = null

            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name", "")
                    if (name.equals("update.json", ignoreCase = true)) {
                        updateJsonUrl = asset.optString("browser_download_url", "")
                    } else if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url", "")
                    }
                }
            }

            // If update.json asset exists in the release, parse it for precise version details & sha256
            if (!updateJsonUrl.isNullOrBlank()) {
                val updateJsonResult = fetchUpdateJsonFromUrl(updateJsonUrl)
                if (updateJsonResult.isSuccess) {
                    val infoFromAssets = updateJsonResult.getOrThrow()
                    val finalNotes = if (infoFromAssets.notes.isNotBlank() && !infoFromAssets.notes.startsWith("Update to")) {
                        infoFromAssets.notes
                    } else if (releaseNotes.isNotBlank()) {
                        releaseNotes
                    } else {
                        infoFromAssets.notes
                    }

                    val resolvedVersionName = if (infoFromAssets.versionName == "1.2.3" && tagName.isNotBlank()) {
                        if (tagName.contains(".")) tagName else "1.0.$tagName"
                    } else if (infoFromAssets.versionName.isNotBlank()) {
                        infoFromAssets.versionName
                    } else if (tagName.isNotBlank()) {
                        if (tagName.contains(".")) tagName else "1.0.$tagName"
                    } else {
                        "1.0.0"
                    }

                    val resolvedVersionCode = if (infoFromAssets.versionCode > 0) {
                        infoFromAssets.versionCode
                    } else {
                        extractVersionCode(tagName)
                    }

                    return Result.success(
                        infoFromAssets.copy(
                            versionCode = resolvedVersionCode,
                            versionName = resolvedVersionName,
                            notes = finalNotes
                        )
                    )
                }
            }

            // Fallback: use GitHub release metadata directly if update.json asset isn't present
            if (apkUrl.isNullOrBlank()) {
                return Result.failure(Exception("No APK asset found in GitHub release"))
            }

            val vCode = extractVersionCode(tagName)
            val vName = if (tagName.isNotBlank()) {
                if (tagName.contains(".")) tagName else "1.0.$tagName"
            } else {
                "1.0.0"
            }

            Result.success(
                UpdateInfo(
                    versionCode = vCode,
                    versionName = vName,
                    apkUrl = apkUrl,
                    sha256 = "",
                    force = false,
                    notes = releaseNotes
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun fetchFromUpdateJson(): Result<UpdateInfo> {
        return fetchUpdateJsonFromUrl(UpdateConfig.GITHUB_RELEASES_URL)
    }

    private fun fetchUpdateJsonFromUrl(urlStr: String): Result<UpdateInfo> {
        return try {
            val connection = openConnectionWithRedirects(urlStr)
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                connection.disconnect()
                return Result.failure(Exception("HTTP Error: ${connection.responseCode}"))
            }

            val jsonText = connection.inputStream.bufferedReader().use { it.readText() }
            connection.disconnect()

            val jsonObject = JSONObject(jsonText)
            val notes = jsonObject.optString("notes")
                .ifBlank { jsonObject.optString("body") }
                .ifBlank { jsonObject.optString("changelog") }
                .ifBlank { jsonObject.optString("releaseNotes") }

            val updateInfo = UpdateInfo(
                versionCode = jsonObject.optInt("versionCode", 0),
                versionName = jsonObject.optString("versionName", ""),
                apkUrl = jsonObject.optString("apkUrl", ""),
                sha256 = jsonObject.optString("sha256", ""),
                force = jsonObject.optBoolean("force", false),
                notes = notes
            )
            Result.success(updateInfo)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun extractVersionCode(tag: String): Int {
        val cleanTag = tag.trim().removePrefix("v")
        return cleanTag.toIntOrNull() ?: 0
    }

    suspend fun downloadApk(
        updateInfo: UpdateInfo,
        destinationFile: File,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            destinationFile.parentFile?.mkdirs()
            if (destinationFile.exists()) {
                destinationFile.delete()
            }

            connection = openConnectionWithRedirects(updateInfo.apkUrl)
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                val code = connection.responseCode
                connection.disconnect()
                return@withContext Result.failure(Exception("HTTP Error: $code"))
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
                            val progress = (total.toFloat() / fileLength.toFloat()).coerceIn(0f, 1f)
                            onProgress(progress)
                        }
                    }
                }
            }
            connection.disconnect()
            Result.success(destinationFile)
        } catch (e: Exception) {
            connection?.disconnect()
            if (destinationFile.exists()) {
                destinationFile.delete()
            }
            Result.failure(e)
        }
    }

    suspend fun verifySha256(file: File, expectedSha256: String): Boolean = withContext(Dispatchers.IO) {
        val targetSha = expectedSha256.trim()
        if (targetSha.isBlank()) {
            return@withContext file.exists() && file.length() > 0
        }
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
            hash.equals(targetSha, ignoreCase = true)
        } catch (e: Exception) {
            false
        }
    }

    private fun openConnectionWithRedirects(urlStr: String, maxRedirects: Int = 5): HttpURLConnection {
        var currentUrl = urlStr
        var redirects = 0
        while (redirects < maxRedirects) {
            val url = URL(currentUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("User-Agent", "TimeLock-Android-App")

            val status = connection.responseCode
            if (status == HttpURLConnection.HTTP_MOVED_TEMP ||
                status == HttpURLConnection.HTTP_MOVED_PERM ||
                status == HttpURLConnection.HTTP_SEE_OTHER ||
                status == 307 || status == 308) {
                val newUrl = connection.getHeaderField("Location")
                if (newUrl.isNullOrBlank()) {
                    return connection
                }
                connection.disconnect()
                currentUrl = newUrl
                redirects++
            } else {
                return connection
            }
        }
        val url = URL(currentUrl)
        return (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 15000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "TimeLock-Android-App")
        }
    }
}
