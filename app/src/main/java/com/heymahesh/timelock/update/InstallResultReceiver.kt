package com.heymahesh.timelock.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.util.Log
import java.io.File

class InstallResultReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_INSTALL_COMPLETE = "com.heymahesh.timelock.INSTALL_COMPLETE"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_INSTALL_COMPLETE || intent.action == "${context.packageName}.INSTALL_COMPLETE") {
            val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
            val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
            val apkPath = intent.getStringExtra("apk_path")

            when (status) {
                PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                    val confirmationIntent = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(Intent.EXTRA_INTENT)
                    }
                    if (confirmationIntent != null) {
                        confirmationIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(confirmationIntent)
                    }
                }
                PackageInstaller.STATUS_SUCCESS -> {
                    Log.d("Update", "Install succeeded!")
                }
                else -> {
                    Log.e("Update", "PackageInstaller failed status=$status: $message. Fallback to Intent installer...")
                    if (!apkPath.isNullOrBlank()) {
                        val apkFile = File(apkPath)
                        if (apkFile.exists()) {
                            ApkInstaller.installViaIntent(context, apkFile)
                        }
                    }
                }
            }
        }
    }
}
