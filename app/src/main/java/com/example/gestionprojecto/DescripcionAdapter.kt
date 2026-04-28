package com.example.gestionprojecto

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import android.app.AlertDialog
import android.text.TextWatcher
import android.text.Editable

class DescripcionAdapter(
    private val photos: MutableList<Foto>,
    private val dragListener: OnStartDragListener, // NUEVO
    private val isEditable: Boolean // NUEVO: Parámetro para controlar la edición
) : RecyclerView.Adapter<DescripcionAdapter.ViewHolder>() {

    // INTERFAZ PARA DRAG
    interface OnStartDragListener {
        fun onStartDrag(viewHolder: RecyclerView.ViewHolder)
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.imgFoto)
        val input: EditText = view.findViewById(R.id.inputDescripcion) // Usamos EditText para descripciones
        val delete: ImageView = view.findViewById(R.id.btnEliminar)
        val dragHandle: ImageView = view.findViewById(R.id.dragHandle) // puntitos
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_descripcion_adapter, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = photos.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val foto = photos[position]

        // ✅ Imagen
        holder.image.setImageBitmap(foto.bitmap)

        // ✅ Descripción
        holder.input.setText(foto.descripcion)

        // Si no es editable, deshabilitamos la edición
        if (!isEditable) {
            holder.input.isFocusable = false
            holder.input.isClickable = false
            holder.input.isCursorVisible = false
            holder.input.setBackgroundColor(holder.itemView.context.getColor(android.R.color.transparent))  // Sin borde
        } else {
            // Si es editable, permitimos edición y mostramos el TextWatcher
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
        }

        // 🔥 DRAG SOLO DESDE LOS PUNTITOS
        holder.dragHandle.setOnTouchListener { _, _ ->
            dragListener.onStartDrag(holder)
            false
        }

        // ✅ ELIMINAR CON CONFIRMACIÓN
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
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }
}