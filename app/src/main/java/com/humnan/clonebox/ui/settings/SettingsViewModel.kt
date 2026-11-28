package com.humnan.clonebox.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.humnan.clonebox.data.local.PreferencesManager
import com.humnan.clonebox.data.local.ThemeMode
import com.humnan.clonebox.data.repository.CloneRepository
import com.humnan.clonebox.virtual.VirtualEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val engineName: String = "",
    val statusMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val cloneRepository: CloneRepository,
    private val virtualEngine: VirtualEngine
) : ViewModel() {

    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesManager.themeMode,
        statusMessage
    ) { mode, message ->
        SettingsUiState(
            themeMode = mode,
            engineName = virtualEngine.engineName,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(engineName = virtualEngine.engineName)
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesManager.setThemeMode(mode)
        }
    }

    fun clearAllCloneData() {
        viewModelScope.launch {
            cloneRepository.clearAllClones()
            statusMessage.value = "All clone instances and isolated data cleared."
        }
    }

    fun clearMessage() {
        statusMessage.value = null
    }
}
