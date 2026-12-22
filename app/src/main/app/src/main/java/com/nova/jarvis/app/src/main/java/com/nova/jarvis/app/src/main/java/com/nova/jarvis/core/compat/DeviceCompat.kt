package com.nova.jarvis.core.compat

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.StringRes
import com.nova.jarvis.R

/**
 * Checks which vendor services exist on the device, without depending on them.
 * Google Play Services and Huawei Mobile Services are NOT assumed to work.
 * Reminders use AlarmManager, which needs neither.
 */
object DeviceCompat {

    data class Report(
        val androidRelease: String,
        val apiLevel: Int,
        val hasGoogleServices: Boolean,
        val hasHuaweiServices: Boolean,
        @StringRes val recommendation: Int
    )

    fun check(context: Context): Report {
        val pm = context.packageManager
        val gms = pm.hasPackage("com.google.android.gms")
        val huawei = pm.hasPackage("com.huawei.hwid") || pm.hasPackage("com.huawei.hms")
        val rec = when {
            huawei -> R.string.rec_huawei
            gms -> R.string.rec_gms
            else -> R.string.rec_none
        }
        return Report(
            androidRelease = Build.VERSION.RELEASE,
            apiLevel = Build.VERSION.SDK_INT,
            hasGoogleServices = gms,
            hasHuaweiServices = huawei,
            recommendation = rec
        )
    }

    private fun PackageManager.hasPackage(name: String): Boolean = try {
        @Suppress("DEPRECATION")
        getPackageInfo(name, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}
