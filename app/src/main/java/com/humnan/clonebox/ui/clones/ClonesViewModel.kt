package com.humnan.clonebox.ui.clones

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.humnan.clonebox.data.model.ClonedApp
import com.humnan.clonebox.data.repository.CloneRepository
import com.humnan.clonebox.util.ShortcutHelper
import com.humnan.clonebox.virtual.VirtualEngine
import com.humnan.clonebox.virtual.VirtualResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ClonesUiState(
    val clones: List<ClonedApp> = emptyList(),
    val engineName: String = "",
    val statusMessage: String? = null
)

@HiltViewModel
class ClonesViewModel @Inject constructor(
    private val cloneRepository: CloneRepository,
    private val virtualEngine: VirtualEngine
) : ViewModel() {

    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ClonesUiState> = combine(
        cloneRepository.observeClonedApps(),
        statusMessage
    ) { clones, message ->
        ClonesUiState(
            clones = clones,
            engineName = virtualEngine.engineName,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ClonesUiState(engineName = virtualEngine.engineName)
    )

    fun launchClone(clone: ClonedApp) {
        viewModelScope.launch {
            when (val result = cloneRepository.launchClone(clone.id)) {
                is VirtualResult.Success -> statusMessage.value = result.data
                is VirtualResult.Failure -> statusMessage.value = result.message
            }
        }
    }

    fun renameClone(clone: ClonedApp, newLabel: String) {
        viewModelScope.launch {
            cloneRepository.renameClone(clone.id, newLabel)
            statusMessage.value = "Renamed to ${newLabel.trim()}"
        }
    }

    fun deleteClone(clone: ClonedApp) {
        viewModelScope.launch {
            when (val result = cloneRepository.deleteClone(clone)) {
                is VirtualResult.Success -> statusMessage.value = "Deleted ${clone.cloneLabel} and cleared its data."
                is VirtualResult.Failure -> statusMessage.value = result.message
            }
        }
    }

    fun pinShortcut(context: Context, clone: ClonedApp) {
        val result = ShortcutHelper.pinCloneShortcut(context, clone)
        statusMessage.value = result.getOrElse { it.message ?: "Unable to pin shortcut." }
    }

    fun clearMessage() {
        statusMessage.value = null
    }
}
