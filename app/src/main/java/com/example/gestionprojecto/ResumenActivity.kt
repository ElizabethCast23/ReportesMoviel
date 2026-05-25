package com.example.gestionprojecto

import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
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
    private lateinit var txtCantidadPanel: TextView
    private lateinit var txtCantidadObservaciones: TextView
    private lateinit var txtPlantilla: TextView
    private lateinit var txtFormato: TextView
    private lateinit var txtTotalPaginas: TextView
    private lateinit var btnGenerarReporte: Button
    private lateinit var edtNombreArchivo: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resumen)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Resumen"

        val prefs = getSharedPreferences("config", MODE_PRIVATE)
        val noMostrarAviso = prefs.getBoolean("no_mostrar_aviso_nombre", false)

        if (!noMostrarAviso) {
            mostrarAvisoNombre(false)
        }

        txtCantidadFotos = findViewById(R.id.txtCantidadFotos)
        txtCantidadPanel = findViewById(R.id.txtCantidadPanel)
        txtCantidadObservaciones = findViewById(R.id.txtCantidadObservaciones)
        txtPlantilla = findViewById(R.id.txtPlantilla)
        txtFormato = findViewById(R.id.txtFormato)
        txtTotalPaginas = findViewById(R.id.txtTotalPaginas)
        btnGenerarReporte = findViewById(R.id.btnGenerarReporte)
        edtNombreArchivo = findViewById(R.id.edtNombreArchivo)

        val plantilla = intent.getStringExtra("plantilla") ?: "4"
        val formato = intent.getStringExtra("formato") ?: "PDF"
        val totalPaginas = intent.getIntExtra("totalPaginas", 0)

        val fotosResumen = DescripcionActivity.photosList
        val cantidadPanel = fotosResumen.count { it.seccion == "Panel" }
        val cantidadObservaciones = fotosResumen.count { it.seccion == "Observaciones" }

        txtCantidadFotos.text = "Total de fotos: ${fotosResumen.size}"
        txtCantidadPanel.text = "Sección Fotográfica: $cantidadPanel"
        txtCantidadObservaciones.text = "Sección Observaciones: $cantidadObservaciones"
        txtPlantilla.text = "Plantilla seleccionada: $plantilla fotos por hoja"
        txtFormato.text = "Formato de salida: $formato"
        txtTotalPaginas.text = "Total de páginas: $totalPaginas"

        btnGenerarReporte.setOnClickListener {
            val nombreArchivo = edtNombreArchivo.text.toString().trim()
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())

            val nombreFinal = if (nombreArchivo.isEmpty()) {
                "Reporte_$timestamp"
            } else {
                nombreArchivo
            }

            AlertDialog.Builder(this)
                .setTitle("Confirmar nombre de archivo")
                .setMessage("El nombre del archivo será: $nombreFinal\n¿Está seguro?")
                .setPositiveButton("Sí") { _, _ ->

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

                            var pdfFile: File? = null
                            var wordFile: File? = null

                            val archivoPDF = File(pdfDir, "$nombreFinal.pdf")
                            val archivoWord = File(wordDir, "$nombreFinal.docx")

                            if (archivoPDF.exists() || archivoWord.exists()) {
                                runOnUiThread {
                                    loadingDialog.dismiss()
                                    btnGenerarReporte.isEnabled = true

                                    AlertDialog.Builder(this)
                                        .setTitle("Archivo existente")
                                        .setMessage("Ya existe un archivo con ese nombre. Por favor, ingrese otro nombre.")
                                        .setPositiveButton("Aceptar", null)
                                        .show()
                                }
                                return@Thread
                            }

                            when (formato) {
                                "PDF" -> {
                                    pdfFile = File(pdfDir, "$nombreFinal.pdf")
                                    ReportePdfGenerator.generarPdf(this, fotos, plantilla, pdfFile) { actual, total ->
                                        runOnUiThread {
                                            loadingDialog.setMessage("Generando PDF: Foto $actual de $total...")
                                        }
                                    }
                                }

                                "WORD" -> {
                                    wordFile = File(wordDir, "$nombreFinal.docx")
                                    ReporteWordGenerator.generarWordReport(
                                        fotos,
                                        plantilla,
                                        wordFile,
                                        this
                                    ) { actual, total ->
                                        runOnUiThread {
                                            loadingDialog.setMessage("Generando Word: Foto $actual de $total...")
                                        }
                                    }
                                }

                                "BOTH" -> {
                                    pdfFile = File(pdfDir, "$nombreFinal.pdf")
                                    wordFile = File(wordDir, "$nombreFinal.docx")

                                    ReportePdfGenerator.generarPdf(this, fotos, plantilla, pdfFile) { actual, total ->
                                        runOnUiThread {
                                            loadingDialog.setMessage("Generando PDF: Foto $actual de $total...")
                                        }
                                    }

                                    ReporteWordGenerator.generarWordReport(
                                        fotos,
                                        plantilla,
                                        wordFile,
                                        this
                                    ) { actual, total ->
                                        runOnUiThread {
                                            loadingDialog.setMessage("Generando Word: Foto $actual de $total...")
                                        }
                                    }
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

                                // Pasar las rutas de las fotos originales
                                val photoPaths = fotos.map { it.imagePath }.toTypedArray()
                                intent.putExtra("photoPaths", photoPaths)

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
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun mostrarAvisoNombre(forzarDesmarcado: Boolean) {
        val prefs = getSharedPreferences("config", MODE_PRIVATE)

        val view = LayoutInflater.from(this).inflate(R.layout.aviso_nombre, null)
        val checkBox = view.findViewById<CheckBox>(R.id.ckNoMostrarDeNuevo)

        if (forzarDesmarcado) {
            checkBox.isChecked = false
        }

        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .setCancelable(false)
            .setPositiveButton("Entendido") { dialogInterface, _ ->

                prefs.edit()
                    .putBoolean("no_mostrar_aviso_nombre", checkBox.isChecked)
                    .apply()

                dialogInterface.dismiss()
            }
            .create()

        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menu?.add("ⓘ")?.apply {
            setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.title) {
            "ⓘ" -> {
                val prefs = getSharedPreferences("config", MODE_PRIVATE)

                prefs.edit()
                    .putBoolean("no_mostrar_aviso_nombre", false)
                    .apply()

                mostrarAvisoNombre(forzarDesmarcado = true)
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}