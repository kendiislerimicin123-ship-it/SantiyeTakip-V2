package com.santiye.takip.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santiye.takip.data.remote.WeatherResponse
import com.santiye.takip.data.repository.SiteRepository
import com.santiye.takip.data.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WeatherUiState(
    val weather: WeatherResponse? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val cityName: String = "",
    val weatherWarning: String? = null
)

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val siteRepository: SiteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun loadWeatherForSite(siteId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val site = siteRepository.getActiveSites().first()
                .find { it.id == siteId }

            if (site == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Santiye bulunamadi"
                )
                return@launch
            }

            val result = when {
                site.latitude != 0.0 && site.longitude != 0.0 ->
                    weatherRepository.getWeatherByCoords(site.latitude, site.longitude)
                site.location.isNotBlank() ->
                    weatherRepository.getWeatherByCity(site.location)
                else -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Konum bilgisi girilmemis"
                    )
                    return@launch
                }
            }

            result.fold(
                onSuccess = { weather ->
                    val warning = generateWeatherWarning(weather)
                    _uiState.value = _uiState.value.copy(
                        weather = weather,
                        isLoading = false,
                        cityName = site.location.ifBlank { weather.name },
                        weatherWarning = warning
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Hava durumu alinamadi: ${error.message}"
                    )
                }
            )
        }
    }

    fun loadWeatherByCity(city: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            weatherRepository.getWeatherByCity(city).fold(
                onSuccess = { weather ->
                    _uiState.value = _uiState.value.copy(
                        weather = weather,
                        isLoading = false,
                        cityName = city,
                        weatherWarning = generateWeatherWarning(weather)
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Sehir bulunamadi. Lutfen tekrar deneyin."
                    )
                }
            )
        }
    }

    private fun generateWeatherWarning(weather: WeatherResponse): String? {
        val warnings = mutableListOf<String>()
        val desc = weather.weather.firstOrNull()?.main?.lowercase() ?: ""

        if (desc.contains("rain") || desc.contains("drizzle")) {
            warnings.add("Yagmur bekleniyor! Beton dokum ve dis cephe islerini durdurun.")
        }
        if (desc.contains("thunderstorm")) {
            warnings.add("FIRTINA UYARISI! Iskele ve yuksek yerlerdeki calismalari durdurun!")
        }
        if (desc.contains("snow")) {
            warnings.add("Kar bekleniyor! Kayganlik onlemi alin.")
        }
        if (weather.wind.speed > 10) {
            warnings.add("Kuvvetli ruzgar (${weather.wind.speed.toInt()} m/s)! Vinc ve iskele calismalarina dikkat.")
        }
        if (weather.main.temp > 38) {
            warnings.add("Asiri sicaklik (${weather.main.temp.toInt()}C)! Isci saatlerini gozden gecirin.")
        }

        return if (warnings.isNotEmpty()) warnings.joinToString("\n") else null
    }
}