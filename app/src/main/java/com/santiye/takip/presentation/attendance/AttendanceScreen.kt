package com.santiye.takip.presentation.attendance

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.santiye.takip.data.local.entity.AttendanceStatus
import com.santiye.takip.data.local.entity.WorkerEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    navController: NavController,
    siteId: Long,
    viewModel: AttendanceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }
    var collapsedTeams by remember { mutableStateOf<Set<String>>(emptySet()) }
    val snackbarHostState = remember { SnackbarHostState() }

    val groupedWorkers = uiState.workers.groupBy { it.team }

    LaunchedEffect(uiState.isSaved, uiState.errorMessage) {
        if (uiState.isSaved) {
            snackbarHostState.showSnackbar("Yoklama kaydedildi ve kilitlendi!")
            viewModel.clearSavedFlag()
        }
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSavedFlag()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Gunluk Puantaj") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    if (uiState.isLocked) {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = "Kilitli",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        bottomBar = {
            if (!uiState.isLocked) {
                Surface(shadowElevation = 8.dp) {
                    Button(
                        onClick = { viewModel.saveAttendance() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        enabled = uiState.workers.isNotEmpty() && !uiState.isLoading
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text("Yoklamayi Kaydet ve Kilitle", fontSize = 16.sp)
                    }
                }
            } else {
                Surface(
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Yoklama kilitli",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        }
                        OutlinedButton(
                            onClick = { viewModel.requestUnlock() },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                        ) {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Duzelt", fontSize = 13.sp)
                        }
                    }
                }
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
            item {
                Spacer(modifier = Modifier.height(8.dp))
                DateSelectorCard(
                    selectedDate = uiState.selectedDate,
                    onDateClick = { showDatePicker = true }
                )
            }

            item {
                AttendanceSummaryRow(
                    workers = uiState.workers,
                    attendanceMap = uiState.attendanceMap
                )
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
                            "Henuz isci eklenmemis.\nPersonel Yonetimi'nden isci ekleyin.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                // Tümünü aç/kapat butonu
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
                        Card(
                            onClick = {
                                collapsedTeams = if (collapsedTeams.contains(team)) {
                                    collapsedTeams - team
                                } else {
                                    collapsedTeams + team
                                }
                            },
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
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$team (${workers.size} kisi)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    if (collapsedTeams.contains(team))
                                        Icons.Filled.KeyboardArrowDown
                                    else
                                        Icons.Filled.KeyboardArrowUp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    if (!collapsedTeams.contains(team)) {
                        items(workers) { worker ->
                            AttendanceWorkerCard(
                                worker = worker,
                                status = uiState.attendanceMap[worker.id]
                                    ?: AttendanceStatus.ABSENT,
                                note = uiState.noteMap[worker.id] ?: "",
                                isLocked = uiState.isLocked,
                                onStatusChange = { status ->
                                    viewModel.updateAttendanceStatus(worker.id, status)
                                },
                                onNoteChange = { note ->
                                    viewModel.updateNote(worker.id, note)
                                }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            selectedDate = uiState.selectedDate,
            onDateSelected = { date ->
                viewModel.onDateSelected(date)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    if (uiState.showUnlockDialog) {
        UnlockDialog(
            onConfirm = { pin -> viewModel.unlockWithPin(pin) },
            onDismiss = { viewModel.dismissUnlockDialog() }
        )
    }
}

@Composable
fun DateSelectorCard(selectedDate: String, onDateClick: () -> Unit) {
    val date = LocalDate.parse(selectedDate)
    val dayName = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale("tr"))
    val formatted = "$dayName, ${date.dayOfMonth} ${
        date.month.getDisplayName(TextStyle.FULL, Locale("tr"))
    } ${date.year}"

    Card(
        onClick = onDateClick,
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Secili Tarih",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
                Text(
                    text = formatted,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Icon(
                Icons.Filled.DateRange,
                contentDescription = "Tarih Sec",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun AttendanceSummaryRow(
    workers: List<WorkerEntity>,
    attendanceMap: Map<Long, AttendanceStatus>
) {
    val fullDay = attendanceMap.values.count { it == AttendanceStatus.FULL_DAY }
    val halfDay = attendanceMap.values.count { it == AttendanceStatus.HALF_DAY }
    val absent = workers.size - fullDay - halfDay

    // Toplam maliyet hesapla
    val totalCost = workers.sumOf { worker ->
        when (attendanceMap[worker.id]) {
            AttendanceStatus.FULL_DAY -> worker.dailyWage
            AttendanceStatus.HALF_DAY -> worker.dailyWage * 0.5
            else -> 0.0
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Üst satır - durum sayıları
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryChip(
                    text = "Tam: $fullDay",
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                SummaryChip(
                    text = "Yarim: $halfDay",
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                SummaryChip(
                    text = "Yok: $absent",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
            }

            // Alt satır - maliyet
            if (totalCost > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Gunluk Toplam Maliyet",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${String.format("%.2f", totalCost)} TL",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                // Katılım oranı
                val attendanceRate = if (workers.isNotEmpty()) {
                    ((fullDay + halfDay * 0.5) / workers.size * 100).toInt()
                } else 0
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Katilim Orani",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "%$attendanceRate",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = when {
                            attendanceRate >= 80 -> MaterialTheme.colorScheme.primary
                            attendanceRate >= 50 -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.error
                        }
                    )
                }
                LinearProgressIndicator(
                    progress = { attendanceRate / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .padding(top = 2.dp),
                    color = when {
                        attendanceRate >= 80 -> MaterialTheme.colorScheme.primary
                        attendanceRate >= 50 -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.error
                    }
                )
            }
        }
    }
}

@Composable
fun SummaryChip(
    text: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.15f)
        )
    ) {
        Text(
            text = text,
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            fontWeight = FontWeight.Medium,
            color = color
        )
    }
}

@Composable
fun AttendanceWorkerCard(
    worker: WorkerEntity,
    status: AttendanceStatus,
    note: String,
    isLocked: Boolean,
    onStatusChange: (AttendanceStatus) -> Unit,
    onNoteChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isLocked)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${worker.firstName} ${worker.lastName}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = worker.jobTitle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isLocked) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AttendanceButton(
                    text = "Tam Gun",
                    selected = status == AttendanceStatus.FULL_DAY,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                    enabled = !isLocked,
                    onClick = { onStatusChange(AttendanceStatus.FULL_DAY) }
                )
                AttendanceButton(
                    text = "Yarim",
                    selected = status == AttendanceStatus.HALF_DAY,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                    enabled = !isLocked,
                    onClick = { onStatusChange(AttendanceStatus.HALF_DAY) }
                )
                AttendanceButton(
                    text = "Gelmedi",
                    selected = status == AttendanceStatus.ABSENT,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                    enabled = !isLocked,
                    onClick = { onStatusChange(AttendanceStatus.ABSENT) }
                )
            }

            if (!isLocked && status != AttendanceStatus.FULL_DAY) {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    label = {
                        Text(
                            if (status == AttendanceStatus.ABSENT)
                                "Gelmeme nedeni"
                            else
                                "Not"
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isLocked
                )
            }

            if (isLocked && note.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Not: $note",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
fun AttendanceButton(
    text: String,
    selected: Boolean,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(36.dp),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) color else color.copy(alpha = 0.15f),
            contentColor = if (selected)
                androidx.compose.ui.graphics.Color.White
            else
                color,
            disabledContainerColor = if (selected)
                color.copy(alpha = 0.6f)
            else
                color.copy(alpha = 0.1f),
            disabledContentColor = if (selected)
                androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f)
            else
                color.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialog(
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = LocalDate.parse(selectedDate)
            .atStartOfDay()
            .toInstant(java.time.ZoneOffset.UTC)
            .toEpochMilli()
    )

    androidx.compose.material3.DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                datePickerState.selectedDateMillis?.let { millis ->
                    val date = java.time.Instant.ofEpochMilli(millis)
                        .atZone(java.time.ZoneOffset.UTC)
                        .toLocalDate()
                    onDateSelected(date.format(DateTimeFormatter.ISO_LOCAL_DATE))
                }
            }) { Text("Sec") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Iptal") }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
fun UnlockDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var pinVisible by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Puantaj Duzeltme")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Kilitli puantaji duzeltmek icin yetkili PIN giriniz.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6) pin = it },
                    label = { Text("PIN") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = if (pinVisible)
                        VisualTransformation.None
                    else
                        PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword
                    ),
                    trailingIcon = {
                        IconButton(onClick = { pinVisible = !pinVisible }) {
                            Icon(
                                if (pinVisible) Icons.Filled.VisibilityOff
                                else Icons.Filled.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                )
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                            .copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        "Uyari: Hatali puantaj duzeltmeleri sorumluluk gerektirir.",
                        fontSize = 11.sp,
                        modifier = Modifier.padding(8.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (pin.isNotBlank()) onConfirm(pin) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Kilidi Ac")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Iptal")
            }
        }
    )
}