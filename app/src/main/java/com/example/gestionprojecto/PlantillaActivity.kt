package com.example.gestionprojecto

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PlantillaActivity : AppCompatActivity() {

    private lateinit var option4: LinearLayout
    private lateinit var option6: LinearLayout
    private lateinit var btnContinuar: Button

    private var selectedOption: String? = null
    private var cantidadFotos: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_plantilla)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Seleccionar Plantilla"

        option4 = findViewById(R.id.option4)
        option6 = findViewById(R.id.option6)
        btnContinuar = findViewById(R.id.btnContinuar)

        cantidadFotos = intent.getIntExtra("cantidadFotos", 0)

        btnContinuar.isEnabled = false

        option4.setOnClickListener {
            selectOption("4", option4)
        }

        option6.setOnClickListener {
            selectOption("6", option6)
        }

        btnContinuar.setOnClickListener {

            if (selectedOption == null) {
                Toast.makeText(this, "Selecciona una plantilla", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, FormatoSalidaActivity::class.java)
            intent.putExtra("plantilla", selectedOption)
            intent.putExtra("cantidadFotos", cantidadFotos)
            startActivity(intent)
        }
    }

    private fun resetView(view: LinearLayout) {
        view.setBackgroundColor(Color.parseColor("#E0E0E0"))

        val textView = view.getChildAt(0) as android.widget.TextView
        textView.setTextColor(Color.BLACK)
        textView.setTypeface(null, android.graphics.Typeface.NORMAL)

        view.scaleX = 1f
        view.scaleY = 1f
    }

    private fun selectOption(type: String, selectedView: LinearLayout) {
        selectedOption = type

        resetView(option4)
        resetView(option6)

        val textView = selectedView.getChildAt(0) as android.widget.TextView

        selectedView.setBackgroundColor(Color.parseColor("#273579"))
        textView.setTextColor(Color.WHITE)
        textView.setTypeface(null, android.graphics.Typeface.BOLD)

        selectedView.scaleX = 1.03f
        selectedView.scaleY = 1.03f

        btnContinuar.isEnabled = true
        btnContinuar.setBackgroundColor(Color.parseColor("#273579"))
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}