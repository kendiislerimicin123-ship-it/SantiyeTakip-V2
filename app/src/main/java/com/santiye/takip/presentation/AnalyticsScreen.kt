package com.santiye.takip.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    navController: NavController,
    siteId: Long,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.analyticsState.collectAsState()

    LaunchedEffect(siteId) {
        viewModel.loadAnalytics(siteId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analiz & Grafikler") },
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
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Düşük stok uyarısı
            if (state.lowStockCount > 0) {
                item {
                    LowStockAlarmCard(
                        count = state.lowStockCount,
                        materials = state.lowStockMaterials
                    )
                }
            }

            // Son 7 günlük harcama grafiği
            item {
                AnalyticsCard(title = "Son 7 Gunun Harcamasi") {
                    LineChart(
                        data = state.last7DaysExpenses,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )
                }
            }

            // Ekip çalışma günleri
            if (state.teamWorkData.isNotEmpty()) {
                item {
                    AnalyticsCard(title = "Bu Ay Ekip Calisma Gunleri") {
                        TeamBarChart(
                            data = state.teamWorkData,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        )
                    }
                }
            }

            // Masraf vs İşçi maliyeti
            item {
                AnalyticsCard(title = "Bu Ay Maliyet Karsilastirmasi") {
                    CostComparisonChart(
                        workerCost = state.costComparison.workerCost,
                        expenseCost = state.costComparison.expenseCost,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun AnalyticsCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}

@Composable
fun LowStockAlarmCard(count: Int, materials: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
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
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "$count malzeme kritik stok seviyesinde!",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            materials.take(5).forEach { name ->
                Text(
                    "• $name",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            if (materials.size > 5) {
                Text(
                    "...ve ${materials.size - 5} malzeme daha",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun LineChart(data: List<DailyExpense>, modifier: Modifier = Modifier) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface

    if (data.isEmpty() || data.all { it.amount == 0.0 }) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                "Bu hafta harcama verisi yok",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )
        }
        return
    }

    val maxVal = data.maxOf { it.amount }.coerceAtLeast(1.0)

    Column {
        Canvas(modifier = modifier.padding(bottom = 24.dp)) {
            val w = size.width
            val h = size.height
            val padLeft = 60f
            val padRight = 16f
            val padTop = 16f
            val padBottom = 8f
            val chartW = w - padLeft - padRight
            val chartH = h - padTop - padBottom

            // Grid çizgileri
            val gridCount = 4
            repeat(gridCount + 1) { i ->
                val y = padTop + chartH * i / gridCount
                drawLine(
                    color = surfaceVariant,
                    start = Offset(padLeft, y),
                    end = Offset(w - padRight, y),
                    strokeWidth = 1f
                )
            }

            // Çizgi grafiği
            val path = Path()
            data.forEachIndexed { idx, item ->
                val x = padLeft + chartW * idx / (data.size - 1).coerceAtLeast(1)
                val y = padTop + chartH * (1f - (item.amount / maxVal).toFloat())
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, color = primaryColor, style = Stroke(width = 3f, cap = StrokeCap.Round))

            // Noktalar
            data.forEachIndexed { idx, item ->
                val x = padLeft + chartW * idx / (data.size - 1).coerceAtLeast(1)
                val y = padTop + chartH * (1f - (item.amount / maxVal).toFloat())
                drawCircle(color = primaryColor, radius = 6f, center = Offset(x, y))
                drawCircle(color = Color.White, radius = 3f, center = Offset(x, y))
            }
        }

        // X ekseni etiketleri
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 44.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            data.forEach { item ->
                Text(
                    item.label,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun TeamBarChart(data: List<TeamWorkData>, modifier: Modifier = Modifier) {
    val colors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.error,
        MaterialTheme.colorScheme.primaryContainer
    )
    val maxVal = data.maxOf { it.totalDays }.coerceAtLeast(1.0)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        data.forEachIndexed { idx, item ->
            val color = colors[idx % colors.size]
            val ratio = (item.totalDays / maxVal).toFloat()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    item.teamName,
                    fontSize = 12.sp,
                    modifier = Modifier.width(80.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(ratio)
                            .background(
                                color = color,
                                shape = RoundedCornerShape(4.dp)
                            )
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "${item.totalDays.toInt()} gun",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(40.dp)
                )
            }
        }
    }
}

@Composable
fun CostComparisonChart(
    workerCost: Double,
    expenseCost: Double,
    modifier: Modifier = Modifier
) {
    val total = (workerCost + expenseCost).coerceAtLeast(1.0)
    val workerRatio = (workerCost / total).toFloat()

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // İşçi maliyeti
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            MaterialTheme.colorScheme.primary,
                            CircleShape
                        )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Isci Maliyeti", fontSize = 13.sp)
            }
            Text(
                "${String.format("%,.0f", workerCost)} TL",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp
            )
        }
        LinearProgressIndicator(
            progress = { workerRatio },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        // Masraf maliyeti
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            MaterialTheme.colorScheme.error,
                            CircleShape
                        )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Gunluk Masraflar", fontSize = 13.sp)
            }
            Text(
                "${String.format("%,.0f", expenseCost)} TL",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
        }
        LinearProgressIndicator(
            progress = { (1f - workerRatio).coerceAtLeast(0f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = MaterialTheme.colorScheme.error,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        HorizontalDivider()

        // Toplam
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Toplam Maliyet", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(
                "${String.format("%,.0f", workerCost + expenseCost)} TL",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}