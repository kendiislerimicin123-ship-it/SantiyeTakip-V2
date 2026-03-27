package com.santiye.takip.presentation.worker

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.santiye.takip.data.local.entity.AdvanceEntity
import com.santiye.takip.data.local.entity.WorkerEntity
import com.santiye.takip.presentation.Screen
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerScreen(
    navController: NavController,
    siteId: Long,
    viewModel: WorkerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddForm by remember { mutableStateOf(false) }
    var editingWorker by remember { mutableStateOf<WorkerEntity?>(null) }
    var showAdvanceDialog by remember { mutableStateOf(false) }
    var selectedWorker by remember { mutableStateOf<WorkerEntity?>(null) }
    var collapsedTeams by remember { mutableStateOf<Set<String>>(emptySet()) }
    val snackbarHostState = remember { SnackbarHostState() }

    val groupedWorkers = uiState.workers.groupBy { it.team }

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

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Personel Yonetimi") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingWorker = null
                    showAddForm = true
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Isci Ekle")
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
                WorkerSummaryCard(
                    totalWorkers = uiState.workers.size,
                    totalTeams = groupedWorkers.size
                )
            }

            if (groupedWorkers.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                collapsedTeams = if (collapsedTeams.size == groupedWorkers.size) {
                                    emptySet()
                                } else {
                                    groupedWorkers.keys.toSet()
                                }
                            }
                        ) {
                            Icon(
                                if (collapsedTeams.size == groupedWorkers.size)
                                    Icons.Filled.KeyboardArrowDown
                                else
                                    Icons.Filled.KeyboardArrowUp,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (collapsedTeams.size == groupedWorkers.size)
                                    "Tumunu Ac"
                                else
                                    "Tumunu Kapat",
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            groupedWorkers.forEach { (team, workers) ->
                item {
                    TeamHeader(
                        teamName = team,
                        workerCount = workers.size,
                        isCollapsed = collapsedTeams.contains(team),
                        onToggle = {
                            collapsedTeams = if (collapsedTeams.contains(team)) {
                                collapsedTeams - team
                            } else {
                                collapsedTeams + team
                            }
                        }
                    )
                }
                if (!collapsedTeams.contains(team)) {
                    items(workers) { worker ->
                        WorkerCard(
                            worker = worker,
                            onEditClick = {
                                editingWorker = worker
                                showAddForm = true
                            },
                            onAdvanceClick = {
                                selectedWorker = worker
                                viewModel.loadAdvancesForWorker(worker.id)
                                showAdvanceDialog = true
                            },
                            onDeleteClick = {
                                viewModel.deactivateWorker(worker.id)
                            },
                            onDetailClick = {
                                navController.navigate(
                                    Screen.WorkerDetail.createRoute(worker.id)
                                )
                            }
                        )
                    }
                }
            }

            if (uiState.workers.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Henuz isci eklenmemis.\nSag alttaki + butonuna basin.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    if (showAddForm) {
        WorkerFormDialog(
            worker = editingWorker,
            existingTeams = uiState.teams,
            onDismiss = { showAddForm = false },
            onSave = { firstName, lastName, jobTitle, dailyWage, phone, team, monthlyWage ->
                if (editingWorker != null) {
                    viewModel.updateWorker(
                        editingWorker!!.copy(
                            firstName = firstName,
                            lastName = lastName,
                            jobTitle = jobTitle,
                            dailyWage = dailyWage.toDoubleOrNull() ?: 0.0,
                            monthlyWage = monthlyWage.toDoubleOrNull() ?: 0.0,
                            phone = phone,
                            team = team.ifBlank { "Genel" }
                        )
                    )
                } else {
                    viewModel.addWorker(
                        firstName, lastName, jobTitle,
                        dailyWage, phone, team, siteId,
                        monthlyWage.toDoubleOrNull() ?: 0.0
                    )
                }
                showAddForm = false
            }
        )
    }

    if (showAdvanceDialog && selectedWorker != null) {
        AdvanceDialog(
            worker = selectedWorker!!,
            advances = viewModel.advances.collectAsState().value,
            onDismiss = { showAdvanceDialog = false },
            onAddAdvance = { amount, date, desc ->
                viewModel.addAdvance(selectedWorker!!.id, amount, date, desc)
            },
            onDeleteAdvance = { viewModel.deleteAdvance(it) }
        )
    }
}

@Composable
fun WorkerSummaryCard(totalWorkers: Int, totalTeams: Int) {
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
                    text = "$totalWorkers",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Toplam Isci",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            VerticalDivider(modifier = Modifier.height(50.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$totalTeams",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Ekip",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
fun TeamHeader(
    teamName: String,
    workerCount: Int,
    isCollapsed: Boolean = false,
    onToggle: () -> Unit = {}
) {
    Card(
        onClick = onToggle,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
                .copy(alpha = 0.7f)
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = teamName,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$workerCount kisi",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                if (isCollapsed) Icons.Filled.KeyboardArrowDown
                else Icons.Filled.KeyboardArrowUp,
                contentDescription = if (isCollapsed) "Ac" else "Kapat",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun WorkerCard(
    worker: WorkerEntity,
    onEditClick: () -> Unit,
    onAdvanceClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDetailClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${worker.firstName} ${worker.lastName}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = worker.jobTitle,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (worker.monthlyWage > 0) {
                        Text(
                            text = "Aylik: ${worker.monthlyWage} TL",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Gunluk: ${String.format("%.2f", worker.dailyWage)} TL",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "Yevmiye: ${worker.dailyWage} TL/gun",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (worker.phone.isNotBlank()) {
                        Text(
                            text = worker.phone,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row {
                    IconButton(onClick = onEditClick) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = "Duzenle",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            if (expanded) Icons.Filled.KeyboardArrowUp
                            else Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Detay"
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = onDetailClick,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Text("Detay", fontSize = 12.sp)
                        }
                        Button(
                            onClick = onAdvanceClick,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Text("Avans", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onDeleteClick,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Cikar", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerFormDialog(
    worker: WorkerEntity?,
    existingTeams: List<String>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String) -> Unit
) {
    var firstName by remember { mutableStateOf(worker?.firstName ?: "") }
    var lastName by remember { mutableStateOf(worker?.lastName ?: "") }
    var jobTitle by remember { mutableStateOf(worker?.jobTitle ?: "") }
    var dailyWage by remember { mutableStateOf(
        if ((worker?.dailyWage ?: 0.0) != 0.0) worker?.dailyWage?.toString() ?: "" else ""
    ) }
    var monthlyWage by remember { mutableStateOf(
        if ((worker?.monthlyWage ?: 0.0) != 0.0) worker?.monthlyWage?.toString() ?: "" else ""
    ) }
    var phone by remember { mutableStateOf(worker?.phone ?: "") }
    var team by remember { mutableStateOf(worker?.team ?: "Genel") }
    var showTeamDropdown by remember { mutableStateOf(false) }
    var newTeamMode by remember { mutableStateOf(false) }
    var wageMode by remember { mutableStateOf(
        if ((worker?.monthlyWage ?: 0.0) > 0.0) "monthly" else "daily"
    ) }

    val allTeams = (existingTeams + listOf("Genel")).distinct()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (worker != null) "Iscıyi Duzenle" else "Yeni Isci Ekle")
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = firstName,
                            onValueChange = { firstName = it },
                            label = { Text("Ad") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = lastName,
                            onValueChange = { lastName = it },
                            label = { Text("Soyad") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = jobTitle,
                        onValueChange = { jobTitle = it },
                        label = { Text("Gorev / Taseron") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    Text(
                        "Ucret Tipi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = wageMode == "daily",
                            onClick = { wageMode = "daily" },
                            label = { Text("Gunluk Yevmiye") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = wageMode == "monthly",
                            onClick = { wageMode = "monthly" },
                            label = { Text("Aylik Maas") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    if (wageMode == "daily") {
                        OutlinedTextField(
                            value = dailyWage,
                            onValueChange = { dailyWage = it },
                            label = { Text("Gunluk Yevmiye (TL)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            supportingText = {
                                Text("Tam gun = bu ucret, Yarim gun = ucretin yarisi")
                            }
                        )
                    } else {
                        OutlinedTextField(
                            value = monthlyWage,
                            onValueChange = { monthlyWage = it },
                            label = { Text("Aylik Maas (TL)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            supportingText = {
                                val monthly = monthlyWage.toDoubleOrNull() ?: 0.0
                                val daily = if (monthly > 0) monthly / 30.0 else 0.0
                                Text("Otomatik gunluk: ${String.format("%.2f", daily)} TL/gun")
                            }
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Telefon") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                }
                item {
                    Text(
                        "Ekip Secimi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (!newTeamMode) {
                        ExposedDropdownMenuBox(
                            expanded = showTeamDropdown,
                            onExpandedChange = { showTeamDropdown = it }
                        ) {
                            OutlinedTextField(
                                value = team,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Ekip") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                        expanded = showTeamDropdown
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = showTeamDropdown,
                                onDismissRequest = { showTeamDropdown = false }
                            ) {
                                allTeams.forEach { t ->
                                    DropdownMenuItem(
                                        text = { Text(t) },
                                        onClick = {
                                            team = t
                                            showTeamDropdown = false
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "+ Yeni Ekip Olustur",
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    onClick = {
                                        newTeamMode = true
                                        team = ""
                                        showTeamDropdown = false
                                    }
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = team,
                            onValueChange = { team = it },
                            label = { Text("Yeni Ekip Adi") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            trailingIcon = {
                                IconButton(onClick = { newTeamMode = false }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Iptal")
                                }
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (firstName.isNotBlank() && lastName.isNotBlank()) {
                    val finalDailyWage = if (wageMode == "monthly") {
                        val monthly = monthlyWage.toDoubleOrNull() ?: 0.0
                        (monthly / 30.0).toString()
                    } else {
                        dailyWage
                    }
                    val finalMonthlyWage = if (wageMode == "monthly") monthlyWage else "0"
                    onSave(
                        firstName, lastName, jobTitle,
                        finalDailyWage, phone, team, finalMonthlyWage
                    )
                }
            }) {
                Text(if (worker != null) "Guncelle" else "Kaydet")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Iptal") }
        }
    )
}

@Composable
fun AdvanceDialog(
    worker: WorkerEntity,
    advances: List<AdvanceEntity>,
    onDismiss: () -> Unit,
    onAddAdvance: (String, String, String) -> Unit,
    onDeleteAdvance: (AdvanceEntity) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val today = LocalDate.now().toString()
    val totalAdvance = advances.sumOf { it.amount }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    "${worker.firstName} ${worker.lastName}",
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Toplam Avans: $totalAdvance TL",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (advances.isNotEmpty()) {
                    item {
                        Text(
                            "Avans Gecmisi",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    items(advances) { advance ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                                    .copy(alpha = 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        "${advance.amount} TL",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        advance.date,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (advance.description.isNotBlank()) {
                                        Text(
                                            advance.description,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteAdvance(advance) }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Sil",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                    item { HorizontalDivider() }
                }
                item {
                    Text(
                        "Yeni Avans Ekle",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                item {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Tutar (TL)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Aciklama") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (amount.isNotBlank()) {
                    onAddAdvance(amount, today, description)
                    amount = ""
                    description = ""
                }
            }) {
                Text("Avans Ekle")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Kapat") }
        }
    )
}