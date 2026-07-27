package com.example.gestionprojecto

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        checkFirstRun()

        val btnNuevoReporte = findViewById<Button>(R.id.btnNuevoReporte)
        val btnHistorial = findViewById<Button>(R.id.btnHistorial)

        btnNuevoReporte.setOnClickListener {
            try {
                val intent = Intent(this, AgregarFotosYDescripcionActivity::class.java)
                startActivity(intent)
                Toast.makeText(this, "Abriendo la actividad de agregar fotos", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // Implementación del botón Historial
        btnHistorial.setOnClickListener {
            try {
                val intent = Intent(this, HistorialActivity::class.java)
                startActivity(intent)  // Abre la actividad Historial
                Toast.makeText(this, "Abriendo la actividad de historial", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun checkFirstRun() {
        val sharedPreferences = getSharedPreferences("AppConfig", MODE_PRIVATE)
        val isFirstRun = sharedPreferences.getBoolean("isFirstRun", true)

        if (isFirstRun) {
            AlertDialog.Builder(this)
                .setTitle("Aviso de Privacidad y Uso")
                .setMessage("Para el correcto funcionamiento de esta aplicación, se requiere el uso de la cámara y el acceso a sus archivos para gestionar las fotos y generar los reportes en formato PDF y Word.\n\n¿Desea continuar?")
                .setPositiveButton("Aceptar") { _, _ ->
                    sharedPreferences.edit().putBoolean("isFirstRun", false).apply()
                }
                .setNegativeButton("Salir") { _, _ ->
                    finish()
                }
                .setCancelable(false)
                .show()
        }
    }
}