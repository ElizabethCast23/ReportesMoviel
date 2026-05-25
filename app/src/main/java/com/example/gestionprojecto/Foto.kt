package com.example.gestionprojecto

import android.os.Parcel
import android.os.Parcelable

data class Foto(
    val imagePath: String,
    var descripcion: String = "",
    var fechaHora: Long = System.currentTimeMillis(),
    var seccion: String = "Panel"
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readLong(),
        parcel.readString() ?: "Panel"
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(imagePath)
        parcel.writeString(descripcion)
        parcel.writeLong(fechaHora)
        parcel.writeString(seccion)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<Foto> {
        override fun createFromParcel(parcel: Parcel): Foto {
            return Foto(parcel)
        }

        override fun newArray(size: Int): Array<Foto?> {
            return arrayOfNulls(size)
        }
    }
}
