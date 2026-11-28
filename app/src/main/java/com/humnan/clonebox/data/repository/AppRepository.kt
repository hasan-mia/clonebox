package com.humnan.clonebox.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import com.humnan.clonebox.data.model.InstalledApp
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val packageManager: PackageManager = context.packageManager

    /**
     * Lists user-installed, launchable applications.
     * Requires QUERY_ALL_PACKAGES on Android 11+ (API 30+).
     */
    suspend fun getInstalledUserApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val apps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getInstalledApplications(
                PackageManager.ApplicationInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.getInstalledApplications(0)
        }

        apps.asSequence()
            .filter { appInfo ->
                val isUserApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) == 0
                val isNotSelf = appInfo.packageName != context.packageName
                val isLaunchable = packageManager.getLaunchIntentForPackage(appInfo.packageName) != null
                isUserApp && isNotSelf && isLaunchable
            }
            .map { appInfo ->
                val label = packageManager.getApplicationLabel(appInfo).toString()
                val versionName = getVersionName(appInfo.packageName)
                val icon = loadAppIcon(appInfo.packageName)
                InstalledApp(
                    packageName = appInfo.packageName,
                    appName = label,
                    versionName = versionName,
                    icon = icon
                )
            }
            .sortedBy { it.appName.lowercase() }
            .toList()
    }

    fun loadAppIcon(packageName: String): Drawable? = runCatching {
        packageManager.getApplicationIcon(packageName)
    }.getOrNull()

    fun isPackageInstalled(packageName: String): Boolean = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(packageName, 0)
        }
        true
    }.getOrDefault(false)

    private fun getVersionName(packageName: String): String = runCatching {
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(packageName, 0)
        }
        info.versionName ?: "1.0"
    }.getOrDefault("1.0")
}
