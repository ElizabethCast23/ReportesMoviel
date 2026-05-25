package com.example.gestionprojecto

import android.app.Activity
import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.ItemTouchHelper
import java.io.File
import java.io.FileOutputStream
import android.content.pm.PackageManager

class AgregarFotosActivity : AppCompatActivity() {

    private lateinit var btnTomarFoto: Button
    private lateinit var btnSeleccionarGaleria: Button
    private lateinit var btnContinuar: Button
    private lateinit var gridView: RecyclerView
    private lateinit var indicatorText: TextView

    // ✅ Lista con Foto (imagen + descripción)
    private val photos = mutableListOf<Foto>()

    private val REQUEST_CODE_CAMERA = 100
    private val REQUEST_CODE_GALLERY = 101
    private val REQUEST_IMAGE_CAPTURE = 1

    private lateinit var photoUri: Uri
    private lateinit var photoFile: File

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_fotos)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Nuevo Reporte"

        btnTomarFoto = findViewById(R.id.btnTomarFoto)
        btnSeleccionarGaleria = findViewById(R.id.btnSeleccionarGaleria)
        btnContinuar = findViewById(R.id.btnContinuar)
        gridView = findViewById(R.id.gridViewFotos)
        indicatorText = findViewById(R.id.indicatorText)

        // 🔥 RecyclerView
        gridView.layoutManager = GridLayoutManager(this, 3)
        gridView.adapter = ImageAdapter(this, photos, object : ImageAdapter.OnItemClickListener {
            override fun onItemClick(position: Int) {
                photos.removeAt(position)
                gridView.adapter?.notifyDataSetChanged()
                updatePhotoCount()
            }
        })

        // 🔥 DRAG & DROP (Mover imágenes)
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN or ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT,
            0
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {

                val fromPosition = viewHolder.adapterPosition
                val toPosition = target.adapterPosition

                val temp = photos[fromPosition]
                photos[fromPosition] = photos[toPosition]
                photos[toPosition] = temp

                recyclerView.adapter?.notifyItemMoved(fromPosition, toPosition)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                // No usamos swipe
            }
        })

        itemTouchHelper.attachToRecyclerView(gridView)

        // 📸 Cámara
        btnTomarFoto.setOnClickListener {
            if (arePermissionsGranted()) {
                dispatchTakePictureIntent()
            } else {
                requestPermissions()
            }
        }

        // 🖼️ Galería
        btnSeleccionarGaleria.setOnClickListener {
            dispatchSelectPictureIntent()
        }

        // Ir a descripción
        btnContinuar.setOnClickListener {
            if (photos.isNotEmpty()) {
                DescripcionActivity.photosList = photos
                startActivity(Intent(this, DescripcionActivity::class.java))
            } else {
                Toast.makeText(this, "Agrega fotos primero", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // 🔥 Actualiza al regresar de Descripción
        gridView.adapter?.notifyDataSetChanged()
        updatePhotoCount()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun arePermissionsGranted(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.CAMERA),
            REQUEST_CODE_CAMERA
        )
    }

    private fun createImageFile(): File {
        val storageDir = getExternalFilesDir(null)
        return File.createTempFile("JPEG_", ".jpg", storageDir)
    }

    private fun dispatchTakePictureIntent() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

        photoFile = createImageFile()

        photoUri = FileProvider.getUriForFile(
            this,
            "com.example.gestionprojecto.fileprovider",
            photoFile
        )

        intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
        startActivityForResult(intent, REQUEST_IMAGE_CAPTURE)
    }

    private fun dispatchSelectPictureIntent() {
        val intent = Intent(
            Intent.ACTION_PICK,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )
        startActivityForResult(intent, REQUEST_CODE_GALLERY)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {

                REQUEST_IMAGE_CAPTURE -> {
                    // La imagen ya está guardada en photoFile.absolutePath por el Intent de cámara
                    photos.add(Foto(photoFile.absolutePath))
                }

                REQUEST_CODE_GALLERY -> {
                    val uri = data?.data
                    if (uri != null) {
                        val path = saveImageFromGallery(uri)
                        if (path != null) {
                            photos.add(Foto(path))
                        }
                    }
                }
            }

            gridView.adapter?.notifyDataSetChanged()
            updatePhotoCount()
        }
    }

    private fun saveImageFromGallery(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val file = createImageFile()
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun updatePhotoCount() {
        indicatorText.text = "Fotos: ${photos.size}"
    }
}