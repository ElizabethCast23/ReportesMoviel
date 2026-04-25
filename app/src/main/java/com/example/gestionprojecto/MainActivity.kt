package com.example.gestionprojecto

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnNuevoReporte = findViewById<Button>(R.id.btnNuevoReporte)
        val btnHistorial = findViewById<Button>(R.id.btnHistorial)

        btnNuevoReporte.setOnClickListener {
            try {
                val intent = Intent(this, AgregarFotosYDescripcionActivity::class.java)
                //val intent = Intent(this, AgregarFotosActivity::class.java)
                startActivity(intent)
                Toast.makeText(this, "Abriendo la actividad de agregar fotos", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        btnHistorial.setOnClickListener {
            Toast.makeText(this, "Historial no implementado aún", Toast.LENGTH_SHORT).show()
        }
    }
}