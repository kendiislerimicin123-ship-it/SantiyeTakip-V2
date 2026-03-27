package com.santiye.takip.data.repository

import android.content.Context
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.colors.DeviceRgb
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.borders.Border
import com.itextpdf.layout.borders.SolidBorder
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.LineSeparator
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine
import com.santiye.takip.data.local.entity.ExpenseEntity
import com.santiye.takip.data.local.entity.MaterialEntity
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

data class WorkerReport(
    val worker: com.santiye.takip.data.local.entity.WorkerEntity,
    val fullDays: Int,
    val halfDays: Int,
    val totalAdvance: Double,
    val netEarning: Double,
    val grossEarning: Double = 0.0,
    val team: String = ""
)

data class MaterialReport(
    val material: MaterialEntity,
    val totalIncoming: Double,
    val totalOutgoing: Double
)

data class FullReport(
    val siteName: String,
    val siteLocation: String,
    val startDate: String,
    val endDate: String,
    val workerReports: List<WorkerReport>,
    val materialReports: List<MaterialReport> = emptyList(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val totalWorkerCost: Double = 0.0,
    val totalExpenseCost: Double = 0.0
)

class PdfRepository(private val context: Context) {

    // Turuncu ana renk
    private val primaryColor = DeviceRgb(230, 81, 0)
    private val primaryLightColor = DeviceRgb(255, 236, 224)
    private val headerBgColor = DeviceRgb(245, 245, 245)
    private val successColor = DeviceRgb(46, 125, 50)
    private val errorColor = DeviceRgb(198, 40, 40)

    private fun tr(text: String): String {
        return text
            .replace("ş", "s").replace("Ş", "S")
            .replace("ğ", "g").replace("Ğ", "G")
            .replace("ı", "i").replace("İ", "I")
            .replace("ö", "o").replace("Ö", "O")
            .replace("ü", "u").replace("Ü", "U")
            .replace("ç", "c").replace("Ç", "C")
    }

    // Tam kapsamlı rapor
    fun generateFullReport(report: FullReport): File {
        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
        val startFmt = try {
            LocalDate.parse(report.startDate).format(formatter)
        } catch (e: Exception) { report.startDate }
        val endFmt = try {
            LocalDate.parse(report.endDate).format(formatter)
        } catch (e: Exception) { report.endDate }

        val fileName = "SantiyeRapor_${report.startDate}_${report.endDate}.pdf"
        val file = File(context.getExternalFilesDir(null), fileName)

        val writer = PdfWriter(file)
        val pdfDoc = PdfDocument(writer)
        val document = Document(pdfDoc)
        document.setMargins(40f, 40f, 40f, 40f)

        // ── SAYFA 1: BAŞLIK ──
        addTitlePage(document, report, startFmt, endFmt)

        // ── SAYFA 2: İŞÇİ DETAY TABLOSU ──
        if (report.workerReports.isNotEmpty()) {
            document.add(Paragraph("\n"))
            addSectionTitle(document, "1. PERSONEL HAKKEDIS RAPORU")
            addWorkerDetailTable(document, report.workerReports, startFmt, endFmt)

            document.add(Paragraph("\n"))
            addTeamBreakdownTable(document, report.workerReports)
        }

        // ── SAYFA 3: MALZEME RAPORU ──
        if (report.materialReports.isNotEmpty()) {
            document.add(Paragraph("\n"))
            addSectionTitle(document, "2. MALZEME STOK RAPORU")
            addMaterialTable(document, report.materialReports)
        }

        // ── SAYFA 4: MASRAF RAPORU ──
        if (report.expenses.isNotEmpty()) {
            document.add(Paragraph("\n"))
            addSectionTitle(document, "3. SANTIYE KASASI - MASRAF OZETI")
            addExpenseTable(document, report.expenses)
        }

        // ── SAYFA 5: TOPLAM MALİYET ──
        document.add(Paragraph("\n"))
        addSectionTitle(document, "4. TOPLAM MALIYET OZETI")
        addCostSummary(document, report)

        // Footer
        document.add(Paragraph("\n"))
        document.add(
            Paragraph(tr("Olusturulma tarihi: ${LocalDate.now().format(formatter)} | Santiye Takip Uygulamasi"))
                .setFontSize(8f)
                .setTextAlignment(TextAlignment.RIGHT)
                .setFontColor(ColorConstants.GRAY)
        )

        document.close()
        return file
    }

    // Eski basit rapor (geriye dönük uyumluluk)
    fun generatePayrollPdf(
        reports: List<WorkerReport>,
        startDate: String,
        endDate: String
    ): File {
        return generateFullReport(
            FullReport(
                siteName = "Santiye",
                siteLocation = "",
                startDate = startDate,
                endDate = endDate,
                workerReports = reports,
                totalWorkerCost = reports.sumOf { it.netEarning }
            )
        )
    }

    private fun addTitlePage(
        document: Document,
        report: FullReport,
        startFmt: String,
        endFmt: String
    ) {
        // Üst bant
        val headerTable = Table(UnitValue.createPercentArray(floatArrayOf(100f)))
            .useAllAvailableWidth()
        headerTable.addCell(
            Cell()
                .add(
                    Paragraph(tr("SANTIYE TAKIP"))
                        .setFontSize(28f)
                        .setBold()
                        .setFontColor(ColorConstants.WHITE)
                        .setTextAlignment(TextAlignment.CENTER)
                )
                .add(
                    Paragraph(tr("Kapsamli Santiye Yonetim Raporu"))
                        .setFontSize(13f)
                        .setFontColor(ColorConstants.WHITE)
                        .setTextAlignment(TextAlignment.CENTER)
                )
                .setBackgroundColor(primaryColor)
                .setPadding(24f)
                .setBorder(Border.NO_BORDER)
        )
        document.add(headerTable)

        document.add(Paragraph("\n"))

        // Şantiye bilgileri
        val infoTable = Table(UnitValue.createPercentArray(floatArrayOf(40f, 60f)))
            .useAllAvailableWidth()

        fun addInfoRow(label: String, value: String) {
            infoTable.addCell(
                Cell().add(Paragraph(tr(label)).setBold().setFontSize(11f))
                    .setBackgroundColor(primaryLightColor)
                    .setPadding(8f)
                    .setBorder(Border.NO_BORDER)
            )
            infoTable.addCell(
                Cell().add(Paragraph(tr(value)).setFontSize(11f))
                    .setPadding(8f)
                    .setBorder(Border.NO_BORDER)
            )
        }

        addInfoRow("Santiye Adi:", report.siteName)
        addInfoRow("Konum:", report.siteLocation.ifBlank { "-" })
        addInfoRow("Rapor Donemi:", "$startFmt - $endFmt")
        addInfoRow("Toplam Isci:", "${report.workerReports.size} kisi")
        addInfoRow("Toplam Malzeme:", "${report.materialReports.size} kalem")
        addInfoRow("Olusturulma:", LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))

        document.add(infoTable)
        document.add(Paragraph("\n"))

        // Özet kutucuklar
        val summaryTable = Table(UnitValue.createPercentArray(floatArrayOf(33f, 33f, 34f)))
            .useAllAvailableWidth()

        fun addSummaryBox(title: String, value: String, color: DeviceRgb) {
            summaryTable.addCell(
                Cell()
                    .add(Paragraph(tr(value)).setFontSize(18f).setBold().setFontColor(color).setTextAlignment(TextAlignment.CENTER))
                    .add(Paragraph(tr(title)).setFontSize(10f).setTextAlignment(TextAlignment.CENTER).setFontColor(ColorConstants.DARK_GRAY))
                    .setPadding(16f)
                    .setBackgroundColor(headerBgColor)
                    .setBorder(SolidBorder(color, 2f))
            )
        }

        addSummaryBox("Isci Maliyeti", "${String.format("%,.0f", report.totalWorkerCost)} TL", primaryColor)
        addSummaryBox("Masraf Toplami", "${String.format("%,.0f", report.totalExpenseCost)} TL", errorColor)
        addSummaryBox(
            "Toplam Maliyet",
            "${String.format("%,.0f", report.totalWorkerCost + report.totalExpenseCost)} TL",
            successColor
        )

        document.add(summaryTable)
    }

    private fun addSectionTitle(document: Document, title: String) {
        document.add(
            Paragraph(tr(title))
                .setFontSize(14f)
                .setBold()
                .setFontColor(primaryColor)
                .setMarginBottom(8f)
        )
        document.add(
            LineSeparator(SolidLine().apply { color = primaryColor; lineWidth = 1.5f })
        )
        document.add(Paragraph("\n").setFontSize(4f))
    }

    private fun addWorkerDetailTable(
        document: Document,
        reports: List<WorkerReport>,
        startFmt: String,
        endFmt: String
    ) {
        document.add(
            Paragraph(tr("Donem: $startFmt - $endFmt"))
                .setFontSize(10f)
                .setFontColor(ColorConstants.DARK_GRAY)
                .setMarginBottom(6f)
        )

        val table = Table(
            UnitValue.createPercentArray(floatArrayOf(22f, 14f, 12f, 10f, 10f, 14f, 18f))
        ).useAllAvailableWidth()

        listOf("Ad Soyad", "Gorev/Ekip", "Yevmiye", "Tam Gun", "Yarim Gun", "Avans (TL)", "Net Hakkedis (TL)")
            .forEach { header ->
                table.addHeaderCell(
                    Cell().add(Paragraph(tr(header)).setBold().setFontSize(9f))
                        .setBackgroundColor(primaryColor)
                        .setFontColor(ColorConstants.WHITE)
                        .setTextAlignment(TextAlignment.CENTER)
                        .setPadding(6f)
                )
            }

        var totalGross = 0.0
        var totalAdvance = 0.0
        var totalNet = 0.0

        reports.forEachIndexed { idx, report ->
            val bg = if (idx % 2 == 0) ColorConstants.WHITE else DeviceRgb(250, 250, 250)
            table.addCell(
                Cell().add(Paragraph(tr("${report.worker.firstName} ${report.worker.lastName}")).setFontSize(9f))
                    .setBackgroundColor(bg).setPadding(5f)
            )
            table.addCell(
                Cell().add(Paragraph(tr("${report.worker.jobTitle}\n${report.team}")).setFontSize(8f))
                    .setBackgroundColor(bg).setPadding(5f).setTextAlignment(TextAlignment.CENTER)
            )
            table.addCell(
                Cell().add(Paragraph("${String.format("%.0f", report.worker.dailyWage)} TL").setFontSize(9f))
                    .setBackgroundColor(bg).setPadding(5f).setTextAlignment(TextAlignment.CENTER)
            )
            table.addCell(
                Cell().add(Paragraph(report.fullDays.toString()).setFontSize(9f))
                    .setBackgroundColor(bg).setPadding(5f).setTextAlignment(TextAlignment.CENTER)
            )
            table.addCell(
                Cell().add(Paragraph(report.halfDays.toString()).setFontSize(9f))
                    .setBackgroundColor(bg).setPadding(5f).setTextAlignment(TextAlignment.CENTER)
            )
            table.addCell(
                Cell().add(Paragraph(String.format("%,.2f", report.totalAdvance)).setFontSize(9f))
                    .setBackgroundColor(bg).setPadding(5f).setTextAlignment(TextAlignment.RIGHT)
                    .setFontColor(if (report.totalAdvance > 0) errorColor else ColorConstants.BLACK)
            )
            val netColor = if (report.netEarning >= 0) successColor else errorColor
            table.addCell(
                Cell().add(Paragraph(String.format("%,.2f", report.netEarning)).setFontSize(9f).setBold())
                    .setBackgroundColor(bg).setPadding(5f).setTextAlignment(TextAlignment.RIGHT)
                    .setFontColor(netColor)
            )
            totalGross += report.grossEarning
            totalAdvance += report.totalAdvance
            totalNet += report.netEarning
        }

        // Toplam satırı
        table.addCell(
            Cell(1, 5).add(Paragraph(tr("TOPLAM")).setBold().setFontSize(10f))
                .setBackgroundColor(primaryLightColor)
                .setTextAlignment(TextAlignment.RIGHT)
                .setPadding(6f)
        )
        table.addCell(
            Cell().add(Paragraph(String.format("%,.2f", totalAdvance)).setBold().setFontSize(9f))
                .setBackgroundColor(primaryLightColor)
                .setTextAlignment(TextAlignment.RIGHT)
                .setPadding(6f)
                .setFontColor(errorColor)
        )
        table.addCell(
            Cell().add(Paragraph(String.format("%,.2f TL", totalNet)).setBold().setFontSize(10f))
                .setBackgroundColor(primaryColor)
                .setFontColor(ColorConstants.WHITE)
                .setTextAlignment(TextAlignment.RIGHT)
                .setPadding(6f)
        )

        document.add(table)
    }

    private fun addTeamBreakdownTable(document: Document, reports: List<WorkerReport>) {
        document.add(
            Paragraph(tr("Ekip Bazinda Maliyet Kirilimi"))
                .setFontSize(12f)
                .setBold()
                .setMarginTop(12f)
                .setMarginBottom(6f)
        )

        val teamMap = reports.groupBy { it.team.ifBlank { it.worker.team } }
        val table = Table(
            UnitValue.createPercentArray(floatArrayOf(30f, 15f, 20f, 20f, 15f))
        ).useAllAvailableWidth()

        listOf("Ekip", "Kisi Sayisi", "Toplam Gun", "Avans (TL)", "Net Hakkedis (TL)")
            .forEach { header ->
                table.addHeaderCell(
                    Cell().add(Paragraph(tr(header)).setBold().setFontSize(9f))
                        .setBackgroundColor(headerBgColor)
                        .setTextAlignment(TextAlignment.CENTER)
                        .setPadding(6f)
                )
            }

        teamMap.forEach { (team, teamReports) ->
            val totalDays = teamReports.sumOf { it.fullDays + it.halfDays * 0.5 }
            val totalAdv = teamReports.sumOf { it.totalAdvance }
            val totalNet = teamReports.sumOf { it.netEarning }

            table.addCell(Cell().add(Paragraph(tr(team)).setBold().setFontSize(9f)).setPadding(5f))
            table.addCell(Cell().add(Paragraph("${teamReports.size}").setFontSize(9f)).setPadding(5f).setTextAlignment(TextAlignment.CENTER))
            table.addCell(Cell().add(Paragraph(String.format("%.1f", totalDays)).setFontSize(9f)).setPadding(5f).setTextAlignment(TextAlignment.CENTER))
            table.addCell(Cell().add(Paragraph(String.format("%,.2f", totalAdv)).setFontSize(9f)).setPadding(5f).setTextAlignment(TextAlignment.RIGHT).setFontColor(if (totalAdv > 0) errorColor else ColorConstants.BLACK))
            table.addCell(Cell().add(Paragraph(String.format("%,.2f TL", totalNet)).setBold().setFontSize(9f)).setPadding(5f).setTextAlignment(TextAlignment.RIGHT).setFontColor(successColor))
        }

        document.add(table)
    }

    private fun addMaterialTable(document: Document, materials: List<MaterialReport>) {
        val table = Table(
            UnitValue.createPercentArray(floatArrayOf(30f, 12f, 15f, 15f, 15f, 13f))
        ).useAllAvailableWidth()

        listOf("Malzeme Adi", "Birim", "Giris", "Cikis", "Kalan Stok", "Durum")
            .forEach { header ->
                table.addHeaderCell(
                    Cell().add(Paragraph(tr(header)).setBold().setFontSize(9f))
                        .setBackgroundColor(primaryColor)
                        .setFontColor(ColorConstants.WHITE)
                        .setTextAlignment(TextAlignment.CENTER)
                        .setPadding(6f)
                )
            }

        materials.forEachIndexed { idx, report ->
            val bg = if (idx % 2 == 0) ColorConstants.WHITE else DeviceRgb(250, 250, 250)
            val isLow = report.material.currentStock <= report.material.lowStockThreshold
            val statusText = if (isLow) "DUSUK STOK" else "Normal"
            val statusColor = if (isLow) errorColor else successColor

            table.addCell(Cell().add(Paragraph(tr(report.material.name)).setFontSize(9f)).setBackgroundColor(bg).setPadding(5f))
            table.addCell(Cell().add(Paragraph(report.material.unit).setFontSize(9f)).setBackgroundColor(bg).setPadding(5f).setTextAlignment(TextAlignment.CENTER))
            table.addCell(Cell().add(Paragraph(String.format("%.2f", report.totalIncoming)).setFontSize(9f)).setBackgroundColor(bg).setPadding(5f).setTextAlignment(TextAlignment.RIGHT).setFontColor(successColor))
            table.addCell(Cell().add(Paragraph(String.format("%.2f", report.totalOutgoing)).setFontSize(9f)).setBackgroundColor(bg).setPadding(5f).setTextAlignment(TextAlignment.RIGHT).setFontColor(errorColor))
            table.addCell(Cell().add(Paragraph(String.format("%.2f", report.material.currentStock)).setBold().setFontSize(9f)).setBackgroundColor(bg).setPadding(5f).setTextAlignment(TextAlignment.RIGHT))
            table.addCell(Cell().add(Paragraph(statusText).setBold().setFontSize(8f)).setBackgroundColor(bg).setPadding(5f).setTextAlignment(TextAlignment.CENTER).setFontColor(statusColor))
        }

        document.add(table)
    }

    private fun addExpenseTable(document: Document, expenses: List<ExpenseEntity>) {
        // Kategori bazlı özet
        val byCategory = expenses.groupBy { it.category }
        val summaryTable = Table(
            UnitValue.createPercentArray(floatArrayOf(40f, 30f, 30f))
        ).useAllAvailableWidth()

        listOf("Kategori", "Kayit Sayisi", "Toplam (TL)").forEach { header ->
            summaryTable.addHeaderCell(
                Cell().add(Paragraph(tr(header)).setBold().setFontSize(9f))
                    .setBackgroundColor(headerBgColor)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setPadding(6f)
            )
        }

        byCategory.forEach { (cat, catExpenses) ->
            val catName = when (cat.name) {
                "YEMEK" -> "Yemek & Icecek"
                "YAKIT" -> "Yakit & Mazot"
                "MALZEME" -> "Kucuk Malzeme"
                "ULASIM" -> "Ulasim"
                else -> "Diger"
            }
            val total = catExpenses.sumOf { it.amount }
            summaryTable.addCell(Cell().add(Paragraph(catName).setFontSize(9f)).setPadding(5f))
            summaryTable.addCell(Cell().add(Paragraph("${catExpenses.size}").setFontSize(9f)).setPadding(5f).setTextAlignment(TextAlignment.CENTER))
            summaryTable.addCell(Cell().add(Paragraph(String.format("%,.2f", total)).setFontSize(9f)).setPadding(5f).setTextAlignment(TextAlignment.RIGHT))
        }

        val grandTotal = expenses.sumOf { it.amount }
        summaryTable.addCell(Cell(1, 2).add(Paragraph(tr("TOPLAM MASRAF")).setBold().setFontSize(10f)).setBackgroundColor(primaryLightColor).setTextAlignment(TextAlignment.RIGHT).setPadding(6f))
        summaryTable.addCell(Cell().add(Paragraph(String.format("%,.2f TL", grandTotal)).setBold().setFontSize(10f)).setBackgroundColor(primaryColor).setFontColor(ColorConstants.WHITE).setTextAlignment(TextAlignment.RIGHT).setPadding(6f))

        document.add(summaryTable)

        // Detay listesi
        document.add(Paragraph("\n").setFontSize(4f))
        document.add(Paragraph(tr("Masraf Detaylari")).setFontSize(11f).setBold().setMarginBottom(6f))

        val detailTable = Table(
            UnitValue.createPercentArray(floatArrayOf(18f, 38f, 22f, 22f))
        ).useAllAvailableWidth()

        listOf("Tarih", "Aciklama", "Kategori", "Tutar (TL)").forEach { header ->
            detailTable.addHeaderCell(
                Cell().add(Paragraph(tr(header)).setBold().setFontSize(9f))
                    .setBackgroundColor(headerBgColor)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setPadding(5f)
            )
        }

        expenses.sortedByDescending { it.date }.forEachIndexed { idx, expense ->
            val bg = if (idx % 2 == 0) ColorConstants.WHITE else DeviceRgb(250, 250, 250)
            val catName = when (expense.category.name) {
                "YEMEK" -> "Yemek"
                "YAKIT" -> "Yakit"
                "MALZEME" -> "Malzeme"
                "ULASIM" -> "Ulasim"
                else -> "Diger"
            }
            detailTable.addCell(Cell().add(Paragraph(expense.date).setFontSize(8f)).setBackgroundColor(bg).setPadding(4f))
            detailTable.addCell(Cell().add(Paragraph(tr(expense.description)).setFontSize(8f)).setBackgroundColor(bg).setPadding(4f))
            detailTable.addCell(Cell().add(Paragraph(catName).setFontSize(8f)).setBackgroundColor(bg).setPadding(4f).setTextAlignment(TextAlignment.CENTER))
            detailTable.addCell(Cell().add(Paragraph(String.format("%,.2f", expense.amount)).setFontSize(8f)).setBackgroundColor(bg).setPadding(4f).setTextAlignment(TextAlignment.RIGHT))
        }

        document.add(detailTable)
    }

    private fun addCostSummary(document: Document, report: FullReport) {
        val totalMaterial = report.materialReports.sumOf { it.material.currentStock }
        val grandTotal = report.totalWorkerCost + report.totalExpenseCost

        val table = Table(UnitValue.createPercentArray(floatArrayOf(50f, 25f, 25f)))
            .useAllAvailableWidth()

        listOf("Maliyet Kalemi", "Detay", "Tutar (TL)").forEach { header ->
            table.addHeaderCell(
                Cell().add(Paragraph(tr(header)).setBold().setFontSize(11f))
                    .setBackgroundColor(primaryColor)
                    .setFontColor(ColorConstants.WHITE)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setPadding(8f)
            )
        }

        fun addCostRow(label: String, detail: String, amount: Double, bold: Boolean = false, bg: DeviceRgb? = null) {
            val bgColor = bg ?: ColorConstants.WHITE
            table.addCell(Cell().add((if (bold) Paragraph(tr(label)).setBold() else Paragraph(tr(label))).setFontSize(10f)).setBackgroundColor(bgColor).setPadding(8f))
            table.addCell(Cell().add(Paragraph(tr(detail)).setFontSize(9f).setFontColor(ColorConstants.DARK_GRAY)).setBackgroundColor(bgColor).setPadding(8f).setTextAlignment(TextAlignment.CENTER))
            table.addCell(Cell().add((if (bold) Paragraph(String.format("%,.2f TL", amount)).setBold() else Paragraph(String.format("%,.2f TL", amount))).setFontSize(10f)).setBackgroundColor(bgColor).setPadding(8f).setTextAlignment(TextAlignment.RIGHT))
        }

        addCostRow(
            "Isci Maliyeti (Net Hakkedis)",
            "${report.workerReports.size} isci",
            report.totalWorkerCost
        )
        addCostRow(
            "Santiye Kasasi Masraflar",
            "${report.expenses.size} kalem",
            report.totalExpenseCost
        )

        // Toplam
        table.addCell(
            Cell(1, 2).add(Paragraph(tr("GENEL TOPLAM MALIYET")).setBold().setFontSize(13f))
                .setBackgroundColor(primaryColor)
                .setFontColor(ColorConstants.WHITE)
                .setTextAlignment(TextAlignment.RIGHT)
                .setPadding(10f)
        )
        table.addCell(
            Cell().add(Paragraph(String.format("%,.2f TL", grandTotal)).setBold().setFontSize(13f))
                .setBackgroundColor(primaryColor)
                .setFontColor(ColorConstants.WHITE)
                .setTextAlignment(TextAlignment.RIGHT)
                .setPadding(10f)
        )

        document.add(table)

        // Notlar
        document.add(Paragraph("\n"))
        document.add(
            Paragraph(tr("* Bu rapor Santiye Takip uygulamasi tarafindan otomatik olarak olusturulmustur."))
                .setFontSize(8f)
                .setFontColor(ColorConstants.GRAY)
                .setItalic()
        )
        document.add(
            Paragraph(tr("* Isci maliyeti net hakkedis tutaridir (brut kazanc - avans)."))
                .setFontSize(8f)
                .setFontColor(ColorConstants.GRAY)
                .setItalic()
        )
    }
}