package com.santiye.takip.presentation

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santiye.takip.data.local.entity.SitePhotoEntity
import com.santiye.takip.data.repository.SitePhotoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class GalleryUiState(
    val photos: List<SitePhotoEntity> = emptyList(),
    val photoDates: List<String> = emptyList(),
    val selectedDate: String? = null,
    val photoCount: Int = 0,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class GalleryViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: SitePhotoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GalleryUiState())
    val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()

    private var currentSiteId: Long = 0L

    fun loadGallery(siteId: Long) {
        currentSiteId = siteId

        repository.getPhotosBySite(siteId)
            .onEach { photos ->
                _uiState.value = _uiState.value.copy(photos = photos)
            }
            .launchIn(viewModelScope)

        repository.getPhotoDates(siteId)
            .onEach { dates ->
                _uiState.value = _uiState.value.copy(photoDates = dates)
            }
            .launchIn(viewModelScope)

        repository.getPhotoCount(siteId)
            .onEach { count ->
                _uiState.value = _uiState.value.copy(photoCount = count)
            }
            .launchIn(viewModelScope)
    }

    fun addPhoto(uri: Uri, description: String) {
        viewModelScope.launch {
            try {
                val photoPath = savePhotoToStorage(uri)
                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                repository.insertPhoto(
                    SitePhotoEntity(
                        siteId = currentSiteId,
                        date = today,
                        photoPath = photoPath,
                        description = description
                    )
                )
                _uiState.value = _uiState.value.copy(
                    successMessage = "Fotograf kaydedildi"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Fotograf kaydedilemedi: ${e.message}"
                )
            }
        }
    }

    fun deletePhoto(photo: SitePhotoEntity) {
        viewModelScope.launch {
            // Dosyayı da sil
            val file = File(photo.photoPath)
            if (file.exists()) file.delete()
            repository.deletePhoto(photo)
        }
    }

    fun setSelectedDate(date: String?) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            successMessage = null,
            errorMessage = null
        )
    }

    private fun savePhotoToStorage(uri: Uri): String {
        val galleryDir = File(
            context.getExternalFilesDir(null),
            "santiye_galeri"
        )
        galleryDir.mkdirs()
        val fileName = "foto_${System.currentTimeMillis()}.jpg"
        val destFile = File(galleryDir, fileName)
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        return destFile.absolutePath
    }
}