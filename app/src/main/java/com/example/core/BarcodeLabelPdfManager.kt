package com.example.core

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.example.data.model.CashClosing
import com.example.data.model.Product
import java.io.FileOutputStream

data class LabelPrintItem(
    val product: Product,
    val copies: Int
)

data class LabelPrintOptions(
    val format: LabelCodeFormat = LabelCodeFormat.BARCODE,
    val showPrice: Boolean = true,
    val showStoreName: Boolean = true
)

fun printBarcodeLabelsPdf(
    context: Context,
    businessName: String,
    items: List<LabelPrintItem>,
    options: LabelPrintOptions = LabelPrintOptions()
) {
    val expanded = items.flatMap { entry -> List(entry.copies.coerceIn(1, 48)) { entry.product } }
    if (expanded.isEmpty()) return

    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
    val jobName = "ATPOS_Barcode_Labels_${todayDayKey()}"

    printManager.print(
        jobName,
        object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                val pages = ((expanded.size + 23) / 24).coerceAtLeast(1)
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(pages)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val pdf = PdfDocument()
                try {
                    val pageWidth = 595
                    val pageHeight = 842
                    val cols = 3
                    val rows = 8
                    val perPage = cols * rows
                    val marginX = 24f
                    val marginY = 26f
                    val gapX = 10f
                    val gapY = 8f
                    val cardW = (pageWidth - marginX * 2 - gapX * (cols - 1)) / cols
                    val cardH = (pageHeight - marginY * 2 - gapY * (rows - 1)) / rows

                    val totalPages = (expanded.size + perPage - 1) / perPage
                    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#CBD5E1")
                        style = Paint.Style.STROKE
                        strokeWidth = 0.8f
                    }
                    val storePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#0A606B")
                        textSize = 7.5f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textAlign = Paint.Align.CENTER
                    }
                    val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#182B32")
                        textSize = 9f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textAlign = Paint.Align.CENTER
                    }
                    val pricePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#007D8A")
                        textSize = 10f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textAlign = Paint.Align.CENTER
                    }
                    val codePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#334155")
                        textSize = 7.2f
                        typeface = Typeface.MONOSPACE
                        textAlign = Paint.Align.CENTER
                    }
                    val leftStorePaint = Paint(storePaint).apply { textAlign = Paint.Align.LEFT }
                    val leftNamePaint = Paint(namePaint).apply { textAlign = Paint.Align.LEFT; textSize = 8.4f }
                    val leftPricePaint = Paint(pricePaint).apply { textAlign = Paint.Align.LEFT; textSize = 9.2f }
                    val leftCodePaint = Paint(codePaint).apply { textAlign = Paint.Align.LEFT; textSize = 6.8f }
                    val fgDark = Color.parseColor("#111827")

                    for (pageIdx in 0 until totalPages) {
                        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIdx + 1).create()
                        val page = pdf.startPage(pageInfo)
                        val canvas = page.canvas
                        canvas.drawColor(Color.WHITE)

                        val start = pageIdx * perPage
                        val end = (start + perPage).coerceAtMost(expanded.size)
                        for (i in start until end) {
                            val local = i - start
                            val c = local % cols
                            val r = local / cols
                            val left = marginX + c * (cardW + gapX)
                            val top = marginY + r * (cardH + gapY)
                            val rect = RectF(left, top, left + cardW, top + cardH)
                            canvas.drawRoundRect(rect, 6f, 6f, borderPaint)

                            val p = expanded[i]
                            val code = p.barcode.ifBlank { p.sku.ifBlank { p.id.take(10).uppercase() } }
                            val cx = left + cardW / 2f

                            when (options.format) {
                                LabelCodeFormat.BARCODE -> {
                                    var textY = top + 14f
                                    if (options.showStoreName) {
                                        canvas.drawText(businessName.uppercase().take(24), cx, textY, storePaint)
                                        textY += 12f
                                    } else {
                                        textY += 4f
                                    }
                                    canvas.drawText(p.name.take(26), cx, textY, namePaint)
                                    textY += 12f
                                    if (options.showPrice) {
                                        canvas.drawText("${formatPkr(p.retailPrice)} / ${p.unit}", cx, textY, pricePaint)
                                        textY += 7f
                                    } else {
                                        textY += 3f
                                    }
                                    val barHeight = (top + cardH - 16f - textY).coerceIn(22f, 36f)
                                    CodeGenerator.drawRealCode128Barcode(
                                        canvas = canvas,
                                        content = code,
                                        left = left + 12f,
                                        top = textY,
                                        width = cardW - 24f,
                                        height = barHeight,
                                        fgColor = fgDark
                                    )
                                    canvas.drawText(code.take(24), cx, textY + barHeight + 9f, codePaint)
                                }

                                LabelCodeFormat.QR_CODE -> {
                                    val qrSize = (cardH - 18f).coerceAtMost(64f)
                                    val qrLeft = left + 10f
                                    val qrTop = top + (cardH - qrSize) / 2f
                                    CodeGenerator.drawRealQrCode(
                                        canvas = canvas,
                                        content = code,
                                        left = qrLeft,
                                        top = qrTop,
                                        size = qrSize,
                                        fgColor = fgDark
                                    )
                                    val infoX = qrLeft + qrSize + 8f
                                    var infoY = top + 24f
                                    if (options.showStoreName) {
                                        canvas.drawText(businessName.uppercase().take(16), infoX, infoY, leftStorePaint)
                                        infoY += 14f
                                    }
                                    canvas.drawText(p.name.take(16), infoX, infoY, leftNamePaint)
                                    infoY += 14f
                                    if (options.showPrice) {
                                        canvas.drawText(formatPkr(p.retailPrice), infoX, infoY, leftPricePaint)
                                        infoY += 13f
                                    }
                                    canvas.drawText(code.take(16), infoX, infoY, leftCodePaint)
                                }

                                LabelCodeFormat.BOTH -> {
                                    val qrSize = 44f
                                    val qrLeft = left + 9f
                                    val qrTop = top + 9f
                                    CodeGenerator.drawRealQrCode(
                                        canvas = canvas,
                                        content = code,
                                        left = qrLeft,
                                        top = qrTop,
                                        size = qrSize,
                                        fgColor = fgDark
                                    )
                                    val infoX = qrLeft + qrSize + 7f
                                    var infoY = top + 19f
                                    if (options.showStoreName) {
                                        canvas.drawText(businessName.uppercase().take(17), infoX, infoY, leftStorePaint)
                                        infoY += 12f
                                    }
                                    canvas.drawText(p.name.take(18), infoX, infoY, leftNamePaint)
                                    infoY += 13f
                                    if (options.showPrice) {
                                        canvas.drawText("${formatPkr(p.retailPrice)}/${p.unit}", infoX, infoY, leftPricePaint)
                                    }
                                    val barTop = top + 58f
                                    CodeGenerator.drawRealCode128Barcode(
                                        canvas = canvas,
                                        content = code,
                                        left = left + 10f,
                                        top = barTop,
                                        width = cardW - 20f,
                                        height = 21f,
                                        fgColor = fgDark
                                    )
                                    canvas.drawText(code.take(26), cx, barTop + 29f, codePaint)
                                }
                            }
                        }
                        pdf.finishPage(page)
                    }
                    FileOutputStream(destination.fileDescriptor).use { pdf.writeTo(it) }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    pdf.close()
                }
            }
        },
        null
    )
}

