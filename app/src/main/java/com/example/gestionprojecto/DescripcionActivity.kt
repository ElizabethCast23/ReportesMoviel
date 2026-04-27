package com.example.gestionprojecto

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.CheckBox
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DescripcionActivity : AppCompatActivity() {

    companion object {
        var photosList: MutableList<Foto> = mutableListOf()
    }

    private lateinit var itemTouchHelper: ItemTouchHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_descripcion)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Descripción"

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerDescripcion)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 🔥 Adapter con dragListener
        val adapter = DescripcionAdapter(photosList, object : DescripcionAdapter.OnStartDragListener {
            override fun onStartDrag(viewHolder: RecyclerView.ViewHolder) {
                itemTouchHelper.startDrag(viewHolder)
            }
        }, isEditable = false)

        recyclerView.adapter = adapter

        // 🔥 ItemTouchHelper para mover
        val callback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            0
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {

                val from = viewHolder.adapterPosition
                val to = target.adapterPosition

                val temp = photosList[from]
                photosList[from] = photosList[to]
                photosList[to] = temp

                recyclerView.adapter?.notifyItemMoved(from, to)

                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                // No usamos swipe
            }
        }

        itemTouchHelper = ItemTouchHelper(callback)
        itemTouchHelper.attachToRecyclerView(recyclerView)

        val btnPlantilla = findViewById<Button>(R.id.btnContinuar)

        btnPlantilla.setOnClickListener {
            val intent = Intent(this, PlantillaActivity::class.java)
            intent.putExtra("cantidadFotos", photosList.size)
            startActivity(intent)
        }

        // 🔔 Mostrar aviso si es necesario
        mostrarAvisoSiEsNecesario()
    }

    private fun mostrarAvisoSiEsNecesario() {
        val prefs = getSharedPreferences("config", MODE_PRIVATE)
        val noMostrar = prefs.getBoolean("no_mostrar_aviso", false)

        if (!noMostrar) {
            val view = LayoutInflater.from(this).inflate(R.layout.aviso_ordenacion, null)
            val checkBox = view.findViewById<CheckBox>(R.id.checkBoxNoMostrar)

            val dialog = AlertDialog.Builder(this)
                .setView(view)
                .setCancelable(false)
                .setPositiveButton("Entendido") { dialogInterface, _ ->

                    if (checkBox.isChecked) {
                        prefs.edit().putBoolean("no_mostrar_aviso", true).apply()
                    }

                    dialogInterface.dismiss()
                }
                .create()

            dialog.show()

            // 🔥 Fondo transparente para respetar tu diseño con bordes redondeados
            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}