package com.example.gestionprojecto

import android.graphics.Bitmap

data class Foto(
    val bitmap: Bitmap,
    var descripcion: String = "",
    val fechaHora: Long = System.currentTimeMillis()
)