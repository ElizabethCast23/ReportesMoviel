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

class ReporteGeneradoActivity : AppCompatActivity() {

    private lateinit var txtArchivoGenerado: TextView
    private lateinit var btnCompartir: Button
    private lateinit var btnNuevoReporte: Button

    private var archivo: File? = null // 👈 ahora puede ser null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reporte_generado)

        txtArchivoGenerado = findViewById(R.id.txtArchivoGenerado)
        btnCompartir = findViewById(R.id.btnCompartir)
        btnNuevoReporte = findViewById(R.id.btnNuevoReporte)

        // 👇 NUEVO: recibir ambos archivos
        val pdfFile = intent.getSerializableExtra("pdfFile") as? File
        val wordFile = intent.getSerializableExtra("wordFile") as? File

        // 👇 Elegimos cuál mostrar
        archivo = pdfFile ?: wordFile

        if (archivo == null) {
            Toast.makeText(this, "No se recibió ningún archivo", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        txtArchivoGenerado.text = "Reporte generado: ${archivo!!.name}"

        // Compartir archivo
        btnCompartir.setOnClickListener {

            val uri: Uri = FileProvider.getUriForFile(
                this,
                "com.example.gestionprojecto.fileprovider",
                archivo!!
            )

            val tipo = when {
                archivo!!.name.endsWith(".pdf") -> "application/pdf"
                archivo!!.name.endsWith(".docx") -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                else -> "*/*"
            }

            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_STREAM, uri)
                type = tipo
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(Intent.createChooser(shareIntent, "Compartir archivo"))
        }

        // Nuevo reporte
        btnNuevoReporte.setOnClickListener {
            val intent = Intent(this, AgregarFotosYDescripcionActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}