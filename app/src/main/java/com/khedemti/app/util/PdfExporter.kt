package com.khedemti.app.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.khedemti.app.data.entity.CompanyProfileEntity
import com.khedemti.app.data.entity.DevisWithItems
import com.khedemti.app.data.entity.InvoiceWithDetails
import com.khedemti.app.ui.i18n.AppStrings
import java.io.File
import java.io.FileOutputStream

object PdfExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    fun exportAndShareDevis(
        context: Context,
        company: CompanyProfileEntity,
        devisWithItems: DevisWithItems,
        strings: AppStrings
    ): Boolean {
        return runCatching {
            val d = devisWithItems.devis
            val lines = devisWithItems.items.map {
                val dims = if (it.dimensionLength != null && it.dimensionWidth != null) {
                    " (${Formatters.number(it.dimensionLength)}x${Formatters.number(it.dimensionWidth)}m)"
                } else ""
                PdfLine(
                    description = "${it.description}$dims",
                    qtyUnit = "${Formatters.number(it.quantity)} ${it.unit}",
                    unitPrice = Formatters.money(it.unitPrice, company.currencySymbol),
                    total = Formatters.money(it.lineTotal, company.currencySymbol)
                )
            }
            val file = generateDocumentPdf(
                context = context,
                fileName = "${d.devisNumber}.pdf",
                headerLabel = strings.pdfDevisHeader,
                docNumber = d.devisNumber,
                company = company,
                customerName = d.customerNameSnapshot.ifBlank { strings.none },
                workTitle = d.title,
                dateLine = "${strings.date}: ${Formatters.dateMillis(d.createdAt)}   |   ${strings.validUntil}: ${Formatters.dateMillis(d.validUntil)}",
                lines = lines,
                laborLine = if (d.laborTotal > 0) "${strings.laborTotal} (${Formatters.number(d.laborHours)}h)" to Formatters.money(d.laborTotal, company.currencySymbol) else null,
                extraLine = if (d.extraExpenses > 0) strings.extraExpenses to Formatters.money(d.extraExpenses, company.currencySymbol) else null,
                discountLine = if (d.discount > 0) strings.discount to "-${Formatters.money(d.discount, company.currencySymbol)}" else null,
                subtotalLine = strings.subtotal to Formatters.money(d.subtotal, company.currencySymbol),
                taxLine = if (d.taxAmount > 0) "${strings.tax} (${Formatters.number(d.taxRate)}%)" to Formatters.money(d.taxAmount, company.currencySymbol) else null,
                grandTotalLine = strings.grandTotal to Formatters.money(d.grandTotal, company.currencySymbol),
                paidLine = null,
                remainingLine = null,
                footerNotes = d.notes.ifBlank { company.devisNotes }
            )
            sharePdfFile(context, file, "${strings.pdfDevisHeader} ${d.devisNumber}")
            true
        }.getOrDefault(false)
    }

    fun exportAndShareInvoice(
        context: Context,
        company: CompanyProfileEntity,
        invoiceWithDetails: InvoiceWithDetails,
        strings: AppStrings
    ): Boolean {
        return runCatching {
            val inv = invoiceWithDetails.invoice
            val lines = invoiceWithDetails.items.map {
                val dims = if (it.dimensionLength != null && it.dimensionWidth != null) {
                    " (${Formatters.number(it.dimensionLength)}x${Formatters.number(it.dimensionWidth)}m)"
                } else ""
                PdfLine(
                    description = "${it.description}$dims",
                    qtyUnit = "${Formatters.number(it.quantity)} ${it.unit}",
                    unitPrice = Formatters.money(it.unitPrice, company.currencySymbol),
                    total = Formatters.money(it.lineTotal, company.currencySymbol)
                )
            }
            val remaining = (inv.grandTotal - inv.paidAmount).coerceAtLeast(0.0)
            val file = generateDocumentPdf(
                context = context,
                fileName = "${inv.invoiceNumber}.pdf",
                headerLabel = strings.pdfInvoiceHeader,
                docNumber = inv.invoiceNumber,
                company = company,
                customerName = inv.customerNameSnapshot.ifBlank { strings.none },
                workTitle = inv.title,
                dateLine = "${strings.issueDate}: ${Formatters.dateMillis(inv.issueDate)}   |   ${strings.dueDate}: ${Formatters.dateMillis(inv.dueDate)}",
                lines = lines,
                laborLine = if (inv.laborTotal > 0) strings.laborTotal to Formatters.money(inv.laborTotal, company.currencySymbol) else null,
                extraLine = if (inv.extraExpenses > 0) strings.extraExpenses to Formatters.money(inv.extraExpenses, company.currencySymbol) else null,
                discountLine = if (inv.discount > 0) strings.discount to "-${Formatters.money(inv.discount, company.currencySymbol)}" else null,
                subtotalLine = strings.subtotal to Formatters.money(inv.subtotal, company.currencySymbol),
                taxLine = if (inv.taxAmount > 0) "${strings.tax} (${Formatters.number(inv.taxRate)}%)" to Formatters.money(inv.taxAmount, company.currencySymbol) else null,
                grandTotalLine = strings.grandTotal to Formatters.money(inv.grandTotal, company.currencySymbol),
                paidLine = strings.paidAmount to Formatters.money(inv.paidAmount, company.currencySymbol),
                remainingLine = strings.remainingBalance to Formatters.money(remaining, company.currencySymbol),
                footerNotes = inv.notes.ifBlank { company.invoiceNotes }
            )
            sharePdfFile(context, file, "${strings.pdfInvoiceHeader} ${inv.invoiceNumber}")
            true
        }.getOrDefault(false)
    }

    private data class PdfLine(
        val description: String,
        val qtyUnit: String,
        val unitPrice: String,
        val total: String
    )

    private fun generateDocumentPdf(
        context: Context,
        fileName: String,
        headerLabel: String,
        docNumber: String,
        company: CompanyProfileEntity,
        customerName: String,
        workTitle: String,
        dateLine: String,
        lines: List<PdfLine>,
        laborLine: Pair<String, String>?,
        extraLine: Pair<String, String>?,
        discountLine: Pair<String, String>?,
        subtotalLine: Pair<String, String>,
        taxLine: Pair<String, String>?,
        grandTotalLine: Pair<String, String>,
        paidLine: Pair<String, String>?,
        remainingLine: Pair<String, String>?,
        footerNotes: String
    ): File {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val navyPaint = Paint().apply { color = Color.rgb(27, 58, 92) }
        val amberPaint = Paint().apply { color = Color.rgb(217, 119, 6) }
        val lightBgPaint = Paint().apply { color = Color.rgb(241, 245, 249) }
        val borderPaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
        }

        val headerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(226, 232, 240)
            textSize = 10f
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 41, 59)
            textSize = 10.5f
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(100, 116, 139)
            textSize = 9.5f
        }

        // Top Banner
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 96f, navyPaint)
        canvas.drawRect(0f, 96f, PAGE_WIDTH.toFloat(), 100f, amberPaint)
        canvas.drawText(company.companyName.ifBlank { "Khedemti" }, MARGIN, 36f, headerTitlePaint)
        canvas.drawText(company.tradeType, MARGIN, 54f, headerSubPaint)
        val contactLine = listOf(company.phone, company.email, company.city).filter { it.isNotBlank() }.joinToString("  •  ")
        canvas.drawText(contactLine, MARGIN, 70f, headerSubPaint)
        if (company.taxId.isNotBlank()) {
            canvas.drawText(company.taxId, MARGIN, 84f, headerSubPaint)
        }

        val rightAlignHeader = Paint(headerTitlePaint).apply { textAlign = Paint.Align.RIGHT }
        val rightAlignSub = Paint(headerSubPaint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText(headerLabel, PAGE_WIDTH - MARGIN, 40f, rightAlignHeader)
        canvas.drawText(docNumber, PAGE_WIDTH - MARGIN, 58f, rightAlignSub)

        var y = 124f
        // Customer & Job box
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 62f, lightBgPaint)
        canvas.drawText("Client: $customerName", MARGIN + 12f, y + 20f, boldPaint)
        canvas.drawText(workTitle, MARGIN + 12f, y + 37f, bodyPaint)
        canvas.drawText(dateLine, MARGIN + 12f, y + 53f, mutedPaint)
        y += 82f

        // Table Header
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 24f, navyPaint)
        val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val thRight = Paint(thPaint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("Description", MARGIN + 8f, y + 16f, thPaint)
        canvas.drawText("Qté", 340f, y + 16f, thRight)
        canvas.drawText("P.U.", 440f, y + 16f, thRight)
        canvas.drawText("Total", PAGE_WIDTH - MARGIN - 8f, y + 16f, thRight)
        y += 24f

        val bodyRight = Paint(bodyPaint).apply { textAlign = Paint.Align.RIGHT }
        val boldRight = Paint(boldPaint).apply { textAlign = Paint.Align.RIGHT }

        lines.take(18).forEachIndexed { idx, line ->
            if (idx % 2 == 1) {
                canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 22f, lightBgPaint)
            }
            val desc = if (line.description.length > 42) line.description.take(39) + "..." else line.description
            canvas.drawText(desc, MARGIN + 8f, y + 15f, bodyPaint)
            canvas.drawText(line.qtyUnit, 340f, y + 15f, bodyRight)
            canvas.drawText(line.unitPrice, 440f, y + 15f, bodyRight)
            canvas.drawText(line.total, PAGE_WIDTH - MARGIN - 8f, y + 15f, bodyRight)
            canvas.drawLine(MARGIN, y + 22f, PAGE_WIDTH - MARGIN, y + 22f, borderPaint)
            y += 22f
        }

        y += 14f
        fun drawSummaryRow(label: String, value: String, bold: Boolean = false) {
            val lPaint = if (bold) boldPaint else bodyPaint
            val rPaint = if (bold) boldRight else bodyRight
            canvas.drawText(label, 310f, y, lPaint)
            canvas.drawText(value, PAGE_WIDTH - MARGIN - 8f, y, rPaint)
            y += 18f
        }

        laborLine?.let { drawSummaryRow(it.first, it.second) }
        extraLine?.let { drawSummaryRow(it.first, it.second) }
        discountLine?.let { drawSummaryRow(it.first, it.second) }
        drawSummaryRow(subtotalLine.first, subtotalLine.second, bold = true)
        taxLine?.let { drawSummaryRow(it.first, it.second) }

        y += 4f
        canvas.drawRect(300f, y - 14f, PAGE_WIDTH - MARGIN, y + 10f, navyPaint)
        val totalWhiteL = Paint(thPaint).apply { textSize = 11.5f }
        val totalWhiteR = Paint(thRight).apply { textSize = 11.5f }
        canvas.drawText(grandTotalLine.first, 310f, y + 2f, totalWhiteL)
        canvas.drawText(grandTotalLine.second, PAGE_WIDTH - MARGIN - 8f, y + 2f, totalWhiteR)
        y += 26f

        paidLine?.let { drawSummaryRow(it.first, it.second) }
        remainingLine?.let { drawSummaryRow(it.first, it.second, bold = true) }

        if (footerNotes.isNotBlank()) {
            y = (y + 18f).coerceAtMost(PAGE_HEIGHT - 70f)
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, borderPaint)
            y += 16f
            canvas.drawText(footerNotes.take(90), MARGIN, y, mutedPaint)
        }

        doc.finishPage(page)

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(exportDir, fileName.replace("/", "_"))
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    private fun sharePdfFile(context: Context, file: File, subject: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, subject).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
