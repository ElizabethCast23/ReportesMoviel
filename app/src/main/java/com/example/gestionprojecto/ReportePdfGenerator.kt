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

            dibujarPagina(
                context = context,
                canvas = page.canvas,
                fotosPagina = fotosPagina,
                plantilla = plantilla,
                pageWidth = pageWidth,
                pageHeight = pageHeight,
                pageIndex = pageIndex
            )

            pdfDocument.finishPage(page)
        }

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
            textSize = if (plantilla == "6") 7.5f else 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(68, 114, 196) // Azul, Énfasis 1 de Word
            strokeWidth = 1f
        }

        val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG).apply {
            isFilterBitmap = true
            isDither = true
        }

        val headerBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.encabezado_pag)
        val headerRect = RectF(pageWidth - 132f, 15f, pageWidth - 20f, 58f)
        canvas.drawBitmap(headerBitmap, null, headerRect, imagePaint)

        canvas.drawText("REPORTE FOTOGRÁFICO", pageWidth / 2f, 78f, titlePaint)

        val margin = 25f
        val tableTop = 95f
        val tableBottom = pageHeight - 55f
        val tableWidth = pageWidth - margin * 2
        val tableHeight = tableBottom - tableTop

        val colWidth = tableWidth / 2f
        val grupos = if (plantilla == "6") 3 else 2
        val rowHeight = tableHeight / grupos

        val fotosPorPagina = if (plantilla == "6") 6 else 4
        val padding = 8f
        val lineHeight = textPaint.textSize + 3f

        for (grupo in 0 until grupos) {
            val indexIzquierda = grupo * 2
            val indexDerecha = grupo * 2 + 1

            if (indexIzquierda >= fotosPagina.size) continue

            val topFila = tableTop + grupo * rowHeight
            val bottomFila = topFila + rowHeight

            val fotosGrupo = listOfNotNull(
                fotosPagina.getOrNull(indexIzquierda),
                fotosPagina.getOrNull(indexDerecha)
            )

            val textosGrupo = fotosGrupo.mapIndexed { pos, foto ->
                val indiceReal = grupo * 2 + pos
                val numeroFigura = pageIndex * fotosPorPagina + indiceReal + 1
                val descripcion = if (foto.descripcion.isBlank()) {
                    "Sin descripción"
                } else {
                    foto.descripcion
                }
                "FIG. $numeroFigura: $descripcion"
            }

            val maxWidthTexto = colWidth - padding * 2

            val maxLineas = textosGrupo.maxOf {
                dividirTextoEnLineas(it, maxWidthTexto, textPaint).size
            }

            var altoTexto = (maxLineas * lineHeight) + padding * 2

            val altoMinimoImagen = if (plantilla == "6") 95f else 130f

            if (altoTexto > rowHeight - altoMinimoImagen) {
                altoTexto = rowHeight - altoMinimoImagen
            }

            val topImagen = topFila + altoTexto
            val bottomImagen = bottomFila

            for (columna in 0..1) {
                val foto = fotosPagina.getOrNull(grupo * 2 + columna) ?: continue

                val left = margin + columna * colWidth
                val right = left + colWidth

                canvas.drawRect(left, topFila, right, topFila + altoTexto, borderPaint)

                val numeroFigura = pageIndex * fotosPorPagina + (grupo * 2 + columna) + 1
                val descripcion = if (foto.descripcion.isBlank()) {
                    "Sin descripción"
                } else {
                    foto.descripcion
                }

                val textoCompleto = "FIG. $numeroFigura: $descripcion"

                dibujarTextoAjustado(
                    canvas = canvas,
                    text = textoCompleto,
                    x = left + padding,
                    y = topFila + padding + textPaint.textSize,
                    maxWidth = maxWidthTexto,
                    maxHeight = altoTexto - padding * 2,
                    paint = textPaint
                )

                canvas.drawRect(left, topImagen, right, bottomImagen, borderPaint)

                val imageRect = RectF(
                    left + 6f,
                    topImagen + 6f,
                    right - 6f,
                    bottomImagen - 6f
                )

                val bitmapConFecha = agregarFechaHoraAFoto(foto.bitmap, foto.fechaHora)

                dibujarImagenAjustada(
                    canvas = canvas,
                    bitmap = bitmapConFecha,
                    destino = imageRect,
                    paint = imagePaint
                )
            }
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
            color = Color.rgb(68, 114, 196) // Azul, Énfasis 1
            strokeWidth = 1f
        }

        val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG).apply {
            isFilterBitmap = true
            isDither = true
        }

        val headerBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.encabezado_pag)
        val headerRect = RectF(pageWidth - 132f, 15f, pageWidth - 20f, 58f)
        canvas.drawBitmap(headerBitmap, null, headerRect, imagePaint)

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
        val footerRect = RectF(25f, pageHeight - 42f, 198f, pageHeight - 7f)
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

        val finalRect = if (ratioBitmap > ratioDestino) {
            val alto = destino.width() / ratioBitmap
            val top = destino.top + (destino.height() - alto) / 2f
            RectF(destino.left, top, destino.right, top + alto)
        } else {
            val ancho = destino.height() * ratioBitmap
            val left = destino.left + (destino.width() - ancho) / 2f
            RectF(left, destino.top, left + ancho, destino.bottom)
        }

        canvas.drawBitmap(bitmap, null, finalRect, paint)
    }

    private fun agregarFechaHoraAFoto(bitmap: Bitmap, fechaHora: Long): Bitmap {
        val nuevoBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(nuevoBitmap)

        val texto = formatearFechaHora(fechaHora)
        val textSize = (nuevoBitmap.width * 0.035f).coerceAtLeast(24f)

        val paintTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            this.textSize = textSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(5f, 2f, 2f, Color.BLACK)
        }

        val paintFondo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(160, 0, 0, 0)
            style = Paint.Style.FILL
        }

        val padding = textSize * 0.35f
        val textWidth = paintTexto.measureText(texto)
        val textHeight = textSize

        val left = nuevoBitmap.width - textWidth - padding * 2 - 20f
        val top = nuevoBitmap.height - textHeight - padding * 2 - 20f
        val right = nuevoBitmap.width - 20f
        val bottom = nuevoBitmap.height - 20f

        canvas.drawRoundRect(RectF(left, top, right, bottom), 10f, 10f, paintFondo)

        canvas.drawText(
            texto,
            left + padding,
            bottom - padding,
            paintTexto
        )

        return nuevoBitmap
    }

    private fun dibujarTextoAjustado(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Float,
        maxHeight: Float,
        paint: Paint
    ) {
        val lineas = dividirTextoEnLineas(text, maxWidth, paint)
        val lineHeight = paint.textSize + 3f

        var yActual = y
        val yMaximo = y + maxHeight

        for (linea in lineas) {
            if (yActual > yMaximo) break
            canvas.drawText(linea, x, yActual, paint)
            yActual += lineHeight
        }
    }

    private fun dividirTextoEnLineas(
        text: String,
        maxWidth: Float,
        paint: Paint
    ): List<String> {
        val palabras = text.split(" ")
        val lineas = mutableListOf<String>()
        var lineaActual = ""

        for (palabra in palabras) {
            val prueba = if (lineaActual.isEmpty()) palabra else "$lineaActual $palabra"

            if (paint.measureText(prueba) <= maxWidth) {
                lineaActual = prueba
            } else {
                if (lineaActual.isNotEmpty()) {
                    lineas.add(lineaActual)
                }
                lineaActual = palabra
            }
        }

        if (lineaActual.isNotEmpty()) {
            lineas.add(lineaActual)
        }

        return lineas
    }

    private fun formatearFechaHora(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}