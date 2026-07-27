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
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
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

    private val photos = mutableListOf<Foto>()
    private lateinit var adapter: DescripcionAdapter

    private val MAX_BATCH_SIZE = 50
    private lateinit var photoUri: Uri
    private lateinit var photoFile: File

    // Launchers modernos
    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            dispatchTakePictureIntent()
        } else {
            Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    // Launchers modernos para evitar startActivityForResult
    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            lifecycleScope.launch {
                procesarImagen(photoFile, photoUri)
                mostrarDialogoSeccionMultiple(listOf(photoFile.absolutePath))
            }
        }
    }

    private val pickMultipleMedia = registerForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(MAX_BATCH_SIZE)) { uris ->
        if (uris.isNotEmpty()) {
            if (uris.size > MAX_BATCH_SIZE) {
                Toast.makeText(this, "Límite de selección alcanzado: solo se procesarán las primeras $MAX_BATCH_SIZE fotos.", Toast.LENGTH_LONG).show()
            }
            lifecycleScope.launch {
                val loadingDialog = AlertDialog.Builder(this@AgregarFotosYDescripcionActivity)
                    .setMessage("Procesando imágenes...")
                    .setCancelable(false)
                    .show()

                val paths = mutableListOf<String>()
                // Límite POR SELECCIÓN para asegurar la estabilidad del procesado
                val limitedUris = uris.take(MAX_BATCH_SIZE)
                
                for (uri in limitedUris) {
                    val path = copiarYProcesarUri(uri)
                    if (path != null) paths.add(path)
                }

                loadingDialog.dismiss()
                if (paths.isNotEmpty()) {
                    mostrarDialogoSeccionMultiple(paths)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_fotos_y_descripcion)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Agregar Fotos y Descripciones"

        btnTomarFoto = findViewById(R.id.btnTomarFoto)
        btnSeleccionarGaleria = findViewById(R.id.btnSeleccionarGaleria)
        btnContinuar = findViewById(R.id.btnContinuar)
        gridView = findViewById(R.id.gridViewFotos)

        // Aplicamos el estilo redondeado inicial
        val activeColor = Color.parseColor("#E8461D")
        applyRoundedStyle(btnTomarFoto, activeColor)
        applyRoundedStyle(btnSeleccionarGaleria, activeColor)

        ocultarBotonContinuarCuandoSaleTeclado()

        gridView.layoutManager = GridLayoutManager(this, 1)

        adapter = DescripcionAdapter(
            photos,
            object : DescripcionAdapter.OnStartDragListener {
                override fun onStartDrag(viewHolder: RecyclerView.ViewHolder) {
                    // Reordenamiento bloqueado
                }
            },
            isEditable = true,
            canReorder = false,
            onSectionChanged = {
                // Notificar cambios si es necesario
            }
        )

        gridView.adapter = adapter

        btnTomarFoto.setOnClickListener {
            if (arePermissionsGranted()) {
                dispatchTakePictureIntent()
            } else {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        btnSeleccionarGaleria.setOnClickListener {
            pickMultipleMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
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
    }

    private fun arePermissionsGranted(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }

    private fun createImageFile(): File {
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: filesDir
        return File.createTempFile("JPEG_", ".jpg", storageDir)
    }

    private fun dispatchTakePictureIntent() {
        photoFile = createImageFile()
        photoUri = FileProvider.getUriForFile(this, "com.example.gestionprojecto.fileprovider", photoFile)
        takePictureLauncher.launch(photoUri)
    }

    private suspend fun copiarYProcesarUri(uri: Uri): String? {
        return try {
            val tempFile = createImageFile()
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output -> input.copyTo(output) }
            }
            procesarImagen(tempFile, uri)
            tempFile.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun procesarImagen(file: File, uri: Uri) = withContext(Dispatchers.IO) {
        // ... (el código de procesarImagen se mantiene igual, pero lo incluyo por contexto si es necesario reemplazar)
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

    private fun mostrarDialogoSeccionMultiple(imagePaths: List<String>) {
        val opciones = arrayOf("Panel", "Observaciones")
        var seleccion = 0
        AlertDialog.Builder(this)
            .setTitle("Seleccionar sección para las ${imagePaths.size} fotos")
            .setSingleChoiceItems(opciones, 0) { _, which -> seleccion = which }
            .setPositiveButton("Aceptar") { _, _ ->
                val seccionElegida = opciones[seleccion]
                // Las añadimos en orden inverso al principio de la lista para que la última seleccionada quede arriba
                // o según el orden de la lista recibida.
                imagePaths.forEach { path ->
                    val nuevaFoto = Foto(
                        imagePath = path,
                        seccion = seccionElegida
                    )
                    photos.add(0, nuevaFoto)
                }
                adapter.notifyDataSetChanged()
                gridView.scrollToPosition(0)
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

    private fun applyRoundedStyle(button: Button, color: Int) {
        val shape = GradientDrawable().apply {
            cornerRadius = 12 * resources.displayMetrics.density
            setColor(color)
        }
        button.background = shape
    }

    override fun onSupportNavigateUp(): Boolean {
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        })
        finish()
        return true
    }
}
