package com.heymahesh.timelock.update

data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val sha256: String = "",
    val force: Boolean = false,
    val notes: String = ""
)
