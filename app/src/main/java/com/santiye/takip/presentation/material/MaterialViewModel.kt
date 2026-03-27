package com.santiye.takip.presentation.material

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santiye.takip.data.local.entity.MaterialEntity
import com.santiye.takip.data.local.entity.WaybillEntity
import com.santiye.takip.data.local.entity.WaybillType
import com.santiye.takip.data.repository.MaterialRepository
import com.santiye.takip.data.repository.StockNotificationService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class MaterialUiState(
    val materials: List<MaterialEntity> = emptyList(),
    val filteredMaterials: List<MaterialEntity> = emptyList(),
    val lowStockMaterials: List<MaterialEntity> = emptyList(),
    val waybills: List<WaybillEntity> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String = "Tumu",
    val searchQuery: String = "",
    val showOnlyLowStock: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class MaterialViewModel @Inject constructor(
    private val repository: MaterialRepository,
    private val notificationService: StockNotificationService
) : ViewModel() {

    private val _uiState = MutableStateFlow(MaterialUiState())
    val uiState: StateFlow<MaterialUiState> = _uiState.asStateFlow()

    init {
        loadMaterials()
        loadLowStockMaterials()
    }

    private fun loadMaterials() {
        repository.getAllMaterials()
            .onEach { materials ->
                val categories = materials.map { it.category }.distinct().sorted()
                _uiState.value = _uiState.value.copy(
                    materials = materials,
                    categories = listOf("Tumu") + categories
                )
                applyFilters()
            }
            .launchIn(viewModelScope)
    }

    private fun loadLowStockMaterials() {
        repository.getLowStockMaterials()
            .onEach { lowStock ->
                _uiState.value = _uiState.value.copy(lowStockMaterials = lowStock)
            }
            .launchIn(viewModelScope)
    }

    fun loadWaybillsForMaterial(materialId: Long) {
        repository.getWaybillsByMaterial(materialId)
            .onEach { waybills ->
                _uiState.value = _uiState.value.copy(waybills = waybills)
            }
            .launchIn(viewModelScope)
    }

    fun addMaterial(name: String, unit: String, threshold: String, siteId: Long, category: String = "Genel") {
        if (name.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Malzeme adi bos birakilamaz")
            return
        }
        val thresholdValue = threshold.toDoubleOrNull() ?: 10.0
        viewModelScope.launch {
            repository.insertMaterial(
                MaterialEntity(
                    siteId = siteId,
                    name = name.trim(),
                    unit = unit.trim(),
                    lowStockThreshold = thresholdValue,
                    category = category.ifBlank { "Genel" }
                )
            )
            _uiState.value = _uiState.value.copy(successMessage = "$name eklendi")
        }
    }

    fun addIncomingWaybill(
        materialId: Long,
        quantity: String,
        supplierName: String,
        photoPath: String? = null,
        note: String = ""
    ) {
        val qty = quantity.toDoubleOrNull()
        if (qty == null || qty <= 0) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Gecerli bir miktar girin"
            )
            return
        }
        viewModelScope.launch {
            repository.insertWaybill(
                WaybillEntity(
                    materialId = materialId,
                    type = WaybillType.INCOMING,
                    quantity = qty,
                    date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                    supplierName = supplierName,
                    photoPath = photoPath,
                    note = note
                )
            )
            _uiState.value = _uiState.value.copy(
                successMessage = "Irsaliye kaydedildi, stok guncellendi"
            )
            notificationService.checkAndNotifyLowStock()
        }
    }

    fun addOutgoingUsage(materialId: Long, quantity: String, note: String = "") {
        val qty = quantity.toDoubleOrNull()
        if (qty == null || qty <= 0) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Gecerli bir miktar girin"
            )
            return
        }
        viewModelScope.launch {
            repository.insertWaybill(
                WaybillEntity(
                    materialId = materialId,
                    type = WaybillType.OUTGOING,
                    quantity = qty,
                    date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                    note = note
                )
            )
            _uiState.value = _uiState.value.copy(
                successMessage = "Kullanim kaydedildi, stok dusuldu"
            )
            notificationService.checkAndNotifyLowStock()
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }
    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        applyFilters()
    }

    fun setCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        applyFilters()
    }

    fun toggleLowStockFilter() {
        _uiState.value = _uiState.value.copy(
            showOnlyLowStock = !_uiState.value.showOnlyLowStock
        )
        applyFilters()
    }

    private fun applyFilters() {
        val state = _uiState.value
        var filtered = state.materials

        // Kategori filtresi
        if (state.selectedCategory != "Tumu") {
            filtered = filtered.filter { it.category == state.selectedCategory }
        }

        // Arama filtresi
        if (state.searchQuery.isNotBlank()) {
            filtered = filtered.filter {
                it.name.contains(state.searchQuery, ignoreCase = true)
            }
        }

        // Düşük stok filtresi
        if (state.showOnlyLowStock) {
            filtered = filtered.filter { it.currentStock <= it.lowStockThreshold }
        }

        _uiState.value = _uiState.value.copy(filteredMaterials = filtered)
    }
}