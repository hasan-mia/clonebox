package com.humnan.clonebox.virtual

import android.app.Application
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackbox.app.configuration.ClientConfiguration
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Concrete [VirtualEngine] backed by NewBlackbox (:Bcore, Apache-2.0).
 */
@Singleton
class BlackBoxEngineImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : VirtualEngine {

    override val engineName: String = "BlackBox Virtual Container (Apache-2.0)"
    override val isStubMode: Boolean = false

    override fun attachBaseContext(base: Context) {
        runCatching {
            BlackBoxCore.get().doAttachBaseContext(
                base,
                object : ClientConfiguration() {
                    override fun getHostPackageName(): String = base.packageName
                    override fun isHideRoot(): Boolean = false
                }
            )
        }
    }

    override fun initialize(application: Application) {
        runCatching {
            BlackBoxCore.get().doCreate()
        }
    }

    override suspend fun installPackageAsUser(packageName: String, userId: Int): VirtualResult<Unit> {
        return runCatching {
            val result = BlackBoxCore.get().installPackageAsUser(packageName, userId)
            if (result.success) {
                VirtualResult.Success(Unit)
            } else {
                VirtualResult.Failure(result.msg ?: "BlackBox installPackageAsUser failed.")
            }
        }.getOrElse { err ->
            VirtualResult.Failure("BlackBox install failed: ${err.message}", err)
        }
    }

    override suspend fun launchPackage(packageName: String, userId: Int): VirtualResult<String> {
        return runCatching {
            val launched = BlackBoxCore.get().launchApk(packageName, userId)
            if (launched) {
                VirtualResult.Success("Launched $packageName (User #$userId)")
            } else {
                VirtualResult.Failure("BlackBox failed to launch $packageName (User #$userId).")
            }
        }.getOrElse { err ->
            VirtualResult.Failure("BlackBox launch failed: ${err.message}", err)
        }
    }

    override suspend fun uninstallPackageAsUser(packageName: String, userId: Int): VirtualResult<Unit> {
        return runCatching {
            BlackBoxCore.get().uninstallPackageAsUser(packageName, userId)
            VirtualResult.Success(Unit)
        }.getOrElse { err ->
            VirtualResult.Failure("BlackBox uninstall failed: ${err.message}", err)
        }
    }

    override suspend fun clearAllData(): VirtualResult<Unit> {
        return runCatching {
            val blackBoxDir = File(context.filesDir.parentFile, "blackbox")
            if (blackBoxDir.exists()) {
                blackBoxDir.deleteRecursively()
            }
            VirtualResult.Success(Unit)
        }.getOrElse { err ->
            VirtualResult.Failure("Failed to wipe BlackBox storage: ${err.message}", err)
        }
    }

    override fun getVirtualDataPath(packageName: String, userId: Int): String {
        return File(context.filesDir.parentFile, "blackbox/data/user/$userId/$packageName").absolutePath
    }
}
