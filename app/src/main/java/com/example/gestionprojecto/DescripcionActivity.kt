package com.example.gestionprojecto
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.ItemTouchHelper
import android.content.Intent
import android.widget.Button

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
        })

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
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}