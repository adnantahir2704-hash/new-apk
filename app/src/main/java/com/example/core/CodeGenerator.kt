package com.example.core

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

enum class LabelCodeFormat(val displayName: String) {
    BARCODE("Barcode"),
    QR_CODE("QR Code"),
    BOTH("Both")
}

object CodeGenerator {

    private val writer = MultiFormatWriter()

    fun encodeQrMatrix(content: String, marginModules: Int = 1): BitMatrix? {
        val clean = content.trim().ifEmpty { return null }
        return try {
            val hints = mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.MARGIN to marginModules
            )
            writer.encode(clean, BarcodeFormat.QR_CODE, 1, 1, hints)
        } catch (_: Throwable) {
            null
        }
    }

    fun encodeCode128Matrix(content: String, marginModules: Int = 0): BitMatrix? {
        val clean = sanitizeCode128(content).ifEmpty { return null }
        return try {
            val hints = mapOf(
                EncodeHintType.MARGIN to marginModules
            )
            writer.encode(clean, BarcodeFormat.CODE_128, 1, 1, hints)
        } catch (_: Throwable) {
            null
        }
    }

    fun generateQrBitmap(
        content: String,
        sizePx: Int = 384,
        fgColor: Int = Color.parseColor("#111827"),
        bgColor: Int = Color.WHITE,
        marginModules: Int = 1
    ): Bitmap? {
        val matrix = encodeQrMatrix(content, marginModules) ?: return null
        val modules = matrix.width.coerceAtLeast(1)
        val scale = (sizePx / modules).coerceAtLeast(1)
        val outSize = modules * scale
        val pixels = IntArray(outSize * outSize)
        for (y in 0 until modules) {
            val pyStart = y * scale
            for (x in 0 until modules) {
                val color = if (matrix.get(x, y)) fgColor else bgColor
                val pxStart = x * scale
                for (dy in 0 until scale) {
                    val rowOffset = (pyStart + dy) * outSize + pxStart
                    for (dx in 0 until scale) {
                        pixels[rowOffset + dx] = color
                    }
                }
            }
        }
        return Bitmap.createBitmap(pixels, outSize, outSize, Bitmap.Config.ARGB_8888)
    }

    fun generateCode128Bitmap(
        content: String,
        widthPx: Int = 520,
        heightPx: Int = 130,
        fgColor: Int = Color.parseColor("#111827"),
        bgColor: Int = Color.WHITE
    ): Bitmap? {
        val matrix = encodeCode128Matrix(content, marginModules = 2) ?: return null
        val modules = matrix.width.coerceAtLeast(1)
        val scale = (widthPx / modules).coerceAtLeast(1)
        val outWidth = modules * scale
        val outHeight = heightPx.coerceAtLeast(24)
        val row = IntArray(outWidth)
        for (x in 0 until modules) {
            val color = if (matrix.get(x, 0)) fgColor else bgColor
            val start = x * scale
            for (dx in 0 until scale) {
                row[start + dx] = color
            }
        }
        val pixels = IntArray(outWidth * outHeight)
        for (y in 0 until outHeight) {
            System.arraycopy(row, 0, pixels, y * outWidth, outWidth)
        }
        return Bitmap.createBitmap(pixels, outWidth, outHeight, Bitmap.Config.ARGB_8888)
    }

    /**
     * Draws a crisp, vector-sharp ISO/IEC 18004 QR code directly on a PDF or Canvas.
     */
    fun drawRealQrCode(
        canvas: Canvas,
        content: String,
        left: Float,
        top: Float,
        size: Float,
        fgColor: Int = Color.parseColor("#111827"),
        bgColor: Int = Color.WHITE,
        marginModules: Int = 1
    ): Boolean {
        val matrix = encodeQrMatrix(content, marginModules) ?: return false
        val modulesW = matrix.width.coerceAtLeast(1)
        val modulesH = matrix.height.coerceAtLeast(1)
        val cellW = size / modulesW
        val cellH = size / modulesH

        val bgPaint = Paint().apply {
            color = bgColor
            style = Paint.Style.FILL
            isAntiAlias = false
        }
        val fgPaint = Paint().apply {
            color = fgColor
            style = Paint.Style.FILL
            isAntiAlias = false
        }
        canvas.drawRect(left, top, left + size, top + size, bgPaint)

        // Slight overlap (0.12px) prevents hairline white seams between adjacent PDF modules.
        val overlap = 0.12f
        for (y in 0 until modulesH) {
            val ry = top + y * cellH
            var x = 0
            while (x < modulesW) {
                if (matrix.get(x, y)) {
                    val runStart = x
                    while (x < modulesW && matrix.get(x, y)) x++
                    val rx = left + runStart * cellW
                    val rw = (x - runStart) * cellW
                    canvas.drawRect(rx, ry, rx + rw + overlap, ry + cellH + overlap, fgPaint)
                } else {
                    x++
                }
            }
        }
        return true
    }

    /**
     * Draws a crisp, vector-sharp ISO/IEC 15417 Code 128 barcode directly on a PDF or Canvas.
     */
    fun drawRealCode128Barcode(
        canvas: Canvas,
        content: String,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        fgColor: Int = Color.parseColor("#111827"),
        quietZoneModules: Int = 4
    ): Boolean {
        val matrix = encodeCode128Matrix(content, marginModules = quietZoneModules) ?: return false
        val modules = matrix.width.coerceAtLeast(1)
        val barUnit = width / modules
        val fgPaint = Paint().apply {
            color = fgColor
            style = Paint.Style.FILL
            isAntiAlias = false
        }
        var x = 0
        while (x < modules) {
            if (matrix.get(x, 0)) {
                val runStart = x
                while (x < modules && matrix.get(x, 0)) x++
                val rx = left + runStart * barUnit
                val rw = (x - runStart) * barUnit
                canvas.drawRect(rx, top, rx + rw, top + height, fgPaint)
            } else {
                x++
            }
        }
        return true
    }

    fun formatBarcodeTypeLabel(format: Int): String = when (format) {
        Barcode.FORMAT_QR_CODE -> "QR CODE"
        Barcode.FORMAT_EAN_13 -> "EAN-13"
        Barcode.FORMAT_EAN_8 -> "EAN-8"
        Barcode.FORMAT_UPC_A -> "UPC-A"
        Barcode.FORMAT_UPC_E -> "UPC-E"
        Barcode.FORMAT_CODE_128 -> "CODE 128"
        Barcode.FORMAT_CODE_39 -> "CODE 39"
        Barcode.FORMAT_CODE_93 -> "CODE 93"
        Barcode.FORMAT_ITF -> "ITF"
        Barcode.FORMAT_PDF417 -> "PDF417"
        Barcode.FORMAT_AZTEC -> "AZTEC"
        Barcode.FORMAT_DATA_MATRIX -> "DATA MATRIX"
        Barcode.FORMAT_CODABAR -> "CODABAR"
        else -> "BARCODE"
    }

    private fun sanitizeCode128(raw: String): String {
        val filtered = raw.trim().filter { it.code in 32..126 }
        return filtered.ifEmpty { "ATPOS" }.take(64)
    }
}
