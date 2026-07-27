package com.example.gestionprojecto

import android.content.Context
import android.graphics.*
import org.apache.poi.util.Units
import org.apache.poi.xwpf.usermodel.*
import java.io.*
import java.math.BigInteger
import java.text.SimpleDateFormat
import java.util.*

object ReporteWordGenerator {

    fun generarWordReport(
        fotos: List<Foto>,
        plantilla: String,
        wordFile: File,
        context: Context,
        onProgress: (Int, Int) -> Unit = { _, _ -> }
    ) {
        val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        
        val totalFotos = fotos.size
        var fotosProcesadas = 0

        val document = try {
            val inputStream = context.assets.open("form_v2.docx")
            val doc = XWPFDocument(inputStream)
            inputStream.close()
            doc
        } catch (e: Exception) {
            e.printStackTrace()
            XWPFDocument()
        }

        val fotosPanel = fotos.filter { it.seccion == "Panel" }
        val fotosObservaciones = fotos.filter { it.seccion == "Observaciones" }

        var numeroFiguraGlobal = 1

        if (fotosPanel.isNotEmpty()) {
            agregarSeccionFotos(
                document = document,
                fotos = fotosPanel,
                plantilla = plantilla,
                formatoFecha = formatoFecha,
                titulo = "REPORTE FOTOGRÁFICO",
                numeroFiguraInicial = numeroFiguraGlobal,
                onImageAdded = {
                    fotosProcesadas++
                    onProgress(fotosProcesadas, totalFotos)
                }
            )

            numeroFiguraGlobal += fotosPanel.size
        }

        if (fotosObservaciones.isNotEmpty()) {
            if (fotosPanel.isNotEmpty()) {
                document.createParagraph().createRun().addBreak(BreakType.PAGE)
            }

            agregarSeccionFotos(
                document = document,
                fotos = fotosObservaciones,
                plantilla = plantilla,
                formatoFecha = formatoFecha,
                titulo = "OBSERVACIONES",
                numeroFiguraInicial = numeroFiguraGlobal,
                onImageAdded = {
                    fotosProcesadas++
                    onProgress(fotosProcesadas, totalFotos)
                }
            )
        }

        val outputStream = FileOutputStream(wordFile)
        document.write(outputStream)
        outputStream.close()
        document.close()
    }

