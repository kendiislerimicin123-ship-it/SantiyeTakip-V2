package com.santiye.takip.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santiye.takip.data.local.entity.SiteEntity
import com.santiye.takip.data.repository.SiteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SiteUiState(
    val sites: List<SiteEntity> = emptyList(),
    val activeSite: SiteEntity? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class SiteViewModel @Inject constructor(
    private val repository: SiteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SiteUiState())
    val uiState: StateFlow<SiteUiState> = _uiState.asStateFlow()

    init {
        loadSites()
    }

    private fun loadSites() {
        repository.getActiveSites()
            .onEach { sites ->
                _uiState.value = _uiState.value.copy(
                    sites = sites,
                    activeSite = _uiState.value.activeSite ?: sites.firstOrNull()
                )
            }
            .launchIn(viewModelScope)
    }

    fun selectSite(site: SiteEntity) {
        _uiState.value = _uiState.value.copy(activeSite = site)
    }

    fun addSite(name: String, location: String, description: String) {
        if (name.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Santiye adi bos birakilamaz"
            )
            return
        }
        viewModelScope.launch {
            val id = repository.insertSite(
                SiteEntity(
                    name = name.trim(),
                    location = location.trim(),
                    description = description.trim()
                )
            )
            val newSite = repository.getSiteById(id)
            _uiState.value = _uiState.value.copy(
                activeSite = newSite,
                successMessage = "$name olusturuldu ve secildi"
            )
        }
    }

    fun deactivateSite(siteId: Long) {
        viewModelScope.launch {
            repository.deactivateSite(siteId)
            _uiState.value = _uiState.value.copy(
                successMessage = "Santiye silindi"
            )
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }
}