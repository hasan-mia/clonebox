package com.humnan.clonebox.data.model

import android.graphics.drawable.Drawable

data class InstalledApp(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val icon: Drawable?
)

data class ClonedApp(
    val id: Long,
    val packageName: String,
    val appName: String,
    val cloneLabel: String,
    val virtualUserId: Int,
    val createdAt: Long,
    val lastLaunchedAt: Long?,
    val icon: Drawable?,
    val isHostInstalled: Boolean
)
