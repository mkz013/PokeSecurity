package app.ktsec1.util

import android.content.Context
import android.util.Log
import java.io.File

object RootCheck {

    private const val TAG = "RootCheck"

    /**
     * Checks if the device is rooted by looking for common root indicators
     * Note: This is a basic implementation and can be bypassed by Frida/runtime patching
     */
    fun isDeviceRooted(context: Context): Boolean {
        Log.d(TAG, "Starting root detection check...")

        val suBinaryFound = checkForSuBinary()
        val rootAppsFound = checkForRootApps(context)
        val rootFilesFound = checkForRootManagementFiles()

        val isRooted = suBinaryFound || rootAppsFound || rootFilesFound

        Log.d(TAG, "Root detection results - SU Binary: $suBinaryFound, Root Apps: $rootAppsFound, Root Files: $rootFilesFound, Overall: $isRooted")

        return isRooted
    }

    /**
     * Force root detection to return true for testing purposes
     * This can be used to demo the root blocking functionality
     */
    fun forceRootDetectionForDemo(): Boolean {
        Log.d(TAG, "DEMO: Forcing root detection to return true")
        return true
    }

    private fun checkForSuBinary(): Boolean {
        val paths = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/su/bin/su"
        )

        return paths.any { path ->
            try {
                File(path).exists()
            } catch (e: Exception) {
                false
            }
        }
    }

    private fun checkForRootApps(context: Context): Boolean {
        val rootApps = arrayOf(
            "com.noshufou.android.su",
            "com.noshufou.android.su.elite",
            "eu.chainfire.supersu",
            "com.koushikdutta.superuser",
            "com.thirdparty.superuser",
            "com.yellowes.su",
            "com.koushikdutta.rommanager",
            "com.dimonvideo.luckypatcher",
            "com.chelpus.lackypatch",
            "com.ramdroid.appquarantine",
            "com.topjohnwu.magisk"
        )

        return rootApps.any { packageName ->
            try {
                context.packageManager.getPackageInfo(packageName, 0)
                true
            } catch (e: Exception) {
                false
            }
        }
    }

    private fun checkForRootManagementFiles(): Boolean {
        val files = arrayOf(
            "/system/etc/init.d/99SuperSUDaemon",
            "/dev/com.koushikdutta.superuser.daemon/",
            "/system/etc/.has_su_daemon",
            "/system/etc/.installed_su_daemon",
            "/dev/com.koushikdutta.superuser.daemon/"
        )

        return files.any { path ->
            try {
                File(path).exists()
            } catch (e: Exception) {
                false
            }
        }
    }
}
