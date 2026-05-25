package com.example.gestionprojecto

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import coil.load
import java.io.File

// Agregar en ImageAdapter.kt

// Agregar en ImageAdapter.kt

class ImageAdapter(
    private val context: Context,
    private val imagesList: MutableList<Foto>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<ImageAdapter.ImageViewHolder>() {

    interface OnItemClickListener {
        fun onItemClick(position: Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.activity_image_adapter, parent, false)
        return ImageViewHolder(view)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        val foto = imagesList[position]
        
        // Use Coil for memory-efficient image loading
        holder.imageView.load(File(foto.imagePath)) {
            crossfade(true)
            placeholder(android.R.drawable.ic_menu_gallery)
            error(android.R.drawable.ic_menu_report_image)
        }

        // Establecer el tamaño del icono de tacho al tamaño de la imagen
        holder.deleteIcon.layoutParams.width = holder.imageView.layoutParams.width
        holder.deleteIcon.layoutParams.height = holder.imageView.layoutParams.height

        // Inicialmente el icono de tacho está invisible
        holder.deleteIcon.visibility = View.GONE

        // Cuando se haga clic en la imagen
        holder.imageView.setOnClickListener {
            holder.deleteIcon.visibility = View.VISIBLE
            holder.deleteIcon.setColorFilter(Color.BLACK)  // Cambia el color a negro cuando se muestra

            // Hacer la imagen de fondo borrosa
            holder.imageView.alpha = 0.5f  // Baja la opacidad de la imagen para dar el efecto de borrosidad

            // Establecer un temporizador para ocultar el icono de tacho si no se hace clic en la imagen
            Handler().postDelayed({
                if (holder.deleteIcon.visibility == View.VISIBLE) {
                    holder.deleteIcon.visibility = View.GONE
                    holder.imageView.alpha = 1f  // Restaurar la opacidad de la imagen
                }
            }, 2000) // Después de 2 segundos, el icono de tacho desaparece
        }

        // Si el clic es en el tacho de basura, confirmamos si lo quiere borrar
        holder.deleteIcon.setOnClickListener {
            val builder = AlertDialog.Builder(context)
            builder.setMessage("¿Estás seguro de que deseas eliminar esta foto?")
                .setCancelable(false)
                .setPositiveButton("Sí") { dialog, id ->
                    // Si dice sí, borrar la imagen
                    val pos = holder.adapterPosition
                    imagesList.removeAt(pos)
                    notifyItemRemoved(pos)
                    notifyItemRangeChanged(pos, imagesList.size)
                    Toast.makeText(context, "Foto eliminada", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("No") { dialog, id ->
                    // Si dice no, ocultar el icono de tacho
                    holder.deleteIcon.visibility = View.GONE
                    holder.imageView.alpha = 1f  // Restaurar la opacidad de la imagen
                    dialog.cancel()
                }
            val alert = builder.create()
            alert.show()
        }

        // Si no se hace clic en la imagen por segunda vez, ocultar el icono de tacho
        holder.itemView.setOnClickListener {
            if (holder.deleteIcon.visibility == View.VISIBLE) {
                holder.deleteIcon.visibility = View.GONE
                holder.imageView.alpha = 1f  // Restaurar la opacidad de la imagen
            }
        }
    }

    override fun getItemCount(): Int {
        return imagesList.size
    }

    class ImageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.imageView)
        val deleteIcon: ImageView = view.findViewById(R.id.deleteIcon)  // Tacho de basura
    }

    fun moveItem(fromPosition: Int, toPosition: Int) {
        val item = imagesList.removeAt(fromPosition)
        imagesList.add(toPosition, item)
        notifyItemMoved(fromPosition, toPosition)
    }
}