package com.example.gestionprojecto

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class ReporteAdapter(
    private val context: Context,
    private val lista: List<File>,
    private val onDelete: () -> Unit
) : RecyclerView.Adapter<ReporteAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtNombre: TextView = view.findViewById(R.id.txtNombre)
        val txtFecha: TextView = view.findViewById(R.id.txtFecha)
        val txtFormato: TextView = view.findViewById(R.id.txtFormato)
        val btnAbrir: Button = view.findViewById(R.id.btnAbrir)
        val btnCompartir: Button = view.findViewById(R.id.btnCompartir)
        val btnEliminar: Button = view.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.item_reporte, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = lista.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val archivo = lista[position]

        holder.txtNombre.text = archivo.name

        val fecha = Date(archivo.lastModified())
        val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        holder.txtFecha.text = formatoFecha.format(fecha)

        val formato = if (archivo.name.endsWith(".pdf")) "PDF" else "WORD"
        holder.txtFormato.text = formato

        // 🔹 ABRIR
        holder.btnAbrir.setOnClickListener {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "com.example.gestionprojecto.fileprovider",
                archivo
            )

            val tipo = if (formato == "PDF")
                "application/pdf"
            else
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"

            val intent = Intent(Intent.ACTION_VIEW)
            intent.setDataAndType(uri, tipo)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

            context.startActivity(intent)
        }

        // 🔹 COMPARTIR
        holder.btnCompartir.setOnClickListener {

            val uri: Uri = FileProvider.getUriForFile(
                context,
                "com.example.gestionprojecto.fileprovider",
                archivo
            )

            val tipo = when {
                archivo.name.endsWith(".pdf") -> "application/pdf"
                archivo.name.endsWith(".docx") -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                else -> "*/*"
            }

            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_STREAM, uri)
                type = tipo
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(shareIntent, "Compartir archivo"))
        }

        // 🔹 ELIMINAR
        holder.btnEliminar.setOnClickListener {
            archivo.delete()
            Toast.makeText(context, "Archivo eliminado", Toast.LENGTH_SHORT).show()
            onDelete()
        }
    }
}