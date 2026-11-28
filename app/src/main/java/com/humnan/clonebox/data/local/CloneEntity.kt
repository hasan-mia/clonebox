package com.humnan.clonebox.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "clones",
    indices = [Index(value = ["packageName", "virtualUserId"], unique = true)]
)
data class CloneEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val packageName: String,
    val appName: String,
    val cloneLabel: String,
    val virtualUserId: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val lastLaunchedAt: Long? = null
)
