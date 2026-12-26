package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.File
import java.io.FileOutputStream

object QrCodeGenerator {

    fun generateQrBitmap(content: String, sizePx: Int = 720): Bitmap {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
            EncodeHintType.MARGIN to 2
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#FFFDF8"))

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#18120C")
        }
        val pixels = IntArray(sizePx * sizePx)
        bitmap.getPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
        for (y in 0 until sizePx) {
            val offset = y * sizePx
            for (x in 0 until sizePx) {
                if (matrix[x, y]) {
                    pixels[offset + x] = paint.color
                }
            }
        }
        bitmap.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
        return bitmap
    }

    /** Creates a polished printable table-tent PNG card with cafe name, table badge, and QR code. */
    fun generateTableCardBitmap(
        cafeName: String,
        tableNumber: String,
        qrContent: String
    ): Bitmap {
        val width = 800
        val height = 1040
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Deep espresso card background
        canvas.drawColor(Color.parseColor("#120E0A"))

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.parseColor("#D97706")
        }
        canvas.drawRoundRect(RectF(28f, 28f, width - 28f, height - 28f), 44f, 44f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFF8EE")
            textSize = 46f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText(cafeName, width / 2f, 128f, titlePaint)

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FBBF24")
            textSize = 28f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("SCAN FOR 3D & AR MENU", width / 2f, 178f, subtitlePaint)

        // White rounded QR frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFFDF8")
        }
        val frameRect = RectF(110f, 226f, width - 110f, 806f)
        canvas.drawRoundRect(frameRect, 36f, 36f, framePaint)

        val qrBmp = generateQrBitmap(qrContent, 520)
        canvas.drawBitmap(qrBmp, 140f, 256f, null)

        // Table pill
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F59E0B")
        }
        canvas.drawRoundRect(RectF(230f, 856f, width - 230f, 944f), 44f, 44f, pillPaint)

        val tablePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#120E0A")
            textSize = 42f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("TABLE ${sanitizeTableNumber(tableNumber)}", width / 2f, 915f, tablePaint)

        return bitmap
    }

    fun saveQrToGallery(context: Context, bitmap: Bitmap, tableNumber: String): Result<String> {
        return runCatching {
            val fileName = "HamroCafe_Table_${sanitizeTableNumber(tableNumber)}_${System.currentTimeMillis()}.png"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/HamroCafe")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("Unable to create gallery entry")
                resolver.openOutputStream(uri)?.use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                } ?: error("Unable to open output stream")
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                "Saved to Pictures/HamroCafe/$fileName"
            } else {
                val dir = File(context.cacheDir, "qr_codes").apply { mkdirs() }
                val file = File(dir, fileName)
                FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                "Prepared $fileName"
            }
        }
    }

    fun shareQrImage(context: Context, bitmap: Bitmap, cafeName: String, tableNumber: String) {
        val dir = File(context.cacheDir, "qr_codes").apply { mkdirs() }
        val file = File(dir, "table_${sanitizeTableNumber(tableNumber)}_qr.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "$cafeName — Table ${sanitizeTableNumber(tableNumber)} 3D & AR QR Menu"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Table QR Code"))
    }
}
