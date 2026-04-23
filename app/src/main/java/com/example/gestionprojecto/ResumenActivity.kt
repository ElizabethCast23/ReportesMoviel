package com.example.gestionprojecto

import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.apache.poi.xwpf.usermodel.XWPFDocument
import org.apache.poi.xwpf.usermodel.XWPFRun
import org.apache.poi.util.Units
import android.graphics.Bitmap
import org.apache.poi.xwpf.usermodel.XWPFTable
import org.apache.poi.xwpf.usermodel.ParagraphAlignment
import org.apache.poi.xwpf.usermodel.BreakType
import org.apache.poi.xwpf.usermodel.*


import org.apache.poi.xwpf.usermodel.*


class ResumenActivity : AppCompatActivity() {

    private lateinit var txtCantidadFotos: TextView
    private lateinit var txtPlantilla: TextView
    private lateinit var txtFormato: TextView
    private lateinit var txtTotalPaginas: TextView
    private lateinit var btnGenerarReporte: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resumen)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Resumen"

        txtCantidadFotos = findViewById(R.id.txtCantidadFotos)
        txtPlantilla = findViewById(R.id.txtPlantilla)
        txtFormato = findViewById(R.id.txtFormato)
        txtTotalPaginas = findViewById(R.id.txtTotalPaginas)
        btnGenerarReporte = findViewById(R.id.btnGenerarReporte)

        val cantidadFotos = intent.getIntExtra("cantidadFotos", 0)
        val plantilla = intent.getStringExtra("plantilla") ?: "4"
        val formato = intent.getStringExtra("formato") ?: "PDF"
        val totalPaginas = intent.getIntExtra("totalPaginas", 0)

        txtCantidadFotos.text = "Cantidad de fotos: $cantidadFotos"
        txtPlantilla.text = "Plantilla: $plantilla fotos por hoja"
        txtFormato.text = "Formato: $formato"
        txtTotalPaginas.text = "Total de páginas: $totalPaginas"

        btnGenerarReporte.setOnClickListener {
            try {
                val fotos = DescripcionActivity.photosList

                if (fotos.isEmpty()) {
                    Toast.makeText(this, "No hay fotos para generar el reporte", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val documentsDir = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                if (documentsDir == null) {
                    Toast.makeText(this, "No se encontró la carpeta de documentos", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }

                if (!documentsDir.exists()) {
                    documentsDir.mkdirs()
                }

                // 📁 Crear carpetas
                val pdfDir = File(documentsDir, "PDF")
                val wordDir = File(documentsDir, "WORD")

                if (!pdfDir.exists()) pdfDir.mkdirs()
                if (!wordDir.exists()) wordDir.mkdirs()

                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                    .format(Date())

                var pdfFile: File? = null
                var wordFile: File? = null

                when (formato) {


                    "PDF" -> {
                        pdfFile = File(pdfDir, "Reporte_$timestamp.pdf")

                        ReportePdfGenerator.generarPdf(
                            context = this,
                            fotos = fotos,
                            plantilla = plantilla,
                            outputFile = pdfFile
                        )
                    }

                    "WORD" -> {
                        wordFile = File(wordDir, "Reporte_$timestamp.docx")
                        generarWordReport(fotos, plantilla, wordFile)
                    }

                    "BOTH" -> {
                        pdfFile = File(pdfDir, "Reporte_$timestamp.pdf")
                        wordFile = File(wordDir, "Reporte_$timestamp.docx")

                        ReportePdfGenerator.generarPdf(
                            context = this,
                            fotos = fotos,
                            plantilla = plantilla,
                            outputFile = pdfFile
                        )

                        generarWordReport(fotos, plantilla, wordFile)
                    }

                    else -> {
                        throw Exception("Formato no válido")
                    }
                }

                val mensaje = when (formato) {
                    "PDF" -> "PDF generado: ${pdfFile?.name}"
                    "WORD" -> "Word generado: ${wordFile?.name}"
                    "BOTH" -> "PDF y Word generados correctamente"
                    else -> "Reporte generado"
                }

                Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()

                val intent = Intent(this, ReporteGeneradoActivity::class.java)

                // 👇 Enviamos ambos archivos si existen
                pdfFile?.let { intent.putExtra("pdfFile", it) }
                wordFile?.let { intent.putExtra("wordFile", it) }

                startActivity(intent)

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(
                    this,
                    "Error: ${e.javaClass.simpleName} - ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }



    private fun generarWordReport(fotos: List<Foto>, plantilla: String, wordFile: File) {

        val document = XWPFDocument()

        val fotosPorPagina = when (plantilla) {
            "4" -> 4
            "6" -> 6
            else -> 4
        }

        val columnas = 2
        val filasPorPagina = fotosPorPagina / columnas

        val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

        var index = 0

        while (index < fotos.size) {

            val table = document.createTable(filasPorPagina, columnas)

// 📏 ANCHO NORMAL (con márgenes)
            val anchoUtil = 9360
            table.width = anchoUtil

// 📐 AJUSTAR COLUMNAS
            for (row in table.rows) {
                for (cell in row.tableCells) {
                    val tcPr = cell.ctTc.addNewTcPr()
                    val tcW = tcPr.addNewTcW()
                    tcW.w = java.math.BigInteger.valueOf((anchoUtil / columnas).toLong())
                }
            }

            // 📏 ALTURA TOTAL DE HOJA (aprox sin márgenes)
            val altoUtil = 15840  // altura útil Word

            // 📐 ALTURA POR FILA
            val altoFila = altoUtil / filasPorPagina

            for (row in table.rows) {
                row.height = altoFila
            }

            for (i in 0 until filasPorPagina) {
                val row = table.getRow(i)

                for (j in 0 until columnas) {

                    if (index >= fotos.size) break

                    val foto = fotos[index]
                    val cell = row.getCell(j)

                    // Limpiar celda
                    cell.removeParagraph(0)

                    // =========================
                    // 🔹 PÁRRAFO 1: TEXTO
                    // =========================
                    val pText = cell.addParagraph()
                    pText.alignment = ParagraphAlignment.LEFT

                    val runText = pText.createRun()
                    runText.isBold = true
                    runText.fontSize = 10
                    runText.setText("FIG. ${index + 1}: ${foto.descripcion}")
                    runText.addBreak()

                    runText.isBold = false
                    runText.fontSize = 9
                    runText.setText("Fecha: ${formatoFecha.format(Date(foto.fechaHora))}")

                    // =========================
                    // 🔹 PÁRRAFO 2: IMAGEN
                    // =========================
                    val pImg = cell.addParagraph()
                    pImg.alignment = ParagraphAlignment.CENTER

                    val runImg = pImg.createRun()

                    try {
                        val stream = java.io.ByteArrayOutputStream()
                        foto.bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)

                        val inputStream = java.io.ByteArrayInputStream(stream.toByteArray())

                        val ancho = if (plantilla == "6") 160.0 else 200.0
                        val alto = if (plantilla == "6") 120.0 else 160.0

                        runImg.addPicture(
                            inputStream,
                            XWPFDocument.PICTURE_TYPE_JPEG,
                            "img.jpg",
                            Units.toEMU(ancho),
                            Units.toEMU(alto)
                        )

                        inputStream.close()
                        stream.close()

                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    index++
                }
            }

            // 🔲 Bordes de tabla principal
            table.setInsideHBorder(XWPFTable.XWPFBorderType.SINGLE, 2, 0, "000000")
            table.setInsideVBorder(XWPFTable.XWPFBorderType.SINGLE, 2, 0, "000000")

            // 📄 Salto de página
            if (index < fotos.size) {
                document.createParagraph().createRun().addBreak(BreakType.PAGE)
            }
        }

        val outputStream = FileOutputStream(wordFile)
        document.write(outputStream)
        outputStream.close()
        document.close()
    }


    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}