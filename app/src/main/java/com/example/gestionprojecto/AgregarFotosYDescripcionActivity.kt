package com.example.gestionprojecto

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import androidx.appcompat.app.AlertDialog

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

    private var itemTouchHelper: ItemTouchHelper? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_fotos_y_descripcion)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Agregar Fotos y Descripciones"

        btnTomarFoto = findViewById(R.id.btnTomarFoto)
        btnSeleccionarGaleria = findViewById(R.id.btnSeleccionarGaleria)
        btnContinuar = findViewById(R.id.btnContinuar)
        gridView = findViewById(R.id.gridViewFotos)
        indicatorText = findViewById(R.id.indicatorText)

        ocultarBotonContinuarCuandoSaleTeclado()

        gridView.layoutManager = GridLayoutManager(this, 1)

        val adapter = DescripcionAdapter(
            photos,
            object : DescripcionAdapter.OnStartDragListener {
                override fun onStartDrag(viewHolder: RecyclerView.ViewHolder) {
                    itemTouchHelper?.startDrag(viewHolder)
                }
            },
            isEditable = true,
            onSectionChanged = {
                gridView.adapter?.notifyDataSetChanged()
            }
        )

        gridView.adapter = adapter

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
                val fromPosition = viewHolder.adapterPosition
                val toPosition = target.adapterPosition

                if (fromPosition != RecyclerView.NO_POSITION && toPosition != RecyclerView.NO_POSITION) {
                    val movedItem = photos.removeAt(fromPosition)
                    photos.add(toPosition, movedItem)
                    recyclerView.adapter?.notifyItemMoved(fromPosition, toPosition)
                    return true
                }

                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
            }
        })

        itemTouchHelper?.attachToRecyclerView(gridView)
        */

        btnTomarFoto.setOnClickListener {
            if (arePermissionsGranted()) {
                dispatchTakePictureIntent()
            } else {
                requestPermissions()
            }
        }

        btnSeleccionarGaleria.setOnClickListener {
            dispatchSelectPictureIntent()
        }

        btnContinuar.setOnClickListener {
            if (photos.isNotEmpty()) {

                // En AgregarFotos se ve 5,4,3,2,1
                // Pero a DescripcionActivity se envía como 1,2,3,4,5
                DescripcionActivity.photosList = photos.asReversed().toMutableList()

                startActivity(Intent(this, DescripcionActivity::class.java))
            } else {
                Toast.makeText(this, "Agrega fotos primero", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun ocultarBotonContinuarCuandoSaleTeclado() {
        val rootView = findViewById<View>(android.R.id.content)

        rootView.viewTreeObserver.addOnGlobalLayoutListener {
            val rect = Rect()
            rootView.getWindowVisibleDisplayFrame(rect)

            val screenHeight = rootView.rootView.height
            val keyboardHeight = screenHeight - rect.bottom

            val tecladoVisible = keyboardHeight > screenHeight * 0.15

            btnContinuar.visibility = if (tecladoVisible) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }
    }

    override fun onResume() {
        super.onResume()
        gridView.adapter?.notifyDataSetChanged()
        updatePhotoCount()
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

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == REQUEST_CODE_CAMERA) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                dispatchTakePictureIntent()
            } else {
                Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun createImageFile(): File {
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: filesDir

        return File.createTempFile(
            "JPEG_",
            ".jpg",
            storageDir
        )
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
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)

        startActivityForResult(intent, REQUEST_IMAGE_CAPTURE)
    }

    private fun dispatchSelectPictureIntent() {
        val intent = Intent(
            Intent.ACTION_PICK,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )

        intent.type = "image/*"

        startActivityForResult(intent, REQUEST_CODE_GALLERY)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {

                REQUEST_IMAGE_CAPTURE -> {
                    try {
                        val bitmapOriginal = MediaStore.Images.Media.getBitmap(
                            contentResolver,
                            photoUri
                        )

                        val bitmapCorregido = corregirOrientacion(bitmapOriginal, photoUri)

                        mostrarDialogoSeccion(bitmapCorregido)

                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(
                            this,
                            "Error al cargar la foto tomada",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                REQUEST_CODE_GALLERY -> {
                    try {
                        val uri = data?.data

                        if (uri != null) {
                            val bitmapOriginal = MediaStore.Images.Media.getBitmap(
                                contentResolver,
                                uri
                            )

                            val bitmapCorregido = corregirOrientacion(bitmapOriginal, uri)

                            mostrarDialogoSeccion(bitmapCorregido)
                        }

                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(
                            this,
                            "Error al cargar la foto de galería",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }

            gridView.adapter?.notifyDataSetChanged()
            updatePhotoCount()
        }
    }

    private fun mostrarDialogoSeccion(bitmap: Bitmap) {
        var seccionSeleccionada = "Panel"
        val opciones = arrayOf("Panel", "Observaciones")

        AlertDialog.Builder(this)
            .setTitle("Seleccionar sección")
            .setSingleChoiceItems(opciones, 0) { _, which ->
                seccionSeleccionada = opciones[which]
            }
            .setPositiveButton("Aceptar") { dialog, _ ->

                val nuevaFoto = Foto(
                    bitmap = bitmap,
                    descripcion = "",
                    fechaHora = System.currentTimeMillis(),
                    seccion = seccionSeleccionada
                )

                photos.add(0, nuevaFoto)

                gridView.adapter?.notifyItemInserted(0)
                gridView.scrollToPosition(0)
                updatePhotoCount()

                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    private fun corregirOrientacion(bitmap: Bitmap, imageUri: Uri): Bitmap {
        return try {
            val inputStream = contentResolver.openInputStream(imageUri)

            if (inputStream == null) {
                return bitmap
            }

            val exif = ExifInterface(inputStream)

            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )

            inputStream.close()

            val matrix = Matrix()

            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            }

            if (matrix.isIdentity) {
                bitmap
            } else {
                Bitmap.createBitmap(
                    bitmap,
                    0,
                    0,
                    bitmap.width,
                    bitmap.height,
                    matrix,
                    true
                )
            }

        } catch (e: Exception) {
            e.printStackTrace()
            bitmap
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