package com.santiye.takip.presentation

sealed class Screen(val route: String) {
    object SiteSelection : Screen("site_selection")
    object Dashboard : Screen("dashboard/{siteId}") {
        fun createRoute(siteId: Long) = "dashboard/$siteId"
    }
    object Worker : Screen("worker_list/{siteId}") {
        fun createRoute(siteId: Long) = "worker_list/$siteId"
    }
    object WorkerDetail : Screen("worker_detail/{workerId}") {
        fun createRoute(workerId: Long) = "worker_detail/$workerId"
    }
    object Attendance : Screen("attendance/{siteId}") {
        fun createRoute(siteId: Long) = "attendance/$siteId"
    }
    object Material : Screen("material_list/{siteId}") {
        fun createRoute(siteId: Long) = "material_list/$siteId"
    }
    object Report : Screen("report/{siteId}") {
        fun createRoute(siteId: Long) = "report/$siteId"
    }
    object Waybill : Screen("waybill_detail/{materialId}") {
        fun createRoute(materialId: Long) = "waybill_detail/$materialId"
    }
    object Backup : Screen("backup")
    object AttendanceHistory : Screen("attendance_history/{siteId}") {
        fun createRoute(siteId: Long) = "attendance_history/$siteId"
    }
    object Settings : Screen("settings")
    object Expense : Screen("expense/{siteId}") {
        fun createRoute(siteId: Long) = "expense/$siteId"
    }
    object Analytics : Screen("analytics/{siteId}") {  // ← YENİ
        fun createRoute(siteId: Long) = "analytics/$siteId"
    }
    object Gallery : Screen("gallery/{siteId}") {
        fun createRoute(siteId: Long) = "gallery/$siteId"
    }
}