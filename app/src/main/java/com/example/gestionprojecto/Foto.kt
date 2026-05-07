package com.example.gestionprojecto

import android.graphics.Bitmap

data class Foto(
    val bitmap: Bitmap,
    var descripcion: String = "",
    var fechaHora: Long = System.currentTimeMillis(),
    var seccion: String = "Panel"
)