fun printShiftZReportPdf(
    context: Context,
    businessName: String,
    closing: CashClosing,
    cashierName: String
) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
    val jobName = "ATPOS_Shift_ZReport_${closing.dayKey}"

    printManager.print(
        jobName,
        object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val pdf = PdfDocument()
                try {
                    val pageWidth = 420
                    val pageHeight = 620
                    val page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create())
                    val canvas = page.canvas
                    canvas.drawColor(Color.WHITE)

                    val bannerPaint = Paint().apply { color = Color.parseColor("#08333A") }
                    canvas.drawRect(0f, 0f, pageWidth.toFloat(), 84f, bannerPaint)

                    val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.WHITE
                        textSize = 18f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textAlign = Paint.Align.CENTER
                    }
                    val whiteSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#9DF8CC")
                        textSize = 11f
                        textAlign = Paint.Align.CENTER
                    }
                    canvas.drawText(businessName.uppercase().take(32), pageWidth / 2f, 38f, whiteBold)
                    canvas.drawText("SHIFT CLOSING Z-REPORT", pageWidth / 2f, 60f, whiteSub)

                    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#475569")
                        textSize = 12f
                    }
                    val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#182B32")
                        textSize = 12f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textAlign = Paint.Align.RIGHT
                    }
                    val linePaint = Paint().apply {
                        color = Color.parseColor("#CBD5E1")
                        strokeWidth = 1f
                    }

                    var y = 120f
                    fun row(l: String, v: String, highlightColor: Int? = null) {
                        val prev = valPaint.color
                        if (highlightColor != null) valPaint.color = highlightColor
                        canvas.drawText(l, 28f, y, labelPaint)
                        canvas.drawText(v, pageWidth - 28f, y, valPaint)
                        valPaint.color = prev
                        y += 28f
                    }

                    row("Business Date", closing.dayKey)
                    row("Cashier / Operator", cashierName.ifBlank { closing.userName }.ifBlank { "Owner" })
                    canvas.drawLine(28f, y - 10f, pageWidth - 28f, y - 10f, linePaint)
                    y += 10f
                    row("Opening Cash Drawer", formatPkr(closing.openingCash))
                    row("Cash Sales (+)", formatPkr(closing.cashSales), Color.parseColor("#00875A"))
                    row("Cash Expenses (-)", "-${formatPkr(closing.cashExpenses)}", Color.parseColor("#BA1A1A"))
                    canvas.drawLine(28f, y - 10f, pageWidth - 28f, y - 10f, linePaint)
                    y += 10f
                    row("Expected Closing Cash", formatPkr(closing.expectedCash), Color.parseColor("#007D8A"))
                    row("Actual Counted Cash", formatPkr(closing.actualCash))
                    row(
                        "Cash Variance",
                        formatPkr(closing.variance),
                        if (closing.variance < 0.0) Color.parseColor("#BA1A1A") else Color.parseColor("#00875A")
                    )

                    if (closing.notes.isNotBlank()) {
                        y += 10f
                        canvas.drawText("Notes: ${closing.notes}", 28f, y, labelPaint)
                        y += 26f
                    }

                    y = (pageHeight - 96).toFloat()
                    canvas.drawLine(40f, y, 180f, y, linePaint)
                    canvas.drawLine(240f, y, 380f, y, linePaint)
                    val sigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#64748B")
                        textSize = 10f
                        textAlign = Paint.Align.CENTER
                    }
                    canvas.drawText("Cashier Signature", 110f, y + 16f, sigPaint)
                    canvas.drawText("Manager / Owner", 310f, y + 16f, sigPaint)
                    canvas.drawText("Generated by AT POS TRADER", pageWidth / 2f, pageHeight - 28f, sigPaint)

                    pdf.finishPage(page)
                    FileOutputStream(destination.fileDescriptor).use { pdf.writeTo(it) }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    pdf.close()
                }
            }
        },
        null
    )
}
