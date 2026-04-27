package com.example.gestionprojecto

import android.graphics.Bitmap
import org.apache.poi.xwpf.usermodel.*
import org.apache.poi.util.Units
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object ReporteWordGenerator {

    fun generarWordReport(fotos: List<Foto>, plantilla: String, wordFile: File) {
        val document = XWPFDocument()
        val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

        var index = 0

        // Crear una tabla de 4 filas x 2 columnas (2x4)
        var table = document.createTable(4, 2)
        val anchoUtil = 9360  // Ancho de las celdas
        table.width = anchoUtil

        // Ajustar el ancho de las celdas
        for (row in table.rows) {
            for (cell in row.tableCells) {
                val tcPr = cell.ctTc.addNewTcPr()
                val tcW = tcPr.addNewTcW()
                tcW.w = java.math.BigInteger.valueOf((anchoUtil / 2).toLong()) // Dividir el ancho en 2 columnas
            }
        }

        val altoUtil = 15840  // Altura útil para las filas
        val altoFila = altoUtil / 4  // Cuatro filas en total
        for (row in table.rows) {
            row.height = altoFila
        }

        // Llenar la tabla con las fotos y sus descripciones
        while (index < fotos.size) {
            val foto = fotos[index]

            // Fila 1 (cuadrante A: Descripción 1)
            val cell1 = table.getRow(0).getCell(0)
            val pText1 = cell1.addParagraph()
            pText1.alignment = ParagraphAlignment.CENTER
            val runText1 = pText1.createRun()
            runText1.isBold = true
            runText1.fontSize = 10
            runText1.setText("FIG. ${index + 1}: ${foto.descripcion}")
            runText1.addBreak()
            runText1.isBold = false
            runText1.fontSize = 9
            runText1.setText("Fecha: ${formatoFecha.format(Date(foto.fechaHora))}")

            // Fila 1 (cuadrante B: Descripción 2)
            if (index + 1 < fotos.size) {
                val foto2 = fotos[index + 1]

                val cell2 = table.getRow(0).getCell(1)
                val pText2 = cell2.addParagraph()
                pText2.alignment = ParagraphAlignment.CENTER
                val runText2 = pText2.createRun()
                runText2.isBold = true
                runText2.fontSize = 10
                runText2.setText("FIG. ${index + 2}: ${foto2.descripcion}")
                runText2.addBreak()
                runText2.isBold = false
                runText2.fontSize = 9
                runText2.setText("Fecha: ${formatoFecha.format(Date(foto2.fechaHora))}")
            }

            // Fila 2 (cuadrante C: Foto 1)
            val cell3 = table.getRow(1).getCell(0)
            val pImg1 = cell3.addParagraph()
            pImg1.alignment = ParagraphAlignment.CENTER
            val runImg1 = pImg1.createRun()

            try {
                val stream = java.io.ByteArrayOutputStream()
                foto.bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
                val inputStream = java.io.ByteArrayInputStream(stream.toByteArray())
                val ancho = 200.0
                val alto = 160.0
                runImg1.addPicture(inputStream, XWPFDocument.PICTURE_TYPE_JPEG, "img.jpg", Units.toEMU(ancho), Units.toEMU(alto))
                inputStream.close()
                stream.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // Fila 2 (cuadrante D: Foto 2)
            if (index + 1 < fotos.size) {
                val foto2 = fotos[index + 1]

                val cell4 = table.getRow(1).getCell(1)
                val pImg2 = cell4.addParagraph()
                pImg2.alignment = ParagraphAlignment.CENTER
                val runImg2 = pImg2.createRun()

                try {
                    val stream = java.io.ByteArrayOutputStream()
                    foto2.bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
                    val inputStream = java.io.ByteArrayInputStream(stream.toByteArray())
                    val ancho = 200.0
                    val alto = 160.0
                    runImg2.addPicture(inputStream, XWPFDocument.PICTURE_TYPE_JPEG, "img.jpg", Units.toEMU(ancho), Units.toEMU(alto))
                    inputStream.close()
                    stream.close()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            index += 2

            // Fila 3 (cuadrante E: Descripción 3)
            if (index < fotos.size) {
                val foto3 = fotos[index]

                val cell5 = table.getRow(2).getCell(0)
                val pText3 = cell5.addParagraph()
                pText3.alignment = ParagraphAlignment.CENTER
                val runText3 = pText3.createRun()
                runText3.isBold = true
                runText3.fontSize = 10
                runText3.setText("FIG. ${index + 1}: ${foto3.descripcion}")
                runText3.addBreak()
                runText3.isBold = false
                runText3.fontSize = 9
                runText3.setText("Fecha: ${formatoFecha.format(Date(foto3.fechaHora))}")
            }

            // Fila 3 (cuadrante F: Descripción 4)
            if (index + 1 < fotos.size) {
                val foto4 = fotos[index + 1]

                val cell6 = table.getRow(2).getCell(1)
                val pText4 = cell6.addParagraph()
                pText4.alignment = ParagraphAlignment.CENTER
                val runText4 = pText4.createRun()
                runText4.isBold = true
                runText4.fontSize = 10
                runText4.setText("FIG. ${index + 2}: ${foto4.descripcion}")
                runText4.addBreak()
                runText4.isBold = false
                runText4.fontSize = 9
                runText4.setText("Fecha: ${formatoFecha.format(Date(foto4.fechaHora))}")
            }

            // Fila 4 (cuadrante G: Foto 3)
            if (index < fotos.size) {
                val foto3 = fotos[index]

                val cell7 = table.getRow(3).getCell(0)
                val pImg3 = cell7.addParagraph()
                pImg3.alignment = ParagraphAlignment.CENTER
                val runImg3 = pImg3.createRun()

                try {
                    val stream = java.io.ByteArrayOutputStream()
                    foto3.bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
                    val inputStream = java.io.ByteArrayInputStream(stream.toByteArray())
                    val ancho = 200.0
                    val alto = 160.0
                    runImg3.addPicture(inputStream, XWPFDocument.PICTURE_TYPE_JPEG, "img.jpg", Units.toEMU(ancho), Units.toEMU(alto))
                    inputStream.close()
                    stream.close()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // Fila 4 (cuadrante H: Foto 4)
            if (index + 1 < fotos.size) {
                val foto4 = fotos[index + 1]

                val cell8 = table.getRow(3).getCell(1)
                val pImg4 = cell8.addParagraph()
                pImg4.alignment = ParagraphAlignment.CENTER
                val runImg4 = pImg4.createRun()

                try {
                    val stream = java.io.ByteArrayOutputStream()
                    foto4.bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
                    val inputStream = java.io.ByteArrayInputStream(stream.toByteArray())
                    val ancho = 200.0
                    val alto = 160.0
                    runImg4.addPicture(inputStream, XWPFDocument.PICTURE_TYPE_JPEG, "img.jpg", Units.toEMU(ancho), Units.toEMU(alto))
                    inputStream.close()
                    stream.close()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            index += 2

            // Si hemos llenado las 4 celdas (una página de 4 imágenes), creamos un salto de página
            if (index % 4 == 0 && index < fotos.size) {
                document.createParagraph().createRun().addBreak(BreakType.PAGE)
                // Re-creamos la tabla en la nueva página
                table = document.createTable(4, 2)
                // Ajustar el ancho de las celdas en la nueva tabla
                for (row in table.rows) {
                    for (cell in row.tableCells) {
                        val tcPr = cell.ctTc.addNewTcPr()
                        val tcW = tcPr.addNewTcW()
                        tcW.w = java.math.BigInteger.valueOf((anchoUtil / 2).toLong()) // Dividir el ancho en 2 columnas
                    }
                }
                for (row in table.rows) {
                    row.height = altoFila
                }
            }
        }

        // Guardar el documento
        val outputStream = FileOutputStream(wordFile)
        document.write(outputStream)
        outputStream.close()
        document.close()
    }
}