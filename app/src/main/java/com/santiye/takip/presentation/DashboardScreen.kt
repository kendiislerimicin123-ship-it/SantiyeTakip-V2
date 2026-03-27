package com.santiye.takip.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun DashboardScreen(
    navController: NavController,
    siteId: Long,
    siteViewModel: SiteViewModel = hiltViewModel(),
    dashboardViewModel: DashboardViewModel = hiltViewModel()
) {
    val siteUiState by siteViewModel.uiState.collectAsState()
    val analyticsState by dashboardViewModel.analyticsState.collectAsState()
    val activeSite = siteUiState.sites.find { it.id == siteId }
    var showSiteSwitcher by remember { mutableStateOf(false) }

    LaunchedEffect(siteId) {
        dashboardViewModel.loadAnalytics(siteId)
    }

    val today = LocalDate.now()
    val dayName = today.dayOfWeek.getDisplayName(TextStyle.FULL, Locale("tr"))
    val dateStr = "${today.dayOfMonth} ${
        today.month.getDisplayName(TextStyle.FULL, Locale("tr"))
    } ${today.year}"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Column {
                Text(
                    text = "Santiye Takip",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "$dayName, $dateStr",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Hos geldiniz!",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = activeSite?.name ?: "Santiye",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        if (activeSite?.location?.isNotBlank() == true) {
                            Text(
                                text = " • ${activeSite.location}",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { showSiteSwitcher = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        ),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(
                            Icons.Filled.SwapHoriz,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Degistir", fontSize = 11.sp)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Düşük stok alarm kartı
            if (analyticsState.lowStockCount > 0) {
                Card(
                    onClick = { navController.navigate(Screen.Material.createRoute(siteId)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${analyticsState.lowStockCount} malzeme kritik stokta!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            if (analyticsState.lowStockMaterials.isNotEmpty()) {
                                Text(
                                    analyticsState.lowStockMaterials.take(2).joinToString(", "),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                        .copy(alpha = 0.8f)
                                )
                            }
                        }
                        Icon(
                            Icons.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Hava durumu kartı
            WeatherCard(siteId = siteId)

            Text(
                text = "Ana Menu",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // Satır 1: Personel + Puantaj
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardGridCard(
                    title = "Personel",
                    subtitle = "Isci & Avans",
                    icon = Icons.Filled.Person,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    iconColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Screen.Worker.createRoute(siteId)) }
                )
                DashboardGridCard(
                    title = "Puantaj",
                    subtitle = "Gunluk Yoklama",
                    icon = Icons.Filled.DateRange,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    iconColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Screen.Attendance.createRoute(siteId)) }
                )
            }

            // Satır 2: Malzeme + Rapor
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardGridCard(
                    title = "Malzeme",
                    subtitle = "Stok & Irsaliye",
                    icon = Icons.Filled.Build,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    iconColor = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Screen.Material.createRoute(siteId)) }
                )
                DashboardGridCard(
                    title = "Rapor",
                    subtitle = "Hakkedis & PDF",
                    icon = Icons.Filled.Star,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    iconColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Screen.Report.createRoute(siteId)) }
                )
            }

            // Satır 3: Kasa (tam genişlik)
            DashboardGridCard(
                title = "Kasa",
                subtitle = "Gunluk Masraflar & Harcamalar",
                icon = Icons.Filled.AccountBalance,
                color = MaterialTheme.colorScheme.errorContainer,
                iconColor = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth(),
                onClick = { navController.navigate(Screen.Expense.createRoute(siteId)) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Hizli Erisim",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            DashboardQuickCard(
                title = "Santiye Galerisi",
                subtitle = "Gunluk ilerleme fotograflari",
                icon = Icons.Filled.PhotoLibrary,
                onClick = { navController.navigate(Screen.Gallery.createRoute(siteId)) }
            )

            DashboardQuickCard(
                title = "Analiz & Grafikler",
                subtitle = "Harcama grafikleri ve ekip performansi",
                icon = Icons.Filled.BarChart,
                onClick = { navController.navigate(Screen.Analytics.createRoute(siteId)) }
            )

            DashboardQuickCard(
                title = "Bugunun Puantajini Al",
                subtitle = "Hizlica bugune git",
                icon = Icons.Filled.CheckCircle,
                onClick = { navController.navigate(Screen.Attendance.createRoute(siteId)) }
            )

            DashboardQuickCard(
                title = "Malzeme Stok Durumu",
                subtitle = "Kritik stok seviyelerini goruntule",
                icon = Icons.Filled.Warning,
                onClick = { navController.navigate(Screen.Material.createRoute(siteId)) }
            )

            DashboardQuickCard(
                title = "Puantaj Gecmisi",
                subtitle = "Gecmis gunlerin puantaj raporunu gor",
                icon = Icons.Filled.DateRange,
                onClick = { navController.navigate(Screen.AttendanceHistory.createRoute(siteId)) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Sistem",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            DashboardQuickCard(
                title = "Veri Yedekleme",
                subtitle = "Verilerinizi yedekleyin ve geri yukleyin",
                icon = Icons.Filled.Build,
                onClick = { navController.navigate(Screen.Backup.route) }
            )

            DashboardQuickCard(
                title = "Ayarlar",
                subtitle = "PIN ve uygulama ayarlari",
                icon = Icons.Filled.Settings,
                onClick = { navController.navigate(Screen.Settings.route) }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showSiteSwitcher) {
        AlertDialog(
            onDismissRequest = { showSiteSwitcher = false },
            title = {
                Text("Santiye Sec", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    siteUiState.sites.forEach { site ->
                        Card(
                            onClick = {
                                showSiteSwitcher = false
                                if (site.id != siteId) {
                                    navController.navigate(
                                        Screen.Dashboard.createRoute(site.id)
                                    ) {
                                        popUpTo(Screen.Dashboard.createRoute(siteId)) {
                                            inclusive = true
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (site.id == siteId)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.surface
                            ),
                            border = if (site.id == siteId)
                                BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                            else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = if (site.id == siteId)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        site.name,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    if (site.location.isNotBlank()) {
                                        Text(
                                            site.location,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (site.id == siteId) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            showSiteSwitcher = false
                            navController.navigate(Screen.SiteSelection.route)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Yeni Santiye Ekle")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSiteSwitcher = false }) {
                    Text("Kapat")
                }
            }
        )
    }
}

@Composable
fun DashboardGridCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    iconColor: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun DashboardQuickCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}