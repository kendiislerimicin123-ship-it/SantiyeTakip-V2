package com.santiye.takip

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.santiye.takip.data.repository.ExpenseRepository
import com.santiye.takip.data.repository.MaterialRepository
import com.santiye.takip.data.repository.PdfRepository
import com.santiye.takip.data.repository.SiteRepository
import com.santiye.takip.data.repository.ThemePreferences
import com.santiye.takip.data.repository.WorkerRepository
import com.santiye.takip.presentation.NavGraph
import com.santiye.takip.presentation.SplashScreen
import com.santiye.takip.ui.theme.SantiyeTakipTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var workerRepository: WorkerRepository
    @Inject lateinit var materialRepository: MaterialRepository
    @Inject lateinit var expenseRepository: ExpenseRepository
    @Inject lateinit var siteRepository: SiteRepository
    @Inject lateinit var themePreferences: ThemePreferences

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            val appTheme by themePreferences.appTheme.collectAsState()
            var showSplash by remember { mutableStateOf(true) }

            SantiyeTakipTheme(appTheme = appTheme) {
                if (showSplash) {
                    SplashScreen(onSplashFinished = { showSplash = false })
                } else {
                    Surface(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val navController = rememberNavController()
                        NavGraph(
                            navController = navController,
                            workerRepository = workerRepository,
                            pdfRepository = PdfRepository(applicationContext),
                            materialRepository = materialRepository,
                            expenseRepository = expenseRepository,
                            siteRepository = siteRepository
                        )
                    }
                }
            }
        }
    }
}