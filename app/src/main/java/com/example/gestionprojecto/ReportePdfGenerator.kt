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

            dibujarPagina(
                context = context,
                canvas = canvas,
                fotosPagina = fotosPagina,
                plantilla = plantilla,
                pageWidth = pageWidth,
                pageHeight = pageHeight,
                pageIndex = pageIndex
            )

            pdfDocument.finishPage(page)
        }

        // =========================
        // HOJA FINAL: OBSERVACIONES
        // =========================
        val observacionesPageInfo =
            PdfDocument.PageInfo.Builder(pageWidth, pageHeight, paginas.size + 1).create()

        val observacionesPage = pdfDocument.startPage(observacionesPageInfo)

        dibujarPaginaObservaciones(
            context = context,
            canvas = observacionesPage.canvas,
            fotos = fotos,
            pageWidth = pageWidth,
            pageHeight = pageHeight
        )

        pdfDocument.finishPage(observacionesPage)

        if (outputFile.parentFile?.exists() == false) {
            outputFile.parentFile?.mkdirs()
        }

        FileOutputStream(outputFile).use { fos ->
            pdfDocument.writeTo(fos)
        }

        pdfDocument.close()
    }

    private fun dibujarPagina(
        context: Context,
        canvas: Canvas,
        fotosPagina: List<Foto>,
        plantilla: String,
        pageWidth: Int,
        pageHeight: Int,
        pageIndex: Int
    ) {
        canvas.drawColor(Color.WHITE)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(39, 53, 121)
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(40, 40, 40)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(40, 40, 40)
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.GRAY
            strokeWidth = 1f
        }

        val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG).apply {
            isFilterBitmap = true
            isDither = true
        }

        // HEADER
        val headerBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.encabezado_pag)
        val headerRect = RectF(
            pageWidth - 132f,
            15f,
            pageWidth - 20f,
            58f
        )
        canvas.drawBitmap(headerBitmap, null, headerRect, imagePaint)

        // TÍTULO
        canvas.drawText("REPORTE FOTOGRÁFICO", pageWidth / 2f, 78f, titlePaint)

        // TABLA
        val margin = 25f
        val tableTop = 95f
        val tableBottom = pageHeight - 55f
        val tableWidth = pageWidth - margin * 2
        val tableHeight = tableBottom - tableTop

        val colWidth = tableWidth / 2f

        val grupos = if (plantilla == "6") 3 else 2

        val altoTexto = if (plantilla == "6") 28f else 35f
        val altoImagen = (tableHeight / grupos) - altoTexto

        val fotosPorPagina = if (plantilla == "6") 6 else 4

        for (i in fotosPagina.indices) {
            val filaGrupo = i / 2
            val columna = i % 2

            val left = margin + columna * colWidth
            val right = left + colWidth

            val topTexto = tableTop + filaGrupo * (altoTexto + altoImagen)
            val bottomTexto = topTexto + altoTexto

            val topImagen = bottomTexto
            val bottomImagen = topImagen + altoImagen

            val foto = fotosPagina[i]

            // CELDA TEXTO
            canvas.drawRect(left, topTexto, right, bottomTexto, borderPaint)

            val padding = 8f
            val descripcion = if (foto.descripcion.isBlank()) {
                "Sin descripción"
            } else {
                foto.descripcion
            }

            val fecha = formatearFechaHora(foto.fechaHora)
            val numeroFigura = pageIndex * fotosPorPagina + i + 1

            canvas.drawText(
                "FIG. $numeroFigura: ${cortarTexto(descripcion, 30)}",
                left + padding,
                topTexto + 12f,
                boldPaint
            )

            canvas.drawText(
                "Fecha: $fecha",
                left + padding,
                topTexto + 25f,
                textPaint
            )

            // CELDA IMAGEN
            canvas.drawRect(left, topImagen, right, bottomImagen, borderPaint)

            val imagePadding = 6f
            val imageRect = RectF(
                left + imagePadding,
                topImagen + imagePadding,
                right - imagePadding,
                bottomImagen - imagePadding
            )

            dibujarImagenAjustada(
                canvas = canvas,
                bitmap = foto.bitmap,
                destino = imageRect,
                paint = imagePaint
            )
        }

        dibujarFooter(context, canvas, pageWidth, pageHeight, linePaint, imagePaint)
    }

    private fun dibujarPaginaObservaciones(
        context: Context,
        canvas: Canvas,
        fotos: List<Foto>,
        pageWidth: Int,
        pageHeight: Int
    ) {
        canvas.drawColor(Color.WHITE)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(39, 53, 121)
            textSize = 17f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(40, 40, 40)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.GRAY
            strokeWidth = 1f
        }

        val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG).apply {
            isFilterBitmap = true
            isDither = true
        }

        // HEADER
        val headerBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.encabezado_pag)
        val headerRect = RectF(
            pageWidth - 132f,
            15f,
            pageWidth - 20f,
            58f
        )
        canvas.drawBitmap(headerBitmap, null, headerRect, imagePaint)

        // TÍTULO OBSERVACIONES
        canvas.drawText("OBSERVACIONES", pageWidth / 2f, 85f, titlePaint)

        var y = 125f
        val margenIzquierdo = 55f
        val saltoLinea = 22f

        fotos.forEachIndexed { index, foto ->
            val fecha = formatearFechaHora(foto.fechaHora)

            canvas.drawText(
                "FIG. ${index + 1}: ($fecha):",
                margenIzquierdo,
                y,
                textPaint
            )

            y += saltoLinea

            if (y > pageHeight - 75f) {
                // Si tienes muchísimas fotos, evita que se dibuje encima del footer.
                // Para más de una hoja de observaciones, luego se puede paginar.
                return@forEachIndexed
            }
        }

        dibujarFooter(context, canvas, pageWidth, pageHeight, linePaint, imagePaint)
    }

    private fun dibujarFooter(
        context: Context,
        canvas: Canvas,
        pageWidth: Int,
        pageHeight: Int,
        linePaint: Paint,
        imagePaint: Paint
    ) {
        val footerLineY = pageHeight - 48f
        canvas.drawLine(20f, footerLineY, pageWidth - 20f, footerLineY, linePaint)

        val footerBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.pie_pag)
        val footerRect = RectF(
            25f,
            pageHeight - 42f,
            198f,
            pageHeight - 7f
        )
        canvas.drawBitmap(footerBitmap, null, footerRect, imagePaint)
    }

    private fun dibujarImagenAjustada(
        canvas: Canvas,
        bitmap: Bitmap,
        destino: RectF,
        paint: Paint
    ) {
        val ratioBitmap = bitmap.width.toFloat() / bitmap.height.toFloat()
        val ratioDestino = destino.width() / destino.height()

        val finalRect: RectF = if (ratioBitmap > ratioDestino) {
            val alto = destino.width() / ratioBitmap
            val top = destino.top + (destino.height() - alto) / 2f

            RectF(
                destino.left,
                top,
                destino.right,
                top + alto
            )
        } else {
            val ancho = destino.height() * ratioBitmap
            val left = destino.left + (destino.width() - ancho) / 2f

            RectF(
                left,
                destino.top,
                left + ancho,
                destino.bottom
            )
        }

        canvas.drawBitmap(bitmap, null, finalRect, paint)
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