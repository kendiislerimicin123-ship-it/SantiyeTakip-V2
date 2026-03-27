package com.santiye.takip.presentation.material

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.santiye.takip.data.local.entity.MaterialEntity
import com.santiye.takip.presentation.WaybillImagePicker
import com.santiye.takip.presentation.Screen

val PRESET_MATERIALS = listOf(
    Triple("Cimento", "Torba", "Yapi Malzemesi"),
    Triple("Demir (8mm)", "Ton", "Demir & Celik"),
    Triple("Demir (10mm)", "Ton", "Demir & Celik"),
    Triple("Demir (12mm)", "Ton", "Demir & Celik"),
    Triple("Demir (16mm)", "Ton", "Demir & Celik"),
    Triple("Demir (20mm)", "Ton", "Demir & Celik"),
    Triple("Kum", "m3", "Agrega"),
    Triple("Cakil", "m3", "Agrega"),
    Triple("Micir", "m3", "Agrega"),
    Triple("Tugla", "Adet", "Yapi Malzemesi"),
    Triple("Gazbeton", "Adet", "Yapi Malzemesi"),
    Triple("Briket", "Adet", "Yapi Malzemesi"),
    Triple("Ahsap Kalip", "m2", "Kalip & Iskele"),
    Triple("Kontrplak", "Adet", "Kalip & Iskele"),
    Triple("Hazir Beton", "m3", "Beton"),
    Triple("Su Borusu", "Metre", "Tesisat"),
    Triple("Elektrik Kablosu", "Metre", "Elektrik"),
    Triple("Civi", "Kg", "Baglanti"),
    Triple("Vida", "Kutu", "Baglanti"),
    Triple("Alci", "Torba", "Ic Mekan"),
    Triple("Siva", "Torba", "Ic Mekan"),
    Triple("Boya", "Kg", "Ic Mekan"),
    Triple("Seramik", "m2", "Kaplama"),
    Triple("Fayans", "m2", "Kaplama"),
    Triple("Diger", "Adet", "Genel")
)

