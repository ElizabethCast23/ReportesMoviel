package com.example.gestionprojecto

import android.os.Bundle
import android.os.Environment
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File

class HistorialActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ReporteAdapter

    private val listaReportes = mutableListOf<File>()
    private val listaFiltrada = mutableListOf<File>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial)

        // 🔥 👉 BARRA SUPERIOR
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Historial de Reportes"

        recyclerView = findViewById(R.id.recyclerHistorial)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val btnTodos = findViewById<Button>(R.id.btnTodos)
        val btnPDF = findViewById<Button>(R.id.btnPDF)
        val btnWord = findViewById<Button>(R.id.btnWord)

        cargarReportes()

        listaFiltrada.addAll(listaReportes)

        adapter = ReporteAdapter(this, listaFiltrada) {
            cargarReportes()
            aplicarFiltro("TODOS")
        }

        recyclerView.adapter = adapter

        // 🔹 FILTROS
        btnTodos.setOnClickListener { aplicarFiltro("TODOS") }
        btnPDF.setOnClickListener { aplicarFiltro("PDF") }
        btnWord.setOnClickListener { aplicarFiltro("WORD") }
    }

    private fun cargarReportes() {
        listaReportes.clear()

        val documentsDir = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)

        val pdfDir = File(documentsDir, "PDF")
        val wordDir = File(documentsDir, "WORD")

        if (pdfDir.exists()) {
            pdfDir.listFiles()?.forEach {
                if (it.name.endsWith(".pdf")) {
                    listaReportes.add(it)
                }
            }
        }

        if (wordDir.exists()) {
            wordDir.listFiles()?.forEach {
                if (it.name.endsWith(".docx")) {
                    listaReportes.add(it)
                }
            }
        }

        listaReportes.sortByDescending { it.lastModified() }
    }

    private fun aplicarFiltro(tipo: String) {
        listaFiltrada.clear()

        when (tipo) {
            "PDF" -> listaFiltrada.addAll(listaReportes.filter { it.name.endsWith(".pdf") })
            "WORD" -> listaFiltrada.addAll(listaReportes.filter { it.name.endsWith(".docx") })
            else -> listaFiltrada.addAll(listaReportes)
        }

        adapter.notifyDataSetChanged()
    }

    // 🔙 👉 BOTÓN ATRÁS DE LA BARRA
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}