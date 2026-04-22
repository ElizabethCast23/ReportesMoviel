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
    private lateinit var archivoGenerado: File

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reporte_generado)

        txtArchivoGenerado = findViewById(R.id.txtArchivoGenerado)
        btnCompartir = findViewById(R.id.btnCompartir)
        btnNuevoReporte = findViewById(R.id.btnNuevoReporte)

        // Obtener el archivo generado y su ruta
        archivoGenerado = intent.getSerializableExtra("archivoGenerado") as File
        txtArchivoGenerado.text = "Reporte generado: ${archivoGenerado.name}"

        // Accionar para compartir el archivo
        btnCompartir.setOnClickListener {
            val uri = FileProvider.getUriForFile(
                this,
                "com.example.gestionprojecto.fileprovider", // Asegúrate de que este nombre coincida con el que tienes en tu AndroidManifest
                archivoGenerado
            )
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_STREAM, uri)
                type = "application/pdf" // Cambia esto a "application/msword" si es un archivo Word
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) // Permite a la otra app acceder al archivo
            }
            startActivity(Intent.createChooser(shareIntent, "Compartir archivo"))
        }

        // Crear un nuevo reporte
        btnNuevoReporte.setOnClickListener {
            // Ir a la actividad de creación de nuevo reporte
            val intent = Intent(this, AgregarFotosActivity::class.java)
            startActivity(intent)
            finish() // Cierra esta actividad
        }
    }
}