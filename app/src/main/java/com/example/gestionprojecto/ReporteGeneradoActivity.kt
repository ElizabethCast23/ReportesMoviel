package com.example.gestionprojecto

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import java.io.File
import androidx.appcompat.app.AlertDialog

class ReporteGeneradoActivity : AppCompatActivity() {

    private lateinit var txtArchivoGenerado: TextView
    private lateinit var btnCompartirPdf: Button
    private lateinit var btnCompartirWord: Button
    private lateinit var btnNuevoReporte: Button
    private lateinit var btnBorrarFotosOriginales: Button

    private var pdfFile: File? = null
    private var wordFile: File? = null
    private var photoPaths: Array<String>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reporte_generado)

        txtArchivoGenerado = findViewById(R.id.txtArchivoGenerado)
        btnCompartirPdf = findViewById(R.id.btnCompartirPdf)
        btnCompartirWord = findViewById(R.id.btnCompartirWord)
        btnNuevoReporte = findViewById(R.id.btnNuevoReporte)
        btnBorrarFotosOriginales = findViewById(R.id.btnBorrarFotosOriginales)

        pdfFile = intent.getSerializableExtra("pdfFile") as? File
        wordFile = intent.getSerializableExtra("wordFile") as? File
        photoPaths = intent.getStringArrayExtra("photoPaths")

        if (pdfFile == null && wordFile == null) {
            Toast.makeText(this, "No se recibió ningún archivo", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        txtArchivoGenerado.text = buildString {
            append("Reporte generado:\n")
            pdfFile?.let { append("PDF: ${it.name}\n") }
            wordFile?.let { append("Word: ${it.name}") }
        }

        btnCompartirPdf.visibility = if (pdfFile != null) Button.VISIBLE else Button.GONE
        btnCompartirWord.visibility = if (wordFile != null) Button.VISIBLE else Button.GONE

        btnCompartirPdf.setOnClickListener {
            pdfFile?.let {
                compartirArchivo(it)
            }
        }

        btnCompartirWord.setOnClickListener {
            wordFile?.let {
                compartirArchivo(it)
            }
        }

        btnNuevoReporte.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Nuevo reporte")
                .setMessage("Si deseas volver a buscar este archivo, estará disponible en Historial.")
                .setPositiveButton("Continuar") { _, _ ->
                    val intent = Intent(this, AgregarFotosYDescripcionActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        btnBorrarFotosOriginales.setOnClickListener {
            if (photoPaths.isNullOrEmpty()) {
                Toast.makeText(this, "No hay fotos registradas para borrar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("¿Liberar espacio?")
                .setMessage("Se eliminarán las ${photoPaths?.size} fotos originales del dispositivo. El PDF/Word generado NO se verá afectado.\n\nEsta acción no se puede deshacer.")
                .setPositiveButton("Eliminar fotos") { _, _ ->
                    var count = 0
                    photoPaths?.forEach { path ->
                        val file = File(path)
                        if (file.exists() && file.delete()) {
                            count++
                        }
                    }
                    Toast.makeText(this, "Se eliminaron $count fotos originales", Toast.LENGTH_LONG).show()
                    btnBorrarFotosOriginales.isEnabled = false
                    btnBorrarFotosOriginales.alpha = 0.5f
                    btnBorrarFotosOriginales.text = "Fotos eliminadas"
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun compartirArchivo(archivo: File) {
        val uri: Uri = FileProvider.getUriForFile(
            this,
            "com.example.gestionprojecto.fileprovider",
            archivo
        )

        val tipo = when {
            archivo.name.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
            archivo.name.endsWith(".docx", ignoreCase = true) ->
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            else -> "*/*"
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_STREAM, uri)
            type = tipo
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        startActivity(Intent.createChooser(shareIntent, "Compartir ${archivo.name}"))
    }
}