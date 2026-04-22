package com.example.gestionprojecto

import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
//import org.apache.poi.xwpf.usermodel.XWPFDocument
//import org.apache.poi.xwpf.usermodel.XWPFParagraph
//import org.apache.poi.xwpf.usermodel.XWPFRun
//import java.io.FileOutputStream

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

                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                    .format(Date())

                val nombreArchivoPDF = "Reporte_Fotografico_$timestamp.pdf"
                val pdfFile = File(documentsDir, nombreArchivoPDF)

                // Generación de PDF
                ReportePdfGenerator.generarPdf(
                    context = this,
                    fotos = fotos,
                    plantilla = plantilla,
                    outputFile = pdfFile
                )

                // Generación de Word comentado
                /*
                if (formato == "WORD" || formato == "BOTH") {
                    val wordFile = File(documentsDir, "Reporte_Fotografico_$timestamp.docx")
                    generarWordReport(fotos, plantilla, wordFile)
                }
                */

                // Mostrar mensaje de éxito
                val mensaje = when (formato) {
                    "PDF" -> "PDF generado: ${pdfFile.name}"
                    "WORD" -> "Word generado: ${pdfFile.name}"
                    "BOTH" -> "PDF y Word generados."
                    else -> "Reporte generado: ${pdfFile.name}"
                }

                Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()

                // Redirigir a la pantalla de reporte generado
                val intent = Intent(this, ReporteGeneradoActivity::class.java)
                intent.putExtra("archivoGenerado", pdfFile) // Pasa el archivo generado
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

    // Función para generar archivo Word (comentada)
    /*
    private fun generarWordReport(fotos: List<Foto>, plantilla: String, wordFile: File) {
        val document = XWPFDocument()
        val paragraph = document.createParagraph()
        val run: XWPFRun = paragraph.createRun()
        run.setText("Reporte Fotográfico - Plantilla: $plantilla")

        // Aquí puedes agregar las fotos al archivo Word
        fotos.forEach { foto ->
            paragraph.createRun().setText("Foto: ${foto.descripcion}")  // Agregar descripción o detalles de cada foto
        }

        // Guardar archivo Word
        val outputStream = FileOutputStream(wordFile)
        document.write(outputStream)
        outputStream.close()
    }
    */

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}