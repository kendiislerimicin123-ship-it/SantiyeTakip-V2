package com.santiye.takip.presentation.waybill

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.santiye.takip.data.local.entity.WaybillEntity
import com.santiye.takip.data.local.entity.WaybillType
import com.santiye.takip.presentation.material.MaterialViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaybillScreen(
    navController: NavController,
    materialId: Long,
    viewModel: MaterialViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(materialId) {
        viewModel.loadWaybillsForMaterial(materialId)
    }

    val material = uiState.materials.find { it.id == materialId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(material?.name ?: "Malzeme Hareketleri") },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            material?.let {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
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
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Guncel Stok",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                        .copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "${it.currentStock} ${it.unit}",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Uyari Esigi",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                        .copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "${it.lowStockThreshold} ${it.unit}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (it.currentStock <= it.lowStockThreshold)
                                        MaterialTheme.colorScheme.error
                                    else
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tum Hareketler (${uiState.waybills.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    // Fotoğraflı irsaliye sayısı
                    val photoCount = uiState.waybills.count {
                        !it.photoPath.isNullOrBlank() && File(it.photoPath).exists()
                    }
                    if (photoCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.Image,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "$photoCount fotografli",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.waybills.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Henuz hareket kaydi yok.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(uiState.waybills) { waybill ->
                    WaybillCard(waybill = waybill, context = context)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun WaybillCard(waybill: WaybillEntity, context: Context) {
    val isIncoming = waybill.type == WaybillType.INCOMING
    val color = if (isIncoming)
        MaterialTheme.colorScheme.primary
    else
        MaterialTheme.colorScheme.error

    var fullScreenPhoto by remember { mutableStateOf<String?>(null) }

    // Fotoğraf dosyası kontrolü
    val photoFile = waybill.photoPath?.let { File(it) }?.takeIf { it.exists() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = color.copy(alpha = 0.15f)
                    )
                ) {
                    Text(
                        text = if (isIncoming) "Giris" else "Cikis",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isIncoming) "Malzeme Girisi" else "Kullanim",
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                    if (waybill.supplierName.isNotBlank()) {
                        Text(
                            text = waybill.supplierName,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (waybill.note.isNotBlank()) {
                        Text(
                            text = waybill.note,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = waybill.date,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isIncoming) "+${waybill.quantity}"
                        else "-${waybill.quantity}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = color
                    )
                    // Fotoğraf var işareti
                    if (photoFile != null) {
                        Icon(
                            Icons.Filled.Image,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Fotoğraf thumbnail + aksiyonlar
            if (photoFile != null) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Thumbnail
                    AsyncImage(
                        model = photoFile,
                        contentDescription = "Irsaliye Fotografı",
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { fullScreenPhoto = photoFile.absolutePath },
                        contentScale = ContentScale.Crop
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Tam ekran görüntüle
                        OutlinedButton(
                            onClick = { fullScreenPhoto = photoFile.absolutePath },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.Filled.ZoomIn,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tam Ekran", fontSize = 12.sp)
                        }

                        // WhatsApp paylaş
                        Button(
                            onClick = {
                                shareWaybillPhoto(context, photoFile, waybill)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Icon(
                                Icons.Filled.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Paylas", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // Tam ekran fotoğraf dialog
    fullScreenPhoto?.let { path ->
        FullScreenPhotoDialog(
            photoPath = path,
            waybill = waybill,
            context = context,
            onDismiss = { fullScreenPhoto = null }
        )
    }
}

@Composable
fun FullScreenPhotoDialog(
    photoPath: String,
    waybill: WaybillEntity,
    context: Context,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            // Tam ekran fotoğraf
            AsyncImage(
                model = File(photoPath),
                contentDescription = "Irsaliye Fotografı",
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onDismiss() },
                contentScale = ContentScale.Fit
            )

            // Üst bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(8.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Kapat",
                        tint = Color.White
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (waybill.supplierName.isNotBlank())
                            waybill.supplierName else "Irsaliye Fotografı",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "${waybill.date} | ${waybill.quantity} ${
                            if (waybill.type == WaybillType.INCOMING) "giris" else "cikis"
                        }",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
                IconButton(onClick = {
                    shareWaybillPhoto(context, File(photoPath), waybill)
                }) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = "Paylas",
                        tint = Color.White
                    )
                }
            }

            // Alt bilgi
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(16.dp)
            ) {
                if (waybill.note.isNotBlank()) {
                    Text(
                        text = "Not: ${waybill.note}",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // WhatsApp
                    Button(
                        onClick = {
                            shareViaWhatsAppPhoto(context, File(photoPath), waybill)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF25D366)
                        )
                    ) {
                        Icon(
                            Icons.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp", fontSize = 13.sp)
                    }
                    // Genel paylaşım
                    OutlinedButton(
                        onClick = {
                            shareWaybillPhoto(context, File(photoPath), waybill)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            Icons.Filled.Share,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Paylas", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

fun shareWaybillPhoto(context: Context, file: File, waybill: WaybillEntity) {
    try {
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.provider", file
        )
        val shareText = buildString {
            append("Irsaliye Bilgileri\n")
            append("Tarih: ${waybill.date}\n")
            append("Miktar: ${waybill.quantity}\n")
            if (waybill.supplierName.isNotBlank()) append("Tedarikci: ${waybill.supplierName}\n")
            if (waybill.note.isNotBlank()) append("Not: ${waybill.note}")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, shareText)
            putExtra(Intent.EXTRA_SUBJECT, "Irsaliye Fotografı - ${waybill.date}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Irsaliye Fotografını Paylas"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun shareViaWhatsAppPhoto(context: Context, file: File, waybill: WaybillEntity) {
    try {
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.provider", file
        )
        val shareText = buildString {
            append("*Irsaliye Bilgileri*\n")
            append("Tarih: ${waybill.date}\n")
            append("Miktar: ${waybill.quantity}\n")
            if (waybill.supplierName.isNotBlank()) append("Tedarikci: ${waybill.supplierName}\n")
            if (waybill.note.isNotBlank()) append("Not: ${waybill.note}")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, shareText)
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        shareWaybillPhoto(context, file, waybill)
    }
}