package com.example.gestionprojecto

import android.content.Context
import android.graphics.*
import org.apache.poi.xwpf.usermodel.*
import org.apache.poi.util.Units
import org.apache.poi.wp.usermodel.HeaderFooterType
import java.io.*
import java.math.BigInteger
import java.text.SimpleDateFormat
import java.util.*

object ReporteWordGenerator {

    fun generarWordReport(
        fotos: List<Foto>,
        plantilla: String,
        wordFile: File,
        context: Context
    ) {
        val document = XWPFDocument()
        val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

        // =========================
        // HEADER
        // =========================
        try {
            val header = document.createHeader(HeaderFooterType.DEFAULT)
            val paragraph = header.createParagraph()
            paragraph.alignment = ParagraphAlignment.RIGHT

            val run = paragraph.createRun()
            val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.encabezado_pag)
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)

            val inputStream = ByteArrayInputStream(stream.toByteArray())

            run.addPicture(
                inputStream,
                XWPFDocument.PICTURE_TYPE_PNG,
                "encabezado_pag.png",
                Units.toEMU(112.0),
                Units.toEMU(43.0)
            )

            inputStream.close()
            stream.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // =========================
        // TÍTULO
        // =========================
        val titulo = document.createParagraph()
        titulo.alignment = ParagraphAlignment.CENTER
        titulo.spacingBefore = 0
        titulo.spacingAfter = 100

        val runTitulo = titulo.createRun()
        runTitulo.isBold = true
        runTitulo.fontSize = 16
        runTitulo.color = "273579"
        runTitulo.setText("REPORTE FOTOGRÁFICO")

