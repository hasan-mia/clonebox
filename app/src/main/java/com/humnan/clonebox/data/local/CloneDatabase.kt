package com.humnan.clonebox.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [CloneEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CloneDatabase : RoomDatabase() {
    abstract fun cloneDao(): CloneDao
}
