package com.ufg.registrousuarios.utils

import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

object CameraUtils {

    /**
     * Crea un URI temporal para tomar una foto con la cámara
     */
    fun createImageUri(context: Context): Uri {
        val imageFile = createImageFile(context)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
    }

    /**
     * Crea un archivo temporal para la imagen
     */
    private fun createImageFile(context: Context): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            ?: context.filesDir

        return try {
            File.createTempFile(
                "JPEG_${timeStamp}_",
                ".jpg",
                storageDir
            )
        } catch (e: IOException) {
            // Si falla, crear en el directorio interno
            File(context.filesDir, "JPEG_${timeStamp}.jpg")
        }
    }

    /**
     * Convierte un URI en un File de manera más robusta
     */
    fun uriToFile(context: Context, uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return null

            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val tempFile = File(context.cacheDir, "temp_image_${timeStamp}.jpg")

            tempFile.outputStream().use { outputStream ->
                inputStream.use { it.copyTo(outputStream) }
            }

            if (tempFile.exists() && tempFile.length() > 0) {
                tempFile
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Elimina archivos temporales antiguos (limpieza automática)
     */
    fun cleanupTempFiles(context: Context) {
        try {
            val cacheDir = context.cacheDir
            val files = cacheDir.listFiles { file ->
                file.name.startsWith("temp_image_") && file.name.endsWith(".jpg")
            }

            files?.forEach { file ->
                val oneHourAgo = System.currentTimeMillis() - (60 * 60 * 1000)
                if (file.lastModified() < oneHourAgo) {
                    file.delete()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}