        // =========================
        // FOOTER
        // =========================
        try {
            val footer = document.createFooter(HeaderFooterType.DEFAULT)

            val linea = footer.createParagraph()
            linea.borderTop = Borders.SINGLE
            linea.spacingAfter = 100

            val paragraph = footer.createParagraph()
            paragraph.alignment = ParagraphAlignment.LEFT

            val run = paragraph.createRun()
            val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.pie_pag)
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)

            val inputStream = ByteArrayInputStream(stream.toByteArray())

            run.addPicture(
                inputStream,
                XWPFDocument.PICTURE_TYPE_PNG,
                "pie_pag.png",
                Units.toEMU(173.0),
                Units.toEMU(35.0)
            )

            inputStream.close()
            stream.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // =========================
        // CONFIGURACIÓN
        // =========================
        val imagenesPorPagina = if (plantilla == "6") 6 else 4
        val columnas = 2
        val filas = if (plantilla == "6") 6 else 4

        val anchoUtil = 9360

        val anchoImagen = if (plantilla == "6") 235.0 else 255.0
        val altoImagen = if (plantilla == "6") 145.0 else 210.0

        var table = crearTablaBase(
            document = document,
            filas = filas,
            columnas = columnas,
            anchoUtil = anchoUtil,
            plantilla = plantilla
        )

        var index = 0

        while (index < fotos.size) {
            val posicionEnPagina = index % imagenesPorPagina
            val filaBase = (posicionEnPagina / 2) * 2
            val columna = posicionEnPagina % 2
            val foto = fotos[index]

            // =========================
            // CELDA DESCRIPCIÓN DINÁMICA
            // =========================
            val cellDesc = table.getRow(filaBase).getCell(columna)
            limpiarCelda(cellDesc)
            configurarCelda(cellDesc)

            val descripcion = if (foto.descripcion.isBlank()) {
                "Sin descripción"
            } else {
                foto.descripcion
            }

            val pText = cellDesc.addParagraph()
            pText.alignment = ParagraphAlignment.LEFT
            pText.spacingBefore = 0
            pText.spacingAfter = 0

            val runText = pText.createRun()
            runText.isBold = true
            runText.fontSize = if (plantilla == "6") 8 else 10
            runText.setText("FIG. ${index + 1}: $descripcion")

            // =========================
            // CELDA IMAGEN CON FECHA DENTRO
            // =========================
            val cellImg = table.getRow(filaBase + 1).getCell(columna)
            limpiarCelda(cellImg)
            configurarCelda(cellImg)

            val pImg = cellImg.addParagraph()
            pImg.alignment = ParagraphAlignment.CENTER
            pImg.spacingBefore = 0
            pImg.spacingAfter = 0

            val runImg = pImg.createRun()

            try {
                val bitmapConFecha = agregarFechaHoraAFoto(
                    bitmap = foto.bitmap,
                    fechaHora = foto.fechaHora,
                    formatoFecha = formatoFecha
                )

                val stream = ByteArrayOutputStream()
                bitmapConFecha.compress(Bitmap.CompressFormat.JPEG, 95, stream)

                val inputStream = ByteArrayInputStream(stream.toByteArray())

                runImg.addPicture(
                    inputStream,
                    XWPFDocument.PICTURE_TYPE_JPEG,
                    "img_${index + 1}.jpg",
                    Units.toEMU(anchoImagen),
                    Units.toEMU(altoImagen)
                )

                inputStream.close()
                stream.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }

            index++

            // =========================
            // NUEVA PÁGINA
            // =========================
            if (index % imagenesPorPagina == 0 && index < fotos.size) {
                document.createParagraph().createRun().addBreak(BreakType.PAGE)

                table = crearTablaBase(
                    document = document,
                    filas = filas,
                    columnas = columnas,
                    anchoUtil = anchoUtil,
                    plantilla = plantilla
                )
            }
        }

        // =========================
        // HOJA FINAL: OBSERVACIONES
        // =========================
        if (fotos.isNotEmpty()) {
            document.createParagraph().createRun().addBreak(BreakType.PAGE)

            val tituloObs = document.createParagraph()
            tituloObs.alignment = ParagraphAlignment.CENTER
            tituloObs.spacingAfter = 300

            val runTituloObs = tituloObs.createRun()
            runTituloObs.isBold = true
            runTituloObs.fontSize = 16
            runTituloObs.color = "273579"
            runTituloObs.setText("OBSERVACIONES")

            for (i in fotos.indices) {
                val parrafoObs = document.createParagraph()
                parrafoObs.alignment = ParagraphAlignment.LEFT
                parrafoObs.spacingAfter = 120

                val runObs = parrafoObs.createRun()
                runObs.fontSize = 11
                runObs.setText("FIG. ${i + 1}: (${formatoFecha.format(Date(fotos[i].fechaHora))}):")
            }
        }

        val outputStream = FileOutputStream(wordFile)
        document.write(outputStream)
        outputStream.close()
        document.close()
    }

    private fun crearTablaBase(
        document: XWPFDocument,
        filas: Int,
        columnas: Int,
        anchoUtil: Int,
        plantilla: String
    ): XWPFTable {
        val table = document.createTable(filas, columnas)
        table.width = anchoUtil

        configurarTabla(table, anchoUtil, columnas)
        aplicarAlturas(table, plantilla)

        return table
    }

    private fun configurarTabla(
        table: XWPFTable,
        anchoUtil: Int,
        columnas: Int
    ) {
        for (row in table.rows) {
            for (cell in row.tableCells) {
                configurarCelda(cell)

                val tcPr = cell.ctTc.tcPr ?: cell.ctTc.addNewTcPr()
                val tcW = tcPr.tcW ?: tcPr.addNewTcW()
                tcW.w = BigInteger.valueOf((anchoUtil / columnas).toLong())
            }
        }
    }

    private fun aplicarAlturas(
        table: XWPFTable,
        plantilla: String
    ) {
        for (i in table.rows.indices) {
            val row = table.getRow(i)

            if (i % 2 == 0) {
                // Descripción dinámica
                row.height = 0
            } else {
                // Imagen
                row.height = if (plantilla == "6") 3300 else 4700
            }
        }
    }

    private fun configurarCelda(cell: XWPFTableCell) {
        cell.verticalAlignment = XWPFTableCell.XWPFVertAlign.CENTER
        cell.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER)
    }

    private fun limpiarCelda(cell: XWPFTableCell) {
        while (cell.paragraphs.size > 0) {
            cell.removeParagraph(0)
        }
    }

    private fun agregarFechaHoraAFoto(
        bitmap: Bitmap,
        fechaHora: Long,
        formatoFecha: SimpleDateFormat
    ): Bitmap {
        val nuevoBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(nuevoBitmap)

        val texto = formatoFecha.format(Date(fechaHora))

        val textSize = (nuevoBitmap.width * 0.055f).coerceAtLeast(38f)

        val paintTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            this.textSize = textSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(6f, 3f, 3f, Color.BLACK)
        }

        val paintFondo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(180, 0, 0, 0)
            style = Paint.Style.FILL
        }

        val padding = textSize * 0.40f
        val textWidth = paintTexto.measureText(texto)
        val textHeight = textSize

        val left = nuevoBitmap.width - textWidth - padding * 2 - 25f
        val top = nuevoBitmap.height - textHeight - padding * 2 - 25f
        val right = nuevoBitmap.width - 25f
        val bottom = nuevoBitmap.height - 25f

        canvas.drawRoundRect(
            RectF(left, top, right, bottom),
            12f,
            12f,
            paintFondo
        )

        canvas.drawText(
            texto,
            left + padding,
            bottom - padding,
            paintTexto
        )

        return nuevoBitmap
    }
}