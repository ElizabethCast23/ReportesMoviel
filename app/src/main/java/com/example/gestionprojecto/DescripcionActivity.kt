package com.example.gestionprojecto

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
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
        val btnPlantilla = findViewById<Button>(R.id.btnContinuar)

        recyclerView.layoutManager = LinearLayoutManager(this)

        photosList.reverse()

        val adapter = DescripcionAdapter(
            photosList,
            object : DescripcionAdapter.OnStartDragListener {
                override fun onStartDrag(viewHolder: RecyclerView.ViewHolder) {
                    itemTouchHelper.startDrag(viewHolder)
                }
            },
            isEditable = false
        )

        recyclerView.adapter = adapter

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

        btnPlantilla.setOnClickListener {
            val intent = Intent(this, PlantillaActivity::class.java)
            intent.putExtra("cantidadFotos", photosList.size)
            startActivity(intent)
        }

        mostrarAvisoSiEsNecesario()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menu?.add("ⓘ")?.apply {
            setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.title) {
            "ⓘ" -> {
                val prefs = getSharedPreferences("config", MODE_PRIVATE)
                prefs.edit().putBoolean("no_mostrar_aviso", false).apply()

                mostrarAvisoOrdenacion(forzarDesmarcado = true)
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun mostrarAvisoSiEsNecesario() {
        val prefs = getSharedPreferences("config", MODE_PRIVATE)
        val noMostrar = prefs.getBoolean("no_mostrar_aviso", false)

        if (!noMostrar) {
            mostrarAvisoOrdenacion(forzarDesmarcado = false)
        }
    }

    private fun mostrarAvisoOrdenacion(forzarDesmarcado: Boolean) {
        val prefs = getSharedPreferences("config", MODE_PRIVATE)

        val view = LayoutInflater.from(this).inflate(R.layout.aviso_ordenacion, null)
        val checkBox = view.findViewById<CheckBox>(R.id.checkBoxNoMostrar)

        if (forzarDesmarcado) {
            checkBox.isChecked = false
        }

        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .setCancelable(false)
            .setPositiveButton("Entendido") { dialogInterface, _ ->

                prefs.edit()
                    .putBoolean("no_mostrar_aviso", checkBox.isChecked)
                    .apply()

                dialogInterface.dismiss()
            }
            .create()

        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}