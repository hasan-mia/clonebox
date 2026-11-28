package com.humnan.clonebox.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CloneDao {

    @Query("SELECT * FROM clones ORDER BY createdAt DESC")
    fun observeAllClones(): Flow<List<CloneEntity>>

    @Query("SELECT * FROM clones ORDER BY createdAt DESC")
    suspend fun getAllClones(): List<CloneEntity>

    @Query("SELECT * FROM clones WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CloneEntity?

    @Query("SELECT * FROM clones WHERE packageName = :packageName ORDER BY createdAt ASC LIMIT 1")
    suspend fun getByPackage(packageName: String): CloneEntity?

    @Query("SELECT MAX(virtualUserId) FROM clones WHERE packageName = :packageName")
    suspend fun getMaxUserIdForPackage(packageName: String): Int?

    @Query("SELECT COUNT(*) FROM clones WHERE packageName = :packageName")
    suspend fun getCloneCountForPackage(packageName: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: CloneEntity): Long

    @Query("UPDATE clones SET cloneLabel = :newLabel WHERE id = :id")
    suspend fun rename(id: Long, newLabel: String)

    @Query("UPDATE clones SET lastLaunchedAt = :timestamp WHERE id = :id")
    suspend fun updateLastLaunched(id: Long, timestamp: Long)

    @Query("DELETE FROM clones WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM clones")
    suspend fun deleteAll()
}
