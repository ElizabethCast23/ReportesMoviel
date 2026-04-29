package com.example.gestionprojecto

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.apache.poi.xwpf.usermodel.*
import org.apache.poi.util.Units
import java.io.*
import java.text.SimpleDateFormat
import java.util.*
import org.apache.poi.wp.usermodel.HeaderFooterType
import java.math.BigInteger

object ReporteWordGenerator {

    fun generarWordReport(fotos: List<Foto>, plantilla: String, wordFile: File, context: Context) {
        val document = XWPFDocument()
        val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

        // =========================
        // HEADER (imagen derecha)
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
        // TÍTULO DEL DOCUMENTO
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
        // FOOTER (línea + imagen izquierda)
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
        // CONFIGURACIÓN DE PLANTILLA
        // =========================
        val imagenesPorPagina = if (plantilla == "6") 6 else 4
        val columnas = 2
        val filas = if (plantilla == "6") 6 else 4

        var table = document.createTable(filas, columnas)

        val anchoUtil = 9360
        table.width = anchoUtil

        configurarTabla(table, anchoUtil, columnas)

        val altoFilaTexto = if (plantilla == "6") 650 else 900
        val altoFilaImagen = if (plantilla == "6") 2600 else 4300

        aplicarAlturas(table, altoFilaTexto, altoFilaImagen)

        val anchoImagen = if (plantilla == "6") 220.0 else 235.0
        val altoImagen = if (plantilla == "6") 120.0 else 175.0

        // =========================
        // LLENADO DE TABLA
        // =========================
        var index = 0

        while (index < fotos.size) {

            val posicionEnPagina = index % imagenesPorPagina
            val filaBase = (posicionEnPagina / 2) * 2
            val columna = posicionEnPagina % 2
            val foto = fotos[index]

            // =========================
            // CELDA DE DESCRIPCIÓN
            // =========================
            val cellDesc = table.getRow(filaBase).getCell(columna)
            limpiarCelda(cellDesc)

            cellDesc.verticalAlignment = XWPFTableCell.XWPFVertAlign.CENTER

            val pText = cellDesc.addParagraph()
            pText.alignment = ParagraphAlignment.LEFT
            pText.spacingBefore = 0
            pText.spacingAfter = 0

            val runText = pText.createRun()
            runText.isBold = true
            runText.fontSize = 10
            runText.setText("FIG. ${index + 1}: ${foto.descripcion}")
            runText.addBreak()

            runText.isBold = false
            runText.fontSize = 9
            runText.setText("Fecha: ${formatoFecha.format(Date(foto.fechaHora))}")

            // =========================
            // CELDA DE IMAGEN
            // =========================
            val cellImg = table.getRow(filaBase + 1).getCell(columna)
            limpiarCelda(cellImg)

            cellImg.verticalAlignment = XWPFTableCell.XWPFVertAlign.CENTER

            val pImg = cellImg.addParagraph()
            pImg.alignment = ParagraphAlignment.CENTER
            pImg.spacingBefore = 0
            pImg.spacingAfter = 0

            val runImg = pImg.createRun()

            try {
                val stream = ByteArrayOutputStream()
                foto.bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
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
            // NUEVA PÁGINA DE FOTOS
            // =========================
            if (index % imagenesPorPagina == 0 && index < fotos.size) {
                document.createParagraph().createRun().addBreak(BreakType.PAGE)

                table = document.createTable(filas, columnas)
                table.width = anchoUtil

                configurarTabla(table, anchoUtil, columnas)
                aplicarAlturas(table, altoFilaTexto, altoFilaImagen)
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

        // =========================
        // GUARDAR DOCUMENTO
        // =========================
        val outputStream = FileOutputStream(wordFile)
        document.write(outputStream)
        outputStream.close()
        document.close()
    }

    private fun configurarTabla(table: XWPFTable, anchoUtil: Int, columnas: Int) {
        for (row in table.rows) {
            for (cell in row.tableCells) {
                val tcPr = cell.ctTc.addNewTcPr()
                val tcW = tcPr.addNewTcW()
                tcW.w = BigInteger.valueOf((anchoUtil / columnas).toLong())
            }
        }
    }

    private fun aplicarAlturas(table: XWPFTable, altoTexto: Int, altoImagen: Int) {
        for (i in table.rows.indices) {
            table.getRow(i).height = if (i % 2 == 0) {
                altoTexto
            } else {
                altoImagen
            }
        }
    }

    private fun limpiarCelda(cell: XWPFTableCell) {
        while (cell.paragraphs.size > 0) {
            cell.removeParagraph(0)
        }
    }
}