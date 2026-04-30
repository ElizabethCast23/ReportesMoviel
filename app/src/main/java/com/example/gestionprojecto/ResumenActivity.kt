package com.example.gestionprojecto

import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ResumenActivity : AppCompatActivity() {

    private lateinit var txtCantidadFotos: TextView
    private lateinit var txtPlantilla: TextView
    private lateinit var txtFormato: TextView
    private lateinit var txtTotalPaginas: TextView
    private lateinit var btnGenerarReporte: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resumen)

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

            val loadingDialog = AlertDialog.Builder(this)
                .setTitle("Generando reporte")
                .setMessage("Espere un momento...")
                .setView(ProgressBar(this))
                .setCancelable(false)
                .create()

            loadingDialog.show()
            btnGenerarReporte.isEnabled = false

            Thread {
                try {
                    val fotos = DescripcionActivity.photosList

                    if (fotos.isEmpty()) {
                        runOnUiThread {
                            loadingDialog.dismiss()
                            btnGenerarReporte.isEnabled = true
                            Toast.makeText(
                                this,
                                "No hay fotos para generar el reporte",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        return@Thread
                    }

                    val documentsDir = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                    val pdfDir = File(documentsDir, "PDF")
                    val wordDir = File(documentsDir, "WORD")

                    if (!pdfDir.exists()) pdfDir.mkdirs()
                    if (!wordDir.exists()) wordDir.mkdirs()

                    val timestamp = SimpleDateFormat(
                        "yyyyMMdd_HHmmss",
                        Locale.getDefault()
                    ).format(Date())

                    var pdfFile: File? = null
                    var wordFile: File? = null

                    when (formato) {
                        "PDF" -> {
                            pdfFile = File(pdfDir, "Reporte_$timestamp.pdf")
                            ReportePdfGenerator.generarPdf(this, fotos, plantilla, pdfFile)
                        }

                        "WORD" -> {
                            wordFile = File(wordDir, "Reporte_$timestamp.docx")
                            ReporteWordGenerator.generarWordReport(
                                fotos,
                                plantilla,
                                wordFile,
                                this
                            )
                        }

                        "BOTH" -> {
                            pdfFile = File(pdfDir, "Reporte_$timestamp.pdf")
                            wordFile = File(wordDir, "Reporte_$timestamp.docx")

                            ReportePdfGenerator.generarPdf(this, fotos, plantilla, pdfFile)

                            ReporteWordGenerator.generarWordReport(
                                fotos,
                                plantilla,
                                wordFile,
                                this
                            )
                        }

                        else -> {
                            throw Exception("Formato no válido")
                        }
                    }

                    runOnUiThread {
                        loadingDialog.dismiss()
                        btnGenerarReporte.isEnabled = true

                        val mensaje = when (formato) {
                            "PDF" -> "PDF generado: ${pdfFile?.name}"
                            "WORD" -> "Word generado: ${wordFile?.name}"
                            "BOTH" -> "PDF y Word generados correctamente"
                            else -> "Reporte generado"
                        }

                        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()

                        val intent = Intent(this, ReporteGeneradoActivity::class.java)

                        pdfFile?.let {
                            intent.putExtra("pdfFile", it)
                        }

                        wordFile?.let {
                            intent.putExtra("wordFile", it)
                        }

                        startActivity(intent)
                    }

                } catch (e: Exception) {
                    e.printStackTrace()

                    runOnUiThread {
                        loadingDialog.dismiss()
                        btnGenerarReporte.isEnabled = true
                        Toast.makeText(
                            this,
                            "Error: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }.start()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}