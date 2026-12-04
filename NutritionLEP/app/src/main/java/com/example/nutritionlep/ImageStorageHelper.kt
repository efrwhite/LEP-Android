package com.example.nutritionlep

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object ImageStorageHelper {
    fun saveImageToInternalStorage(context: Context, sourceUri: Uri): File? {
        return try {
            val imagesDir = File(context.filesDir, "uploads").apply { mkdirs() }
            val fileName = "img_${System.currentTimeMillis()}.jpg"
            val destFile = File(imagesDir, fileName)

            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            destFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

