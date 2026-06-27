package com.example.gestionprojecto

import android.app.AlertDialog
import android.graphics.Color
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import coil.load
import java.io.File

class DescripcionAdapter(
    private val photos: MutableList<Foto>,
    private val dragListener: OnStartDragListener,
    private val isEditable: Boolean,
    private val canReorder: Boolean = true,
    private val onSectionChanged: () -> Unit
) : RecyclerView.Adapter<DescripcionAdapter.ViewHolder>() {


    interface OnStartDragListener {
        fun onStartDrag(viewHolder: RecyclerView.ViewHolder)
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.imgFoto)
        val input: EditText = view.findViewById(R.id.inputDescripcion)
        val delete: ImageView = view.findViewById(R.id.btnEliminar)
        val dragHandle: ImageView = view.findViewById(R.id.dragHandle)

        val btnPanel: TextView = view.findViewById(R.id.btnPanel)
        val btnObservaciones: TextView = view.findViewById(R.id.btnObservaciones)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_descripcion_adapter, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = photos.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val foto = photos[position]

        // Cargamos la imagen desde la ruta usando Coil para eficiencia de memoria
        holder.image.load(File(foto.imagePath)) {
            crossfade(true)
            placeholder(android.R.drawable.ic_menu_gallery)
            error(android.R.drawable.ic_menu_report_image)
        }

        holder.input.setText(foto.descripcion)

        holder.input.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val pos = holder.adapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    photos[pos].descripcion = s.toString()
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        if (!isEditable) {
            holder.input.isFocusable = false
            holder.input.isClickable = false
            holder.input.isCursorVisible = false
            holder.input.setBackgroundColor(Color.TRANSPARENT)
        } else {
            holder.input.isFocusableInTouchMode = true
            holder.input.isClickable = true
            holder.input.isCursorVisible = true
        }

        pintarBotonesSeccion(holder, foto.seccion)

        var lastClickTimePanel: Long = 0
        var lastClickTimeObs: Long = 0
        val DOUBLE_CLICK_TIME_DELTA: Long = 500

        holder.btnPanel.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
            val fotoActual = photos[pos]
            if (fotoActual.seccion == "Panel") return@setOnClickListener

            if (isEditable) {
                val currentTime = System.currentTimeMillis()
                if (currentTime - lastClickTimePanel < DOUBLE_CLICK_TIME_DELTA) {
                    AlertDialog.Builder(holder.itemView.context)
                        .setTitle("Confirmar cambio")
                        .setMessage("¿Estás seguro de que deseas mover esta imagen a 'Panel'?")
                        .setPositiveButton("Sí, mover") { _, _ ->
                            fotoActual.seccion = "Panel"
                            pintarBotonesSeccion(holder, "Panel")
                            onSectionChanged()
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()
                } else {
                    Toast.makeText(holder.itemView.context, "Presiona de nuevo para mover a Panel", Toast.LENGTH_SHORT).show()
                }
                lastClickTimePanel = currentTime
            } else {
                // Cambio instantáneo en DescripcionActivity
                fotoActual.seccion = "Panel"
                pintarBotonesSeccion(holder, "Panel")
                onSectionChanged()
            }
        }

        holder.btnObservaciones.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
            val fotoActual = photos[pos]
            if (fotoActual.seccion == "Observaciones") return@setOnClickListener

            if (isEditable) {
                val currentTime = System.currentTimeMillis()
                if (currentTime - lastClickTimeObs < DOUBLE_CLICK_TIME_DELTA) {
                    AlertDialog.Builder(holder.itemView.context)
                        .setTitle("Confirmar cambio")
                        .setMessage("¿Estás seguro de que deseas mover esta imagen a 'Observaciones'?")
                        .setPositiveButton("Sí, mover") { _, _ ->
                            fotoActual.seccion = "Observaciones"
                            pintarBotonesSeccion(holder, "Observaciones")
                            onSectionChanged()
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()
                } else {
                    Toast.makeText(holder.itemView.context, "Presiona de nuevo para mover a Observaciones", Toast.LENGTH_SHORT).show()
                }
                lastClickTimeObs = currentTime
            } else {
                // Cambio instantáneo en DescripcionActivity
                fotoActual.seccion = "Observaciones"
                pintarBotonesSeccion(holder, "Observaciones")
                onSectionChanged()
            }
        }

        holder.dragHandle.visibility = if (canReorder) View.VISIBLE else View.GONE
        holder.dragHandle.setOnTouchListener { _, _ ->
            if (canReorder) dragListener.onStartDrag(holder)
            false
        }

        holder.delete.setOnClickListener {
            AlertDialog.Builder(holder.itemView.context)
                .setTitle("Eliminar imagen")
                .setMessage("¿Seguro que deseas eliminar esta imagen?")
                .setPositiveButton("Sí") { _, _ ->
                    val pos = holder.adapterPosition
                    if (pos != RecyclerView.NO_POSITION) {
                        photos.removeAt(pos)
                        notifyItemRemoved(pos)
                        notifyItemRangeChanged(pos, photos.size)
                        onSectionChanged()
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun pintarBotonesSeccion(holder: ViewHolder, seccion: String) {
        if (seccion == "Panel") {
            holder.btnPanel.text = "Panel"
            holder.btnObservaciones.text = "O"

            holder.btnPanel.layoutParams.width = dp(holder.itemView, 90)
            holder.btnPanel.layoutParams.height = dp(holder.itemView, 30)

            holder.btnObservaciones.layoutParams.width = dp(holder.itemView, 30)
            holder.btnObservaciones.layoutParams.height = dp(holder.itemView, 30)

            holder.btnPanel.background = fondoRedondeado("#273579", 30f)
            holder.btnPanel.setTextColor(Color.WHITE)

            holder.btnObservaciones.background = fondoRedondeado("#E0E0E0", 100f)
            holder.btnObservaciones.setTextColor(Color.DKGRAY)

        } else {
            holder.btnObservaciones.text = "Obser."
            holder.btnPanel.text = "P"

            holder.btnObservaciones.layoutParams.width = dp(holder.itemView, 115)
            holder.btnObservaciones.layoutParams.height = dp(holder.itemView, 30)

            holder.btnPanel.layoutParams.width = dp(holder.itemView, 30)
            holder.btnPanel.layoutParams.height = dp(holder.itemView, 30)

            holder.btnObservaciones.background = fondoRedondeado("#E8461D", 30f)
            holder.btnObservaciones.setTextColor(Color.WHITE)

            holder.btnPanel.background = fondoRedondeado("#E0E0E0", 100f)
            holder.btnPanel.setTextColor(Color.DKGRAY)
        }

        holder.btnPanel.requestLayout()
        holder.btnObservaciones.requestLayout()
    }

    private fun fondoRedondeado(color: String, radio: Float): android.graphics.drawable.GradientDrawable {
        return android.graphics.drawable.GradientDrawable().apply {
            setColor(Color.parseColor(color))
            cornerRadius = radio
        }
    }

    private fun dp(view: View, value: Int): Int {
        return (value * view.resources.displayMetrics.density).toInt()
    }
}