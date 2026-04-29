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
import android.content.pm.PackageManager

class AgregarFotosYDescripcionActivity : AppCompatActivity() {

    private lateinit var btnTomarFoto: Button
    private lateinit var btnSeleccionarGaleria: Button
    private lateinit var btnContinuar: Button
    private lateinit var gridView: RecyclerView
    private lateinit var indicatorText: TextView

    private val photos = mutableListOf<Foto>()
    private val REQUEST_CODE_CAMERA = 100
    private val REQUEST_CODE_GALLERY = 101
    private val REQUEST_IMAGE_CAPTURE = 1
    private lateinit var photoUri: Uri

    private lateinit var itemTouchHelper: ItemTouchHelper  // Declaramos itemTouchHelper (Comentado más abajo)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_fotos_y_descripcion)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Agregar Fotos y Descripciones"

        // UI Elements
        btnTomarFoto = findViewById(R.id.btnTomarFoto)
        btnSeleccionarGaleria = findViewById(R.id.btnSeleccionarGaleria)
        btnContinuar = findViewById(R.id.btnContinuar)
        gridView = findViewById(R.id.gridViewFotos)
        indicatorText = findViewById(R.id.indicatorText)

        // Configuración del RecyclerView con GridLayoutManager
        gridView.layoutManager = GridLayoutManager(this, 1)


        val adapter = DescripcionAdapter(photos, object : DescripcionAdapter.OnStartDragListener {
            override fun onStartDrag(viewHolder: RecyclerView.ViewHolder) {
                // Iniciar el drag si lo necesitas
                itemTouchHelper.startDrag(viewHolder)
            }
        }, isEditable = true) // Pasamos 'true' para permitir edición

        // Configurar el RecyclerView con el Adapter
        gridView.adapter = adapter

        // Configuración de ItemTouchHelper para mover las fotos -- Comentado para desactivar el drag and drop
        /*
        itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN or ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT,
            0
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                // Lógica para mover elementos
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                // No utilizamos swipe
            }
        })
        itemTouchHelper.attachToRecyclerView(gridView)  // Comentado para desactivar el drag
        */

        // Tomar foto
        btnTomarFoto.setOnClickListener {
            if (arePermissionsGranted()) {
                dispatchTakePictureIntent()
            } else {
                requestPermissions()
            }
        }

        // Seleccionar foto desde la galería
        btnSeleccionarGaleria.setOnClickListener {
            dispatchSelectPictureIntent()
        }

        // Continuar a la siguiente actividad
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
        gridView.adapter?.notifyDataSetChanged()
        updatePhotoCount()
    }

    private fun arePermissionsGranted(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), REQUEST_CODE_CAMERA)
    }

    private fun createImageFile(): File {
        val storageDir = getExternalFilesDir(null)
        return File.createTempFile("JPEG_", ".jpg", storageDir)
    }

    private fun dispatchTakePictureIntent() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        val photoFile = createImageFile()
        photoUri = FileProvider.getUriForFile(
            this,
            "com.example.gestionprojecto.fileprovider",
            photoFile
        )
        intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
        startActivityForResult(intent, REQUEST_IMAGE_CAPTURE)
    }

    private fun dispatchSelectPictureIntent() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, REQUEST_CODE_GALLERY)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {
                REQUEST_IMAGE_CAPTURE -> {
                    // Obtener la imagen capturada por la cámara
                    val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, photoUri)
                    // Insertar la imagen al inicio de la lista
                    photos.add(0, Foto(bitmap))  // Se agrega al inicio de la lista
                }
                REQUEST_CODE_GALLERY -> {
                    // Obtener la imagen seleccionada de la galería
                    val uri = data?.data
                    val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
                    // Insertar la imagen al inicio de la lista
                    photos.add(0, Foto(bitmap))  // Se agrega al inicio de la lista
                }
            }
            // Notificar al RecyclerView que la lista de fotos ha cambiado
            gridView.adapter?.notifyDataSetChanged()
            updatePhotoCount()  // Actualizar el contador de fotos
        }
    }

    private fun updatePhotoCount() {
        indicatorText.text = "Fotos: ${photos.size}"
    }

    override fun onSupportNavigateUp(): Boolean {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
        return true
    }

}