package com.duoc.madera.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// Guarda y lee las fotos de perfil como archivos PNG en el almacenamiento interno de la app
class FotoRepository(private val context: Context) {

    suspend fun guardarFoto(nombreArchivo: String, foto: Bitmap): String = withContext(Dispatchers.IO) {
        val archivo = File(context.filesDir, "perfil_$nombreArchivo.png")
        archivo.outputStream().use { salida ->
            foto.compress(Bitmap.CompressFormat.PNG, 100, salida)
        }
        archivo.absolutePath
    }

    suspend fun cargarFoto(ruta: String): Bitmap? = withContext(Dispatchers.IO) {
        BitmapFactory.decodeFile(ruta)
    }
}
