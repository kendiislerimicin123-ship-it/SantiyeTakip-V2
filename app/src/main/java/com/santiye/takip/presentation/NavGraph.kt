package com.santiye.takip.presentation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.santiye.takip.data.repository.ExpenseRepository
import com.santiye.takip.data.repository.MaterialRepository
import com.santiye.takip.data.repository.PdfRepository
import com.santiye.takip.data.repository.SiteRepository
import com.santiye.takip.data.repository.WorkerRepository
import com.santiye.takip.presentation.attendance.AttendanceScreen
import com.santiye.takip.presentation.material.MaterialScreen
import com.santiye.takip.presentation.waybill.WaybillScreen
import com.santiye.takip.presentation.worker.WorkerDetailScreen
import com.santiye.takip.presentation.worker.WorkerScreen

private const val ANIM_DURATION = 300

private fun enterTransition(): EnterTransition =
    slideInHorizontally(
        initialOffsetX = { it },
        animationSpec = tween(ANIM_DURATION)
    ) + fadeIn(animationSpec = tween(ANIM_DURATION))

private fun exitTransition(): ExitTransition =
    slideOutHorizontally(
        targetOffsetX = { -it / 3 },
        animationSpec = tween(ANIM_DURATION)
    ) + fadeOut(animationSpec = tween(ANIM_DURATION))

private fun popEnterTransition(): EnterTransition =
    slideInHorizontally(
        initialOffsetX = { -it / 3 },
        animationSpec = tween(ANIM_DURATION)
    ) + fadeIn(animationSpec = tween(ANIM_DURATION))

private fun popExitTransition(): ExitTransition =
    slideOutHorizontally(
        targetOffsetX = { it },
        animationSpec = tween(ANIM_DURATION)
    ) + fadeOut(animationSpec = tween(ANIM_DURATION))

@Composable
fun NavGraph(
    navController: NavHostController,
    workerRepository: WorkerRepository,
    pdfRepository: PdfRepository,
    materialRepository: MaterialRepository? = null,
    expenseRepository: ExpenseRepository? = null,
    siteRepository: SiteRepository? = null
) {
    NavHost(
        navController = navController,
        startDestination = Screen.SiteSelection.route,
        enterTransition = { enterTransition() },
        exitTransition = { exitTransition() },
        popEnterTransition = { popEnterTransition() },
        popExitTransition = { popExitTransition() }
    ) {
        composable(Screen.SiteSelection.route) {
            SiteSelectionScreen(
                onSiteSelected = { site ->
                    navController.navigate(Screen.Dashboard.createRoute(site.id))
                }
            )
        }
        composable(
            route = Screen.Dashboard.route,
            arguments = listOf(navArgument("siteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val siteId = backStackEntry.arguments?.getLong("siteId") ?: 0L
            DashboardScreen(navController = navController, siteId = siteId)
        }
        composable(
            route = Screen.Worker.route,
            arguments = listOf(navArgument("siteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val siteId = backStackEntry.arguments?.getLong("siteId") ?: 0L
            WorkerScreen(navController = navController, siteId = siteId)
        }
        composable(
            route = Screen.WorkerDetail.route,
            arguments = listOf(navArgument("workerId") { type = NavType.LongType })
        ) { backStackEntry ->
            val workerId = backStackEntry.arguments?.getLong("workerId") ?: 0L
            WorkerDetailScreen(navController = navController, workerId = workerId)
        }
        composable(
            route = Screen.Attendance.route,
            arguments = listOf(navArgument("siteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val siteId = backStackEntry.arguments?.getLong("siteId") ?: 0L
            AttendanceScreen(navController = navController, siteId = siteId)
        }
        composable(
            route = Screen.Material.route,
            arguments = listOf(navArgument("siteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val siteId = backStackEntry.arguments?.getLong("siteId") ?: 0L
            MaterialScreen(navController = navController, siteId = siteId)
        }
        composable(
            route = Screen.Report.route,
            arguments = listOf(navArgument("siteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val siteId = backStackEntry.arguments?.getLong("siteId") ?: 0L
            ReportScreen(
                navController = navController,
                workerRepository = workerRepository,
                pdfRepository = pdfRepository,
                siteId = siteId,
                materialRepository = materialRepository,
                expenseRepository = expenseRepository,
                siteRepository = siteRepository
            )
        }
        composable(
            route = Screen.Waybill.route,
            arguments = listOf(navArgument("materialId") { type = NavType.LongType })
        ) { backStackEntry ->
            val materialId = backStackEntry.arguments?.getLong("materialId") ?: 0L
            WaybillScreen(navController = navController, materialId = materialId)
        }
        composable(
            route = Screen.Settings.route,
            enterTransition = {
                slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(ANIM_DURATION)
                ) + fadeIn(animationSpec = tween(ANIM_DURATION))
            },
            popExitTransition = {
                slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(ANIM_DURATION)
                ) + fadeOut(animationSpec = tween(ANIM_DURATION))
            }
        ) {
            SettingsScreen(navController = navController)
        }
        composable(Screen.Backup.route) {
            BackupScreen(navController = navController)
        }
        composable(
            route = Screen.AttendanceHistory.route,
            arguments = listOf(navArgument("siteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val siteId = backStackEntry.arguments?.getLong("siteId") ?: 0L
            AttendanceHistoryScreen(navController = navController, siteId = siteId)
        }
        composable(
            route = Screen.Expense.route,
            arguments = listOf(navArgument("siteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val siteId = backStackEntry.arguments?.getLong("siteId") ?: 0L
            ExpenseScreen(navController = navController, siteId = siteId)
        }
        composable(
            route = Screen.Analytics.route,
            arguments = listOf(navArgument("siteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val siteId = backStackEntry.arguments?.getLong("siteId") ?: 0L
            AnalyticsScreen(navController = navController, siteId = siteId)
        }
        composable(
            route = Screen.Gallery.route,
            arguments = listOf(navArgument("siteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val siteId = backStackEntry.arguments?.getLong("siteId") ?: 0L
            GalleryScreen(navController = navController, siteId = siteId)
        }
    }
}