package com.humnan.clonebox.virtual

import android.app.Application
import android.content.Context

sealed class VirtualResult<out T> {
    data class Success<T>(val data: T) : VirtualResult<T>()
    data class Failure(val message: String, val cause: Throwable? = null) : VirtualResult<Nothing>()
}

interface VirtualEngine {
    val engineName: String
    val isStubMode: Boolean

    fun attachBaseContext(base: Context)
    fun initialize(application: Application)
    suspend fun installPackageAsUser(packageName: String, userId: Int): VirtualResult<Unit>
    suspend fun launchPackage(packageName: String, userId: Int): VirtualResult<String>
    suspend fun uninstallPackageAsUser(packageName: String, userId: Int): VirtualResult<Unit>
    suspend fun clearAllData(): VirtualResult<Unit>
    fun getVirtualDataPath(packageName: String, userId: Int): String
}
