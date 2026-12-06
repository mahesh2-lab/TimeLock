package com.heymahesh.timelock.update

object VersionComparator {

    /**
     * Determines if a remote update is newer than the locally installed app version.
     * Evaluates both versionCode and versionName semantically.
     */
    fun isUpdateAvailable(
        currentVersionCode: Long,
        currentVersionName: String,
        remoteVersionCode: Int,
        remoteVersionName: String,
    ): Boolean {
        // If remote versionCode is explicitly lower than current versionCode, it's not an update
        if (remoteVersionCode > 0 && currentVersionCode > 0 && remoteVersionCode < currentVersionCode) {
            return false
        }

        if (remoteVersionName.isNotBlank() && currentVersionName.isNotBlank()) {
            val semverDiff = compareSemVer(remoteVersionName, currentVersionName)
            if (semverDiff > 0) return true
            if (semverDiff < 0) return false
        }

        // If semver is equal (or version names blank), check if remote versionCode is higher
        return (remoteVersionCode > 0 && currentVersionCode > 0 && remoteVersionCode > currentVersionCode)
    }

    private fun compareSemVer(v1: String, v2: String): Int {
        val clean1 = v1.trim().removePrefix("v").takeWhile { it.isDigit() || it == '.' }
        val clean2 = v2.trim().removePrefix("v").takeWhile { it.isDigit() || it == '.' }

        val parts1 = clean1.split(".").mapNotNull { it.toIntOrNull() }
        val parts2 = clean2.split(".").mapNotNull { it.toIntOrNull() }

        val maxLen = maxOf(parts1.size, parts2.size)
        for (i in 0 until maxLen) {
            val p1 = parts1.getOrElse(i) { 0 }
            val p2 = parts2.getOrElse(i) { 0 }
            if (p1 != p2) {
                return p1.compareTo(p2)
            }
        }
        return 0
    }
}