    private fun agregarSeccionFotos(
        document: XWPFDocument,
        fotos: List<Foto>,
        plantilla: String,
        formatoFecha: SimpleDateFormat,
        titulo: String,
        numeroFiguraInicial: Int,
        onImageAdded: () -> Unit = {}
    ) {
        val imagenesPorPagina = if (plantilla == "6") 6 else 4
        val paginas = fotos.chunked(imagenesPorPagina)

        val anchoUtil = 9360
        val columnas = 2

        val anchoImagen = 232.0
        val altoImagen = if (plantilla == "6") 155.0 else 230.0
        val altoFilaImagen = if (plantilla == "6") 3450 else 5000

        paginas.forEachIndexed { paginaIndex, fotosPagina ->

            if (paginaIndex > 0) {
                document.createParagraph().createRun().addBreak(BreakType.PAGE)
            }

            val tituloParrafo = document.createParagraph()
            tituloParrafo.alignment = ParagraphAlignment.CENTER
            tituloParrafo.spacingBefore = 0
            tituloParrafo.spacingAfter = 150

            val runTitulo = tituloParrafo.createRun()
            runTitulo.isBold = true
            runTitulo.fontSize = 16
            runTitulo.color = "273579"
            runTitulo.setText(titulo)

            val gruposEnPagina = Math.ceil(fotosPagina.size / 2.0).toInt()
            val filasNecesarias = gruposEnPagina * 2

            val table = crearTablaBase(
                document = document,
                filas = filasNecesarias,
                columnas = columnas,
                anchoUtil = anchoUtil,
                altoFilaImagen = altoFilaImagen
            )

            fotosPagina.forEachIndexed { indexPagina, foto ->
                val filaBase = (indexPagina / 2) * 2
                val columna = indexPagina % 2
                val numeroFigura =
                    numeroFiguraInicial + (paginaIndex * imagenesPorPagina) + indexPagina

                val descripcion = if (foto.descripcion.isBlank()) {
                    "Sin descripción"
                } else {
                    foto.descripcion
                }

                val cellDesc = table.getRow(filaBase).getCell(columna)
                limpiarCelda(cellDesc)
                configurarCeldaDescripcion(cellDesc)

                val pText = cellDesc.addParagraph()
                pText.alignment = ParagraphAlignment.LEFT
                pText.spacingBefore = 0
                pText.spacingAfter = 0
                pText.setSpacingBetween(1.0)

                val runText = pText.createRun()
                runText.isBold = true
                runText.fontSize = if (plantilla == "6") 8 else 10
                runText.setText("FIG. $numeroFigura: $descripcion")

                val cellImg = table.getRow(filaBase + 1).getCell(columna)
                limpiarCelda(cellImg)
                configurarCeldaImagen(cellImg)

                val pImg = cellImg.addParagraph()
                pImg.alignment = ParagraphAlignment.CENTER
                pImg.spacingBefore = 0
                pImg.spacingAfter = 0
                pImg.setIndentationLeft(0)
                pImg.setIndentationRight(0)
                pImg.setSpacingBetween(1.0)

                val runImg = pImg.createRun()

                try {
                    // Cargamos el bitmap con sampleo para evitar OOM (máximo 800px de lado para soportar reportes masivos)
                    val bitmapOriginal = decodeSampledBitmapFromFile(foto.imagePath, 800, 800)
                    
                    if (bitmapOriginal != null) {
                        val bitmapConFecha = agregarFechaHoraAFoto(
                            bitmap = bitmapOriginal,
                            fechaHora = foto.fechaHora,
                            formatoFecha = formatoFecha
                        )

                        val stream = ByteArrayOutputStream()
                        // Reducimos calidad a 75% para optimizar peso del documento final
                        bitmapConFecha.compress(Bitmap.CompressFormat.JPEG, 75, stream)

                        val inputStream = ByteArrayInputStream(stream.toByteArray())

                        runImg.addPicture(
                            inputStream,
                            XWPFDocument.PICTURE_TYPE_JPEG,
                            "img_$numeroFigura.jpg",
                            Units.toEMU(anchoImagen),
                            Units.toEMU(altoImagen)
                        )

                        inputStream.close()
                        stream.close()
                        
                        // Liberar memoria del bitmap procesado
                        bitmapConFecha.recycle()
                        bitmapOriginal.recycle()
                        
                        onImageAdded()
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun decodeSampledBitmapFromFile(path: String, reqWidth: Int, reqHeight: Int): Bitmap? {
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeFile(path, options)
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)
        options.inJustDecodeBounds = false
        return BitmapFactory.decodeFile(path, options)
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.outHeight to options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight: Int = height / 2
            val halfWidth: Int = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    private fun crearTablaBase(
        document: XWPFDocument,
        filas: Int,
        columnas: Int,
        anchoUtil: Int,
        altoFilaImagen: Int
    ): XWPFTable {
        val table = document.createTable(filas, columnas)

        val tblPr = table.ctTbl.tblPr ?: table.ctTbl.addNewTblPr()
        val tblW = tblPr.tblW ?: tblPr.addNewTblW()
        tblW.w = BigInteger.valueOf(anchoUtil.toLong())
        tblW.type = org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblWidth.DXA

        for (i in table.rows.indices) {
            val row = table.getRow(i)

            row.height = if (i % 2 == 0) {
                1
            } else {
                altoFilaImagen
            }

            for (cell in row.tableCells) {
                val tcPr = cell.ctTc.tcPr ?: cell.ctTc.addNewTcPr()
                val tcW = tcPr.tcW ?: tcPr.addNewTcW()

                tcW.w = BigInteger.valueOf((anchoUtil / columnas).toLong())
                tcW.type = org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblWidth.DXA
            }
        }

        return table
    }

    private fun configurarCeldaDescripcion(cell: XWPFTableCell) {
        cell.verticalAlignment = XWPFTableCell.XWPFVertAlign.CENTER
        cell.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER)

        val tcPr = cell.ctTc.tcPr ?: cell.ctTc.addNewTcPr()
        val tcMar = tcPr.tcMar ?: tcPr.addNewTcMar()

        tcMar.addNewTop().w = BigInteger.valueOf(30)
        tcMar.addNewBottom().w = BigInteger.valueOf(30)
        tcMar.addNewLeft().w = BigInteger.valueOf(60)
        tcMar.addNewRight().w = BigInteger.valueOf(60)
    }

    private fun configurarCeldaImagen(cell: XWPFTableCell) {
        cell.verticalAlignment = XWPFTableCell.XWPFVertAlign.CENTER
        cell.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER)

        val tcPr = cell.ctTc.tcPr ?: cell.ctTc.addNewTcPr()
        val tcMar = tcPr.tcMar ?: tcPr.addNewTcMar()

        tcMar.addNewTop().w = BigInteger.valueOf(0)
        tcMar.addNewBottom().w = BigInteger.valueOf(0)
        tcMar.addNewLeft().w = BigInteger.valueOf(0)
        tcMar.addNewRight().w = BigInteger.valueOf(0)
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