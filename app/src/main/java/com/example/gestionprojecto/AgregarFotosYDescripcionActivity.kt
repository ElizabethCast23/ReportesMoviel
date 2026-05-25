package com.example.gestionprojecto

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import java.io.FileOutputStream
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AgregarFotosYDescripcionActivity : AppCompatActivity() {

    private lateinit var btnTomarFoto: Button
    private lateinit var btnSeleccionarGaleria: Button
    private lateinit var btnContinuar: Button
    private lateinit var gridView: RecyclerView
    private lateinit var indicatorText: TextView

    private val photos = mutableListOf<Foto>()
    private lateinit var adapter: DescripcionAdapter

    private val REQUEST_CODE_CAMERA = 100
    private val REQUEST_CODE_GALLERY = 101
    private val REQUEST_IMAGE_CAPTURE = 1

    private lateinit var photoUri: Uri
    private lateinit var photoFile: File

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

        adapter = DescripcionAdapter(
            photos,
            object : DescripcionAdapter.OnStartDragListener {
                override fun onStartDrag(viewHolder: RecyclerView.ViewHolder) {
                    itemTouchHelper?.startDrag(viewHolder)
                }
            },
            isEditable = true,
            onSectionChanged = {
                updatePhotoCount()
            }
        )

        gridView.adapter = adapter

        // ✅ Reactivado y corregido el Drag & Drop
        itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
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
                    adapter.notifyItemMoved(fromPosition, toPosition)
                    return true
                }
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}
        })

        itemTouchHelper?.attachToRecyclerView(gridView)

        btnTomarFoto.setOnClickListener {
            if (arePermissionsGranted()) dispatchTakePictureIntent() else requestPermissions()
        }

        btnSeleccionarGaleria.setOnClickListener {
            dispatchSelectPictureIntent()
        }

        btnContinuar.setOnClickListener {
            if (photos.isNotEmpty()) {
                // Pasamos la lista como Parcelable (más seguro que estáticos)
                val intent = Intent(this, DescripcionActivity::class.java)
                intent.putParcelableArrayListExtra("extra_photos", ArrayList(photos.asReversed()))
                // Mantenemos la compatibilidad con el campo estático por si DescripcionActivity lo usa
                DescripcionActivity.photosList = photos.asReversed().toMutableList()
                startActivity(intent)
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
            btnContinuar.visibility = if (keyboardHeight > screenHeight * 0.15) View.GONE else View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.notifyDataSetChanged()
        updatePhotoCount()
    }

    private fun arePermissionsGranted(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), REQUEST_CODE_CAMERA)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_CAMERA && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            dispatchTakePictureIntent()
        }
    }

    private fun createImageFile(): File {
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: filesDir
        return File.createTempFile("JPEG_", ".jpg", storageDir)
    }

    private fun dispatchTakePictureIntent() {
        photoFile = createImageFile()
        photoUri = FileProvider.getUriForFile(this, "com.example.gestionprojecto.fileprovider", photoFile)
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivityForResult(intent, REQUEST_IMAGE_CAPTURE)
    }

    private fun dispatchSelectPictureIntent() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI).apply {
            type = "image/*"
        }
        startActivityForResult(intent, REQUEST_CODE_GALLERY)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            lifecycleScope.launch {
                val loadingDialog = AlertDialog.Builder(this@AgregarFotosYDescripcionActivity)
                    .setMessage("Procesando imagen...")
                    .setCancelable(false)
                    .show()

                try {
                    val path = when (requestCode) {
                        REQUEST_IMAGE_CAPTURE -> {
                            procesarImagen(photoFile, photoUri)
                            photoFile.absolutePath
                        }
                        REQUEST_CODE_GALLERY -> {
                            val uri = data?.data ?: return@launch
                            val tempFile = createImageFile()
                            contentResolver.openInputStream(uri)?.use { input ->
                                FileOutputStream(tempFile).use { output -> input.copyTo(output) }
                            }
                            procesarImagen(tempFile, uri)
                            tempFile.absolutePath
                        }
                        else -> null
                    }

                    loadingDialog.dismiss()
                    path?.let { mostrarDialogoSeccion(it) }

                } catch (e: Exception) {
                    loadingDialog.dismiss()
                    Toast.makeText(this@AgregarFotosYDescripcionActivity, "Error al procesar", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private suspend fun procesarImagen(file: File, uri: Uri) = withContext(Dispatchers.IO) {
        try {
            // Decodificamos con sampleo para ahorrar RAM (max 1600px)
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(file.absolutePath, options)
            
            var inSampleSize = 1
            val reqSize = 1600
            if (options.outHeight > reqSize || options.outWidth > reqSize) {
                val halfHeight = options.outHeight / 2
                val halfWidth = options.outWidth / 2
                while (halfHeight / inSampleSize >= reqSize && halfWidth / inSampleSize >= reqSize) {
                    inSampleSize *= 2
                }
            }
            
            options.inJustDecodeBounds = false
            options.inSampleSize = inSampleSize
            
            val bitmapOriginal = BitmapFactory.decodeFile(file.absolutePath, options)
            val bitmapCorregido = corregirOrientacion(bitmapOriginal, uri)
            
            FileOutputStream(file).use { out ->
                bitmapCorregido.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            
            if (bitmapCorregido != bitmapOriginal) bitmapOriginal.recycle()
            bitmapCorregido.recycle()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun mostrarDialogoSeccion(imagePath: String) {
        val opciones = arrayOf("Panel", "Observaciones")
        var seleccion = 0
        AlertDialog.Builder(this)
            .setTitle("Seleccionar sección")
            .setSingleChoiceItems(opciones, 0) { _, which -> seleccion = which }
            .setPositiveButton("Aceptar") { _, _ ->
                val nuevaFoto = Foto(
                    imagePath = imagePath,
                    seccion = opciones[seleccion]
                )
                photos.add(0, nuevaFoto)
                adapter.notifyItemInserted(0)
                gridView.scrollToPosition(0)
                updatePhotoCount()
            }
            .setCancelable(false)
            .show()
    }

    private fun corregirOrientacion(bitmap: Bitmap, imageUri: Uri): Bitmap {
        return try {
            val inputStream = contentResolver.openInputStream(imageUri) ?: return bitmap
            val exif = ExifInterface(inputStream)
            val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            inputStream.close()

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            }

            if (matrix.isIdentity) bitmap 
            else Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (e: Exception) {
            bitmap
        }
    }

    private fun updatePhotoCount() {
        indicatorText.text = "Fotos: ${photos.size}"
    }

    override fun onSupportNavigateUp(): Boolean {
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        })
        finish()
        return true
    }
}