val MATERIAL_CATEGORIES = listOf(
    "Genel", "Yapi Malzemesi", "Demir & Celik", "Agrega",
    "Beton", "Kalip & Iskele", "Tesisat", "Elektrik",
    "Baglanti", "Ic Mekan", "Kaplama"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialScreen(
    navController: NavController,
    siteId: Long,
    viewModel: MaterialViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddMaterialDialog by remember { mutableStateOf(false) }
    var showWaybillDialog by remember { mutableStateOf(false) }
    var showUsageDialog by remember { mutableStateOf(false) }
    var selectedMaterial by remember { mutableStateOf<MaterialEntity?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    val displayMaterials = if (uiState.filteredMaterials.isEmpty() &&
        uiState.searchQuery.isBlank() &&
        uiState.selectedCategory == "Tumu" &&
        !uiState.showOnlyLowStock
    ) {
        uiState.materials
    } else {
        uiState.filteredMaterials
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Malzeme & Irsaliye") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    // Düşük stok filtre butonu
                    IconButton(onClick = { viewModel.toggleLowStockFilter() }) {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = "Dusuk Stok",
                            tint = if (uiState.showOnlyLowStock)
                                MaterialTheme.colorScheme.error
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddMaterialDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Malzeme Ekle")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            item {
                MaterialSummaryCard(
                    totalMaterials = uiState.materials.size,
                    lowStockCount = uiState.lowStockMaterials.size
                )
            }

            if (uiState.lowStockMaterials.isNotEmpty() && !uiState.showOnlyLowStock) {
                item {
                    LowStockWarningCard(materials = uiState.lowStockMaterials)
                }
            }

            // Arama
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    label = { Text("Malzeme Ara...") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Temizle")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Kategori filtreleri
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.categories.forEach { category ->
                        FilterChip(
                            selected = uiState.selectedCategory == category,
                            onClick = { viewModel.setCategory(category) },
                            label = { Text(category, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }

            // Aktif filtreler bilgisi
            if (uiState.showOnlyLowStock || uiState.selectedCategory != "Tumu" || uiState.searchQuery.isNotBlank()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${displayMaterials.size} sonuc",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = {
                            viewModel.setSearchQuery("")
                            viewModel.setCategory("Tumu")
                            if (uiState.showOnlyLowStock) viewModel.toggleLowStockFilter()
                        }) {
                            Text("Filtreleri Temizle", fontSize = 12.sp)
                        }
                    }
                }
            } else {
                item {
                    Text(
                        text = "Malzemeler (${displayMaterials.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }

            if (displayMaterials.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (uiState.searchQuery.isBlank() && uiState.selectedCategory == "Tumu")
                                "Henuz malzeme eklenmemis.\nSag alttaki + butonuna basin."
                            else
                                "Arama kriterlerine uygun malzeme bulunamadi.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                items(displayMaterials) { material ->
                    MaterialCard(
                        material = material,
                        onWaybillClick = {
                            selectedMaterial = material
                            showWaybillDialog = true
                        },
                        onUsageClick = {
                            selectedMaterial = material
                            showUsageDialog = true
                        },
                        onDetailClick = {
                            navController.navigate(Screen.Waybill.createRoute(material.id))
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    if (showAddMaterialDialog) {
        AddMaterialDialog(
            existingMaterials = uiState.materials.map { it.name },
            onDismiss = { showAddMaterialDialog = false },
            onAdd = { name, unit, threshold, category ->
                viewModel.addMaterial(name, unit, threshold, siteId, category)
                showAddMaterialDialog = false
            }
        )
    }

    if (showWaybillDialog && selectedMaterial != null) {
        AddWaybillDialog(
            material = selectedMaterial!!,
            onDismiss = { showWaybillDialog = false },
            onAdd = { quantity, supplier, note, photoPath ->
                viewModel.addIncomingWaybill(
                    materialId = selectedMaterial!!.id,
                    quantity = quantity,
                    supplierName = supplier,
                    photoPath = photoPath,
                    note = note
                )
                showWaybillDialog = false
            }
        )
    }

    if (showUsageDialog && selectedMaterial != null) {
        AddUsageDialog(
            material = selectedMaterial!!,
            onDismiss = { showUsageDialog = false },
            onAdd = { quantity, note ->
                viewModel.addOutgoingUsage(
                    materialId = selectedMaterial!!.id,
                    quantity = quantity,
                    note = note
                )
                showUsageDialog = false
            }
        )
    }
}

@Composable
fun MaterialSummaryCard(totalMaterials: Int, lowStockCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$totalMaterials",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Toplam Malzeme",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            VerticalDivider(modifier = Modifier.height(50.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$lowStockCount",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (lowStockCount > 0)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Dusuk Stok",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
fun LowStockWarningCard(materials: List<MaterialEntity>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Dusuk Stok Uyarisi!",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            materials.forEach { material ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "• ${material.name}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        "${material.currentStock} ${material.unit} kaldi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun MaterialCard(
    material: MaterialEntity,
    onWaybillClick: () -> Unit,
    onUsageClick: () -> Unit,
    onDetailClick: () -> Unit
) {
    val isLowStock = material.currentStock <= material.lowStockThreshold
    val stockPercent = if (material.lowStockThreshold > 0) {
        (material.currentStock / (material.lowStockThreshold * 3)).coerceIn(0.0, 1.0).toFloat()
    } else 1f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = material.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        if (isLowStock) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Birim: ${material.unit}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        // Kategori chip
                        if (material.category.isNotBlank() && material.category != "Genel") {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = material.category,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
                TextButton(onClick = onDetailClick) {
                    Text("Hareketler", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Stok: ${material.currentStock} ${material.unit}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isLowStock)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Min: ${material.lowStockThreshold} ${material.unit}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { stockPercent },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = if (isLowStock)
                    MaterialTheme.colorScheme.error
                else
                    MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onWaybillClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Irsaliye", fontSize = 13.sp)
                }
                Button(
                    onClick = onUsageClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Icon(
                        Icons.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Kullanim", fontSize = 13.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMaterialDialog(
    existingMaterials: List<String>,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String) -> Unit
) {
    var selectedPreset by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    var customMode by remember { mutableStateOf(false) }
    var customName by remember { mutableStateOf("") }
    var customUnit by remember { mutableStateOf("") }
    var customCategory by remember { mutableStateOf("Genel") }
    var threshold by remember { mutableStateOf("10") }
    var showDropdown by remember { mutableStateOf(false) }
    var showCategoryDropdown by remember { mutableStateOf(false) }

    val availablePresets = PRESET_MATERIALS.filter { preset ->
        !existingMaterials.contains(preset.first)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Malzeme Ekle") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!customMode) {
                    item {
                        Text(
                            "Malzeme Seciniz",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    item {
                        ExposedDropdownMenuBox(
                            expanded = showDropdown,
                            onExpandedChange = { showDropdown = it }
                        ) {
                            OutlinedTextField(
                                value = selectedPreset?.first ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Malzeme Sec") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                        expanded = showDropdown
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = showDropdown,
                                onDismissRequest = { showDropdown = false }
                            ) {
                                availablePresets.forEach { preset ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(preset.first)
                                                Text(
                                                    "${preset.second} • ${preset.third}",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        },
                                        onClick = {
                                            selectedPreset = preset
                                            showDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = { customMode = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Listede Yok, Kendim Tanimla")
                        }
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Ozel Malzeme Tanimi",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            TextButton(onClick = {
                                customMode = false
                                customName = ""
                                customUnit = ""
                            }) {
                                Text("Listeye Don")
                            }
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it },
                            label = { Text("Malzeme Adi") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = customUnit,
                            onValueChange = { customUnit = it },
                            label = { Text("Birim (Torba, Ton, m3...)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                    // Kategori seçimi
                    item {
                        ExposedDropdownMenuBox(
                            expanded = showCategoryDropdown,
                            onExpandedChange = { showCategoryDropdown = it }
                        ) {
                            OutlinedTextField(
                                value = customCategory,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Kategori") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                        expanded = showCategoryDropdown
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = showCategoryDropdown,
                                onDismissRequest = { showCategoryDropdown = false }
                            ) {
                                MATERIAL_CATEGORIES.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat) },
                                        onClick = {
                                            customCategory = cat
                                            showCategoryDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = threshold,
                        onValueChange = { threshold = it },
                        label = { Text("Dusuk Stok Uyari Esigi") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (customMode) {
                    if (customName.isNotBlank() && customUnit.isNotBlank()) {
                        onAdd(customName, customUnit, threshold, customCategory)
                    }
                } else {
                    selectedPreset?.let { preset ->
                        onAdd(preset.first, preset.second, threshold, preset.third)
                    }
                }
            }) {
                Text("Ekle")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Iptal") }
        }
    )
}

@Composable
fun AddWaybillDialog(
    material: MaterialEntity,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String?) -> Unit
) {
    var quantity by remember { mutableStateOf("") }
    var supplier by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var photoPath by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Irsaliye Girisi", fontWeight = FontWeight.Bold)
                Text(
                    material.name,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Mevcut Stok")
                            Text(
                                "${material.currentStock} ${material.unit}",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("Gelen Miktar (${material.unit})") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                item {
                    OutlinedTextField(
                        value = supplier,
                        onValueChange = { supplier = it },
                        label = { Text("Tedarikci / Firma") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Not") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    WaybillImagePicker(
                        currentPhotoPath = photoPath,
                        onPhotoSelected = { path -> photoPath = path },
                        onPhotoRemoved = { photoPath = null }
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (quantity.isNotBlank()) onAdd(quantity, supplier, note, photoPath)
            }) { Text("Kaydet") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Iptal") }
        }
    )
}

@Composable
fun AddUsageDialog(
    material: MaterialEntity,
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit
) {
    var quantity by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Kullanim Girisi", fontWeight = FontWeight.Bold)
                Text(
                    material.name,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Mevcut Stok")
                        Text(
                            "${material.currentStock} ${material.unit}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Kullanilan Miktar (${material.unit})") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Not / Kullanim Yeri") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (quantity.isNotBlank()) onAdd(quantity, note)
            }) { Text("Kaydet") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Iptal") }
        }
    )
}