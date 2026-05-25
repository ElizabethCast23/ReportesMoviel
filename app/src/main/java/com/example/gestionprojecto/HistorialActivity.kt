package com.example.gestionprojecto

import android.os.Bundle
import android.os.Environment
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import java.util.*

class HistorialActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ReporteAdapter
    private lateinit var edtBuscar: EditText
    private lateinit var spinnerTipo: Spinner
    private lateinit var spinnerOrden: Spinner
    private lateinit var btnLimpiarFiltros: Button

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

        edtBuscar = findViewById(R.id.edtBuscar)
        spinnerTipo = findViewById(R.id.spinnerTipo)
        spinnerOrden = findViewById(R.id.spinnerOrden)
        btnLimpiarFiltros = findViewById(R.id.btnLimpiarFiltros)

        setupSpinners()

        cargarReportes()

        listaFiltrada.addAll(listaReportes)

        adapter = ReporteAdapter(this, listaFiltrada) {
            cargarReportes()
            aplicarFiltrosYOrden()
        }

        recyclerView.adapter = adapter

        // 🔹 LISTENERS
        edtBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                aplicarFiltrosYOrden()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        val spinnerListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                aplicarFiltrosYOrden()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerTipo.onItemSelectedListener = spinnerListener
        spinnerOrden.onItemSelectedListener = spinnerListener

        btnLimpiarFiltros.setOnClickListener {
            edtBuscar.setText("")
            spinnerTipo.setSelection(0)
            spinnerOrden.setSelection(0)
            aplicarFiltrosYOrden()
        }
    }

    private fun setupSpinners() {
        val tipos = arrayOf("Todos", "PDF", "Word")
        val ordenes = arrayOf("Más Recientes", "Más Antiguos", "Más Pesados", "Menos Pesados")

        val adapterTipo = ArrayAdapter(this, R.layout.spinner_item_black, tipos)
        adapterTipo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTipo.adapter = adapterTipo

        val adapterOrden = ArrayAdapter(this, R.layout.spinner_item_black, ordenes)
        adapterOrden.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerOrden.adapter = adapterOrden
    }

    private fun cargarReportes() {
        listaReportes.clear()

        val documentsDir = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)

        val pdfDir = File(documentsDir, "PDF")
        val wordDir = File(documentsDir, "WORD")

        // Función interna para agregar archivos válidos
        fun agregarArchivosDesdeCarpeta(dir: File, extension: String) {
            if (dir.exists() && dir.isDirectory) {
                dir.listFiles()?.forEach { file ->
                    // Verificación doble: que termine en la extensión Y que el archivo realmente exista y no esté vacío
                    if (file.exists() && file.isFile && file.name.endsWith(extension, ignoreCase = true)) {
                        listaReportes.add(file)
                    }
                }
            }
        }

        agregarArchivosDesdeCarpeta(pdfDir, ".pdf")
        agregarArchivosDesdeCarpeta(wordDir, ".docx")

        // Ordenar por fecha (más reciente primero)
        listaReportes.sortByDescending { it.lastModified() }
    }

    private fun aplicarFiltrosYOrden() {
        val query = edtBuscar.text.toString().lowercase(Locale.getDefault())
        val tipoSeleccionado = spinnerTipo.selectedItem?.toString() ?: "Todos"
        val ordenSeleccionado = spinnerOrden.selectedItem?.toString() ?: "Más Recientes"

        listaFiltrada.clear()

        // 1. Filtrar por Tipo y Nombre
        val temporal = listaReportes.filter { file ->
            val matchesNombre = file.name.lowercase(Locale.getDefault()).contains(query)
            val matchesTipo = when (tipoSeleccionado) {
                "PDF" -> file.name.endsWith(".pdf", ignoreCase = true)
                "Word" -> file.name.endsWith(".docx", ignoreCase = true)
                else -> true
            }
            matchesNombre && matchesTipo
        }

        listaFiltrada.addAll(temporal)

        // 2. Ordenar
        when (ordenSeleccionado) {
            "Más Recientes" -> listaFiltrada.sortByDescending { it.lastModified() }
            "Más Antiguos" -> listaFiltrada.sortBy { it.lastModified() }
            "Más Pesados" -> listaFiltrada.sortByDescending { it.length() }
            "Menos Pesados" -> listaFiltrada.sortBy { it.length() }
        }

        adapter.notifyDataSetChanged()
    }

    // 🔙 👉 BOTÓN ATRÁS DE LA BARRA
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}