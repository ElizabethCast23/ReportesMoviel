package com.example.gestionprojecto

import android.content.Context
import java.io.File
import android.util.Log


fun obtenerReportesGenerados(context: Context): List<Reporte> {
    val reportes = mutableListOf<Reporte>()

    // Obtener el directorio de documentos en la aplicación
    val directorioDocuments = File(context.filesDir, "Documents")
    Log.d("HistorialActivity", "Directorio de documentos: ${directorioDocuments.absolutePath}")

    if (directorioDocuments.exists() && directorioDocuments.isDirectory) {
        // Carpeta PDF
        val carpetaPdf = File(directorioDocuments, "pdf")
        if (carpetaPdf.exists() && carpetaPdf.isDirectory) {
            val archivosPdf = carpetaPdf.listFiles()
            Log.d("HistorialActivity", "Archivos en carpeta PDF: ${archivosPdf?.size}")

            archivosPdf?.forEach { archivo ->
                if (archivo.isFile) {
                    Log.d("HistorialActivity", "Archivo PDF encontrado: ${archivo.name}")
                    val reporte = Reporte(
                        nombre = archivo.name,
                        fecha = obtenerFechaArchivo(archivo),
                        formato = "PDF"
                    )
                    reportes.add(reporte)
                }
            }
        } else {
            Log.d("HistorialActivity", "No se encontró la carpeta PDF o está vacía.")
        }

        // Carpeta Word
        val carpetaWord = File(directorioDocuments, "word")
        if (carpetaWord.exists() && carpetaWord.isDirectory) {
            val archivosWord = carpetaWord.listFiles()
            Log.d("HistorialActivity", "Archivos en carpeta Word: ${archivosWord?.size}")

            archivosWord?.forEach { archivo ->
                if (archivo.isFile) {
                    Log.d("HistorialActivity", "Archivo Word encontrado: ${archivo.name}")
                    val reporte = Reporte(
                        nombre = archivo.name,
                        fecha = obtenerFechaArchivo(archivo),
                        formato = "Word"
                    )
                    reportes.add(reporte)
                }
            }
        } else {
            Log.d("HistorialActivity", "No se encontró la carpeta Word o está vacía.")
        }
    } else {
        Log.d("HistorialActivity", "El directorio Documents no existe o no es un directorio.")
    }

    Log.d("HistorialActivity", "Total de reportes encontrados: ${reportes.size}")
    return reportes
}
// Función para obtener la fecha de modificación del archivo
fun obtenerFechaArchivo(archivo: File): String {
    val timestamp = archivo.lastModified()
    // Convertir el timestamp a una fecha legible
    val fecha = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(java.util.Date(timestamp))
    return fecha
}