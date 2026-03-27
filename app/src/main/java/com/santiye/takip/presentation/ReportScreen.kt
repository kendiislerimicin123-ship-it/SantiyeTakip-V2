package com.santiye.takip.presentation

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.santiye.takip.data.repository.ExpenseRepository
import com.santiye.takip.data.repository.MaterialRepository
import com.santiye.takip.data.repository.PdfRepository
import com.santiye.takip.data.repository.SiteRepository
import com.santiye.takip.data.repository.WorkerRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    navController: NavController,
    workerRepository: WorkerRepository,
    pdfRepository: PdfRepository,
    siteId: Long,
    materialRepository: MaterialRepository? = null,
    expenseRepository: ExpenseRepository? = null,
    siteRepository: SiteRepository? = null
) {
    val context = LocalContext.current
    val viewModel: ReportViewModel = viewModel(
        factory = ReportViewModel.factory(
            workerRepository,
            pdfRepository,
            materialRepository,
            expenseRepository,
            siteRepository
        )
    )
    val uiState by viewModel.uiState.collectAsState()
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(siteId) {
        viewModel.setSiteId(siteId)
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearPdf()
        }
    }

    LaunchedEffect(uiState.pdfFile) {
        uiState.pdfFile?.let {
            snackbarHostState.showSnackbar("PDF olusturuldu!")
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Hakkedis Raporu") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Bilgi kartı
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Kapsamli Rapor",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Isci hakkedisleri, malzeme stok durumu ve santiye masraflarini icerir.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
            }

            // Tarih seçici
            Text(
                "Rapor Donemi",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DatePickerCard(
                    label = "Baslangic",
                    date = uiState.startDate,
                    modifier = Modifier.weight(1f),
                    onClick = { showStartDatePicker = true }
                )
                DatePickerCard(
                    label = "Bitis",
                    date = uiState.endDate,
                    modifier = Modifier.weight(1f),
                    onClick = { showEndDatePicker = true }
                )
            }

            // Hızlı tarih seçimi
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val today = LocalDate.now()
                OutlinedButton(
                    onClick = {
                        viewModel.setStartDate(today.withDayOfMonth(1)
                            .format(DateTimeFormatter.ISO_LOCAL_DATE))
                        viewModel.setEndDate(today.format(DateTimeFormatter.ISO_LOCAL_DATE))
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Bu Ay", fontSize = 12.sp) }
                OutlinedButton(
                    onClick = {
                        val lastMonth = today.minusMonths(1)
                        viewModel.setStartDate(lastMonth.withDayOfMonth(1)
                            .format(DateTimeFormatter.ISO_LOCAL_DATE))
                        viewModel.setEndDate(lastMonth.withDayOfMonth(lastMonth.lengthOfMonth())
                            .format(DateTimeFormatter.ISO_LOCAL_DATE))
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Gecen Ay", fontSize = 12.sp) }
                OutlinedButton(
                    onClick = {
                        viewModel.setStartDate(today.withDayOfYear(1)
                            .format(DateTimeFormatter.ISO_LOCAL_DATE))
                        viewModel.setEndDate(today.format(DateTimeFormatter.ISO_LOCAL_DATE))
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Bu Yil", fontSize = 12.sp) }
            }

            // Rapor içerik seçenekleri
            Text(
                "Rapor Icerigi",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    ReportOptionRow(
                        title = "Personel Hakkedisleri",
                        subtitle = "Isci bazinda tam/yarim gun ve avans detayi",
                        icon = Icons.Filled.Person,
                        checked = uiState.includeWorkers,
                        onToggle = { viewModel.toggleIncludeWorkers() }
                    )
                    HorizontalDivider()
                    ReportOptionRow(
                        title = "Malzeme Stok Raporu",
                        subtitle = "Giris/cikis ve kalan stok durumu",
                        icon = Icons.Filled.Build,
                        checked = uiState.includeMaterials,
                        onToggle = { viewModel.toggleIncludeMaterials() }
                    )
                    HorizontalDivider()
                    ReportOptionRow(
                        title = "Santiye Kasasi Masraflar",
                        subtitle = "Kategori bazinda masraf ozeti ve detaylari",
                        icon = Icons.Filled.AccountBalance,
                        checked = uiState.includeExpenses,
                        onToggle = { viewModel.toggleIncludeExpenses() }
                    )
                }
            }

            // PDF Oluştur butonu
            Button(
                onClick = { viewModel.generateReport() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("PDF Olusturuluyor...")
                } else {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Kapsamli PDF Rapor Olustur", fontSize = 15.sp)
                }
            }

            // PDF hazırsa paylaş
            uiState.pdfFile?.let { file ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "PDF Hazir!",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Text(
                            file.name,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                .copy(alpha = 0.7f)
                        )
                        Text(
                            "Boyut: ${file.length() / 1024} KB",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                .copy(alpha = 0.6f)
                        )
                        Button(
                            onClick = { shareViaWhatsApp(context, file) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text("WhatsApp ile Paylas")
                        }
                        OutlinedButton(
                            onClick = { sharePdf(context, file) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Diger Uygulamalarla Paylas")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showStartDatePicker) {
        ReportDatePickerDialog(
            selectedDate = uiState.startDate,
            onDateSelected = { date ->
                viewModel.setStartDate(date)
                showStartDatePicker = false
            },
            onDismiss = { showStartDatePicker = false }
        )
    }

    if (showEndDatePicker) {
        ReportDatePickerDialog(
            selectedDate = uiState.endDate,
            onDateSelected = { date ->
                viewModel.setEndDate(date)
                showEndDatePicker = false
            },
            onDismiss = { showEndDatePicker = false }
        )
    }
}

@Composable
fun ReportOptionRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (checked) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(
                subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() }
        )
    }
}

@Composable
fun DatePickerCard(
    label: String,
    date: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val localDate = LocalDate.parse(date)
    val formatted = "${localDate.dayOfMonth} ${
        localDate.month.getDisplayName(TextStyle.SHORT, Locale("tr"))
    } ${localDate.year}"

    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Filled.DateRange,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDatePickerDialog(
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

fun shareViaWhatsApp(context: Context, file: java.io.File) {
    try {
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.provider", file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "WhatsApp ile paylas"))
    } catch (e: Exception) {
        sharePdf(context, file)
    }
}

fun sharePdf(context: Context, file: java.io.File) {
    val uri = FileProvider.getUriForFile(
        context, "${context.packageName}.provider", file
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "PDF Paylas"))
}