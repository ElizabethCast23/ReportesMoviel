package com.example.gestionprojecto

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportePdfGenerator {

    fun generarPdf(
        context: Context,
        fotos: List<Foto>,
        plantilla: String,
        outputFile: File
    ) {
        val pdfDocument = PdfDocument()

        val pageWidth = 595
        val pageHeight = 842

        val fotosPorPagina = if (plantilla == "6") 6 else 4
        val paginas = fotos.chunked(fotosPorPagina)

        paginas.forEachIndexed { pageIndex, fotosPagina ->
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIndex + 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            dibujarPagina(canvas, fotosPagina, plantilla, pageWidth, pageHeight)

            pdfDocument.finishPage(page)
        }

        if (outputFile.parentFile?.exists() == false) {
            outputFile.parentFile?.mkdirs()
        }

        FileOutputStream(outputFile).use { fos ->
            pdfDocument.writeTo(fos)
        }

        pdfDocument.close()
    }

    private fun dibujarPagina(
        canvas: Canvas,
        fotosPagina: List<Foto>,
        plantilla: String,
        pageWidth: Int,
        pageHeight: Int
    ) {
        canvas.drawColor(Color.WHITE)

        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val textPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 10f
            isAntiAlias = true
        }

        val borderPaint = Paint().apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }

        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }

        canvas.drawText("REPORTE FOTOGRÁFICO", 40f, 30f, titlePaint)

        val margin = 25f
        val topStart = 50f
        val spacing = 12f

        if (plantilla == "6") {
            val columns = 2
            val boxWidth = (pageWidth - margin * 2 - spacing) / columns
            val boxHeight = 220f

            for (i in fotosPagina.indices) {
                val row = i / columns
                val col = i % columns

                val left = margin + col * (boxWidth + spacing)
                val top = topStart + row * (boxHeight + spacing)
                val right = left + boxWidth
                val bottom = top + boxHeight

                dibujarBloqueFoto(
                    canvas,
                    fotosPagina[i],
                    left,
                    top,
                    right,
                    bottom,
                    borderPaint,
                    textPaint
                )
            }
        } else {
            val columns = 2
            val boxWidth = (pageWidth - margin * 2 - spacing) / columns
            val boxHeight = 320f

            for (i in fotosPagina.indices) {
                val row = i / columns
                val col = i % columns

                val left = margin + col * (boxWidth + spacing)
                val top = topStart + row * (boxHeight + spacing)
                val right = left + boxWidth
                val bottom = top + boxHeight

                dibujarBloqueFoto(
                    canvas,
                    fotosPagina[i],
                    left,
                    top,
                    right,
                    bottom,
                    borderPaint,
                    textPaint
                )
            }
        }

        canvas.drawLine(20f, pageHeight - 30f, pageWidth - 20f, pageHeight - 30f, linePaint)
        canvas.drawText("Generado por Gestor de Reportes", 25f, pageHeight - 12f, textPaint)
    }

    private fun dibujarBloqueFoto(
        canvas: Canvas,
        foto: Foto,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        borderPaint: Paint,
        textPaint: Paint
    ) {
        canvas.drawRect(left, top, right, bottom, borderPaint)

        val tituloY = top + 15f
        canvas.drawText("FOTO", left + 8f, tituloY, textPaint)

        val imageTop = top + 25f
        val imageBottom = bottom - 55f
        val imageLeft = left + 8f
        val imageRight = right - 8f

        val maxWidth = (imageRight - imageLeft).toInt().coerceAtLeast(1)
        val maxHeight = (imageBottom - imageTop).toInt().coerceAtLeast(1)

        val bitmapEscalado = escalarBitmap(foto.bitmap, maxWidth, maxHeight)
        canvas.drawBitmap(bitmapEscalado, imageLeft, imageTop, null)

        val fecha = formatearFechaHora(foto.fechaHora)

        val descripcion = if (foto.descripcion.isBlank()) {
            "Sin descripción"
        } else {
            foto.descripcion
        }

        canvas.drawText("Fecha: $fecha", left + 8f, bottom - 22f, textPaint)
        canvas.drawText("Desc: ${cortarTexto(descripcion, 35)}", left + 8f, bottom - 8f, textPaint)
    }

    private fun escalarBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        val safeWidth = maxWidth.coerceAtLeast(1)
        val safeHeight = maxHeight.coerceAtLeast(1)

        val ratioBitmap = bitmap.width.toFloat() / bitmap.height.toFloat()
        val ratioMax = safeWidth.toFloat() / safeHeight.toFloat()

        var finalWidth = safeWidth
        var finalHeight = safeHeight

        if (ratioMax > ratioBitmap) {
            finalWidth = (safeHeight * ratioBitmap).toInt().coerceAtLeast(1)
        } else {
            finalHeight = (safeWidth / ratioBitmap).toInt().coerceAtLeast(1)
        }

        return Bitmap.createScaledBitmap(bitmap, finalWidth, finalHeight, true)
    }

    private fun cortarTexto(texto: String, maxChars: Int): String {
        return if (texto.length > maxChars) {
            texto.substring(0, maxChars) + "..."
        } else {
            texto
        }
    }

    private fun formatearFechaHora(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}