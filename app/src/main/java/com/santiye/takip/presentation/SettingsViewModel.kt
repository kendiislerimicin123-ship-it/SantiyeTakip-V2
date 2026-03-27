package com.santiye.takip.presentation

import androidx.lifecycle.ViewModel
import com.santiye.takip.data.repository.PinManager
import com.santiye.takip.data.repository.ThemePreferences
import com.santiye.takip.ui.theme.AppTheme
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class SettingsUiState(
    val currentPin: String = "",
    val successMessage: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val pinManager: PinManager,
    private val themePreferences: ThemePreferences
) : ViewModel() {

    val currentTheme = themePreferences.appTheme

    fun setTheme(theme: AppTheme) {
        themePreferences.setTheme(theme)
    }

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun changePin(currentPin: String, newPin: String, confirmPin: String) {
        when {
            !pinManager.verifyPin(currentPin) -> {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Mevcut PIN yanlis!"
                )
            }
            newPin.length < 4 -> {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Yeni PIN en az 4 haneli olmali!"
                )
            }
            newPin != confirmPin -> {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Yeni PIN'ler eslesmıyor!"
                )
            }
            else -> {
                pinManager.setPin(newPin)
                _uiState.value = _uiState.value.copy(
                    successMessage = "PIN basariyla degistirildi!"
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            successMessage = null,
            errorMessage = null
        )
    }
}