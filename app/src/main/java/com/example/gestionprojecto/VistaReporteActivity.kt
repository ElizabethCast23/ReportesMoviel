package com.example.gestionprojecto

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class VistaReporteActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vista_reporte)

        // Aquí puedes cargar el reporte desde el nombre recibido
        val reporteNombre = intent.getStringExtra("reporte_nombre")
        // Cargar el reporte en la vista
    }
}