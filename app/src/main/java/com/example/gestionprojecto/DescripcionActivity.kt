package com.example.gestionprojecto

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DescripcionActivity : AppCompatActivity() {

    companion object {
        var photosList: MutableList<Foto> = mutableListOf()
    }

    private lateinit var recyclerPanel: RecyclerView
    private lateinit var recyclerObservaciones: RecyclerView
    private lateinit var btnContinuar: Button
    private lateinit var txtTituloPanel: TextView
    private lateinit var txtTituloObservaciones: TextView

    private lateinit var headerPanel: LinearLayout
    private lateinit var headerObservaciones: LinearLayout
    private lateinit var txtFlechaPanel: TextView
    private lateinit var txtFlechaObservaciones: TextView

    private var panelExpandido = true
    private var observacionesExpandido = true

    private val fotosPanel = mutableListOf<Foto>()
    private val fotosObservaciones = mutableListOf<Foto>()

    private lateinit var adapterPanel: DescripcionAdapter
    private lateinit var adapterObservaciones: DescripcionAdapter

    private lateinit var itemTouchHelperPanel: ItemTouchHelper
    private lateinit var itemTouchHelperObservaciones: ItemTouchHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_descripcion)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Organización"

        recyclerPanel = findViewById(R.id.recyclerPanel)
        recyclerObservaciones = findViewById(R.id.recyclerObservaciones)
        btnContinuar = findViewById(R.id.btnContinuar)
        txtTituloPanel = findViewById(R.id.txtTituloPanel)
        txtTituloObservaciones = findViewById(R.id.txtTituloObservaciones)

        headerPanel = findViewById(R.id.headerPanel)
        headerObservaciones = findViewById(R.id.headerObservaciones)
        txtFlechaPanel = findViewById(R.id.txtFlechaPanel)
        txtFlechaObservaciones = findViewById(R.id.txtFlechaObservaciones)

        configurarSeccionesPlegables()

        //photosList.reverse()

        separarFotosPorSeccion()
        configurarRecyclerPanel()
        configurarRecyclerObservaciones()
        actualizarTitulos()

        btnContinuar.setOnClickListener {
            photosList.clear()
            photosList.addAll(fotosPanel)
            photosList.addAll(fotosObservaciones)

            val intent = Intent(this, PlantillaActivity::class.java)
            intent.putExtra("cantidadFotos", photosList.size)
            startActivity(intent)
        }

        mostrarAvisoSiEsNecesario()
    }

    private fun configurarSeccionesPlegables() {
        headerPanel.setOnClickListener {
            panelExpandido = !panelExpandido

            recyclerPanel.visibility = if (panelExpandido) {
                View.VISIBLE
            } else {
                View.GONE
            }

            txtFlechaPanel.text = if (panelExpandido) "▼" else ">"
        }

        headerObservaciones.setOnClickListener {
            observacionesExpandido = !observacionesExpandido

            recyclerObservaciones.visibility = if (observacionesExpandido) {
                View.VISIBLE
            } else {
                View.GONE
            }

            txtFlechaObservaciones.text = if (observacionesExpandido) "▼" else ">"
        }
    }

    private fun separarFotosPorSeccion() {
        fotosPanel.clear()
        fotosObservaciones.clear()

        fotosPanel.addAll(photosList.filter { it.seccion == "Panel" })
        fotosObservaciones.addAll(photosList.filter { it.seccion == "Observaciones" })
    }

    private fun configurarRecyclerPanel() {
        recyclerPanel.layoutManager = LinearLayoutManager(this)
        recyclerPanel.isNestedScrollingEnabled = false

        adapterPanel = DescripcionAdapter(
            fotosPanel,
            object : DescripcionAdapter.OnStartDragListener {
                override fun onStartDrag(viewHolder: RecyclerView.ViewHolder) {
                    itemTouchHelperPanel.startDrag(viewHolder)
                }
            },
            isEditable = false,
            onSectionChanged = {
                refrescarSecciones()
            }
        )

        recyclerPanel.adapter = adapterPanel

        val callbackPanel = object : ItemTouchHelper.SimpleCallback(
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

                if (from != RecyclerView.NO_POSITION && to != RecyclerView.NO_POSITION) {
                    val item = fotosPanel.removeAt(from)
                    fotosPanel.add(to, item)
                    adapterPanel.notifyItemMoved(from, to)
                    return true
                }

                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}
        }

        itemTouchHelperPanel = ItemTouchHelper(callbackPanel)
        itemTouchHelperPanel.attachToRecyclerView(recyclerPanel)
    }

    private fun configurarRecyclerObservaciones() {
        recyclerObservaciones.layoutManager = LinearLayoutManager(this)
        recyclerObservaciones.isNestedScrollingEnabled = false

        adapterObservaciones = DescripcionAdapter(
            fotosObservaciones,
            object : DescripcionAdapter.OnStartDragListener {
                override fun onStartDrag(viewHolder: RecyclerView.ViewHolder) {
                    itemTouchHelperObservaciones.startDrag(viewHolder)
                }
            },
            isEditable = false,
            onSectionChanged = {
                refrescarSecciones()
            }
        )

        recyclerObservaciones.adapter = adapterObservaciones

        val callbackObservaciones = object : ItemTouchHelper.SimpleCallback(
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

                if (from != RecyclerView.NO_POSITION && to != RecyclerView.NO_POSITION) {
                    val item = fotosObservaciones.removeAt(from)
                    fotosObservaciones.add(to, item)
                    adapterObservaciones.notifyItemMoved(from, to)
                    return true
                }

                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}
        }

        itemTouchHelperObservaciones = ItemTouchHelper(callbackObservaciones)
        itemTouchHelperObservaciones.attachToRecyclerView(recyclerObservaciones)
    }

    private fun refrescarSecciones() {
        val panelActual = fotosPanel.toMutableList()
        val observacionesActual = fotosObservaciones.toMutableList()

        fotosPanel.clear()
        fotosObservaciones.clear()

        panelActual.forEach { foto ->
            if (foto.seccion == "Panel") {
                fotosPanel.add(foto)
            } else {
                fotosObservaciones.add(foto)
            }
        }

        observacionesActual.forEach { foto ->
            if (foto.seccion == "Observaciones") {
                fotosObservaciones.add(foto)
            } else {
                fotosPanel.add(foto)
            }
        }

        photosList.clear()
        photosList.addAll(fotosPanel)
        photosList.addAll(fotosObservaciones)

        adapterPanel.notifyDataSetChanged()
        adapterObservaciones.notifyDataSetChanged()

        actualizarTitulos()
    }

    private fun actualizarTitulos() {
        txtTituloPanel.text = "Sección Fotográfica (${fotosPanel.size})"
        txtTituloObservaciones.text = "Sección Observaciones (${fotosObservaciones.size})"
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