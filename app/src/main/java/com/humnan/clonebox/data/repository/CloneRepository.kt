package com.humnan.clonebox.data.repository

import com.humnan.clonebox.data.local.CloneDao
import com.humnan.clonebox.data.local.CloneEntity
import com.humnan.clonebox.data.model.ClonedApp
import com.humnan.clonebox.data.model.InstalledApp
import com.humnan.clonebox.virtual.VirtualEngine
import com.humnan.clonebox.virtual.VirtualResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloneRepository @Inject constructor(
    private val cloneDao: CloneDao,
    private val appRepository: AppRepository,
    private val virtualEngine: VirtualEngine
) {
    fun observeClonedApps(): Flow<List<ClonedApp>> =
        cloneDao.observeAllClones().map { entities ->
            entities.map { entity ->
                ClonedApp(
                    id = entity.id,
                    packageName = entity.packageName,
                    appName = entity.appName,
                    cloneLabel = entity.cloneLabel,
                    virtualUserId = entity.virtualUserId,
                    createdAt = entity.createdAt,
                    lastLaunchedAt = entity.lastLaunchedAt,
                    icon = appRepository.loadAppIcon(entity.packageName),
                    isHostInstalled = appRepository.isPackageInstalled(entity.packageName)
                )
            }
        }

    suspend fun createClone(app: InstalledApp): VirtualResult<ClonedApp> = withContext(Dispatchers.IO) {
        // One Work Profile means one isolated copy per package. Reuse an existing
        // row when the user retries an install instead of creating duplicate cards.
        val existing = cloneDao.getByPackage(app.packageName)
        val entity = existing ?: run {
            val nextUserId = (cloneDao.getMaxUserIdForPackage(app.packageName) ?: -1) + 1
            val newEntity = CloneEntity(
                packageName = app.packageName,
                appName = app.appName,
                cloneLabel = "${app.appName} (Clone ${nextUserId + 1})",
                virtualUserId = nextUserId
            )
            newEntity.copy(id = cloneDao.insert(newEntity))
        }

        // Persist first so the requested clone remains visible even if Android
        // rejects or delays the cross-profile installer handoff.
        when (val result = virtualEngine.installPackageAsUser(app.packageName, entity.virtualUserId)) {
            is VirtualResult.Failure -> result
            is VirtualResult.Success -> VirtualResult.Success(
                ClonedApp(
                    id = entity.id,
                    packageName = entity.packageName,
                    appName = entity.appName,
                    cloneLabel = entity.cloneLabel,
                    virtualUserId = entity.virtualUserId,
                    createdAt = entity.createdAt,
                    lastLaunchedAt = entity.lastLaunchedAt,
                    icon = app.icon,
                    isHostInstalled = true
                )
            )
        }
    }

    suspend fun launchClone(cloneId: Long): VirtualResult<String> = withContext(Dispatchers.IO) {
        val entity = cloneDao.getById(cloneId)
            ?: return@withContext VirtualResult.Failure("Clone record not found.")

        val result = virtualEngine.launchPackage(entity.packageName, entity.virtualUserId)
        if (result is VirtualResult.Success) {
            cloneDao.updateLastLaunched(cloneId, System.currentTimeMillis())
        }
        result
    }

    suspend fun launchCloneByPackageAndUser(packageName: String, userId: Int): VirtualResult<String> =
        withContext(Dispatchers.IO) {
            virtualEngine.launchPackage(packageName, userId)
        }

    suspend fun renameClone(cloneId: Long, newLabel: String) = withContext(Dispatchers.IO) {
        val trimmed = newLabel.trim()
        if (trimmed.isNotEmpty()) {
            cloneDao.rename(cloneId, trimmed)
        }
    }

    suspend fun deleteClone(clone: ClonedApp): VirtualResult<Unit> = withContext(Dispatchers.IO) {
        val engineResult = virtualEngine.uninstallPackageAsUser(clone.packageName, clone.virtualUserId)
        cloneDao.deleteById(clone.id)
        engineResult
    }

    suspend fun clearAllClones(): VirtualResult<Unit> = withContext(Dispatchers.IO) {
        val all = cloneDao.getAllClones()
        all.forEach { entity ->
            virtualEngine.uninstallPackageAsUser(entity.packageName, entity.virtualUserId)
        }
        virtualEngine.clearAllData()
        cloneDao.deleteAll()
        VirtualResult.Success(Unit)
    }
}
