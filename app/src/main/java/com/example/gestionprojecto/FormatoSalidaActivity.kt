package com.example.gestionprojecto

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.ceil

class FormatoSalidaActivity : AppCompatActivity() {

    private lateinit var optionWord: LinearLayout
    private lateinit var optionPdf: LinearLayout
    private lateinit var optionBoth: LinearLayout

    private lateinit var txtWord: TextView
    private lateinit var txtPdf: TextView
    private lateinit var txtBoth: TextView

    private lateinit var btnContinuar: Button

    private var selectedOption: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_formato_salida)

        optionWord = findViewById(R.id.optionWord)
        optionPdf = findViewById(R.id.optionPdf)
        optionBoth = findViewById(R.id.optionBoth)

        txtWord = findViewById(R.id.txtWord)
        txtPdf = findViewById(R.id.txtPdf)
        txtBoth = findViewById(R.id.txtBoth)

        btnContinuar = findViewById(R.id.btnContinuar)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Seleccionar Formato"

        optionWord.setOnClickListener {
            selectOption("WORD", optionWord, txtWord)
        }

        optionPdf.setOnClickListener {
            selectOption("PDF", optionPdf, txtPdf)
        }

        optionBoth.setOnClickListener {
            selectOption("BOTH", optionBoth, txtBoth)
        }

        btnContinuar.setOnClickListener {
            if (selectedOption == null) {
                Toast.makeText(this, "Selecciona un formato", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val plantilla = intent.getStringExtra("plantilla")
            val cantidadFotos = intent.getIntExtra("cantidadFotos", 0)

            val fotosPorPagina = obtenerFotosPorPagina(plantilla)
            val totalPaginas = ceil(cantidadFotos.toDouble() / fotosPorPagina).toInt()

            val intentResumen = Intent(this, ResumenActivity::class.java)
            intentResumen.putExtra("plantilla", plantilla)
            intentResumen.putExtra("formato", selectedOption)
            intentResumen.putExtra("cantidadFotos", cantidadFotos)
            intentResumen.putExtra("totalPaginas", totalPaginas)

            startActivity(intentResumen)
        }
    }

    private fun obtenerFotosPorPagina(plantilla: String?): Int {
        return when (plantilla) {
            "4" -> 4
            "6" -> 6
            else -> 1
        }
    }

    private fun selectOption(type: String, selectedView: LinearLayout, selectedText: TextView) {
        selectedOption = type

        resetView(optionWord, txtWord)
        resetView(optionPdf, txtPdf)
        resetView(optionBoth, txtBoth)

        selectedView.setBackgroundColor(Color.parseColor("#273579"))
        selectedText.setTextColor(Color.WHITE)
        selectedText.setTypeface(null, Typeface.BOLD)

        selectedView.scaleX = 1.03f
        selectedView.scaleY = 1.03f

        btnContinuar.isEnabled = true
        btnContinuar.setBackgroundColor(Color.parseColor("#273579"))
    }

    private fun resetView(view: LinearLayout, text: TextView) {
        view.setBackgroundColor(Color.parseColor("#E0E0E0"))
        text.setTextColor(Color.BLACK)
        text.setTypeface(null, Typeface.NORMAL)
        view.scaleX = 1f
        view.scaleY = 1f
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}