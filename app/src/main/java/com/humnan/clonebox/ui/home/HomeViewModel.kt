package com.humnan.clonebox.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.humnan.clonebox.data.model.InstalledApp
import com.humnan.clonebox.data.repository.AppRepository
import com.humnan.clonebox.data.repository.CloneRepository
import com.humnan.clonebox.virtual.VirtualResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val apps: List<InstalledApp> = emptyList(),
    val searchQuery: String = "",
    val statusMessage: String? = null
) {
    val filteredApps: List<InstalledApp>
        get() = if (searchQuery.isBlank()) {
            apps
        } else {
            apps.filter {
                it.appName.contains(searchQuery, ignoreCase = true) ||
                    it.packageName.contains(searchQuery, ignoreCase = true)
            }
        }
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val appRepository: AppRepository,
    private val cloneRepository: CloneRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadApps()
    }

    fun loadApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val installed = appRepository.getInstalledUserApps()
            _uiState.update { it.copy(isLoading = false, apps = installed) }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun cloneApp(app: InstalledApp) {
        viewModelScope.launch {
            when (val result = cloneRepository.createClone(app)) {
                is VirtualResult.Success -> {
                    _uiState.update {
                        it.copy(
                            statusMessage = "Added ${result.data.cloneLabel} to Clones. Complete the Work Profile install if prompted."
                        )
                    }
                }
                is VirtualResult.Failure -> {
                    _uiState.update {
                        it.copy(statusMessage = result.message)
                    }
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
